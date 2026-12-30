## 1.0.5 — compilación 42 (v1.0.5-b42)

- **Iniciales mayúsculas en nombres y apellidos**: al escribir Nombre, 1er Apellido y 2do Apellido (en TRABAJADORES y en Domiciliación · Otros) la primera letra de cada palabra se capitaliza automáticamente. También se normalizan al guardar.
- **Exportación CRC como .txt**: el archivo CRC que acompaña a las DBF de Domiciliación ahora es `.txt` con el formato completo del Generador CRC (fecha, ruta, archivo, código).
- Incluye todo lo de **b41**: Domiciliación · Otros, selector de tipo de domiciliación y artículos de ayuda.

## 1.0.5 — compilación 41 (v1.0.5-b41)

- **Domiciliación · Otros**: nueva opción en el menú de domiciliación para registrar personas que no están en TRABAJADORES. Se escriben Carné, Nombres, 1er y 2do Apellido en filas editables (con validación de duplicados en Carné y Cuenta), se exportan a DBF (con su código CRC) o a PDF, y no se guardan en la base de datos.
- **Selector de tipo de domiciliación**: al abrir "Domiciliación de Tarjetas" se pregunta si se domicilian trabajadores de la base de datos o "Otros", con opción de volver.
- Incluye todo lo de **b40**: pie de página fijo y acreditación temporal sin duplicados.

## 1.0.5 — compilación 40 (v1.0.5-b40)

- **Pie de página fijo**: en TRABAJADORES y ACREDITACIONES la paginación (y el TOTAL GENERAL en Acreditaciones) queda anclada abajo mientras solo se desplaza el contenido de la lista.
- **Acreditación temporal sin duplicados**: los Carnés y las Cuentas no pueden repetirse entre filas. Al escribir se marca la fila repetida y al agregar o exportar se bloquea con un aviso indicando el número de fila.
- Incluye todo lo de **b39**: generador de CRC nativo, exportación automática .crc y modal de resultado con TXT, Copiar y Cerrar.

## 1.0.5 — compilación 39 (v1.0.5-b39)

- **Generador de CRC nativo**: nueva herramienta en el menú lateral para obtener el código CRC de una tabla DBF sin WebView ni programas externos.
- **Mismo resultado que gencrc.exe**: replica el cálculo de VFP7 y el redondeo de la hora de ADIR a bloques de 2 segundos, por lo que los CRC coinciden con los del ejecutable.
- **Exportación automática .crc**: las DBF guardadas desde Domiciliación de Tarjetas (incluidas DBF Vacía y Generar base de datos) guardan también su archivo .crc con el mismo nombre base.
- **Modal de resultado rediseñado**: muestra el código, el archivo analizado y los botones TXT, Copiar y Cerrar; el TXT exportado incluye fecha, ruta, nombre de la app y compilación, archivo origen y el CRC generado.
- Incluye todo lo de **b38**: modal Todo Nuevo con botones iguales y Salvar Datos Antes.

# Historial de versiones

## 1.0.5 — compilación 38 (v1.0.5-b38)

- **Modal Todo Nuevo, botones iguales**: **Sí**, **No** y **Cancelar** miden lo mismo y comparten estilo; solo cambian el color, el icono y el texto.
- **Salvar Datos Antes**: botón nuevo debajo de los tres anteriores. Guarda una copia de la base de datos antes de decidir si se reinicia.
- Incluye todo lo de **b37**: iconos en el modal de Acceso Directo y toques exactos en los modales.

## 1.0.5 — compilación 37 (v1.0.5-b37)

- **Iconos en el modal de Acceso Directo**: los botones **Ahora no** y **Crear** llevan icono, igual que el resto de los botones de la app (**X** y signo **más**).
- **Ventana de los modales**: el modal se abre con su tamaño final desde el primer momento, para que los toques caigan justo sobre los botones que se ven.
- Incluye todo lo de **b36**: Domiciliación de Tarjetas, selección de trabajadores y exportación de DBF y PDF.

## 1.0.5 — compilación 36 (v1.0.5-b36)

