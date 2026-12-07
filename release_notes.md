## BancoAcred 1.0.5 (b36)

El número **b36** indica la trigésima sexta compilación dentro de la versión 1.0.5.

- **Domiciliación de Tarjetas**: nueva opción en el menú lateral, debajo de **Acreditación temporal (Pagos y Transferencias)**, para enviar al banco los datos de los trabajadores cuyos salarios se domiciliarán en tarjeta.
- **Elegir a quién exportar**: busque por CI, nombre, apellido o cuenta y filtre con los desplegables **Datos** y **Cuenta**. Las filas marcadas toman el color de acento; **Marcar todos los visibles** respeta el buscador y los filtros, y **Quitar selección** los desmarca. Arriba, las tarjetas **Listos**, **Incompletos**, **Con cuenta** y **Sin cuenta** resumen el listado, y tocar una fila muestra los 16 campos del DBF.
- **Datos revisados antes de exportar**: el carné debe tener 11 dígitos con una fecha de nacimiento real, y el nombre y los apellidos, 3 o más caracteres. Las instrucciones se pliegan con la flecha para no ocupar espacio.
- **DBF Vacía**: genera la plantilla `domiciliacion_plantilla.dbf` con los 16 campos y sin registros, lista para completar.
- **Generar base de datos (DBF)**: crea el archivo con los trabajadores seleccionados; solo se llenan el carné, el nombre y los apellidos ajustados, y el resto de los campos queda vacío para que el banco lo complete.
- **Reporte PDF**: la ficha de los seleccionados se imprime con el título **Ficha Datos - Domiciliación Trabajadores**.
- **Vuelta a EXPORTAR**: al guardar la DBF, también la vacía, la aplicación regresa sola a la pestaña **EXPORTAR**.
- **Ayuda actualizada**: en **Funciones del sistema** hay tres respuestas nuevas de **Domiciliación de Tarjetas**, y el listado del menú lateral ya la menciona.
- **Instrucciones desplegables también en Acreditación temporal**: se pliegan con la misma flecha que las de Domiciliación.
- **Cambiar de tema sin perder el trabajo**: al pasar de **Oscuro** a **Azul** se mantiene la pantalla, la selección y los filtros, y no se vuelve a comprobar si hay actualizaciones.
- Incluye todo lo de **b35**: acceso directo en la pantalla de inicio y portada de tarjetas.

## BancoAcred 1.0.5 (b35)

El número **b35** indica la trigésima quinta compilación dentro de la versión 1.0.5.

- **Acceso directo en la pantalla de inicio**: al entrar por primera vez, la app ofrece crear un acceso directo con los botones **Crear** y **Ahora no**. Al pulsar **Crear**, el sistema muestra su confirmación y el acceso queda como un icono más en la pantalla de inicio (Android 8 o superior).
- **Repetir desde el menú**: la opción **Crear acceso directo** del menú lateral permite volver a pedirlo si se rechazó o si se borró el icono.
- **Nueva portada de presentación**: la pantalla inicial muestra la tarjeta de Visiones BancoAcred a tamaño completo, adaptada a pantallas verticales y horizontales.
- **Primer arranque más ordenado**: el aviso del acceso directo aparece antes de la comprobación de actualizaciones, para que los diálogos no se superpongan.
- Incluye todo lo de **b34**: aviso de versión antigua, foto del autor a pantalla completa y comprobación automática al entrar.

## BancoAcred 1.0.5 (b34)

El número **b34** indica la trigésima cuarta compilación dentro de la versión 1.0.5.

- **Instalación sin sorpresas**: si el APK descargado es más antiguo que la versión instalada, la app lo avisa con claridad en vez de terminar en el mensaje **No se instaló** del sistema.
- **Foto del autor a pantalla completa**: la imagen se recorta centrada y ocupa todo el alto de la pantalla, sin franjas negras arriba ni abajo.
- **Comprobación automática al entrar**: al pasar del splash a la pantalla principal con **Entrar** aparece el modal de espera con doble anillo mientras se busca la última versión; si hay actualización se avisa y, si ya está al día, la espera se cierra sola.
- Incluye todo lo de **b32**: espera rediseñada y espera al pulsar **Buscar Actualizaciones** en **Sobre Visiones BancoAcred**.

