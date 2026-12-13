package games.skirmish.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import games.skirmish.engine.BotArchetype
import games.skirmish.model.RoundEndReason
import games.skirmish.model.SkirmishGameState
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles
import theme.AppTypography

@Composable
fun RoundOverDialog(
    state: SkirmishGameState,
    onNextRound: () -> Unit,
    onNewMatch: () -> Unit,
    onExitToMenu: () -> Unit
) {
    val targetIdx = state.winnerOrLoserIndex ?: 0
    val targetName = if (targetIdx == 0) stringResource(Res.string.player_you)
    else stringResource(BotArchetype.forPlayerIndex(targetIdx).shortNameRes)

    val reasonText = when (state.roundEndReason) {
        RoundEndReason.FIRST_EMPTY_HAND -> stringResource(Res.string.round_over_empty, targetName)
        RoundEndReason.OVERLOAD_14 -> stringResource(Res.string.round_over_overload, targetName)
        null -> ""
    }

    val matchWinner = state.matchWinnerIndex
    val isMatchOver = matchWinner != null

    AlertDialog(
        onDismissRequest = {},
        backgroundColor = AppColors.SurfaceDark,
        shape = AppStyles.DialogShape,
        title = {
            Text(
                text = stringResource(if (isMatchOver) Res.string.match_over_title else Res.string.round_over_title),
                color = if (isMatchOver) AppColors.AccentGold else AppColors.AccentBright,
                style = AppTypography.DialogTitle
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(text = reasonText, color = Color.White, fontSize = 14.sp)

                if (matchWinner != null) {
                    val winnerText = if (matchWinner == 0) stringResource(Res.string.match_winner_you)
                    else stringResource(
                        Res.string.match_winner_bot,
                        stringResource(BotArchetype.forPlayerIndex(matchWinner).shortNameRes)
                    )
                    Text(
                        text = winnerText,
                        color = AppColors.AccentGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp
                    )
                }

                Divider(color = AppColors.DividerColor)
                state.players.forEach { p ->
                    val name = if (p.isHuman) stringResource(Res.string.player_you)
                    else stringResource(BotArchetype.forPlayerIndex(p.index).shortNameRes)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = name, color = AppColors.TextPrimary, fontWeight = FontWeight.Medium)
                        Text(
                            text = stringResource(Res.string.round_earned, p.lastRoundCredits, p.totalCredits),
                            color = if (p.lastRoundCredits > 0) AppColors.AccentGold else AppColors.TextMuted,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = if (isMatchOver) onNewMatch else onNextRound,
                shape = AppStyles.ButtonShape,
                colors = AppStyles.primaryButtonColors()
            ) {
                Text(
                    text = stringResource(if (isMatchOver) Res.string.btn_new_match else Res.string.btn_next_round),
                    style = AppTypography.PrimaryButtonText
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onExitToMenu) {
                Text(text = stringResource(Res.string.btn_menu), color = AppColors.TextSecondary)
            }
        }
    )
}