- **Domiciliación de Tarjetas**: opción nueva en el menú lateral, justo debajo de **Acreditación temporal (Pagos y Transferencias)**, para enviar al banco los datos de los trabajadores cuyos salarios se domiciliarán en tarjeta. Trabaja sobre las fichas de **TRABAJADORES** y no modifica la base de datos.
- **Selección sobre el listado**: buscador por CI, nombre, apellido o cuenta; dos desplegables con chevron (**Datos**: todos, solo listos, con inconsistencias; **Cuenta**: todas, con cuenta, sin cuenta); filas marcadas en el color de acento; **Marcar todos los visibles**, que respeta el buscador y los filtros, y **Quitar selección**. Las tarjetas **Listos**, **Incompletos**, **Con cuenta** y **Sin cuenta** resumen el listado y, al tocar una fila, se abre el detalle de los 16 campos del DBF.
- **Validación**: solo se consideran listos los trabajadores con CI de 11 dígitos y fecha de nacimiento real, y nombre y apellidos de 3 o más caracteres; las instrucciones de la pantalla se pliegan en un acordeón con chevron.
- **DBF Vacía**: genera la plantilla `domiciliacion_plantilla.dbf` con los 16 campos y sin registros, para que el banco la complete.
- **Generar base de datos (DBF)**: crea la DBF de los trabajadores seleccionados en Windows-1252; solo llena los 5 primeros campos (CI, nombre y apellidos ajustados) y deja vacío el resto, con la fecha y la hora en el nombre del archivo.
- **Reporte PDF**: imprime la ficha de los seleccionados con el título **Ficha Datos - Domiciliación Trabajadores**.
- **Retorno a EXPORTAR**: al guardar una DBF, incluida la vacía, la aplicación vuelve a la pestaña **EXPORTAR** en lugar de quedarse en la pantalla actual.
- **Centro de ayuda al día**: tres artículos nuevos de **Domiciliación de Tarjetas** en **Funciones del sistema** (qué es y cómo abrirla; cómo seleccionar y validar; cómo exportar la DBF, la plantilla y el PDF) y mención de la opción en «¿Dónde encuentro las diferentes opciones?».
- **Acordeón en Acreditación temporal**: sus instrucciones usan el mismo acordeón con chevron que las de Domiciliación.
- **Cambio de tema sin interrupciones**: al cambiar entre **Oscuro** y **Azul** la aplicación conserva la pantalla activa, la selección y los filtros, y no repite la comprobación de actualizaciones.
- Incluye todo lo de **b35**: acceso directo en la pantalla de inicio y portada de tarjetas.

## 1.0.5 — compilación 35 (v1.0.5-b35)

- **Acceso directo en la pantalla de inicio**: al entrar por primera vez, la app ofrece crear un acceso directo con los botones **Crear** y **Ahora no**. Al pulsar **Crear**, el sistema muestra su confirmación y el acceso queda como un icono más en la pantalla de inicio (Android 8 o superior).
- **Repetir desde el menú lateral**: la opción **Crear acceso directo** permite volver a pedirlo si se rechazó o si se borró el icono.
- **Nueva portada de presentación**: la pantalla inicial usa la tarjeta de Visiones BancoAcred a tamaño completo, con ancho y alto adaptados a pantallas verticales y horizontales.
- **Primer arranque más ordenado**: el aviso del acceso directo se muestra antes de la comprobación automática de actualizaciones, para que ambos diálogos no se superpongan.
- Incluye todo lo de **b34**: aviso de versión antigua, foto del autor a pantalla completa y comprobación automática al entrar.

## 1.0.5 — compilación 34 (v1.0.5-b34)

- **Aviso claro al intentar instalar una versión antigua**: si el APK descargado es anterior a la versión instalada (por ejemplo, una compilación de prueba más nueva), la app lo explica en lugar de abrir el instalador y terminar en **No se instaló**.
- **Foto del autor a pantalla completa**: la imagen ahora usa recorte centrado y cubre todo el alto disponible, sin las franjas negras de arriba y abajo.
- **Comprobación automática al entrar**: al abrir la pantalla principal desde el botón **Entrar** del splash se muestra el modal de espera con el doble anillo mientras se consulta la última versión; si hay una actualización aparece su aviso y, si ya está al día, la espera se cierra sola.
- La revisión periódica de sesiones largas (cada 6 horas) sigue siendo silenciosa para no interrumpir el trabajo.
- Incluye todo lo de **b32**: espera rediseñada y espera al pulsar **Buscar Actualizaciones** en **Sobre Visiones BancoAcred**.

## 1.0.5 — compilación 32 (v1.0.5-b32)

- **Espera rediseñada**: los modales de comprobación de actualizaciones usan ahora una tarjeta blanca con franja del color del tema, doble anillo giratorio y barra de progreso animada, adaptados del modelo HTML.
- **Espera en «Buscar Actualizaciones»**: al pulsar ese botón dentro de **Sobre Visiones BancoAcred** también aparece el modal de espera hasta que llega el aviso de actualización o el de **¡Todo actualizado!**.
- Si ya había una comprobación en curso, el botón queda a la espera de ese resultado y avisa igualmente si la app está al día.
- Incluye todo lo de **b31**: fila **Instalar/Cerrar** tras descargar y espera al tocar la versión del menú lateral.

## 1.0.5 — compilación 31 (v1.0.5-b31)

- **Instalar y Cerrar tras descargar**: al completar la descarga, el modal oculta **Actualizar/Descargar**, **Más tarde/Cerrar** y **Cancelar**, y muestra una fila con **Instalar** y **Cerrar**. **Instalar** abre el instalador con el APK descargado y **Cerrar** oculta el modal.
- **Espera al tocar la versión del menú**: al tocar el pie del menú lateral donde aparece la versión se muestra un modal de espera con animación de giro y el texto **Buscando actualizaciones…**; al terminar se cierra solo y aparece el modal con la versión instalada, la publicada y el estado **Al Día** o **Desactualizada**.
- Si la descarga falla o se cancela, vuelven a mostrarse los botones originales para reintentar.
- Incluye todo lo de **b30**: descarga con DownloadManager y botón **Instalar** al completar.

## 1.0.5 — compilación 30 (v1.0.5-b30)

