package app.swipeclean.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

/** "Ocean Light" palette: white, sea blue, sky blue, navy, yellow. */
object Ocean {
    val Navy = Color(0xFF0B2350)
    val Deep = Color(0xFF0B3D91)
    val Sky = Color(0xFF5EC8F2)
    val Sea = Color(0xFF00A3B8)
    val Yellow = Color(0xFFFFC83D)
    val YellowSoft = Color(0xFFFFF4D2)
    val YellowText = Color(0xFF6B4700)
    val SkySoft = Color(0xFFE3F4FB)
    val SeaText = Color(0xFF0A6E8A)
    val Muted = Color(0xFF4A5D7E)
    val Line = Color(0xFFD3E3F0)
    val Track = Color(0xFFDCE8F3)
    val BgBottom = Color(0xFFEEF6FC)

    val keepGradient = Brush.linearGradient(listOf(Sky, Deep))
    val progressGradient = Brush.horizontalGradient(listOf(Sky, Sea))
    val pageGradient = Brush.verticalGradient(listOf(Color.White, BgBottom))
}

@Composable
fun SwipeCleanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = Ocean.Deep,
            secondary = Ocean.Sea,
            tertiary = Ocean.Yellow,
            background = Color.White,
            surface = Color.White,
            onSurface = Ocean.Navy,
            onBackground = Ocean.Navy,
        ),
        content = content,
    )
}

@Composable
fun OceanBackground(content: @Composable BoxScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Ocean.pageGradient), content = content)
}

val ThaiMonths = listOf(
    "ม.ค.", "ก.พ.", "มี.ค.", "เม.ย.", "พ.ค.", "มิ.ย.",
    "ก.ค.", "ส.ค.", "ก.ย.", "ต.ค.", "พ.ย.", "ธ.ค.",
)

fun formatBytes(bytes: Long): String {
    val mb = bytes / 1_048_576.0
    return if (mb >= 1024) String.format("%.1f GB", mb / 1024) else String.format("%.0f MB", mb)
}
