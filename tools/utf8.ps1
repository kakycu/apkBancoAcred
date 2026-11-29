# Windows PowerShell 5.1 usa la Code Page del sistema (normalmente cp1252) y
# destruye las tildes al escribir en la consola o al canalizar la salida.
# Carga este archivo antes de cualquier comando con texto en espanol:
#
#   . .\tools\utf8.ps1
#   git log -1 --format='%s'
#
# En PowerShell 7 (pwsh) no hace falta: UTF-8 es el valor por defecto.

[Console]::OutputEncoding = New-Object System.Text.UTF8Encoding($false)
$OutputEncoding = [Console]::OutputEncoding
try { chcp 65001 | Out-Null } catch { }
