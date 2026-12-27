package games.skirmish.engine

import games.skirmish.model.FighterCard
import games.skirmish.model.SkirmishGameState
import games.skirmish.model.TurnPhase
import org.jetbrains.compose.resources.StringResource
import skirmish.shared.generated.resources.*

enum class BotArchetype(
    val fullNameRes: StringResource,
    val shortNameRes: StringResource
) {
    TACTICIAN(Res.string.bot_name_1, Res.string.bot_short_1),
    TRAPPER(Res.string.bot_name_2, Res.string.bot_short_2),
    BERSERKER(Res.string.bot_name_3, Res.string.bot_short_3),
    TRICKSTER(Res.string.bot_name_4, Res.string.bot_short_4);

    companion object {
        private var activePersonas = BotArchetype.entries.shuffled()

        fun shufflePersonas(random: kotlin.random.Random = kotlin.random.Random.Default) {
            activePersonas = BotArchetype.entries.shuffled(random)
        }

        fun forPlayerIndex(index: Int): BotArchetype {
            val slot = (index - 1).coerceIn(0, activePersonas.lastIndex)
            return activePersonas[slot]
        }
    }
}

// Keep each round's bot choices separate from other matches and from the rules.
internal class SkirmishBotTurnHistory {
    private data class Position(
        val phase: TurnPhase,
        val active: Int,
        val attacker: Int,
        val defender: Int,
        val defenderHandSize: Int,
        val trump: games.skirmish.model.Faction,
        val archetype: BotArchetype,
        val hand: List<String>,
        val table: List<Pair<String, String?>>,
        val queue: List<Int>
    )

    private var deckSize = -1
    private var discardSize = -1
    private var stagnantDecisions = 0
    private var variation = 0x1234abcd
    private val nextChoice = linkedMapOf<Position, Int>()

    fun reset() {
        nextChoice.clear()
        deckSize = -1
        discardSize = -1
        stagnantDecisions = 0
        variation = 0x1234abcd
    }

    fun choose(s: SkirmishGameState, archetype: BotArchetype, options: List<FighterCard?>): FighterCard? {
        if (options.size <= 1) return options.firstOrNull()
        if (deckSize != s.drawPile.size || discardSize != s.discardPile.size) {
            nextChoice.clear()
            deckSize = s.drawPile.size
            discardSize = s.discardPile.size
            stagnantDecisions = 0
        }
        // Saturate: this is a finite strategy state, not an ever-growing counter.
        val stagnationLimit = if (s.drawPile.size <= 6) 8 else 12
        stagnantDecisions = (stagnantDecisions + 1).coerceAtMost(stagnationLimit)
        val position = Position(s.phase, s.activePlayerIndex, s.attackerIndex, s.defenderIndex,
            s.players[s.defenderIndex].hand.size, s.trumpFaction, archetype,
            s.activePlayer!!.hand.map { it.id }, s.table.map { it.attack.id to it.defense?.id },
            s.throwInQueue.toList())
        val tried = nextChoice[position] ?: 0
        val index = if (tried >= options.size || (tried == 0 && stagnantDecisions >= stagnationLimit)) {
            // Change the opening choice during long stretches without drawing or discarding.
            // A deterministic, round-local sequence avoids bots rotating in lockstep.
            variation = variation * 1664525 + 1013904223
            (variation ushr 1) % options.size
        } else tried
        if (position !in nextChoice && nextChoice.size >= 256) {
            nextChoice.remove(nextChoice.keys.first())
        }
        nextChoice[position] = (tried + 1).coerceAtMost(options.size)
        return options[index]
    }

    // The regression key includes finite policy state and eviction order.
    fun snapshot(): List<Any> = listOf(deckSize, discardSize, stagnantDecisions, variation, nextChoice.toList())
}

object SkirmishBot {

    fun shufflePersonas(random: kotlin.random.Random = kotlin.random.Random.Default) {
        BotArchetype.shufflePersonas(random)
    }

    fun chooseCardOrPass(engine: SkirmishEngine) {
        val s = engine.state
        if (s.isHumanTurn || s.phase == TurnPhase.BOUT_CLEANUP || s.phase == TurnPhase.ROUND_OVER) return
        val activeIdx = s.activePlayerIndex
        val archetype = BotArchetype.forPlayerIndex(activeIdx)

        when (s.phase) {
            TurnPhase.ATTACK -> chooseAttack(engine, s, activeIdx, archetype)
            TurnPhase.DEFENSE -> chooseDefense(engine, s, archetype)
            TurnPhase.THROW_IN -> chooseThrowIn(engine, s, activeIdx, archetype)
            TurnPhase.BOUT_CLEANUP, TurnPhase.ROUND_OVER -> Unit
        }
    }

