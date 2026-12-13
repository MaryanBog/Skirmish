package games.durak.engine

import common.model.CardSuit
import common.model.ClassicCard
import model.DurakPhase
import model.DurakPlayer
import model.DurakState

object DurakRules {

    fun sortHand(cards: List<ClassicCard>, trump: CardSuit): List<ClassicCard> {
        return cards.sortedWith(
            compareBy<ClassicCard> { it.suit == trump }
                .thenBy { it.suit.ordinal }
                .thenBy { it.rank.value }
        )
    }

    fun nextActivePlayer(players: List<DurakPlayer>, fromIndex: Int, excludeIndex: Int = -1): Int {
        val n = players.size
        for (step in 1..n) {
            val idx = (fromIndex + step) % n
            if (idx != excludeIndex && !players[idx].isOut) return idx
        }
        return fromIndex
    }

    fun getValidCardsForPlayer(state: DurakState, playerIdx: Int): List<ClassicCard> {
        if (state.activePlayerIndex != playerIdx) return emptyList()
        val player = state.players.getOrNull(playerIdx) ?: return emptyList()
        if (player.isOut) return emptyList()

        return when (state.phase) {
            DurakPhase.ATTACK -> {
                val defender = state.players.getOrNull(state.defenderIndex) ?: return emptyList()
                val unbeatenCount = state.table.count { it.defense == null }
                if (state.table.size >= 6 || unbeatenCount >= defender.hand.size) return emptyList()

                if (state.table.isEmpty()) {
                    player.hand
                } else {
                    val allowedRanks = state.tableRanks
                    player.hand.filter { it.rank.value in allowedRanks }
                }
            }

            DurakPhase.DEFENSE -> {
                val target = state.table.firstOrNull { it.defense == null }?.attack ?: return emptyList()
                player.hand.filter { it.beats(target, state.trumpSuit) }
            }

            else -> emptyList()
        }
    }
}
