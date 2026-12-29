package io.github.tecladoliquido.ui

import io.github.tecladoliquido.*

data class KeyRect(val code: Int, val x: Float, val y: Float, val w: Float, val h: Float, val special: Boolean = false)

object Metrics {
    fun keys(widthPx: Float, layer: Layer, s: Settings, rows: List<String>): List<KeyRect> = emptyList()
}
fun labelFor(c: Int, shift: Shift, s: Settings): String = ""
fun showBubble(s: Settings, password: Boolean, code: Int): Boolean = true
class Touches(private val keys: () -> List<KeyRect>, private val onKey: (Int) -> Unit) {
    fun down(id: Long, x: Float, y: Float) {}
}
