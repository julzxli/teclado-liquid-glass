package io.github.tecladoliquido

enum class Layer { LETTERS, NUMBERS, SYMBOLS }
enum class Shift { OFF, ONCE, LOCK }
sealed interface Action {
    data class Insert(val text: String) : Action
    data object Delete : Action
    data object Enter : Action
    data object None : Action
}
data class Result(val action: Action, val layer: Layer, val shift: Shift)

/** Bridge to the Rust core. The library loads on first native call, so decode() works in unit tests. */
object Core {
    private val lib by lazy { System.loadLibrary("keyboard_core") }

    private external fun nativePress(code: Int, now: Long): String
    private external fun nativeAutoCap(before: String): String
    private external fun nativeReset(layer: Int)
    private external fun nativeRows(layer: Int): String
    private external fun nativeAccents(code: Int): String

    fun press(code: Int, now: Long): Result { lib; return decode(nativePress(code, now)) }
    fun autoCap(before: String): Shift { lib; return decode(nativeAutoCap(before)).shift }
    fun reset(layer: Layer) { lib; nativeReset(layer.ordinal) }
    fun rows(layer: Layer): List<String> { lib; return nativeRows(layer.ordinal).split("\n") }
    fun accents(code: Int): String { lib; return nativeAccents(code) }

    fun decode(raw: String): Result {
        val (kind, layer, shift, text) = raw.split("|", limit = 4)
        val action = when (kind) {
            "I" -> Action.Insert(text)
            "D" -> Action.Delete
            "E" -> Action.Enter
            else -> Action.None
        }
        return Result(action, Layer.entries[layer.toInt()], Shift.entries[shift.toInt()])
    }
}
