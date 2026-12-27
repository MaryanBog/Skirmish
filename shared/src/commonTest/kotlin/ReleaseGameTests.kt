import kotlin.test.*
import common.model.*
import games.blackjack.engine.*
import games.blackjack.model.*
import games.bridge.engine.*
import games.bridge.model.*
import games.durak.engine.*
import games.hearts.engine.*
import games.hearts.model.*
import games.poker.engine.*
import games.poker.model.*
import games.skirmish.engine.*
import games.skirmish.model.*
import games.solitaire.engine.*
import games.thousand.engine.*
import games.thousand.model.*
import model.DurakPhase

class ReleaseGameTests {
    private fun card(rank: CardRank, suit: CardSuit = CardSuit.HEARTS) = ClassicCard(suit, rank)

    @Test fun blackjackRules() {
        assertEquals(21, BlackjackRules.calculateScore(listOf(card(CardRank.ACE), card(CardRank.KING))))
        assertEquals(12, BlackjackRules.calculateScore(listOf(card(CardRank.ACE), card(CardRank.ACE), card(CardRank.KING))))
        assertTrue(BlackjackRules.isNaturalBlackjack(listOf(card(CardRank.ACE), card(CardRank.KING))))
    }

    @Test fun blackjack1000Hands() {
        repeat(1000) { n ->
            val e = BlackjackEngine()
            e.deal()
            repeat(40) {
                when (e.state.phase) {
                    BlackjackPhase.DEALING -> e.performDealStep()
                    BlackjackPhase.PLAYER_TURN -> if (e.state.playerScore < 16) e.hit() else e.stand()
                    BlackjackPhase.DEALER_TURN -> e.performDealerStep()
                    else -> Unit
                }
            }
            assertTrue(e.state.phase in listOf(BlackjackPhase.ROUND_OVER, BlackjackPhase.SESSION_WIN, BlackjackPhase.SESSION_LOSE), "hand $n: ${e.state.phase}")
            assertTrue(e.state.credits >= 0)
            assertNotEquals(BlackjackOutcome.NONE, e.state.outcome)
        }
    }

    @Test fun poker1000Hands() {
        repeat(1000) { n ->
            val e = PokerEngine(); e.startNewTournament()
            repeat(100) {
                val s = e.state
                if (s.street !in listOf(PokerStreet.SHOWDOWN, PokerStreet.SESSION_WIN, PokerStreet.SESSION_LOSE)) {
                    if (s.isPlayerTurn) e.playerCheckOrCall() else e.performBotStep()
                }
                assertEquals(5000, e.state.playerChips + e.state.rivalChips + e.state.pot, "hand $n")
            }
            assertTrue(e.state.street in listOf(PokerStreet.SHOWDOWN, PokerStreet.SESSION_WIN, PokerStreet.SESSION_LOSE), "hand $n: ${e.state.street}")
        }
    }

    @Test fun bridgeScore() {
        assertEquals(0, BridgeRules.applyScoreWith101Rule(91, 10))
        assertEquals(102, BridgeRules.applyScoreWith101Rule(92, 10))
        assertEquals(11, BridgeRules.cardPenaltyPoints(card(CardRank.ACE)))
    }

    @Test fun bridge1000Rounds() {
        repeat(1000) { n ->
            val e = BridgeEngine()
            var steps = 0
            while (e.state.phase in listOf(BridgePhase.PLAYING, BridgePhase.CHOOSING_SUIT) && steps++ < 2000) {
                val s = e.state
                if (s.phase == BridgePhase.CHOOSING_SUIT) e.chooseSuitForQueen(CardSuit.HEARTS)
                else if (!s.isHumanTurn) e.performBotStep()
                else {
                    val c = e.getValidCardsForHuman().firstOrNull()
                    if (c != null) e.playHumanCard(c) else if (s.canDraw) e.humanDrawCard() else e.humanPassTurn()
                }
                val cards = e.state.players.flatMap { it.hand } + e.state.drawPile + e.state.discardPile
                assertEquals(36, cards.size, "round $n step $steps")
                assertEquals(cards.size, cards.map { it.id }.toSet().size)
            }
            assertTrue(steps < 2000, "round $n stalled: ${e.state}")
        }
    }

    @Test fun hearts1000Rounds() {
        repeat(1000) { n ->
            val e = HeartsEngine()
            var steps = 0
            while (e.state.phase in listOf(HeartsPhase.PASSING, HeartsPhase.PLAYING, HeartsPhase.TRICK_CLEANUP) && steps++ < 150) {
                when (e.state.phase) {
                    HeartsPhase.PASSING -> { e.state.humanPlayer!!.hand.take(3).forEach(e::togglePassCardSelection); e.confirmHumanPass() }
                    HeartsPhase.PLAYING -> if (e.state.isHumanTurn) e.playHumanCard(e.getValidCardsForHuman().first()) else e.performBotStep()
                    HeartsPhase.TRICK_CLEANUP -> e.completeTrickCleanup()
                    else -> Unit
                }
            }
            assertTrue(steps < 150, "round $n stalled")
            assertTrue(e.state.players.all { it.hand.isEmpty() })
            assertEquals(52, e.state.players.sumOf { it.takenCards.size })
        }
    }

