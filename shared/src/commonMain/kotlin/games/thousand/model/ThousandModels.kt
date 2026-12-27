package games.thousand.model

import common.model.CardSuit
import common.model.ClassicCard

enum class ThousandPhase {
    BIDDING,        // Торги от 100 с шагом 5
    TALON_REVEAL,   // Показ 3 карт прикупа всем игрокам (~2.8 сек)
    DISCARDING,     // Победитель торгов отдаёт по 1 карте каждому сопернику
    DECLARE_BID,    // Победитель торгов может повысить итоговый заказ после сноса
    PLAYING,        // Розыгрыш 8 взяток
    TRICK_CLEANUP,  // Пауза 1.1 сек после 3-й карты во взятке
    ROUND_OVER,     // Итоги раунда (выполнил / сел / бочка / болты)
    MATCH_WIN,      // Игрок первым набрал 1000+ очков (+1 Трофей)
    MATCH_LOSE      // Бот первым набрал 1000+ очков
}

data class ThousandTrickCard(
    val playerIndex: Int,
    val card: ClassicCard
)

data class ThousandPlayer(
    val index: Int,
    val isHuman: Boolean,
    val hand: List<ClassicCard> = emptyList(),
    val takenCards: List<ClassicCard> = emptyList(),
    val marriagePoints: Int = 0,
    val roundRawPoints: Int = 0,
    val totalScore: Int = 0,
    val bolts: Int = 0,
    val isOnBarrel: Boolean = false,
    val barrelAttempts: Int = 0,
    val hasPassedBid: Boolean = false,
    val currentBid: Int? = null
)

data class ThousandState(
    val roundNumber: Int = 1,
    val dealerIndex: Int = 0,
    val players: List<ThousandPlayer> = emptyList(),
    val talon: List<ClassicCard> = emptyList(),
    val currentBid: Int = 100,
    val bidderIndex: Int = 1,
    val activePlayerIndex: Int = 1,
    val selectedDiscardIds: Set<String> = emptySet(),
    val currentTrick: List<ThousandTrickCard> = emptyList(),
    val leadSuit: CardSuit? = null,
    val trumpSuit: CardSuit? = null,
    val lastMarriageSuit: CardSuit? = null,
    val lastMarriagePlayerIndex: Int? = null,
    val lastTrickWinnerIndex: Int? = null,
    val lastRoundSummary: String = "",
    val lastRoundDeltaByPlayer: Map<Int, Int> = emptyMap(),
    val matchWinnerIndex: Int? = null,
    val phase: ThousandPhase = ThousandPhase.BIDDING
) {
    val humanPlayer: ThousandPlayer? get() = players.firstOrNull { it.isHuman }
    val isHumanTurn: Boolean get() = activePlayerIndex == 0 && (
        phase == ThousandPhase.BIDDING ||
        phase == ThousandPhase.DISCARDING ||
        phase == ThousandPhase.DECLARE_BID ||
        phase == ThousandPhase.PLAYING
    )
}
