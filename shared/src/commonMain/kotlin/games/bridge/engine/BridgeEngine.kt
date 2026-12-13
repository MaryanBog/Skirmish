package games.bridge.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.bridge.model.BridgePhase
import games.bridge.model.BridgePlayer
import games.bridge.model.BridgeState

class BridgeEngine {
    var state by mutableStateOf(BridgeState())
        private set

    init {
        startNewMatch()
    }

    fun startNewMatch() {
        val players = listOf(
            BridgePlayer(index = 0, isHuman = true, score = 0),
            BridgePlayer(index = 1, isHuman = false, score = 0),
            BridgePlayer(index = 2, isHuman = false, score = 0)
        )
        startRound(existingPlayers = players, startingPlayerIndex = 0)
        SoundEvents.onRoundStart()
    }

    fun startNextRound() {
        if (state.phase != BridgePhase.ROUND_OVER) return
        val nextStarter = state.roundWinnerIndex
        startRound(existingPlayers = state.players, startingPlayerIndex = nextStarter)
    }

    private fun startRound(
        existingPlayers: List<BridgePlayer>,
        startingPlayerIndex: Int
    ) {
        var deck = ClassicCard.buildDeck(use52Cards = false).shuffled()
        val updatedPlayers = existingPlayers.map { player ->
            if (player.isEliminated) {
                player.copy(hand = emptyList())
            } else {
                val dealt = deck.take(5)
                deck = deck.drop(5)
                player.copy(hand = dealt)
            }
        }

        val firstDiscard = deck.first()
        deck = deck.drop(1)

        val validStarter = if (updatedPlayers[startingPlayerIndex].isEliminated) {
            findNextActivePlayer(updatedPlayers, startingPlayerIndex)
        } else {
            startingPlayerIndex
        }

        state = BridgeState(
            players = updatedPlayers,
            drawPile = deck,
            discardPile = listOf(firstDiscard),
            activeSuit = firstDiscard.suit,
            activePlayerIndex = validStarter,
            hasDrawnThisTurn = false,
            stackedRankValue = null,
            roundWinnerIndex = 0,
            lastRoundPointsAdded = emptyMap(),
            lastActorIndex = null,
            lastPlayedCard = null,
            lastDrewCard = false,
            phase = BridgePhase.PLAYING
        )
    }

    fun getValidCardsForHuman(): List<ClassicCard> {
        val human = state.humanPlayer ?: return emptyList()
        if (!state.isHumanTurn) return emptyList()
        return BridgeRules.getValidCards(human.hand, state)
    }

    fun playHumanCard(card: ClassicCard) {
        if (!state.isHumanTurn) return
        if (!BridgeRules.canPlayCard(card, state)) return
        playCardInternal(playerIndex = 0, card = card)
    }

    fun chooseSuitForQueen(suit: CardSuit) {
        if (state.phase != BridgePhase.CHOOSING_SUIT) return
        SoundEvents.onCardPlay()
        val nextIdx = findNextActivePlayer(state.players, 0)
        state = state.copy(
            activeSuit = suit,
            activePlayerIndex = nextIdx,
            hasDrawnThisTurn = false,
            stackedRankValue = null,
            lastActorIndex = 0,
            lastDrewCard = false,
            phase = BridgePhase.PLAYING
        )
    }

    fun humanDrawCard() {
        if (!state.isHumanTurn || state.hasDrawnThisTurn || state.stackedRankValue != null) return
        val (drawn, newDrawPile, newDiscardPile) = drawOneFromDeck(state.drawPile, state.discardPile)
        if (drawn == null) {
            humanPassTurn()
            return
        }

        SoundEvents.onTakeCards()
        val updatedPlayers = state.players.map { p ->
            if (p.index == 0) p.copy(hand = p.hand + drawn) else p
        }
        state = state.copy(
            players = updatedPlayers,
            drawPile = newDrawPile,
            discardPile = newDiscardPile,
            hasDrawnThisTurn = true,
            lastActorIndex = 0,
            lastPlayedCard = null,
            lastDrewCard = true
        )
    }

    fun humanPassTurn() {
        if (!state.isHumanTurn) return
        if (!state.hasDrawnThisTurn && state.stackedRankValue == null) return

        val lastPlayed = state.topDiscard
        if (state.stackedRankValue != null && lastPlayed != null) {
            finalizeTurnAfterCardEffects(playerIndex = 0, lastCard = lastPlayed)
        } else {
            val nextIdx = findNextActivePlayer(state.players, 0)
            state = state.copy(
                activePlayerIndex = nextIdx,
                hasDrawnThisTurn = false,
                stackedRankValue = null,
                lastActorIndex = 0,
                lastPlayedCard = null,
                lastDrewCard = false
            )
        }
    }

