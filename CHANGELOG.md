# Historial de versiones

## 1.0.4 — compilación 1 (cambios locales, sin publicar)

- Modal **¡Todo actualizado!** al buscar actualizaciones: check dibujado sobre el círculo verde, icono real de la APK en la barra y confeti nativo por delante de la tarjeta.
- El menú lateral pasa de **Sobre...** a **Actualizaciones**, con icono de recarga (`fa_rotate`).
- En **EXPORTAR**, el encabezado dice **Exportar Acreditación Digital Bancaria**.
- Splash: **BASE DE DATOS PREPARADA** sin pausa ni desplazamiento; brillo continuo en degradado que no mueve las letras, letra más grande (18 sp en vertical y 15,5 sp en horizontal) y animación que sigue al girar el teléfono.
- Botones de los modales **SESIÓN DATOS**: **Exportar Acreditaciones** usa el acento invertido (verde en **AZUL**, azul en **OSCURO**) y los botones que contienen **(SQLite)** van en naranja quemado (`#C05621`) en ambos temas.
- **IMPORTAR DATOS** incluye un separador y el botón **CREAR DATOS DE EJEMPLO**, con modal de advertencia (barra roja con triángulo y X, círculo rojo, textos y botones **Cancelar**/**Proceder**). El X de la barra se pone rojo con el icono blanco al pulsarlo y vuelve a su estado al soltar; el modal conserva sus animaciones de entrada escalonadas y el latido del icono.
- Generador permanente de datos de ejemplo: vacía la base (IDs desde 1), crea **40 trabajadores** y **38 acreditaciones**, con carnés de 11 dígitos `AAMMDD#####`, cuentas únicas de 16 dígitos e importes entre `3210.00` y `65250.00`.
- **Exportar archivo acreditación bancaria (`nomina.zip`)**: el ZIP contiene únicamente el formato seleccionado en los *option buttons*; ya no se añade automáticamente la copia `nomina.db3`.
- Botones **Ubicación implícita** y **Elegir carpeta** del modal **Guardar en el teléfono**: usan el acento invertido del tema (verde en **AZUL**, azul en **OSCURO**) en cualquiera de los casos.
- Exportación en ubicación implícita: se ignoran y limpian los registros huérfanos de MediaStore, de modo que con la carpeta vacía se guarda `nomina.zip` (sin sufijo `_#`).
- Al tocar las pestañas **TRABAJADORES** o **ACREDITACIONES**, el cursor va directamente al input de búsqueda y se muestra el teclado.
- Al entrar desde el splash, la app abre **TRABAJADORES** con el foco ya puesto en el input de búsqueda.
- Al editar un trabajador o una acreditación, el cursor se coloca automáticamente en el primer campo del formulario; en **Acreditar todos los trabajadores** ocurre lo mismo con el primer importe de la lista.
- **Acreditar todos los trabajadores** incluye dos desplegables: ordenar por nombre, apellidos, CI, cuenta o importe, y filtrar por **Todos**, **Acreditados (con importe)** o **Sin acreditar (sin importe)**. La fila con el cursor se resalta con el color de acento del tema (verde en **OSCURO**, azul en **AZUL**).
- Se elimina el texto redundante **ya acreditado**: la existencia de importe en el campo ya indica que la acreditación está registrada.
- Los textos de los modales rojos de eliminación, avisos y duplicados (por ejemplo **CONFIRMAR ELIMINACIÓN**) pasan a amarillo.
- El botón **+ Acreditar todos los trabajadores** usa amarillo quemado (`#A67C00`) en ambos temas.
- Modal **Sin conexión a Internet** rediseñado como el modelo Android: barra azul/gris con wifi tachado y X, círculo azul, caja de ayuda y botones **Cancelar**/**Reintentar**. Entrada escalonada exacta (ventana 0,6→1 con rebote, barra desde arriba, icono girando, textos y pie), pulso continuo del icono y animación de cierre; no se cierra al tocar fuera, solo con X, **Cancelar** o back.
- En **EXPORTAR DATOS**, los botones que contenían **Exportar Ficha de Datos** ahora dicen **Exportar Ficha Trabajadores** (CSV y PDF).
- El botón **CREAR DATOS DE EJEMPLO** usa rojo sangre oscuro fijo (`#780606`) en ambos temas.
- La pantalla **EXPORTAR** incorpora, justo después de CSV, la opción **XLSX (Microsoft Excel)**. Genera un libro OOXML real (`nomina.xlsx`) dentro de `nomina.zip`, con cabecera `NID, CUENTA, IMPORTE` e importes numéricos, sin librerías externas.
- **Exportar todos los formatos y BD (compactado)** incluye también `nomina_acreditacion.xlsx` (7 archivos en total).
- En la pestaña **EXPORTAR**, la cantidad de **Registros**, el importe de **Total** y el texto **DBF v1 (3 columnas)** van en amarillo brillante y visible (`#FFD43B`) en ambos temas.
- El modal **EXPORTAR DATOS** incorpora **EXPORTAR FICHA TRABAJADORES (XLSX)** entre CSV y PDF. Genera `ficha_trabajadores.xlsx` con las columnas `Nombre, 1er Apellido, 2do Apellido, No CI, Cuenta` y pide dónde guardarlo.

## 1.0.4 — compilación 1 (publicada en GitHub)

Esta es la versión más reciente. Build 1 Es la primera actualización dentro de la versión 1.0.4.

- La pantalla de entrada y la pantalla de carga muestran ahora la versión y el número de build. Así puedes saber de un vistazo qué versión tienes instalada.
- La aplicación revisa mejor si hay una versión más nueva: avisa tanto si cambia el número principal (por ejemplo, de 1.0.3 a 1.0.4) como si solo sube el número `build (compilación` (de b1 a b2).
- En GitHub queda publicada esta versión como la última, para que siempre descargues la más reciente.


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
