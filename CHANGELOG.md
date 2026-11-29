# Historial de versiones

## 1.0.4 — compilación 1

Esta es la versión más reciente. El número `b1` quiere decir que es la primera actualización dentro de la versión 1.0.4.

- La pantalla de entrada y la pantalla de carga muestran ahora la versión y el número `b1`. Así puedes saber de un vistazo qué versión tienes instalada.
- La aplicación revisa mejor si hay una versión más nueva: avisa tanto si cambia el número principal (por ejemplo, de 1.0.3 a 1.0.4) como si solo sube el número `b` (de b1 a b2).
- En GitHub queda publicada esta versión como la última, para que siempre descargues la más reciente.
- Este historial está escrito con palabras sencillas. Antes usaba términos técnicos; ahora está pensado para quien usa la aplicación.


## 1.0.3 — compilación 19

- Corrección de texto: **SQLlite / SQLLite** pasan a **SQLite** en los botones de importación/exportación y en el histórico.
- En **EXPORTAR**, la opción elegida (DBF v1, DBF v2, XML, CSV o SQLite) se conserva al cerrar **EXPORTACIÓN COMPLETADA**; ya no vuelve a **DBF v1 (3 columnas)**.
- La lista de archivos generados muestra únicamente los archivos guardados en el teléfono; las copias de trabajo internas de `files/exports` siguen creándose pero no se listan.
- **ELIMINAR DATOS → Todo Nuevo → Sí** borra también todas las copias internas de `files/exports` junto con la base de datos.

## 1.0.3 — compilación 18

