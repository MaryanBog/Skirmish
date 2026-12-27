package common.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles
import theme.AppTypography

@Composable
fun SettingsScreen(
    isHub: Boolean = false,
    isDurak: Boolean = false,
    isBlackjack: Boolean = false,
    isPoker: Boolean = false,
    isBridge: Boolean = false,
    isSolitaire: Boolean = false,
    isHearts: Boolean = false,
    isThousand: Boolean = false,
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
    visibleGames: Set<HubGameType> = HubGameType.entries.toSet(),
    onVisibleGamesChange: (Set<HubGameType>) -> Unit = {},
    onSelectLanguage: (String) -> Unit = {},
    appVersion: String = "2.3",
    onToggleLanguage: () -> Unit,
    onExitMatch: () -> Unit,
    onBackToHub: () -> Unit = {},
    onExitApp: () -> Unit = {},
    deskLayout: HubDeskLayout = HubDeskLayout.NORMAL,
    onDeskLayoutChange: (HubDeskLayout) -> Unit = {}
) {
    Surface(modifier = Modifier.fillMaxSize(), color = AppColors.Background) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text("←", color = AppColors.AccentBright, fontSize = 24.sp)
                }
                Text(
                    text = stringResource(Res.string.settings_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle,
                    modifier = Modifier.weight(1f)
                )
            }
            Divider(color = AppColors.AccentBright.copy(alpha = 0.3f))
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                if (!isHub) {
                    val rulesTitleRes = when {
                        isThousand -> Res.string.th_rules_title
                        isHearts -> Res.string.ht_rules_title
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

                    if (!isDurak && !isBlackjack && !isPoker && !isBridge && !isSolitaire && !isHearts && !isThousand && !inGame) {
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

                    if (!inGame || isBlackjack || isPoker || isBridge || isSolitaire || isHearts || isThousand) {
                        val collectionLabel = when {
                            isThousand -> {
                                val title = stringResource(Res.string.hub_game_thousand_title)
                                val deckText = stringResource(Res.string.durak_deck_36)
                                "$title ($deckText)"
                            }
                            isHearts -> {
                                val title = stringResource(Res.string.hub_game_hearts_title)
                                val deckText = stringResource(Res.string.durak_deck_52)
                                "$title ($deckText)"
                            }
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

                if (!isHub) SettingsSectionDivider()
                SettingsSectionTitle(stringResource(Res.string.settings_audio))
                BoxWithConstraints(Modifier.fillMaxWidth()) {
                    if (maxWidth >= 300.dp && LocalDensity.current.fontScale <= 1.25f) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            SettingsSwitch(
                                stringResource(Res.string.settings_sound), soundEnabled, onToggleSound,
                                modifier = Modifier.weight(1f)
                            )
                            SettingsSwitch(
                                stringResource(Res.string.settings_music), musicEnabled, onToggleMusic,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column {
                            SettingsSwitch(stringResource(Res.string.settings_sound), soundEnabled, onToggleSound)
                            SettingsSwitch(stringResource(Res.string.settings_music), musicEnabled, onToggleMusic)
                        }
                    }
                }
                var languageMenu by remember { mutableStateOf(false) }
                Box(Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { languageMenu = true },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp),
                        shape = AppStyles.ButtonShape,
                        colors = AppStyles.accentOutlinedColors()
                    ) {
                        Text(stringResource(Res.string.settings_language), modifier = Modifier.weight(1f))
                        Text("▾")
                    }
                    DropdownMenu(expanded = languageMenu, onDismissRequest = { languageMenu = false }) {
                        listOf("en" to "English", "ru" to "Русский", "zh-CN" to "简体中文").forEach { (tag, name) ->
                            DropdownMenuItem(onClick = { languageMenu = false; onSelectLanguage(tag) }) { Text(name) }
                        }
                    }
                }
                if (isHub) {
                    SettingsSectionDivider()
                    SettingsSectionTitle(stringResource(Res.string.settings_desk_layout))
                    DeskLayoutOptions(deskLayout, onDeskLayoutChange)

                    SettingsSectionDivider()
                    SettingsSectionTitle(stringResource(Res.string.settings_modules))
                    val modules = listOf(
                        HubGameType.SKIRMISH to Res.string.hub_game_skirmish_title,
                        HubGameType.DURAK to Res.string.hub_game_durak_title,
                        HubGameType.BLACKJACK to Res.string.hub_game_blackjack_title,
                        HubGameType.POKER to Res.string.hub_game_poker_title,
                        HubGameType.BRIDGE to Res.string.hub_game_bridge_title,
                        HubGameType.HEARTS to Res.string.hub_game_hearts_title,
                        HubGameType.THOUSAND to Res.string.hub_game_thousand_title,
                        HubGameType.SOLITAIRE to Res.string.hub_game_solitaire_title
                    )
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        val columns = if (maxWidth >= 300.dp && LocalDensity.current.fontScale <= 1.25f) 2 else 1
                        Column {
                            modules.chunked(columns).forEach { rowModules ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    rowModules.forEach { (game, label) ->
                                        val checked = game in visibleGames
                                        val enabled = !checked || visibleGames.size > 1
                                        ModuleToggle(
                                            label = stringResource(label),
                                            checked = checked,
                                            enabled = enabled,
                                            onToggle = {
                                                if (enabled) {
                                                    onVisibleGamesChange(if (checked) visibleGames - game else visibleGames + game)
                                                }
                                            },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    repeat(columns - rowModules.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                    if (visibleGames.size <= 1) {
                        Text(stringResource(Res.string.settings_modules_min), color = AppColors.TextSecondary, fontSize = 12.sp)
                    }

                    SettingsSectionDivider()
                    SettingsSectionTitle(stringResource(Res.string.settings_about))
                    Text("Skirmish · $appVersion", color = AppColors.TextPrimary, fontSize = 14.sp)
                    Text("Lockrion · lockrion.com", color = AppColors.TextSecondary, fontSize = 13.sp)
                }

                Spacer(Modifier.height(2.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val isDirectMatch = isBlackjack || isPoker || isBridge || isSolitaire || isHearts || isThousand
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


                }
            }
        }
    }
}

@Composable
private fun SettingsSectionTitle(label: String) {
    Text(
        label,
        modifier = Modifier.padding(top = 4.dp, bottom = 2.dp),
        color = AppColors.AccentBright,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp
    )
}

@Composable
private fun SettingsSectionDivider() {
    Divider(modifier = Modifier.padding(vertical = 6.dp), color = AppColors.BorderSubtle)
}

@Composable
private fun SettingsSwitch(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, modifier = Modifier.weight(1f), color = AppColors.TextPrimary, fontSize = 14.sp)
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedThumbColor = AppColors.AccentBright)
        )
    }
}

@Composable
private fun DeskLayoutOptions(
    selected: HubDeskLayout,
    onSelect: (HubDeskLayout) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth().selectableGroup()) {
        val horizontal = maxWidth >= 300.dp && LocalDensity.current.fontScale <= 1.25f
        if (horizontal) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DeskLayoutOption(HubDeskLayout.NORMAL, selected, onSelect, Modifier.weight(1f))
                DeskLayoutOption(HubDeskLayout.COMPACT, selected, onSelect, Modifier.weight(1f))
            }
        } else {
            Column {
                DeskLayoutOption(HubDeskLayout.NORMAL, selected, onSelect)
                DeskLayoutOption(HubDeskLayout.COMPACT, selected, onSelect)
            }
        }
    }
}

