import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.solitaire.engine.SolitaireEngine
import games.solitaire.engine.SolitaireRules
import games.solitaire.model.SolitaireState
import games.solitaire.model.SolitaireSelection
import games.solitaire.model.TableauCard
import kotlin.coroutines.Continuation
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.coroutines.startCoroutine
import kotlin.test.*

class SolitaireRegressionTest {
    private val ranks = listOf(CardRank.ACE) + CardRank.entries.filter { it != CardRank.ACE }
    private val ordered = CardSuit.entries.flatMap { suit -> ranks.map { ClassicCard(suit, it) } }

    private fun runWithoutDelay(action: suspend () -> Unit) {
        var complete = false
        var failure: Throwable? = null
        action.startCoroutine(object : Continuation<Unit> {
            override val context = EmptyCoroutineContext
            override fun resumeWith(result: Result<Unit>) {
                failure = result.exceptionOrNull()
                complete = true
            }
        })
        assertTrue(complete, "Regression fixture must not suspend")
        failure?.let { throw it }
    }

    private fun checkCards(s: SolitaireState) {
        val cards = s.stock + s.waste + s.foundations.values.flatten() + s.tableau.flatten().map { it.card }
        assertEquals(52, cards.size)
        assertEquals(ordered.map { it.id }.toSet(), cards.map { it.id }.toSet())
    }

    private fun assertWon(e: SolitaireEngine) {
        val s = e.state
        checkCards(s)
        assertTrue(s.isWon)
        assertFalse(e.isAutoFinishing)
        assertTrue(s.stock.isEmpty() && s.waste.isEmpty() && s.tableau.all { it.isEmpty() })
        CardSuit.entries.forEach { suit ->
            assertEquals(ranks.map { ClassicCard(suit, it) }, s.foundations[suit])
        }
        assertNull(e.autoFinishPlan())
        runWithoutDelay { e.autoFinish() }
        e.onStockTap()
        assertEquals(s, e.state)
    }

    @Test fun legalMovesRevealCardsThenAutoFinishAll52() {
        var cursor = 0
        val columns = List(7) { col ->
            ordered.subList(cursor, cursor + col + 1).reversed().also { cursor += it.size }
                .mapIndexed { index, card -> TableauCard(card, index == col) }
        }
        val e = SolitaireEngine(SolitaireState(stock = ordered.drop(cursor), tableau = columns))
        checkCards(e.state)
        assertNull(e.autoFinishPlan())
        for (col in columns.indices) {
            while (e.state.tableau[col].isNotEmpty()) {
                val current = e.state.tableau[col]
                assertTrue(current.last().isFaceUp, "Moving the previous card must reveal the next")
                e.onTableauTap(col, current.lastIndex)
                e.onFoundationTap(current.last().card.suit)
                assertEquals(current.size - 1, e.state.tableau[col].size)
                checkCards(e.state)
            }
        }
        assertEquals(28, e.state.moves)
        assertEquals(24, e.state.stock.size)
        val before = e.state
        val plan = assertNotNull(e.autoFinishPlan())
        assertTrue(plan.contains(SolitaireSelection.Stock))
        assertTrue(plan.contains(SolitaireSelection.Waste))
        assertEquals(before, e.state, "Planning must not modify the game")
        runWithoutDelay { e.autoFinish() }
        assertWon(e)
    }

    @Test fun autoFinishMovesFaceUpTableauAndRecyclesWaste() {
        val suit = CardSuit.HEARTS
        val queen = ClassicCard(suit, CardRank.QUEEN)
        val king = ClassicCard(suit, CardRank.KING)
        val jack = ClassicCard(suit, CardRank.JACK)
        val foundations = CardSuit.entries.associateWith { s ->
            ordered.filter { it.suit == s && it !in listOf(jack, queen, king) }
        }
        val e = SolitaireEngine(SolitaireState(
            foundations = foundations,
            waste = listOf(queen, king),
            tableau = List(7) { if (it == 0) listOf(TableauCard(jack, true)) else emptyList() }
        ))
        checkCards(e.state)
        val plan = assertNotNull(e.autoFinishPlan())
        assertTrue(plan.first() is SolitaireSelection.Tableau)
        assertTrue(plan.contains(SolitaireSelection.Stock))
        runWithoutDelay { e.autoFinish() }
        assertWon(e)
    }

    @Test fun autoFinishDoesNotChangeUnsolvedPosition() {
        val suit = CardSuit.HEARTS
        val ace = ClassicCard(suit, CardRank.ACE)
        val two = ClassicCard(suit, CardRank.TWO)
        val foundations = CardSuit.entries.associateWith { s ->
            if (s == suit) emptyList() else ordered.filter { it.suit == s }
        }
        // The ace is blocked by a face-up two; direct foundation collection cannot start.
        val e = SolitaireEngine(SolitaireState(
            foundations = foundations,
            tableau = List(7) { if (it == 0) listOf(TableauCard(ace, true), TableauCard(two, true)) else emptyList() },
            stock = ordered.filter { it.suit == suit && it != ace && it != two }
        ))
        val before = e.state
        checkCards(before)
        assertNull(e.autoFinishPlan())
        runWithoutDelay { e.autoFinish() }
        assertEquals(before, e.state)
        assertFalse(e.isAutoFinishing)
    }

    @Test fun tableauAndFoundationRejectIllegalCards() {
        val king = ClassicCard(CardSuit.SPADES, CardRank.KING)
        val redQueen = ClassicCard(CardSuit.HEARTS, CardRank.QUEEN)
        val blackQueen = ClassicCard(CardSuit.CLUBS, CardRank.QUEEN)
        val ace = ClassicCard(CardSuit.HEARTS, CardRank.ACE)
        val two = ClassicCard(CardSuit.HEARTS, CardRank.TWO)
        assertTrue(SolitaireRules.canMoveToTableau(king, emptyList()))
        assertFalse(SolitaireRules.canMoveToTableau(redQueen, emptyList()))
        assertTrue(SolitaireRules.canMoveToTableau(redQueen, listOf(TableauCard(king, true))))
        assertFalse(SolitaireRules.canMoveToTableau(blackQueen, listOf(TableauCard(king, true))))
        assertFalse(SolitaireRules.canMoveToTableau(redQueen, listOf(TableauCard(king, false))))
        assertTrue(SolitaireRules.canMoveToFoundation(ace, CardSuit.HEARTS, emptyList()))
        assertFalse(SolitaireRules.canMoveToFoundation(two, CardSuit.HEARTS, emptyList()))
        assertFalse(SolitaireRules.canMoveToFoundation(ace, CardSuit.CLUBS, emptyList()))
        assertTrue(SolitaireRules.canMoveToFoundation(two, CardSuit.HEARTS, listOf(ace)))
    }
}