    @Test fun durak1000Games() {
        repeat(1000) { n ->
            val e = DurakEngine(kotlin.random.Random(n)); e.startNewGame(2 + n % 3, n % 2 == 0)
            val seen = mutableMapOf<model.DurakState, Int>()
            var steps = 0
            while (e.state.phase != DurakPhase.GAME_OVER && steps++ < 3000) {
                val s = e.state
                val previous = seen.put(s, steps)
                assertNull(previous, "Durak seed=$n repeated state: step=$steps previous=$previous phase=${s.phase} active=${s.activePlayerIndex} deck=${s.deck.size} hands=${s.players.map { it.hand.size }}")
                if (s.phase == DurakPhase.BOUT_CLEANUP) e.completeBoutCleanup()
                else if (!s.isHumanTurn) e.performBotStep()
                else {
                    val c = e.getValidCardsForHuman().firstOrNull()
                    if (c != null) e.playHumanCard(c) else if (s.phase == DurakPhase.DEFENSE) e.humanTakeCards() else e.humanPassAttack()
                }
            }
            assertEquals(DurakPhase.GAME_OVER, e.state.phase, "game $n stalled")
        }
    }

    @Test fun skirmishBotTriesAlternativeAndResetsBetweenRounds() {
        val e = SkirmishEngine(kotlin.random.Random(9))
        e.startNewMatch(3)
        val position = e.state.copy(activePlayerIndex = 1, attackerIndex = 1, defenderIndex = 2)
        val options = position.players[1].hand.take(3)
        val history = e.botTurnHistory
        val archetype = BotArchetype.TACTICIAN
        assertEquals(options[0], history.choose(position, archetype, options))
        assertEquals(options[1], history.choose(position, archetype, options))
        assertEquals(options[2], history.choose(position, archetype, options))
        assertTrue(assertNotNull(history.choose(position, archetype, options)) in options)
        e.startNewMatch(3)
        assertEquals(options[0], history.choose(position, archetype, options))
    }

    @Test fun skirmish10000Rounds() {
        val regressions = listOf(9, 53, 89, 3509, 3597, 3729, 5021, 5429, 7897)
        for (n in regressions + (0 until 10000).filterNot { it in regressions }) {
            SkirmishBot.shufflePersonas(kotlin.random.Random(n))
            val e = SkirmishEngine(kotlin.random.Random(n)); e.startNewMatch(2 + n % 4)
            val initialCards = (e.state.players.flatMap { it.hand.toList() } +
                e.state.drawPile.toList()).map { it.id }.toSet()
            assertEquals(e.state.playersCount * 21, initialCards.size)
            val seen = mutableMapOf<List<Any>, Int>()
            var steps = 0
            while (e.state.phase != TurnPhase.ROUND_OVER && steps++ < 3000) {
                val s = e.state
                val key = listOf<Any>(s.phase, s.attackerIndex, s.defenderIndex,
                    s.activePlayerIndex, s.players.map { it.hand.map { c -> c.id } },
                    s.drawPile.map { it.id }, s.discardPile.map { it.id },
                    s.table.map { it.attack.id to it.defense?.id }, s.throwInQueue.toList(),
                    e.botTurnHistory.snapshot())
                val previous = seen.put(key, steps)
                assertNull(previous, "Skirmish seed=$n repeated state: step=$steps previous=$previous phase=${s.phase} active=${s.activePlayerIndex} deck=${s.drawPile.size} hands=${s.players.map { it.hand.size }}")
                when (e.state.phase) {
                    TurnPhase.BOUT_CLEANUP -> e.completeBoutCleanup()
                    else -> if (!e.state.isHumanTurn) SkirmishBot.chooseCardOrPass(e) else {
                        val c = e.getValidCardsForActivePlayer().firstOrNull()
                        if (c != null) e.playCard(c) else if (e.state.phase == TurnPhase.DEFENSE) e.defenderTakeCards() else e.passThrowIn()
                    }
                }
                assertNotSame(s, e.state, "Skirmish seed=$n unchanged by action $steps in ${s.phase}")
                val after = e.state
                val cards = after.players.flatMap { it.hand.toList() } + after.drawPile.toList() +
                    after.discardPile.toList() + after.table.flatMap { listOfNotNull(it.attack, it.defense) }
                assertEquals(initialCards.size, cards.size, "Skirmish seed=$n card count at step $steps")
                assertEquals(initialCards, cards.map { it.id }.toSet(), "Skirmish seed=$n card identity at step $steps")
            }
            assertEquals(TurnPhase.ROUND_OVER, e.state.phase, "round $n stalled")
            val end = e.state
            val index = assertNotNull(end.winnerOrLoserIndex)
            when (assertNotNull(end.roundEndReason)) {
                RoundEndReason.OVERLOAD_14 -> {
                    assertTrue(end.players[index].hand.size >= 14)
                    end.players.forEach { player ->
                        val expected = if (player.index == index) 0 else player.hand.sumOf { it.power }
                        assertEquals(expected, player.lastRoundCredits)
                    }
                }
                RoundEndReason.FIRST_EMPTY_HAND -> {
                    assertTrue(end.players[index].hand.isEmpty())
                    val earned = end.players.filter { it.index != index }.sumOf { p -> p.hand.sumOf { it.power } }
                    end.players.forEach { player ->
                        assertEquals(if (player.index == index) earned else 0, player.lastRoundCredits)
                    }
                }
            }
        }
    }

    @Test fun thousand1000Deals() {
        repeat(1000) {
            val e = ThousandEngine()
            val cards = e.state.players.flatMap { it.hand } + e.state.talon
            assertEquals(24, cards.size)
            assertEquals(24, cards.map { it.id }.toSet().size)
            assertEquals(120, cards.sumOf { ThousandRules.cardPoints(it) })
        }
    }

    @Test fun solitaire1000Deals() {
        repeat(1000) {
            val e = SolitaireEngine(); val s = e.state
            val cards = s.stock + s.tableau.flatten().map { it.card }
            assertEquals(52, cards.size)
            assertEquals(52, cards.map { it.id }.toSet().size)
            assertEquals(24, s.stock.size)
            assertEquals(7, s.tableau.flatten().count { it.isFaceUp })
            assertNull(e.autoFinishPlan())
        }
    }
}
