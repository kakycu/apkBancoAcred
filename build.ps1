param(
    [string]$VersionCode = $env:VERSION_CODE,
    [string]$VersionName = $env:VERSION_NAME
)

$ErrorActionPreference = "Continue"
# Windows PowerShell 5.1 usa cp1252 y rompe las tildes al mostrar mensajes.
[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)
$OutputEncoding = [Console]::OutputEncoding

$root = Split-Path -Parent $MyInvocation.MyCommand.Path

if ([string]::IsNullOrWhiteSpace($VersionCode)) {
    $archivoCodigo = Join-Path $root "version_code.txt"
    if (Test-Path $archivoCodigo) { $VersionCode = (Get-Content $archivoCodigo -Raw).Trim() }
}
if ([string]::IsNullOrWhiteSpace($VersionCode)) { $VersionCode = "3" }
if ([string]::IsNullOrWhiteSpace($VersionName)) {
    $archivoVersion = Join-Path $root "version.txt"
    if (Test-Path $archivoVersion) { $VersionName = (Get-Content $archivoVersion -Raw).Trim() }
}
if ([string]::IsNullOrWhiteSpace($VersionName)) { $VersionName = "1.0.5-b2" }
$sdk = $env:ANDROID_HOME
if ([string]::IsNullOrWhiteSpace($sdk)) { $sdk = $env:ANDROID_SDK_ROOT }
if ([string]::IsNullOrWhiteSpace($sdk)) { $sdk = Join-Path $env:LOCALAPPDATA "Android\Sdk" }
$bt = Join-Path $sdk "build-tools\35.0.0"
$androidJar = Join-Path $sdk "platforms\android-35\android.jar"

$aapt2 = Join-Path $bt "aapt2.exe"
$d8 = Join-Path $bt "d8.bat"
$zipalign = Join-Path $bt "zipalign.exe"
$apksigner = Join-Path $bt "apksigner.bat"

$jdkBin = Split-Path -Parent (Get-Command javac).Source
$jarTool = Join-Path $jdkBin "jar.exe"
$keytool = Join-Path $jdkBin "keytool.exe"

$build = Join-Path $root "build"
$classes = Join-Path $build "classes"
$dex = Join-Path $build "dex"
$gen = Join-Path $build "gen"
$srcJava = Join-Path $root "app\src\main\java"
$srcRes = Join-Path $root "app\src\main\res"
$manifest = Join-Path $root "app\src\main\AndroidManifest.xml"
$outputDir = Join-Path $root "app"
$outputApk = Join-Path $outputDir "visiones-apknom.apk"

