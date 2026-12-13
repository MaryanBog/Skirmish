package common.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

enum class HubGameType {
    SKIRMISH,
    DURAK,
    BLACKJACK,
    POKER
}

@Composable
fun GameHubScreen(
    trophies: Int,
    onOpenMenu: () -> Unit,
    onSelectGame: (HubGameType) -> Unit
) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isLandscape = maxWidth > maxHeight

        HexGridBackground(modifier = Modifier.fillMaxSize())

        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(16.dp)
                .height(34.dp)
                .background(AppColors.CardBackground.copy(alpha = 0.9f), AppStyles.ChipShape)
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

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    top = if (isLandscape) 44.dp else 64.dp,
                    bottom = 20.dp,
                    start = 16.dp,
                    end = 16.dp
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "HULLHAVEN",
                color = AppColors.TextOnLightTable,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 28.sp,
                letterSpacing = 5.sp
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(Res.string.hub_subtitle),
                color = AppColors.TextOnLightTable.copy(alpha = 0.78f),
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                letterSpacing = 1.5.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(if (isLandscape) 18.dp else 24.dp))

            if (isLandscape) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val landscapeCardMod = Modifier.weight(1f).height(225.dp)
                    GameTableCardItem(
                        title = stringResource(Res.string.hub_game_skirmish_title),
                        description = stringResource(Res.string.hub_game_skirmish_desc),
                        previewRes = Res.drawable.menu_bg,
                        accentColor = AppColors.AccentBright,
                        enabled = true,
                        onClick = { onSelectGame(HubGameType.SKIRMISH) },
                        modifier = landscapeCardMod
                    )
                    GameTableCardItem(
                        title = stringResource(Res.string.hub_game_durak_title),
                        description = stringResource(Res.string.hub_game_durak_desc),
                        previewRes = Res.drawable.king_trump,
                        accentColor = AppColors.AccentGold,
                        enabled = true,
                        onClick = { onSelectGame(HubGameType.DURAK) },
                        modifier = landscapeCardMod
                    )
                    GameTableCardItem(
                        title = stringResource(Res.string.hub_game_blackjack_title),
                        description = stringResource(Res.string.hub_game_blackjack_desc),
                        previewRes = Res.drawable.ace_spades,
                        accentColor = AppColors.AccentGreen,
                        enabled = true,
                        onClick = { onSelectGame(HubGameType.BLACKJACK) },
                        modifier = landscapeCardMod
                    )
                    GameTableCardItem(
                        title = stringResource(Res.string.hub_game_poker_title),
                        description = stringResource(Res.string.hub_game_poker_desc),
                        previewRes = Res.drawable.queen_melania,
                        accentColor = AppColors.AccentTrump,
                        enabled = true,
                        onClick = { onSelectGame(HubGameType.POKER) },
                        modifier = landscapeCardMod
                    )
                }
            } else {
                val portraitCardMod = Modifier.width(156.dp).height(215.dp)
                Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        GameTableCardItem(
                            title = stringResource(Res.string.hub_game_skirmish_title),
                            description = stringResource(Res.string.hub_game_skirmish_desc),
                            previewRes = Res.drawable.menu_bg,
                            accentColor = AppColors.AccentBright,
                            enabled = true,
                            onClick = { onSelectGame(HubGameType.SKIRMISH) },
                            modifier = portraitCardMod
                        )
                        GameTableCardItem(
                            title = stringResource(Res.string.hub_game_durak_title),
                            description = stringResource(Res.string.hub_game_durak_desc),
                            previewRes = Res.drawable.king_trump,
                            accentColor = AppColors.AccentGold,
                            enabled = true,
                            onClick = { onSelectGame(HubGameType.DURAK) },
                            modifier = portraitCardMod
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        GameTableCardItem(
                            title = stringResource(Res.string.hub_game_blackjack_title),
                            description = stringResource(Res.string.hub_game_blackjack_desc),
                            previewRes = Res.drawable.ace_spades,
                            accentColor = AppColors.AccentGreen,
                            enabled = true,
                            onClick = { onSelectGame(HubGameType.BLACKJACK) },
                            modifier = portraitCardMod
                        )
                        GameTableCardItem(
                            title = stringResource(Res.string.hub_game_poker_title),
                            description = stringResource(Res.string.hub_game_poker_desc),
                            previewRes = Res.drawable.queen_melania,
                            accentColor = AppColors.AccentTrump,
                            enabled = true,
                            onClick = { onSelectGame(HubGameType.POKER) },
                            modifier = portraitCardMod
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTableCardItem(
    title: String,
    description: String,
    previewRes: DrawableResource,
    accentColor: Color,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.72f)
            .then(if (enabled) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (enabled) 2.dp else 1.5.dp, accentColor),
        backgroundColor = AppColors.CardBackground,
        elevation = if (enabled) 8.dp else 3.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(previewRes),
                contentDescription = title,
                contentScale = if (previewRes == Res.drawable.menu_bg) ContentScale.Crop else ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(if (previewRes == Res.drawable.menu_bg) 0.dp else 14.dp)
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0x33080E12),
                                Color(0x99080E12),
                                Color(0xF2080E12)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = title,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(4.dp))

                Box(
                    modifier = Modifier.height(30.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = description,
                        color = AppColors.TextSecondary,
                        fontSize = 11.sp,
                        lineHeight = 14.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(Modifier.height(8.dp))

                Box(
                    modifier = Modifier
                        .width(104.dp)
                        .height(26.dp)
                        .background(
                            if (enabled) accentColor.copy(alpha = 0.2f) else AppColors.BadgeDark,
                            AppStyles.ChipShape
                        )
                        .border(1.dp, accentColor, AppStyles.ChipShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(if (enabled) Res.string.hub_play else Res.string.hub_game_soon_title),
                        color = if (enabled) accentColor else AppColors.TextMuted,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