## BancoAcred 1.0.5 (b32)

El número **b32** indica la trigésima segunda compilación dentro de la versión 1.0.5.

- **Espera de actualizaciones rediseñada**: tarjeta blanca con franja del color del tema, doble anillo que gira y barra de progreso animada, inspirados en el modelo HTML.
- **También al pulsar «Buscar Actualizaciones»** en **Sobre Visiones BancoAcred**: el modal de espera aparece hasta que llega el aviso de versión nueva o el de **¡Todo actualizado!**.
- Incluye todo lo de **b31**: botones **Instalar** y **Cerrar** tras la descarga y espera al tocar la versión del pie del menú lateral.

## BancoAcred 1.0.5 (b31)

El número **b31** indica la trigésima primera compilación dentro de la versión 1.0.5.

- **Instalar y Cerrar después de descargar**: al terminar la descarga, el modal oculta los botones de descarga y muestra **Instalar** junto a **Cerrar**. **Instalar** abre el instalador del sistema con el APK ya descargado; **Cerrar** oculta el modal.
- **Espera al tocar la versión**: al tocar el pie del menú lateral donde aparece la versión, sale un modal de espera con giro animado y el texto **Buscando actualizaciones…**; al terminar aparece solo el modal con la versión instalada, la publicada y el estado **Al Día** o **Desactualizada**.
- Si la descarga falla o se cancela, vuelven los botones originales para reintentar.
- Incluye todo lo de **b30**: descarga con DownloadManager y botón **Instalar** al completar.

## BancoAcred 1.0.5 (b29)

El número **b29** indica la vigésima novena compilación dentro de la versión 1.0.5.

- **Descargar y Cerrar uno al lado del otro**: el modal de descarga deja de apilar los botones y los pone en una sola fila, cada uno con la mitad del ancho.
- **Igual que en las actualizaciones**: **Actualizar** y **Más tarde** mantienen la misma disposición y el texto se ajusta si el ancho es justo.
- Incluye todo lo de **b28**.

## BancoAcred 1.0.5 (b28)

El número **b28** indica la vigésima octava compilación dentro de la versión 1.0.5.

- **Actualización disponible con los botones en fila**: **Actualizar** y **Más tarde** quedan uno al lado del otro.
- **Letra ajustable**: si el ancho es justo, el texto del botón baja de tamaño en vez de cortarse.
- **Descargar Visiones BancoAcred** conserva **Descargar** a todo el ancho y **Cerrar** debajo.
- Incluye todo lo de **b27**: **Autor y Actualiz.** en el menú y **Ver Foto Autor** a pantalla completa.

## BancoAcred 1.0.5 (b27)

El número **b27** indica la vigésima séptima compilación dentro de la versión 1.0.5.

- **Menú lateral**: la opción **Actualizaciones** ahora se llama **Autor y Actualiz.**
- **Ver Foto Autor**: dentro de **Sobre Visiones BancoAcred** hay un botón para abrir la foto del autor.
- **Foto a pantalla completa**: la imagen se muestra en un modal que ocupa toda la pantalla, con el nombre en la barra de título y la X para cerrar a la derecha; la foto se adapta sin deformarse.
- Incluye todo lo de **b26**: el modal de descarga ya no recorta el título ni el botón **Descargar**.

## BancoAcred 1.0.5 (b26)

El número **b26** indica la vigésima sexta compilación dentro de la versión 1.0.5.

