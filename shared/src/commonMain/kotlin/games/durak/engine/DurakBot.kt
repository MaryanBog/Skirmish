package games.durak.engine

import common.model.ClassicCard
import model.DurakPhase
import model.DurakState

object DurakBot {

    fun chooseCard(
        state: DurakState,
        botIdx: Int
    ): ClassicCard? {
        val validCards =
            DurakRules.getValidCardsForPlayer(state, botIdx)

        if (validCards.isEmpty()) return null

        return when (state.phase) {
            DurakPhase.ATTACK -> chooseAttack(state, botIdx, validCards)
            DurakPhase.DEFENSE -> chooseDefense(state, botIdx, validCards)
            else -> null
        }
    }

    private fun chooseAttack(
        state: DurakState,
        botIdx: Int,
        validCards: List<ClassicCard>
    ): ClassicCard {
        val bot = state.players[botIdx]
        val defender = state.players.getOrNull(state.defenderIndex)

        val isFirstAttack = state.table.isEmpty()
        val isEndgame = state.deck.isEmpty()
        val defenderCards = defender?.hand?.size ?: 6

        return validCards.minWithOrNull(
            compareBy<ClassicCard> { card ->
                attackScore(
                    card = card,
                    state = state,
                    bot = bot,
                    defenderCards = defenderCards,
                    isFirstAttack = isFirstAttack,
                    isEndgame = isEndgame
                )
            }
                .thenBy { it.rank.value }
                .thenBy { it.suit.ordinal }
        ) ?: validCards.first()
    }

    private fun chooseDefense(
        state: DurakState,
        botIdx: Int,
        validCards: List<ClassicCard>
    ): ClassicCard? {
        val bot = state.players[botIdx]
        val defenderHandSize = bot.hand.size
        val tableCards = state.table.fold(0) { total, pair ->
            total + if (pair.defense == null) 1 else 2
        }

        val trumpCards = validCards.filter {
            it.suit == state.trumpSuit
        }

        val ordinaryCards = validCards.filter {
            it.suit != state.trumpSuit
        }

        /*
         * Если можно отбиться обычной картой,
         * почти всегда делаем это.
         */
        if (ordinaryCards.isNotEmpty()) {
            return ordinaryCards.minWithOrNull(
                compareBy<ClassicCard> { card ->
                    defenseScore(card, state, defenderHandSize)
                }.thenBy { it.rank.value }
            )
        }

        /*
         * Здесь доступны только козыри.
         * Иногда выгоднее взять карты и сохранить козырь.
         */
        val cheapestTrump = trumpCards.minByOrNull {
            defenseScore(it, state, defenderHandSize)
        } ?: return validCards.first()

        val takingPenalty = calculateTakingPenalty(
            state = state,
            defenderHandSize = defenderHandSize,
            tableCards = tableCards
        )

        val trumpCost = defenseScore(
            card = cheapestTrump,
            state = state,
            handSize = defenderHandSize
        )

        /*
         * Если принятие карт дешевле использования козыря,
         * возвращаем null — движок заставит бота взять карты.
         */
        if (takingPenalty < trumpCost) {
            return null
        }

        return cheapestTrump
    }

