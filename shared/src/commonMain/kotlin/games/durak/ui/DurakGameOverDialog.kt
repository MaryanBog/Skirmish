package games.durak.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.AlertDialog
import androidx.compose.material.Button
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import model.DurakState
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles
import theme.AppTypography

@Composable
fun DurakGameOverDialog(
    state: DurakState,
    onBackToHub: () -> Unit,
    onPlayAgain: () -> Unit
) {
    val isFirstPlace = state.firstOutIndex == 0 && state.loserIndex != null && state.loserIndex != 0
    val isLoser = state.loserIndex == 0
    val isDraw = state.loserIndex == null

    val resultRes = when {
        isDraw -> Res.string.durak_draw
        isLoser -> Res.string.durak_lose
        isFirstPlace -> Res.string.durak_win
        else -> Res.string.durak_safe
    }
    val titleColor = when {
        isDraw -> AppColors.AccentGold
        isLoser -> AppColors.AccentDanger
        isFirstPlace -> AppColors.AccentGreen
        else -> AppColors.AccentSoft
    }

    AlertDialog(
        onDismissRequest = {},
        backgroundColor = AppColors.SurfaceDark,
        shape = AppStyles.DialogShape,
        title = {
            Text(
                text = stringResource(Res.string.round_over_title),
                color = AppColors.AccentBright,
                style = AppTypography.DialogTitle,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Text(
                text = stringResource(resultRes),
                color = titleColor,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        buttons = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onBackToHub,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = AppStyles.ButtonShape,
                    border = AppStyles.SubtleBorder,
                    colors = AppStyles.secondaryButtonColors()
                ) {
                    Text(
                        text = stringResource(Res.string.btn_menu),
                        style = AppTypography.ButtonText,
                        maxLines = 1
                    )
                }
                Button(
                    onClick = onPlayAgain,
                    modifier = Modifier.weight(1f).height(42.dp),
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors()
                ) {
                    Text(
                        text = stringResource(Res.string.durak_play_again),
                        style = AppTypography.PrimaryButtonText,
                        maxLines = 1
                    )
                }
            }
        }
    )
}