# Logo institucional, icono del escritorio y arte del splash.
$escritorio = [Environment]::GetFolderPath("Desktop")
$logoOrigen = Join-Path $root "images\visioneslogo.png"
$iconoOrigen = Join-Path $escritorio "IconoAPK.png"
$splashOrigen = Join-Path $escritorio "Splash.png"
if (Test-Path $logoOrigen) {
    New-Item -ItemType Directory -Force -Path (Join-Path $srcRes "drawable"), (Join-Path $srcRes "mipmap-xxhdpi") | Out-Null
    Copy-Item $logoOrigen (Join-Path $srcRes "drawable\visioneslogo.png") -Force
}
if (Test-Path $splashOrigen) {
    New-Item -ItemType Directory -Force -Path (Join-Path $srcRes "drawable") | Out-Null
    Copy-Item $splashOrigen (Join-Path $srcRes "drawable\splash.png") -Force
}
if (-not (Test-Path $iconoOrigen)) { $iconoOrigen = Join-Path $root "images\app_icon.png" }
if (Test-Path $iconoOrigen) {
    New-Item -ItemType Directory -Force -Path (Join-Path $srcRes "drawable"), (Join-Path $root "images") | Out-Null
    # La portada usa el arte original completo (sin recortar) para que se vea entero al agrandarlo.
    Copy-Item $iconoOrigen (Join-Path $srcRes "drawable\portada_icono.png") -Force
    # Icono adaptativo: capas de 108dp, foreground de 72dp de ancho con la
    # altura de la opción de 66dp (texto completo) y legacy de 48dp.
    $pyIcono = @'
import os, sys
from PIL import Image, ImageChops, ImageDraw

src, salida = sys.argv[1], sys.argv[2]
# Blanco casi transparente: el launcher no respeta alpha real y pintaba negro.
FONDO_ICONO = (255, 255, 255, 240)
densidades = [("mdpi", 1), ("hdpi", 1.5), ("xhdpi", 2), ("xxhdpi", 3), ("xxxhdpi", 4)]

def recortar(im):
    alpha = im.getchannel("A").point(lambda v: 255 if v > 8 else 0)
    caja = alpha.getbbox()
    return im.crop(caja) if caja else im

def sin_blanco(im):
    r, g, b, a = im.split()
    menor = ImageChops.darker(r, ImageChops.darker(g, b))
    escala = menor.point(lambda v: 0 if v >= 248 else (255 if v <= 235 else int((248 - v) * 255 / 13)))
    return Image.merge("RGBA", (r, g, b, ImageChops.multiply(a, escala)))

def ajustar(im, caja):
    copia = im.copy()
    copia.thumbnail((caja, caja), Image.LANCZOS)
    return copia

def ajustarIcono(im, ancho, alto):
    # Mantiene la altura de la primera opción de icono_preview2.png (todo el
    # texto visible) y ensancha el arte para igualar el footprint de los iconos
    # del sistema en la celda del cajón.
    return im.resize((ancho, alto), Image.LANCZOS)

original = recortar(Image.open(src).convert("RGBA"))
arte = recortar(sin_blanco(original))

for nombre, escala in densidades:
    carpeta = os.path.join(salida, "mipmap-" + nombre)
    os.makedirs(carpeta, exist_ok=True)

    tamLegacy = int(round(48 * escala))
    legacy = Image.new("RGBA", (tamLegacy, tamLegacy), FONDO_ICONO)
    pieza = ajustar(original, tamLegacy)
    legacy.paste(pieza, ((tamLegacy - pieza.width) // 2, (tamLegacy - pieza.height) // 2), pieza)
    legacy.save(os.path.join(carpeta, "ic_launcher.png"))

    redonda = legacy.copy()
    mascara = Image.new("L", (tamLegacy, tamLegacy), 0)
    ImageDraw.Draw(mascara).ellipse((0, 0, tamLegacy - 1, tamLegacy - 1), fill=255)
    redonda.putalpha(ImageChops.multiply(redonda.getchannel("A"), mascara))
    redonda.save(os.path.join(carpeta, "ic_launcher_round.png"))

    tamCapa = int(round(108 * escala))
    Image.new("RGBA", (tamCapa, tamCapa), FONDO_ICONO).save(
        os.path.join(carpeta, "ic_launcher_background.png"))

    primero = Image.new("RGBA", (tamCapa, tamCapa), (0, 0, 0, 0))
    # Altura de la primera opción (66dp de ancho con proporción original): ahí se
    # lee completo el texto final del gráfico. El ancho sube a 72dp para que en el
    # cajón ocupe lo mismo que Gallery o Settings, sin desbordar la celda.
    anchoPieza = int(round(72 * escala))
    altoPieza = int(round(66 * escala * arte.height / arte.width))
    pieza = ajustarIcono(arte, anchoPieza, altoPieza)
    primero.paste(pieza, ((tamCapa - pieza.width) // 2, (tamCapa - pieza.height) // 2), pieza)
    primero.save(os.path.join(carpeta, "ic_launcher_foreground.png"))

xml = '''<?xml version="1.0" encoding="utf-8"?>
<adaptive-icon xmlns:android="http://schemas.android.com/apk/res/android">
    <background android:drawable="@mipmap/ic_launcher_background" />
    <foreground android:drawable="@mipmap/ic_launcher_foreground" />
</adaptive-icon>
'''
carpeta26 = os.path.join(salida, "mipmap-anydpi-v26")
os.makedirs(carpeta26, exist_ok=True)
for nombre in ("ic_launcher.xml", "ic_launcher_round.xml"):
    with open(os.path.join(carpeta26, nombre), "w", encoding="utf-8") as archivo:
        archivo.write(xml)
'@
    $pyIcono | & python - $iconoOrigen $srcRes
    if ($LASTEXITCODE -ne 0) { throw "Generación de iconos falló (código $LASTEXITCODE)" }
}

function Check-Last($paso) {
    if ($LASTEXITCODE -ne 0) { throw "$paso falló (código $LASTEXITCODE)" }
}

if (-not (Test-Path $androidJar)) { throw "No se encontró android.jar en $androidJar" }
if (-not (Test-Path $aapt2)) { throw "No se encontró aapt2 en $aapt2" }

if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path $classes, $dex, $gen, $outputDir | Out-Null

Write-Host "1/8 Compilando recursos..."
& $aapt2 compile --dir $srcRes -o (Join-Path $build "res.zip")
Check-Last "aapt2 compile"

Write-Host "2/8 Compilando Java..."
$fuentes = Get-ChildItem -Recurse -Filter *.java -Path $srcJava | ForEach-Object { $_.FullName }
& javac -encoding UTF-8 -source 11 -target 11 -classpath $androidJar -d $classes $fuentes
Check-Last "javac"

Write-Host "3/8 Empaquetando clases..."
& $jarTool cf (Join-Path $build "classes.jar") -C $classes .
Check-Last "jar"

Write-Host "4/8 Convirtiendo a DEX..."
& $d8 --lib $androidJar --min-api 24 --output $dex (Join-Path $build "classes.jar")
Check-Last "d8"

Write-Host "5/8 Enlazando manifiesto y recursos..."
& $aapt2 link -o (Join-Path $build "base.apk") -I $androidJar --manifest $manifest `
    -R (Join-Path $build "res.zip") --auto-add-overlay --java $gen `
    --min-sdk-version 24 --target-sdk-version 35 --version-code $VersionCode --version-name $VersionName
Check-Last "aapt2 link"

Write-Host "6/8 Insertando classes.dex..."
Copy-Item (Join-Path $build "base.apk") (Join-Path $build "unsigned.apk") -Force
$py = @'
import sys, zipfile
apk, dex = sys.argv[1], sys.argv[2]
with zipfile.ZipFile(apk, 'a', zipfile.ZIP_DEFLATED) as z:
    z.write(dex, 'classes.dex')
'@
$py | & python - (Join-Path $build "unsigned.apk") (Join-Path $dex "classes.dex")
Check-Last "python zip"

Write-Host "7/8 Alineando y firmando..."
& $zipalign -f -p 4 (Join-Path $build "unsigned.apk") (Join-Path $build "aligned.apk")
Check-Last "zipalign"

$keystore = Join-Path $outputDir "debug.keystore"
if (-not (Test-Path $keystore)) {
    & $keytool -genkeypair -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 `
        -keystore $keystore -storepass android -keypass android `
        -dname "CN=Android Debug, O=Android, C=US" 2>$null
    Check-Last "keytool"
}

& $apksigner sign --ks $keystore --ks-pass pass:android --key-pass pass:android `
    --v1-signing-enabled true --v2-signing-enabled true --v3-signing-enabled true `
    --out $outputApk (Join-Path $build "aligned.apk")
Check-Last "apksigner"

Write-Host "8/8 Verificando..."
& $apksigner verify --verbose $outputApk
Check-Last "apksigner verify"

Write-Host ""
Write-Host "APK listo: $outputApk"
