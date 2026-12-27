package games.hearts.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import common.model.CardSuit
import common.model.ClassicCard
import games.hearts.model.HeartsPhase
import games.hearts.model.HeartsPlayer
import games.hearts.model.HeartsState
import games.hearts.model.PassDirection
import games.hearts.model.TrickCard

class HeartsEngine {

    var state by mutableStateOf(HeartsState())
        private set

    init {
        startNewMatch()
    }

    fun startNewMatch() {
        val initialPlayers = (0 until 4).map { idx ->
            HeartsPlayer(
                index = idx,
                isHuman = idx == 0,
                totalScore = 0
            )
        }
        dealRound(roundNumber = 1, basePlayers = initialPlayers)
    }

    fun startNextRound() {
        if (state.phase != HeartsPhase.ROUND_OVER) return
        dealRound(roundNumber = state.roundNumber + 1, basePlayers = state.players)
    }

    private fun dealRound(roundNumber: Int, basePlayers: List<HeartsPlayer>) {
        val deck = ClassicCard.buildDeck(use52Cards = true, includeJokers = false).shuffled()
        val playersWithCards = basePlayers.mapIndexed { idx, player ->
            val hand = HeartsRules.sortHand(deck.drop(idx * 13).take(13))
            player.copy(
                hand = hand,
                takenCards = emptyList(),
                roundPoints = 0
            )
        }

        val passDir = PassDirection.forRound(roundNumber)
        val firstLeader = HeartsRules.findTwoOfClubsOwner(playersWithCards)
        val initialPhase = if (passDir == PassDirection.NONE) HeartsPhase.PLAYING else HeartsPhase.PASSING

        SoundEvents.onRoundStart()
        state = HeartsState(
            roundNumber = roundNumber,
            passDirection = passDir,
            selectedPassCardIds = emptySet(),
            players = playersWithCards,
            currentTrick = emptyList(),
            leadSuit = null,
            activePlayerIndex = firstLeader,
            isFirstTrick = true,
            isHeartsBroken = false,
            lastTrickWinnerIndex = null,
            moonShooterIndex = null,
            lastRoundPointsAdded = emptyMap(),
            matchWinnerIndex = null,
            phase = initialPhase
        )
    }

    fun togglePassCardSelection(card: ClassicCard) {
        if (state.phase != HeartsPhase.PASSING) return
        val human = state.humanPlayer ?: return
        if (human.hand.none { it.id == card.id }) return

        val current = state.selectedPassCardIds
        val updated = when {
            card.id in current -> current - card.id
            current.size < 3 -> current + card.id
            else -> current
        }
        state = state.copy(selectedPassCardIds = updated)
    }

    fun confirmHumanPass() {
        if (state.phase != HeartsPhase.PASSING) return
        if (state.selectedPassCardIds.size != 3) return
        val human = state.humanPlayer ?: return

        val cardsToPassByPlayer = mutableMapOf<Int, List<ClassicCard>>()
        cardsToPassByPlayer[0] = human.hand.filter { it.id in state.selectedPassCardIds }

        for (player in state.players.filter { !it.isHuman }) {
            cardsToPassByPlayer[player.index] = chooseBotPassCards(player.hand)
        }

        val offset = state.passDirection.offset
        val updatedPlayers = state.players.map { player ->
            val outgoing = cardsToPassByPlayer[player.index].orEmpty()
            val outgoingIds = outgoing.map { it.id }.toSet()
            val senderIndex = (player.index - offset + 4) % 4
            val incoming = cardsToPassByPlayer[senderIndex].orEmpty()

            val newHand = HeartsRules.sortHand(
                player.hand.filterNot { it.id in outgoingIds } + incoming
            )
            player.copy(hand = newHand)
        }

        val firstLeader = HeartsRules.findTwoOfClubsOwner(updatedPlayers)
        SoundEvents.onCardPlay()
        state = state.copy(
            players = updatedPlayers,
            selectedPassCardIds = emptySet(),
            activePlayerIndex = firstLeader,
            phase = HeartsPhase.PLAYING
        )
    }

