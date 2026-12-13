package games.solitaire.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import common.model.CardSuit
import common.model.ClassicCard
import games.solitaire.model.SolitaireSelection
import games.solitaire.model.SolitaireState
import games.solitaire.model.TableauCard

class SolitaireEngine {
    var state by mutableStateOf(SolitaireState())
        private set

    init {
        startNewGame()
    }

    fun startNewGame() {
        var deck = ClassicCard.buildDeck(use52Cards = true).shuffled()
        val columns = List(7) { colIdx ->
            val count = colIdx + 1
            val slice = deck.take(count)
            deck = deck.drop(count)
            slice.mapIndexed { idx, card ->
                TableauCard(card = card, isFaceUp = idx == count - 1)
            }
        }

        state = SolitaireState(
            stock = deck,
            waste = emptyList(),
            foundations = CardSuit.entries.associateWith { emptyList() },
            tableau = columns,
            selection = null,
            moves = 0,
            isWon = false
        )
        SoundEvents.onRoundStart()
    }

    fun onStockTap() {
        if (state.isWon) return
        if (state.stock.isNotEmpty()) {
            val drawn = state.stock.first()
            SoundEvents.onCardPlay()
            state = state.copy(
                stock = state.stock.drop(1),
                waste = state.waste + drawn,
                selection = null,
                moves = state.moves + 1
            )
        } else if (state.waste.isNotEmpty()) {
            SoundEvents.onBoutClear()
            state = state.copy(
                stock = state.waste.reversed(),
                waste = emptyList(),
                selection = null,
                moves = state.moves + 1
            )
        }
    }

    fun onWasteTap() {
        if (state.isWon || state.waste.isEmpty()) return
        val topWaste = state.waste.last()

        if (state.selection == SolitaireSelection.Waste) {
            if (tryAutoMoveSingleCardToFoundation(topWaste, SolitaireSelection.Waste)) return
            state = state.copy(selection = null)
        } else {
            state = state.copy(selection = SolitaireSelection.Waste)
        }
    }

    fun onFoundationTap(suit: CardSuit) {
        if (state.isWon) return
        val sel = state.selection
        if (sel != null) {
            val moved = tryMoveSelectionToFoundation(sel, suit)
            if (moved) return
        }

        val pile = state.foundations[suit].orEmpty()
        if (pile.isNotEmpty()) {
            val fSel = SolitaireSelection.Foundation(suit)
            state = state.copy(selection = if (state.selection == fSel) null else fSel)
        } else {
            state = state.copy(selection = null)
        }
    }

    fun onTableauTap(columnIndex: Int, cardIndex: Int?) {
        if (state.isWon) return
        val targetCol = state.tableau[columnIndex]
        val sel = state.selection

        if (sel != null) {
            if (sel is SolitaireSelection.Tableau && sel.columnIndex == columnIndex && sel.cardIndex == cardIndex) {
                if (cardIndex == targetCol.lastIndex) {
                    val singleCard = targetCol[cardIndex].card
                    if (tryAutoMoveSingleCardToFoundation(singleCard, sel)) return
                }
                state = state.copy(selection = null)
                return
            }

            if (tryMoveSelectionToTableau(sel, columnIndex)) {
                return
            }
        }

        if (cardIndex != null && cardIndex in targetCol.indices && targetCol[cardIndex].isFaceUp) {
            state = state.copy(selection = SolitaireSelection.Tableau(columnIndex, cardIndex))
        } else {
            state = state.copy(selection = null)
        }
    }

    fun autoFinish() {
        if (!state.canAutoFinish) return
        val completedFoundations = CardSuit.entries.associateWith { suit ->
            ClassicCard.buildDeck(use52Cards = true)
                .filter { it.suit == suit }
                .sortedBy { it.rank.value }
        }
        SoundEvents.onRoundWin()
        state = state.copy(
            foundations = completedFoundations,
            tableau = List(7) { emptyList() },
            selection = null,
            moves = state.moves + 1,
            isWon = true
        )
    }

