package games.blackjack.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.OutlinedButton
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.ui.CardBackView
import common.ui.ClassicCardView
import common.ui.HexGridBackground
import games.blackjack.engine.BlackjackEngine
import games.blackjack.model.BlackjackOutcome
import games.blackjack.model.BlackjackPhase
import games.blackjack.model.BlackjackState
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles

@Composable
fun BlackjackTableScreen(
    engine: BlackjackEngine,
    onOpenMenu: () -> Unit
) {
    val s = engine.state

    LaunchedEffect(s.phase, s.pendingDealQueue.size) {
        if (s.phase == BlackjackPhase.DEALING && s.pendingDealQueue.isNotEmpty()) {
            delay(240)
            engine.performDealStep()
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
            // 1. Верхняя панель: Кредиты / Цель 5000 + Ставка + Меню
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.SurfaceDark, AppStyles.TableShape)
                    .border(AppStyles.SubtleBorder, AppStyles.TableShape)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .background(AppColors.CardBackground, AppStyles.ChipShape)
                            .border(1.dp, AppColors.AccentGold, AppStyles.ChipShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.bj_credits, s.credits),
                            color = AppColors.AccentGold,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        )
                    }

                    Box(
                        modifier = Modifier
                            .background(AppColors.CardBackground, AppStyles.ChipShape)
                            .border(1.dp, AppColors.BorderSubtle, AppStyles.ChipShape)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.bj_bet, s.currentBet),
                            color = AppColors.AccentBright,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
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

            // 2. Игровой стол: в горизонтали Игрок слева, Дилер справа; в вертикали Дилер сверху, Игрок снизу
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp)
                    .clip(AppStyles.TableShape)
                    .border(1.dp, AppColors.HexBorder, AppStyles.TableShape)
            ) {
                HexGridBackground(modifier = Modifier.matchParentSize())

                if (isLandscape) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Слева — рука игрока
                        PlayerHandSection(
                            state = s,
                            modifier = Modifier.weight(1f)
                        )

                        // По центру — плашка статуса
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            BlackjackStatusBanner(state = s)
                        }

                        // Справа — рука дилера
                        DealerHandSection(
                            state = s,
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DealerHandSection(state = s, modifier = Modifier.fillMaxWidth())
                        BlackjackStatusBanner(state = s)
                        PlayerHandSection(state = s, modifier = Modifier.fillMaxWidth())
                    }
                }
            }

            // 3. Нижняя панель управления
            BlackjackControlsBar(
                state = s,
                onSelectBet = { engine.selectBet(it) },
                onDeal = { engine.deal() },
                onHit = { engine.hit() },
                onStand = { engine.stand() },
                onDouble = { engine.doubleDown() },
                onNextHand = { engine.prepareNextHand() },
                onRestartSession = { engine.startNewSession() }
            )
        }
    }
}

