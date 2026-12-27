package games.hearts.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.ui.ClassicCardView
import games.hearts.engine.HeartsEngine
import games.hearts.model.HeartsPhase
import games.hearts.model.HeartsPlayer
import games.skirmish.engine.BotArchetype
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun HeartsTableScreen(
    engine: HeartsEngine,
    onOpenMenu: () -> Unit
) {
    val s = engine.state
    val human = s.humanPlayer
    val bots = s.players.filter { !it.isHuman }
    val validCards = if (s.isHumanTurn) engine.getValidCardsForHuman().toSet() else emptySet()

    LaunchedEffect(s.phase, s.activePlayerIndex, s.currentTrick.size, s.roundNumber) {
        if (s.phase == HeartsPhase.TRICK_CLEANUP) {
            delay(1100.milliseconds)
            engine.completeTrickCleanup()
        } else if (s.phase == HeartsPhase.PLAYING && s.activePlayerIndex != 0) {
            delay(850.milliseconds)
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
            if (isLandscape) {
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
                            HeartsBotBadge(
                                bot = bot,
                                isActive = s.phase == HeartsPhase.PLAYING && bot.index == s.activePlayerIndex
                            )
                        }

                        if (human != null) {
                            HeartsHumanBadge(human = human)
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
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(AppColors.SurfaceDark, AppStyles.TableShape)
                        .border(AppStyles.SubtleBorder, AppStyles.TableShape)
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (human != null) {
                            HeartsHumanBadge(human = human)
                        } else {
                            Spacer(Modifier.width(1.dp))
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        bots.forEach { bot ->
                            HeartsBotBadge(
                                bot = bot,
                                isActive = s.phase == HeartsPhase.PLAYING && bot.index == s.activePlayerIndex,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            // 2. Игровой стол
            HeartsTableZone(
                state = s,
                isLandscape = isLandscape,
                onConfirmPass = { engine.confirmHumanPass() },
                onNextRound = { engine.startNextRound() },
                onRestartMatch = { engine.startNewMatch() },
                modifier = Modifier.weight(1f)
            )

            // 3. Нижняя панель: кнопка действия (в портрете) + рука игрока
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isLandscape) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        HeartsActionButtons(
                            state = s,
                            onConfirmPass = { engine.confirmHumanPass() },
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
                            val isPassing = s.phase == HeartsPhase.PASSING
                            val isSelectedForPass = isPassing && card.id in s.selectedPassCardIds
                            val canPlay = s.isHumanTurn && card in validCards

                            val onCardClick: (() -> Unit)? = when {
                                isPassing -> ({ engine.togglePassCardSelection(card) })
                                canPlay -> ({ engine.playHumanCard(card) })
                                else -> null
                            }

                            Box(
                                modifier = Modifier.offset(y = if (isSelectedForPass) (-10).dp else 0.dp)
                            ) {
                                ClassicCardView(
                                    card = card,
                                    isTrump = false,
                                    isHighlighted = isSelectedForPass || canPlay,
                                    isDimmed = (s.isHumanTurn && !canPlay) ||
                                            (isPassing && s.selectedPassCardIds.size == 3 && !isSelectedForPass),
                                    compact = isLandscape,
                                    onClick = onCardClick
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
private fun HeartsHumanBadge(human: HeartsPlayer) {
    val roundTag = if (human.roundPoints > 0) " (+${human.roundPoints})" else ""
    Box(
        modifier = Modifier
            .background(AppColors.CardBackground, AppStyles.ChipShape)
            .border(1.dp, AppColors.AccentTrump, AppStyles.ChipShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = "${stringResource(Res.string.pk_you)}: ${human.totalScore}/100$roundTag",
            color = AppColors.AccentTrump,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun HeartsBotBadge(
    bot: HeartsPlayer,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isActive) AppColors.AccentGreen else AppColors.BorderMuted
    val roundTag = if (bot.roundPoints > 0) " (+${bot.roundPoints})" else ""

    Row(
        modifier = modifier
            .background(AppColors.CardBackground, AppStyles.ChipShape)
            .border(1.dp, borderColor, AppStyles.ChipShape)
            .padding(horizontal = 7.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally)
    ) {
        Text(
            text = stringResource(BotArchetype.forPlayerIndex(bot.index).shortNameRes),
            color = AppColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = "${bot.hand.size}🃏 • ${bot.totalScore}$roundTag",
            color = AppColors.AccentSoft,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}
