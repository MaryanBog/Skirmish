package games.skirmish.engine

import games.skirmish.model.Faction
import games.skirmish.model.FighterCard
import games.skirmish.model.SkirmishGameState

object SkirmishRules {

    fun canBeat(attackCard: FighterCard, defenseCard: FighterCard, trump: Faction): Boolean {
        val attackIsTrump = attackCard.faction == trump
        val defenseIsTrump = defenseCard.faction == trump
        if (attackIsTrump) return defenseIsTrump && defenseCard.power > attackCard.power
        if (defenseIsTrump) return true
        if (defenseCard.faction == attackCard.faction && defenseCard.power > attackCard.power) return true
        if (defenseCard.faction == Faction.NEUTRAL && defenseCard.power > attackCard.power) return true
        return false
    }

    fun canThrowIn(card: FighterCard, state: SkirmishGameState): Boolean {
        if (state.table.isEmpty() || state.table.size >= 5) return false
        for (pair in state.table) {
            if (pair.attack.faction == card.faction) return true
            if (pair.defense?.faction == card.faction) return true
        }
        return false
    }

    fun buildThrowInQueue(playersCount: Int, attackerIndex: Int, defenderIndex: Int): IntArray {
        val list = mutableListOf<Int>()
        for (step in 0 until playersCount) {
            val idx = (attackerIndex + step) % playersCount
            if (idx != defenderIndex) list.add(idx)
        }
        return list.toIntArray()
    }

    fun findNextEligibleThrower(state: SkirmishGameState, queue: IntArray): Int? {
        if (state.table.isEmpty() || state.table.size >= 5) return null
        for (idx in queue) {
            if (state.players[idx].hand.any { canThrowIn(it, state) }) return idx
        }
        return null
    }
}
