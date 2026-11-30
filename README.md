# Visiones BancoAcred

APK Android nativa (Java, sin librerías externas) para registrar trabajadores y generar acreditaciones bancarias en DBF, XML, CSV, PDF, ZIP y SQLite.

## Descargas

- **Releases**: https://github.com/kakycu/apkBancoAcred/releases — APK firme lista para instalar.
- **Artifacts de CI**: entra en la pestaña **Actions**, abre el workflow del commit y descarga `Visiones-BancoAcred-v...-b...`.

Cada `push` dispara `.github/workflows/build.yml`: compila, firma, verifica y deja el APK descargable. Los `push` a `main` publican el Release con el tag que indica `version.txt` (por ejemplo `v1.0.5-b2`). La etiqueta que ve el usuario sale de `version.txt`; el `versionCode` crece con cada ejecución para permitir actualizar sin desinstalar.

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

## Importar datos

Todo está en **menú lateral → IMPORTAR DATOS**. Se abre el modal **SESIÓN DATOS → Importar Datos** con cuatro acciones:

| Botón | Qué hace |
|---|---|
| **Importar trabajadores** | Añade filas a la tabla `trabajadores`. |
| **Importar acreditaciones** | Añade filas a `acreditaciones`; exige que el trabajador ya exista. |
| **Importar Base de Datos (SQLite)** | Lee un `.db3` y añade trabajadores **y** acreditaciones. |
| **Crear datos de ejemplo** | Borra toda la base y siembra 40 trabajadores / 38 acreditaciones. |

Ninguna importación **reemplaza** la base: solo agrega; los duplicados se omiten. La única acción que borra es **Crear datos de ejemplo**, que pide confirmación con una advertencia roja.

### Selección y detección del archivo

- El selector del sistema abre con `*/*`: se puede elegir cualquier archivo, sin filtro por extensión.
- El formato se detecta **por el contenido**, no por el nombre. Orden de detección:
  1. **ZIP**: si contiene `xl/workbook.xml` o `xl/worksheets/sheetN.xml` se trata como **XLSX**; si no, se rechaza con “Los archivos ZIP no se importan”.
  2. **SQLite** (firma `SQLite format 3`).
  3. **DBF** dBase III (versión `0x03` u `0x83`).
  4. **XLS** (contenedor OLE2, firma `D0 CF 11 E0`).
  5. **XML** (el texto, sin BOM, empieza por `<`).
  6. Si no es ninguno: **CSV/texto**.
- El texto se lee como **UTF-8**; si falla, se reintenta como **Windows-1252**.

### Importar trabajadores

Columnas reconocidas, con o sin encabezado:

- `nombre` (también *Nombres*, *Nombre completo*).
- `apellido1` (*1er Apellido*, *Primer Apellido*, *Apellido*, *Apellido Paterno*).
- `apellido2` (*2do Apellido*, *Segundo Apellido*, *Apellido Materno*): **opcional**.
- `ci` (*NID*, *No CI*, *NUM_IDEPER*, *Carnet*, *Cédula*, *Carne Identidad*…).
- `cuenta` (*No Cuenta*, *N Cuenta*, *Número Cuenta*, *Cuenta Bancaria*, *CTA*, *CTA MN*…).

Reglas por fila:

1. **Nombre y primer apellido** obligatorios; el segundo puede quedar vacío.
2. **CI de 11 dígitos** `AAMMDD#####` y con fecha real (mes 1-12, día válido).
3. **Cuenta de 14 o 16 dígitos**, solo números.
4. **Sin duplicados**: se omite si el CI ya existe (en el archivo o en la base) o si la cuenta ya está usada.
5. Cada fila válida se guarda al momento; las inválidas se omiten y se listan como error. No hay rollback: si 3 de 100 fallan, las otras 97 quedan guardadas.

**Sin encabezado**, el orden esperado es exactamente `Nombre, 1er Apellido, 2do Apellido, CI, Cuenta` (la columna del segundo apellido debe existir aunque esté vacía).

Si hay encabezado, el orden no importa y `apellido2` puede faltar. Si el nombre de la columna del CI no se reconoce, la app intenta identificarla porque todos sus valores tienen 11 dígitos.

### Importar acreditaciones

Columnas: `ci`, `cuenta`, `importe` (acepta *NID*, *No Cuenta*, *Monto*…).

Reglas por fila:

