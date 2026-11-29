package com.duadunia.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DuaDuniaColors {
    val Background = Color(0xFF0F0F14)
    val Surface = Color(0xFF1A1A24)
    val SurfaceVariant = Color(0xFF242433)
    val Error = Color(0xFFEF4444)
    val RealWorldAccent = Color(0xFFF59E0B)
    val FantasyAccent = Color(0xFF8B5CF6)
    val TextPrimary = Color(0xFFF3F1EC)
    val TextSecondary = Color(0xFFA8A49C)
    val BorderSubtle = Color(0x14FFFFFF)
}

val DuaDuniaTypography = Typography(
    titleMedium = TextStyle(
        fontSize = 16.sp,
        fontWeight = FontWeight.SemiBold,
        lineHeight = 22.sp,
        color = DuaDuniaColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        fontWeight = FontWeight.Normal,
        lineHeight = 20.sp,
        color = DuaDuniaColors.TextPrimary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        lineHeight = 16.sp,
        color = DuaDuniaColors.TextSecondary
    )
)

@Composable
fun DuaDuniaTheme(
    isFantasyTab: Boolean,
    content: @Composable () -> Unit
) {
    val primaryAccent = if (isFantasyTab) {
        DuaDuniaColors.FantasyAccent
    } else {
        DuaDuniaColors.RealWorldAccent
    }

    val colorScheme = darkColorScheme(
        primary = primaryAccent,
        onPrimary = if (isFantasyTab) Color.White else DuaDuniaColors.Background,
        secondary = if (isFantasyTab) DuaDuniaColors.RealWorldAccent else DuaDuniaColors.FantasyAccent,
        background = DuaDuniaColors.Background,
        onBackground = DuaDuniaColors.TextPrimary,
        surface = DuaDuniaColors.Surface,
        onSurface = DuaDuniaColors.TextPrimary,
        surfaceVariant = DuaDuniaColors.SurfaceVariant,
        onSurfaceVariant = DuaDuniaColors.TextSecondary,
        error = DuaDuniaColors.Error,
        onError = Color.White
    )

    MaterialTheme(
        colorScheme = colorScheme,
        typography = DuaDuniaTypography,
        content = content
    )
}
