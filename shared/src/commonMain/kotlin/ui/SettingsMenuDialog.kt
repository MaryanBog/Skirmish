package ui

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
    inGame: Boolean,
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

                OutlinedButton(
                    onClick = { onDismiss(); onOpenQuickRules() },
                    modifier = Modifier.fillMaxWidth().height(38.dp),
                    shape = AppStyles.ButtonShape,
                    border = AppStyles.SubtleBorder,
                    colors = AppStyles.secondaryButtonColors()
                ) {
                    Text(text = stringResource(Res.string.quick_rules_title), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                }

                if (!inGame) {
                    OutlinedButton(
                        onClick = { onDismiss(); onOpenFullRules() },
                        modifier = Modifier.fillMaxWidth().height(38.dp),
                        shape = AppStyles.ButtonShape,
                        border = AppStyles.SubtleBorder,
                        colors = AppStyles.secondaryButtonColors()
                    ) {
                        Text(text = stringResource(Res.string.settings_full_rules), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    }

                    OutlinedButton(
                        onClick = { onDismiss(); onOpenCollection() },
                        modifier = Modifier.fillMaxWidth().height(38.dp),
                        shape = AppStyles.ButtonShape,
                        border = AppStyles.SubtleBorder,
                        colors = AppStyles.secondaryButtonColors()
                    ) {
                        Text(text = stringResource(Res.string.settings_collection), fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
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
                    OutlinedButton(
                        onClick = {
                            onDismiss()
                            if (inGame) onExitMatch() else onExitApp()
                        },
                        shape = AppStyles.ButtonShape,
                        border = AppStyles.DangerBorder,
                        colors = AppStyles.dangerOutlinedColors(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = stringResource(if (inGame) Res.string.btn_menu else Res.string.btn_exit_app),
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
