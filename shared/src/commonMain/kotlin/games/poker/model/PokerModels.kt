package games.poker.model

import common.model.ClassicCard

enum class PokerStreet {
    PREFLOP,
    FLOP,
    TURN,
    RIVER,
    SHOWDOWN,
    SESSION_WIN,
    SESSION_LOSE
}

enum class PokerHandRank(val power: Int) {
    HIGH_CARD(1),
    ONE_PAIR(2),
    TWO_PAIR(3),
    THREE_OF_A_KIND(4),
    STRAIGHT(5),
    FLUSH(6),
    FULL_HOUSE(7),
    FOUR_OF_A_KIND(8),
    STRAIGHT_FLUSH(9)
}

data class EvaluatedPokerHand(
    val rank: PokerHandRank,
    val tieBreakers: List<Int>
) : Comparable<EvaluatedPokerHand> {
    override fun compareTo(other: EvaluatedPokerHand): Int {
        if (rank.power != other.rank.power) {
            return rank.power.compareTo(other.rank.power)
        }
        val count = minOf(tieBreakers.size, other.tieBreakers.size)
        for (i in 0 until count) {
            if (tieBreakers[i] != other.tieBreakers[i]) {
                return tieBreakers[i].compareTo(other.tieBreakers[i])
            }
        }
        return 0
    }
}

enum class PokerRoundResult {
    NONE,
    PLAYER_WIN_SHOWDOWN,
    RIVAL_WIN_SHOWDOWN,
    SPLIT_POT,
    RIVAL_FOLDED,
    PLAYER_FOLDED
}

data class PokerState(
    val playerChips: Int = 2500,
    val rivalChips: Int = 2500,
    val pot: Int = 0,
    val playerStreetBet: Int = 0,
    val rivalStreetBet: Int = 0,
    val smallBlind: Int = 50,
    val bigBlind: Int = 100,
    val isPlayerDealer: Boolean = true,
    val isPlayerTurn: Boolean = true,
    val actionsThisStreet: Int = 0,
    val deck: List<ClassicCard> = emptyList(),
    val playerHole: List<ClassicCard> = emptyList(),
    val rivalHole: List<ClassicCard> = emptyList(),
    val board: List<ClassicCard> = emptyList(),
    val street: PokerStreet = PokerStreet.PREFLOP,
    val roundResult: PokerRoundResult = PokerRoundResult.NONE,
    val lastPotWon: Int = 0,
    val winningHandRank: PokerHandRank? = null
) {
    val callAmount: Int
        get() = (rivalStreetBet - playerStreetBet).coerceAtLeast(0).coerceAtMost(playerChips)

    val canCheck: Boolean
        get() = isPlayerTurn && callAmount == 0 && street !in listOf(
            PokerStreet.SHOWDOWN,
            PokerStreet.SESSION_WIN,
            PokerStreet.SESSION_LOSE
        )

    val canRaise: Boolean
        get() = isPlayerTurn &&
                playerChips > callAmount &&
                rivalChips > 0 &&
                street !in listOf(PokerStreet.SHOWDOWN, PokerStreet.SESSION_WIN, PokerStreet.SESSION_LOSE)

    val raiseStep: Int
        get() = bigBlind.coerceAtMost((playerChips - callAmount).coerceAtLeast(0))
}
