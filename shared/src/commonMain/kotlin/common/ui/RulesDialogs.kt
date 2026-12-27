package common.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import org.jetbrains.compose.resources.stringResource
import skirmish.shared.generated.resources.*
import theme.AppColors
import theme.AppStyles
import theme.AppTypography

@Composable
fun QuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.quick_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.quick_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.quick_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.quick_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.quick_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.quick_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun FullRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth().heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.full_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f).verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = stringResource(Res.string.full_rules_body),
                        color = AppColors.TextPrimary,
                        style = AppTypography.BodyText
                    )
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_close), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun DurakQuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.durak_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.durak_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.durak_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.durak_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.durak_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.durak_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun BlackjackQuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.bj_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.bj_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.bj_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.bj_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.bj_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.bj_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun PokerQuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.pk_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.pk_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.pk_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.pk_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.pk_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.pk_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun BridgeQuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.br_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.br_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.br_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.br_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.br_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.br_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun SolitaireQuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.sol_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.sol_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.sol_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.sol_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.sol_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.sol_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun HeartsQuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.ht_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.ht_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.ht_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.ht_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.ht_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.ht_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}

@Composable
fun ThousandQuickRulesDialog(onDismiss: () -> Unit) {
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = AppStyles.DialogShape,
            color = AppColors.SurfaceDark,
            border = AppStyles.SubtleBorder
        ) {
            Column(
                modifier = Modifier.padding(18.dp).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(Res.string.th_rules_title),
                    color = AppColors.AccentBright,
                    style = AppTypography.DialogTitle
                )

                Column(
                    modifier = Modifier.weight(1f, fill = false).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(text = stringResource(Res.string.th_rule_1), color = Color.White, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.th_rule_2), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.th_rule_3), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.th_rule_4), color = AppColors.TextPrimary, style = AppTypography.BodyText)
                    Text(text = stringResource(Res.string.th_rule_5), color = AppColors.AccentSoft, style = AppTypography.BodyText)
                }

                Button(
                    onClick = onDismiss,
                    shape = AppStyles.ButtonShape,
                    colors = AppStyles.primaryButtonColors(),
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(text = stringResource(Res.string.btn_got_it), style = AppTypography.PrimaryButtonText)
                }
            }
        }
    }
}