- **Instalar tras descargar**: cuando el APK termina de descargarse, el modal oculta **Actualizar/Descargar**, **Más tarde/Cerrar** y **Cancelar**, y muestra un único botón **Instalar** con el icono de check.
- **Instalación a petición**: el instalador del sistema se abre al pulsar **Instalar** con el APK ya descargado, en lugar de abrirse automáticamente al completar la descarga.
- Si la descarga falla o se cancela, vuelven a mostrarse los botones originales para reintentar.

## 1.0.5 — compilación 29 (v1.0.5-b29)

- **Descargar y Cerrar en la misma fila**: en el modal **Descargar Visiones BancoAcred** los dos botones vuelven a compartir una sola fila, cada uno con la mitad del ancho, igual que **Actualizar** y **Más tarde**.
- **Texto completo**: con el autoajuste de tamaño de la b28, los rótulos no se recortan aunque la ventana sea estrecha.
- Incluye todo lo de **b28**: botones en fila en «Actualización disponible» y letra que se adapta.

## 1.0.5 — compilación 28 (v1.0.5-b28)

- **Botones en la misma fila**: en el modal **Actualización disponible**, **Actualizar** y **Más tarde** vuelven a compartir una sola fila, cada uno con la mitad del ancho.
- **Texto que se adapta**: los botones de los modales reducen el tamaño de letra (11–14 sp) cuando el ancho es justo, en lugar de recortar palabras como «Actualizar».
- El modal **Descargar Visiones BancoAcred** mantiene **Descargar** a todo el ancho con **Cerrar** debajo, porque ese texto es más largo.
- Incluye todo lo de **b27**: sidebar **Autor y Actualiz.** y **Ver Foto Autor** a pantalla completa.

## 1.0.5 — compilación 27 (v1.0.5-b27)

- **Sidebar más claro**: la opción **Actualizaciones** pasa a llamarse **Autor y Actualiz.**, porque ese modal reúne los datos del autor y la búsqueda de actualizaciones.
- **Botón «Ver Foto Autor»**: dentro de **Sobre Visiones BancoAcred** hay un botón nuevo que abre la fotografía del autor.
- **Foto a pantalla completa**: el modal de la foto ocupa toda la pantalla, con barra de título **Franklin Ramos Lamadrid (Kaky°)**, la X para cerrar a la derecha y la imagen adaptada al espacio disponible sin deformarse.
- La foto se incluye en el APK (`res/drawable-nodpi/autor_franklin.jpg`) y el botón usa el icono nuevo `fa_image`.
- Incluye todo lo de **b26**: modal de descarga sin recortes y botones apilados.

## 1.0.5 — compilación 26 (v1.0.5-b26)

- **Modal de descarga más ancho por dentro**: el distintivo con la versión (`v1.0.5-b26`) pasa de la esquina derecha de la cabecera a debajo del subtítulo, para que el título **Descargar Visiones BancoAcred** ya no se recorte a «Descargar Vis…»; el título admite hasta dos líneas.
- **Botón «Descargar» sin cortes**: las acciones del modal se apilan — **Descargar / Actualizar** ocupa todo el ancho y **Cerrar / Más tarde** queda debajo, así el texto nunca se recorta aunque la ventana sea estrecha o la letra del sistema sea grande.
- **Botones de diálogo más resistentes**: `botonDialogo()` quita los mínimos del tema, desactiva el relleno de fuente extra y usa una sola línea con elipsis al final.
- Incluye todo lo de **b25**: versión en los títulos, aviso propio renovado, X de los campos más a la derecha e icono de tarjeta en la acreditación temporal.

## 1.0.5 — compilación 25 (v1.0.5-b25)

- **Título de «Sobre Visiones BancoAcred» con la versión**: la barra del modal de actualizaciones del sidebar muestra ahora **SOBRE Visiones BancoAcred v1.0.5 b-25**, tomada del propio APK con el nuevo `AppInfo.etiquetaTitulo()`.
- **«¡Todo actualizado!» también identifica la compilación**: en su barra de título, a la derecha de **BancoAcred**, aparece la etiqueta **v1.0.5 b-25**, así el usuario ve qué versión está comprobando.
- **«+ Agregar fila» como botón**: en **Acreditación temporal** sigue al lado de **Vaciar lista**, pero ambos pasan a forma de píldora, con sombra y con los iconos de suma (`fa_plus`) y papelera (`fa_trash`), para que se lean como botones y no como pestañas.
- **Avisos unificados**: los `Toast` nativos del flujo de actualizaciones («Descarga cancelada», fallo al descargar, al iniciar la descarga o al abrir el instalador) pasan por el aviso propio `aviso(...)`, y los textos con «no se pudo» se muestran como **ERROR**.
- **Aviso rediseñado**: `aviso(...)` usa tarjeta con degradado, borde izquierdo de color, icono con halo, X propia y barra de progreso de auto-cierre (4,2 s), con animación de entrada y salida; se añadieron los helpers `tarjetaEstilo`, `circuloConHalo` y `botonCerrar`.
- **X de los campos más a la derecha**: la X para limpiar los `EditText` pasa de 26 dp a 12 dp de margen derecho, tanto en `ponerX` como en `activarBorrado`.
- **Icono de la acreditación temporal**: el botón **Acreditación temporal (Pagos y Transferencias)** de la ficha **Acreditaciones** usa ahora una tarjeta de pago (`fa_credit_card`) en lugar del billete genérico.
- Incluye todo lo de **b24**: tarjeta de ayuda con Llamar y WhatsApp, lupa del buscador corregida.

