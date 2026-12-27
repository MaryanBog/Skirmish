package games.thousand.ui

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.ui.ClassicCardView
import games.skirmish.engine.BotArchetype
import games.thousand.engine.ThousandEngine
import games.thousand.model.ThousandPhase
import games.thousand.model.ThousandPlayer
import kotlin.time.Duration.Companion.milliseconds
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun ThousandTableScreen(
    engine: ThousandEngine,
    onOpenMenu: () -> Unit
) {
    val s = engine.state
    val human = s.humanPlayer
    val bots = s.players.filter { !it.isHuman }
    val validCards = if (s.phase == ThousandPhase.PLAYING && s.activePlayerIndex == 0) {
        engine.getValidCardsForHuman().toSet()
    } else emptySet()

    LaunchedEffect(s.phase, s.activePlayerIndex, s.currentBid, s.currentTrick.size, s.roundNumber) {
        when (s.phase) {
            ThousandPhase.BIDDING -> {
                if (s.activePlayerIndex != 0) {
                    delay(750.milliseconds)
                    engine.performBotBidStep()
                }
            }
            ThousandPhase.TALON_REVEAL -> {
                delay(2800.milliseconds)
                engine.completeTalonReveal()
            }
            ThousandPhase.TRICK_CLEANUP -> {
                delay(1100.milliseconds)
                engine.completeTrickCleanup()
            }
            ThousandPhase.PLAYING -> {
                if (s.activePlayerIndex != 0) {
                    delay(850.milliseconds)
                    engine.performBotPlayStep()
                }
            }
            else -> Unit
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
                            ThousandBotBadge(
                                bot = bot,
                                isActive = (s.phase == ThousandPhase.PLAYING || s.phase == ThousandPhase.BIDDING) &&
                                        bot.index == s.activePlayerIndex
                            )
                        }
                        if (human != null) {
                            ThousandHumanBadge(human = human)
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
                            ThousandHumanBadge(human = human)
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
                            ThousandBotBadge(
                                bot = bot,
                                isActive = (s.phase == ThousandPhase.PLAYING || s.phase == ThousandPhase.BIDDING) &&
                                        bot.index == s.activePlayerIndex,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            ThousandTableZone(
                state = s,
                isLandscape = isLandscape,
                maxHumanBid = engine.getHumanMaxBid(),
                onRaiseBid = { engine.humanRaiseBid(it) },
                onPassBid = { engine.humanPassBid() },
                onConfirmDiscards = { engine.confirmHumanDiscards() },
                canSurrender = engine.canHumanSurrenderRound(),
                onSurrenderRound = { engine.humanSurrenderRound() },
                onConfirmFinalBid = { engine.confirmHumanFinalBid(it) },
                onNextRound = { engine.startNextRound() },
                onRestartMatch = { engine.startNewMatch() },
                modifier = Modifier.weight(1f)
            )

            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (!isLandscape) {
                    Box(
                        modifier = Modifier.fillMaxWidth().height(40.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        ThousandActionButtons(
                            state = s,
                            maxHumanBid = engine.getHumanMaxBid(),
                            onRaiseBid = { engine.humanRaiseBid(it) },
                            onPassBid = { engine.humanPassBid() },
                            onConfirmDiscards = { engine.confirmHumanDiscards() },
                canSurrender = engine.canHumanSurrenderRound(),
                onSurrenderRound = { engine.humanSurrenderRound() },
                            onConfirmFinalBid = { engine.confirmHumanFinalBid(it) },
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
                            val isDiscarding = s.phase == ThousandPhase.DISCARDING && s.bidderIndex == 0
                            val isSelectedDiscard = isDiscarding && card.id in s.selectedDiscardIds
                            val isPlayingHuman = s.phase == ThousandPhase.PLAYING && s.activePlayerIndex == 0
                            val canPlay = isPlayingHuman && card in validCards

                            val onCardClick: (() -> Unit)? = when {
                                isDiscarding -> ({ engine.toggleDiscardSelection(card) })
                                canPlay -> ({ engine.playHumanCard(card) })
                                else -> null
                            }

                            Box(
                                modifier = Modifier.offset(y = if (isSelectedDiscard) (-10).dp else 0.dp)
                            ) {
                                ClassicCardView(
                                    card = card,
                                    isTrump = s.trumpSuit != null && card.suit == s.trumpSuit,
                                    isHighlighted = isSelectedDiscard || canPlay,
                                    isDimmed = (isPlayingHuman && !canPlay) ||
                                            (isDiscarding && s.selectedDiscardIds.size == 2 && !isSelectedDiscard),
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
private fun ThousandHumanBadge(human: ThousandPlayer) {
    val barrelTag = if (human.isOnBarrel) " 🛢(${human.barrelAttempts}/3)" else ""
    val boltsTag = if (human.bolts > 0) " " + "⚡".repeat(human.bolts) else ""
    val roundTag = if (human.roundRawPoints > 0) " [+${human.roundRawPoints}]" else ""
    val isNegative = human.totalScore < 0
    val textColor = if (isNegative) Color(0xFFFF5252) else AppColors.AccentTrump
    val borderColor = if (isNegative) Color(0xFFFF5252) else AppColors.AccentTrump

    Box(
        modifier = Modifier
            .background(AppColors.CardBackground, AppStyles.ChipShape)
            .border(1.dp, borderColor, AppStyles.ChipShape)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = "${stringResource(Res.string.pk_you)}: ${human.totalScore}/1000$barrelTag$boltsTag$roundTag",
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}

@Composable
private fun ThousandBotBadge(
    bot: ThousandPlayer,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val isNegative = bot.totalScore < 0
    val borderColor = when {
        isActive -> AppColors.AccentGreen
        isNegative -> Color(0xFFFF5252).copy(alpha = 0.7f)
        else -> AppColors.BorderMuted
    }
    val scoreColor = if (isNegative) Color(0xFFFF5252) else AppColors.AccentSoft
    val barrelTag = if (bot.isOnBarrel) "🛢" else ""
    val boltsTag = if (bot.bolts > 0) "⚡".repeat(bot.bolts) else ""
    val bidTag = if (bot.hasPassedBid) "✕" else if (bot.currentBid != null) "${bot.currentBid}" else ""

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
            text = "${bot.hand.size}🃏 |",
            color = AppColors.TextMuted,
            fontWeight = FontWeight.SemiBold,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
        Text(
            text = "${bot.totalScore}$barrelTag$boltsTag ${if (bidTag.isNotEmpty()) "($bidTag)" else ""}".trim(),
            color = scoreColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            maxLines = 1,
            softWrap = false
        )
    }
}
