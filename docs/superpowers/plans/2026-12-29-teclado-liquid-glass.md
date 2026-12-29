# Teclado Liquid Glass: plan de construcción

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Teclado Android en español con el aspecto de la captura de referencia, un tema Liquid Glass y ajustes, publicado en GitHub con su APK.

**Architecture:** Rust (`core/`) guarda el estado y decide qué hace cada tecla. Kotlin ofrece el `InputMethodService`, dibuja con Compose y aplica la decisión. GitHub Actions prueba, compila y publica.

**Tech Stack:** Rust + `jni` 0.21 + cargo-ndk; Kotlin 2.4.21; Gradle 9.9.4; AGP 9.5.3; Compose BOM 2026.12.00; `io.github.kyant0:backdrop:2.0.2`.

**Spec:** `diseno-teclado.md`

## Global Constraints
- `minSdk 26`; `compileSdk` 37.2 (lo exige Backdrop 2.0.2); `applicationId "io.github.tecladoliquido"`.
- Sin permiso `INTERNET`. Sin fuentes, iconos, sonidos ni logotipos de Apple. La captura de referencia no se sube al repositorio.
- Textos de la interfaz en español.
- En este equipo no hay Rust, Gradle ni Android SDK: **las pruebas y la compilación se ejecutan en GitHub Actions**. "Run" significa hacer push y mirar `gh run watch`.

## Review Focus
1. Campo de contraseña: no se muestra la burbuja de la tecla (tarea 4).
2. Borrar un emoji compuesto o con texto seleccionado elimina el carácter entero o la selección (tarea 3).
3. Dos dedos solapados al teclear rápido: salen las dos letras en el orden en que se pulsaron (tarea 4).
4. Campo de número, correo o URL y acción de intro (buscar, enviar): se respeta el `EditorInfo` (tarea 3).
5. Giro de pantalla o ajuste guardado fuera de rango: el teclado sigue usable (tarea 6).

---

### Task 1: Núcleo en Rust y repositorio

**Files:** Create `core/Cargo.toml`, `core/src/lib.rs`, `core/src/layout.rs`, `.gitignore`, `.github/workflows/build.yml`

**Interfaces (Produces):**
```rust
pub enum Layer { Letters, Numbers, Symbols }
pub enum Shift { Off, Once, Lock }
pub enum Key { Char(char), Shift, Backspace, Space, Enter, ToNumbers, ToSymbols, ToLetters }
pub enum Action { Insert(String), Delete, Enter, None }
pub struct State { pub layer: Layer, pub shift: Shift }
impl State { pub fn press(&mut self, key: Key, now_ms: u64) -> Action; pub fn auto_cap(&mut self, before: &str); }
pub fn rows(layer: Layer) -> [&'static str; 3];
pub fn accents(c: char) -> &'static str;
```
Filas: letras `qwertyuiop` / `asdfghjklñ` / `zxcvbnm`; números `1234567890` / `-/:;()$&@"` / `.,?!'`; símbolos `[]{}#%^*+=` / `_\|~<>€£¥•` / `.,?!'`.

- [ ] **Step 1: Pruebas** en `lib.rs`:
```rust
#[test] fn enie_junto_a_la_l() { assert!(rows(Layer::Letters)[1].ends_with("lñ")); }
#[test] fn shift_una_vez() { let mut s = State::default(); s.press(Key::Shift, 0);
  assert_eq!(s.press(Key::Char('ñ'), 1), Action::Insert("Ñ".into())); assert_eq!(s.shift, Shift::Off); }
#[test] fn doble_toque_bloquea() { let mut s = State::default(); s.press(Key::Shift, 0); s.press(Key::Shift, 200); assert_eq!(s.shift, Shift::Lock); }
#[test] fn mayuscula_tras_punto() { let mut s = State::default(); s.auto_cap("Hola. "); assert_eq!(s.shift, Shift::Once); }
#[test] fn acentos() { assert_eq!(accents('u'), "úü"); assert_eq!(accents('?'), "¿"); assert_eq!(accents('!'), "¡"); }
```
- [ ] **Step 2:** Crear el repositorio público `teclado-liquid-glass` con `gh repo create`, workflow que ejecute `cargo test --manifest-path core/Cargo.toml`; push. Expected: FAIL.
- [ ] **Step 3:** Implementar. Doble toque: menos de 300 ms. `auto_cap`: texto vacío, o termina en `. `, `? `, `! ` o salto de línea; no toca `Lock`.
- [ ] **Step 4:** Push. Expected: PASS. **Commit:** `add keyboard core`.

