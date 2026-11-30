package com.music.bitchord.ios

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.music.bitchord.sharedui.resources.Res
import com.music.bitchord.sharedui.resources.sf_pro_display_bold
import com.music.bitchord.sharedui.resources.sf_pro_display_heavy
import com.music.bitchord.sharedui.resources.sf_pro_display_medium
import com.music.bitchord.sharedui.resources.sf_pro_display_regular
import com.music.bitchord.sharedui.resources.sf_pro_display_semibold
import com.music.bitchord.ui.theme.bitChordTypography
import org.jetbrains.compose.resources.Font

private val DarkColors = darkColorScheme(
    primary = Color.White,
    onPrimary = Color.Black,
    background = Color.Black,
    onBackground = Color.White,
    surface = Color(0xFF0D0D0F),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1C1C1E),
    onSurfaceVariant = Color(0xFF8E8E93),
    outline = Color(0xFF2C2C2E),
)

private val LightColors = lightColorScheme(
    primary = Color.Black,
    onPrimary = Color.White,
    background = Color.White,
    onBackground = Color.Black,
    surface = Color(0xFFF7F7F9),
    onSurface = Color.Black,
    surfaceVariant = Color(0xFFF2F2F7),
    onSurfaceVariant = Color(0xFF6E6E73),
    outline = Color(0xFFE5E5EA),
)

@Composable
fun iosSFProFamily(): FontFamily = FontFamily(
    Font(Res.font.sf_pro_display_regular, FontWeight.W400),
    Font(Res.font.sf_pro_display_regular, FontWeight.W500),
    Font(Res.font.sf_pro_display_medium, FontWeight.W600),
    Font(Res.font.sf_pro_display_semibold, FontWeight.W700),
    Font(Res.font.sf_pro_display_bold, FontWeight.W800),
)

@Composable
fun IosBitChordTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        typography = bitChordTypography(iosSFProFamily(), legacy = false),
        content = content,
    )
}
