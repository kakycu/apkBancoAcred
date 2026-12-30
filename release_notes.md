## BancoAcred 1.0.5 (b42)

El número **b42** indica la cuadragésima segunda compilación dentro de la versión 1.0.5.

- **Iniciales mayúsculas en nombres y apellidos**: al escribir Nombre, 1er Apellido y 2do Apellido (en TRABAJADORES y en Domiciliación · Otros) la primera letra de cada palabra se capitaliza automáticamente. También se normalizan al guardar.
- **Exportación CRC como .txt**: el archivo CRC que acompaña a las DBF de Domiciliación ahora es `.txt` con el formato completo del Generador CRC (fecha, ruta, archivo, código).
- Incluye todo lo de **b41**: Domiciliación · Otros, selector de tipo de domiciliación y artículos de ayuda.

## BancoAcred 1.0.5 (b41)

El número **b41** indica la cuadragésima primera compilación dentro de la versión 1.0.5.

- **Domiciliación · Otros**: nueva opción en el menú de domiciliación para registrar personas que no están en TRABAJADORES. Se escriben Carné, Nombres, 1er y 2do Apellido en filas editables (con validación de duplicados en Carné y Cuenta), se exportan a DBF (con su código CRC) o a PDF, y no se guardan en la base de datos.
- **Selector de tipo de domiciliación**: al abrir "Domiciliación de Tarjetas" se pregunta si se domicilian trabajadores de la base de datos o "Otros", con opción de volver.
- Incluye todo lo de **b40**: pie de página fijo y acreditación temporal sin duplicados.

## BancoAcred 1.0.5 (b40)

El número **b40** indica la cuadragésima compilación dentro de la versión 1.0.5.

- **Pie de página fijo**: en TRABAJADORES y ACREDITACIONES la paginación (y el TOTAL GENERAL en Acreditaciones) queda anclada abajo mientras solo se desplaza el contenido de la lista.
- **Acreditación temporal sin duplicados**: los Carnés y las Cuentas no pueden repetirse entre filas. Al escribir se marca la fila repetida y al agregar o exportar se bloquea con un aviso indicando el número de fila.
- Incluye todo lo de **b39**: generador de CRC nativo, exportación automática .crc y modal de resultado con TXT, Copiar y Cerrar.