- Botones con el acento del tema contrario: **+ Acreditar todos los trabajadores**, **Seleccionar**, los que incluyen **Guardar**, **Compartir archivo** y **Exportar archivo acreditación bancaria (nomina.zip)**.
- En **OSCURO** esos botones son azules (#2F9BFF); en **AZUL** son verdes (#198754).
- **EXPORTAR ARCHIVO PARA ACREDITAR EN BANCO (NOMINA.ZIP)** pasa a **EXPORTAR ARCHIVO ACREDITACIÓN BANCARIA (NOMINA.ZIP)**.
- **EXPORTAR TODO...** pasa a **EXPORTAR TODOS LOS FORMATOS Y BD (COMPACTADO)**.
- Los botones de impresión pasan a **REPORTE ACREDIT.** y **REPORTE TRABAJADORES**, en la misma fila, con el icono de impresora y texto del mismo tamaño que los demás.
- El listado de acreditación y la ficha de trabajadores usan el logo normal de la APK (no el circular) en el PDF.
- Texto **ACCIONES RÁPIDAS SOBRE LA SELECCIÓN** en negrita.
- **Bluetooth** del modal **Compartir archivo** siempre azul en ambos temas.

## 1.0.3 — compilación 17

- El icono del modal de actualizaciones es el mismo de la APK (app_icon.png), sin contenedor de fondo pintado.

## 1.0.3 · compilación 16

- Control de actualizaciones al entrar en la app (después del splash): consulta a la última Release de GitHub.
- Modal de actualización rediseñado: icono de la app, versión actual → nueva, fecha, tamaño y barra de progreso.
- Descarga del APK desde la propia aplicación con DownloadManager; al descargar solo se muestra **Cancelar**.
- Al cancelar o cerrar el diálogo durante la descarga se detiene y aparece el aviso **Descarga Cancelada**.
- Modal sin conexión con iconos en **Reintentar** y **Cancelar**.
- **Más tarde** incluye icono de reloj y **Actualizar** icono de descarga.
- El modal **Sobre...** tiene un único botón **Buscar Actualizaciones** (se eliminó **Cerrar**).
- El menú lateral y **Sobre...** muestran la versión completa, por ejemplo `v1.0.3-b15`.

## 1.0.3 — compilación 14

- El acento del tema **AZUL** vuelve al azul original (`#2F9BFF` / `#175A96`).
- En el tab **EXPORTAR**, al mantener pulsado un archivo solo aparecen las acciones rápidas de la barra inferior; ya no se muestran los botones sobre la lista.
- Las acciones rápidas son cuatro: **MARCAR TODO**, **COMPARTIR**, **BORRAR** y **SALIR**, a la misma altura y con botones cuadrados.

## 1.0.3 — compilación 13

- Corregido el sentido de los colores: en **OSCURO**, el acento, los botones y las pestañas activas son verdes; en **AZUL**, son azul oscuro.
- El selector de apariencia conserva las etiquetas **OSCURO / AZUL**.
- El tab superior **EXPORTAR** abre directamente la pantalla **Exportación de la Acreditación a BANCO**, sin mostrar el modal.
- El modal de exportación sigue disponible desde **EXPORTAR DATOS** en el menú lateral.

## 1.0.3 — compilación 12

- El selector de apariencia vuelve a mostrar **OSCURO / AZUL**.
- En el tema **AZUL**, los botones y las pestañas usan tonos verdes.
- En el tema **OSCURO**, esos mismos botones y pestañas usan tonos azules.
- Los colores de marca de Gmail, WhatsApp y Zapya, y el rojo de errores y eliminaciones, no cambian.

## 1.0.3 — compilación 11

- El menú lateral usa ahora **PROCESAMIENTO DE LOS DATOS**, **EXPORTAR DATOS**, **IMPORTAR DATOS** y **ELIMINAR DATOS**.
- El modal de exportación incluye **Exportar Ficha de Datos (CSV)** y **Exportar Ficha de Datos (PDF)** para los trabajadores.
- El CSV usa la cabecera y el orden de columnas de `ejemplo_trabajadores.csv`: `Nombre,1er Apellido,2do Apellido,No CI,Cuenta`.
- Ambos formatos se guardan como `ficha_trabajadores.csv` o `ficha_trabajadores.pdf` en la carpeta elegida.

## 1.0.3 — compilación 9

- El botón **Exportar** abre ahora un modal como el de importación, con las opciones **Exportar Acreditaciones** y **Exportar Base de Datos (SQLite)**.
- La opción de base de datos guarda una copia `nomina.db3` en la carpeta que elija el usuario.

## 1.0.3 — compilación 8

- El menú lateral cambia la sección **DATOS** por **Procesamiento**.
- Las opciones de esa sección se llaman ahora **Exportar Datos ACREDITACIÓN** e **Importar DATOS BASE DATOS**.
- El modal de importación incluye el botón verde **Importar Base de Datos (SQLite)**, que carga trabajadores y acreditaciones desde una copia `.db3`.

## 1.0.3 — compilación 6

- El CSV exportado usa coma como separador (`NID,CUENTA,IMPORTE`).
- La importación detecta CSV, XML, DBF v1, DBF v2 y SQLite (`.db3`) por su contenido, reconoce el carné de 11 dígitos y rechaza los ZIP con un mensaje claro.
- La lista de archivos generados ya no repite el mismo archivo dos veces.
- Las pantallas respetan la barra de estado del sistema en Android 15/16 (incluido el modo edge-to-edge).
- El splash no reinicia la barra de progreso al girar el teléfono: conserva el avance y reubica la interfaz.
- Los mensajes de compilación en Windows siguen mostrando las tildes correctamente.

## 1.0.3 — compilación 5

- La APK publicada en GitHub vuelve a tener `versionCode=3`, igual que la probada en local.
- Cada Release incluye una descripción legible: qué hace la app y, aparte, los datos técnicos.

## 1.0.3 — compilación 4

- Primera publicación automática desde GitHub Actions: la APK se compila, se firma y queda descargable en cada `push` a `main`.

## 1.0.3 — compilación 3

- Cambio de nombre a **BancoAcred**: título, menú, iconos y textos (`BANCO` en lugar de `BANDEC`).
- Versión visible en la app: **BancoAcred v1.0.3**, **Versión 1.0 · Compilación 3**.
- Menú lateral con **MENÚ PRINCIPAL**, **OPERACIONES**, **DATOS** y **APARIENCIA**, con animación de entrada y salida.
- Botón de salida con icono de puerta y confirmación **Cerrar aplicación**.
- Exportación de la base de datos (`nomina.db3`) por separado y dentro de los ZIP.
- Guardado en la carpeta `BancoAcred` de Documentos, con el nombre y la ruta reales en los mensajes.
- Ajustes de interfaz: barra inferior fija en EXPORTAR, selección múltiple de archivos, colores de filas y botones de compartir.
- Icono de aplicación rediseñado y compatible con pantallas de alta densidad.
