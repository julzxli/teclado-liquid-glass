package io.github.tecladoliquido.ui

import android.os.SystemClock
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.changedToDown
import androidx.compose.ui.input.pointer.changedToUp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import android.os.Build
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.kyant.backdrop.Backdrop
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberCombinedBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.highlight.Highlight
import io.github.tecladoliquido.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.floor

data class KeyboardState(
    val layer: Layer = Layer.LETTERS,
    val shift: Shift = Shift.OFF,
    val rows: List<String> = listOf("qwertyuiop", "asdfghjklñ", "zxcvbnm"),
    val enterLabel: String = "intro",
    val password: Boolean = false,
    val hasMic: Boolean = true,
)

/**
 * onKey fires on touch down. onAccent replaces the letter just typed with the chosen accent.
 */
@Composable
fun KeyboardView(
    state: KeyboardState,
    settings: Settings,
    onKey: (Int) -> Unit,
    accentsFor: (Int) -> String = { "" },
    onAccent: (String) -> Unit = {},
    shownCount: Int = 0,
) {
    val dark = when (settings.mode) {
        Mode.DARK -> true
        Mode.LIGHT -> false
        Mode.AUTO -> isSystemInDarkTheme()
    }
    val colors = palette(settings, dark)
    val measurer = rememberTextMeasurer(cacheSize = 64)
    val presses = remember { mutableStateMapOf<Long, Press>() }
    val scope = rememberCoroutineScope()
    val current by rememberUpdatedState(state)
    val cfg by rememberUpdatedState(settings)
    val key by rememberUpdatedState(onKey)
    val accent by rememberUpdatedState(onAccent)
    val options by rememberUpdatedState(accentsFor)

    val enter = remember { Animatable(1f) }
    LaunchedEffect(shownCount) {
        enter.snapTo(1f)
        enter.animateTo(0f)
    }

    GlassPanel(settings, dark, Modifier.fillMaxWidth().graphicsLayer { translationY = size.height * enter.value }) {
        BoxWithConstraints(Modifier.fillMaxWidth().navigationBarsPadding()) {
            val density = LocalDensity.current
            val width = constraints.maxWidth.toFloat()
            // Never cover more than half the screen (landscape).
            val maxHeight = LocalConfiguration.current.screenHeightDp * density.density * 0.5f
            val (sx, sy) = Metrics.scales(width, settings, maxHeight)
            val ts = textScale(sx, sy)
            val keys = Metrics.keys(width, state.layer, settings, state.rows, maxHeight)
                .filter { it.code != Codes.MIC || state.hasMic }
            val latest by rememberUpdatedState(keys)
            // Real glass bubble: refracts the wallpaper plus the keys under it.
            val wallpaper = LocalGlassBackdrop.current
            val keysLayer = rememberLayerBackdrop()
            val glassBubble = wallpaper != null && glassLevel(Build.VERSION.SDK_INT) != GlassLevel.FLAT

            Canvas(
                Modifier.fillMaxWidth().height(with(density) { (Metrics.HEIGHT * sy).toDp() })
                    .then(if (glassBubble) Modifier.layerBackdrop(keysLayer) else Modifier)
                    .pointerInput(Unit) {
                    val jobs = mutableMapOf<Long, Job>()
                    val touches = Touches({ latest }) { key(it) }
                    awaitEachGesture {
                        do {
                            val event = awaitPointerEvent()
                            for (change in event.changes) {
                                val id = change.id.value
                                val pos = change.position
                                if (change.changedToDown()) {
                                    val upper = current.shift != Shift.OFF
                                    jobs.filterKeys { presses[it]?.key?.code != Codes.BACKSPACE }.values.forEach { it.cancel() }
                                    dropOptions(presses)
                                    val hit = touches.down(id, pos.x, pos.y) ?: continue
                                    presses[id] = Press(hit, upper = upper)
                                    jobs[id] = scope.launch {
                                        if (hit.code == Codes.BACKSPACE) {
                                            delay(400)
                                            while (true) { key(Codes.BACKSPACE); delay(60) }
                                        } else if (hit.code > 0) {
                                            delay(cfg.longPressMs.toLong())
                                            val found = longPressOptions(current.password, options(hit.code))
                                            if (found.isNotEmpty()) presses[id] = Press(hit, found, 0, upper)
                                        }
                                    }
                                } else if (change.changedToUp()) {
                                    jobs.remove(id)?.cancel()
                                    presses.remove(id)?.let { p ->
                                        if (p.options.isNotEmpty()) {
                                            val c = p.options[p.selected].toString()
                                            accent(if (p.upper) c.uppercase() else c)
                                        }
                                    }
                                } else {
                                    presses[id]?.takeIf { it.options.isNotEmpty() }?.let { p ->
                                        val i = floor((pos.x - optionsLeft(p, size.width.toFloat())) / p.key.w).toInt()
                                        presses[id] = p.copy(selected = i.coerceIn(0, p.options.length - 1))
                                    }
                                }
                                change.consume()
                            }
                        } while (event.changes.any { it.pressed })
                        jobs.values.forEach { it.cancel() }
                        jobs.clear()
                        presses.clear()
                    }
                },
            ) {
                val radius = CornerRadius(settings.radius * density.density)
                val pressed = presses.values.map { it.key.code }.toSet()
                for (k in keys) {
                    val c = Offset(k.x + k.w / 2, k.y + k.h / 2)
                    if (k.code == Codes.EMOJI) { icon("emoji", c, ts, colors.icon); continue }
                    if (k.code == Codes.MIC) { icon("mic", c, ts, colors.icon); continue }
                    val down = k.code in pressed
                    drawRoundRect(colors.shadow, Offset(k.x, k.y + 2 * sy), Size(k.w, k.h), radius)
                    val shifted = k.code == Codes.SHIFT && state.shift != Shift.OFF
                    val face = when {
                        shifted -> colors.key
                        k.special -> if (down) colors.key else colors.special
                        down && k.code < 0 -> colors.special
                        else -> colors.key
                    }
                    drawRoundRect(face, Offset(k.x, k.y), Size(k.w, k.h), radius)
                    when (k.code) {
                        Codes.SHIFT -> {
                            icon("shift", c, ts, colors.text, state.shift != Shift.OFF)
                            if (state.shift == Shift.LOCK) {
                                drawRect(colors.text, Offset(c.x - 16 * ts, c.y + 22 * ts), Size(32 * ts, 4 * ts))
                            }
                        }
                        Codes.BACKSPACE -> icon("delete", c, ts, colors.text)
                        Codes.SPACE -> label(measurer, "espacio", c, 29 * ts, colors)
                        Codes.ENTER -> label(measurer, state.enterLabel, c, 29 * ts, colors)
                        Codes.NUMBERS -> label(measurer, "123", c, 29 * ts, colors)
                        Codes.LETTERS -> label(measurer, "ABC", c, 29 * ts, colors)
                        Codes.SYMBOLS -> label(measurer, "#+=", c, 29 * ts, colors)
                        else -> label(measurer, labelFor(k.code, state.shift, settings), c, 40 * ts, colors)
                    }
                }
                for (p in presses.values) {
                    val k = p.key
                    if (glassBubble || !showBubble(settings, state.password, k.code, p.options.isNotEmpty())) continue
                    val texts = if (p.options.isEmpty()) listOf(labelFor(k.code, if (p.upper) Shift.ONCE else Shift.OFF, settings))
                    else p.options.map { if (p.upper) it.uppercase() else it.toString() }
                    val w = if (p.options.isEmpty()) k.w * 1.35f else k.w * texts.size
                    val left = if (p.options.isEmpty()) (k.x + k.w / 2 - w / 2).coerceIn(0f, size.width - w)
                    else optionsLeft(p, size.width)
                    val top = (k.y - k.h * 1.1f).coerceAtLeast(0f)
                    val bubble = if (dark) androidx.compose.ui.graphics.Color(0xFF7A7A7E) else androidx.compose.ui.graphics.Color.White
                    drawRoundRect(colors.icon.copy(alpha = 0.35f), Offset(left - 2, top - 2), Size(w + 4, k.h + 4), radius)
                    drawRoundRect(bubble, Offset(left, top), Size(w, k.h), radius)
                    texts.forEachIndexed { i, t ->
                        val cell = w / texts.size
                        if (p.options.isNotEmpty() && i == p.selected) {
                            drawRoundRect(colors.icon.copy(alpha = 0.25f), Offset(left + i * cell, top), Size(cell, k.h), radius)
                        }
                        label(measurer, t, Offset(left + cell * (i + 0.5f), top + k.h / 2), 48 * ts, colors)
                    }
                }
            }
            if (glassBubble) {
                val backdrop = rememberCombinedBackdrop(wallpaper!!, keysLayer)
                for (p in presses.values) {
                    if (showBubble(settings, state.password, p.key.code, p.options.isNotEmpty())) {
                        GlassBubble(backdrop, p, width, settings, dark, colors, ts)
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassBubble(
    backdrop: Backdrop, p: Press, width: Float, settings: Settings, dark: Boolean, colors: Palette, sx: Float,
) {
    val k = p.key
    val texts = if (p.options.isEmpty()) listOf(labelFor(k.code, if (p.upper) Shift.ONCE else Shift.OFF, settings))
    else p.options.map { if (p.upper) it.uppercase() else it.toString() }
    val w = if (p.options.isEmpty()) k.w * 1.35f else k.w * texts.size
    val left = if (p.options.isEmpty()) (k.x + k.w / 2 - w / 2).coerceIn(0f, width - w) else optionsLeft(p, width)
    val top = (k.y - k.h * 1.1f).coerceAtLeast(0f)
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    val tint = if (dark) androidx.compose.ui.graphics.Color.White.copy(alpha = 0.22f)
    else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.55f)
    Canvas(
        Modifier.offset { IntOffset(left.toInt(), top.toInt()) }
            .size(with(density) { w.toDp() }, with(density) { k.h.toDp() })
            .drawBackdrop(
                backdrop = backdrop,
                shape = { RoundedCornerShape(14.dp) },
                effects = {
                    blur(2.dp.toPx())
                    if (glassLevel(Build.VERSION.SDK_INT) == GlassLevel.FULL) {
                        lens(10.dp.toPx(), settings.refraction.dp.toPx())
                    }
                },
                highlight = { Highlight.Default.copy(alpha = settings.shine) },
                onDrawSurface = { drawRect(tint) },
            ),
    ) {
        texts.forEachIndexed { i, t ->
            val cell = size.width / texts.size
            if (p.options.isNotEmpty() && i == p.selected) {
                drawRect(colors.icon.copy(alpha = 0.25f), Offset(i * cell, 0f), Size(cell, size.height))
            }
            label(measurer, t, Offset(cell * (i + 0.5f), size.height / 2), 48 * sx, colors)
        }
    }
}

private fun optionsLeft(p: Press, width: Float): Float {
    val w = p.key.w * p.options.length
    return p.key.x.coerceIn(0f, (width - w).coerceAtLeast(0f))
}

private fun DrawScope.label(m: TextMeasurer, text: String, center: Offset, px: Float, colors: Palette) {
    val layout = m.measure(text, TextStyle(color = colors.text, fontSize = (px / (density * fontScale)).asSp()))
    drawText(layout, topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f))
}

private fun Float.asSp() = androidx.compose.ui.unit.TextUnit(this, androidx.compose.ui.unit.TextUnitType.Sp)