@Composable
private fun DeskLayoutOption(
    option: HubDeskLayout,
    selected: HubDeskLayout,
    onSelect: (HubDeskLayout) -> Unit,
    modifier: Modifier = Modifier
) {
    val checked = option == selected
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp)
            .selectable(selected = checked, role = Role.RadioButton, onClick = { onSelect(option) })
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            selected = checked,
            onClick = null,
            colors = RadioButtonDefaults.colors(selectedColor = AppColors.AccentBright, unselectedColor = AppColors.TextMuted)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = stringResource(if (option == HubDeskLayout.NORMAL) Res.string.settings_desk_normal else Res.string.settings_desk_compact),
            color = AppColors.TextPrimary,
            fontSize = 14.sp
        )
    }
}

@Composable
private fun ModuleToggle(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier.fillMaxWidth().heightIn(min = 48.dp)
            .toggleable(value = checked, enabled = enabled, role = Role.Checkbox, onValueChange = { onToggle() }),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            enabled = enabled,
            onCheckedChange = null,
            colors = CheckboxDefaults.colors(
                checkedColor = AppColors.AccentBright,
                uncheckedColor = AppColors.TextMuted,
                checkmarkColor = AppColors.TextDarkOnAccent,
                disabledColor = AppColors.TextMuted
            )
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = label,
            modifier = Modifier.weight(1f),
            color = if (enabled) AppColors.TextPrimary else AppColors.TextMuted,
            fontSize = 13.sp,
            lineHeight = 16.sp
        )
    }
}
