package io.github.tecladoliquido.settings

import android.content.Intent
import android.os.Bundle
import android.provider.Settings as Android
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.tecladoliquido.*
import io.github.tecladoliquido.ui.KeyboardState
import io.github.tecladoliquido.ui.KeyboardView

class SettingsActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = SettingsStore(this)
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                var s by remember { mutableStateOf(store.load()) }
                var sample by remember { mutableStateOf("") }
                val update = { v: Settings -> s = v; store.save(v) }
                Surface {
                    Column(Modifier.fillMaxSize().safeDrawingPadding()) {
                        Column(
                            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Button({ startActivity(Intent(Android.ACTION_INPUT_METHOD_SETTINGS)) }) { Text("1. Activar el teclado") }
                            Button({ getSystemService(InputMethodManager::class.java).showInputMethodPicker() }) { Text("2. Elegir el teclado") }
                            OutlinedTextField(sample, { sample = it }, Modifier.fillMaxWidth(), label = { Text("Prueba aquí") })
                            Choice("Estilo", listOf("Como la captura", "Liquid Glass"), s.style.ordinal) { update(s.copy(style = Theme.entries[it])) }
                            Choice("Modo", listOf("Claro", "Oscuro", "Automático"), s.mode.ordinal) { update(s.copy(mode = Mode.entries[it])) }
                            Range("Altura", s.height, 0.8f..1.3f) { update(s.copy(height = it)) }
                            Range("Separación", s.spacing, 0.5f..1.5f) { update(s.copy(spacing = it)) }
                            Range("Redondez", s.radius, 0f..24f) { update(s.copy(radius = it)) }
                            Range("Volumen", s.volume, 0f..1f) { update(s.copy(volume = it)) }
                            Range("Pulsación larga (ms)", s.longPressMs.toFloat(), 200f..600f) { update(s.copy(longPressMs = it.toInt())) }
                            Toggle("Vibración", s.vibration) { update(s.copy(vibration = it)) }
                            Toggle("Burbuja al pulsar", s.bubble) { update(s.copy(bubble = it)) }
                            Toggle("Mayúsculas fijas en las teclas", s.fixedCaps) { update(s.copy(fixedCaps = it)) }
                            Text("Cristal (solo Liquid Glass)", style = MaterialTheme.typography.titleMedium)
                            Range("Transparencia", s.transparency, 0f..1f) { update(s.copy(transparency = it)) }
                            Range("Desenfoque", s.blur, 0f..30f) { update(s.copy(blur = it)) }
                            Range("Refracción", s.refraction, 0f..40f) { update(s.copy(refraction = it)) }
                            Range("Brillo", s.shine, 0f..1f) { update(s.copy(shine = it)) }
                            OutlinedButton({ store.reset(); s = store.load() }) { Text("Restaurar valores") }
                        }
                        KeyboardView(KeyboardState(shift = Shift.OFF), s, onKey = {})
                    }
                }
            }
        }
    }
}

@Composable
private fun Range(name: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column {
        Text("$name: ${"%.2f".format(value).removeSuffix(".00")}")
        Slider(value, onChange, valueRange = range)
    }
}

@Composable
private fun Toggle(name: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(name, Modifier.weight(1f))
        Switch(value, onChange)
    }
}

@Composable
private fun Choice(name: String, options: List<String>, selected: Int, onPick: (Int) -> Unit) {
    Column {
        Text(name)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEachIndexed { i, label -> FilterChip(i == selected, { onPick(i) }, { Text(label) }) }
        }
    }
}
