import common.model.CardRank
import common.model.CardSuit
import common.model.ClassicCard
import games.thousand.engine.ThousandEngine
import games.thousand.engine.ThousandRules
import games.thousand.model.ThousandPhase
import games.thousand.model.ThousandPlayer
import games.thousand.model.ThousandState
import games.thousand.model.ThousandTrickCard
import kotlin.random.Random
import kotlin.test.*

class ThousandRegressionTest {
    private val deck = ThousandRules.buildThousandDeck()
    private val terminal = setOf(ThousandPhase.ROUND_OVER, ThousandPhase.MATCH_WIN, ThousandPhase.MATCH_LOSE)

    private fun checkCards(s: ThousandState, message: String) {
        val talon = if (s.phase == ThousandPhase.BIDDING || s.phase == ThousandPhase.TALON_REVEAL)
            s.talon else emptyList()
        val cards = s.players.flatMap { it.hand + it.takenCards } + talon + s.currentTrick.map { it.card }
        assertEquals(24, cards.size, message)
        assertEquals(deck.map { it.id }.toSet(), cards.map { it.id }.toSet(), message)
    }

    private fun humanBidLimit(hand: List<ClassicCard>): Int {
        val bestMarriage = ThousandRules.findMarriagesInHand(hand)
            .maxOfOrNull { ThousandRules.marriagePoints(it) } ?: 0
        val estimate = 55 + bestMarriage * 75 / 100 +
            hand.count { it.rank == CardRank.ACE } * 15 + hand.count { it.rank == CardRank.TEN } * 8
        return ThousandRules.roundToFive(estimate).coerceAtMost(155)
    }

    private fun humanPlay(e: ThousandEngine, s: ThousandState) {
        val hand = s.players[0].hand
        val valid = e.getValidCardsForHuman()
        assertTrue(valid.isNotEmpty(), "No legal move in nonterminal trick")
        val lead = s.leadSuit
        val chosen = if (lead == null) {
            valid.firstOrNull { ThousandRules.canDeclareMarriageWithCard(it, hand) }
                ?: valid.maxBy { ThousandRules.trickStrength(it.rank) }
        } else {
            val wins = valid.filter {
                ThousandRules.determineTrickWinner(s.currentTrick + ThousandTrickCard(0, it), lead, s.trumpSuit) == 0
            }
            wins.ifEmpty { valid }.minBy { ThousandRules.trickStrength(it.rank) }
        }
        e.playHumanCard(chosen)
    }

    private fun playRound(e: ThousandEngine, seed: Int) {
        val before = e.state
        val context = "seed=$seed round=${before.roundNumber}"
        assertEquals(ThousandPhase.BIDDING, before.phase)
        assertEquals(listOf(7, 7, 7), before.players.map { it.hand.size }, context)
        assertEquals(3, before.talon.size, context)
        checkCards(before, context)
        var steps = 0
        var tricks = 0
        while (e.state.phase !in terminal) {
            val s = e.state
            assertTrue(++steps <= 180, "$context stalled in ${s.phase}")
            when (s.phase) {
                ThousandPhase.BIDDING -> if (!s.isHumanTurn) e.performBotBidStep() else {
                    val next = s.currentBid + 5
                    val limit = humanBidLimit(s.players[0].hand)
                    if (next <= limit && next <= e.getHumanMaxBid()) e.humanRaiseBid(next)
                    else e.humanPassBid()
                }
                ThousandPhase.TALON_REVEAL -> e.completeTalonReveal()
                ThousandPhase.DISCARDING -> {
                    assertEquals(10, s.players[0].hand.size, context)
                    val hand = s.players[0].hand
                    val marriages = ThousandRules.findMarriagesInHand(hand)
                    hand.sortedBy {
                        if (it.suit in marriages && (it.rank == CardRank.KING || it.rank == CardRank.QUEEN)) 1000
                        else ThousandRules.cardPoints(it)
                    }.take(2).forEach(e::toggleDiscardSelection)
                    e.confirmHumanDiscards()
                }
                ThousandPhase.DECLARE_BID -> e.confirmHumanFinalBid(s.currentBid)
                ThousandPhase.PLAYING -> if (s.isHumanTurn) humanPlay(e, s) else e.performBotPlayStep()
                ThousandPhase.TRICK_CLEANUP -> {
                    assertEquals(3, s.currentTrick.size, context)
                    val winner = ThousandRules.determineTrickWinner(s.currentTrick, assertNotNull(s.leadSuit), s.trumpSuit)
                    assertEquals(winner, s.lastTrickWinnerIndex, context)
                    tricks++
                    e.completeTrickCleanup()
                }
                else -> error("Unexpected phase ${s.phase}")
            }
            assertNotEquals(s, e.state, "$context no progress at step=$steps phase=${s.phase}")
            checkCards(e.state, "$context step=$steps")
            if (s.phase == ThousandPhase.TALON_REVEAL && s.bidderIndex != 0 || s.phase == ThousandPhase.DISCARDING) {
                assertEquals(listOf(8, 8, 8), e.state.players.map { it.hand.size }, context)
            }
        }
        val end = e.state
        assertEquals(8, tricks, context)
        assertTrue(end.players.all { it.hand.isEmpty() }, context)
        assertEquals(120, end.players.sumOf { p -> p.takenCards.sumOf { ThousandRules.cardPoints(it) } }, context)
        assertEquals(setOf(0, 1, 2), end.lastRoundDeltaByPlayer.keys, context)
        end.players.forEach { p ->
            val old = before.players[p.index]
            val raw = p.takenCards.sumOf { ThousandRules.cardPoints(it) } + p.marriagePoints
            assertEquals(raw, p.roundRawPoints, context)
            val delta = p.totalScore - old.totalScore
            assertEquals(delta, end.lastRoundDeltaByPlayer[p.index], context)
            if (p.index == end.bidderIndex && !old.isOnBarrel) {
                val expected = if (raw >= end.currentBid) minOf(end.currentBid, 880 - old.totalScore) else -end.currentBid
                assertEquals(expected, delta, context)
            }
            if (p.isOnBarrel) assertEquals(880, p.totalScore, context)
        }
    }

