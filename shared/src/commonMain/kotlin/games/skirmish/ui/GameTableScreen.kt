package games.skirmish.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import games.skirmish.engine.SkirmishEngine
import theme.AppColors

@Composable
fun GameTableScreen(
    engine: SkirmishEngine,
    onOpenMenu: () -> Unit
) {
    val s = engine.state
    val human = s.players.firstOrNull { it.isHuman }
    val bots = s.players.filter { !it.isHuman }
    val validCards = if (s.isHumanTurn) engine.getValidCardsForActivePlayer().toSet() else emptySet()

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().background(AppColors.Background).padding(4.dp)
    ) {
        val isPortrait = maxHeight > maxWidth
        val splitBotsRow = isPortrait || bots.size > 2

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            GameTopBar(
                state = s,
                human = human,
                bots = bots,
                splitBotsRow = splitBotsRow,
                onOpenMenu = onOpenMenu
            )

            GameTableZone(
                state = s,
                isPortrait = isPortrait,
                onTakeCards = { engine.defenderTakeCards() },
                onPassThrowIn = { engine.passThrowIn() },
                modifier = Modifier.weight(1f)
            )

            if (human != null) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp)
                        .tourTarget(TourTarget.PLAYER_HAND),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    items(human.hand, key = { it.id }) { card ->
                        val canPlay = s.isHumanTurn && card in validCards
                        FighterCardView(
                            card = card,
                            isTrump = card.faction == s.trumpFaction,
                            isHighlighted = canPlay,
                            isDimmed = s.isHumanTurn && !canPlay,
                            compact = false,
                            onClick = if (canPlay) ({ engine.playCard(card) }) else null
                        )
                    }
                }
            }
        }
    }
}