### Task 2: Puente JNI y primer APK

**Files:** Create `core/src/jni.rs`, `settings.gradle.kts`, `build.gradle.kts`, `app/build.gradle.kts`, `app/src/main/AndroidManifest.xml`, `app/src/main/res/xml/method.xml`, `app/src/main/java/io/github/tecladoliquido/{Core.kt,KeyboardService.kt}`; Test `app/src/test/java/io/github/tecladoliquido/CoreTest.kt`

**Interfaces (Produces):** `data class Result(val action: Action, val layer: Layer, val shift: Shift)`; `Core.press(key: Int, nowMs: Long): Result`; `Core.autoCap(before: String): Shift`; `Core.decode(raw: String): Result`. El JNI devuelve `"<acción>|<capa>|<shift>|<texto>"`, con acción `I`, `D`, `E` o `N`; el texto va al final porque puede contener `|`. Códigos negativos para teclas especiales, en el orden del enum.

- [ ] **Step 1: Prueba:** `assertEquals(Result(Action.Insert("|"), Layer.SYMBOLS, Shift.OFF), Core.decode("I|2|0||"))`.
- [ ] **Step 2:** Ampliar el workflow: targets `arm64-v8a`, `armeabi-v7a`, `x86_64` con cargo-ndk, `gradle testDebugUnitTest assembleRelease` (release firmado con la clave de depuración), subir el APK como artefacto. Expected: FAIL.
- [ ] **Step 3:** Implementar puente, proyecto y servicio vacío declarado como método de entrada `es_ES`.
- [ ] **Step 4:** Push. Expected: PASS y APK descargable. **Commit.**

### Task 3: Escribir de verdad

**Files:** Create `InputController.kt`; Modify `KeyboardService.kt`; Test `InputControllerTest.kt`

**Interfaces (Produces):** `class InputController(ic: () -> InputConnection?, info: () -> EditorInfo?)` con `apply(action: Action)`, `isPassword(): Boolean`, `startLayer(): Layer`, `enterLabel(): String`.

- [ ] **Step 1: Pruebas** (conexión falsa): `borrar_con_seleccion_elimina_seleccion`, `borrar_emoji_elimina_un_grafema` ("👨‍👩‍👧" queda vacío), `numero_abre_capa_numeros`, `intro_en_busqueda_ejecuta_accion_search`, `contrasena_detectada`. Etiquetas: `intro`, `buscar`, `enviar`, `ir`.
- [ ] **Step 2:** Run. Expected: FAIL. **Step 3:** Implementar (grafemas con `BreakIterator` de `android.icu`; Robolectric para las pruebas). **Step 4:** Expected: PASS. **Commit.**

### Task 4: Aspecto de la captura

**Files:** Create `ui/Metrics.kt`, `ui/Theme.kt`, `ui/KeyboardView.kt`, `ui/Key.kt`, `ui/Icons.kt`; Modify `KeyboardService.kt`; Test `MetricsTest.kt`, `KeyboardViewTest.kt`

**Interfaces (Produces):** `Metrics.keys(widthPx: Float, layer: Layer, s: Settings): List<KeyRect>`; `KeyboardView(state, settings, theme, onKey)`; `data class Settings` con los valores por defecto; `enum class Theme { CLASSIC, GLASS }`.

Medidas sobre un ancho de 742: margen 7; letra 64×83, paso 73.7; filas en y = 65, 167.6, 270, 373; Shift y Borrar 81; `123` 177, espacio 359, intro 174; emoji y micrófono centrados en y = 527; alto total 602. Colores claros: panel `#D1D3D9`, tecla `#FFFFFF`, especial `#ABB0BA`, sombra `#898A8D`. Modo oscuro: panel `#2B2B2D`, tecla `#6B6B6E`, especial `#464649`.

