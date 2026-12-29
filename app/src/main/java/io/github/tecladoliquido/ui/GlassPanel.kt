package io.github.tecladoliquido.ui

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.rememberCanvasBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import io.github.tecladoliquido.Settings
import io.github.tecladoliquido.Theme

/** The wallpaper the glass refracts; an IME cannot see the app behind it. */
val LocalGlassBackdrop = staticCompositionLocalOf<Backdrop?> { null }

private fun DrawScope.wallpaper(dark: Boolean) {
    val base = if (dark) listOf(Color(0xFF1B2740), Color(0xFF3A2348), Color(0xFF0F3A34))
    else listOf(Color(0xFFBFD9FF), Color(0xFFF2D3F0), Color(0xFFC9F0DD))
    drawRect(Brush.linearGradient(base, Offset.Zero, Offset(size.width, size.height)))
    val blobs = listOf(Color(0xFF4C8DFF), Color(0xFFFF6FB5), Color(0xFF2FD3A5), Color(0xFFFFB347))
    blobs.forEachIndexed { i, color ->
        val center = Offset(size.width * (0.12f + 0.25f * i), size.height * if (i % 2 == 0) 0.3f else 0.75f)
        drawCircle(color.copy(alpha = if (dark) 0.45f else 0.55f), size.width * 0.11f, center)
    }
}

@Composable
fun GlassPanel(settings: Settings, dark: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    if (settings.style != Theme.GLASS) {
        Box(modifier.background(palette(settings, dark).panel)) { content() }
        return
    }
    val backdrop = rememberCanvasBackdrop { wallpaper(dark) }
    val level = glassLevel(Build.VERSION.SDK_INT)
    val shape = RoundedCornerShape(topStart = 30.dp, topEnd = 30.dp)
    val surface = (if (dark) Color.Black else Color.White).copy(alpha = 0.6f * (1f - settings.transparency))
    val glass = if (level == GlassLevel.FLAT) {
        Modifier.background(Brush.verticalGradient(if (dark) listOf(Color(0xFF2A2F45), Color(0xFF202A2C))
        else listOf(Color(0xFFD5E2F7), Color(0xFFE6DCEB))), shape)
    } else {
        Modifier.drawBackdrop(
            backdrop = backdrop,
            shape = { shape },
            effects = {
                blur(settings.blur.dp.toPx())
                if (level == GlassLevel.FULL) lens(settings.refraction.dp.toPx(), settings.refraction.dp.toPx() * 1.5f)
            },
            highlight = { Highlight.Default.copy(alpha = settings.shine) },
            onDrawSurface = { drawRect(surface) },
        )
    }
    CompositionLocalProvider(LocalGlassBackdrop provides backdrop) {
        Box(modifier.then(glass)) { content() }
    }
}
