package common.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import common.model.CardSuit
import common.model.ClassicCard
import org.jetbrains.compose.resources.painterResource
import theme.AppColors
import theme.AppStyles

@Composable
fun CardBackView(
    compact: Boolean = false,
    modifier: Modifier = Modifier
) {
    val cardWidth = if (compact) 52.dp else 84.dp
    val cardHeight = if (compact) 74.dp else 118.dp

    Card(
        modifier = modifier.width(cardWidth).height(cardHeight),
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.5.dp, AppColors.AccentPrimary.copy(alpha = 0.7f)),
        backgroundColor = AppColors.CardBackground,
        elevation = 3.dp
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
                .border(1.dp, AppColors.BorderSubtle, RoundedCornerShape(5.dp))
                .background(
                    Brush.linearGradient(
                        listOf(AppColors.SurfaceDark, AppColors.CardActive)
                    ),
                    RoundedCornerShape(5.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "H",
                color = AppColors.AccentBright.copy(alpha = 0.55f),
                fontWeight = FontWeight.ExtraBold,
                fontSize = if (compact) 16.sp else 24.sp
            )
        }
    }
}

@Composable
fun ClassicDeckView(
    remainingCount: Int,
    trumpCard: ClassicCard?,
    trumpSuit: CardSuit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (remainingCount > 0 && trumpCard != null) {
            Box(
                modifier = Modifier.width(86.dp).height(92.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                Box(modifier = Modifier.offset(x = 24.dp).rotate(90f)) {
                    ClassicCardView(
                        card = trumpCard,
                        isTrump = true,
                        compact = true
                    )
                }
                if (remainingCount > 1) {
                    CardBackView(compact = true)
                }
            }
            Spacer(Modifier.height(4.dp))
            Text(
                text = remainingCount.toString(),
                color = AppColors.TextOnLightTable,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            )
        } else {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .background(Color.White.copy(alpha = 0.7f), AppStyles.ChipShape)
                    .border(1.dp, AppColors.AccentTrump, AppStyles.ChipShape)
                    .padding(6.dp)
            ) {
                Image(
                    painter = painterResource(trumpSuit.flagIcon),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp)
                )
                Text(
                    text = "0",
                    color = AppColors.TextOnLightTable,
                    fontWeight = FontWeight.Bold,
                    fontSize = 11.sp
                )
            }
        }
    }
}