    fun performBotStep() {
        if (state.phase != BridgePhase.PLAYING || state.activePlayerIndex == 0) return
        val botIdx = state.activePlayerIndex
        val bot = state.players.getOrNull(botIdx) ?: return

        val validCards = BridgeRules.getValidCards(bot.hand, state)
        if (validCards.isNotEmpty()) {
            val chosen = validCards
                .sortedWith(
                    compareByDescending<ClassicCard> { it.rank != CardRank.QUEEN }
                        .thenByDescending { BridgeRules.cardPenaltyPoints(it) }
                )
                .first()
            playCardInternal(playerIndex = botIdx, card = chosen)
            return
        }

        if (state.stackedRankValue != null && state.topDiscard != null) {
            finalizeTurnAfterCardEffects(playerIndex = botIdx, lastCard = state.topDiscard!!)
            return
        }

        if (!state.hasDrawnThisTurn) {
            val (drawn, newDrawPile, newDiscardPile) = drawOneFromDeck(state.drawPile, state.discardPile)
            if (drawn != null) {
                SoundEvents.onTakeCards()
                val updatedPlayers = state.players.map { p ->
                    if (p.index == botIdx) p.copy(hand = p.hand + drawn) else p
                }
                state = state.copy(
                    players = updatedPlayers,
                    drawPile = newDrawPile,
                    discardPile = newDiscardPile,
                    hasDrawnThisTurn = true,
                    lastActorIndex = botIdx,
                    lastPlayedCard = null,
                    lastDrewCard = true
                )
                return
            }
        }

        val nextIdx = findNextActivePlayer(state.players, botIdx)
        state = state.copy(
            activePlayerIndex = nextIdx,
            hasDrawnThisTurn = false,
            stackedRankValue = null,
            lastActorIndex = botIdx,
            lastPlayedCard = null,
            lastDrewCard = false
        )
    }

    private fun playCardInternal(playerIndex: Int, card: ClassicCard) {
        val player = state.players[playerIndex]
        val newHand = player.hand.filterNot { it.id == card.id }
        val updatedPlayers = state.players.map { p ->
            if (p.index == playerIndex) p.copy(hand = newHand) else p
        }
        val newDiscard = state.discardPile + card

        SoundEvents.onCardPlay()

        if (newHand.isEmpty()) {
            finishRound(
                playersAfterPlay = updatedPlayers,
                discardPile = newDiscard,
                winnerIndex = playerIndex,
                winningCard = card
            )
            return
        }

        if (card.rank == CardRank.QUEEN) {
            if (player.isHuman) {
                state = state.copy(
                    players = updatedPlayers,
                    discardPile = newDiscard,
                    activeSuit = card.suit,
                    hasDrawnThisTurn = false,
                    stackedRankValue = null,
                    lastActorIndex = playerIndex,
                    lastPlayedCard = card,
                    lastDrewCard = false,
                    phase = BridgePhase.CHOOSING_SUIT
                )
            } else {
                val bestSuit = newHand
                    .groupingBy { it.suit }
                    .eachCount()
                    .maxByOrNull { it.value }
                    ?.key ?: card.suit
                val nextIdx = findNextActivePlayer(updatedPlayers, playerIndex)
                state = state.copy(
                    players = updatedPlayers,
                    discardPile = newDiscard,
                    activeSuit = bestSuit,
                    activePlayerIndex = nextIdx,
                    hasDrawnThisTurn = false,
                    stackedRankValue = null,
                    lastActorIndex = playerIndex,
                    lastPlayedCard = card,
                    lastDrewCard = false
                )
            }
            return
        }

        val hasMoreSameRank = newHand.any { it.rank.value == card.rank.value }
        if (hasMoreSameRank) {
            state = state.copy(
                players = updatedPlayers,
                discardPile = newDiscard,
                activeSuit = card.suit,
                stackedRankValue = card.rank.value,
                lastActorIndex = playerIndex,
                lastPlayedCard = card,
                lastDrewCard = false
            )
            return
        }

        state = state.copy(
            players = updatedPlayers,
            discardPile = newDiscard,
            activeSuit = card.suit,
            lastActorIndex = playerIndex,
            lastPlayedCard = card,
            lastDrewCard = false
        )
        finalizeTurnAfterCardEffects(playerIndex = playerIndex, lastCard = card)
    }

