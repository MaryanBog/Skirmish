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

class SolitaireEngine private constructor(
    initialState: SolitaireState?,
    private val waitForAutoFinishStep: suspend () -> Unit
) {
    constructor() : this(null, { kotlinx.coroutines.delay(100) })
    internal constructor(initialState: SolitaireState) : this(initialState, {})

    var state by mutableStateOf(initialState ?: SolitaireState())
        private set

    var isAutoFinishing by mutableStateOf(false)
        private set

    init {
        if (initialState == null) startNewGame()
    }

    fun startNewGame() {
        if (isAutoFinishing) return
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
        if (state.isWon || isAutoFinishing) return
        drawStock()
    }

    private fun drawStock() {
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
        if (state.isWon || isAutoFinishing || state.waste.isEmpty()) return
        val topWaste = state.waste.last()

        if (state.selection == SolitaireSelection.Waste) {
            if (tryAutoMoveSingleCardToFoundation(topWaste, SolitaireSelection.Waste)) return
            state = state.copy(selection = null)
        } else {
            state = state.copy(selection = SolitaireSelection.Waste)
        }
    }

    fun onFoundationTap(suit: CardSuit) {
        if (state.isWon || isAutoFinishing) return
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
        if (state.isWon || isAutoFinishing) return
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

    // Preflight on copies: never start unless every remaining card can be collected.
    fun autoFinishPlan(): List<SolitaireSelection>? {
        if (state.isWon || state.tableau.any { col -> col.any { !it.isFaceUp } }) return null
        val columns = state.tableau.map { it.toMutableList() }
        val stock = state.stock.toMutableList()
        val waste = state.waste.toMutableList()
        val piles = CardSuit.entries.associateWith { state.foundations[it].orEmpty().toMutableList() }
        val plan = mutableListOf<SolitaireSelection>()
        var drawsWithoutProgress = 0
        while (piles.values.sumOf { it.size } < 52) {
            val index = columns.indexOfFirst { col ->
                col.lastOrNull()?.card?.let { SolitaireRules.canMoveToFoundation(it, it.suit, piles.getValue(it.suit)) } == true
            }
            val top = waste.lastOrNull()
            if (index >= 0) {
                val col = columns[index]
                plan.add(SolitaireSelection.Tableau(index, col.lastIndex))
                val card = col.removeAt(col.lastIndex).card
                piles.getValue(card.suit).add(card)
                drawsWithoutProgress = 0
            } else if (top != null && SolitaireRules.canMoveToFoundation(top, top.suit, piles.getValue(top.suit))) {
                plan.add(SolitaireSelection.Waste)
                piles.getValue(top.suit).add(waste.removeAt(waste.lastIndex))
                drawsWithoutProgress = 0
            } else if (stock.isNotEmpty() || waste.isNotEmpty()) {
                // Two complete passes also cover the existing reversed recycle order.
                if (++drawsWithoutProgress > 2 * (stock.size + waste.size + 1)) return null
                plan.add(SolitaireSelection.Stock)
                if (stock.isNotEmpty()) waste.add(stock.removeAt(0))
                else { stock.addAll(waste.reversed()); waste.clear() }
            } else return null
        }
        return plan.takeIf { stock.isEmpty() && waste.isEmpty() && columns.all { it.isEmpty() } }
    }

    suspend fun autoFinish() {
        if (isAutoFinishing) return
        val plan = autoFinishPlan() ?: return
        isAutoFinishing = true
        try {
            state = state.copy(selection = null)
            for (source in plan) {
                waitForAutoFinishStep()
                if (source == SolitaireSelection.Stock) {
                    drawStock()
                } else {
                    val card = when (source) {
                        SolitaireSelection.Waste -> state.waste.lastOrNull()
                        is SolitaireSelection.Tableau -> state.tableau[source.columnIndex].lastOrNull()?.card
                        else -> null
                    } ?: break
                    if (!tryMoveSelectionToFoundation(source, card.suit)) break
                }
            }
        } finally {
            isAutoFinishing = false
        }
    }

    private fun tryAutoMoveSingleCardToFoundation(card: ClassicCard, source: SolitaireSelection): Boolean {
        return tryMoveSelectionToFoundation(source, card.suit)
    }

    private fun tryMoveSelectionToFoundation(source: SolitaireSelection, targetSuit: CardSuit): Boolean {
        val movingCard: ClassicCard = when (source) {
            SolitaireSelection.Waste -> state.waste.lastOrNull() ?: return false
            is SolitaireSelection.Foundation, SolitaireSelection.Stock -> return false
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
            SolitaireSelection.Stock -> return false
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
            SolitaireSelection.Stock -> return false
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
