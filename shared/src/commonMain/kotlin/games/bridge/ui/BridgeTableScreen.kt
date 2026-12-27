package games.bridge.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Surface
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import common.model.CardSuit
import common.ui.ClassicCardView
import games.bridge.engine.BridgeEngine
import games.bridge.model.BridgePhase
import games.bridge.model.BridgePlayer
import games.skirmish.engine.BotArchetype
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun BridgeTableScreen(
    engine: BridgeEngine,
    onOpenMenu: () -> Unit
) {
    val s = engine.state
    val human = s.humanPlayer
    val bots = s.players.filter { !it.isHuman }
    val validCards = if (s.isHumanTurn) engine.getValidCardsForHuman().toSet() else emptySet()

    LaunchedEffect(s.phase, s.activePlayerIndex, s.hasDrawnThisTurn, s.stackedRankValue, s.discardPile.size, s.drawPile.size, s.mustPlay) {
        if (s.phase == BridgePhase.PLAYING && s.activePlayerIndex != 0) {
            delay(1500.milliseconds)
            engine.performBotStep()
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .padding(4.dp)
    ) {
        val isLandscape = maxWidth > maxHeight

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // 1. Верхняя панель со счётом ботов и игрока
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.SurfaceDark, AppStyles.TableShape)
                    .border(AppStyles.SubtleBorder, AppStyles.TableShape)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bots.forEach { bot ->
                        BridgeBotBadge(
                            bot = bot,
                            isActive = s.phase == BridgePhase.PLAYING && bot.index == s.activePlayerIndex && !bot.isEliminated
                        )
                    }

                    if (human != null) {
                        Box(
                            modifier = Modifier
                                .background(AppColors.CardBackground, AppStyles.ChipShape)
                                .border(1.dp, AppColors.AccentTrump, AppStyles.ChipShape)
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "${stringResource(Res.string.pk_you)}: ${human.score}/101",
                                color = AppColors.AccentTrump,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.sp
                            )
                        }
                    }
                }

                OutlinedButton(
                    onClick = onOpenMenu,
                    modifier = Modifier.height(34.dp),
                    border = AppStyles.AccentBorder,
                    colors = AppStyles.accentOutlinedColors(),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    shape = AppStyles.ChipShape
                ) {
                    Text(text = "☰", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = AppColors.AccentBright)
                }
            }

            // 2. Игровой стол (в горизонтальном режиме кнопки уже закреплены справа внутри него)
            BridgeTableZone(
                state = s,
                isLandscape = isLandscape,
                onDraw = { engine.humanDrawCard() },
                onPass = { engine.humanPassTurn() },
                onNextRound = { engine.startNextRound() },
                onRestartMatch = { engine.startNewMatch() },
                modifier = Modifier.weight(1f)
            )

            // 3. Нижняя панель: в вертикальном режиме фиксированный слот для кнопки + рука игрока; в горизонтали — только рука игрока
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isLandscape) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        BridgeActionButtons(
                            state = s,
                            onDraw = { engine.humanDrawCard() },
                            onPass = { engine.humanPassTurn() },
                            onNextRound = { engine.startNextRound() },
                            onRestartMatch = { engine.startNewMatch() }
                        )
                    }
                }

                if (human != null) {
                    LazyRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                    ) {
                        items(human.hand, key = { it.id }) { card ->
                            val canPlay = s.isHumanTurn && card in validCards
                            ClassicCardView(
                                card = card,
                                isTrump = false,
                                isHighlighted = canPlay,
                                isDimmed = s.isHumanTurn && !canPlay,
                                compact = isLandscape,
                                onClick = if (canPlay) ({ engine.playHumanCard(card) }) else null
                            )
                        }
                    }
                }
            }
        }
    }

    // Диалог заказа масти при ходе Дамой
    if (s.phase == BridgePhase.CHOOSING_SUIT) {
        Dialog(onDismissRequest = {}) {
            Surface(
                shape = AppStyles.DialogShape,
                color = AppColors.SurfaceDark,
                border = AppStyles.AccentBorder
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.br_choose_suit),
                        color = AppColors.AccentBright,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CardSuit.entries.forEach { suit ->
                            OutlinedButton(
                                onClick = { engine.chooseSuitForQueen(suit) },
                                shape = AppStyles.ButtonShape,
                                border = BorderStroke(1.5.dp, suit.accentColor),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    backgroundColor = suit.accentColor.copy(alpha = 0.2f)
                                ),
                                contentPadding = PaddingValues(12.dp)
                            ) {
                                Image(
                                    painter = painterResource(suit.flagIcon),
                                    contentDescription = null,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BridgeBotBadge(
    bot: BridgePlayer,
    isActive: Boolean
) {
    val borderColor = when {
        bot.isEliminated -> AppColors.DangerButton
        isActive -> AppColors.AccentGreen
        else -> AppColors.BorderMuted
    }
    Row(
        modifier = Modifier
            .background(
                if (bot.isEliminated) AppColors.BadgeDark.copy(alpha = 0.5f) else AppColors.CardBackground,
                AppStyles.ChipShape
            )
            .border(1.dp, borderColor, AppStyles.ChipShape)
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = stringResource(BotArchetype.forPlayerIndex(bot.index).shortNameRes),
            color = if (bot.isEliminated) AppColors.TextMuted else AppColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp
        )
        Text(
            text = if (bot.isEliminated) "✕" else "${bot.hand.size}🃏 • ${bot.score}",
            color = if (bot.isEliminated) AppColors.TextMuted else AppColors.AccentSoft,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp
        )
    }
}
