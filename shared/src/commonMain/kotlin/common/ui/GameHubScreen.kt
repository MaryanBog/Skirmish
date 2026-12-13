package common.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Card
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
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
    POKER,
    BRIDGE,
    SOLITAIRE
}

private data class HubGameCardData(
    val type: HubGameType,
    val title: String,
    val description: String,
    val previewRes: DrawableResource,
    val accentColor: Color
)

@Composable
fun GameHubScreen(
    trophies: Int,
    onOpenMenu: () -> Unit,
    onSelectGame: (HubGameType) -> Unit
) {
    val games = listOf(
        HubGameCardData(
            type = HubGameType.SKIRMISH,
            title = stringResource(Res.string.hub_game_skirmish_title),
            description = stringResource(Res.string.hub_game_skirmish_desc),
            previewRes = Res.drawable.menu_bg,
            accentColor = AppColors.AccentBright
        ),
        HubGameCardData(
            type = HubGameType.DURAK,
            title = stringResource(Res.string.hub_game_durak_title),
            description = stringResource(Res.string.hub_game_durak_desc),
            previewRes = Res.drawable.king_trump,
            accentColor = AppColors.AccentGold
        ),
        HubGameCardData(
            type = HubGameType.BLACKJACK,
            title = stringResource(Res.string.hub_game_blackjack_title),
            description = stringResource(Res.string.hub_game_blackjack_desc),
            previewRes = Res.drawable.ace_spades,
            accentColor = AppColors.AccentGreen
        ),
        HubGameCardData(
            type = HubGameType.POKER,
            title = stringResource(Res.string.hub_game_poker_title),
            description = stringResource(Res.string.hub_game_poker_desc),
            previewRes = Res.drawable.queen_melania,
            accentColor = AppColors.AccentTrump
        ),
        HubGameCardData(
            type = HubGameType.BRIDGE,
            title = stringResource(Res.string.hub_game_bridge_title),
            description = stringResource(Res.string.hub_game_bridge_desc),
            previewRes = Res.drawable.queen_clubs,
            accentColor = Color(0xFF26A69A)
        ),
        HubGameCardData(
            type = HubGameType.SOLITAIRE,
            title = stringResource(Res.string.hub_game_solitaire_title),
            description = stringResource(Res.string.hub_game_solitaire_desc),
            previewRes = Res.drawable.ace_hearts,
            accentColor = Color(0xFFFF7043)
        )
    )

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
                    bottom = 16.dp,
                    start = 12.dp,
                    end = 12.dp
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

            Spacer(Modifier.height(if (isLandscape) 16.dp else 20.dp))

            if (isLandscape) {
                LazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(games, key = { it.type.name }) { game ->
                        GameTableCardItem(
                            game = game,
                            enabled = true,
                            onClick = { onSelectGame(game.type) },
                            modifier = Modifier.width(172.dp).height(225.dp)
                        )
                    }
                }
            } else {
                val portraitCardMod = Modifier.width(156.dp).height(205.dp)
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    games.chunked(2).forEach { rowGames ->
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            rowGames.forEach { game ->
                                GameTableCardItem(
                                    game = game,
                                    enabled = true,
                                    onClick = { onSelectGame(game.type) },
                                    modifier = portraitCardMod
                                )
                            }
                            if (rowGames.size == 1) {
                                Spacer(modifier = portraitCardMod)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameTableCardItem(
    game: HubGameCardData,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .alpha(if (enabled) 1f else 0.72f)
            .then(if (enabled) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(if (enabled) 2.dp else 1.5.dp, game.accentColor),
        backgroundColor = AppColors.CardBackground,
        elevation = if (enabled) 8.dp else 3.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (game.type == HubGameType.SOLITAIRE) {
                SolitaireFanPreview(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 14.dp)
                )
            } else {
                Image(
                    painter = painterResource(game.previewRes),
                    contentDescription = game.title,
                    contentScale = if (game.previewRes == Res.drawable.menu_bg) ContentScale.Crop else ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(if (game.previewRes == Res.drawable.menu_bg) 0.dp else 14.dp)
                )
            }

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
                    text = game.title,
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
                        text = game.description,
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
                            if (enabled) game.accentColor.copy(alpha = 0.2f) else AppColors.BadgeDark,
                            AppStyles.ChipShape
                        )
                        .border(1.dp, game.accentColor, AppStyles.ChipShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = stringResource(if (enabled) Res.string.hub_play else Res.string.hub_game_soon_title),
                        color = if (enabled) game.accentColor else AppColors.TextMuted,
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

@Composable
private fun SolitaireFanPreview(modifier: Modifier = Modifier) {
    val fanCards = listOf(
        Triple(Res.drawable.ace_spades, -18f, (-22).dp),
        Triple(Res.drawable.ace_hearts, -6f, (-7).dp),
        Triple(Res.drawable.ace_clubs, 6f, 7.dp),
        Triple(Res.drawable.ace_diamonds, 18f, 22.dp)
    )

    Box(
        modifier = modifier.size(120.dp, 96.dp),
        contentAlignment = Alignment.Center
    ) {
        fanCards.forEach { (iconRes, angle, offsetX) ->
            Card(
                modifier = Modifier
                    .width(52.dp)
                    .height(74.dp)
                    .offset(x = offsetX)
                    .rotate(angle),
                shape = RoundedCornerShape(6.dp),
                border = BorderStroke(1.dp, Color(0xFFB0BEC5)),
                backgroundColor = Color(0xFFF3F7F9),
                elevation = 4.dp
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Image(
                        painter = painterResource(iconRes),
                        contentDescription = null,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    }
}
