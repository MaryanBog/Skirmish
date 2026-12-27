package games.hearts.model

import common.model.CardSuit
import common.model.ClassicCard

enum class HeartsPhase {
    PASSING,
    PLAYING,
    TRICK_CLEANUP,
    ROUND_OVER,
    MATCH_WIN,
    MATCH_LOSE
}

enum class PassDirection(val offset: Int) {
    LEFT(1),
    RIGHT(3),
    ACROSS(2),
    NONE(0);

    companion object {
        fun forRound(roundNumber: Int): PassDirection = when (roundNumber % 4) {
            1 -> LEFT
            2 -> RIGHT
            3 -> ACROSS
            else -> NONE
        }
    }
}

data class TrickCard(
    val playerIndex: Int,
    val card: ClassicCard
)

data class HeartsPlayer(
    val index: Int,
    val isHuman: Boolean,
    val hand: List<ClassicCard> = emptyList(),
    val takenCards: List<ClassicCard> = emptyList(),
    val roundPoints: Int = 0,
    val totalScore: Int = 0
)

data class HeartsState(
    val roundNumber: Int = 1,
    val passDirection: PassDirection = PassDirection.LEFT,
    val selectedPassCardIds: Set<String> = emptySet(),
    val players: List<HeartsPlayer> = emptyList(),
    val currentTrick: List<TrickCard> = emptyList(),
    val leadSuit: CardSuit? = null,
    val activePlayerIndex: Int = 0,
    val isFirstTrick: Boolean = true,
    val isHeartsBroken: Boolean = false,
    val lastTrickWinnerIndex: Int? = null,
    val moonShooterIndex: Int? = null,
    val lastRoundPointsAdded: Map<Int, Int> = emptyMap(),
    val matchWinnerIndex: Int? = null,
    val phase: HeartsPhase = HeartsPhase.PASSING
) {
    val humanPlayer: HeartsPlayer? get() = players.firstOrNull { it.isHuman }
    val isHumanTurn: Boolean get() = phase == HeartsPhase.PLAYING && activePlayerIndex == 0
}
