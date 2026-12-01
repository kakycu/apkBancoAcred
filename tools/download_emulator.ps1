# Descarga paralela y reanudable del emulador de Android.
#
# Lanza las 10 partes a la vez (como un gestor de descargas): cada parte va en
# su propio hilo y su propio archivo, con reintentos y continuacion desde el
# byte exacto donde se quedo si algo falla.
#
# Uso normal:
#   powershell -NoProfile -ExecutionPolicy Bypass -File .\tools\download_emulator.ps1
#
# Opciones:
#   -Partes 10                 numero de pedazos simultaneos (por defecto 10)
#   -Forzar                    borra lo descargado y empieza de cero
#   -Descomprimir              extrae el ZIP al terminar
#   -Carpeta <ruta>            carpeta de extraccion (por defecto emulator-37)
#   -Url <url> -Destino <zip> -Sha1 <hash>
#
# Si se corta la conexion, se puede volver a ejecutar el mismo comando: cada
# parte continua desde donde se quedo (archivos parteN.bin en la carpeta
# .partes).

[CmdletBinding()]
param(
    [string]$Url = 'https://dl.google.com/android/repository/emulator-windows_x64-16970787.zip',
    [string]$Destino = (Join-Path $env:TEMP 'opencode\emulator-37.3.10.zip'),
    [int]$Partes = 10,
    [string]$Sha1 = '7599293267e61ce67423f87848ff8219da09258b',
    [switch]$Forzar,
    [switch]$Descomprimir,
    [string]$Carpeta = ''
)

$ErrorActionPreference = 'Stop'

function Get-TamanoTotal {
    param([string]$direccion)
    $req = [Net.HttpWebRequest]::Create($direccion)
    $req.Method = 'HEAD'
    $req.UserAgent = 'Mozilla/5.0'
    $req.Timeout = 60000
    $resp = $req.GetResponse()
    try { return [int64]$resp.ContentLength } finally { $resp.Close() }
}

function Unir-Partes {
    param([string]$patron, [int]$cantidad, [string]$salida)
    $flujo = [IO.File]::Open($salida, [IO.FileMode]::Create, [IO.FileAccess]::Write)
    $buffer = New-Object byte[] 1048576
    try {
        for ($i = 0; $i -lt $cantidad; $i++) {
            $ruta = "$patron$i.bin"
            $entrada = [IO.File]::OpenRead($ruta)
            try {
                while (($leidos = $entrada.Read($buffer, 0, $buffer.Length)) -gt 0) {
                    $flujo.Write($buffer, 0, $leidos)
                }
            } finally { $entrada.Close() }
            Write-Host ("  unida la parte {0}/{1}" -f ($i + 1), $cantidad)
        }
    } finally { $flujo.Close() }
}

$codigoDescarga = @'
using System;
using System.Collections.Generic;
using System.IO;
using System.Net;
using System.Threading;

public class DescargaParalela
{
    private static readonly object Candado = new object();

    public static void Descargar(string url, string carpeta, long total, int partes, int intentos)
    {
        long tam = (long)Math.Ceiling((double)total / partes);
        List<Thread> hilos = new List<Thread>();
        List<string> errores = new List<string>();

        for (int i = 0; i < partes; i++)
        {
            int indice = i;
            Thread hilo = new Thread(delegate()
            {
                long desde = indice * tam;
                long hasta = Math.Min(desde + tam - 1, total - 1);
                if (desde > hasta)
                {
                    return;
                }
                long esperado = hasta - desde + 1;
                string archivo = Path.Combine(carpeta, "parte" + indice + ".bin");

                for (int intento = 1; intento <= intentos; intento++)
                {
                    try
                    {
                        long tiene = File.Exists(archivo) ? new FileInfo(archivo).Length : 0;
                        if (tiene == esperado)
                        {
                            Aviso(indice, partes, 100, esperado, esperado);
                            return;
                        }
                        if (tiene > esperado)
                        {
                            File.Delete(archivo);
                            tiene = 0;
                        }

                        HttpWebRequest req = (HttpWebRequest)WebRequest.Create(url);
                        req.UserAgent = "Mozilla/5.0";
                        req.Timeout = 60000;
                        req.ReadWriteTimeout = 180000;
                        req.AddRange(desde + tiene, hasta);

                        using (HttpWebResponse resp = (HttpWebResponse)req.GetResponse())
                        {
                            if ((int)resp.StatusCode != 206)
                            {
                                throw new Exception("el servidor no acepto el rango (HTTP " + (int)resp.StatusCode + ")");
                            }
                            using (Stream entrada = resp.GetResponseStream())
                            using (FileStream salida = new FileStream(archivo, FileMode.Append, FileAccess.Write))
                            {
                                byte[] buffer = new byte[1048576];
                                long acumulado = tiene;
                                int bloque = (int)(acumulado * 100 / esperado) / 10;
                                int leidos;
                                while ((leidos = entrada.Read(buffer, 0, buffer.Length)) > 0)
                                {
                                    salida.Write(buffer, 0, leidos);
                                    acumulado += leidos;
                                    int actual = (int)(acumulado * 100 / esperado) / 10;
                                    if (actual > bloque)
                                    {
                                        bloque = actual;
                                        Aviso(indice, partes, bloque * 10, acumulado, esperado);
                                    }
                                }
                            }
                        }

                        if (new FileInfo(archivo).Length == esperado)
                        {
                            Aviso(indice, partes, 100, esperado, esperado);
                            return;
                        }
                        throw new Exception("la parte quedo incompleta");
                    }
                    catch (Exception e)
                    {
                        lock (Candado)
                        {
                            Console.WriteLine("  parte " + (indice + 1) + " fallo (intento " + intento + "/" + intentos + "): " + e.Message);
                        }
                        if (intento < intentos)
                        {
                            Thread.Sleep(Math.Min(30000, 2000 * intento));
                        }
                    }
                }
                lock (Candado)
                {
                    errores.Add("parte " + (indice + 1));
                }
            });
            hilo.IsBackground = true;
            hilo.Start();
            hilos.Add(hilo);
        }

        foreach (Thread h in hilos)
        {
            h.Join();
        }
        if (errores.Count > 0)
        {
            throw new Exception("No se completaron: " + string.Join(", ", errores.ToArray()));
        }
    }