- [ ] **Step 1: Pruebas:** `anchos_de_la_captura` (con 742: q = 64, shift = 81, espacio = 359, ninguna tecla se sale); `mayusculas_en_las_teclas_por_defecto`; `sin_burbuja_en_contrasena`; `dos_dedos_salen_en_orden`.
- [ ] **Step 2:** FAIL. **Step 3:** Implementar: un puntero por tecla, escribe al pulsar; burbuja; acentos a los 350 ms; borrar repite cada 60 ms tras 400 ms; entrada deslizando desde abajo; iconos vectoriales propios; ☺ llama a `switchToNextInputMethod(false)`; 🎤 cambia al método de voz y se oculta si no existe.
- [ ] **Step 4:** PASS. **Commit.**

### Task 5: Sonido y vibración

**Files:** Create `Feedback.kt`, `tools/gen_sounds.py`, `app/src/main/res/raw/{key,delete,modifier}.wav`; Test `FeedbackTest.kt`

**Interfaces (Produces):** `Feedback.play(kind: Sound, settings: Settings)`; `Sound { KEY, DELETE, MODIFIER }`.

- [ ] **Step 1: Prueba** `volumen_cero_no_reproduce` y `cada_tecla_su_sonido`. **Step 2:** FAIL.
- [ ] **Step 3:** `gen_sounds.py` sintetiza clics de menos de 30 ms (síntesis propia); `SoundPool`; vibración con `performHapticFeedback`. Respeta el modo silencio.
- [ ] **Step 4:** PASS. **Commit.**

### Task 6: Ajustes

**Files:** Create `settings/SettingsStore.kt`, `settings/SettingsActivity.kt`; Test `SettingsStoreTest.kt`

**Interfaces (Produces):** `SettingsStore(context).load(): Settings`, `.save(s)`, `.reset()`.

Rangos (defecto): altura 0.8–1.3 (1); separación 0.5–1.5 (1); redondez 0–24 dp (5); volumen 0–1 (0.5); pulsación larga 200–600 ms (350); transparencia 0–1 (0.35); desenfoque 0–30 dp (8); refracción 0–40 dp (16); brillo 0–1 (0.5). Interruptores: vibración, burbuja, mayúsculas fijas (activo). Listas: estilo (Como la captura, Liquid Glass), modo (claro, oscuro, automático).

- [ ] **Step 1: Pruebas** `guarda_y_recupera`, `valor_fuera_de_rango_se_limita` (altura 9 → 1.3), `restaurar_vuelve_a_defecto`. **Step 2:** FAIL.
- [ ] **Step 3:** `SharedPreferences`; pantalla con vista previa en vivo y botones para activar y elegir el teclado. **Step 4:** PASS. **Commit.**

### Task 7: Tema Liquid Glass

**Files:** Create `ui/Glass.kt`; Modify `ui/KeyboardView.kt`; Test `GlassTest.kt`

**Interfaces (Produces):** `glassLevel(sdk: Int): GlassLevel` con `FULL` (33+), `BLUR` (31–32), `FLAT` (menor).

- [ ] **Step 1: Prueba** `nivel_por_version`: 33 → FULL, 31 → BLUR, 26 → FLAT. **Step 2:** FAIL.
- [ ] **Step 3:** Backdrop solo en panel y burbuja, sobre un fondo de color propio; teclas translúcidas, minúsculas, radio 9 dp. Consultar la API de 2.0.2 en el repositorio de la librería antes de escribirlo.
- [ ] **Step 4:** PASS. **Commit.**

### Task 8: Publicación

**Files:** Create `README.md`, `LICENSE` (MIT); Modify `.github/workflows/build.yml`

- [ ] **Step 1:** README: instalación, activación, aviso de clave de depuración (desinstalar para actualizar), límites del cristal.
- [ ] **Step 2:** Una etiqueta `v*` publica el APK en Releases. Etiquetar `v0.1.0`.
- [ ] **Step 3:** Verificar con `gh release view v0.1.0`: hay un `.apk`; el manifiesto no contiene `INTERNET`. **Commit.**
- [ ] **Step 4:** Pedir al usuario que lo pruebe en su teléfono: aspecto, fluidez, sonidos.
