package games.skirmish.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import games.skirmish.engine.BotArchetype
import games.skirmish.model.PlayerState
import games.skirmish.model.SkirmishGameState
import games.skirmish.model.TurnPhase
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun GameTopBar(
    state: SkirmishGameState,
    human: PlayerState?,
    bots: List<PlayerState>,
    splitBotsRow: Boolean,
    onOpenMenu: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().heightIn(min = 28.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.tourTarget(TourTarget.DECK_AND_TRUMP),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "#${state.roundNumber}",
                    color = AppColors.TextMuted,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    softWrap = false
                )
                Text(
                    text = "🂠 ${state.drawPile.size}",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    softWrap = false
                )

                Row(
                    modifier = Modifier
                        .background(AppColors.BadgeDark, AppStyles.ChipShape)
                        .border(1.dp, state.trumpFaction.accentColor, AppStyles.ChipShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(state.trumpFaction.emblem),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(state.trumpFaction.accentColor),
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = stringResource(state.trumpFaction.titleRes),
                        color = state.trumpFaction.accentColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        softWrap = false,
                        maxLines = 1
                    )
                }
            }

            if (!splitBotsRow) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    bots.forEach { bot -> BotStatusChip(bot = bot, state = state) }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (human != null) {
                    HumanStatusChip(human = human, state = state)
                }
                OutlinedButton(
                    onClick = onOpenMenu,
                    border = AppStyles.SubtleBorder,
                    colors = AppStyles.iconButtonColors(),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.height(24.dp)
                ) {
                    Text(text = "☰", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        if (splitBotsRow && bots.isNotEmpty()) {
            LazyRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
            ) {
                items(bots, key = { it.index }) { bot ->
                    BotStatusChip(bot = bot, state = state)
                }
            }
        }
    }
}

@Composable
private fun HumanStatusChip(human: PlayerState, state: SkirmishGameState) {
    val isActive = state.isHumanTurn
    Row(
        modifier = Modifier
            .tourTarget(TourTarget.PLAYER_STATS)
            .background(if (isActive) AppColors.CardActive else AppColors.BadgeDark, AppStyles.ChipShape)
            .border(1.dp, if (isActive) AppColors.AccentBright else AppColors.AccentPrimary.copy(alpha = 0.55f), AppStyles.ChipShape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(Res.string.player_you),
            color = AppColors.AccentBright,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            softWrap = false,
            maxLines = 1
        )
        Text(
            text = "${human.hand.size}/14",
            color = if (human.hand.size >= 11) AppColors.AccentDanger else AppColors.AccentSoft,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            softWrap = false,
            maxLines = 1
        )
        Text(
            text = "${human.totalCredits}Cr",
            color = AppColors.AccentGold,
            fontWeight = FontWeight.Bold,
            fontSize = 10.sp,
            softWrap = false,
            maxLines = 1
        )
    }
}

@Composable
private fun BotStatusChip(bot: PlayerState, state: SkirmishGameState) {
    val isActive = bot.index == state.activePlayerIndex && state.phase != TurnPhase.ROUND_OVER
    Row(
        modifier = Modifier
            .background(if (isActive) AppColors.CardActive else AppColors.CardBackground, AppStyles.ChipShape)
            .border(1.dp, if (isActive) AppColors.AccentGreen else AppColors.DividerColor, AppStyles.ChipShape)
            .padding(horizontal = 6.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(BotArchetype.forPlayerIndex(bot.index).shortNameRes),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            softWrap = false,
            maxLines = 1
        )
        Text(
            text = "${bot.hand.size}/14",
            color = if (bot.hand.size >= 11) AppColors.AccentDanger else AppColors.AccentSoft,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            softWrap = false,
            maxLines = 1
        )
        Text(
            text = "${bot.totalCredits}Cr",
            color = AppColors.AccentGold,
            fontSize = 10.sp,
            softWrap = false,
            maxLines = 1
        )
    }
}
