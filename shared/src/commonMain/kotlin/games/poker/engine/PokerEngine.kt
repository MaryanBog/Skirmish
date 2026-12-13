package games.poker.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import common.model.ClassicCard
import games.poker.model.PokerRoundResult
import games.poker.model.PokerState
import games.poker.model.PokerStreet
import kotlin.random.Random

class PokerEngine {
    var state by mutableStateOf(PokerState())
        private set

    init {
        startNewTournament()
    }

    fun startNewTournament() {
        startHand(
            playerChips = 2500,
            rivalChips = 2500,
            isPlayerDealer = true
        )
        SoundEvents.onRoundStart()
    }

    fun startNextHand() {
        if (state.street != PokerStreet.SHOWDOWN) return
        startHand(
            playerChips = state.playerChips,
            rivalChips = state.rivalChips,
            isPlayerDealer = !state.isPlayerDealer
        )
    }

    private fun startHand(
        playerChips: Int,
        rivalChips: Int,
        isPlayerDealer: Boolean
    ) {
        val shuffled = ClassicCard.buildDeck(use52Cards = true).shuffled()
        val playerHole = listOf(shuffled[0], shuffled[2])
        val rivalHole = listOf(shuffled[1], shuffled[3])
        val remainingDeck = shuffled.drop(4)

        val sb = 50
        val bb = 100

        // В Heads-Up дилер ставит малый блайнд (SB) и ходит первым на префлопе
        val playerBlind = if (isPlayerDealer) sb.coerceAtMost(playerChips) else bb.coerceAtMost(playerChips)
        val rivalBlind = if (isPlayerDealer) bb.coerceAtMost(rivalChips) else sb.coerceAtMost(rivalChips)

        val pAfterBlind = playerChips - playerBlind
        val rAfterBlind = rivalChips - rivalBlind
        val pot = playerBlind + rivalBlind

        SoundEvents.onCardPlay()

        val initialState = PokerState(
            playerChips = pAfterBlind,
            rivalChips = rAfterBlind,
            pot = pot,
            playerStreetBet = playerBlind,
            rivalStreetBet = rivalBlind,
            smallBlind = sb,
            bigBlind = bb,
            isPlayerDealer = isPlayerDealer,
            isPlayerTurn = isPlayerDealer,
            actionsThisStreet = 0,
            deck = remainingDeck,
            playerHole = playerHole,
            rivalHole = rivalHole,
            board = emptyList(),
            street = PokerStreet.PREFLOP,
            roundResult = PokerRoundResult.NONE,
            lastPotWon = 0,
            winningHandRank = null
        )

        if (pAfterBlind == 0 || rAfterBlind == 0) {
            state = initialState.copy(isPlayerTurn = false)
            runoutToShowdown()
        } else {
            state = initialState
        }
    }

    fun playerFold() {
        if (!state.isPlayerTurn || isHandFinished()) return
        val pot = state.pot
        val newRivalChips = state.rivalChips + pot
        SoundEvents.onOverload()

        val endStreet = if (state.playerChips <= 0) PokerStreet.SESSION_LOSE else PokerStreet.SHOWDOWN
        state = state.copy(
            rivalChips = newRivalChips,
            pot = 0,
            isPlayerTurn = false,
            street = endStreet,
            roundResult = PokerRoundResult.PLAYER_FOLDED,
            lastPotWon = pot,
            winningHandRank = null
        )
    }

    fun playerCheckOrCall() {
        if (!state.isPlayerTurn || isHandFinished()) return
        val toCall = state.callAmount
        val actualCall = toCall.coerceAtMost(state.playerChips)

        val newPlayerChips = state.playerChips - actualCall
        val newPlayerBet = state.playerStreetBet + actualCall
        val newPot = state.pot + actualCall
        val nextActions = state.actionsThisStreet + 1

        SoundEvents.onCardPlay()

        val betsEqual = newPlayerBet == state.rivalStreetBet
        val allInHappened = newPlayerChips == 0 || state.rivalChips == 0

        if (allInHappened && (betsEqual || newPlayerChips == 0)) {
            state = state.copy(
                playerChips = newPlayerChips,
                playerStreetBet = newPlayerBet,
                pot = newPot,
                isPlayerTurn = false
            )
            runoutToShowdown()
        } else if (betsEqual && nextActions >= 2) {
            state = state.copy(
                playerChips = newPlayerChips,
                playerStreetBet = newPlayerBet,
                pot = newPot,
                isPlayerTurn = false
            )
            advanceStreet()
        } else {
            state = state.copy(
                playerChips = newPlayerChips,
                playerStreetBet = newPlayerBet,
                pot = newPot,
                isPlayerTurn = false,
                actionsThisStreet = nextActions
            )
        }
    }