- **El modal de descarga ya no corta el título**: la etiqueta de versión se coloca bajo el subtítulo, así se lee **Descargar Visiones BancoAcred** completo.
- **Botón «Descargar» entero**: ahora ocupa todo el ancho del modal, con **Cerrar / Más tarde** debajo, para que el texto no se recorte en pantallas estrechas.
- **Botones más consistentes**: los botones de los modales se ajustan al ancho disponible sin mínimos del tema y con elipsis si algún día no cupiera el texto.
- Incluye todo lo de **b25**: versión en los títulos, aviso propio renovado, X de los campos a la derecha e icono de tarjeta en la acreditación temporal.

## BancoAcred 1.0.5 (b25)

El número **b25** indica la vigésima quinta compilación dentro de la versión 1.0.5.

- **Versión en el título de «Sobre Visiones BancoAcred»**: la barra del modal muestra **SOBRE Visiones BancoAcred v1.0.5 b-25**.
- **Versión en «¡Todo actualizado!»**: la barra de título de ese modal incluye **v1.0.5 b-25** junto a **BancoAcred**.
- **«+ Agregar fila» ya parece un botón**: en **Acreditación temporal** sigue junto a **Vaciar lista**, ambos con forma de píldora, sombra e iconos de suma y papelera, para que no se confundan con pestañas.
- **Avisos del mismo estilo**: los mensajes de cancelación y errores de descarga/instalación ya no usan el `Toast` nativo; salen con la tarjeta propia de la app y los fallos se marcan como **ERROR**.
- **Aviso más vistoso**: tarjeta con degradado y borde de color, icono con halo, X propia y barra que marca el auto-cierre a los 4,2 s.
- **X de los campos a la derecha**: el botón de limpiar de los inputs queda más pegado al borde derecho.
- **Icono de tarjeta de pago**: el botón **Acreditación temporal (Pagos y Transferencias)** de **Acreditaciones** ya no usa el billete genérico.
- Incluye todo lo de **b24**: tarjeta de ayuda con Llamar y WhatsApp y lupa del buscador corregida.

## BancoAcred 1.0.5 (b24)

El número **b24** indica la vigésima cuarta compilación dentro de la versión 1.0.5.

- **Botones directos en «¿Necesitas ayuda?»**: dentro de la tarjeta hay ahora dos botones planos, **Llamar** con el icono de teléfono y **WhatsApp** con su icono en verde, para llamar al móvil personal del autor o escribirle por WhatsApp sin salir del centro de ayuda.
- **WhatsApp con los datos técnicos**: el botón de WhatsApp abre el chat del **+53 59860773** con el mensaje ya redactado, igual que el correo: versión, compilación (versionCode), dispositivo y fecha del mensaje.
- **Textos de contacto más claros**: la fila del móvil pasa a **Móvil Personal y WhatsApp** y el correo, junto con el enlace inferior de la tarjeta, dice **Escribir un correo al autor**.
- **Lupa del buscador de ayuda corregida**: el icono ya no sobresale del campo; se ajusta al recuadro del buscador.
- Incluye todo lo de **b23**: borrado directo de las filas vacías en la acreditación temporal.

## BancoAcred 1.0.5 (b23)

El número **b23** indica la vigésima tercera compilación dentro de la versión 1.0.5.

- **Eliminar una fila vacía no pregunta**: en **Acreditación temporal (Pagos y Transferencias)**, si la fila acaba de crearse y no tiene Carné, Cuenta ni Importe, el cubo la quita al instante. El modal de confirmación aparece solo cuando la fila tiene algún dato escrito, que es cuando se puede perder algo.
- Incluye todo lo de **b22**: confirmación al eliminar filas con datos y el cursor en el carné de la fila nueva sin abrir el teclado.

## BancoAcred 1.0.5 (b22)

El número **b22** indica la vigésima segunda compilación dentro de la versión 1.0.5.

- **Eliminar una fila pide confirmación**: el cubo de cada fila de **Acreditación temporal (Pagos y Transferencias)** ya no borra de golpe; abre el modal de confirmación con el número de fila y la advertencia de que la acción no se puede deshacer. Solo borra al pulsar **SÍ, eliminar**; **Cancelar** lo deja todo como estaba.
- **Vaciar lista** mantiene su propio modal de confirmación.
- Incluye todo lo de **b21**: el cursor queda en el carné de la fila recién agregada sin abrir el teclado.

