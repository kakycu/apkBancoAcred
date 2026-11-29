## Qué incluye esta versión

Visiones BancoAcred permite registrar trabajadores y emitir acreditaciones bancarias, y guardar los resultados en los formatos que utiliza el banco.

- **Trabajadores:** nombre, apellidos, cédula y cuenta, con validación de datos y sin duplicados.
- **Acreditaciones:** importe, trabajador asociado y total general al final de la lista.
- **Exportación:** DBF v1 y v2, XML, CSV (separador de coma), PDF, ZIP y base de datos SQLite (`nomina.db3`). El botón **EXPORTAR DATOS** abre un modal con acreditaciones, ficha de trabajadores en CSV y PDF, y copia de la base de datos. El CSV de trabajadores sigue el formato de `ejemplo_trabajadores.csv`.
- **Importación:** CSV, XML, DBF v1, DBF v2 y copias SQLite (`.db3`). El formato se detecta solo y se valida el carné de 11 dígitos. Los ZIP no se importan.
- **Interfaz:** menú **PROCESAMIENTO DE LOS DATOS** con **EXPORTAR DATOS**, **IMPORTAR DATOS** y **ELIMINAR DATOS**; selector **OSCURO / AZUL** con acento, botones y pestañas activas en verdes en **OSCURO** y en el azul original en **AZUL**. El tab superior **EXPORTAR** abre directamente la pantalla de exportación a BANCO; el modal sigue en **EXPORTAR DATOS** del menú lateral. Al marcar archivos solo aparecen las cuatro acciones rápidas cuadradas de la barra inferior (**MARCAR TODO**, **COMPARTIR**, **BORRAR**, **SALIR**). Incluye orden de columnas, selección múltiple, lista de archivos sin duplicados y guardado en la carpeta `BancoAcred` de Documentos.
- **Colores de acción:** los botones **+ Acreditar todos los trabajadores**, **Seleccionar**, **Guardar**, **Compartir archivo** y **EXPORTAR ARCHIVO ACREDITACIÓN BANCARIA (NOMINA.ZIP)** usan el acento del tema contrario (azul en **OSCURO**, verde en **AZUL**). **Bluetooth** sigue siempre en azul. En **EXPORTAR** hay dos reportes en PDF, **REPORTE ACREDIT.** y **REPORTE TRABAJADORES**, con el icono de impresora y el logo normal de la app.
- **Exportación:** el formato elegido en **EXPORTAR** se conserva después de guardar. La lista de archivos generados muestra solo los archivos guardados en el teléfono (las copias temporales internas no aparecen), y **ELIMINAR DATOS → Todo Nuevo → Sí** borra también esas copias internas. Textos corregidos a **SQLite**.
- **Actualizaciones:** al entrar en la app se comprueba si hay una versión nueva. El modal muestra el icono de la APK, versión actual → nueva, fecha, tamaño y progreso real de descarga; el APK se descarga e instala desde la propia aplicación. Durante la descarga solo aparece **Cancelar**, y al cerrar el diálogo se cancela con el aviso **Descarga Cancelada**. Si no hay conexión, un modal permite **Reintentar** o **Cancelar**. En **Sobre...** hay un único botón **Buscar Actualizaciones**.
- **Pantallas:** la barra superior del sistema se respeta en Android 15/16 y el splash mantiene su progreso al girar el teléfono.
- **Compartir:** correo (Gmail), WhatsApp, Zapya y Bluetooth desde la propia aplicación.

Para instalar, descarga `Visiones-BancoAcred.apk` y ábrelo en tu teléfono con Android 6.0 o superior.
