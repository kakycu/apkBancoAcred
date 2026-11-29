# Visiones BancoAcred

APK Android nativa (Java, sin librerías externas) para registrar trabajadores y generar acreditaciones bancarias en DBF, XML, CSV, PDF, ZIP y SQLite.

## Descargas

- **Releases**: https://github.com/kakycu/apkBancoAcred/releases — APK firme lista para instalar.
- **Artifacts de CI**: entra en la pestaña **Actions**, abre el workflow del commit y descarga `Visiones-BancoAcred-v...-b...`.

Cada `push` dispara `.github/workflows/build.yml`: compila, firma, verifica y deja el APK descargable. Los `push` a `main` publican el Release con el tag que indica `version.txt` (por ejemplo `v1.0.4-b1`). La etiqueta que ve el usuario sale de `version.txt`; el `versionCode` crece con cada ejecución para permitir actualizar sin desinstalar.

## Tildes en Windows

Windows PowerShell 5.1 usa la code page del sistema y puede romper las tildes al mostrar texto o al canalizarlo. En PowerShell 7 (`pwsh`) no pasa. Si usas `powershell.exe`, carga primero:

```powershell
. .\tools\utf8.ps1
```

Los archivos `release_notes.md`, `CHANGELOG.md` y los mensajes de commit son UTF-8; para leerlos en 5.1 usa `[System.IO.File]::ReadAllText($ruta, [System.Text.Encoding]::UTF8)` en lugar de `Get-Content` sin codificación.

## Compilar en local (Windows)

Requiere JDK 11, Python con Pillow y Android SDK con `platforms;android-35` y `build-tools;35.0.0`.

```powershell
powershell -NoProfile -ExecutionPolicy Bypass -File build.ps1
```

O con versión explícita:

```powershell
$env:VERSION_CODE = "3"
$env:VERSION_NAME = "1.0.3"
powershell -NoProfile -ExecutionPolicy Bypass -File build.ps1
```

Salida: `app/visiones-apknom.apk`, firmada con `app/debug.keystore` (alias `androiddebugkey`). No regenerar el keystore: eso cambiaría la firma.

## Descripciones de cada compilación

- `release_notes.md`: texto que ven los usuarios en el Release (qué incluye la app y cómo instalarla). Edítalo antes de hacer `push`.
- `CHANGELOG.md`: historial de versiones en lenguaje claro.
- El workflow genera el título `BancoAcred v<versión> — compilación <n>` y añade los datos técnicos (firma, `versionCode`, SDK) en una sección plegable del Release.
- El nombre de cada ejecución en Actions es `BancoAcred · compilación <n> (rama)`.

## Estructura

- `app/src/main/java/com/visiones/apknom/` — código Java (UI, SQLite, exportadores, temas).
- `app/src/main/res/` — recursos, iconos y fuentes FontAwesome locales.
- `app/src/main/AndroidManifest.xml` — activities, provider y versión.
- `images/` — arte original del icono y del logo.
- `build.ps1` — compilación manual sin Gradle.
- `ejemplo_*.csv` — archivos de importación de ejemplo.

## Versión

La versión visible sale de `version.txt` (`1.0.4-b1`). El `versionCode` se toma de `version_code.txt` en compilaciones locales y del número de ejecución en CI; solo sirve para que Android permita actualizar. La app compara primero el número de versión y, si es igual, el número `b`.
