## BancoAcred 1.0.5 (b39)

El número **b39** indica la trigésima novena compilación dentro de la versión 1.0.5.

- **Generador de CRC nativo**: nueva herramienta en el menú lateral para obtener el código CRC de una tabla DBF sin WebView ni programas externos.
- **Mismo resultado que gencrc.exe**: replica el cálculo de VFP7 y el redondeo de la hora de ADIR a bloques de 2 segundos, por lo que los CRC coinciden con los del ejecutable.
- **Exportación automática .crc**: las DBF guardadas desde Domiciliación de Tarjetas (incluidas DBF Vacía y Generar base de datos) guardan también su archivo .crc con el mismo nombre base.
- **Modal de resultado rediseñado**: muestra el código, el archivo analizado y los botones TXT, Copiar y Cerrar; el TXT exportado incluye fecha, ruta, nombre de la app y compilación, archivo origen y el CRC generado.
- Incluye todo lo de **b38**: modal Todo Nuevo con botones iguales y Salvar Datos Antes.