## 1.0.5 — compilación 24 (v1.0.5-b24)

- **Tarjeta de soporte con acciones directas**: `tarjetaSoporte()` añade bajo las filas de contacto una fila de dos botones planos dibujados con `botonSoporte(icono, texto, color, acción)`: **Llamar** (`fa_phone`, color de acento, reutiliza `marcarTelefono("+53 59860773")` con `ACTION_DIAL`) y **WhatsApp** (`fa_whatsapp`, verde `0xFF25D366`).
- **WhatsApp con los datos técnicos del correo**: `whatsappSoporte()` arma el mismo cuerpo que `correoSoporte()` con el nuevo `datosTecnicosSoporte()` (versión, compilación, dispositivo y fecha) y abre `https://wa.me/5359860773?text=...` con `Uri.encode`, primero con `setPackage("com.whatsapp")`, luego el enlace universal y, si nada responde, un `avisoModal` con el número.
- **Una sola fuente de datos técnicos**: `correoSoporte()` deja de calcular la fecha y el dispositivo por su cuenta y usa `datosTecnicosSoporte()`, así el correo y WhatsApp muestran exactamente los mismos datos.
- **Textos**: el detalle del móvil pasa a **Móvil Personal y WhatsApp**; la fila del correo y el enlace inferior de la tarjeta dicen **Escribir un correo al autor**. El artículo «¿Cómo puedo contactar con soporte?» del centro de ayuda menciona los botones nuevos.
- **Icono nuevo** `res/drawable/fa_phone.xml` (teléfono Material) para el botón de llamada.
- **Lupa del buscador de ayuda**: el vector mide 24 dp y se dibujaba con `ScaleType.CENTER` dentro de un recuadro de 15 dp, así que sobresalía del campo. Ahora usa `FIT_CENTER` en un recuadro de 16 dp y queda contenida.
- Incluye todo lo de **b23**: borrado directo de filas vacías en la acreditación temporal.

## 1.0.5 — compilación 23 (v1.0.5-b23)

- **Borrado directo de filas vacías**: el cubo comprueba con `filaTemporalVacia(a)` si el Carné, la Cuenta y el Importe están en blanco; si lo están, quita la fila sin modal (es la que se acaba de agregar).
- **Con datos se mantiene la confirmación**: cualquier fila con algún valor escrito sigue pidiendo **SÍ, eliminar** antes de borrarse.
- Incluye todo lo de **b22**: confirmación al eliminar filas con datos y foco en el carné sin teclado automático.

## 1.0.5 — compilación 22 (v1.0.5-b22)

- **Confirmación al eliminar fila**: el cubo de cada fila de la **Acreditación temporal** llama ahora a `confirmarEliminar` con el título «Eliminar la fila N» y el aviso de que no se puede deshacer; el borrado real ocurre solo en el botón **SÍ, eliminar**.
- **Vaciar lista** conserva su modal de confirmación previo.
- Incluye todo lo de **b21**: foco en el carné de la fila agregada y sin teclado automático.

## 1.0.5 — compilación 21 (v1.0.5-b21)

- **Foco en el carné al agregar fila**: en **Acreditación temporal (Pagos y Transferencias)**, `+ Agregar fila` marca con un campo nuevo (`filaEnfocarTemporal`) la fila que debe recibir el cursor y, al repintar la tabla, hace `requestFocus` sobre el carné de esa fila con el cursor al final; el `ScrollView` la deja visible.
- **Sin teclado automático**: tras pedir el foco se llama a `hideSoftInputFromWindow`, así el teclado aparece solo cuando el usuario toca el campo.
- Incluye todo lo de **b20**: chevron en los `Spinner` de filtros y de selección, y la ayuda de **Pagos temporales** en **Funciones del sistema**.

## 1.0.5 — compilación 20 (v1.0.5-b20)

- **Chevron en los desplegables**: al usar un fondo propio, los `Spinner` perdían la flecha que dibuja el sistema. Ahora el elemento seleccionado dibuja `fa_chevron_down` teñido con el color de texto suave (12 dp, separación 6 dp) y un margen interior de 12×8 dp.
- Se aplica en **TRABAJADORES** y **ACREDITACIONES** (filtro de cuenta y rango de importe), en **Acreditar todos los trabajadores** (orden y estado) y en el selector de trabajador de **Nueva acreditación**, que pasa a usar el mismo `spinnerFiltro` que el resto.
- Incluye todo lo de **b19**: la ayuda de **Pagos temporales** repartida en cuatro respuestas dentro de **Funciones del sistema**.

## 1.0.5 — compilación 19 (v1.0.5-b19)

- **Ayuda · Funciones del sistema**: el artículo único de la acreditación temporal se sustituye por cuatro respuestas de **Pagos temporales**: qué son y cómo abrirlos; cómo agregar, validar o quitar filas; cómo exportar `acreditar_otros` (ZIP); y cómo generar el PDF con el comentario de firma.
- La ayuda documenta el carné `AAMMDD#####` con fecha real, la cuenta de 14 o 16 dígitos, el importe mayor que cero, los avisos con el número de fila, el desplazamiento con el teclado abierto, los nombres `acreditar_otros_ddmmaa_hhmmssam|pm.zip/.pdf`, los dos pies de firma y el pie «Comprobante de Pagos y Transferencias desde el Sistema: BandecAcred.».