## BancoAcred 1.0.5 (b21)

El número **b21** indica la vigésima primera compilación dentro de la versión 1.0.5.

- **+ Agregar fila deja el cursor en el carné nuevo**: al añadir una fila en **Acreditación temporal (Pagos y Transferencias)** el cursor pasa al campo **Carné** de esa fila, listo para escribir, y la tabla se desplaza hasta ella.
- **El teclado no se abre solo**: aparece únicamente cuando el usuario toca el campo, igual que en el resto de la aplicación.
- Incluye todo lo de **b20**: chevron en todos los desplegables y la ayuda de **Pagos temporales** en **Funciones del sistema**.

## BancoAcred 1.0.5 (b20)

El número **b20** indica la vigésima compilación dentro de la versión 1.0.5.

- **Chevron en todos los desplegables**: los selectores de filtro y de orden de **TRABAJADORES** y **ACREDITACIONES** (tipo de cuenta y rango de importe), los de **Acreditar todos los trabajadores** (orden y estado) y el desplegable de trabajador de **Nueva acreditación** muestran ahora una flecha hacia abajo a la derecha. Antes el fondo propio del tema sustituía al del sistema y la flecha desaparecía.
- La flecha es la misma en toda la aplicación: icono del tema, color suave del texto, 12 dp y separación de 6 dp, con margen interior para que el texto no la toque.
- Incluye todo lo de **b19**: la ayuda de **Pagos temporales** repartida en cuatro respuestas dentro de **Funciones del sistema**.

## BancoAcred 1.0.5 (b19)

El número **b19** indica la decimonovena compilación dentro de la versión 1.0.5.

- **Centro de ayuda · Funciones del sistema**: los **Pagos temporales** dejan de ser un solo bloque largo y pasan a cuatro respuestas propias: qué son y cómo abrirlos; cómo agregar, validar o quitar filas; cómo exportar `acreditar_otros` (ZIP); y cómo generar el PDF con su comentario de firma.
- Cada respuesta detalla el carné **AAMMDD#####** con fecha real, la cuenta de 14 o 16 dígitos, el importe mayor que cero, los avisos con el número de fila, el desplazamiento de la pantalla con el teclado abierto, los nombres `acreditar_otros_ddmmaa_hhmmssam|pm.zip/.pdf`, los dos pies de firma y el pie «Comprobante de Pagos y Transferencias desde el Sistema: BandecAcred.».
- Incluye todo lo de **b18**: pantalla de Acreditación temporal, validación de carné y de filas, PDF con dos firmas y nombres de archivo con fecha y hora.

## BancoAcred 1.0.5 (b18)

El número **b18** indica la decimoctava compilación dentro de la versión 1.0.5 (incluye los ajustes internos de b16 y b17).