    @Test fun thousand1000PlayedRounds() {
        repeat(1000) { seed -> playRound(ThousandEngine(Random(seed)), seed) }
    }

    @Test fun thousand10CompleteMatches() {
        repeat(10) { seed ->
            val e = ThousandEngine(Random(seed))
            var rounds = 0
            while (true) {
                assertTrue(++rounds <= 500, "seed=$seed match did not finish, scores=${e.state.players.map { it.totalScore }}")
                playRound(e, seed)
                if (e.state.phase != ThousandPhase.ROUND_OVER) break
                val end = e.state
                e.startNextRound()
                assertEquals(end.roundNumber + 1, e.state.roundNumber)
                assertEquals((end.dealerIndex + 1) % 3, e.state.dealerIndex)
                assertEquals(end.players.map { it.totalScore }, e.state.players.map { it.totalScore })
                assertEquals(end.players.map { it.bolts }, e.state.players.map { it.bolts })
                assertEquals(end.players.map { it.barrelAttempts }, e.state.players.map { it.barrelAttempts })
                assertEquals(end.players.map { it.isOnBarrel }, e.state.players.map { it.isOnBarrel })
            }
            val winner = assertNotNull(e.state.matchWinnerIndex)
            assertTrue(e.state.players[winner].totalScore >= 1000)
            assertFalse(e.state.players[winner].isOnBarrel)
            assertEquals(if (winner == 0) ThousandPhase.MATCH_WIN else ThousandPhase.MATCH_LOSE, e.state.phase)
            e.startNewMatch()
            assertEquals(1, e.state.roundNumber)
            assertTrue(e.state.players.all { it.totalScore == 0 && !it.isOnBarrel && it.bolts == 0 })
        }
    }

    private fun surrenderPosition(onBarrel: Boolean = false, opponentOnBarrel: Boolean = false) =
        ThousandEngine(ThousandState(
            players = listOf(
                ThousandPlayer(0, true, hand = deck.take(10), totalScore = if (onBarrel) 880 else 200, isOnBarrel = onBarrel),
                ThousandPlayer(1, false, hand = deck.drop(10).take(7), totalScore = if (opponentOnBarrel) 880 else 100, isOnBarrel = opponentOnBarrel),
                ThousandPlayer(2, false, hand = deck.drop(17), totalScore = 870)
            ),
            currentBid = 120, bidderIndex = 0, activePlayerIndex = 0, phase = ThousandPhase.DISCARDING
        ))

    @Test fun surrenderDebitsBidderAndCreditsBothOpponentsWithBarrelCap() {
        val e = surrenderPosition()
        assertTrue(e.canHumanSurrenderRound())
        e.humanSurrenderRound()
        assertEquals(ThousandPhase.ROUND_OVER, e.state.phase)
        assertEquals(listOf(140, 140, 880), e.state.players.map { it.totalScore })
        assertEquals(mapOf(0 to -60, 1 to 40, 2 to 10), e.state.lastRoundDeltaByPlayer)
        assertTrue(e.state.players[2].isOnBarrel)
        val end = e.state
        e.humanSurrenderRound()
        assertEquals(end, e.state, "Surrender must not score twice")
        e.startNextRound()
        assertEquals(listOf(140, 140, 880), e.state.players.map { it.totalScore })
    }

    @Test fun surrenderBarrelRestrictions() {
        val e = surrenderPosition(onBarrel = true)
        val before = e.state
        assertFalse(e.canHumanSurrenderRound())
        e.humanSurrenderRound()
        assertEquals(before, e.state)
        val other = surrenderPosition(opponentOnBarrel = true)
        other.humanSurrenderRound()
        assertEquals(880, other.state.players[1].totalScore)
        assertEquals(0, other.state.lastRoundDeltaByPlayer[1])
    }

    @Test fun followSuitTrumpAndMarriageValues() {
        val ace = ClassicCard(CardSuit.SPADES, CardRank.ACE)
        val king = ClassicCard(CardSuit.HEARTS, CardRank.KING)
        val queen = ClassicCard(CardSuit.HEARTS, CardRank.QUEEN)
        val hand = listOf(ace, king, queen)
        assertEquals(listOf(ace), ThousandRules.getValidCards(hand, CardSuit.SPADES, CardSuit.HEARTS))
        assertEquals(listOf(king, queen), ThousandRules.getValidCards(hand, CardSuit.CLUBS, CardSuit.HEARTS))
        assertTrue(ThousandRules.canDeclareMarriageWithCard(king, hand))
        assertEquals(100, ThousandRules.marriagePoints(CardSuit.HEARTS))
        assertEquals(80, ThousandRules.marriagePoints(CardSuit.DIAMONDS))
        assertEquals(60, ThousandRules.marriagePoints(CardSuit.CLUBS))
        assertEquals(40, ThousandRules.marriagePoints(CardSuit.SPADES))
        assertEquals(1, ThousandRules.determineTrickWinner(listOf(ThousandTrickCard(0, ace),
            ThousandTrickCard(1, queen)), CardSuit.SPADES, CardSuit.HEARTS))
    }
}