    private static void Aviso(int indice, int partes, int pct, long tiene, long esperado)
    {
        if (pct < 100 && pct % 10 != 0)
        {
            return;
        }
        lock (Candado)
        {
            Console.WriteLine("  parte " + (indice + 1) + "/" + partes + ": " +
                pct.ToString().PadLeft(3) + "%  " +
                (tiene / 1048576.0).ToString("N1") + " / " +
                (esperado / 1048576.0).ToString("N1") + " MB");
        }
    }
}
'@

if (-not ('DescargaParalela' -as [type])) {
    Add-Type -TypeDefinition $codigoDescarga -Language CSharp
}

$carpetaPartes = "$Destino.partes"
$marcaCompleto = "$Destino.completo"

if ($Forzar) {
    if (Test-Path $carpetaPartes) { Remove-Item $carpetaPartes -Recurse -Force }
    foreach ($ruta in @($Destino, $marcaCompleto)) {
        if (Test-Path $ruta) { Remove-Item $ruta -Force }
    }
}

New-Item -ItemType Directory -Path $carpetaPartes -Force | Out-Null
$carpetaDestino = Split-Path -Parent $Destino
if ($carpetaDestino -and -not (Test-Path $carpetaDestino)) {
    New-Item -ItemType Directory -Path $carpetaDestino -Force | Out-Null
}

Write-Host "Emulador de Android (descarga paralela)"
Write-Host "  Origen : $Url"
Write-Host "  Destino: $Destino"
Write-Host "  Partes : $Partes a la vez"
Write-Host ""

if ((Test-Path $Destino) -and (Test-Path $marcaCompleto)) {
    Write-Host "El ZIP ya estaba descargado y verificado."
} else {
    Write-Host "Consultando tamano..."
    $total = Get-TamanoTotal $Url
    if ($total -le 0) { throw "No se pudo obtener el tamano del archivo." }
    Write-Host ("Tamano total: {0:N1} MB" -f ($total / 1MB))
    Write-Host ""

    $cronometro = [Diagnostics.Stopwatch]::StartNew()
    [DescargaParalela]::Descargar($Url, $carpetaPartes, $total, $Partes, 12)
    $cronometro.Stop()

    Write-Host ""
    Write-Host ("Descarga terminada en {0:N0} segundos. Uniendo las partes..." -f $cronometro.Elapsed.TotalSeconds)
    Unir-Partes -patron (Join-Path $carpetaPartes 'parte') -cantidad $Partes -salida $Destino

    $tamanoFinal = (Get-Item $Destino).Length
    if ($tamanoFinal -ne $total) {
        throw "El archivo final mide $tamanoFinal bytes y se esperaban $total."
    }
    if ($Sha1 -and $Sha1 -ne 'ninguno') {
        Write-Host "Comprobando SHA1..."
        $hash = (Get-FileHash -Algorithm SHA1 -Path $Destino).Hash.ToLower()
        if ($hash -ne $Sha1.ToLower()) {
            throw "El SHA1 no coincide. Borra la carpeta $carpetaPartes y vuelve a ejecutar con -Forzar."
        }
        Write-Host "SHA1 correcto."
    }
    Set-Content -Path $marcaCompleto -Value $Sha1 -Encoding ASCII
    Remove-Item $carpetaPartes -Recurse -Force
    Write-Host ("ZIP listo: {0} ({1:N1} MB)" -f $Destino, ($tamanoFinal / 1MB))
}

if ($Descomprimir) {
    if (-not $Carpeta) {
        $Carpeta = Join-Path (Split-Path -Parent $Destino) 'emulator-37'
    }
    if (Test-Path $Carpeta) { Remove-Item $Carpeta -Recurse -Force }
    New-Item -ItemType Directory -Path $Carpeta -Force | Out-Null
    Write-Host "Descomprimiendo en $Carpeta ..."
    Expand-Archive -Path $Destino -DestinationPath $Carpeta -Force
    $exe = Join-Path $Carpeta 'emulator.exe'
    if (Test-Path $exe) {
        Write-Host "Emulador listo: $exe"
    } else {
        Write-Host "El ZIP no contiene emulator.exe en la raiz; revisa $Carpeta"
    }
}