    fun getValidCardsForHuman(): List<ClassicCard> {
        val human = state.humanPlayer ?: return emptyList()
        if (!state.isHumanTurn) return emptyList()
        return HeartsRules.getValidCards(
            hand = human.hand,
            leadSuit = state.leadSuit,
            isFirstTrick = state.isFirstTrick,
            isHeartsBroken = state.isHeartsBroken
        )
    }

    fun playHumanCard(card: ClassicCard) {
        if (!state.isHumanTurn) return
        val valid = getValidCardsForHuman()
        if (valid.none { it.id == card.id }) return
        playCardInternal(playerIndex = 0, card = card)
    }

    fun performBotStep() {
        if (state.phase != HeartsPhase.PLAYING) return
        val botIndex = state.activePlayerIndex
        if (botIndex == 0) return
        val bot = state.players.firstOrNull { it.index == botIndex } ?: return

        val valid = HeartsRules.getValidCards(
            hand = bot.hand,
            leadSuit = state.leadSuit,
            isFirstTrick = state.isFirstTrick,
            isHeartsBroken = state.isHeartsBroken
        )
        if (valid.isEmpty()) return

        val chosen = chooseBotPlayCard(bot, valid)
        playCardInternal(playerIndex = botIndex, card = chosen)
    }

    private fun playCardInternal(playerIndex: Int, card: ClassicCard) {
        val updatedPlayers = state.players.map { player ->
            if (player.index == playerIndex) {
                player.copy(hand = player.hand.filterNot { it.id == card.id })
            } else {
                player
            }
        }

        val newLeadSuit = state.leadSuit ?: card.suit
        val newTrick = state.currentTrick + TrickCard(playerIndex = playerIndex, card = card)
        val brokenNow = state.isHeartsBroken || card.suit == CardSuit.HEARTS

        SoundEvents.onCardPlay()

        if (newTrick.size < 4) {
            state = state.copy(
                players = updatedPlayers,
                currentTrick = newTrick,
                leadSuit = newLeadSuit,
                activePlayerIndex = (playerIndex + 1) % 4,
                isHeartsBroken = brokenNow
            )
        } else {
            val winnerIdx = HeartsRules.determineTrickWinner(newTrick, newLeadSuit)
            state = state.copy(
                players = updatedPlayers,
                currentTrick = newTrick,
                leadSuit = newLeadSuit,
                isHeartsBroken = brokenNow,
                lastTrickWinnerIndex = winnerIdx,
                phase = HeartsPhase.TRICK_CLEANUP
            )
        }
    }

    fun completeTrickCleanup() {
        if (state.phase != HeartsPhase.TRICK_CLEANUP) return
        val winnerIdx = state.lastTrickWinnerIndex ?: return
        val trickCards = state.currentTrick.map { it.card }

        val playersAfterTrick = state.players.map { player ->
            if (player.index == winnerIdx) {
                val updatedTaken = player.takenCards + trickCards
                val roundPts = updatedTaken.sumOf { HeartsRules.cardPenaltyPoints(it) }
                player.copy(takenCards = updatedTaken, roundPoints = roundPts)
            } else {
                player
            }
        }

        val allHandsEmpty = playersAfterTrick.all { it.hand.isEmpty() }
        if (!allHandsEmpty) {
            SoundEvents.onBoutClear()
            state = state.copy(
                players = playersAfterTrick,
                currentTrick = emptyList(),
                leadSuit = null,
                activePlayerIndex = winnerIdx,
                isFirstTrick = false,
                phase = HeartsPhase.PLAYING
            )
            return
        }

        // Конец раунда: подсчёт штрафных очков и проверка «Прокрутки Луны»
        val scoreResult = HeartsRules.calculateRoundScores(playersAfterTrick)
        val scoredPlayers = playersAfterTrick.map { player ->
            val added = scoreResult.pointsAdded[player.index] ?: 0
            player.copy(
                roundPoints = added,
                totalScore = player.totalScore + added
            )
        }

        val winner = HeartsRules.determineMatchWinner(scoredPlayers)
        val nextPhase = when (winner) {
            null -> HeartsPhase.ROUND_OVER
            0 -> HeartsPhase.MATCH_WIN
            else -> HeartsPhase.MATCH_LOSE
        }

        when (nextPhase) {
            HeartsPhase.MATCH_WIN -> SoundEvents.onRoundWin()
            HeartsPhase.MATCH_LOSE -> SoundEvents.onOverload()
            else -> SoundEvents.onBoutClear()
        }

        state = state.copy(
            players = scoredPlayers,
            currentTrick = emptyList(),
            leadSuit = null,
            isFirstTrick = false,
            moonShooterIndex = scoreResult.moonShooterIndex,
            lastRoundPointsAdded = scoreResult.pointsAdded,
            matchWinnerIndex = winner,
            phase = nextPhase
        )
    }