@Composable
private fun DealerHandSection(
    state: BlackjackState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val dealerLabel = if (state.dealerHand.isEmpty()) {
            stringResource(Res.string.bj_dealer)
        } else {
            "${stringResource(Res.string.bj_dealer)}: ${state.dealerVisibleScore}"
        }
        Text(
            text = dealerLabel,
            color = AppColors.TextOnLightTable,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 13.sp
        )
        Spacer(Modifier.height(6.dp))
        if (state.dealerHand.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(state.dealerHand, key = { idx, card -> "d_${idx}_${card.id}" }) { index, card ->
                    Box(modifier = Modifier.animateItem()) {
                        if (index == 1 && state.hideDealerHoleCard) {
                            CardBackView(compact = false)
                        } else {
                            ClassicCardView(
                                card = card,
                                isTrump = false,
                                compact = true
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlayerHandSection(
    state: BlackjackState,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        val playerLabel = if (state.playerHand.isEmpty()) {
            stringResource(Res.string.bj_you)
        } else {
            "${stringResource(Res.string.bj_you)}: ${state.playerScore}"
        }
        Text(
            text = playerLabel,
            color = AppColors.TextOnLightTable,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp
        )
        Spacer(Modifier.height(6.dp))
        if (state.playerHand.isNotEmpty()) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(state.playerHand, key = { idx, card -> "p_${idx}_${card.id}" }) { _, card ->
                    Box(modifier = Modifier.animateItem()) {
                        ClassicCardView(
                            card = card,
                            isTrump = false,
                            isHighlighted = state.phase == BlackjackPhase.PLAYER_TURN,
                            compact = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BlackjackStatusBanner(state: BlackjackState) {
    val bannerText = when (state.phase) {
        BlackjackPhase.BETTING -> stringResource(Res.string.bj_choose_bet)
        BlackjackPhase.DEALING -> "..."
        BlackjackPhase.PLAYER_TURN -> stringResource(Res.string.bj_your_turn)
        BlackjackPhase.DEALER_TURN -> stringResource(Res.string.bj_dealer_turn)
        BlackjackPhase.SESSION_WIN -> stringResource(Res.string.bj_match_win)
        BlackjackPhase.SESSION_LOSE -> stringResource(Res.string.bj_match_lose)
        BlackjackPhase.ROUND_OVER -> when (state.outcome) {
            BlackjackOutcome.BLACKJACK -> stringResource(Res.string.bj_res_blackjack, state.lastDelta)
            BlackjackOutcome.WIN -> stringResource(Res.string.bj_res_win, state.lastDelta)
            BlackjackOutcome.PUSH -> stringResource(Res.string.bj_res_push)
            BlackjackOutcome.BUST -> stringResource(Res.string.bj_res_bust, -state.lastDelta)
            BlackjackOutcome.LOSE -> stringResource(Res.string.bj_res_lose, -state.lastDelta)
            BlackjackOutcome.NONE -> ""
        }
    }

    val bannerBg = when {
        state.phase == BlackjackPhase.SESSION_WIN ||
                state.outcome == BlackjackOutcome.BLACKJACK ||
                state.outcome == BlackjackOutcome.WIN -> AppColors.AccentSuccessBtn.copy(alpha = 0.92f)
        state.phase == BlackjackPhase.SESSION_LOSE ||
                state.outcome == BlackjackOutcome.BUST ||
                state.outcome == BlackjackOutcome.LOSE -> AppColors.DangerButton.copy(alpha = 0.92f)
        else -> AppColors.SurfaceDark.copy(alpha = 0.88f)
    }

    Box(
        modifier = Modifier
            .background(bannerBg, AppStyles.ChipShape)
            .border(1.dp, AppColors.BorderSubtle, AppStyles.ChipShape)
            .padding(horizontal = 14.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = bannerText,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun BlackjackControlsBar(
    state: BlackjackState,
    onSelectBet: (Int) -> Unit,
    onDeal: () -> Unit,
    onHit: () -> Unit,
    onStand: () -> Unit,
    onDouble: () -> Unit,
    onNextHand: () -> Unit,
    onRestartSession: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(AppColors.SurfaceDark, AppStyles.TableShape)
            .border(AppStyles.SubtleBorder, AppStyles.TableShape)
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        when (state.phase) {
            BlackjackPhase.BETTING -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val chips = listOf(100, 250, 500, state.credits)
                    chips.forEachIndexed { idx, amount ->
                        val label = if (idx == 3) "ALL-IN" else amount.toString()
                        val enabled = amount > 0 && state.credits >= amount
                        val isSelected = state.currentBet == amount
                        OutlinedButton(
                            onClick = { onSelectBet(amount) },
                            enabled = enabled,
                            modifier = Modifier.weight(1f).height(34.dp),
                            shape = AppStyles.ChipShape,
                            border = if (isSelected) AppStyles.ActiveBorder else AppStyles.SubtleBorder,
                            colors = if (isSelected) AppStyles.accentOutlinedColors() else AppStyles.secondaryButtonColors(),
                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                        ) {
                            Text(text = label, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
                Button(
                    onClick = onDeal,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.bj_deal),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }

            BlackjackPhase.DEALING -> {
                Box(modifier = Modifier.height(40.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(Res.string.bj_deal) + "...",
                        color = AppColors.AccentBright,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            BlackjackPhase.PLAYER_TURN -> {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onHit,
                        shape = AppStyles.ButtonShape,
                        colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.AccentSuccessBtn),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.bj_hit),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = onStand,
                        shape = AppStyles.ButtonShape,
                        colors = ButtonDefaults.buttonColors(backgroundColor = AppColors.DangerButton),
                        modifier = Modifier.weight(1f).height(40.dp)
                    ) {
                        Text(
                            text = stringResource(Res.string.bj_stand),
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.sp
                        )
                    }

                    if (state.canDouble) {
                        OutlinedButton(
                            onClick = onDouble,
                            shape = AppStyles.ButtonShape,
                            border = AppStyles.AccentBorder,
                            colors = AppStyles.accentOutlinedColors(),
                            modifier = Modifier.weight(1f).height(40.dp)
                        ) {
                            Text(
                                text = stringResource(Res.string.bj_double),
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }

            BlackjackPhase.DEALER_TURN -> {
                Box(modifier = Modifier.height(40.dp), contentAlignment = Alignment.Center) {
                    Text(
                        text = stringResource(Res.string.bj_dealer_turn),
                        color = AppColors.TextSecondary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp
                    )
                }
            }

            BlackjackPhase.ROUND_OVER -> {
                Button(
                    onClick = onNextHand,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.bj_new_round),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }

            BlackjackPhase.SESSION_WIN, BlackjackPhase.SESSION_LOSE -> {
                Button(
                    onClick = onRestartSession,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.fillMaxWidth().height(40.dp)
                ) {
                    Text(
                        text = stringResource(Res.string.bj_restart_match),
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