    private fun attackScore(
        card: ClassicCard,
        state: DurakState,
        bot: model.DurakPlayer,
        defenderCards: Int,
        isFirstAttack: Boolean,
        isEndgame: Boolean
    ): Int {
        var score = card.rank.value

        val isTrump = card.suit == state.trumpSuit
        val sameRankOnTable =
            card.rank.value in state.tableRanks

        /*
         * Козырь — дорогой ресурс.
         * Если колода пуста, его стоимость уменьшается.
         */
        if (isTrump) {
            score += if (isEndgame) {
                ENDGAME_TRUMP_COST
            } else {
                TRUMP_COST
            }
        }

        /*
         * На первом ходу выгодно начинать с младшей некозырной карты.
         */
        if (isFirstAttack && !isTrump) {
            score -= FIRST_ATTACK_BONUS
        }

        /*
         * При подкидывании достоинство, уже присутствующее на столе,
         * создаёт дополнительное давление на защитника.
         */
        if (!isFirstAttack && sameRankOnTable) {
            score -= SAME_RANK_BONUS
        }

        /*
         * Если у защитника мало карт, стараемся давить сильнее.
         */
        if (defenderCards <= 2) {
            if (!isTrump && card.rank.value >= 10) {
                score -= PRESSURE_BONUS
            }

            if (sameRankOnTable) {
                score -= PRESSURE_BONUS
            }
        }

        /*
         * Если у самого бота мало карт, можно играть сильнее,
         * чтобы быстрее закончить партию.
         */
        if (bot.hand.size <= 2 && isEndgame) {
            score -= FINISH_GAME_BONUS
        }

        /*
         * В начале партии бережём старшие карты.
         */
        if (!isEndgame && card.rank.value >= 12) {
            score += HIGH_CARD_RESERVE_COST
        }

        return score
    }

    private fun defenseScore(
        card: ClassicCard,
        state: DurakState,
        handSize: Int
    ): Int {
        var score = card.rank.value

        val isTrump = card.suit == state.trumpSuit
        val isEndgame = state.deck.isEmpty()

        if (isTrump) {
            /*
             * В начале партии козырь особенно дорог.
             * При большой руке его можно тратить чуть охотнее.
             */
            score += if (isEndgame) {
                ENDGAME_TRUMP_DEFENSE_COST
            } else {
                TRUMP_DEFENSE_COST
            }

            if (handSize >= 6) {
                score -= LARGE_HAND_TRUMP_DISCOUNT
            }
        }

        /*
         * Старший козырь должен сохраняться дольше,
         * чем младший.
         */
        if (isTrump && card.rank.value >= 12) {
            score += HIGH_TRUMP_EXTRA_COST
        }

        return score
    }

    private fun calculateTakingPenalty(
        state: DurakState,
        defenderHandSize: Int,
        tableCards: Int
    ): Int {
        var score = tableCards * TAKEN_CARD_COST

        val resultingHandSize = defenderHandSize + tableCards

        /*
         * Большая рука опасна, особенно когда колода уже пуста.
         */
        if (resultingHandSize >= 10) {
            score += OVERLOAD_PENALTY
        }

        if (resultingHandSize >= 14) {
            score += VERY_LARGE_HAND_PENALTY
        }

        /*
         * При пустой колоде брать карты намного опаснее.
         */
        if (state.deck.isEmpty()) {
            score += EMPTY_DECK_TAKING_PENALTY
        }

        /*
         * Если на столе всего одна карта и колода ещё есть,
         * иногда выгоднее принять её, чем потратить козырь.
         */
        if (tableCards == 1 && state.deck.isNotEmpty()) {
            score -= SMALL_ATTACK_TAKING_DISCOUNT
        }

        return score
    }

    private const val TRUMP_COST = 1_000
    private const val ENDGAME_TRUMP_COST = 180

    private const val TRUMP_DEFENSE_COST = 1_200
    private const val ENDGAME_TRUMP_DEFENSE_COST = 220
    private const val HIGH_TRUMP_EXTRA_COST = 250
    private const val LARGE_HAND_TRUMP_DISCOUNT = 120

    private const val FIRST_ATTACK_BONUS = 30
    private const val SAME_RANK_BONUS = 70
    private const val PRESSURE_BONUS = 90
    private const val FINISH_GAME_BONUS = 100

    private const val HIGH_CARD_RESERVE_COST = 80

    private const val TAKEN_CARD_COST = 100
    private const val OVERLOAD_PENALTY = 500
    private const val VERY_LARGE_HAND_PENALTY = 1_000
    private const val EMPTY_DECK_TAKING_PENALTY = 350
    private const val SMALL_ATTACK_TAKING_DISCOUNT = 80
}
