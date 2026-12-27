package games.skirmish.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import games.skirmish.model.CardCatalog
import games.skirmish.model.FighterCard
import games.skirmish.model.PlayerState
import games.skirmish.model.RoundEndReason
import games.skirmish.model.SkirmishGameState
import games.skirmish.model.TablePair
import games.skirmish.model.TurnPhase

class SkirmishEngine(private val random: kotlin.random.Random = kotlin.random.Random.Default) {

    internal val botTurnHistory = SkirmishBotTurnHistory()

    var state by mutableStateOf(SkirmishGameState())
        private set

    fun startNewMatch(playersCount: Int) {
        val n = playersCount.coerceIn(2, 5)
        state = SkirmishGameState(playersCount = n, players = Array(n) { PlayerState(it, it == 0) })
        startRound(roundNumber = 1, startingAttacker = 0)
    }

    fun startNextRound() {
        val s = state
        val nextStarter = (s.attackerIndex + 1) % s.playersCount
        state = s.copy(players = Array(s.playersCount) { s.players[it].copy(hand = emptyArray(), lastRoundCredits = 0) })
        startRound(roundNumber = s.roundNumber + 1, startingAttacker = nextStarter)
    }

    private fun startRound(roundNumber: Int, startingAttacker: Int) {
        botTurnHistory.reset()
        val n = state.playersCount
        val shuffled = CardCatalog.allCards.shuffled(random)
        val playableSize = n * 7 * 3
        val playable = shuffled.take(playableSize)
        val unused = shuffled.drop(playableSize)

        val trumpCard = unused.asReversed().firstOrNull { it.faction.isPlayableTrump }
            ?: playable.last { it.faction.isPlayableTrump }
        val trump = trumpCard.faction

        val drawList = playable.toMutableList()
        val dealt = Array(n) { i ->
            val sorted = List(7) { drawList.removeAt(0) }
                .sortedWith(compareBy({ it.faction == trump }, { it.faction.ordinal }, { it.power }))
                .toTypedArray()
            state.players[i].copy(hand = sorted)
        }

        val attacker = startingAttacker % n
        state = SkirmishGameState(
            playersCount = n,
            players = dealt,
            drawPile = drawList.toTypedArray(),
            trumpFaction = trump,
            trumpBottomCard = trumpCard,
            attackerIndex = attacker,
            defenderIndex = (attacker + 1) % n,
            activePlayerIndex = attacker,
            roundNumber = roundNumber
        )
        SoundEvents.onRoundStart()
    }

    fun getValidCardsForActivePlayer(): Array<FighterCard> {
        val s = state
        val player = s.activePlayer ?: return emptyArray()
        return when (s.phase) {
            TurnPhase.ATTACK -> player.hand
            TurnPhase.DEFENSE -> {
                val target = s.table.firstOrNull { it.defense == null }?.attack ?: return emptyArray()
                player.hand.filter { SkirmishRules.canBeat(target, it, s.trumpFaction) }.toTypedArray()
            }
            TurnPhase.THROW_IN -> player.hand.filter { SkirmishRules.canThrowIn(it, s) }.toTypedArray()
            TurnPhase.BOUT_CLEANUP, TurnPhase.ROUND_OVER -> emptyArray()
        }
    }

    fun playCard(card: FighterCard) {
        val s = state
        val activeIdx = s.activePlayerIndex
        val player = s.players.getOrNull(activeIdx) ?: return
        if (card !in player.hand) return

        when (s.phase) {
            TurnPhase.ATTACK -> {
                if (activeIdx != s.attackerIndex || s.table.isNotEmpty()) return
                replacePlayerHand(activeIdx, player.hand.filter { it != card }.toTypedArray())
                SoundEvents.onCardPlay()
                state = state.copy(table = arrayOf(TablePair(card)), phase = TurnPhase.DEFENSE, activePlayerIndex = s.defenderIndex)
            }
            TurnPhase.DEFENSE -> {
                if (activeIdx != s.defenderIndex) return
                val pairIdx = s.table.indexOfFirst { it.defense == null }
                if (pairIdx == -1 || !SkirmishRules.canBeat(s.table[pairIdx].attack, card, s.trumpFaction)) return

                val updatedTable = s.table.copyOf().apply { this[pairIdx] = this[pairIdx].copy(defense = card) }
                replacePlayerHand(activeIdx, player.hand.filter { it != card }.toTypedArray())
                SoundEvents.onCardPlay()
                state = state.copy(table = updatedTable)

                if (state.players[activeIdx].hand.isEmpty() && state.drawPile.isEmpty()) {
                    finishByEmptyHand(activeIdx)
                    return
                }
                if (updatedTable.size >= 5) {
                    finishBout()
                    return
                }

                val queue = SkirmishRules.buildThrowInQueue(s.playersCount, s.attackerIndex, s.defenderIndex)
                val next = SkirmishRules.findNextEligibleThrower(state, queue)
                if (next != null) {
                    state = state.copy(phase = TurnPhase.THROW_IN, activePlayerIndex = next, throwInQueue = queue.dropWhile { it != next }.drop(1).toIntArray())
                } else {
                    finishBout()
                }
            }
            TurnPhase.THROW_IN -> {
                if (!SkirmishRules.canThrowIn(card, s)) return
                replacePlayerHand(activeIdx, player.hand.filter { it != card }.toTypedArray())
                SoundEvents.onCardPlay()
                state = state.copy(table = s.table + TablePair(card), phase = TurnPhase.DEFENSE, activePlayerIndex = s.defenderIndex)
            }
            TurnPhase.BOUT_CLEANUP, TurnPhase.ROUND_OVER -> Unit
        }
    }

