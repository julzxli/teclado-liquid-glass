package io.github.tecladoliquido.ui

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.geometry.CornerRadius

/** Own vector icons, drawn in reference units around the key centre; u is pixels per unit. */
fun DrawScope.icon(name: String, center: Offset, u: Float, color: Color, filled: Boolean = false) {
    val line = Stroke(3f * u, cap = StrokeCap.Round, join = StrokeJoin.Round)
    fun path(vararg p: Float, close: Boolean = false) = Path().apply {
        moveTo(p[0] * u, p[1] * u)
        for (i in 2 until p.size step 2) lineTo(p[i] * u, p[i + 1] * u)
        if (close) close()
    }
    translate(center.x, center.y) {
        when (name) {
            "shift" -> {
                val arrow = path(0f, -17f, 18f, 1f, 9f, 1f, 9f, 15f, -9f, 15f, -9f, 1f, -18f, 1f, close = true)
                if (filled) drawPath(arrow, color)
                drawPath(arrow, color, style = line)
            }
            "delete" -> {
                drawPath(path(-21f, 0f, -8f, -13f, 17f, -13f, 17f, 13f, -8f, 13f, close = true), color, style = line)
                drawPath(path(-3f, -6f, 9f, 6f), color, style = line)
                drawPath(path(9f, -6f, -3f, 6f), color, style = line)
            }
            "emoji" -> {
                drawCircle(color, 22f * u, Offset.Zero, style = line)
                drawCircle(color, 3f * u, Offset(-8f * u, -7f * u))
                drawCircle(color, 3f * u, Offset(8f * u, -7f * u))
                drawArc(color, 20f, 140f, false, Offset(-13f * u, -12f * u), Size(26f * u, 24f * u), style = line)
            }
            "mic" -> {
                drawRoundRect(color, Offset(-7.5f * u, -25f * u), Size(15f * u, 31f * u), CornerRadius(7.5f * u), line)
                drawArc(color, 0f, 180f, false, Offset(-14.5f * u, -19f * u), Size(29f * u, 33f * u), style = line)
                drawPath(path(0f, 14f, 0f, 24f), color, style = line)
                drawPath(path(-14f, 24f, 14f, 24f), color, style = line)
            }
        }
    }
}