## 1.0.5 — compilación 18 (v1.0.5-b18)

- **Acreditación temporal (Pagos y Transferencias)**: nueva pantalla, accesible desde el menú lateral y desde ACREDITACIONES, para pagos puntuales que no dependen de los trabajadores. Filas editables de **Carné**, **Cuenta** e **Importe**, botón **+ Agregar fila**, cubo para eliminar la fila, **Vaciar lista** y **TOTAL** recalculado al escribir. No se guarda ningún dato en la base de datos: al cerrar la aplicación la lista se pierde.
- **Validación del carné como fecha**: los 11 dígitos se interpretan como **AAMMDD#####**; los 6 primeros deben formar una fecha de nacimiento real (se infiere el siglo: 20YY si no es futura, 19YY si lo es) y se rechazan fechas imposibles o posteriores a hoy.
- **Mensajes por fila**: los avisos de validación indican el número de fila y el campo afectado, tanto en la pantalla como antes de exportar.
- **Scroll con teclado**: la pantalla reserva el alto real del teclado (inset de la IME) y desplaza el campo enfocado, así que los últimos campos y el botón de agregar quedan siempre alcanzables en Android 15.
- **+ Agregar fila valida lo anterior**: antes de crear una fila nueva se revisan todas las existentes (campos completos, carné válido, cuenta de 14 o 16 dígitos e importe mayor que cero) y se avisa de la primera que falle.
- **Botón de eliminar fila**: el cubo pasa de 30×34 dp a **44×44 dp** con `RippleDrawable`, para que el toque se registre con comodidad.
- **ZIP de la acreditación temporal**: se guarda como `acreditar_otros_ddmmaa_hhmmssam|pm.zip` (DBF v1 de 3 columnas) en lugar de `nomina.zip`; la numeración `_1`, `_2`… sigue disponible si coincide el nombre.
- **PDF de la acreditación temporal**: dos pies de firma en paralelo (**Elaborado por** y **Aprobado por**) con Nombre, Apellidos y espacio para la Firma, con salto de página si no caben; pie **«Comprobante de Pagos y Transferencias desde el Sistema: BandecAcred.»** en lugar del aviso de que no se guardó nada; nombre `acreditar_otros_ddmmaa_hhmmssam|pm.pdf`.
- **Comentario del pie de firma**: si se deja en blanco, la aplicación pregunta si se emite **sin comentario el comprobante de los pagos efectuados**. **SÍ** devuelve el foco al campo y abre el teclado; **NO** genera el PDF sin comentario.
- **Textos «Pagos y Transferencias»** en el subtítulo, el botón y el PDF, en lugar de «Pago a particulares / Pagos a Particulares».
- **Centro de ayuda**: nuevo artículo de **Acreditación temporal**, respuesta sobre el carné con fecha real, el teclado que no tapa el contenido y actualización de «¿Dónde se guardan los datos?».
- Incluye todo lo de **b15**: el correo de soporte y la invitación a un amigo abren Gmail con asunto y cuerpo completo.

## 1.0.5 — compilación 15 (v1.0.5-b15)

- **Corregido el cuerpo del correo**: al tocar el correo de soporte o enviar una invitación, Gmail y otras apps muestran ahora el asunto y el mensaje completo ya redactado, con la versión, compilación, dispositivo y fecha.

## 1.0.5 — compilación 14 (v1.0.5-b14)

- **Recomendar a un amigo**: la ayuda incluye una tarjeta que pide el correo del amigo y abre un mensaje ya redactado con el enlace de descarga de GitHub y los pasos de instalación.
- **Botón Descargar en «¡Todo actualizado!»**: junto a **Aceptar** aparece **Descargar**, que abre la última versión publicada en GitHub.
- **Corregido el teclado automático**: al abrir «Recomendar a un amigo» el teclado ya no aparece solo; se muestra al tocar el campo.
- **Cursor listo en el correo**: al abrir «Recomendar a un amigo» el cursor queda dentro del campo del correo, sin abrir el teclado.
- **Modal de descarga reutilizable**: el botón **Descargar** de «¡Todo actualizado!» abre el mismo modal de descarga que el aviso de actualización, con progreso, cancelación e instalación del APK.

## 1.0.5 — compilación 13 (v1.0.5-b13)

