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

object Core {
    fun decode(raw: String): Result = Result(Action.None, Layer.LETTERS, Shift.OFF)
}