    fun playerRaise(extraAmount: Int = state.raiseStep) {
        if (!state.canRaise || isHandFinished()) return
        val toCall = state.callAmount
        val maxRaiseAllowed = (state.playerChips - toCall).coerceAtMost(state.rivalChips)
        val actualRaise = extraAmount.coerceIn(1, maxRaiseAllowed.coerceAtLeast(1))
        val totalContribution = toCall + actualRaise

        val newPlayerChips = state.playerChips - totalContribution
        val newPlayerBet = state.playerStreetBet + totalContribution
        val newPot = state.pot + totalContribution

        SoundEvents.onCardPlay()

        state = state.copy(
            playerChips = newPlayerChips,
            playerStreetBet = newPlayerBet,
            pot = newPot,
            isPlayerTurn = false,
            actionsThisStreet = state.actionsThisStreet + 1
        )
    }

    fun performBotStep() {
        if (state.isPlayerTurn || isHandFinished()) return

        val toCall = (state.playerStreetBet - state.rivalStreetBet).coerceAtLeast(0).coerceAtMost(state.rivalChips)
        val strength = evaluateBotStrength()
        val bluffRoll = Random.nextFloat()

        // Решение бота: фолд, чек/колл или рейз
        if (toCall > 0) {
            val potOdds = toCall.toFloat() / (state.pot + toCall).coerceAtLeast(1)
            val shouldFold = strength < potOdds * 0.85f && bluffRoll > 0.15f && toCall >= state.bigBlind
            if (shouldFold) {
                val pot = state.pot
                val newPlayerChips = state.playerChips + pot
                SoundEvents.onRoundWin()
                val endStreet = if (newPlayerChips >= 5000) PokerStreet.SESSION_WIN else PokerStreet.SHOWDOWN
                state = state.copy(
                    playerChips = newPlayerChips,
                    pot = 0,
                    isPlayerTurn = false,
                    street = endStreet,
                    roundResult = PokerRoundResult.RIVAL_FOLDED,
                    lastPotWon = pot,
                    winningHandRank = null
                )
                return
            }
        }

        val canBotRaise = state.rivalChips > toCall && state.playerChips > 0 && state.actionsThisStreet < 4
        val wantsRaise = canBotRaise && (strength > 0.68f || (strength > 0.45f && bluffRoll < 0.22f))

        if (wantsRaise) {
            val maxBotRaise = (state.rivalChips - toCall).coerceAtMost(state.playerChips)
            val raiseSize = state.bigBlind.coerceAtMost(maxBotRaise).coerceAtLeast(1)
            val totalPut = toCall + raiseSize

            SoundEvents.onCardPlay()
            state = state.copy(
                rivalChips = state.rivalChips - totalPut,
                rivalStreetBet = state.rivalStreetBet + totalPut,
                pot = state.pot + totalPut,
                isPlayerTurn = true,
                actionsThisStreet = state.actionsThisStreet + 1
            )
            return
        }

        // Бот делает Чек или Колл
        val newRivalChips = state.rivalChips - toCall
        val newRivalBet = state.rivalStreetBet + toCall
        val newPot = state.pot + toCall
        val nextActions = state.actionsThisStreet + 1

        SoundEvents.onCardPlay()

        val betsEqual = newRivalBet == state.playerStreetBet
        val allInHappened = newRivalChips == 0 || state.playerChips == 0

        if (allInHappened && (betsEqual || newRivalChips == 0)) {
            state = state.copy(
                rivalChips = newRivalChips,
                rivalStreetBet = newRivalBet,
                pot = newPot,
                isPlayerTurn = false
            )
            runoutToShowdown()
        } else if (betsEqual && nextActions >= 2) {
            state = state.copy(
                rivalChips = newRivalChips,
                rivalStreetBet = newRivalBet,
                pot = newPot,
                isPlayerTurn = false
            )
            advanceStreet()
        } else {
            state = state.copy(
                rivalChips = newRivalChips,
                rivalStreetBet = newRivalBet,
                pot = newPot,
                isPlayerTurn = true,
                actionsThisStreet = nextActions
            )
        }
    }

