package common.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles
import theme.AppTypography

@Composable
fun SettingsMenuDialog(
    isHub: Boolean = false,
    isDurak: Boolean = false,
    isBlackjack: Boolean = false,
    isPoker: Boolean = false,
    isBridge: Boolean = false,
    isSolitaire: Boolean = false,
    use52Cards: Boolean = true,
    inGame: Boolean,
    canBackToHub: Boolean = false,
    soundEnabled: Boolean,
    musicEnabled: Boolean,
    onDismiss: () -> Unit,
    onOpenQuickRules: () -> Unit,
    onOpenFullRules: () -> Unit,
    onOpenCollection: () -> Unit,
    onToggleSound: () -> Unit,
    onToggleMusic: () -> Unit,
    onToggleLanguage: () -> Unit,
    onExitMatch: () -> Unit,
    onBackToHub: () -> Unit = {},
    onExitApp: () -> Unit = {}
) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = stringResource(Res.string.settings_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )

                // Короткие правила показываем в любой игре (кроме главного стола HUB)
                if (!isHub) {
                    val rulesTitleRes = when {
                        isSolitaire -> Res.string.sol_rules_title
                        isBridge -> Res.string.br_rules_title
                        isPoker -> Res.string.pk_rules_title
                        isBlackjack -> Res.string.bj_rules_title
                        isDurak -> Res.string.durak_rules_title
                        else -> Res.string.quick_rules_title
                    }

                    OutlinedButton(
                        onClick = { onDismiss(); onOpenQuickRules() },
                        modifier = Modifier.fillMaxWidth().height(38.dp),
                        shape = AppStyles.ButtonShape,
                        border = AppStyles.SubtleBorder,
                        colors = AppStyles.secondaryButtonColors()
                    ) {
                        Text(
                            text = stringResource(rulesTitleRes),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                    }

                    // Полные правила — только в меню Skirmish
                    if (!isDurak && !isBlackjack && !isPoker && !isBridge && !isSolitaire && !inGame) {
                        OutlinedButton(
                            onClick = { onDismiss(); onOpenFullRules() },
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            shape = AppStyles.ButtonShape,
                            border = AppStyles.SubtleBorder,
                            colors = AppStyles.secondaryButtonColors()
                        ) {
                            Text(text = stringResource(Res.string.settings_full_rules), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }

                    // Коллекция — во всех играх (36 или 52 карты для классики, 151 для Skirmish)
                    if (!inGame || isBlackjack || isPoker || isBridge || isSolitaire) {
                        val collectionLabel = when {
                            isSolitaire -> {
                                val title = stringResource(Res.string.hub_game_solitaire_title)
                                val deckText = stringResource(Res.string.durak_deck_52)
                                "$title ($deckText)"
                            }
                            isBridge -> {
                                val title = stringResource(Res.string.hub_game_bridge_title)
                                val deckText = stringResource(Res.string.durak_deck_36)
                                "$title ($deckText)"
                            }
                            isPoker -> {
                                val title = stringResource(Res.string.hub_game_poker_title)
                                val deckText = stringResource(Res.string.durak_deck_52)
                                "$title ($deckText)"
                            }
                            isBlackjack -> {
                                val title = stringResource(Res.string.hub_game_blackjack_title)
                                val deckText = stringResource(Res.string.durak_deck_52)
                                "$title ($deckText)"
                            }
                            isDurak -> {
                                val title = stringResource(Res.string.hub_game_durak_title)
                                val deckText = stringResource(if (use52Cards) Res.string.durak_deck_52 else Res.string.durak_deck_36)
                                "$title ($deckText)"
                            }
                            else -> stringResource(Res.string.settings_collection)
                        }

                        OutlinedButton(
                            onClick = { onDismiss(); onOpenCollection() },
                            modifier = Modifier.fillMaxWidth().height(38.dp),
                            shape = AppStyles.ButtonShape,
                            border = AppStyles.SubtleBorder,
                            colors = AppStyles.secondaryButtonColors()
                        ) {
                            Text(text = collectionLabel, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onToggleSound,
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = AppStyles.ButtonShape,
                        border = if (soundEnabled) AppStyles.AccentBorder else AppStyles.SubtleBorder,
                        colors = if (soundEnabled) AppStyles.accentOutlinedColors() else AppStyles.secondaryButtonColors(),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text(
                            text = stringResource(if (soundEnabled) Res.string.settings_sound_on else Res.string.settings_sound_off),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleMusic,
                        modifier = Modifier.weight(1f).height(38.dp),
                        shape = AppStyles.ButtonShape,
                        border = if (musicEnabled) AppStyles.AccentBorder else AppStyles.SubtleBorder,
                        colors = if (musicEnabled) AppStyles.accentOutlinedColors() else AppStyles.secondaryButtonColors(),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Text(
                            text = stringResource(if (musicEnabled) Res.string.settings_music_on else Res.string.settings_music_off),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }
                }

                OutlinedButton(
                    onClick = onToggleLanguage,
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                    shape = AppStyles.ButtonShape,
                    border = AppStyles.AccentBorder,
                    colors = AppStyles.accentOutlinedColors()
                ) {
                    Text(text = stringResource(Res.string.settings_language), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val isDirectMatch = isBlackjack || isPoker || isBridge || isSolitaire
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            when {
                                isDirectMatch -> onBackToHub()
                                inGame -> onExitMatch()
                                canBackToHub -> onBackToHub()
                                else -> onExitApp()
                            }
                        },
                        shape = AppStyles.ButtonShape,
                        border = AppStyles.DangerBorder,
                        colors = AppStyles.dangerOutlinedColors(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        val exitLabel = when {
                            isDirectMatch -> Res.string.btn_back_to_hub
                            inGame -> Res.string.btn_menu
                            canBackToHub -> Res.string.btn_back_to_hub
                            else -> Res.string.btn_exit_app
                        }
                        Text(
                            text = stringResource(exitLabel),
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.sp
                        )
                    }

                    Button(
                        onClick = onDismiss,
                        shape = AppStyles.ButtonShape,
                        colors = AppStyles.primaryButtonColors(),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp)
                    ) {
                        Text(text = stringResource(Res.string.btn_close), style = AppTypography.PrimaryButtonText)
                    }
                }
            }
        }
    }
}