- **Nueva pantalla Acreditación temporal (Pagos y Transferencias)**: se abre desde el menú lateral y desde ACREDITACIONES, con filas editables de Carné, Cuenta e Importe, **+ Agregar fila**, el cubo para quitar una fila, **Vaciar lista** y el **TOTAL** calculado al instante. Es para pagos puntuales que no dependen de los trabajadores y **no guarda nada en la base de datos**.
- **Carné con fecha real**: los 11 dígitos se leen como **AAMMDD#####** y los 6 primeros deben formar una fecha de nacimiento válida; se infiere el siglo y se rechazan fechas imposibles o futuras.
- **Los avisos dicen qué fila falla**: cada mensaje indica el número de fila y el campo (Carné, Cuenta o Importe) que hay que corregir.
- **El teclado ya no tapa el contenido**: la pantalla reserva el alto del teclado y sube sola el campo que se está escribiendo.
- **+ Agregar fila revisa antes lo escrito**: no deja añadir otra fila si alguna de las existentes tiene campos vacíos, un carné inválido, una cuenta que no tiene 14 o 16 dígitos o un importe en cero.
- **Botón de borrar más cómodo**: el cubo de cada fila pasa a 44×44 dp y responde con el efecto de pulsación.
- **Exportar acreditar_otros (DBF v1)**: el ZIP de la acreditación temporal deja de llamarse `nomina.zip` y se guarda como `acreditar_otros_ddmmaa_hhmmssam|pm.zip` (por ejemplo `acreditar_otros_021226_082345pm.zip`), con la fecha y la hora de 12 horas.
- **PDF con dos firmas**: imprime **Elaborado por** y **Aprobado por**, cada uno con Nombre, Apellidos y espacio de Firma, y el pie **«Comprobante de Pagos y Transferencias desde el Sistema: BandecAcred.»**. Se guarda como `acreditar_otros_ddmmaa_hhmmssam|pm.pdf`.
- **Comentario en blanco**: si no se escribe comentario, la aplicación pregunta si se emite **sin comentario el comprobante de los pagos efectuados**; **SÍ** devuelve el cursor al campo con el teclado abierto y **NO** genera el PDF.
- **Textos unificados**: «Pago a particulares» pasa a **Pagos y Transferencias** en la pantalla, los botones y el PDF.
- **Centro de ayuda al día**: nuevo artículo de la acreditación temporal, carné con fecha real, teclado y una respuesta sobre dónde se guardan los datos.
- Incluye todo lo de **b15**: el correo de soporte y la invitación a un amigo abren Gmail con asunto y cuerpo completo.

## BancoAcred 1.0.5 (b15)

El número **b15** indica la decimoquinta compilación dentro de la versión 1.0.5.

- **Corregido el correo sin cuerpo**: al elegir Gmail (Email: Google) desde la tarjeta de soporte o al recomendar a un amigo, el mensaje aparece ahora completo, con asunto, saludo, datos técnicos y enlace de descarga. Antes solo se abría el destinatario.
- Incluye todo lo de **b14**: sidebar compacto, cursor en el correo al recomendar y modal de descarga reutilizable.

## BancoAcred 1.0.5 (b14)

El número **b14** indica la decimocuarta compilación dentro de la versión 1.0.5.

- **Recomendar a un amigo**: nueva tarjeta en la ayuda que pide el correo de tu amigo y abre una invitación con el enlace de descarga de GitHub y los pasos para instalar el APK.
- **Descargar desde «¡Todo actualizado!»**: junto a **Aceptar** hay un botón **Descargar** que abre la última versión publicada, útil para instalarla en otro teléfono.
- **Corregido el teclado que aparecía solo** al abrir «Recomendar a un amigo»: ahora se muestra únicamente al tocar el campo, que queda con el cursor listo.
- **Descarga reutilizable**: **Descargar** en «¡Todo actualizado!» abre el mismo modal de descarga del aviso de actualización, con progreso e instalación.
- Incluye todo lo de **b13**: contenido visible en la ayuda, tema aplicado, secciones desplegables, correo y teléfonos de soporte.

## BancoAcred 1.0.5 (b13)

El número **b13** indica la decimotercera compilación dentro de la versión 1.0.5.