- **Corregido el contenido vacío en la ayuda del teléfono**: el área desplazable tenía ancho cero en pantalla vertical, por lo que las preguntas y respuestas no se veían. Ahora ocupa todo el ancho disponible.
- **El centro de ayuda respeta el tema activo**: fondo, bordes, textos, iconos, buscador y tarjetas usan la paleta **Oscura** (verde) o **Azul** según la preferencia guardada.
- **Selector de secciones desplegable**: se sustituyen las píldoras deslizables por un desplegable que muestra las seis secciones con icono y marca de selección, más cómodo en el teléfono.
- Mantiene el modal a pantalla completa en el teléfono y la ventana flotante en tablet/escritorio.
- **Tarjeta de soporte con datos directos**: muestra el correo **kakycu@gmail.com** y los teléfonos **+53 59860773** (personal móvil y WhatsApp) y **+53 32 415418** (hogar). Al tocar el correo se abre la app de mensajes con el destinatario, el asunto y un cuerpo ya redactado que incluye la **versión**, la **compilación**, el **dispositivo** y la **fecha**; los teléfonos abren el marcador sin llamar.
- **Recomendar a un amigo**: nueva tarjeta en la ayuda que pide el correo del amigo y abre un mensaje ya redactado con el enlace de descarga del APK desde GitHub y los pasos de instalación.
- **Botón Descargar en «¡Todo actualizado!»**: junto a **Aceptar** aparece **Descargar**, que abre la descarga de la última versión desde GitHub aunque el teléfono ya esté al día.

## 1.0.5 — compilación 12 (v1.0.5-b12)

- **El pie del menú lateral queda siempre al final de la pantalla**, en cualquier dispositivo y en las dos orientaciones. Antes se le sumaba un margen calculado con una altura fija del sistema (`navigation_bar_height` o `status_bar_height`) y el resultado variaba: en unos teléfonos flotaba separado del borde y en otros quedaba tapado por la barra de gestos.
- Ahora el menú se dibuja **de borde a borde** y la cabecera y el pie usan los **insets reales** que informa el sistema (barra de estado, barra de navegación y recorte de cámara/notch): el fondo del pie llega hasta el borde inferior exacto y el nombre de la app y la pastilla de versión quedan por encima de los gestos.
- El cálculo se repite al girar el teléfono y al cambiar el tamaño de la pantalla; en horizontal el panel se separa del notch para que el contenido no quede recortado.
- **El centro de ayuda se rediseña para el teléfono**: ocupa toda la pantalla, cambia el riel lateral de escritorio por **pestañas deslizables** (Inicio, Guía, Funciones, Problemas, Seguridad y Copias), usa textos y botones más cómodos y aprovecha todo el ancho.
- **Más contenido de ayuda**: nuevas preguntas sobre el funcionamiento sin Internet, los avisos, la paginación, la lupa flotante, los formatos de exportación, las actualizaciones, el teclado, la pérdida del teléfono y una sección completa de **datos y copias de seguridad** (crear, restaurar, fusionar y mover la información).
- La tarjeta de **soporte** ahora también aparece al final de la ayuda en el teléfono, no solo en el riel de escritorio.
- Incluye todo lo de **b9**: centro de ayuda en el menú lateral, deslizamiento entre pestañas, nombre del trabajador en el PDF y corrección de archivos fantasma en **EXPORTAR**.

## 1.0.5 — compilación 9 (v1.0.5-b9)

- **Centro de ayuda en el menú lateral**: nueva opción **AYUDA** (icono de círculo con signo de interrogación) que abre un modal con el mismo diseño que el centro de ayuda de referencia: encabezado con marca, barra lateral con **Inicio, Guía general, Funciones, Solución de problemas y Seguridad**, buscador, tarjetas de acceso rápido y preguntas frecuentes desplegables.
- El contenido explica de forma completa las operaciones de la app: **Trabajadores** (crear, editar, borrar, buscar, ordenar), **Acreditaciones** (importes, cuentas de 14/16 dígitos, filtros, **MARCAR TODO**, **+ Acreditar todos los trabajadores**), **EXPORTAR** (DBF v1/v2, XML, CSV, XLSX, SQLite y PDF, compartir), **IMPORTAR** (detección por contenido, sin ZIP) y **ELIMINAR DATOS**.
- Incluye una sección de **solución de problemas** (sin datos, guardado en Android 9 o anterior, archivos que no se importan, PDF sin nombre de trabajador, sin conexión) y otra de **seguridad y privacidad** (datos locales, copias de seguridad, cierre de la app).
- El buscador filtra las preguntas al instante, ignorando acentos; las tarjetas rápidas llevan a su sección; el panel lateral se compacta a iconos en pantallas estrechas.
- Tarjeta de soporte con enlace **Contactar** que muestra los datos del proveedor y la versión instalada.
- Incluye todo lo de **b8**: deslizamiento entre pestañas en bucle y columna **NOMBRE Y APELLIDOS** en el PDF de acreditación.


## 1.0.5 — compilación 8 (v1.0.5-b8)

- **Cambiar de pestaña deslizando**: un deslizamiento horizontal en cualquier parte de la pantalla pasa de **Trabajadores** a **Acreditaciones**, de ahí a **Exportar** y de **Exportar** vuelve a **Trabajadores**, en bucle y en los dos sentidos (a la izquierda avanza, a la derecha retrocede).
- El gesto se ignora en **Acreditar todos los trabajadores** y con el menú lateral abierto, para no perder lo que se está escribiendo; los desplazamientos verticales de las listas siguen funcionando igual.
- El **PDF del listado de acreditación** incluye ahora el **nombre y apellidos** del trabajador de cada fila, buscado por el **carné de identidad** y, si no coincide, por el **número de cuenta**; si no hay trabajador asociado muestra `—`. También sale así en `nomina_listado.pdf` dentro del ZIP.
- Incluye todo lo de **b7**: **MARCAR TODO** con el acento contrario a **COMPARTIR** y el subtítulo **OPERACIONES** del menú lateral.