    private fun chooseBotPassCards(hand: List<ClassicCard>): List<ClassicCard> {
        // Приоритет сброса при обмене: Дама Пик, старшие Пики (A, K), старшие Червы, затем любые старшие карты
        val sortedByDanger = hand.sortedByDescending { card ->
            when {
                HeartsRules.isQueenOfSpades(card) -> 1000
                card.suit == CardSuit.SPADES && card.rank.value >= 13 -> 800 + card.rank.value
                card.suit == CardSuit.HEARTS -> 500 + card.rank.value
                else -> card.rank.value
            }
        }
        return sortedByDanger.take(3)
    }

    private fun chooseBotPlayCard(bot: HeartsPlayer, validCards: List<ClassicCard>): ClassicCard {
        if (validCards.size == 1) return validCards.first()

        val lead = state.leadSuit
        // 1. Бот ходит первым во взятку: старается зайти с самой младшей безопасной карты
        if (lead == null) {
            val nonHearts = validCards.filter { it.suit != CardSuit.HEARTS && !HeartsRules.isQueenOfSpades(it) }
            val pool = nonHearts.ifEmpty { validCards }
            return pool.minBy { it.rank.value }
        }

        // 2. Бот отвечает в ведущую масть
        val followingSuit = validCards.filter { it.suit == lead }
        if (followingSuit.isNotEmpty()) {
            val highestOnTable = state.currentTrick
                .filter { it.card.suit == lead }
                .maxOf { it.card.rank.value }

            // Стараемся «подлезть» под текущую старшую карту, чтобы не забрать взятку
            val safeUnder = followingSuit.filter { it.rank.value < highestOnTable }
            if (safeUnder.isNotEmpty()) {
                // Сбрасываем самую старшую безопасную карту (в т.ч. Q♠, если K♠ или A♠ уже на столе)
                return safeUnder.maxBy { it.rank.value }
            }

            // Если вынуждены перебить: если мы ходим последними (4-ми) и во взятке нет штрафов — смело сбрасываем самую старшую карту
            val trickHasPenalties = state.currentTrick.any { HeartsRules.isPenaltyCard(it.card) }
            if (state.currentTrick.size == 3 && !trickHasPenalties) {
                val withoutQueen = followingSuit.filterNot { HeartsRules.isQueenOfSpades(it) }
                return (withoutQueen.ifEmpty { followingSuit }).maxBy { it.rank.value }
            }

            // Иначе бьём минимально возможной старшей картой (избегая Q♠, если есть выбор)
            val withoutQueen = followingSuit.filterNot { HeartsRules.isQueenOfSpades(it) }
            return (withoutQueen.ifEmpty { followingSuit }).minBy { it.rank.value }
        }

        // 3. Ведущей масти нет — сбрасываем самые опасные штрафные карты!
        val queenOfSpades = validCards.firstOrNull { HeartsRules.isQueenOfSpades(it) }
        if (queenOfSpades != null) return queenOfSpades

        val highSpades = validCards.filter { it.suit == CardSuit.SPADES && it.rank.value >= 13 }
        if (highSpades.isNotEmpty()) return highSpades.maxBy { it.rank.value }

        val hearts = validCards.filter { it.suit == CardSuit.HEARTS }
        if (hearts.isNotEmpty()) return hearts.maxBy { it.rank.value }

        return validCards.maxBy { it.rank.value }
    }
}
