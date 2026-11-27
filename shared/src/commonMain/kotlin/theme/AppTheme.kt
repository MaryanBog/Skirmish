package theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ButtonColors
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Typography
import androidx.compose.material.darkColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object AppColors {
    val Background = Color(0xFF0A1116)
    val SurfaceDark = Color(0xFF101B22)
    val TableSurface = Color(0xFF0E1820)
    val CardBackground = Color(0xFF13202A)
    val CardActive = Color(0xFF1B3340)
    val BadgeDark = Color(0xFF15242E)
    val OverlayDark = Color(0xE6080E12)
    val OverlayBadge = Color(0xB3080E12)

    val AccentPrimary = Color(0xFF00BCD4)
    val AccentBright = Color(0xFF00E5FF)
    val AccentSoft = Color(0xFF80DEEA)
    val AccentGreen = Color(0xFF00E676)
    val AccentSuccessBtn = Color(0xFF2E7D32)
    val AccentGold = Color(0xFFFFD54F)
    val AccentTrump = Color(0xFFFF9100)
    val AccentDanger = Color(0xFFFF5252)
    val DangerButton = Color(0xFFD84315)
    val DangerBg = Color(0xFF211414)
    val DangerText = Color(0xFFFF8A65)

    val BorderSubtle = Color(0xFF283C48)
    val BorderMuted = Color(0xFF37474F)
    val DividerColor = Color(0xFF263238)

    val TextPrimary = Color(0xFFE0E6ED)
    val TextSecondary = Color(0xFFB0BEC5)
    val TextMuted = Color(0xFF90A4AE)
    val TextHint = Color(0xFF546E7A)
    val TextDarkOnAccent = Color(0xFF061014)
    // Faction colors
    val FactionHuman = Color(0xFF4A90E2)
    val FactionNeutral = Color(0xFF9B9B9B)
    val FactionSynthetic = Color(0xFF00BCD4)
    val FactionArachnid = Color(0xFF8BC34A)
    val FactionCrystallid = Color(0xFFAB47BC)
    val FactionThermid = Color(0xFFFF7043)
    val FactionAmphibian = Color(0xFF26A69A)
    val FactionMycelid = Color(0xFFD4E157)
    val FactionSymbiont = Color(0xFFEC407A)
    val HexTableTop = Color(0xFFD5E3E8)
    val HexTableBottom = Color(0xFFC1D4DC)
    val HexStroke = Color(0x665B7C8A)
    val HexHighlight = Color(0x59EAF3F6)
    val HexVignetteEdge = Color(0x1F0A1116)
    val HexBorder = Color(0xFF6A8D9C)
    val TextOnLightTable = Color(0xFF1A2B34)
}

object AppTypography {
    val AppTitle = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 28.sp, letterSpacing = 1.sp)
    val DialogTitle = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 18.sp, letterSpacing = 0.4.sp)
    val BodyText = TextStyle(fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 19.sp, letterSpacing = 0.2.sp)
    val ButtonText = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 14.sp, letterSpacing = 0.3.sp)
    val PrimaryButtonText = TextStyle(fontWeight = FontWeight.ExtraBold, fontSize = 13.sp, letterSpacing = 0.4.sp)
    val HudBadge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 11.sp)

    val MaterialTypography = Typography(
        defaultFontFamily = FontFamily.SansSerif,
        h5 = DialogTitle,
        body1 = BodyText,
        button = ButtonText
    )
}

object AppStyles {
    val DialogShape = RoundedCornerShape(14.dp)
    val ButtonShape = RoundedCornerShape(10.dp)
    val TableShape = RoundedCornerShape(8.dp)
    val ChipShape = RoundedCornerShape(6.dp)

    val SubtleBorder = BorderStroke(1.dp, AppColors.BorderSubtle)
    val MutedBorder = BorderStroke(1.dp, AppColors.BorderMuted)
    val AccentBorder = BorderStroke(1.dp, AppColors.AccentPrimary.copy(alpha = 0.65f))
    val ActiveBorder = BorderStroke(1.5.dp, AppColors.AccentGreen)
    val DangerBorder = BorderStroke(1.dp, AppColors.DangerButton.copy(alpha = 0.75f))

    val MaterialPalette = darkColors(
        primary = AppColors.AccentPrimary,
        background = AppColors.Background,
        surface = AppColors.SurfaceDark
    )

    @Composable
    fun primaryButtonColors(): ButtonColors = ButtonDefaults.buttonColors(
        backgroundColor = AppColors.AccentPrimary,
        contentColor = AppColors.TextDarkOnAccent
    )

    @Composable
    fun secondaryButtonColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
        backgroundColor = AppColors.CardBackground,
        contentColor = AppColors.TextPrimary
    )

    @Composable
    fun accentOutlinedColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
        backgroundColor = AppColors.CardBackground,
        contentColor = AppColors.AccentSoft
    )

    @Composable
    fun dangerOutlinedColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
        backgroundColor = AppColors.DangerBg,
        contentColor = AppColors.DangerText
    )

    @Composable
    fun iconButtonColors(): ButtonColors = ButtonDefaults.outlinedButtonColors(
        backgroundColor = Color.Transparent,
        contentColor = AppColors.AccentBright
    )
}
