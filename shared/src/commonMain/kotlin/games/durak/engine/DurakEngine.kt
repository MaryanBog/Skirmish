package games.durak.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import common.model.ClassicCard
import model.DurakBoutPair
import model.DurakPhase
import model.DurakPlayer
import model.DurakState

class DurakEngine(private val random: kotlin.random.Random = kotlin.random.Random.Default) {
    var state by mutableStateOf(DurakState())
        private set

    fun startNewGame(playerCount: Int = state.playerCount, use52Cards: Boolean = state.use52Cards) {
        val count = playerCount.coerceIn(2, 4)
        val shuffled = ClassicCard.buildDeck(use52Cards).shuffled(random).toMutableList()

        val bottomTrump = shuffled.last()
        val trump = bottomTrump.suit

        val playersList = (0 until count).map { idx ->
            val dealt = shuffled.take(6)
            shuffled.subList(0, 6).clear()
            DurakPlayer(
                index = idx,
                isHuman = idx == 0,
                hand = DurakRules.sortHand(dealt, trump),
                isOut = false
            )
        }

        val starter = playersList.minByOrNull { p ->
            p.hand.filter { it.suit == trump }.minOfOrNull { it.rank.value } ?: 99
        }?.index ?: 0

        val defender = DurakRules.nextActivePlayer(playersList, starter)

        state = DurakState(
            playerCount = count,
            use52Cards = use52Cards,
            players = playersList,
            deck = shuffled,
            trumpCard = bottomTrump,
            trumpSuit = trump,
            attackerIndex = starter,
            defenderIndex = defender,
            activeThrowerIndex = starter
        )
        SoundEvents.onRoundStart()
    }

    fun getValidCardsForHuman(): List<ClassicCard> = DurakRules.getValidCardsForPlayer(state, 0)

    fun playHumanCard(card: ClassicCard) {
        if (card !in getValidCardsForHuman()) return
        playCardForPlayer(0, card)
    }

    fun humanPassAttack() {
        val s = state
        if (s.phase != DurakPhase.ATTACK || s.activeThrowerIndex != 0 || s.table.isEmpty()) return
        passThrowInForPlayer(0)
    }

    fun humanTakeCards() {
        val s = state
        if (s.phase != DurakPhase.DEFENSE || s.defenderIndex != 0) return
        SoundEvents.onTakeCards()
        startTakingPhase(s, defenderIdx = 0)
    }

    fun performBotStep() {
        val s = state
        if (s.isHumanTurn || s.phase == DurakPhase.BOUT_CLEANUP || s.phase == DurakPhase.GAME_OVER) return

        val botIdx = s.activePlayerIndex
        val bot = s.players.getOrNull(botIdx) ?: return
        if (bot.isHuman || bot.isOut) return

        val chosenCard = DurakBot.chooseCard(s, botIdx)
        when (s.phase) {
            DurakPhase.ATTACK -> {
                if (chosenCard != null) playCardForPlayer(botIdx, chosenCard)
                else passThrowInForPlayer(botIdx)
            }
            DurakPhase.DEFENSE -> {
                if (chosenCard != null) {
                    playCardForPlayer(botIdx, chosenCard)
                } else {
                    SoundEvents.onTakeCards()
                    startTakingPhase(s, defenderIdx = botIdx)
                }
            }
            else -> Unit
        }
    }

    private fun startTakingPhase(s: DurakState, defenderIdx: Int) {
        val startThrower = if (!s.players[s.attackerIndex].isOut) {
            s.attackerIndex
        } else {
            DurakRules.nextActivePlayer(s.players, s.attackerIndex, excludeIndex = defenderIdx)
        }
        state = s.copy(
            defenderTaking = true,
            phase = DurakPhase.ATTACK,
            activeThrowerIndex = startThrower,
            passedThrowers = emptySet()
        )
    }

    private fun playCardForPlayer(playerIdx: Int, card: ClassicCard) {
        val s = state
        val player = s.players.getOrNull(playerIdx) ?: return

        when (s.phase) {
            DurakPhase.ATTACK -> {
                val updatedPlayers = s.players.toMutableList().apply {
                    set(playerIdx, player.copy(hand = player.hand - card))
                }
                val newTable = s.table + DurakBoutPair(attack = card)
                SoundEvents.onCardPlay()

                val nextState = s.copy(
                    players = updatedPlayers,
                    table = newTable,
                    passedThrowers = emptySet(),
                    phase = if (s.defenderTaking) DurakPhase.ATTACK else DurakPhase.DEFENSE
                )

                if (s.defenderTaking) advanceThrowerOrCleanup(nextState)
                else state = nextState
            }

            DurakPhase.DEFENSE -> {
                val pairIdx = s.table.indexOfFirst { it.defense == null }
                if (pairIdx == -1) return

                val updatedPair = s.table[pairIdx].copy(defense = card)
                val newTable = s.table.toMutableList().apply { set(pairIdx, updatedPair) }
                val updatedHand = player.hand - card
                val updatedPlayers = s.players.toMutableList().apply {
                    set(playerIdx, player.copy(hand = updatedHand))
                }
                SoundEvents.onCardPlay()

                if (s.deck.isEmpty() && updatedHand.isEmpty()) {
                    val markOut = updatedPlayers.toMutableList().apply {
                        set(playerIdx, updatedPlayers[playerIdx].copy(isOut = true))
                    }
                    val firstOut = s.firstOutIndex ?: playerIdx
                    if (checkIfGameOver(markOut, firstOut, newTable)) return
                    SoundEvents.onBoutClear()
                    state = s.copy(
                        players = markOut,
                        table = newTable,
                        phase = DurakPhase.BOUT_CLEANUP,
                        defenderTaking = false,
                        firstOutIndex = firstOut
                    )
                    return
                }

                val startThrower = if (!updatedPlayers[s.attackerIndex].isOut) {
                    s.attackerIndex
                } else {
                    DurakRules.nextActivePlayer(updatedPlayers, s.attackerIndex, excludeIndex = s.defenderIndex)
                }

                state = s.copy(
                    players = updatedPlayers,
                    table = newTable,
                    activeThrowerIndex = startThrower,
                    passedThrowers = emptySet(),
                    phase = DurakPhase.ATTACK
                )
            }

            else -> Unit
        }
    }

