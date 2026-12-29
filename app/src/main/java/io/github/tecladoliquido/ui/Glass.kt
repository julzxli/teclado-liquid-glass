package io.github.tecladoliquido.ui

enum class GlassLevel { FULL, BLUR, FLAT }

/** Shaders (refraction) need Android 13; blur needs Android 12. */
fun glassLevel(sdk: Int): GlassLevel = when {
    sdk >= 33 -> GlassLevel.FULL
    sdk >= 31 -> GlassLevel.BLUR
    else -> GlassLevel.FLAT
}
