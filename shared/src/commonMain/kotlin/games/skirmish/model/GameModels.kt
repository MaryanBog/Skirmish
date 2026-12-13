package games.skirmish.model

enum class TurnPhase {
    ATTACK,
    DEFENSE,
    THROW_IN,
    BOUT_CLEANUP,
    ROUND_OVER
}

enum class RoundEndReason {
    FIRST_EMPTY_HAND,
    OVERLOAD_14
}

data class TablePair(
    val attack: FighterCard,
    val defense: FighterCard? = null
)

data class PlayerState(
    val index: Int,
    val isHuman: Boolean,
    val hand: Array<FighterCard> = emptyArray(),
    val totalCredits: Int = 0,
    val lastRoundCredits: Int = 0
) {
    override fun equals(other: Any?): Boolean =
        other is PlayerState && index == other.index && hand.contentEquals(other.hand) && totalCredits == other.totalCredits

    override fun hashCode(): Int = 31 * index + hand.contentHashCode()
}

data class SkirmishGameState(
    val playersCount: Int = 2,
    val players: Array<PlayerState> = emptyArray(),
    val drawPile: Array<FighterCard> = emptyArray(),
    val discardPile: Array<FighterCard> = emptyArray(),
    val trumpFaction: Faction = Faction.HUMAN,
    val trumpBottomCard: FighterCard? = null,
    val table: Array<TablePair> = emptyArray(),
    val phase: TurnPhase = TurnPhase.ATTACK,
    val attackerIndex: Int = 0,
    val defenderIndex: Int = 1,
    val activePlayerIndex: Int = 0,
    val throwInQueue: IntArray = intArrayOf(),
    val roundNumber: Int = 1,
    val roundEndReason: RoundEndReason? = null,
    val winnerOrLoserIndex: Int? = null,
    val matchWinnerIndex: Int? = null

) {
    val activePlayer: PlayerState? get() = players.getOrNull(activePlayerIndex)
    val isHumanTurn: Boolean get() = activePlayer?.isHuman == true && phase != TurnPhase.ROUND_OVER

    override fun equals(other: Any?): Boolean = this === other
    override fun hashCode(): Int = roundNumber * 31 + activePlayerIndex
}
