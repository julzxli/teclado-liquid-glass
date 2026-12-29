# Teclado Liquid Glass

Teclado para Android en español (con Ñ), con la distribución del teclado del iPhone y un tema Liquid Glass opcional.
La interfaz está en Kotlin (Compose + [Backdrop](https://github.com/Kyant0/AndroidLiquidGlass)) y la lógica en Rust.

## Instalar
1. Descarga `teclado-liquid-glass.apk` desde **Releases** (Android 8 o superior).
2. Abre la app, pulsa **Activar el teclado** y después **Elegir el teclado**.

Los ajustes permiten cambiar estilo, modo claro u oscuro, medidas, sonido, vibración y el cristal.

## Cosas que conviene saber
- El APK va firmado con una clave de depuración de cada compilación: para actualizar hay que desinstalar la versión anterior.
- No pide permiso de internet.
- El cristal refracta el fondo que dibuja el propio teclado, no la app de detrás. La refracción necesita Android 13; en Android 12 hay desenfoque y en versiones anteriores un panel translúcido simple.
- Sin autocorrector, predicción ni escritura deslizando.
- Proyecto independiente, sin relación con Apple.
