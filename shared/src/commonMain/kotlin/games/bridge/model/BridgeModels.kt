package games.bridge.model

import games.bridge.engine.BridgeRules
import common.model.CardSuit
import common.model.ClassicCard

enum class BridgePhase {
    PLAYING,
    CHOOSING_SUIT,
    ROUND_OVER,
    MATCH_WIN,
    MATCH_LOSE
}

data class BridgePlayer(
    val index: Int,
    val isHuman: Boolean,
    val hand: List<ClassicCard> = emptyList(),
    val score: Int = 0,
    val isEliminated: Boolean = false
)

data class BridgeState(
    val players: List<BridgePlayer> = emptyList(),
    val drawPile: List<ClassicCard> = emptyList(),
    val discardPile: List<ClassicCard> = emptyList(),
    val activeSuit: CardSuit = CardSuit.HEARTS,
    val activePlayerIndex: Int = 0,
    val hasDrawnThisTurn: Boolean = false,
    val stackedRankValue: Int? = null,
    val mustPlay: Boolean = false,
    val pendingPenalty: Int = 0,
    val roundWinnerIndex: Int = 0,
    val lastRoundPointsAdded: Map<Int, Int> = emptyMap(),
    val lastActorIndex: Int? = null,
    val lastPlayedCard: ClassicCard? = null,
    val lastDrewCard: Boolean = false,
    val phase: BridgePhase = BridgePhase.PLAYING
) {
    val canRecycle: Boolean get() = drawPile.isNotEmpty() || discardPile.size > 1
    val hasValidCard: Boolean get() = players.getOrNull(activePlayerIndex)?.hand?.any { BridgeRules.canPlayCard(it, this) } == true
    val canDraw: Boolean get() = stackedRankValue == null && canRecycle &&
        (if (mustPlay) !hasValidCard else !hasDrawnThisTurn)
    val canPass: Boolean get() = stackedRankValue != null ||
        (if (mustPlay) !canRecycle && !hasValidCard else hasDrawnThisTurn || !canRecycle)
    val topDiscard: ClassicCard? get() = discardPile.lastOrNull()
    val humanPlayer: BridgePlayer? get() = players.firstOrNull { it.isHuman }
    val isHumanTurn: Boolean get() = phase == BridgePhase.PLAYING && activePlayerIndex == 0
}
