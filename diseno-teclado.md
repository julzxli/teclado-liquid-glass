# Teclado Liquid Glass para Android: diseño

## Qué es y para qué
Teclado del sistema para Android, en español y con Ñ, con el aspecto, la distribución y los sonidos al estilo del teclado del iPhone con iOS 27. Para uso diario, publicado en GitHub.
(Supuesto mío: es para Android y para uso personal.)

## Objetivos
- QWERTY español con Ñ, con la distribución del iPhone: mayúsculas y bloqueo de mayúsculas, borrar con repetición, `123` y `#+=`, espacio, intro, y la fila inferior con emoji y micrófono.
- Acentos al mantener pulsado (á é í ó ú ü), ¿ y ¡.
- Liquid Glass con la librería Backdrop, burbuja al pulsar, animación de entrada desde abajo, modos claro y oscuro.
- Sonidos propios parecidos a los del iPhone (tecla, borrar y teclas especiales) y vibración.
- Pantalla de ajustes con vista previa en vivo.
- Fluido al teclear.

## Fuera de la primera versión
Autocorrector, predicción, escritura deslizando y panel propio de emojis.

## Lo que no debe pasar
- Que envíe lo que se escribe: la app no pide permiso de internet.
- Que el efecto cause tirones o pierda pulsaciones.
- Que el repositorio incluya fuentes, iconos, sonidos o logotipos de Apple.

## Límites conocidos
- El cristal refracta el fondo que dibuja el propio teclado, no la app de detrás.
- El efecto completo necesita Android 13 o superior. En versiones anteriores (mínimo Android 8, decisión mía) se usa un panel translúcido simple.
- Referencia de distribución y medidas: la captura que pasaste (mayúsculas, fila inferior `123 · espacio · intro`, emoji y micrófono debajo). Manda sobre la descripción de arriba si difieren.
- **Aspecto por defecto (decidido): igual que la captura.** Mayúsculas en las teclas, panel gris, teclas blancas y especiales gris oscuro, sin tecla de emoji en la fila inferior.
- Mi propuesta para no perder el Liquid Glass pedido al principio: un tema "Liquid Glass" activable en los ajustes (pedido por ti). Los controles de cristal actúan sobre ese estilo.

## Alternativas consideradas
| Camino | A favor | En contra |
|---|---|---|
| **A. Compose + Backdrop (elegido)** | Refracción y brillo, Apache-2.0 | Efecto completo desde Android 13 |
| B. Compose + Haze | Desenfoque maduro | Se parece menos a Liquid Glass |
| C. Vistas clásicas + efecto propio | Más control | Mucho más trabajo |

**Lenguaje:** Backdrop es Compose, así que la interfaz va en Kotlin. La lógica del teclado (estado de mayúsculas, capas, acentos, distribución) va en **Rust**, conectada por JNI. Es lo que pediste en lo posible. No esperes que se note más rápido, y la compilación es algo más lenta.

**Blood:** descartado. Es muy reciente y su vía móvil encontrada (Blood Native) usa React Native, está en alfa y no encaja con Backdrop ni con un teclado del sistema.

## Partes
1. `core/` (Rust): lógica pura, con pruebas. No toca Android.
2. Servicio de teclado (Kotlin, `InputMethodService`): escribe el texto, reproduce sonido y vibración.
3. Interfaz (Compose + Backdrop): cristal real solo en el panel y la burbuja; las teclas se dibujan de forma ligera.
4. Ajustes (Compose): guarda los valores localmente.
5. GitHub Actions: compila el APK y lo publica en Releases.

## Ajustes
Transparencia, desenfoque, refracción, brillo; altura, separación y redondez de teclas; volumen, vibración, burbuja, tiempo de pulsación larga; tema; botón para restaurar valores.

## Detalles decididos por mí
- ☺ abre tu teclado de emojis (cambia de teclado) y 🎤 el dictado del sistema, si existe.
- El APK de la primera versión va firmado con una clave de depuración. Sirve para instalarlo, pero una actualización puede exigir desinstalar antes.
- Repositorio público en tu cuenta de GitHub.

## Se considera terminado cuando
El APK se descarga de GitHub, se activa en Ajustes, escribe en otras apps con todo lo anterior y las pruebas de `core/` pasan. La fluidez y el aspecto los tienes que confirmar en tu teléfono.
