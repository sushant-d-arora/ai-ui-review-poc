package com.example.myapplication.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.R

internal object NotificationTokens {
    val ScreenBackground = Color(0xFFF1F5F9)
    val CardBackground = Color.White
    val Action = Color(0xFF2563EB)
    val PrimaryText = Color(0xFF172033)
    val SecondaryText = Color(0xFF64748B)
    val ActionLabel = Color.White
    val Divider = Color(0xFFE2E8F0)
    val SwitchOffTrack = Color(0xFF64748B)
    val SwitchThumb = Color.White

    val ContainerPadding = 16.dp
    val ItemSpacing = 12.dp
    val CardRadius = 16.dp
    val HeaderMinHeight = 48.dp
    val BackIconSize = 16.dp
    val BackIconStroke = 2.25.dp
    val RowMinHeight = 56.dp
    val RowTextSpacing = 2.dp
    val DividerThickness = 1.dp
    val SwitchWidth = 44.dp
    val SwitchHeight = 26.dp
    val SwitchInset = 3.dp
    val SwitchThumbSize = 20.dp
    val ButtonMinHeight = 48.dp
    val ButtonRadius = 8.dp
    val ButtonHorizontalPadding = 12.dp

    private val inter = FontFamily(
        Font(R.font.inter_regular, FontWeight.Normal),
        Font(R.font.inter_semibold, FontWeight.SemiBold)
    )

    val TitleStyle = textStyle(24.sp, 32.sp, FontWeight.SemiBold)
    val HeadingStyle = textStyle(16.sp, 24.sp, FontWeight.SemiBold)
    val LabelStyle = textStyle(14.sp, 20.sp, FontWeight.SemiBold)
    val BodyStyle = textStyle(14.sp, 20.sp, FontWeight.Normal)

    private fun textStyle(size: TextUnit, lineHeight: TextUnit, weight: FontWeight) =
        TextStyle(
            fontFamily = inter,
            fontSize = size,
            fontWeight = weight,
            lineHeight = lineHeight,
            letterSpacing = 0.sp,
            lineHeightStyle = LineHeightStyle(
                alignment = LineHeightStyle.Alignment.Center,
                trim = LineHeightStyle.Trim.None
            )
        )
}
