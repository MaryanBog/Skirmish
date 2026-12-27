package games.thousand.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.thousand.model.ThousandPhase
import games.thousand.model.ThousandPlayer
import games.thousand.model.ThousandState
import games.thousand.model.ThousandTrickCard

import kotlin.random.Random

class ThousandEngine private constructor(
    private val random: Random,
    initialState: ThousandState?
) {
    constructor(random: Random = Random.Default) : this(random, null)
    internal constructor(initialState: ThousandState) : this(Random(0), initialState)

    var state by mutableStateOf(initialState ?: ThousandState())
        private set

    init {
        if (initialState == null) startNewMatch()
    }

    fun startNewMatch() {
        val players = (0 until 3).map { idx ->
            ThousandPlayer(
                index = idx,
                isHuman = idx == 0,
                totalScore = 0
            )
        }
        dealRound(roundNumber = 1, dealerIndex = 0, basePlayers = players)
    }

    fun startNextRound() {
        if (state.phase != ThousandPhase.ROUND_OVER) return
        val nextDealer = (state.dealerIndex + 1) % 3
        dealRound(roundNumber = state.roundNumber + 1, dealerIndex = nextDealer, basePlayers = state.players)
    }

    private fun dealRound(roundNumber: Int, dealerIndex: Int, basePlayers: List<ThousandPlayer>) {
        // Пересдаём, если кому-то пришли 4 девятки или сумма очков на руке меньше 14 (турнирное правило мизера)
        var deck = ThousandRules.buildThousandDeck().shuffled(random)
        var hands = (0 until 3).map { idx -> deck.drop(idx * 7).take(7) }
        var attempts = 0
        while (attempts < 20 && hands.any { hand ->
                hand.count { it.rank == CardRank.NINE } == 4 ||
                        hand.sumOf { ThousandRules.cardPoints(it) } < 14
            }
        ) {
            deck = ThousandRules.buildThousandDeck().shuffled(random)
            hands = (0 until 3).map { idx -> deck.drop(idx * 7).take(7) }
            attempts++
        }

        val firstBidder = (dealerIndex + 1) % 3
        val secondBidder = (dealerIndex + 2) % 3

        val playersWithCards = basePlayers.mapIndexed { idx, p ->
            val hand = ThousandRules.sortHand(hands[idx])
            p.copy(
                hand = hand,
                takenCards = emptyList(),
                marriagePoints = 0,
                roundRawPoints = 0,
                hasPassedBid = false,
                currentBid = if (idx == firstBidder) ThousandRules.MIN_BID else null
            )
        }

        val talon = deck.drop(21).take(3)
        SoundEvents.onRoundStart()

        state = ThousandState(
            roundNumber = roundNumber,
            dealerIndex = dealerIndex,
            players = playersWithCards,
            talon = talon,
            currentBid = ThousandRules.MIN_BID,
            bidderIndex = firstBidder,
            activePlayerIndex = secondBidder,
            selectedDiscardIds = emptySet(),
            currentTrick = emptyList(),
            leadSuit = null,
            trumpSuit = null,
            lastMarriageSuit = null,
            lastMarriagePlayerIndex = null,
            lastTrickWinnerIndex = null,
            lastRoundSummary = "",
            lastRoundDeltaByPlayer = emptyMap(),
            matchWinnerIndex = null,
            phase = ThousandPhase.BIDDING
        )
    }

    fun getHumanMaxBid(): Int {
        val human = state.humanPlayer ?: return 120
        return ThousandRules.maxAllowedBid(human.hand)
    }

    fun humanRaiseBid(newBid: Int) {
        if (state.phase != ThousandPhase.BIDDING || state.activePlayerIndex != 0) return
        val minAllowed = state.currentBid + ThousandRules.BID_STEP
        val maxAllowed = getHumanMaxBid()
        if (newBid < minAllowed || newBid > maxAllowed || newBid % ThousandRules.BID_STEP != 0) return

        applyBidAction(playerIndex = 0, newBid = newBid, pass = false)
    }

    fun humanPassBid() {
        if (state.phase != ThousandPhase.BIDDING || state.activePlayerIndex != 0) return
        if (state.bidderIndex == 0 && state.players.count { !it.hasPassedBid } == 3 && state.currentBid == ThousandRules.MIN_BID) {
            return
        }
        applyBidAction(playerIndex = 0, newBid = null, pass = true)
    }

    fun performBotBidStep() {
        if (state.phase != ThousandPhase.BIDDING) return
        val botIndex = state.activePlayerIndex
        if (botIndex == 0) return
        val bot = state.players.firstOrNull { it.index == botIndex } ?: return

        val desiredLimit = estimateBotBidLimit(bot)
        val nextBid = state.currentBid + ThousandRules.BID_STEP
        val maxPossible = ThousandRules.maxAllowedBid(bot.hand)

        if (nextBid <= desiredLimit && nextBid <= maxPossible) {
            applyBidAction(playerIndex = botIndex, newBid = nextBid, pass = false)
        } else {
            applyBidAction(playerIndex = botIndex, newBid = null, pass = true)
        }
    }

    private fun applyBidAction(playerIndex: Int, newBid: Int?, pass: Boolean) {
        SoundEvents.onCardPlay()
        val updatedPlayers = state.players.map { p ->
            if (p.index == playerIndex) {
                if (pass) p.copy(hasPassedBid = true) else p.copy(currentBid = newBid)
            } else p
        }

        val updatedBid = newBid ?: state.currentBid
        val updatedBidder = if (newBid != null) playerIndex else state.bidderIndex

        val activeBidders = updatedPlayers.filter { !it.hasPassedBid }
        if (activeBidders.size == 1) {
            val winnerIdx = activeBidders.first().index
            state = state.copy(
                players = updatedPlayers,
                currentBid = updatedBid,
                bidderIndex = winnerIdx,
                activePlayerIndex = winnerIdx,
                phase = ThousandPhase.TALON_REVEAL
            )
            return
        }

        val nextIdx = findNextActiveBidder(updatedPlayers, playerIndex)
        state = state.copy(
            players = updatedPlayers,
            currentBid = updatedBid,
            bidderIndex = updatedBidder,
            activePlayerIndex = nextIdx
        )
    }

    private fun findNextActiveBidder(players: List<ThousandPlayer>, currentIndex: Int): Int {
        for (offset in 1..3) {
            val idx = (currentIndex + offset) % 3
            if (!players[idx].hasPassedBid) return idx
        }
        return currentIndex
    }

    fun completeTalonReveal() {
        if (state.phase != ThousandPhase.TALON_REVEAL) return
        val winnerIdx = state.bidderIndex

        val updatedPlayers = state.players.map { p ->
            if (p.index == winnerIdx) {
                p.copy(hand = ThousandRules.sortHand(p.hand + state.talon))
            } else p
        }

        SoundEvents.onTakeCards()

        if (winnerIdx == 0) {
            state = state.copy(
                players = updatedPlayers,
                selectedDiscardIds = emptySet(),
                activePlayerIndex = 0,
                phase = ThousandPhase.DISCARDING
            )
        } else {
            val bot = updatedPlayers[winnerIdx]
            val discards = chooseBotDiscards(bot.hand)
            val afterDiscard = distributeDiscards(updatedPlayers, winnerIdx, discards)
            val botFinalBid = chooseBotFinalDeclaration(afterDiscard[winnerIdx], state.currentBid)

            state = state.copy(
                players = afterDiscard,
                talon = emptyList(),
                currentBid = botFinalBid,
                activePlayerIndex = winnerIdx,
                phase = ThousandPhase.PLAYING
            )
        }
    }

    fun toggleDiscardSelection(card: ClassicCard) {
        if (state.phase != ThousandPhase.DISCARDING || state.bidderIndex != 0) return
        val human = state.humanPlayer ?: return
        if (human.hand.none { it.id == card.id }) return

        val current = state.selectedDiscardIds
        val updated = when {
            card.id in current -> current - card.id
            current.size < 2 -> current + card.id
            else -> current
        }
        state = state.copy(selectedDiscardIds = updated)
    }

    fun canHumanSurrenderRound(): Boolean {
        val human = state.humanPlayer ?: return false
        return state.phase == ThousandPhase.DISCARDING && state.bidderIndex == 0 && !human.isOnBarrel
    }

    fun humanSurrenderRound() {
        if (!canHumanSurrenderRound()) return
        val penalty = ThousandRules.roundToFive(state.currentBid / 2)
        val deltas = mutableMapOf<Int, Int>()

        val updatedPlayers = state.players.map { p ->
            if (p.index == 0) {
                deltas[0] = -penalty
                p.copy(roundRawPoints = 0, totalScore = p.totalScore - penalty)
            } else if (p.isOnBarrel) {
                deltas[p.index] = 0
                p.copy(roundRawPoints = 0)
            } else {
                val newScore = p.totalScore + 40
                if (newScore >= ThousandRules.BARREL_SCORE) {
                    deltas[p.index] = ThousandRules.BARREL_SCORE - p.totalScore
                    p.copy(roundRawPoints = 40, totalScore = ThousandRules.BARREL_SCORE, isOnBarrel = true, barrelAttempts = 0)
                } else {
                    deltas[p.index] = 40
                    p.copy(roundRawPoints = 40, totalScore = newScore)
                }
            }
        }

        SoundEvents.onOverload()
        state = state.copy(
            players = updatedPlayers,
            talon = emptyList(),
            selectedDiscardIds = emptySet(),
            currentTrick = emptyList(),
            leadSuit = null,
            lastRoundDeltaByPlayer = deltas,
            phase = ThousandPhase.ROUND_OVER
        )
    }

    fun confirmHumanDiscards() {
        if (state.phase != ThousandPhase.DISCARDING || state.bidderIndex != 0) return
        if (state.selectedDiscardIds.size != 2) return
        val human = state.humanPlayer ?: return

        val orderedDiscards = human.hand.filter { it.id in state.selectedDiscardIds }
        if (orderedDiscards.size != 2) return

        val updatedPlayers = distributeDiscards(state.players, 0, orderedDiscards)
        SoundEvents.onCardPlay()

        state = state.copy(
            players = updatedPlayers,
            talon = emptyList(),
            selectedDiscardIds = emptySet(),
            activePlayerIndex = 0,
            phase = ThousandPhase.DECLARE_BID
        )
    }

    fun confirmHumanFinalBid(finalBid: Int) {
        if (state.phase != ThousandPhase.DECLARE_BID || state.bidderIndex != 0) return
        val maxAllowed = getHumanMaxBid()
        val validBid = finalBid.coerceIn(state.currentBid, maxAllowed.coerceAtLeast(state.currentBid))
        val roundedBid = if (validBid % ThousandRules.BID_STEP == 0) validBid else state.currentBid

        state = state.copy(
            currentBid = roundedBid,
            activePlayerIndex = 0,
            phase = ThousandPhase.PLAYING
        )
    }

    private fun distributeDiscards(
        players: List<ThousandPlayer>,
        bidderIdx: Int,
        discards: List<ClassicCard>
    ): List<ThousandPlayer> {
        val nextPlayerIdx = (bidderIdx + 1) % 3
        val thirdPlayerIdx = (bidderIdx + 2) % 3
        val cardForNext = discards[0]
        val cardForThird = discards[1]
        val discardIds = setOf(cardForNext.id, cardForThird.id)

        return players.map { p ->
            when (p.index) {
                bidderIdx -> p.copy(hand = ThousandRules.sortHand(p.hand.filterNot { it.id in discardIds }))
                nextPlayerIdx -> p.copy(hand = ThousandRules.sortHand(p.hand + cardForNext))
                thirdPlayerIdx -> p.copy(hand = ThousandRules.sortHand(p.hand + cardForThird))
                else -> p
            }
        }
    }

    fun getValidCardsForHuman(): List<ClassicCard> {
        val human = state.humanPlayer ?: return emptyList()
        if (state.phase != ThousandPhase.PLAYING || state.activePlayerIndex != 0) return emptyList()
        return ThousandRules.getValidCards(
            hand = human.hand,
            leadSuit = state.leadSuit,
            trumpSuit = state.trumpSuit
        )
    }

    fun playHumanCard(card: ClassicCard) {
        if (state.phase != ThousandPhase.PLAYING || state.activePlayerIndex != 0) return
        val valid = getValidCardsForHuman()
        if (valid.none { it.id == card.id }) return
        playCardInternal(playerIndex = 0, card = card)
    }

    fun performBotPlayStep() {
        if (state.phase != ThousandPhase.PLAYING) return
        val botIndex = state.activePlayerIndex
        if (botIndex == 0) return
        val bot = state.players.firstOrNull { it.index == botIndex } ?: return

        val valid = ThousandRules.getValidCards(
            hand = bot.hand,
            leadSuit = state.leadSuit,
            trumpSuit = state.trumpSuit
        )
        if (valid.isEmpty()) return

        val chosen = chooseBotPlayCard(bot, valid)
        playCardInternal(playerIndex = botIndex, card = chosen)
    }

    private fun playCardInternal(playerIndex: Int, card: ClassicCard) {
        val actor = state.players[playerIndex]
        val isLeading = state.leadSuit == null

        val declaredMarriage = isLeading && ThousandRules.canDeclareMarriageWithCard(card, actor.hand)
        val newTrump = if (declaredMarriage) card.suit else state.trumpSuit
        val marriageBonus = if (declaredMarriage) ThousandRules.marriagePoints(card.suit) else 0

        val updatedPlayers = state.players.map { p ->
            if (p.index == playerIndex) {
                p.copy(
                    hand = p.hand.filterNot { it.id == card.id },
                    marriagePoints = p.marriagePoints + marriageBonus
                )
            } else p
        }

        val newLeadSuit = state.leadSuit ?: card.suit
        val newTrick = state.currentTrick + ThousandTrickCard(playerIndex = playerIndex, card = card)

        if (declaredMarriage) {
            SoundEvents.onRoundWin()
        } else {
            SoundEvents.onCardPlay()
        }

        if (newTrick.size < 3) {
            state = state.copy(
                players = updatedPlayers,
                currentTrick = newTrick,
                leadSuit = newLeadSuit,
                trumpSuit = newTrump,
                lastMarriageSuit = if (declaredMarriage) card.suit else state.lastMarriageSuit,
                lastMarriagePlayerIndex = if (declaredMarriage) playerIndex else state.lastMarriagePlayerIndex,
                activePlayerIndex = (playerIndex + 1) % 3
            )
        } else {
            val winnerIdx = ThousandRules.determineTrickWinner(newTrick, newLeadSuit, newTrump)
            state = state.copy(
                players = updatedPlayers,
                currentTrick = newTrick,
                leadSuit = newLeadSuit,
                trumpSuit = newTrump,
                lastMarriageSuit = if (declaredMarriage) card.suit else state.lastMarriageSuit,
                lastMarriagePlayerIndex = if (declaredMarriage) playerIndex else state.lastMarriagePlayerIndex,
                lastTrickWinnerIndex = winnerIdx,
                phase = ThousandPhase.TRICK_CLEANUP
            )
        }
    }

    fun completeTrickCleanup() {
        if (state.phase != ThousandPhase.TRICK_CLEANUP) return
        val winnerIdx = state.lastTrickWinnerIndex ?: return
        val trickCards = state.currentTrick.map { it.card }

        val playersAfterTrick = state.players.map { p ->
            if (p.index == winnerIdx) {
                val updatedTaken = p.takenCards + trickCards
                val cardPts = updatedTaken.sumOf { ThousandRules.cardPoints(it) }
                p.copy(
                    takenCards = updatedTaken,
                    roundRawPoints = cardPts + p.marriagePoints
                )
            } else p
        }

        val allHandsEmpty = playersAfterTrick.all { it.hand.isEmpty() }
        if (!allHandsEmpty) {
            SoundEvents.onBoutClear()
            state = state.copy(
                players = playersAfterTrick,
                currentTrick = emptyList(),
                leadSuit = null,
                activePlayerIndex = winnerIdx,
                phase = ThousandPhase.PLAYING
            )
            return
        }

        finalizeRound(playersAfterTrick)
    }

    private fun finalizeRound(playersAfterTrick: List<ThousandPlayer>) {
        val bidderIdx = state.bidderIndex
        val contract = state.currentBid
        val deltas = mutableMapOf<Int, Int>()

        val updatedPlayers = playersAfterTrick.map { p ->
            val cardPts = p.takenCards.sumOf { ThousandRules.cardPoints(it) }
            val rawTotal = cardPts + p.marriagePoints
            val rounded = ThousandRules.roundToFive(rawTotal)

            if (p.index == bidderIdx) {
                // Строгий турнирный стандарт: пишется ровно сумма выполненного заказа
                val contractScore = if (p.isOnBarrel) maxOf(contract, 120) else contract
                val contractFulfilled = rawTotal >= contractScore

                if (contractFulfilled) {
                    val newScore = p.totalScore + contractScore
                    if (p.isOnBarrel) {
                        deltas[p.index] = contractScore
                        p.copy(
                            roundRawPoints = rawTotal,
                            totalScore = newScore,
                            isOnBarrel = false,
                            barrelAttempts = 0
                        )
                    } else if (newScore >= ThousandRules.BARREL_SCORE) {
                        val deltaToBarrel = ThousandRules.BARREL_SCORE - p.totalScore
                        deltas[p.index] = deltaToBarrel
                        p.copy(
                            roundRawPoints = rawTotal,
                            totalScore = ThousandRules.BARREL_SCORE,
                            isOnBarrel = true,
                            barrelAttempts = 0
                        )
                    } else {
                        deltas[p.index] = contractScore
                        p.copy(roundRawPoints = rawTotal, totalScore = newScore)
                    }
                } else {
                    if (p.isOnBarrel) {
                        val nextAttempts = p.barrelAttempts + 1
                        if (nextAttempts >= ThousandRules.BARREL_MAX_ATTEMPTS) {
                            deltas[p.index] = -ThousandRules.BOLT_PENALTY
                            p.copy(
                                roundRawPoints = rawTotal,
                                totalScore = p.totalScore - ThousandRules.BOLT_PENALTY,
                                isOnBarrel = false,
                                barrelAttempts = 0
                            )
                        } else {
                            deltas[p.index] = 0
                            p.copy(
                                roundRawPoints = rawTotal,
                                barrelAttempts = nextAttempts
                            )
                        }
                    } else {
                        deltas[p.index] = -contract
                        p.copy(
                            roundRawPoints = rawTotal,
                            totalScore = p.totalScore - contract
                        )
                    }
                }
            } else {
                if (p.isOnBarrel) {
                    deltas[p.index] = 0
                    p.copy(roundRawPoints = rawTotal)
                } else if (rawTotal == 0) {
                    val newBolts = p.bolts + 1
                    if (newBolts >= 3) {
                        deltas[p.index] = -ThousandRules.BOLT_PENALTY
                        p.copy(
                            roundRawPoints = 0,
                            totalScore = p.totalScore - ThousandRules.BOLT_PENALTY,
                            bolts = 0
                        )
                    } else {
                        deltas[p.index] = 0
                        p.copy(
                            roundRawPoints = 0,
                            bolts = newBolts
                        )
                    }
                } else {
                    val newScore = p.totalScore + rounded
                    if (newScore >= ThousandRules.BARREL_SCORE) {
                        val deltaToBarrel = ThousandRules.BARREL_SCORE - p.totalScore
                        deltas[p.index] = deltaToBarrel
                        p.copy(
                            roundRawPoints = rawTotal,
                            totalScore = ThousandRules.BARREL_SCORE,
                            isOnBarrel = true,
                            barrelAttempts = 0
                        )
                    } else {
                        deltas[p.index] = rounded
                        p.copy(roundRawPoints = rawTotal, totalScore = newScore)
                    }
                }
            }
        }

        val winner = updatedPlayers
            .filter { it.totalScore >= ThousandRules.TARGET_WIN_SCORE && !it.isOnBarrel }
            .maxByOrNull { it.totalScore }
            ?.index

        val nextPhase = when (winner) {
            null -> ThousandPhase.ROUND_OVER
            0 -> ThousandPhase.MATCH_WIN
            else -> ThousandPhase.MATCH_LOSE
        }

        when (nextPhase) {
            ThousandPhase.MATCH_WIN -> SoundEvents.onRoundWin()
            ThousandPhase.MATCH_LOSE -> SoundEvents.onOverload()
            else -> SoundEvents.onBoutClear()
        }

        state = state.copy(
            players = updatedPlayers,
            currentTrick = emptyList(),
            leadSuit = null,
            lastRoundDeltaByPlayer = deltas,
            matchWinnerIndex = winner,
            phase = nextPhase
        )
    }

    private fun estimateBotBidLimit(bot: ThousandPlayer): Int {
        val marriages = ThousandRules.findMarriagesInHand(bot.hand).sumOf { ThousandRules.marriagePoints(it) }
        val aces = bot.hand.count { it.rank == CardRank.ACE }
        val tens = bot.hand.count { it.rank == CardRank.TEN }
        val bestMarriage = ThousandRules.findMarriagesInHand(bot.hand).maxOfOrNull { ThousandRules.marriagePoints(it) } ?: 0; val baseEstimate = 55 + (bestMarriage * 75) / 100 + aces * 15 + tens * 8
        val rounded = ThousandRules.roundToFive(baseEstimate).coerceAtMost(155)
        return if (bot.isOnBarrel && rounded < 120 && marriages >= 40 && aces >= 1) {
            120
        } else {
            rounded
        }
    }

    private fun chooseBotDiscards(hand: List<ClassicCard>): List<ClassicCard> {
        val marriages = ThousandRules.findMarriagesInHand(hand).toSet()
        val sortedToKeep = hand.sortedBy { card ->
            val inMarriage = card.suit in marriages && (card.rank == CardRank.KING || card.rank == CardRank.QUEEN)
            when {
                inMarriage -> 1000
                card.rank == CardRank.ACE -> 800
                card.rank == CardRank.TEN -> 600
                card.rank == CardRank.KING -> 300
                card.rank == CardRank.QUEEN -> 200
                card.rank == CardRank.JACK -> 100
                else -> 10
            }
        }
        return sortedToKeep.take(2)
    }

    private fun chooseBotFinalDeclaration(bot: ThousandPlayer, currentBid: Int): Int {
        val maxAllowed = ThousandRules.maxAllowedBid(bot.hand)
        val estimated = estimateBotBidLimit(bot).coerceAtMost(maxAllowed)
        return maxOf(currentBid, minOf(estimated, currentBid + 10))
    }

    private fun chooseBotPlayCard(bot: ThousandPlayer, validCards: List<ClassicCard>): ClassicCard {
        if (validCards.size == 1) return validCards.first()

        val lead = state.leadSuit
        if (lead == null) {
            val marriageCard = validCards.firstOrNull { ThousandRules.canDeclareMarriageWithCard(it, bot.hand) }
            if (marriageCard != null) return marriageCard

            val ace = validCards.firstOrNull { it.rank == CardRank.ACE }
            if (ace != null) return ace

            return validCards.maxBy { ThousandRules.trickStrength(it.rank) }
        }

        val trickPoints = state.currentTrick.sumOf { ThousandRules.cardPoints(it.card) }
        val currentWinner = ThousandRules.determineTrickWinner(state.currentTrick, lead, state.trumpSuit)
        val winningCard = state.currentTrick.first { it.playerIndex == currentWinner }.card

        val beatingCards = validCards.filter { candidate ->
            val simulated = state.currentTrick + ThousandTrickCard(bot.index, candidate)
            ThousandRules.determineTrickWinner(simulated, lead, state.trumpSuit) == bot.index
        }

        if (beatingCards.isNotEmpty() && (trickPoints >= 10 || state.currentTrick.size == 2 || winningCard.rank == CardRank.ACE)) {
            return beatingCards.minBy { ThousandRules.trickStrength(it.rank) }
        }

        val marriages = ThousandRules.findMarriagesInHand(bot.hand).toSet()
        val nonMarriage = validCards.filterNot {
            it.suit in marriages && (it.rank == CardRank.KING || it.rank == CardRank.QUEEN)
        }
        val pool = nonMarriage.ifEmpty { validCards }
        return pool.minBy { ThousandRules.cardPoints(it) * 10 + ThousandRules.trickStrength(it.rank) }
    }
}