    private fun advanceStreet() {
        // На постфлопе первым ходит игрок без кнопки дилера (BB)
        val postflopPlayerFirst = !state.isPlayerDealer

        when (state.street) {
            PokerStreet.PREFLOP -> {
                val flopCards = state.deck.take(3)
                SoundEvents.onCardPlay()
                state = state.copy(
                    deck = state.deck.drop(3),
                    board = flopCards,
                    street = PokerStreet.FLOP,
                    playerStreetBet = 0,
                    rivalStreetBet = 0,
                    actionsThisStreet = 0,
                    isPlayerTurn = postflopPlayerFirst
                )
            }
            PokerStreet.FLOP -> {
                val turnCard = state.deck.first()
                SoundEvents.onCardPlay()
                state = state.copy(
                    deck = state.deck.drop(1),
                    board = state.board + turnCard,
                    street = PokerStreet.TURN,
                    playerStreetBet = 0,
                    rivalStreetBet = 0,
                    actionsThisStreet = 0,
                    isPlayerTurn = postflopPlayerFirst
                )
            }
            PokerStreet.TURN -> {
                val riverCard = state.deck.first()
                SoundEvents.onCardPlay()
                state = state.copy(
                    deck = state.deck.drop(1),
                    board = state.board + riverCard,
                    street = PokerStreet.RIVER,
                    playerStreetBet = 0,
                    rivalStreetBet = 0,
                    actionsThisStreet = 0,
                    isPlayerTurn = postflopPlayerFirst
                )
            }
            PokerStreet.RIVER -> {
                resolveShowdown(board = state.board, deck = state.deck)
            }
            else -> Unit
        }
    }

    private fun runoutToShowdown() {
        var currentBoard = state.board
        var currentDeck = state.deck
        while (currentBoard.size < 5 && currentDeck.isNotEmpty()) {
            currentBoard = currentBoard + currentDeck.first()
            currentDeck = currentDeck.drop(1)
        }
        resolveShowdown(board = currentBoard, deck = currentDeck)
    }

    private fun resolveShowdown(board: List<ClassicCard>, deck: List<ClassicCard>) {
        val playerBest = PokerHandEvaluator.evaluateBestHand(state.playerHole + board)
        val rivalBest = PokerHandEvaluator.evaluateBestHand(state.rivalHole + board)
        val pot = state.pot

        val comparison = playerBest.compareTo(rivalBest)
        when {
            comparison > 0 -> {
                val newPlayerChips = state.playerChips + pot
                SoundEvents.onRoundWin()
                val endStreet = if (newPlayerChips >= 5000) PokerStreet.SESSION_WIN else PokerStreet.SHOWDOWN
                state = state.copy(
                    playerChips = newPlayerChips,
                    pot = 0,
                    deck = deck,
                    board = board,
                    isPlayerTurn = false,
                    street = endStreet,
                    roundResult = PokerRoundResult.PLAYER_WIN_SHOWDOWN,
                    lastPotWon = pot,
                    winningHandRank = playerBest.rank
                )
            }
            comparison < 0 -> {
                val newRivalChips = state.rivalChips + pot
                SoundEvents.onOverload()
                val endStreet = if (state.playerChips <= 0) PokerStreet.SESSION_LOSE else PokerStreet.SHOWDOWN
                state = state.copy(
                    rivalChips = newRivalChips,
                    pot = 0,
                    deck = deck,
                    board = board,
                    isPlayerTurn = false,
                    street = endStreet,
                    roundResult = PokerRoundResult.RIVAL_WIN_SHOWDOWN,
                    lastPotWon = pot,
                    winningHandRank = rivalBest.rank
                )
            }
            else -> {
                val half = pot / 2
                val remainder = pot - half
                SoundEvents.onBoutClear()
                state = state.copy(
                    playerChips = state.playerChips + half,
                    rivalChips = state.rivalChips + remainder,
                    pot = 0,
                    deck = deck,
                    board = board,
                    isPlayerTurn = false,
                    street = PokerStreet.SHOWDOWN,
                    roundResult = PokerRoundResult.SPLIT_POT,
                    lastPotWon = half,
                    winningHandRank = playerBest.rank
                )
            }
        }
    }

    private fun evaluateBotStrength(): Float {
        if (state.board.isEmpty()) {
            return PokerHandEvaluator.evaluatePreflopStrength(state.rivalHole)
        }
        val best = PokerHandEvaluator.evaluateBestHand(state.rivalHole + state.board)
        return (best.rank.power / 9f + 0.15f).coerceIn(0f, 1f)
    }

    private fun isHandFinished(): Boolean {
        return state.street in listOf(
            PokerStreet.SHOWDOWN,
            PokerStreet.SESSION_WIN,
            PokerStreet.SESSION_LOSE
        )
    }
}
