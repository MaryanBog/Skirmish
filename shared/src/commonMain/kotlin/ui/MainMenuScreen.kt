package ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun MainMenuScreen(
    selectedPlayers: Int,
    trophies: Int,
    onOpenMenu: () -> Unit,
    onSelectPlayers: (Int) -> Unit,
    onStartGame: () -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight

        Image(
            painter = painterResource(Res.drawable.menu_bg),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0x990A1116),
                            Color(0x330A1116),
                            Color(0xD90A1116)
                        )
                    )
                )
        )

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .height(34.dp)
                .background(AppColors.CardBackground.copy(alpha = 0.85f), AppStyles.ChipShape)
                .border(AppStyles.SubtleBorder, AppStyles.ChipShape)
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🏆 $trophies",
                color = AppColors.AccentGold,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 15.sp
            )
        }

        OutlinedButton(
            onClick = onOpenMenu,
            modifier = Modifier.align(Alignment.TopEnd).padding(16.dp).height(34.dp),
            border = AppStyles.AccentBorder,
            colors = AppStyles.accentOutlinedColors(),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
            shape = AppStyles.ChipShape
        ) {
            Text(text = "☰", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.AccentBright)
        }

        // Заголовок сверху над крейсером
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = if (isLandscape) 46.dp else 80.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "HULLHAVEN",
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                letterSpacing = 5.sp
            )
            Text(
                text = "SKIRMISH",
                color = AppColors.AccentBright,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp,
                letterSpacing = 6.sp
            )
        }

        // Кнопки снизу под крейсером с комфортным отступом от края
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(
                    bottom = if (isLandscape) 20.dp else 64.dp,
                    start = 24.dp,
                    end = 24.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(Res.string.menu_subtitle),
                color = AppColors.TextPrimary,
                fontSize = 14.sp
            )
            Spacer(Modifier.height(10.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                listOf(2, 3, 4, 5).forEach { count ->
                    val isSelected = count == selectedPlayers
                    OutlinedButton(
                        onClick = { onSelectPlayers(count) },
                        border = if (isSelected) AppStyles.ActiveBorder else AppStyles.MutedBorder,
                        colors = ButtonDefaults.outlinedButtonColors(
                            backgroundColor = if (isSelected) AppColors.CardActive.copy(alpha = 0.92f) else AppColors.CardBackground.copy(alpha = 0.85f),
                            contentColor = if (isSelected) AppColors.AccentGreen else Color.White
                        ),
                        shape = AppStyles.ButtonShape
                    ) {
                        Text(
                            text = count.toString(),
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "${stringResource(Res.string.menu_players_count, selectedPlayers)}  •  🏆 5000 Cr",
                color = AppColors.AccentSoft,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp
            )
            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onStartGame,
                colors = AppStyles.primaryButtonColors(),
                shape = AppStyles.ButtonShape,
                modifier = Modifier.height(48.dp).width(220.dp)
            ) {
                Text(
                    text = stringResource(Res.string.menu_start),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }
    }
}