1. **CI válido** de 11 dígitos.
2. **Cuenta válida** de 14 o 16 dígitos.
3. **Importe mayor que cero**, con hasta 2 decimales. Acepta punto o coma (`250.50` o `250,50`) y no admite símbolos de moneda ni separadores de miles.
4. **El trabajador debe existir** con ese CI; si no: “Fila N: no existe un trabajador con CI …”.
5. **Sin duplicados** de CI ni de cuenta de acreditación, ni dentro del archivo ni contra la base.
6. La acreditación se vincula al trabajador **por el CI**; la cuenta que se guarda es la del archivo.

**Sin encabezado**, el orden es `CI, Cuenta, Importe`.

### Importar Base de Datos (SQLite)

- Pensado para un `.db3` generado por la propia app (por ejemplo `nomina.db3`).
- Ejecuta **las dos importaciones seguidas** sobre el mismo archivo: primero `trabajadores`, después `acreditaciones`.
- Requiere las tablas `trabajadores` y `acreditaciones` con las columnas de la app. Los `id` y `trabajador_id` se ignoran: se vuelven a asignar.
- Pasa por las mismas validaciones y el mismo control de duplicados, así que se puede importar dos veces sin crear repetidos.
- Si la primera tabla importa y la segunda falla, lo ya insertado **no se deshace**.

### Crear datos de ejemplo

- Muestra una advertencia roja: **borra todo** el contenido actual.
- Genera **40 trabajadores** (IDs desde 1), CI cubanos válidos de 11 dígitos y cuentas únicas de 16 dígitos.
- Genera **38 acreditaciones** tomadas de esos trabajadores, con importes entre **3210.00 y 65250.00**.
- Deja los títulos en `Ficha de Trabajadores (40)` y `Acreditaciones Bancarias (38)`.

### Detalle por formato

| Formato | Soporte |
|---|---|
| **CSV** | Delimitador automático: `,` `;` tabulador o `\|`. Respeta comillas y `""` escapadas. Ignora líneas vacías. |
| **XML** | Cualquier estructura con filas: `<trabajador><nombre>…</nombre><ci>…</ci></trabajador>`, atributos o etiquetas. Toma la unión de columnas encontradas. |
| **DBF** | dBase III. Detecta **v1 (3 columnas)** y **v2 (5 columnas)** por el campo `NUM_IDEPER`. Omite registros marcados como borrados. |
| **XLSX** | OOXML real: lee la **primera hoja**, cadenas compartidas y valores numéricos. |
| **XLS** | OLE2/BIFF8: textos (`LABELSST`, `LABEL`), números (`NUMBER`, `RK`, `MULRK`). |
| **SQLite** | Tablas de la app. |

### Resumen al terminar

- **Formato detectado** (CSV, XML, DBF v1/v2, XLS, XLSX, SQLite).
- **Importados** y **Omitidos**.
- Hasta **6 errores** con el número de fila; si hay más: “… y N más.”
- Check verde si importó al menos uno; X roja si no importó ninguno.

Notas prácticas:

- “Fila N” cuenta **filas de datos**, sin incluir el encabezado (con encabezado, “Fila 1” es la fila 2 de Excel).
- Los duplicados se detectan también por los índices únicos de la base, no solo por la memoria del archivo.
- El archivo se carga completo en memoria y la importación corre en el hilo principal: con archivos muy grandes puede tardar y conviene dividirlos.
- Limitación conocida del lector **XLS**: está pensado para libros BIFF8 sencillos; un `.xls` real de Excel puede tener la hoja después del bloque de definiciones y quedar sin celdas. Con **XLSX** no ocurre.

## Estructura

- `app/src/main/java/com/visiones/apknom/` — código Java (UI, SQLite, exportadores, temas).
- `app/src/main/res/` — recursos, iconos y fuentes FontAwesome locales.
- `app/src/main/AndroidManifest.xml` — activities, provider y versión.
- `images/` — arte original del icono y del logo.
- `build.ps1` — compilación manual sin Gradle.
- `ejemplo_*.csv` — archivos de importación de ejemplo.

## Versión

La versión visible sale de `version.txt` (`1.0.5-b2`). El `versionCode` se toma de `version_code.txt` en compilaciones locales y del número de ejecución en CI; solo sirve para que Android permita actualizar. La app compara primero el número de versión y, si es igual, el número `b`.
