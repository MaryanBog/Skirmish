package games.blackjack.engine

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import common.engine.SoundEvents
import common.model.ClassicCard
import games.blackjack.model.BlackjackOutcome
import games.blackjack.model.BlackjackPhase
import games.blackjack.model.BlackjackState

class BlackjackEngine {
    var state by mutableStateOf(BlackjackState())
        private set

    init {
        startNewSession()
    }

    fun startNewSession() {
        state = BlackjackState(
            credits = 1000,
            targetCredits = 5000,
            currentBet = 100,
            lastDelta = 0,
            shoe = BlackjackRules.buildShuffledShoe(),
            pendingDealQueue = emptyList(),
            playerHand = emptyList(),
            dealerHand = emptyList(),
            hideDealerHoleCard = false,
            phase = BlackjackPhase.BETTING,
            outcome = BlackjackOutcome.NONE
        )
        SoundEvents.onRoundStart()
    }

    fun selectBet(amount: Int) {
        if (state.phase != BlackjackPhase.BETTING) return
        val maxAllowed = state.credits.coerceAtLeast(10)
        val clamped = amount.coerceIn(10, maxAllowed)
        state = state.copy(currentBet = clamped)
    }

    fun deal() {
        if (state.phase != BlackjackPhase.BETTING) return
        val bet = state.currentBet.coerceAtMost(state.credits)
        if (bet <= 0) return

        val shoe = if (state.shoe.size < 20) {
            BlackjackRules.buildShuffledShoe()
        } else {
            state.shoe
        }

        val queue = shoe.take(4)
        val remainingShoe = shoe.drop(4)
        val remainingCredits = state.credits - bet

        state = state.copy(
            credits = remainingCredits,
            currentBet = bet,
            lastDelta = 0,
            shoe = remainingShoe,
            pendingDealQueue = queue,
            playerHand = emptyList(),
            dealerHand = emptyList(),
            hideDealerHoleCard = true,
            phase = BlackjackPhase.DEALING,
            outcome = BlackjackOutcome.NONE
        )
    }

    fun performDealStep() {
        if (state.phase != BlackjackPhase.DEALING) return
        val queue = state.pendingDealQueue
        if (queue.isEmpty()) return

        val nextCard = queue.first()
        val remainingQueue = queue.drop(1)
        val dealtCount = 4 - queue.size

        val newPlayerHand = if (dealtCount % 2 == 0) state.playerHand + nextCard else state.playerHand
        val newDealerHand = if (dealtCount % 2 == 1) state.dealerHand + nextCard else state.dealerHand

        SoundEvents.onCardPlay()

        if (remainingQueue.isNotEmpty()) {
            state = state.copy(
                pendingDealQueue = remainingQueue,
                playerHand = newPlayerHand,
                dealerHand = newDealerHand
            )
        } else {
            val playerNatural = BlackjackRules.isNaturalBlackjack(newPlayerHand)
            val dealerNatural = BlackjackRules.isNaturalBlackjack(newDealerHand)

            if (playerNatural || dealerNatural) {
                resolveImmediateNaturals(
                    shoe = state.shoe,
                    remainingCredits = state.credits,
                    bet = state.currentBet,
                    playerHand = newPlayerHand,
                    dealerHand = newDealerHand,
                    playerNatural = playerNatural,
                    dealerNatural = dealerNatural
                )
            } else {
                state = state.copy(
                    pendingDealQueue = emptyList(),
                    playerHand = newPlayerHand,
                    dealerHand = newDealerHand,
                    hideDealerHoleCard = true,
                    phase = BlackjackPhase.PLAYER_TURN
                )
            }
        }
    }

    fun hit() {
        if (state.phase != BlackjackPhase.PLAYER_TURN) return
        val shoe = if (state.shoe.isEmpty()) BlackjackRules.buildShuffledShoe() else state.shoe
        val drawn = shoe.first()
        val newHand = state.playerHand + drawn
        val score = BlackjackRules.calculateScore(newHand)

        SoundEvents.onCardPlay()

        if (score > 21) {
            finishRound(
                shoe = shoe.drop(1),
                creditsAfterPayout = state.credits,
                bet = state.currentBet,
                delta = -state.currentBet,
                playerHand = newHand,
                dealerHand = state.dealerHand,
                outcome = BlackjackOutcome.BUST
            )
        } else if (score == 21) {
            state = state.copy(
                shoe = shoe.drop(1),
                playerHand = newHand,
                hideDealerHoleCard = false,
                phase = BlackjackPhase.DEALER_TURN
            )
        } else {
            state = state.copy(
                shoe = shoe.drop(1),
                playerHand = newHand
            )
        }
    }

    fun stand() {
        if (state.phase != BlackjackPhase.PLAYER_TURN) return
        state = state.copy(
            hideDealerHoleCard = false,
            phase = BlackjackPhase.DEALER_TURN
        )
    }

