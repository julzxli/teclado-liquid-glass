package io.github.tecladoliquido.ui

import io.github.tecladoliquido.*
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

data class KeyRect(val code: Int, val x: Float, val y: Float, val w: Float, val h: Float, val special: Boolean = false)

/** Coordinates come from the reference screenshot: a 742 x 602 keyboard. */
object Metrics {
    const val WIDTH = 742f
    const val HEIGHT = 602f
    private val ROW_Y = floatArrayOf(65f, 167.6f, 270f, 373f)

    fun scales(widthPx: Float, s: Settings, maxHeightPx: Float = Float.MAX_VALUE): Pair<Float, Float> {
        val sx = widthPx / WIDTH
        return sx to min(sx * s.height, maxHeightPx / HEIGHT)
    }

    fun keys(
        widthPx: Float, layer: Layer, s: Settings, rows: List<String>, maxHeightPx: Float = Float.MAX_VALUE,
    ): List<KeyRect> {
        val (sx, sy) = scales(widthPx, s, maxHeightPx)
        val gap = (s.spacing - 1f) * 10f
        val out = mutableListOf<KeyRect>()
        fun add(code: Int, x: Float, row: Int, w: Float, special: Boolean = false) {
            out += KeyRect(code, (x + gap / 2) * sx, (ROW_Y[row] + gap / 2) * sy, (w - gap) * sx, (83f - gap) * sy, special)
        }
        for (row in 0..1) rows[row].forEachIndexed { i, c -> add(c.code, 7f + i * 73.7f, row, 64f) }
        if (layer == Layer.LETTERS) {
            add(Codes.SHIFT, 7f, 2, 81f)
            rows[2].forEachIndexed { i, c -> add(c.code, 120f + i * 73.5f, 2, 63f) }
        } else {
            add(if (layer == Layer.NUMBERS) Codes.SYMBOLS else Codes.NUMBERS, 7f, 2, 81f, true)
            rows[2].forEachIndexed { i, c -> add(c.code, 120f + i * 102.8f, 2, 92.8f) }
        }
        add(Codes.BACKSPACE, 654f, 2, 81f, true)
        add(if (layer == Layer.LETTERS) Codes.NUMBERS else Codes.LETTERS, 7f, 3, 177f, true)
        add(Codes.SPACE, 192f, 3, 359f)
        add(Codes.ENTER, 561f, 3, 174f, true)
        out += KeyRect(Codes.EMOJI, 38f * sx, 492f * sy, 70f * sx, 70f * sy, true)
        out += KeyRect(Codes.MIC, 630f * sx, 492f * sy, 70f * sx, 70f * sy, true)
        return out
    }
}

fun labelFor(c: Int, shift: Shift, s: Settings): String {
    val text = String(Character.toChars(c))
    val upper = shift != Shift.OFF || (s.fixedCaps && s.style == Theme.CLASSIC)
    return if (upper) text.uppercase() else text
}

data class Press(val key: KeyRect, val options: String = "", val selected: Int = 0, val upper: Boolean = false)

/** Labels shrink with whichever axis is tighter, so they fit inside capped landscape keys. */
fun textScale(sx: Float, sy: Float): Float = min(sx, sy)
/** No hidden accent substitution in password fields. */
fun longPressOptions(password: Boolean, found: String): String = if (password) "" else found
/** A new finger cancels pending accents: the held letter is no longer the one before the cursor. */
fun dropOptions(presses: MutableMap<Long, Press>) {
    for (id in presses.keys.toList()) presses[id] = presses.getValue(id).copy(options = "")
}

fun showBubble(s: Settings, password: Boolean, code: Int, hasOptions: Boolean = false): Boolean =
    (s.bubble || hasOptions) && !password && code > 0

/** Keys fire on touch down, so overlapping fingers keep their order. Gaps go to the nearest key. */
class Touches(private val keys: () -> List<KeyRect>, private val onKey: (Int) -> Unit) {
    fun down(id: Long, x: Float, y: Float): KeyRect? {
        val key = keys().minByOrNull {
            hypot(max(max(it.x - x, x - it.x - it.w), 0f), max(max(it.y - y, y - it.y - it.h), 0f))
        } ?: return null
        onKey(key.code)
        return key
    }
}