- **La ayuda ya muestra todo el contenido en el teléfono**: se corrigió un ancho de cero que dejaba las preguntas y respuestas en blanco.
- **El centro de ayuda respeta el tema elegido**: fondo, bordes, textos, iconos, buscador y tarjetas cambian con el tema **Oscuro** (verde) o **Azul**.
- **Las secciones se eligen con un desplegable**: al tocar el selector superior se abre la lista completa (Inicio, Guía, Funciones, Problemas, Seguridad y Copias) con su marca de selección, en lugar de desplazar píldoras horizontalmente.
- El modal mantiene la pantalla completa en el teléfono y la ventana flotante en tablet/escritorio.
- **Contacto directo en la ayuda**: la tarjeta «¿Necesitas ayuda?» muestra el correo **kakycu@gmail.com** y los teléfonos **+53 59860773** (personal móvil y WhatsApp) y **+53 32 415418** (hogar). Al tocar el correo se abre un mensaje ya redactado con la versión, la compilación, el dispositivo y la fecha; los teléfonos abren el marcador.
- **Recomendar a un amigo**: la ayuda incluye una tarjeta que pide el correo del amigo y abre una invitación con el enlace de descarga de GitHub y los pasos para instalar el APK.
- **Descargar desde «¡Todo actualizado!»**: junto a **Aceptar** hay un botón **Descargar** que abre la última versión publicada en GitHub, útil para instalarla en otro teléfono.

## BancoAcred 1.0.5 (b12)

El número **b12** indica la duodécima compilación dentro de la versión 1.0.5.

- **Pie del menú lateral siempre al final**: el nombre de la app y la pastilla de versión quedan pegados al borde inferior real de la pantalla, con el fondo llegando hasta el final y el texto por encima de la barra de gestos.
- La posición se recalcula con las barras reales de cada teléfono (**estado, navegación y notch**) y al girar la pantalla, en lugar de usar una altura fija del sistema que dejaba el pie flotando o tapado según el dispositivo.
- En horizontal el panel se separa del notch para que el contenido no quede recortado.
- **Centro de ayuda pensado para el teléfono**: pantalla completa, pestañas deslizables en lugar del riel de escritorio, botones y textos más cómodos y todo el ancho aprovechado.
- **Nuevas respuestas y sección de copias**: uso sin Internet, avisos, paginación, lupa flotante, formatos de exportación, actualizaciones, teclado, pérdida del teléfono y cómo crear, restaurar, fusionar y mover una copia de seguridad.
- Incluye todo lo de **b9**: centro de ayuda, deslizamiento entre pestañas, nombre del trabajador en el PDF y **EXPORTAR** sin archivos fantasma.

## BancoAcred 1.0.5 (b9)

El número **b9** indica la novena compilación dentro de la versión 1.0.5.

- **Centro de ayuda**: el menú lateral estrena la opción **AYUDA**, que abre un modal con guía general, funciones, solución de problemas y seguridad, buscador y preguntas frecuentes.
- Explica cómo usar **Trabajadores**, **Acreditaciones**, **EXPORTAR**, **IMPORTAR DATOS** y **ELIMINAR DATOS**, además de consejos para guardar archivos en Android 9 o anterior y para hacer copias de seguridad.
- Incluye todo lo de **b8**: deslizamiento entre pestañas en bucle y el nombre del trabajador en el PDF de acreditación.

## BancoAcred 1.0.5 (b8)

Esta es la versión más reciente. El número **b8** indica la octava compilación dentro de la versión 1.0.5.

- **Desliza para cambiar de pestaña**: desliza el dedo a la izquierda o a la derecha en cualquier parte de la pantalla y pasa por **Trabajadores → Acreditaciones → Exportar → Trabajadores**, en bucle.
- El gesto no cambia de pestaña mientras estás en **Acreditar todos los trabajadores** ni con el menú lateral abierto.
- El **PDF de acreditación** ya trae el **nombre y apellidos** de cada trabajador, buscado por carné de identidad y, si no aparece, por número de cuenta.
- Incluye todo lo de **b7**: **MARCAR TODO** con color distinto a **COMPARTIR** y el subtítulo **OPERACIONES** del menú lateral.

## BancoAcred 1.0.5 (b7)

El número **b7** indica la séptima compilación dentro de la versión 1.0.5.

- **MARCAR TODO** y **COMPARTIR** ya no se ven del mismo color en la barra de selección de **EXPORTAR**: **MARCAR TODO** toma el acento del tema contrario (verde en **AZUL**, azul en **OSCURO**).
- El **menú lateral** tiene el subtítulo **OPERACIONES** sobre **Trabajadores** y **Acreditaciones**.
- Incluye todo lo de **b6**: lista de archivos generados sin filas fantasma y borrado real de los archivos guardados.

