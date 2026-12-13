package games.solitaire.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.model.CardSuit
import common.model.ClassicCard
import org.jetbrains.compose.resources.painterResource
import theme.AppColors

@Composable
fun SolitaireFaceUpCard(
    card: ClassicCard,
    width: Dp,
    height: Dp,
    isSelected: Boolean = false,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val borderColor = if (isSelected) AppColors.AccentGreen else Color(0xFFB0BEC5)
    val rankColor = if (card.suit.isRed) Color(0xFFC62828) else Color(0xFF102027)

    Card(
        modifier = modifier
            .width(width)
            .height(height)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(if (isSelected) 2.dp else 1.dp, borderColor),
        backgroundColor = if (isSelected) Color(0xFFE8F5E9) else Color(0xFFF3F7F9),
        elevation = if (isSelected) 6.dp else 2.dp
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            // Верхняя полоска с рангом и мастью (всегда видна в каскаде)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 3.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = card.rank.shortLabel,
                    color = rankColor,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = if (width < 56.dp) 11.sp else 13.sp,
                    maxLines = 1
                )
                Image(
                    painter = painterResource(card.suit.flagIcon),
                    contentDescription = null,
                    modifier = Modifier.size(if (width < 56.dp) 11.dp else 13.dp)
                )
            }

            // Центральный арт для фигур или крупный символ масти
            val art = card.figureArt
            if (art != null) {
                Image(
                    painter = painterResource(art),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 15.dp, start = 4.dp, end = 4.dp, bottom = 3.dp)
                )
            } else {
                Image(
                    painter = painterResource(card.suit.flagIcon),
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(width * 0.48f)
                        .align(Alignment.Center)
                        .offset(y = 5.dp)
                )
            }
        }
    }
}

@Composable
fun SolitaireFaceDownCard(
    width: Dp,
    height: Dp,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .width(width)
            .height(height)
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(1.dp, AppColors.AccentPrimary.copy(alpha = 0.7f)),
        backgroundColor = AppColors.CardBackground,
        elevation = 2.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp)
                .border(1.dp, AppColors.BorderMuted, RoundedCornerShape(4.dp))
                .background(
                    Brush.linearGradient(listOf(AppColors.SurfaceDark, AppColors.CardActive)),
                    RoundedCornerShape(4.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "H",
                color = AppColors.AccentBright.copy(alpha = 0.5f),
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun SolitaireEmptySlot(
    width: Dp,
    height: Dp,
    suitHint: CardSuit? = null,
    labelHint: String? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .width(width)
            .height(height)
            .background(AppColors.SurfaceDark.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
            .border(1.dp, AppColors.BorderMuted, RoundedCornerShape(6.dp))
            .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        contentAlignment = Alignment.Center
    ) {
        when {
            suitHint != null -> {
                Image(
                    painter = painterResource(suitHint.flagIcon),
                    contentDescription = null,
                    modifier = Modifier.size(width * 0.45f).alpha(0.35f)
                )
            }
            labelHint != null -> {
                Text(
                    text = labelHint,
                    color = AppColors.TextOnLightTable.copy(alpha = 0.55f),
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.sp
                )
            }
        }
    }
}
