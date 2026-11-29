# Visiones BancoAcred

APK Android nativa (Java, sin librerías externas) para registrar trabajadores y generar acreditaciones bancarias en DBF, XML, CSV, PDF, ZIP y SQLite.

## Descargas

- **Releases**: https://github.com/kakycu/apkBancoAcred/releases — APK firme lista para instalar.
- **Artifacts de CI**: entra en la pestaña **Actions**, abre el workflow del commit y descarga `Visiones-BancoAcred-v...-b...`.

Cada `push` dispara `.github/workflows/build.yml`: compila, firma, verifica y deja el APK descargable. Los `push` a `main` además publican un Release con tag `v1.0.3-b<n>`.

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

## Estructura

- `app/src/main/java/com/visiones/apknom/` — código Java (UI, SQLite, exportadores, temas).
- `app/src/main/res/` — recursos, iconos y fuentes FontAwesome locales.
- `app/src/main/AndroidManifest.xml` — activities, provider y versión.
- `images/` — arte original del icono y del logo.
- `build.ps1` — compilación manual sin Gradle.
- `ejemplo_*.csv` — archivos de importación de ejemplo.

## Versión

La versión se toma del APK (`versionName` / `versionCode`). En CI el `versionCode` crece con el número de ejecución y el `versionName` se mantiene en `1.0.3`.
