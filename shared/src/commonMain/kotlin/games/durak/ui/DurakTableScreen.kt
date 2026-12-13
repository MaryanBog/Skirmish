package games.durak.ui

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.ui.ClassicCardView
import games.skirmish.engine.BotArchetype
import games.durak.engine.DurakEngine
import model.DurakPhase
import model.DurakPlayer
import org.jetbrains.compose.resources.stringResource
import theme.AppColors
import theme.AppStyles

@Composable
fun DurakTableScreen(
    engine: DurakEngine,
    onOpenMenu: () -> Unit,
    onBackToHub: () -> Unit = {}
) {
    val s = engine.state
    val human = s.players.firstOrNull { it.isHuman }
    val bots = s.players.filter { !it.isHuman }
    val validCards = if (s.isHumanTurn) engine.getValidCardsForHuman().toSet() else emptySet()

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(AppColors.Background)
            .padding(4.dp)
    ) {
        val isPortrait = maxHeight > maxWidth

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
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
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    bots.forEach { bot ->
                        DurakBotBadge(
                            bot = bot,
                            isDefender = bot.index == s.defenderIndex && !bot.isOut,
                            isActive = bot.index == s.activePlayerIndex && !bot.isOut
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

            DurakTableZone(
                state = s,
                isPortrait = isPortrait,
                onTakeCards = { engine.humanTakeCards() },
                onPassAttack = { engine.humanPassAttack() },
                modifier = Modifier.weight(1f)
            )

            // 3. Рука игрока снизу (1 в 1 как в GameTableScreen)
            if (human != null) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 2.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally)
                ) {
                    items(human.hand, key = { it.id }) { card ->
                        val canPlay = s.isHumanTurn && card in validCards
                        ClassicCardView(
                            card = card,
                            isTrump = card.suit == s.trumpSuit,
                            isHighlighted = canPlay,
                            isDimmed = s.isHumanTurn && !canPlay,
                            compact = false,
                            onClick = if (canPlay) ({ engine.playHumanCard(card) }) else null
                        )
                    }
                }
            }
        }

        if (s.phase == DurakPhase.GAME_OVER) {
            DurakGameOverDialog(
                state = s,
                onBackToHub = onBackToHub,
                onPlayAgain = { engine.startNewGame(s.playerCount, s.use52Cards) }
            )
        }
    }
}

@Composable
private fun DurakBotBadge(
    bot: DurakPlayer,
    isDefender: Boolean,
    isActive: Boolean
) {
    val borderColor = when {
        isActive -> AppColors.AccentGreen
        isDefender -> AppColors.AccentTrump
        else -> AppColors.BorderSubtle
    }
    Row(
        modifier = Modifier
            .background(
                if (bot.isOut) AppColors.BadgeDark.copy(alpha = 0.5f) else AppColors.CardBackground,
                AppStyles.ChipShape
            )
            .border(1.dp, borderColor, AppStyles.ChipShape)
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = stringResource(BotArchetype.forPlayerIndex(bot.index).shortNameRes),
            color = if (bot.isOut) AppColors.TextMuted else AppColors.TextPrimary,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
        Text(
            text = if (bot.isOut) "✓" else bot.hand.size.toString(),
            color = if (bot.isOut) AppColors.AccentGreen else AppColors.AccentSoft,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 12.sp
        )
    }
}