    fun defenderTakeCards() {
        val s = state
        if (s.phase != TurnPhase.DEFENSE) return
        val defIdx = s.defenderIndex
        val cards = s.table.flatMap { listOfNotNull(it.attack, it.defense) }
        val newHand = (s.players[defIdx].hand.toList() + cards)
            .sortedWith(compareBy({ it.faction == s.trumpFaction }, { it.faction.ordinal }, { it.power }))
            .toTypedArray()

        replacePlayerHand(defIdx, newHand)
        SoundEvents.onTakeCards()
        state = state.copy(table = emptyArray(), throwInQueue = intArrayOf())

        if (newHand.size >= 14) {
            finishByOverload(defIdx)
            return
        }
        drawCards()
        if (checkEmptyVictory()) return

        val nextAttacker = (defIdx + 1) % state.playersCount
        state = state.copy(phase = TurnPhase.ATTACK, attackerIndex = nextAttacker, defenderIndex = (nextAttacker + 1) % state.playersCount, activePlayerIndex = nextAttacker)
    }

    fun passThrowIn() {
        val s = state
        if (s.phase != TurnPhase.THROW_IN) return
        val next = SkirmishRules.findNextEligibleThrower(s, s.throwInQueue)
        if (next != null) {
            state = state.copy(activePlayerIndex = next, throwInQueue = s.throwInQueue.dropWhile { it != next }.drop(1).toIntArray())
        } else {
            finishBout()
        }
    }

    private fun finishBout() {
        state = state.copy(phase = TurnPhase.BOUT_CLEANUP, throwInQueue = intArrayOf())
    }

    fun completeBoutCleanup() {
        val s = state
        if (s.phase != TurnPhase.BOUT_CLEANUP) return
        SoundEvents.onBoutClear()
        val discard = s.table.flatMap { listOfNotNull(it.attack, it.defense) }.toTypedArray()
        state = s.copy(table = emptyArray(), discardPile = s.discardPile + discard)
        drawCards()
        if (checkEmptyVictory()) return

        val nextAttacker = state.defenderIndex
        state = state.copy(phase = TurnPhase.ATTACK, attackerIndex = nextAttacker, defenderIndex = (nextAttacker + 1) % state.playersCount, activePlayerIndex = nextAttacker)
    }

    private fun drawCards() {
        val s = state
        if (s.drawPile.isEmpty()) return
        val deck = s.drawPile.toMutableList()
        val updated = s.players.copyOf()
        for (offset in 0 until s.playersCount) {
            val idx = (s.attackerIndex + offset) % s.playersCount
            val hand = updated[idx].hand.toMutableList()
            while (hand.size < 7 && deck.isNotEmpty()) hand.add(deck.removeAt(0))
            updated[idx] = updated[idx].copy(hand = hand.sortedWith(compareBy({ it.faction == s.trumpFaction }, { it.faction.ordinal }, { it.power })).toTypedArray())
        }
        state = state.copy(players = updated, drawPile = deck.toTypedArray())
    }

    private fun checkEmptyVictory(): Boolean {
        val s = state
        for (offset in 0 until s.playersCount) {
            val idx = (s.attackerIndex + offset) % s.playersCount
            if (s.players[idx].hand.isEmpty()) {
                finishByEmptyHand(idx)
                return true
            }
        }
        return false
    }

    private fun finishByOverload(loserIndex: Int) {
        SoundEvents.onOverload()
        val s = state
        val scored = Array(s.playersCount) { i ->
            val earned = if (i == loserIndex) 0 else s.players[i].hand.sumOf { it.power }
            s.players[i].copy(lastRoundCredits = earned, totalCredits = s.players[i].totalCredits + earned)
        }
        state = s.copy(
            players = scored,
            phase = TurnPhase.ROUND_OVER,
            roundEndReason = RoundEndReason.OVERLOAD_14,
            winnerOrLoserIndex = loserIndex,
            matchWinnerIndex = findMatchWinner(scored)
        )
    }

    private fun finishByEmptyHand(winnerIndex: Int) {
        SoundEvents.onRoundWin()
        val s = state
        val totalPower = s.players.filter { it.index != winnerIndex }.sumOf { p -> p.hand.sumOf { it.power } }
        val scored = Array(s.playersCount) { i ->
            val earned = if (i == winnerIndex) totalPower else 0
            s.players[i].copy(lastRoundCredits = earned, totalCredits = s.players[i].totalCredits + earned)
        }
        state = s.copy(
            players = scored,
            phase = TurnPhase.ROUND_OVER,
            roundEndReason = RoundEndReason.FIRST_EMPTY_HAND,
            winnerOrLoserIndex = winnerIndex,
            matchWinnerIndex = findMatchWinner(scored)
        )
    }

    private fun findMatchWinner(players: Array<PlayerState>): Int? {
        val leaders = players.filter { it.totalCredits >= 5000 }
        if (leaders.isEmpty()) return null
        val topScore = leaders.maxOf { it.totalCredits }
        val topPlayers = leaders.filter { it.totalCredits == topScore }
        return if (topPlayers.size == 1) topPlayers.first().index else null
    }

    private fun replacePlayerHand(index: Int, newHand: Array<FighterCard>) {
        val updated = state.players.copyOf()
        updated[index] = updated[index].copy(hand = newHand)
        state = state.copy(players = updated)
    }
}