## 1.0.5 — compilación 7 (v1.0.5-b7)

- En la barra de **acciones rápidas** de la selección de archivos en **EXPORTAR**, **MARCAR TODO** deja de tener el mismo color que **COMPARTIR**: usa el acento del tema contrario (verde en el tema **AZUL** y azul en el tema **OSCURO**), así los dos botones se distinguen a simple vista.
- El **menú lateral** estrena el subtítulo de categoría **OPERACIONES** sobre **Trabajadores** y **Acreditaciones**, con el mismo estilo que **PROCESAMIENTO DE LOS DATOS**.
- Incluye todo lo de **b6**: lista de archivos generados sin filas fantasma y borrado real de los archivos guardados en el teléfono.

## 1.0.5 — compilación 6 (v1.0.5-b6)

- La lista de **archivos generados** de la pestaña **EXPORTAR** ya no muestra **archivos fantasma**: cada fila corresponde a un archivo que existe de verdad y con su nombre real. Antes, al guardar dos veces el mismo nombre, el sistema renombraba el segundo (`nomina_1.zip`) pero quedaba anotado el nombre pedido (`nomina.zip`) y aparecía una fila que no existía en la carpeta.
- Al guardar se registra **solo el nombre real** del documento (el que el sistema creó), tanto en la ubicación implícita como en la carpeta elegida.
- Los **registros antiguos** se corrigen solos al abrir **EXPORTAR**: los alias se renombran al nombre real, los archivos borrados desaparecen y los registros repetidos del mismo documento se limpian.
- **Borrar** un archivo ahora elimina de verdad los guardados en **Documents/BancoAcred** (MediaStore) y quita todos sus registros duplicados.
- Dos archivos con el **mismo nombre en carpetas distintas** se muestran como filas separadas (antes se colapsaban en una).
- Incluye todo lo de **b5**: lupa arrastrable, sin teclado automático y pie del menú lateral con comparación de versiones.

## 1.0.5 — compilación 5 (v1.0.5-b5)

- La **lupa flotante** de **Acreditar todos los trabajadores** se puede **arrastrar hacia arriba o hacia abajo** para apartarla de la fila que se está revisando. Un toque corto (sin moverla) sigue abriendo y cerrando el buscador.
- El **teclado ya no se abre solo** al entrar a **Trabajadores** o **Acreditaciones** ni al cambiar de pestaña: el cursor puede quedar en la búsqueda, pero el teclado aparece únicamente al tocar un campo.
- El **pie del menú lateral** (nombre de la app y pastilla de versión) ahora se puede tocar: consulta la última versión publicada y muestra **instalada → publicada** con el estado **Al Día** o **Desactualizada**, y permite actualizar desde ahí mismo.
- Incluye todo lo de **b4**: modal de confirmación al cerrar el splash, scroll completo de **Acreditar todos**, pestañas ocultas en horizontal, buscador flotante y menú lateral que cambia con el tema.

## 1.0.5 — compilación 4 (v1.0.5-b4)

- El botón **Cerrar** del splash ya no cierra la aplicación directamente: abre un **modal de confirmación** con el diseño azul oscuro del modelo (tarjeta con degradado, línea roja superior, icono de apagado con halo que respira y flota, chips con el nombre y la versión de la aplicación y botones **Cancelar** / **Cerrar**).
- El modal se puede cerrar con la **X**, tocando fuera de la tarjeta o con el botón **atrás** del teléfono; el fondo se oscurece y se desenfoca (en Android 12 o superior).
- **Acreditar todos los trabajadores** ya se puede desplazar completo: la ayuda, el orden, el filtro, la búsqueda, el contador, el título y **Volver** van dentro del mismo desplazamiento que la lista, y solo **Guardar/Cancelar** quedan fijos. Así se puede subir a ver cualquier importe en pantallas pequeñas como el Samsung S23 y con el teléfono girado.
- Al girar el teléfono se conserva la pantalla actual y los importes ya escritos (la pantalla principal maneja el cambio de orientación sin recrearse).
- Con el teléfono en horizontal se ocultan las pestañas superiores (**Trabajadores / Acreditaciones / Exportar**) para ganar altura; siguen disponibles en el menú lateral.
- En **Acreditar todos los trabajadores** hay un **botón flotante con lupa**: al tocarlo se despliega un buscador hacia la izquierda y filtra la lista sin tener que subir hasta el buscador.
- La imagen de fondo del menú lateral cambia con el tema: azul marino en **AZUL** y gris grafito en **OSCURO**.

## 1.0.5 — compilación 3 (v1.0.5-b3)

