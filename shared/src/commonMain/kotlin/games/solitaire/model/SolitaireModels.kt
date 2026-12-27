package games.solitaire.model

import common.model.CardSuit
import common.model.ClassicCard

data class TableauCard(
    val card: ClassicCard,
    val isFaceUp: Boolean
)

sealed interface SolitaireSelection {
    data object Stock : SolitaireSelection
    data object Waste : SolitaireSelection
    data class Foundation(val suit: CardSuit) : SolitaireSelection
    data class Tableau(val columnIndex: Int, val cardIndex: Int) : SolitaireSelection
}

data class SolitaireState(
    val stock: List<ClassicCard> = emptyList(),
    val waste: List<ClassicCard> = emptyList(),
    val foundations: Map<CardSuit, List<ClassicCard>> = CardSuit.entries.associateWith { emptyList() },
    val tableau: List<List<TableauCard>> = List(7) { emptyList() },
    val selection: SolitaireSelection? = null,
    val moves: Int = 0,
    val isWon: Boolean = false
) {
    val canAutoFinish: Boolean
        get() = !isWon &&
                stock.isEmpty() &&
                waste.isEmpty() &&
                tableau.all { col -> col.all { it.isFaceUp } }
}