    fun doubleDown() {
        if (!state.canDouble) return
        val extraBet = state.currentBet
        val totalBet = extraBet * 2
        val remainingCredits = state.credits - extraBet

        val shoe = if (state.shoe.isEmpty()) BlackjackRules.buildShuffledShoe() else state.shoe
        val drawn = shoe.first()
        val newHand = state.playerHand + drawn
        val score = BlackjackRules.calculateScore(newHand)

        SoundEvents.onCardPlay()

        if (score > 21) {
            finishRound(
                shoe = shoe.drop(1),
                creditsAfterPayout = remainingCredits,
                bet = totalBet,
                delta = -totalBet,
                playerHand = newHand,
                dealerHand = state.dealerHand,
                outcome = BlackjackOutcome.BUST
            )
        } else {
            state = state.copy(
                credits = remainingCredits,
                currentBet = totalBet,
                shoe = shoe.drop(1),
                playerHand = newHand,
                hideDealerHoleCard = false,
                phase = BlackjackPhase.DEALER_TURN
            )
        }
    }

    fun performDealerStep() {
        if (state.phase != BlackjackPhase.DEALER_TURN) return
        val dealerScore = BlackjackRules.calculateScore(state.dealerHand)

        if (dealerScore < 17) {
            val shoe = if (state.shoe.isEmpty()) BlackjackRules.buildShuffledShoe() else state.shoe
            val drawn = shoe.first()
            SoundEvents.onCardPlay()
            state = state.copy(
                shoe = shoe.drop(1),
                dealerHand = state.dealerHand + drawn
            )
        } else {
            val playerScore = BlackjackRules.calculateScore(state.playerHand)
            val bet = state.currentBet

            when {
                dealerScore > 21 || playerScore > dealerScore -> {
                    finishRound(
                        shoe = state.shoe,
                        creditsAfterPayout = state.credits + bet * 2,
                        bet = bet,
                        delta = bet,
                        playerHand = state.playerHand,
                        dealerHand = state.dealerHand,
                        outcome = BlackjackOutcome.WIN
                    )
                }
                playerScore == dealerScore -> {
                    finishRound(
                        shoe = state.shoe,
                        creditsAfterPayout = state.credits + bet,
                        bet = bet,
                        delta = 0,
                        playerHand = state.playerHand,
                        dealerHand = state.dealerHand,
                        outcome = BlackjackOutcome.PUSH
                    )
                }
                else -> {
                    finishRound(
                        shoe = state.shoe,
                        creditsAfterPayout = state.credits,
                        bet = bet,
                        delta = -bet,
                        playerHand = state.playerHand,
                        dealerHand = state.dealerHand,
                        outcome = BlackjackOutcome.LOSE
                    )
                }
            }
        }
    }

    fun prepareNextHand() {
        if (state.phase != BlackjackPhase.ROUND_OVER) return
        val nextBet = state.currentBet.coerceAtMost(state.credits).coerceAtLeast(10)
        state = state.copy(
            currentBet = nextBet,
            lastDelta = 0,
            pendingDealQueue = emptyList(),
            playerHand = emptyList(),
            dealerHand = emptyList(),
            hideDealerHoleCard = false,
            phase = BlackjackPhase.BETTING,
            outcome = BlackjackOutcome.NONE
        )
        SoundEvents.onBoutClear()
    }

    private fun resolveImmediateNaturals(
        shoe: List<ClassicCard>,
        remainingCredits: Int,
        bet: Int,
        playerHand: List<ClassicCard>,
        dealerHand: List<ClassicCard>,
        playerNatural: Boolean,
        dealerNatural: Boolean
    ) {
        when {
            playerNatural && dealerNatural -> {
                finishRound(
                    shoe = shoe,
                    creditsAfterPayout = remainingCredits + bet,
                    bet = bet,
                    delta = 0,
                    playerHand = playerHand,
                    dealerHand = dealerHand,
                    outcome = BlackjackOutcome.PUSH
                )
            }
            playerNatural -> {
                val profit = (bet * 3) / 2
                finishRound(
                    shoe = shoe,
                    creditsAfterPayout = remainingCredits + bet + profit,
                    bet = bet,
                    delta = profit,
                    playerHand = playerHand,
                    dealerHand = dealerHand,
                    outcome = BlackjackOutcome.BLACKJACK
                )
            }
            else -> {
                finishRound(
                    shoe = shoe,
                    creditsAfterPayout = remainingCredits,
                    bet = bet,
                    delta = -bet,
                    playerHand = playerHand,
                    dealerHand = dealerHand,
                    outcome = BlackjackOutcome.LOSE
                )
            }
        }
    }

    private fun finishRound(
        shoe: List<ClassicCard>,
        creditsAfterPayout: Int,
        bet: Int,
        delta: Int,
        playerHand: List<ClassicCard>,
        dealerHand: List<ClassicCard>,
        outcome: BlackjackOutcome
    ) {
        val nextPhase = when {
            creditsAfterPayout >= state.targetCredits -> {
                SoundEvents.onRoundWin()
                BlackjackPhase.SESSION_WIN
            }
            creditsAfterPayout <= 0 -> {
                SoundEvents.onOverload()
                BlackjackPhase.SESSION_LOSE
            }
            else -> {
                if (delta > 0) SoundEvents.onRoundWin()
                else if (delta < 0) SoundEvents.onOverload()
                BlackjackPhase.ROUND_OVER
            }
        }

        state = state.copy(
            credits = creditsAfterPayout,
            currentBet = bet,
            lastDelta = delta,
            shoe = shoe,
            pendingDealQueue = emptyList(),
            playerHand = playerHand,
            dealerHand = dealerHand,
            hideDealerHoleCard = false,
            phase = nextPhase,
            outcome = outcome
        )
    }
}