- **Acreditar todos los trabajadores** deja de ser un modal: ahora es una pantalla completa con **Volver**, búsqueda, filtros y todos los importes en un único desplazamiento. El teclado ya no tapa los campos y se puede hacer scroll con comodidad, también en pantallas grandes como el Samsung S23.
- En esa pantalla la cabecera (título, orden y estado, búsqueda y contador de trabajadores) queda **fija** y solo se desplaza la lista; **Volver** lleva la flecha del tema. Con el teclado abierto, **Guardar/Cancelar** permanecen visibles sobre el teclado, se ocultan los textos de apoyo y la fila que se está escribiendo se desplaza sola para verse completa.
- La pantalla de acreditación rápida usa `adjustResize` y reserva el alto real del teclado como espacio inferior (inset de la IME), de modo que funciona también con edge-to-edge en Android 15/16; el botón **atrás** del teléfono vuelve a **ACREDITACIONES** cerrando antes el teclado.
- El botón **X** para limpiar un importe solo se dibuja cuando el campo tiene texto, para que las listas largas no parezcan tener un botón de eliminar en cada fila.
- Los botones **Entrar** y **Cerrar** del splash quedan **pegados a los bordes del contenedor**: el verde a la izquierda y el rojo a la derecha, con el lado exterior recto y el interior redondeado a media altura, como los botones de llamar y rechazar de un teléfono. El ancho de cada botón sale del contenedor, con el icono (entrar / X) hacia el centro y sin escalado en el pulso para no salirse del borde.
- El botón **Entrar** tiene una animación propia: un brillo recorre su degradado verde de izquierda a derecha cada 2,6 s, el halo respira con curva suave (1,8 s) y la sombra del texto acompaña el pulso, sin escalar el botón para que no se recorte en el borde.

## 1.0.5 — compilación 2 (v1.0.5-b2)

- Nueva versión **1.0.5-b2**, que reúne todos los cambios locales acumulados desde **v1.0.4-b1**: el splash, el menú lateral, las exportaciones, los datos de ejemplo y la importación de Excel.
- `README.md` documenta en detalle todas las opciones de importación: formatos, columnas, validaciones, duplicados, resumen final y limitaciones conocidas.
- El **logo real de Visiones** ocupa todo el círculo del menú lateral y el contenedor queda transparente.
- La barra de título de la pantalla principal usa el icono original de la APK (`app_icon.png`, en `drawable-nodpi`) en lugar de `visioneslogo.png`.
- **Acreditar todos los trabajadores**: todo el modal puede desplazarse y usa `adjustPan` con espacio inferior para el teclado, de modo que los importes nunca quedan tapados; la lista tiene una altura fija, los botones **Guardar/Cancelar** van debajo y el campo con el foco se deja visible también en pantallas grandes como el Samsung S23.
- La cabecera del menú muestra tres líneas: **BancoAcred**, la versión y `Unicornio Software® (USC © 2026)` en una sola línea y con letra más grande (11 sp).
- Al cambiar entre **OSCURO** y **AZUL** desde el menú lateral, el menú se vuelve a abrir automáticamente en el tema elegido en lugar de cerrarse.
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
- Sidebar rediseñado según el modelo: cabecera con degradado, montañas, sol y estrellas; **imagen real `visioneslogo`** recortada para llenar todo el círculo, con el contenedor **transparente**; título **BancoAcred**, subtítulo con la versión (`v1.0.4-b1`) y **X** para cerrar. Opciones con icono 22 dp, badges de trabajadores y acreditaciones con el color de acento invertido del tema, estado activo azul con barra izquierda luminosa, hover/presionado y barra inferior con nombre y versión. Se conservan las animaciones de entrada y salida.
- Las pantallas **TRABAJADORES** y **ACREDITACIONES** muestran la cantidad real de registros entre paréntesis: **Ficha de Trabajadores (40)** y **Acreditaciones Bancarias (38)**.
- **Acreditar todos los trabajadores**: al enfocar un importe, la lista se desplaza automáticamente para dejar visible la fila que se está editando por encima del teclado.
- Después de cualquier exportación (sidebar o pestaña **EXPORTAR**) se ofrece **Abrir archivo** y **Cerrar** para abrir el archivo guardado sin salir de la app.
- El botón **Todo Nuevo** del modal **ELIMINACIÓN DE DATOS** usa rojo sangre (`#780606`) en ambos temas.
- El fondo del menú lateral cambia con el tema: gris azulado en **OSCURO** y azul marino en **AZUL**, con degradado y montañas adaptados a cada paleta.
- La **X** de la cabecera del menú se pone roja con el icono blanco, crece y gira al tocarla, y vuelve a su estado al soltar.
- La cabecera del menú añade una tercera línea con `Unicornio Software® (USC © [año actual])`, en una sola línea y con letra más grande (11 sp).
- Al cambiar entre **OSCURO** y **AZUL** desde el menú lateral, el menú se vuelve a abrir automáticamente en el tema elegido en lugar de cerrarse.
- El año del copyright se calcula según la fecha del dispositivo y aparece solo en la pantalla del splash.
- La importación acepta archivos **XLS** y **XLSX**, con y sin fila de encabezado.
- Corregida la lectura de cadenas de sectores en archivos **XLS** (OLE2/BIFF8), que impedía importar libros `.xls` reales.
- El botón **+ Acreditar todos los trabajadores** mantiene el amarillo quemado (`#A67C00`) en ambos temas.

## 1.0.4 — compilación 1 (v1.0.4-b1, publicada en GitHub)

Primera compilación de la versión 1.0.4, publicada en GitHub como **v1.0.4-b1**.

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