## BancoAcred 1.0.5 (b6)

El número **b6** indica la sexta compilación dentro de la versión 1.0.5.

- **Sin archivos fantasma**: la lista de **archivos generados** de **EXPORTAR** ya solo muestra archivos que existen y con su nombre real. Si el sistema guardaba `nomina_1.zip`, ya no aparece una fila falsa con `nomina.zip`.
- Los registros antiguos se **corrigen solos** al abrir la pestaña, y **Borrar** elimina de verdad el archivo guardado en el teléfono y sus registros repetidos.
- Dos archivos con el **mismo nombre en carpetas distintas** ya se ven como filas separadas.
- Incluye todo lo de **b5**: lupa arrastrable, sin teclado automático y pie del menú lateral con comparación de versiones.

## BancoAcred 1.0.5 (b5)

Esta es la versión más reciente. El número **b5** indica la quinta compilación dentro de la versión 1.0.5.

- **Lupa arrastrable**: el botón flotante con lupa de **Acreditar todos los trabajadores** se puede mover hacia arriba o hacia abajo para que no tape la fila que estás revisando; un toque sigue abriendo el buscador.
- **Sin teclado automático**: al entrar a **Trabajadores** o **Acreditaciones** el teclado ya no aparece solo; se abre únicamente cuando tocas un campo.
- **Pie del menú lateral con comparación de versiones**: toca el nombre de la app o la pastilla de la versión y verás la versión **instalada** frente a la **publicada**, con el estado **Al Día** o **Desactualizada** y el botón para actualizar.
- Incluye todo lo de **b4**: **Cerrar con confirmación** en el splash, **Acreditar todos** desplazable completo, pestañas ocultas en horizontal, buscador flotante y menú lateral que cambia con el tema.

## BancoAcred 1.0.5 (b4)

Esta es la versión más reciente. El número **b4** indica la cuarta compilación dentro de la versión 1.0.5.

- **Cerrar con confirmación**: el botón **Cerrar** del splash abre un modal que pregunta si de verdad deseas cerrar la aplicación, con su nombre y su versión.
- El modal tiene el diseño azul oscuro del modelo: tarjeta con degradado, línea roja, icono de apagado con halo animado y botones **Cancelar** / **Cerrar**.
- Se cierra con la **X**, tocando fuera de la tarjeta o con el botón **atrás**; el fondo se oscurece y se desenfoca en Android 12 o superior.
- **Acreditar todos los trabajadores** se desplaza completo: la ayuda, el orden, el filtro, la búsqueda, el título y **Volver** van con la lista, y solo **Guardar/Cancelar** quedan fijos, para que se vean todos los importes también en pantallas pequeñas como el Samsung S23 o con el teléfono girado.
- Al girar el teléfono se conserva la pantalla y lo que ya se había escrito.
- En horizontal se ocultan las pestañas superiores para ganar altura; siguen en el menú lateral.
- **Acreditar todos los trabajadores** tiene un botón flotante con lupa que despliega un buscador hacia la izquierda.
- La imagen del menú lateral cambia con el tema: azul marino en AZUL y gris grafito en OSCURO.
- Incluye todo lo de **b3**: **Acreditar todos los trabajadores** como pantalla completa con cabecera fija, teclado que no tapa los botones y splash con los botones **Entrar** y **Cerrar** pegados a los bordes.
- El historial completo está en **CHANGELOG.md**.

BancoAcred sirve para registrar trabajadores y preparar los archivos de acreditación que pide el banco. Puedes guardarlos en los formatos habituales, imprimir los reportes, compartir los archivos y comprobar actualizaciones desde la propia aplicación.

Para instalar, descarga **Visiones-BancoAcred.apk** y ábrelo en tu teléfono con Android 6.0 o superior.