    private fun chooseAttack(
        engine: SkirmishEngine,
        s: SkirmishGameState,
        botIdx: Int,
        archetype: BotArchetype
    ) {
        val hand = s.players.getOrNull(botIdx)?.hand ?: return
        if (hand.isEmpty()) return

        val defender = s.players.getOrNull(s.defenderIndex)
        val defSize = defender?.hand?.size ?: 0
        val defenderNearOverload = defSize !in 0..9
        val factionCounts = hand.groupingBy { it.faction }.eachCount()

        // Prefer attacks that can force progress when hands are already full.
        // Do not inspect the opponent's hidden cards.
        val ranked = if (s.drawPile.isNotEmpty() && hand.size > 7 && defSize > 7) {
            hand.sortedByDescending { card ->
                (if (card.faction == s.trumpFaction) 10000 else 0) + card.power
            }
        } else hand.sortedBy { card ->
            val isTrump = card.faction == s.trumpFaction
            val sameFactionBonus = (factionCounts[card.faction] ?: 1) * 35

            when (archetype) {
                BotArchetype.TRAPPER -> {
                    val trumpPenalty = if (isTrump) 8000 else 0
                    val epicPenalty = if (card.isEpic) 15000 else 0
                    trumpPenalty + epicPenalty + card.power - sameFactionBonus * 2
                }
                BotArchetype.BERSERKER -> {
                    val trumpPenalty = if (isTrump) 6000 else 0
                    val epicPenalty = if (card.isEpic) 12000 else 0
                    val pressureBonus = if (!isTrump && card.power in 85..145) -60 else 0
                    trumpPenalty + epicPenalty + card.power + pressureBonus
                }
                BotArchetype.TACTICIAN, BotArchetype.TRICKSTER -> {
                    val endgame = s.drawPile.size in 0..6 || defenderNearOverload
                    val trumpPenalty = if (isTrump && !endgame) 10000 else 0
                    val epicPenalty = if (card.isEpic && !endgame) 15000 else 0
                    trumpPenalty + epicPenalty + card.power - sameFactionBonus
                }
            }
        }
        engine.botTurnHistory.choose(s, archetype, ranked)?.let(engine::playCard)
    }

    private fun chooseDefense(
        engine: SkirmishEngine,
        s: SkirmishGameState,
        archetype: BotArchetype
    ) {
        val valid = engine.getValidCardsForActivePlayer()
        if (valid.isEmpty()) {
            engine.defenderTakeCards()
            return
        }

        val targetCard = s.table.firstOrNull { it.defense == null }?.attack

        val ranked = valid.sortedBy { card ->
            val isTrump = card.faction == s.trumpFaction
            val trumpPenalty = if (isTrump) 4500 else 0
            val epicPenalty = if (card.isEpic) 9000 else 0
            val newFactionPenalty = if (archetype == BotArchetype.TACTICIAN && targetCard != null && card.faction != targetCard.faction) 40 else 0
            trumpPenalty + epicPenalty + newFactionPenalty + card.power
        }

        engine.botTurnHistory.choose(s, archetype, ranked)?.let(engine::playCard) ?: engine.defenderTakeCards()
    }

    private fun chooseThrowIn(
        engine: SkirmishEngine,
        s: SkirmishGameState,
        botIdx: Int,
        archetype: BotArchetype
    ) {
        val valid = engine.getValidCardsForActivePlayer()
        if (valid.isEmpty()) {
            engine.passThrowIn()
            return
        }

        val defenderHandSize = s.players.getOrNull(s.defenderIndex)?.hand?.size ?: 0
        val tableCards = s.table.size
        val killShotOverload = (defenderHandSize + (tableCards * 2)) !in 0..12

        val maxSafePower = when {
            killShotOverload -> 999
            archetype == BotArchetype.TRAPPER && defenderHandSize !in 0..8 -> 220
            archetype == BotArchetype.BERSERKER -> 140
            archetype == BotArchetype.TRICKSTER -> 125
            else -> 105
        }

        val candidates = valid.filter { card ->
            if (killShotOverload) !card.isEpic
            else card.faction != s.trumpFaction && !card.isEpic && card.power in 0..maxSafePower
        }

        val preferred = candidates.sortedBy { it.power }.firstOrNull()
        val alternatives = valid.filter { it != preferred }.sortedBy { it.power }
        val options = listOf(preferred) + alternatives + if (preferred != null) listOf(null) else emptyList()
        val choice = engine.botTurnHistory.choose(s, archetype, options)
        if (choice != null) engine.playCard(choice) else engine.passThrowIn()
    }
}