    private fun tryAutoMoveSingleCardToFoundation(card: ClassicCard, source: SolitaireSelection): Boolean {
        return tryMoveSelectionToFoundation(source, card.suit)
    }

    private fun tryMoveSelectionToFoundation(source: SolitaireSelection, targetSuit: CardSuit): Boolean {
        val movingCard: ClassicCard = when (source) {
            SolitaireSelection.Waste -> state.waste.lastOrNull() ?: return false
            is SolitaireSelection.Foundation -> return false
            is SolitaireSelection.Tableau -> {
                val col = state.tableau[source.columnIndex]
                if (source.cardIndex != col.lastIndex) return false
                col.lastOrNull()?.card ?: return false
            }
        }

        val targetPile = state.foundations[targetSuit].orEmpty()
        if (!SolitaireRules.canMoveToFoundation(movingCard, targetSuit, targetPile)) {
            return false
        }

        var newWaste = state.waste
        var newTableau = state.tableau

        when (source) {
            SolitaireSelection.Waste -> newWaste = newWaste.dropLast(1)
            is SolitaireSelection.Tableau -> {
                newTableau = removeFromTableau(newTableau, source.columnIndex, source.cardIndex)
            }
            else -> Unit
        }

        val updatedFoundations = state.foundations.toMutableMap()
        updatedFoundations[targetSuit] = targetPile + movingCard

        val won = updatedFoundations.values.all { it.size == 13 }
        if (won) SoundEvents.onRoundWin() else SoundEvents.onCardPlay()

        state = state.copy(
            waste = newWaste,
            foundations = updatedFoundations,
            tableau = newTableau,
            selection = null,
            moves = state.moves + 1,
            isWon = won
        )
        return true
    }

    private fun tryMoveSelectionToTableau(source: SolitaireSelection, targetColIndex: Int): Boolean {
        val movingCards: List<TableauCard> = when (source) {
            SolitaireSelection.Waste -> {
                val top = state.waste.lastOrNull() ?: return false
                listOf(TableauCard(top, isFaceUp = true))
            }
            is SolitaireSelection.Foundation -> {
                val top = state.foundations[source.suit]?.lastOrNull() ?: return false
                listOf(TableauCard(top, isFaceUp = true))
            }
            is SolitaireSelection.Tableau -> {
                if (source.columnIndex == targetColIndex) return false
                val col = state.tableau[source.columnIndex]
                if (source.cardIndex !in col.indices) return false
                col.subList(source.cardIndex, col.size)
            }
        }

        val topMoving = movingCards.first().card
        val targetCol = state.tableau[targetColIndex]
        if (!SolitaireRules.canMoveToTableau(topMoving, targetCol)) {
            return false
        }

        var newWaste = state.waste
        val newFoundations = state.foundations.toMutableMap()
        var newTableau = state.tableau

        when (source) {
            SolitaireSelection.Waste -> newWaste = newWaste.dropLast(1)
            is SolitaireSelection.Foundation -> {
                newFoundations[source.suit] = newFoundations[source.suit].orEmpty().dropLast(1)
            }
            is SolitaireSelection.Tableau -> {
                newTableau = removeFromTableau(newTableau, source.columnIndex, source.cardIndex)
            }
        }

        newTableau = newTableau.mapIndexed { idx, col ->
            if (idx == targetColIndex) col + movingCards else col
        }

        SoundEvents.onCardPlay()
        state = state.copy(
            waste = newWaste,
            foundations = newFoundations,
            tableau = newTableau,
            selection = null,
            moves = state.moves + 1
        )
        return true
    }

    private fun removeFromTableau(
        tableau: List<List<TableauCard>>,
        colIndex: Int,
        fromCardIndex: Int
    ): List<List<TableauCard>> {
        return tableau.mapIndexed { idx, col ->
            if (idx != colIndex) {
                col
            } else {
                val remaining = col.take(fromCardIndex)
                if (remaining.isNotEmpty() && !remaining.last().isFaceUp) {
                    remaining.dropLast(1) + remaining.last().copy(isFaceUp = true)
                } else {
                    remaining
                }
            }
        }
    }
}
