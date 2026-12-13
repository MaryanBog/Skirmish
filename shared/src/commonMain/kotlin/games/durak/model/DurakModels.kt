package model

import common.model.CardSuit
import common.model.ClassicCard

data class DurakPlayer(
    val index: Int,
    val isHuman: Boolean,
    val hand: List<ClassicCard> = emptyList(),
    val isOut: Boolean = false
)

data class DurakBoutPair(
    val attack: ClassicCard,
    val defense: ClassicCard? = null
)

enum class DurakPhase {
    ATTACK,       // Первый ход атакующего или подкидывание по кругу
    DEFENSE,      // Защищающийся отбивает карту
    BOUT_CLEANUP, // Пауза перед сбросом в отбой или взятием карт
    GAME_OVER     // Остался один проигравший (Дурак)
}

data class DurakState(
    val playerCount: Int = 2,
    val use52Cards: Boolean = true,
    val players: List<DurakPlayer> = emptyList(),
    val deck: List<ClassicCard> = emptyList(),
    val trumpCard: ClassicCard? = null,
    val trumpSuit: CardSuit = CardSuit.HEARTS,
    val table: List<DurakBoutPair> = emptyList(),
    val attackerIndex: Int = 0,
    val defenderIndex: Int = 1,
    val activeThrowerIndex: Int = 0,
    val passedThrowers: Set<Int> = emptySet(),
    val phase: DurakPhase = DurakPhase.ATTACK,
    val defenderTaking: Boolean = false,
    val discardCount: Int = 0,
    val loserIndex: Int? = null,
    val firstOutIndex: Int? = null
) {
    val activePlayerIndex: Int
        get() = when (phase) {
            DurakPhase.ATTACK -> activeThrowerIndex
            DurakPhase.DEFENSE -> defenderIndex
            else -> -1
        }

    val isHumanTurn: Boolean
        get() = activePlayerIndex == 0 && (phase == DurakPhase.ATTACK || phase == DurakPhase.DEFENSE)

    val allCardsBeaten: Boolean
        get() = table.isNotEmpty() && table.all { it.defense != null }

    val tableRanks: Set<Int>
        get() = buildSet {
            table.forEach { pair ->
                add(pair.attack.rank.value)
                pair.defense?.let { add(it.rank.value) }
            }
        }
}
