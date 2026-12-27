import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.bridge.engine.BridgeEngine
import games.bridge.model.BridgePhase
import games.bridge.model.BridgePlayer
import games.bridge.model.BridgeState
import kotlin.test.*

class BridgeRegressionTest {
    private val deck = ClassicCard.buildDeck(use52Cards = false)
    private fun c(rank: CardRank, suit: CardSuit) = ClassicCard(suit, rank)
    private val hearts = CardSuit.HEARTS
    private val diamonds = CardSuit.DIAMONDS
    private val clubs = CardSuit.CLUBS
    private val spades = CardSuit.SPADES
    private fun engine(
        human: List<ClassicCard>,
        bot1: List<ClassicCard> = listOf(c(CardRank.NINE, clubs), c(CardRank.JACK, spades)),
        bot2: List<ClassicCard> = listOf(c(CardRank.TEN, spades), c(CardRank.QUEEN, diamonds)),
        top: ClassicCard = c(CardRank.TEN, hearts),
        firstDraw: List<ClassicCard> = emptyList(),
        scores: List<Int> = listOf(0, 0, 0)
    ): BridgeEngine {
        val hands = listOf(human, bot1, bot2)
        val used = hands.flatten() + top + firstDraw
        assertEquals(used.size, used.toSet().size, "Fixture must have unique cards")
        val e = BridgeEngine(BridgeState(
            players = hands.mapIndexed { i, cards -> BridgePlayer(i, i == 0, cards, scores[i]) },
            drawPile = firstDraw + deck.filterNot { it in used },
            discardPile = listOf(top), activeSuit = top.suit
        ))
        checkCards(e)
        return e
    }

    private fun checkCards(e: BridgeEngine) {
        val s = e.state
        val cards = s.players.flatMap { it.hand } + s.drawPile + s.discardPile
        assertEquals(36, cards.size)
        assertEquals(deck.map { it.id }.toSet(), cards.map { it.id }.toSet())
    }

    @Test fun twoSevensDrawFourAndSkipExactlyOnePlayer() {
        val sevenH = c(CardRank.SEVEN, hearts)
        val sevenD = c(CardRank.SEVEN, diamonds)
        val rest = c(CardRank.NINE, spades)
        val draws = listOf(c(CardRank.SIX, spades), c(CardRank.EIGHT, clubs), c(CardRank.QUEEN, hearts), c(CardRank.TEN, diamonds))
        val e = engine(listOf(sevenH, sevenD, rest), firstDraw = draws)
        val botBefore = e.state.players[1].hand
        e.playHumanCard(sevenH)
        assertEquals(0, e.state.activePlayerIndex)
        assertEquals(2, e.state.pendingPenalty)
        assertEquals(listOf(sevenD), e.getValidCardsForHuman())
        checkCards(e)
        e.playHumanCard(sevenD)
        assertEquals(botBefore + draws, e.state.players[1].hand)
        assertEquals(2, e.state.activePlayerIndex)
        assertEquals(0, e.state.pendingPenalty)
        assertEquals(listOf(rest), e.state.players[0].hand)
        checkCards(e)
    }

    @Test fun sixDrawsOneWithoutSkippingAndBotMustCover() {
        val six = c(CardRank.SIX, hearts)
        val draws = listOf(c(CardRank.NINE, diamonds), c(CardRank.SEVEN, clubs), c(CardRank.KING, hearts))
        val e = engine(listOf(six, c(CardRank.NINE, spades)), firstDraw = draws)
        val botBefore = e.state.players[1].hand
        e.playHumanCard(six)
        assertEquals(botBefore + draws.take(1), e.state.players[1].hand)
        assertEquals(1, e.state.activePlayerIndex)
        assertTrue(e.state.mustPlay && e.state.canDraw)
        assertFalse(e.state.canPass)
        e.performBotStep()
        assertEquals(botBefore + draws.take(2), e.state.players[1].hand)
        assertEquals(1, e.state.activePlayerIndex)
        assertTrue(e.state.canDraw)
        e.performBotStep()
        assertEquals(botBefore + draws, e.state.players[1].hand)
        assertFalse(e.state.canDraw)
        assertFalse(e.state.canPass)
        e.performBotStep()
        assertEquals(draws.last(), e.state.topDiscard)
        assertEquals(2, e.state.activePlayerIndex)
        assertFalse(e.state.mustPlay)
        checkCards(e)
    }