    private fun passThrowInForPlayer(playerIdx: Int) {
        val updatedState = state.copy(passedThrowers = state.passedThrowers + playerIdx)
        advanceThrowerOrCleanup(updatedState)
    }

    private fun advanceThrowerOrCleanup(s: DurakState) {
        val defender = s.players[s.defenderIndex]
        val unbeaten = s.table.count { it.defense == null }
        val canAddMore = s.table.size < 6 && unbeaten < defender.hand.size
        val eligibleThrowers = s.players.filter { !it.isOut && it.index != s.defenderIndex }.map { it.index }

        if (!canAddMore || eligibleThrowers.all { it in s.passedThrowers }) {
            if (!s.defenderTaking) SoundEvents.onBoutClear()
            state = s.copy(phase = DurakPhase.BOUT_CLEANUP)
            return
        }

        var candidate = s.activeThrowerIndex
        for (i in 1..s.players.size) {
            val next = (s.activeThrowerIndex + i) % s.players.size
            if (next in eligibleThrowers && next !in s.passedThrowers) {
                candidate = next
                break
            }
        }
        state = s.copy(activeThrowerIndex = candidate)
    }

    fun completeBoutCleanup() {
        val s = state
        if (s.phase != DurakPhase.BOUT_CLEANUP) return

        val tableCards = s.table.flatMap { listOfNotNull(it.attack, it.defense) }
        val updatedPlayers = s.players.map { it.copy(hand = it.hand.toMutableList()) }.toMutableList()
        var nextDiscard = s.discardCount

        if (s.defenderTaking) {
            val def = updatedPlayers[s.defenderIndex]
            updatedPlayers[s.defenderIndex] = def.copy(hand = def.hand + tableCards)
        } else {
            nextDiscard += tableCards.size
        }

        val remainingDeck = s.deck.toMutableList()
        val drawOrder = buildList {
            add(s.attackerIndex)
            for (step in 1 until s.players.size) {
                val idx = (s.attackerIndex + step) % s.players.size
                if (idx != s.defenderIndex) add(idx)
            }
            add(s.defenderIndex)
        }

        for (idx in drawOrder) {
            val p = updatedPlayers[idx]
            if (p.isOut) continue
            val hand = p.hand.toMutableList()
            while (hand.size < 6 && remainingDeck.isNotEmpty()) {
                hand.add(remainingDeck.removeAt(0))
            }
            updatedPlayers[idx] = p.copy(hand = DurakRules.sortHand(hand, s.trumpSuit))
        }

        var firstOut = s.firstOutIndex
        if (remainingDeck.isEmpty()) {
            for (idx in drawOrder) {
                val p = updatedPlayers[idx]
                if (!p.isOut && p.hand.isEmpty()) {
                    updatedPlayers[idx] = p.copy(isOut = true)
                    if (firstOut == null) firstOut = idx
                }
            }
        }

        if (checkIfGameOver(updatedPlayers, firstOut, emptyList(), remainingDeck, nextDiscard)) return

        val nextAttacker = if (!s.defenderTaking && !updatedPlayers[s.defenderIndex].isOut) {
            s.defenderIndex
        } else {
            DurakRules.nextActivePlayer(updatedPlayers, s.defenderIndex)
        }
        val nextDefender = DurakRules.nextActivePlayer(updatedPlayers, nextAttacker)

        state = s.copy(
            players = updatedPlayers,
            deck = remainingDeck,
            table = emptyList(),
            attackerIndex = nextAttacker,
            defenderIndex = nextDefender,
            activeThrowerIndex = nextAttacker,
            passedThrowers = emptySet(),
            phase = DurakPhase.ATTACK,
            defenderTaking = false,
            discardCount = nextDiscard,
            firstOutIndex = firstOut
        )
    }

    private fun checkIfGameOver(
        players: List<DurakPlayer>,
        firstOut: Int?,
        table: List<DurakBoutPair>,
        deck: List<ClassicCard> = state.deck,
        discardCount: Int = state.discardCount
    ): Boolean {
        val stillPlaying = players.filter { !it.isOut }
        if (stillPlaying.size <= 1) {
            val loser = stillPlaying.firstOrNull()?.index
            if (firstOut == 0) SoundEvents.onRoundWin()
            state = state.copy(
                players = players,
                deck = deck,
                table = table,
                discardCount = discardCount,
                phase = DurakPhase.GAME_OVER,
                defenderTaking = false,
                loserIndex = loser,
                firstOutIndex = firstOut
            )
            return true
        }
        return false
    }
}