    private fun finalizeTurnAfterCardEffects(playerIndex: Int, lastCard: ClassicCard) {
        val nextTargetIdx = findNextActivePlayer(state.players, playerIndex)
        val penaltyCardsCount = when {
            BridgeRules.isKingOfSpades(lastCard) -> 4
            lastCard.rank == CardRank.SEVEN -> 2
            lastCard.rank == CardRank.SIX -> 1
            else -> 0
        }
        val skipsNext = penaltyCardsCount > 0 || lastCard.rank == CardRank.ACE

        var currentPlayers = state.players
        var currentDraw = state.drawPile
        var currentDiscard = state.discardPile

        if (penaltyCardsCount > 0) {
            val drawnList = mutableListOf<ClassicCard>()
            repeat(penaltyCardsCount) {
                val (c, dPile, discPile) = drawOneFromDeck(currentDraw, currentDiscard)
                currentDraw = dPile
                currentDiscard = discPile
                if (c != null) drawnList.add(c)
            }
            SoundEvents.onTakeCards()
            currentPlayers = currentPlayers.map { p ->
                if (p.index == nextTargetIdx) p.copy(hand = p.hand + drawnList) else p
            }
        }

        val finalNextPlayer = if (skipsNext) {
            findNextActivePlayer(currentPlayers, nextTargetIdx)
        } else {
            nextTargetIdx
        }

        state = state.copy(
            players = currentPlayers,
            drawPile = currentDraw,
            discardPile = currentDiscard,
            activePlayerIndex = finalNextPlayer,
            hasDrawnThisTurn = false,
            stackedRankValue = null,
            lastActorIndex = playerIndex,
            lastPlayedCard = lastCard,
            lastDrewCard = false
        )
    }

    private fun finishRound(
        playersAfterPlay: List<BridgePlayer>,
        discardPile: List<ClassicCard>,
        winnerIndex: Int,
        winningCard: ClassicCard
    ) {
        val finishedWithQueen = winningCard.rank == CardRank.QUEEN
        val finishedWithSpadeQueen = finishedWithQueen && winningCard.suit == CardSuit.SPADES

        val pointsAddedMap = mutableMapOf<Int, Int>()
        val updatedPlayers = playersAfterPlay.map { p ->
            if (p.index == winnerIndex || p.isEliminated) {
                pointsAddedMap[p.index] = 0
                p
            } else {
                val added = BridgeRules.handPenaltyPoints(
                    hand = p.hand,
                    finishedWithQueen = finishedWithQueen,
                    finishedWithSpadeQueen = finishedWithSpadeQueen
                )
                pointsAddedMap[p.index] = added
                val newScore = BridgeRules.applyScoreWith101Rule(p.score, added)
                p.copy(
                    score = newScore,
                    isEliminated = newScore > 101
                )
            }
        }

        val human = updatedPlayers.first { it.isHuman }
        val activeBots = updatedPlayers.filter { !it.isHuman && !it.isEliminated }

        val nextPhase = when {
            human.isEliminated -> {
                SoundEvents.onOverload()
                BridgePhase.MATCH_LOSE
            }
            activeBots.isEmpty() -> {
                SoundEvents.onRoundWin()
                BridgePhase.MATCH_WIN
            }
            else -> {
                if (winnerIndex == 0) SoundEvents.onRoundWin() else SoundEvents.onOverload()
                BridgePhase.ROUND_OVER
            }
        }

        state = state.copy(
            players = updatedPlayers,
            discardPile = discardPile,
            activeSuit = winningCard.suit,
            roundWinnerIndex = winnerIndex,
            lastRoundPointsAdded = pointsAddedMap,
            hasDrawnThisTurn = false,
            stackedRankValue = null,
            lastActorIndex = winnerIndex,
            lastPlayedCard = winningCard,
            lastDrewCard = false,
            phase = nextPhase
        )
    }

    private fun drawOneFromDeck(
        drawPile: List<ClassicCard>,
        discardPile: List<ClassicCard>
    ): Triple<ClassicCard?, List<ClassicCard>, List<ClassicCard>> {
        if (drawPile.isNotEmpty()) {
            return Triple(drawPile.first(), drawPile.drop(1), discardPile)
        }
        if (discardPile.size <= 1) {
            return Triple(null, drawPile, discardPile)
        }
        val topCard = discardPile.last()
        val recycled = discardPile.dropLast(1).shuffled()
        return Triple(recycled.first(), recycled.drop(1), listOf(topCard))
    }

    private fun findNextActivePlayer(players: List<BridgePlayer>, currentIndex: Int): Int {
        val count = players.size
        for (step in 1..count) {
            val candidate = (currentIndex + step) % count
            if (!players[candidate].isEliminated) {
                return candidate
            }
        }
        return currentIndex
    }
}