    @Test fun lastEightDoesNotFinishAndMustBeCovered() {
        val eight = c(CardRank.EIGHT, hearts)
        val first = c(CardRank.SEVEN, diamonds)
        val second = c(CardRank.NINE, hearts)
        val e = engine(listOf(eight), firstDraw = listOf(first, second))
        e.playHumanCard(eight)
        assertEquals(BridgePhase.PLAYING, e.state.phase)
        assertTrue(e.state.mustPlay)
        assertTrue(e.state.players[0].hand.isEmpty())
        assertEquals(0, e.state.activePlayerIndex)
        val before = e.state
        e.humanPassTurn()
        assertEquals(before, e.state)
        e.humanDrawCard()
        assertEquals(listOf(first), e.state.players[0].hand)
        assertTrue(e.state.canDraw)
        e.humanDrawCard()
        assertEquals(listOf(second), e.getValidCardsForHuman())
        assertFalse(e.state.canDraw)
        e.playHumanCard(second)
        assertEquals(listOf(first), e.state.players[0].hand)
        assertEquals(1, e.state.activePlayerIndex)
        assertFalse(e.state.mustPlay)
        checkCards(e)
    }

    @Test fun aceSkipsAndSpadeKingDrawsFour() {
        val ace = c(CardRank.ACE, hearts)
        val a = engine(listOf(ace, c(CardRank.NINE, spades)))
        val hand = a.state.players[1].hand
        a.playHumanCard(ace)
        assertEquals(hand, a.state.players[1].hand)
        assertEquals(2, a.state.activePlayerIndex)
        checkCards(a)
        val king = c(CardRank.KING, spades)
        val k = engine(listOf(king, c(CardRank.NINE, hearts)), top = c(CardRank.EIGHT, spades))
        val original = k.state.players[1].hand
        val draws = k.state.drawPile.take(4)
        k.playHumanCard(king)
        assertEquals(original + draws, k.state.players[1].hand)
        assertEquals(2, k.state.activePlayerIndex)
        checkCards(k)
    }

    @Test fun queenChoosesSuitAndSpadeQueenScores101Correctly() {
        val queen = c(CardRank.QUEEN, spades)
        val e = engine(listOf(queen, c(CardRank.NINE, diamonds)))
        e.playHumanCard(queen)
        assertEquals(BridgePhase.CHOOSING_SUIT, e.state.phase)
        e.chooseSuitForQueen(clubs)
        assertEquals(clubs, e.state.activeSuit)
        assertEquals(1, e.state.activePlayerIndex)
        assertEquals(BridgePhase.PLAYING, e.state.phase)
        checkCards(e)
        val end = engine(listOf(queen),
            bot1 = listOf(c(CardRank.ACE, clubs), c(CardRank.NINE, diamonds)),
            bot2 = listOf(c(CardRank.SEVEN, spades), c(CardRank.JACK, clubs)),
            scores = listOf(0, 41, 60))
        end.playHumanCard(queen)
        assertEquals(mapOf(0 to 0, 1 to 60, 2 to 49), end.state.lastRoundPointsAdded)
        assertEquals(listOf(0, 0, 109), end.state.players.map { it.score })
        assertTrue(end.state.players[2].isEliminated)
        assertEquals(BridgePhase.ROUND_OVER, end.state.phase)
        checkCards(end)
    }

    @Test fun cannotPlayCardFromAnotherPlayersHand() {
        val foreign = c(CardRank.NINE, hearts)
        val e = engine(listOf(c(CardRank.EIGHT, hearts), c(CardRank.NINE, spades)),
            bot1 = listOf(foreign, c(CardRank.JACK, spades)))
        val before = e.state
        e.playHumanCard(foreign)
        assertEquals(before, e.state)
        checkCards(e)
    }

    @Test fun finalSevenAppliesPenaltyBeforeScoring() {
        val seven = c(CardRank.SEVEN, hearts)
        val draws = listOf(c(CardRank.NINE, diamonds), c(CardRank.ACE, clubs))
        val e = engine(listOf(seven), firstDraw = draws)
        val botBefore = e.state.players[1].hand
        e.playHumanCard(seven)
        assertEquals(botBefore + draws, e.state.players[1].hand)
        assertEquals(31, e.state.lastRoundPointsAdded[1])
        assertEquals(BridgePhase.ROUND_OVER, e.state.phase)
        checkCards(e)
    }
}
