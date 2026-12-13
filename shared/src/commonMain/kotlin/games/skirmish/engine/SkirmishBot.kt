package games.skirmish.engine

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

        fun shufflePersonas() {
            activePersonas = BotArchetype.entries.shuffled()
        }

        fun forPlayerIndex(index: Int): BotArchetype {
            val slot = (index - 1).coerceIn(0, activePersonas.lastIndex)
            return activePersonas[slot]
        }
    }
}

object SkirmishBot {

    fun shufflePersonas() {
        BotArchetype.shufflePersonas()
    }

    fun chooseCardOrPass(engine: SkirmishEngine) {
        val s = engine.state
        if (s.isHumanTurn || s.phase == TurnPhase.BOUT_CLEANUP || s.phase == TurnPhase.ROUND_OVER) return
        val activeIdx = s.activePlayerIndex
        val archetype = BotArchetype.forPlayerIndex(activeIdx)

        when (s.phase) {
            TurnPhase.ATTACK -> chooseAttack(engine, s, activeIdx, archetype)
            TurnPhase.DEFENSE -> chooseDefense(engine, s, activeIdx, archetype)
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

        val choice = hand.minByOrNull { card ->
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
        if (choice != null) engine.playCard(choice)
    }

    private fun chooseDefense(
        engine: SkirmishEngine,
        s: SkirmishGameState,
        botIdx: Int,
        archetype: BotArchetype
    ) {
        val valid = engine.getValidCardsForActivePlayer()
        if (valid.isEmpty()) {
            engine.defenderTakeCards()
            return
        }

        val botHandSize = s.players.getOrNull(botIdx)?.hand?.size ?: 0
        var tableCardsCount = 0
        for (pair in s.table) {
            tableCardsCount += if (pair.defense != null) 2 else 1
        }
        val targetCard = s.table.firstOrNull { it.defense == null }?.attack

        val wouldOverloadIfTaken = (botHandSize + tableCardsCount) !in 0..11
        if (archetype == BotArchetype.TACTICIAN && s.drawPile.size !in 0..10 && !wouldOverloadIfTaken) {
            val cheapest = valid.minByOrNull { it.power }
            if (cheapest != null && (cheapest.faction == s.trumpFaction || cheapest.isEpic) && tableCardsCount in 0..2) {
                engine.defenderTakeCards()
                return
            }
        }

        val choice = valid.minByOrNull { card ->
            val isTrump = card.faction == s.trumpFaction
            val trumpPenalty = if (isTrump) 4500 else 0
            val epicPenalty = if (card.isEpic) 9000 else 0
            val newFactionPenalty = if (archetype == BotArchetype.TACTICIAN && targetCard != null && card.faction != targetCard.faction) 40 else 0
            trumpPenalty + epicPenalty + newFactionPenalty + card.power
        }

        if (choice != null) engine.playCard(choice) else engine.defenderTakeCards()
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

        val choice = candidates.minByOrNull { it.power }
        if (choice != null) engine.playCard(choice) else engine.passThrowIn()
    }
}
