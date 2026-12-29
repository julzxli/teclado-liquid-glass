package io.github.tecladoliquido.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import io.github.tecladoliquido.Settings

@Composable
fun GlassPanel(settings: Settings, dark: Boolean, modifier: Modifier, content: @Composable () -> Unit) {
    Box(modifier.background(palette(settings, dark).panel)) { content() }
}
