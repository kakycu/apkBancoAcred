package com.visiones.apknom;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.Dialog;
import android.app.DownloadManager;
import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.PixelFormat;
import android.graphics.RadialGradient;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.PorterDuff;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.CancellationSignal;
import android.os.Environment;
import android.os.Looper;
import android.os.ParcelFileDescriptor;
import android.print.PageRange;
import android.print.PrintAttributes;
import android.print.PrintDocumentAdapter;
import android.print.PrintDocumentInfo;
import android.print.PrintManager;
import android.text.InputFilter;
import android.text.Spannable;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.SpannableStringBuilder;
import android.text.TextWatcher;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.text.method.DigitsKeyListener;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.GestureDetector;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.provider.DocumentsContract;
import android.provider.MediaStore;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.PopupWindow;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import com.visiones.apknom.DbHelper.Acreditacion;
import com.visiones.apknom.DbHelper.Trabajador;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

public class MainActivity extends Activity {

    private DbHelper db;
    private LinearLayout raiz;
    private FrameLayout contenido;
    private Button navTrabajadores;
    private Button navAcreditaciones;
    private Button navExportar;
    private LinearLayout barraNavegacion;
    // Tema activo: la cabecera del menú lateral cambia de tono con él.
    private boolean temaAzul = true;
    private int pantalla = 0;
    /**
     * Filas de la acreditación temporal (Pagos y Transferencias). Solo viven en
     * memoria: no se guardan en la base de datos ni en ningún archivo salvo que
     * el usuario exporte el PDF.
     */
    private final List<Acreditacion> filasTemporales = new ArrayList<Acreditacion>();
    /** Fila temporal que debe recibir el cursor al repintar la tabla (-1 = ninguna). */
    private int filaEnfocarTemporal = -1;

    // Domiciliación de Tarjetas
    private final Set<Long> seleccionDomiciliacion = new HashSet<Long>();
    // Filas manuales de «Domiciliar Otros» (no se guardan en la base de datos).
    private final List<Trabajador> filasDomiciliacionOtros = new ArrayList<Trabajador>();
    private int filaEnfocarDomOtros = -1;
    private String busquedaDomiciliacion = "";
    private int filtroDatosDomiciliacion = 0;   // 0 todos, 1 listos, 2 incompletos
    private int filtroCuentaDomiciliacion = 0;  // 0 todas, 1 con cuenta, 2 sin cuenta
    /** Detector de los deslizamientos horizontales que cambian de pestaña. */
    private GestureDetector gestosDeslizar;
    private boolean acreditacionRapida = false;
    // Se ejecuta cuando cambia el alto ocupado por el teclado (acreditación rápida).
    private Runnable alCambiarInsetTeclado;
    private int altoTecladoActual = 0;

    // Estado de búsquedas y filtros (se conserva al volver de editar)
    private String busquedaTrabajadores = "";
    private String busquedaAcreditaciones = "";
    private int filtroCuentaAcreditaciones = 0;
    private int rangoImporteAcreditaciones = 0;
    private int filtroCuentaTrabajadores = 0;      // 0 todas, 1 14, 2 16, 3 sin cuenta
    private int filtroAcreditacionTrabajadores = 0; // 0 todos, 1 con, 2 sin acreditación

    // Orden por columna: al tocar el título se ordena por ese campo; otro toque invierte.
    private int columnaOrdenTrabajadores = 0;
    private boolean ascTrabajadores = true;
    private int columnaOrdenAcreditaciones = 0;
    private boolean ascAcreditaciones = true;

    private static final String[] FILTRO_CUENTA = {
            "Todas las cuentas", "Cuenta 14 dígitos", "Cuenta 16 dígitos", "Sin cuenta"
    };
    private static final String[] FILTRO_ACREDITACION = {
            "Todos los trabajadores", "Con acreditación", "Sin acreditación"
    };
    private static final String[] RANGO_IMPORTE = {
            "Todos los importes", "Hasta 1000.00", "1000.01 a 3000.00", "Más de 3000.00"
    };

    /** Enlaces públicos del proyecto, usados al recomendar y en «Todo actualizado». */
    private static final String URL_DESCARGA_APK =
            "https://github.com/kakycu/apkBancoAcred/releases/latest/download/Visiones-BancoAcred.apk";
    private static final String URL_PROYECTO = "https://github.com/kakycu/apkBancoAcred";

    // Paleta activa (se carga desde Tema antes de construir la interfaz).
    private int FONDO = 0xFF202020;
    private int PANEL = 0xFF2B2B2B;
    private int BORDE = 0xFF3B3B3B;
    private int ACENTO = 0xFF198754;
    private int ACENTO_SUAVE = 0xFF146C43;
    // Acento del tema contrario: azul (#2F9BFF) en OSCURO, verde (#198754) en AZUL.
    private int ACENTO_INVERSO = 0xFF2F9BFF;
    private int PELIGRO = 0xFFC42B1C;
    private int TEXTO = 0xFFF3F3F3;
    private int TEXTO_SUAVE = 0xFFB8C4D0;
    private int BARRA = 0xFF333333;

    // Avisos y botones especiales siguen el acento del tema:
    // verdes en OSCURO, azul original en AZUL. El rojo es para errores y eliminaciones.
    private int BS_PRIMARY;
    private int BS_SUCCESS;
    private static final int BS_DANGER = 0xFFDC3545;
    private static final int NARANJA_QUEMADO = 0xFFC05621;
    // Textos de avisos/eliminación en amarillo y botón de acreditación en amarillo quemado.
    private static final int AMARILLO_AVISO = 0xFFFFD43B;
    // Amarillo brillante y visible para cantidades/etiquetas de la pantalla EXPORTAR.
    private static final int AMARILLO_VISIBLE = 0xFFFFD43B;
    private static final int AMARILLO_QUEMADO = 0xFFA67C00;
    // Rojo sangre oscuro fijo para CREAR DATOS DE EJEMPLO en ambos temas.
    private static final int ROJO_SANGRE_OSCURO = 0xFF780606;
    private int BS_INFO;
    private int COLOR_BLUETOOTH;

    // Colores del sidebar: el modelo en OSCURO y la paleta azul en AZUL.
    private int SIDEBAR_FONDO = 0xFF20202E;
    private int SIDEBAR_ESTADO = 0xFF1A1A26;
    private int SIDEBAR_SELECTOR = 0xFF1A1A26;
    private int SIDEBAR_SECCION = 0xFF8A8AA0;
    private int SIDEBAR_VERSION = 0xFF90CAF9;
    private int SIDEBAR_VERSION_FONDO = 0x1A90CAF9;
    private int SB_CAB_INICIO = 0xFF0D1B2A;
    private int SB_CAB_MEDIO = 0xFF1B3A5C;
    private int SB_CAB_FIN = 0xFF1E88E5;
    private int SB_MONTE1_INI = 0xBF2A5F8F;
    private int SB_MONTE1_FIN = 0xBF12304F;
    private int SB_MONTE2_INI = 0xFF1E4E7A;
    private int SB_MONTE2_FIN = 0xFF0A1F33;
    private int SB_OLA = 0x8C1E88E5;

    private static final int REQ_IMPORT_TRABAJADORES = 2001;
    private static final int REQ_IMPORT_ACREDITACIONES = 2002;
    private static final int REQ_GUARDAR = 2003;
    private static final int REQ_IMPORT_BASE_DATOS = 2004;
    private static final int REQ_CRC_ARCHIVO = 2005;
    private static final int REQ_CRC_TXT = 2006;
    private static final String PREFS_EXPORTADOS = "visiones_exportados";
    private static final String CARPETA_EXPORTACION = "BancoAcred";

    private byte[] pendienteDatos;
    private String pendienteNombre;
    private boolean pendienteCrc;
    private String pendienteCrcTxtCodigo;
    private String pendienteCrcTxtDbf;
    private String pendienteCrcTxtNombre;
    private CrcGeneradorUi crcUi;
    private Dialog crcOverlayDialog;
    // Formato elegido en EXPORTAR; se conserva al reconstruir la pantalla tras guardar.
    private int formatoExportarSeleccionado = Exporters.FMT_DBF_V1;
    private final Set<String> seleccionArchivos = new HashSet<String>();
    private boolean seleccionandoArchivos = false;
    private LinearLayout botonesBarraExportar;
    private TextView etiquetaBotonesBarraExportar;
    private Runnable accionPendienteMenu;
    private Dialog menuDialog;
    private boolean cambiandoTema = false;
    private boolean reabrirMenuTrasTema = false;
    private Bitmap logoRecortadoCache;

    private boolean seleccionandoTrabajadores = false;
    private final Set<Long> seleccionTrabajadores = new HashSet<>();
    private int paginaTrabajadores = 0;
    private static final int FILAS_POR_PAGINA = 10;
    private boolean seleccionandoAcreditaciones = false;
    private final Set<Long> seleccionAcreditaciones = new HashSet<>();
    private int paginaAcreditaciones = 0;
    // Marcas a conservar cuando Android recrea la actividad (cambio de tema).
    private boolean restaurarSeleccionTrabajadores = false;
    private boolean restaurarSeleccionAcreditaciones = false;
    // Input de búsqueda de la pestaña activa; se enfoca al tocar TRABAJADORES o ACREDITACIONES.
    private EditText campoBusqueda;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(android.R.style.Theme_Material_NoActionBar);
        super.onCreate(savedInstanceState);
        reabrirMenuTrasTema = savedInstanceState != null
                && savedInstanceState.getBoolean("reabrir_menu_tema", false);
        // Al recrear por cambio de tema no se repite la comprobación de
        // actualizaciones del primer arranque.
        if (reabrirMenuTrasTema) chequeoAlEntrarHecho = true;
        // Android 15/16 puede forzar edge-to-edge: se pide que se respeten las
        // barras y, además, se aplican los insets reales al layout raíz.
        InsetsSistema.preparar(getWindow());
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);

        Tema.Paleta paleta = Tema.paleta(this);
        FONDO = paleta.fondo;
        PANEL = paleta.panel;
        BORDE = paleta.borde;
        ACENTO = paleta.acento;
        ACENTO_SUAVE = paleta.acentoSuave;
        ACENTO_INVERSO = Tema.esAzul(this) ? 0xFF198754 : 0xFF2F9BFF;
        PELIGRO = paleta.peligro;
        TEXTO = paleta.texto;
        TEXTO_SUAVE = paleta.textoSuave;
        BARRA = paleta.barra;
        BS_PRIMARY = ACENTO;
        BS_SUCCESS = ACENTO;
        BS_INFO = ACENTO_SUAVE;
        // Bluetooth conserva el azul del tema AZUL en ambos temas.
        COLOR_BLUETOOTH = 0xFF2F9BFF;

        boolean azul = Tema.esAzul(this);
        temaAzul = azul;
        SIDEBAR_FONDO = azul ? 0xFF0D2038 : 0xFF20202E;
        SIDEBAR_ESTADO = azul ? 0xFF09162B : 0xFF1A1A26;
        SIDEBAR_SELECTOR = azul ? 0xFF0B2A4A : 0xFF1A1A26;
        SIDEBAR_SECCION = azul ? 0xFF9FC3E8 : 0xFF8A8AA0;
        SIDEBAR_VERSION = azul ? 0xFFB9DCFF : 0xFF90CAF9;
        SIDEBAR_VERSION_FONDO = azul ? 0x1A2F9BFF : 0x1A90CAF9;
        SB_CAB_INICIO = azul ? 0xFF061226 : 0xFF14141C;
        SB_CAB_MEDIO = azul ? 0xFF0E2E53 : 0xFF262632;
        SB_CAB_FIN = azul ? 0xFF2F9BFF : 0xFF3D3D4C;
        SB_MONTE1_INI = azul ? 0xBF175A96 : 0xBF3A3A48;
        SB_MONTE1_FIN = azul ? 0xBF0E2E53 : 0xBF1E1E28;
        SB_MONTE2_INI = azul ? 0xFF0B2440 : 0xFF23232E;
        SB_MONTE2_FIN = azul ? 0xFF12395E : 0xFF121218;
        SB_OLA = azul ? 0x8C2F9BFF : 0x8C8A8AA0;

        aplicarStatusBar();

        db = new DbHelper(this);

        raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setBackgroundColor(FONDO);
        // El padding de las barras lo aplica InsetsSistema.respetar(raiz) con
        // las medidas reales; sumarlo aquí duplicaría la barra de navegación.
        raiz.setPadding(0, 0, 0, 0);

        LinearLayout cabecera = new LinearLayout(this);
        cabecera.setOrientation(LinearLayout.HORIZONTAL);
        cabecera.setGravity(Gravity.CENTER_VERTICAL);
        cabecera.setBackgroundColor(PANEL);
        cabecera.setPadding(dp(12), dp(10), dp(12), dp(10));

        ImageButton menu = new ImageButton(this);
        menu.setImageResource(drawableId("fa_bars"));
        menu.setColorFilter(Color.WHITE);
        menu.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        menu.setPadding(dp(8), dp(8), dp(8), dp(8));
        menu.setContentDescription("Abrir menú");
        menu.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { mostrarMenu(); }
        });
        efectoPresionado(menu);
        cabecera.addView(menu, new LinearLayout.LayoutParams(dp(42), dp(42)));

        ImageView logo = new ImageView(this);
        logo.setImageResource(drawableId("app_icon"));
        logo.setAdjustViewBounds(true);
        logo.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lpLogo = new LinearLayout.LayoutParams(dp(34), dp(34));
        lpLogo.leftMargin = dp(10);
        cabecera.addView(logo, lpLogo);

        TextView titulo = new TextView(this);
        titulo.setText("  BancoAcred v" + AppInfo.version(this));
        titulo.setTextSize(21);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(TEXTO);
        titulo.setPadding(dp(10), 0, dp(8), 0);
        cabecera.addView(titulo, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageButton cerrar = botonSalida(0xFFFF6B75, new View.OnClickListener() {
            @Override public void onClick(View v) { confirmarSalida(); }
        });
        cabecera.addView(cerrar, new LinearLayout.LayoutParams(dp(36), dp(36)));
        raiz.addView(cabecera, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        View lineaAcento = new View(this);
        lineaAcento.setBackgroundColor(ACENTO);
        raiz.addView(lineaAcento, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3)));

        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setBackgroundColor(FONDO);
        barra.setPadding(dp(10), dp(10), dp(10), dp(6));

        navTrabajadores = boton("Trabajadores", new View.OnClickListener() {
            @Override public void onClick(View v) {
                mostrarTrabajadores();
                enfocarBusqueda();
            }
        });
        navAcreditaciones = boton("Acreditaciones", new View.OnClickListener() {
            @Override public void onClick(View v) {
                mostrarAcreditaciones();
                enfocarBusqueda();
            }
        });
        navExportar = boton("Exportar", new View.OnClickListener() {
            @Override public void onClick(View v) { mostrarExportar(); }
        });
        LinearLayout.LayoutParams bp = new LinearLayout.LayoutParams(0,
                dp(62), 1f);
        bp.setMargins(dp(3), 0, dp(3), 0);
        barra.addView(navTrabajadores, bp);
        barra.addView(navAcreditaciones, bp);
        barra.addView(navExportar, bp);
        raiz.addView(barra, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        barraNavegacion = barra;
        actualizarTabsVisibles();

        contenido = new FrameLayout(this);
        contenido.setBackgroundColor(FONDO);
        raiz.addView(contenido, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(raiz);
        InsetsSistema.respetar(raiz);
        // Restaurar estado de domiciliación si se recreó (p. ej. cambio de tema).
        if (savedInstanceState != null) {
            seleccionDomiciliacion.clear();
            long[] sel = savedInstanceState.getLongArray("selDom");
            if (sel != null) for (long id : sel) seleccionDomiciliacion.add(id);
            busquedaDomiciliacion = savedInstanceState.getString("busqDom", busquedaDomiciliacion);
            filtroDatosDomiciliacion = savedInstanceState.getInt("filtroDatosDom", filtroDatosDomiciliacion);
            filtroCuentaDomiciliacion = savedInstanceState.getInt("filtroCuentaDom", filtroCuentaDomiciliacion);

            // Las marcas de las tablas también sobreviven al cambio de tema.
            seleccionTrabajadores.clear();
            long[] selT = savedInstanceState.getLongArray("selTrab");
            if (selT != null) for (long id : selT) seleccionTrabajadores.add(id);
            seleccionandoTrabajadores = savedInstanceState.getBoolean("selTrabMode", false)
                    && !seleccionTrabajadores.isEmpty();
            restaurarSeleccionTrabajadores = seleccionandoTrabajadores;

            seleccionAcreditaciones.clear();
            long[] selA = savedInstanceState.getLongArray("selAcr");
            if (selA != null) for (long id : selA) seleccionAcreditaciones.add(id);
            seleccionandoAcreditaciones = savedInstanceState.getBoolean("selAcrMode", false)
                    && !seleccionAcreditaciones.isEmpty();
            restaurarSeleccionAcreditaciones = seleccionandoAcreditaciones;
        }
        int pantallaRestaurar = (savedInstanceState != null) ? savedInstanceState.getInt("pantalla", 0) : 0;
        if (pantallaRestaurar == 5) mostrarDomiciliacionOtros();
        else if (pantallaRestaurar == 4) mostrarDomiciliacionTarjetas();
        else if (pantallaRestaurar == 3) mostrarAcreditacionTemporal();
        else if (pantallaRestaurar == 1) mostrarAcreditaciones();
        else if (pantallaRestaurar == 2) mostrarExportar();
        else mostrarTrabajadores();
        if (reabrirMenuTrasTema) {
            reabrirMenuTrasTema = false;
            contenido.post(new Runnable() {
                @Override public void run() { mostrarMenu(); }
            });
        } else {
            // Al entrar desde el splash ya estamos en TRABAJADORES: dejar el cursor en buscar.
            enfocarBusqueda();
        }

        // Al entrar en la app (después del splash) se busca una versión nueva.
        // La comprobación se hace en onResume: onCreate puede recibir un estado
        // restaurado y saltarse el aviso en las reaperturas.
    }

    /**
     * Comprueba actualizaciones al entrar en la aplicación. Se ejecuta después de
     * pulsar ENTRAR en el splash y también cuando Android reabre la actividad con
     * estado guardado, caso que antes quedaba sin comprobar.
     */
    @Override
    protected void onResume() {
        super.onResume();
        if (contenido == null) return;
        if (!chequeoAlEntrarHecho) {
            chequeoAlEntrarHecho = true;
            if (AccesoDirecto.debePreguntar(this)) {
                // Primera entrada: se pide el acceso directo antes de comprobar
                // actualizaciones, para que los dos modales no se pisen.
                contenido.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (!isFinishing() && !isDestroyed()) mostrarDialogoAccesoDirecto();
                    }
                }, 600);
            } else {
                // Pequeña espera para que la ventana esté lista y el diálogo pueda mostrarse.
                contenido.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (!isFinishing() && !isDestroyed()) comprobarActualizacionAlEntrar();
                    }
                }, 800);
            }
        } else if (ultimaConsultaMs > 0
                && System.currentTimeMillis() - ultimaConsultaMs
                > 6L * 60L * 60L * 1000L) {
            // Sesiones muy largas: se vuelve a comprobar cada 6 horas.
            comprobarActualizacion();
        }
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        if (reabrirMenuTrasTema) outState.putBoolean("reabrir_menu_tema", true);
        outState.putInt("pantalla", pantalla);
        long[] sel = new long[seleccionDomiciliacion.size()];
        int i = 0;
        for (long id : seleccionDomiciliacion) sel[i++] = id;
        outState.putLongArray("selDom", sel);
        outState.putString("busqDom", busquedaDomiciliacion);
        outState.putInt("filtroDatosDom", filtroDatosDomiciliacion);
        outState.putInt("filtroCuentaDom", filtroCuentaDomiciliacion);

        outState.putBoolean("selTrabMode", seleccionandoTrabajadores);
        long[] selT = new long[seleccionTrabajadores.size()];
        int s = 0;
        for (long id : seleccionTrabajadores) selT[s++] = id;
        outState.putLongArray("selTrab", selT);

        outState.putBoolean("selAcrMode", seleccionandoAcreditaciones);
        long[] selA = new long[seleccionAcreditaciones.size()];
        int t = 0;
        for (long id : seleccionAcreditaciones) selA[t++] = id;
        outState.putLongArray("selAcr", selA);
    }

    /**
     * La actividad no se recrea al girar (configChanges en el manifiesto), así que
     * aquí se ocultan las pestañas superiores en horizontal para ganar altura.
     */
    @Override
    public void onConfigurationChanged(android.content.res.Configuration nueva) {
        super.onConfigurationChanged(nueva);
        actualizarTabsVisibles();
    }

    /** En horizontal las pestañas se ocultan; las opciones siguen en el menú. */
    private void actualizarTabsVisibles() {
        if (barraNavegacion == null) return;
        boolean horizontal = getResources().getConfiguration().orientation
                == android.content.res.Configuration.ORIENTATION_LANDSCAPE;
        barraNavegacion.setVisibility(horizontal ? View.GONE : View.VISIBLE);
    }

    /** Deja el cursor en la búsqueda al cambiar de pestaña, sin abrir el teclado. */
    private void enfocarBusqueda() {
        if (campoBusqueda == null) return;
        campoBusqueda.post(new Runnable() {
            @Override public void run() {
                if (!campoBusqueda.isEnabled() || !campoBusqueda.isFocusable()) return;
                campoBusqueda.requestFocus();
                campoBusqueda.setSelection(campoBusqueda.length());
            }
        });
    }

    /** Enfoca el primer campo editable y despliega el teclado (formularios y listas). */
    private void enfocarCampo(final View campo) {
        if (campo == null) return;
        campo.post(new Runnable() {
            @Override public void run() {
                if (!campo.isEnabled() || !campo.isFocusable()) return;
                campo.requestFocus();
                if (campo instanceof EditText) {
                    EditText texto = (EditText) campo;
                    texto.setSelection(texto.length());
                }
                InputMethodManager teclado = (InputMethodManager)
                        getSystemService(Context.INPUT_METHOD_SERVICE);
                if (teclado != null) {
                    teclado.showSoftInput(campo, InputMethodManager.SHOW_IMPLICIT);
                }
            }
        });
    }

    private static int compararTexto(String a, String b) {
        String va = a == null ? "" : a;
        String vb = b == null ? "" : b;
        return va.compareToIgnoreCase(vb);
    }

    private static BigDecimal importeDe(EditText campo) {
        String texto = campo.getText().toString().trim();
        if (texto.isEmpty()) return BigDecimal.ZERO;
        try {
            return new BigDecimal(texto);
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }

    // ------------------------------------------------------------------
    // Aviso de actualización y de falta de conexión
    // ------------------------------------------------------------------

    private boolean consultaEnCurso = false;
    private DownloadManager gestorDescargas;
    private long idDescargaActiva = -1L;
    /** Modal de espera mientras el pie del menú consulta actualizaciones. */
    private Dialog dialogoEsperaActualizacion;
    /** Si se pidió «Buscar Actualizaciones» mientras ya había una consulta en curso. */
    private boolean avisarAlTerminarConsulta = false;
    /** Evita repetir la comprobación cada vez que se vuelve de otra pantalla. */
    private boolean chequeoAlEntrarHecho = false;
    private long ultimaConsultaMs = 0L;
    /** Última versión publicada consultada, reutilizada por el botón «Descargar». */
    private Actualizaciones.Info ultimaVersionConsultada;
    /** Release cuyo APK se está ofreciendo instalar, para no intentar un downgrade. */
    private Actualizaciones.Info infoDescargada;

    /** Cancela la descarga en curso y avisa al usuario. */
    private void cancelarDescargaActiva() {
        if (idDescargaActiva >= 0 && gestorDescargas != null) {
            gestorDescargas.remove(idDescargaActiva);
        }
        idDescargaActiva = -1L;
        aviso("Descarga cancelada");
    }

    /** Consulta la última Release al entrar en la app (sin aviso si ya está al día). */
    private void comprobarActualizacion() {
        comprobarActualizacion(false);
    }

    /**
     * Comprobación automática al entrar desde el splash: muestra el modal de
     * espera para que se vea que está comprobando y, al terminar, solo
     * interrumpe si hay una versión nueva o falla la conexión.
     */
    private void comprobarActualizacionAlEntrar() {
        if (consultaEnCurso) return;
        consultaEnCurso = true;
        ultimaConsultaMs = System.currentTimeMillis();
        mostrarEsperaActualizacion();
        Actualizaciones.buscar(this, new Actualizaciones.Listener() {
            @Override public void alTerminar(Actualizaciones.Resultado resultado) {
                consultaEnCurso = false;
                cerrarEsperaActualizacion();
                android.util.Log.i("BancoAcred", "Actualizaciones al entrar: " + resultado.estado
                        + (resultado.info == null ? "" : " " + resultado.info.etiqueta));
                if (isFinishing() || isDestroyed()) return;
                if (resultado.info != null) ultimaVersionConsultada = resultado.info;
                switch (resultado.estado) {
                    case ACTUALIZACION:
                        mostrarDialogoActualizacion(resultado.info);
                        break;
                    case SIN_CONEXION:
                        mostrarDialogoSinConexion();
                        break;
                    default:
                        break;
                }
            }
        });
    }

    /** Consulta la última Release; desde el botón «Buscar Actualizaciones» avisa si está al día. */
    private void comprobarActualizacion(final boolean avisarSiAlDia) {
        if (consultaEnCurso) {
            if (avisarSiAlDia) {
                // Ya hay una consulta en marcha: se muestra la espera y, al
                // terminar, se avisa también si la app está al día.
                avisarAlTerminarConsulta = true;
                mostrarEsperaActualizacion();
            }
            return;
        }
        consultaEnCurso = true;
        ultimaConsultaMs = System.currentTimeMillis();
        if (avisarSiAlDia) mostrarEsperaActualizacion();
        Actualizaciones.buscar(this, new Actualizaciones.Listener() {
            @Override public void alTerminar(Actualizaciones.Resultado resultado) {
                consultaEnCurso = false;
                boolean avisar = avisarSiAlDia || avisarAlTerminarConsulta;
                avisarAlTerminarConsulta = false;
                cerrarEsperaActualizacion();
                android.util.Log.i("BancoAcred", "Actualizaciones: " + resultado.estado
                        + (resultado.info == null ? "" : " " + resultado.info.etiqueta));
                if (isFinishing() || isDestroyed()) return;
                if (resultado.info != null) ultimaVersionConsultada = resultado.info;
                switch (resultado.estado) {
                    case ACTUALIZACION:
                        mostrarDialogoActualizacion(resultado.info);
                        break;
                    case SIN_ACTUALIZACION:
                        if (avisar) mostrarDialogoActualizado();
                        break;
                    case SIN_CONEXION:
                        mostrarDialogoSinConexion();
                        break;
                    default:
                        break;
                }
            }
        });
    }

    /** Modal «todo actualizado»: tarjeta clara, check animado y confeti detrás (réplica del diseño HTML). */
    private void mostrarDialogoActualizado() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        // Fondo a pantalla completa: el confeti cubre la pantalla por detrás de la tarjeta.
        final FrameLayout overlay = new FrameLayout(this);
        overlay.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        final ConfetiVista confeti = new ConfetiVista(this);
        confeti.setClickable(false);
        confeti.setElevation(dp(40)); // por encima de la elevación 24 dp de la tarjeta

        final List<Animator> animaciones = new ArrayList<Animator>();

        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        tarjeta.setClickable(true); // un toque en la tarjeta no cierra el modal
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(Color.WHITE);
        fondo.setCornerRadius(dp(14));
        tarjeta.setBackground(fondo);
        tarjeta.setElevation(dp(24));
        tarjeta.setAlpha(0f);
        tarjeta.setScaleX(0.85f);
        tarjeta.setScaleY(0.85f);
        tarjeta.setTranslationY(dp(20));

        // Barra de título oscura con degradado.
        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fondoBarra = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFF2C2C3E, 0xFF1E1E2F});
        barra.setBackground(fondoBarra);
        barra.setPadding(dp(14), dp(10), dp(10), dp(10));
        tarjeta.addView(barra, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView iconoBarra = new ImageView(this);
        iconoBarra.setImageResource(drawableId("app_icon"));
        iconoBarra.setScaleType(ImageView.ScaleType.FIT_CENTER);
        barra.addView(iconoBarra, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView tituloBarra = new TextView(this);
        tituloBarra.setText("BancoAcred");
        tituloBarra.setTextSize(14);
        tituloBarra.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloBarra.setTextColor(Color.WHITE);
        tituloBarra.setLetterSpacing(0.3f);
        tituloBarra.setSingleLine(true);
        LinearLayout.LayoutParams lpTituloBarra = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTituloBarra.leftMargin = dp(8);
        barra.addView(tituloBarra, lpTituloBarra);

        // Versión y compilación a la derecha del nombre, dentro de la misma barra.
        TextView versionBarra = new TextView(this);
        versionBarra.setText(AppInfo.etiquetaTitulo(this));
        versionBarra.setTextSize(11);
        versionBarra.setTypeface(null, android.graphics.Typeface.BOLD);
        versionBarra.setTextColor(0xFFB9B9C9);
        versionBarra.setSingleLine(true);
        LinearLayout.LayoutParams lpVersionBarra = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVersionBarra.rightMargin = dp(6);
        barra.addView(versionBarra, lpVersionBarra);

        final ImageButton cerrarX = new ImageButton(this);
        cerrarX.setImageResource(drawableId("fa_xmark"));
        cerrarX.setColorFilter(0xFFCCCCCC, PorterDuff.Mode.SRC_IN);
        cerrarX.setBackgroundColor(Color.TRANSPARENT);
        cerrarX.setPadding(dp(6), dp(6), dp(6), dp(6));
        cerrarX.setContentDescription("Cerrar");
        cerrarX.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    cerrarX.setColorFilter(0xFFE81123, PorterDuff.Mode.SRC_IN);
                } else if (e.getAction() == MotionEvent.ACTION_UP
                        || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    cerrarX.setColorFilter(0xFFCCCCCC, PorterDuff.Mode.SRC_IN);
                }
                return false;
            }
        });
        cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ObjectAnimator giro = ObjectAnimator.ofFloat(cerrarX, "rotation", 0f, 90f);
                giro.setDuration(200);
                giro.start();
                dialog.dismiss();
            }
        });
        barra.addView(cerrarX, new LinearLayout.LayoutParams(dp(28), dp(28)));

        // Cuerpo: icono animado, textos y distintivo de versión.
        LinearLayout cuerpo = new LinearLayout(this);
        cuerpo.setOrientation(LinearLayout.VERTICAL);
        cuerpo.setGravity(Gravity.CENTER_HORIZONTAL);
        cuerpo.setPadding(dp(24), dp(28), dp(24), dp(20));
        tarjeta.addView(cuerpo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final FrameLayout icono = new FrameLayout(this);
        icono.setElevation(dp(8)); // sombra del contenedor

        final View halo = new View(this);
        GradientDrawable aro = new GradientDrawable();
        aro.setShape(GradientDrawable.OVAL);
        aro.setStroke(dp(2), 0x804CAF50);
        halo.setBackground(aro);
        halo.setAlpha(0f);
        icono.addView(halo, new FrameLayout.LayoutParams(dp(96), dp(96), Gravity.CENTER));

        // El check se dibuja en el mismo Canvas que el círculo: nunca queda tapado.
        GradientDrawable circulo = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFF4CAF50, 0xFF2E7D32});
        circulo.setShape(GradientDrawable.OVAL);
        final TrazoCheck check = new TrazoCheck(this);
        check.setBackground(circulo);
        icono.addView(check, new FrameLayout.LayoutParams(dp(84), dp(84), Gravity.CENTER));

        LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(dp(96), dp(96));
        lpIcono.gravity = Gravity.CENTER_HORIZONTAL;
        cuerpo.addView(icono, lpIcono);

        TextView titulo = new TextView(this);
        titulo.setText("¡Todo actualizado!");
        titulo.setTextSize(20);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(0xFF1E1E2F);
        titulo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitulo.topMargin = dp(18);
        cuerpo.addView(titulo, lpTitulo);

        TextView descripcion = new TextView(this);
        String frase = "Tu versión de Visiones BancoAcred está actualizada.";
        SpannableString resaltado = new SpannableString(frase);
        int desde = frase.indexOf("Visiones BancoAcred");
        resaltado.setSpan(new ForegroundColorSpan(0xFF4CAF50), desde,
                desde + "Visiones BancoAcred".length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        resaltado.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), desde,
                desde + "Visiones BancoAcred".length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        descripcion.setText(resaltado);
        descripcion.setTextSize(14);
        descripcion.setTextColor(0xFF6B6B7B);
        descripcion.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpDesc = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDesc.topMargin = dp(8);
        cuerpo.addView(descripcion, lpDesc);

        TextView ultima = new TextView(this);
        ultima.setText("Tienes la última versión.");
        ultima.setTextSize(14);
        ultima.setTextColor(0xFF6B6B7B);
        ultima.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpUltima = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpUltima.topMargin = dp(4);
        cuerpo.addView(ultima, lpUltima);

        LinearLayout pildora = new LinearLayout(this);
        pildora.setOrientation(LinearLayout.HORIZONTAL);
        pildora.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fondoPildora = new GradientDrawable();
        fondoPildora.setColor(0xFFE8F5E9);
        fondoPildora.setCornerRadius(dp(100));
        pildora.setBackground(fondoPildora);
        pildora.setPadding(dp(10), dp(4), dp(10), dp(4));
        ImageView checkPildora = new ImageView(this);
        checkPildora.setImageResource(drawableId("ic_check_trazo"));
        checkPildora.setColorFilter(0xFF4CAF50, PorterDuff.Mode.SRC_IN);
        pildora.addView(checkPildora, new LinearLayout.LayoutParams(dp(13), dp(13)));
        TextView textoPildora = new TextView(this);
        textoPildora.setText("Versión " + AppInfo.version(this) + " — Última");
        textoPildora.setTextSize(12);
        textoPildora.setTypeface(null, android.graphics.Typeface.BOLD);
        textoPildora.setTextColor(0xFF4CAF50);
        LinearLayout.LayoutParams lpTextoPildora = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTextoPildora.leftMargin = dp(5);
        pildora.addView(textoPildora, lpTextoPildora);
        LinearLayout.LayoutParams lpPildora = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpPildora.gravity = Gravity.CENTER_HORIZONTAL;
        lpPildora.topMargin = dp(10);
        cuerpo.addView(pildora, lpPildora);

        // Pie: Descargar (contorno) y Aceptar (verde), lado a lado.
        LinearLayout pie = new LinearLayout(this);
        pie.setOrientation(LinearLayout.VERTICAL);
        pie.setPadding(dp(24), 0, dp(24), dp(24));
        tarjeta.addView(pie, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout filaBotones = new LinearLayout(this);
        filaBotones.setOrientation(LinearLayout.HORIZONTAL);
        pie.addView(filaBotones, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button descargar = new Button(this);
        descargar.setText("Descargar");
        descargar.setAllCaps(false);
        descargar.setTextSize(15);
        descargar.setTypeface(null, android.graphics.Typeface.BOLD);
        descargar.setTextColor(0xFF2E7D32);
        GradientDrawable fondoDescargar = new GradientDrawable();
        fondoDescargar.setColor(0xFFF1F8E9);
        fondoDescargar.setCornerRadius(dp(10));
        fondoDescargar.setStroke(dp(2), 0xFF4CAF50);
        descargar.setBackground(fondoDescargar);
        descargar.setElevation(dp(2));
        descargar.setPadding(dp(12), dp(13), dp(12), dp(13));
        descargar.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("fa_download"), 0xFF2E7D32), null, null, null);
        descargar.setCompoundDrawablePadding(dp(7));
        descargar.setContentDescription("Descargar la última versión desde GitHub");
        descargar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                descargarVersionPublicada();
            }
        });
        efectoPresionado(descargar);
        LinearLayout.LayoutParams lpDescargar = new LinearLayout.LayoutParams(0, dp(50), 1f);
        lpDescargar.rightMargin = dp(10);
        filaBotones.addView(descargar, lpDescargar);

        Button aceptar = new Button(this);
        aceptar.setText("Aceptar");
        aceptar.setAllCaps(false);
        aceptar.setTextSize(15);
        aceptar.setTypeface(null, android.graphics.Typeface.BOLD);
        aceptar.setTextColor(Color.WHITE);
        GradientDrawable fondoBoton = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFF4CAF50, 0xFF388E3C});
        fondoBoton.setCornerRadius(dp(10));
        aceptar.setBackground(fondoBoton);
        aceptar.setElevation(dp(4));
        aceptar.setPadding(dp(12), dp(13), dp(12), dp(13));
        aceptar.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("ic_check_trazo"), Color.WHITE), null, null, null);
        aceptar.setCompoundDrawablePadding(dp(8));
        aceptar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                confeti.rafagaFinal();
                new Handler().postDelayed(new Runnable() {
                    @Override public void run() { dialog.dismiss(); }
                }, 900);
            }
        });
        efectoPresionado(aceptar);
        filaBotones.addView(aceptar, new LinearLayout.LayoutParams(0, dp(50), 1f));

        // Animaciones de entrada, check dibujado y latido del círculo.
        float escala = android.provider.Settings.Global.getFloat(getContentResolver(),
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        if (escala > 0f) {
            ValueAnimator entrada = ValueAnimator.ofFloat(0f, 1f);
            entrada.setDuration(350);
            entrada.setInterpolator(new OvershootInterpolator(1.1f));
            entrada.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    float t = (Float) a.getAnimatedValue();
                    tarjeta.setAlpha(t);
                    tarjeta.setScaleX(0.85f + 0.15f * t);
                    tarjeta.setScaleY(0.85f + 0.15f * t);
                    tarjeta.setTranslationY(dp(20) * (1f - t));
                }
            });
            animaciones.add(entrada);

            ValueAnimator aparicion = ValueAnimator.ofFloat(0f, 1f);
            aparicion.setDuration(550);
            aparicion.setStartDelay(250);
            aparicion.setInterpolator(new OvershootInterpolator(1.4f));
            aparicion.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    float t = (Float) a.getAnimatedValue();
                    icono.setScaleX(t);
                    icono.setScaleY(t);
                    icono.setAlpha(t);
                    icono.setRotation(-25f + 25f * t);
                }
            });
            animaciones.add(aparicion);

            ValueAnimator expansion = ValueAnimator.ofFloat(0f, 1f);
            expansion.setDuration(1200);
            expansion.setStartDelay(450);
            expansion.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    float t = (Float) a.getAnimatedValue();
                    halo.setScaleX(0.6f + 1.2f * t);
                    halo.setScaleY(0.6f + 1.2f * t);
                    halo.setAlpha(0.9f * (1f - t));
                }
            });
            animaciones.add(expansion);

            ValueAnimator latido = ValueAnimator.ofFloat(0f, 1f);
            latido.setDuration(2000);
            latido.setStartDelay(1100);
            latido.setRepeatCount(ValueAnimator.INFINITE);
            latido.setRepeatMode(ValueAnimator.REVERSE);
            latido.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    icono.setElevation(dp(8) + dp(10) * (Float) a.getAnimatedValue());
                }
            });
            animaciones.add(latido);

            ValueAnimator dibujo = ValueAnimator.ofFloat(0f, 1f);
            dibujo.setDuration(450);
            dibujo.setStartDelay(600);
            dibujo.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    check.setProgreso((Float) a.getAnimatedValue());
                }
            });
            animaciones.add(dibujo);

            for (Animator a : animaciones) a.start();
        } else {
            tarjeta.setAlpha(1f);
            tarjeta.setScaleX(1f);
            tarjeta.setScaleY(1f);
            tarjeta.setTranslationY(0);
            icono.setAlpha(1f);
            check.setProgreso(1f);
        }

        FrameLayout.LayoutParams lpTarjeta = new FrameLayout.LayoutParams(
                Math.min(dp(420), getResources().getDisplayMetrics().widthPixels - dp(28)),
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTarjeta.gravity = Gravity.CENTER;
        overlay.addView(tarjeta, lpTarjeta);

        // El confeti se dibuja por delante de la tarjeta, sin capturar toques.
        overlay.addView(confeti, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        dialog.setContentView(overlay);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface d) {
                confeti.detener();
                for (Animator a : animaciones) a.cancel();
            }
        });
        Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            ventana.setDimAmount(0.65f);
        }
        dialog.show();
        if (ventana != null) ventana.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        confeti.iniciar();
    }

    /** Abre el mismo modal de descarga que usa el aviso de actualización. */
    private void descargarVersionPublicada() {
        Actualizaciones.Info info = ultimaVersionConsultada;
        if (info == null) {
            String etiqueta = AppInfo.versionCompleta(this);
            info = new Actualizaciones.Info(AppInfo.versionSinCompilacion(this),
                    AppInfo.etiquetaCompilacion(this), etiqueta,
                    URL_DESCARGA_APK, "", 0, "—");
        }
        mostrarDialogoDescarga(info, false);
    }

    /** Check blanco trazado progresivamente, como el SVG del diseño original. */
    private static final class TrazoCheck extends View {
        private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Path ruta = new Path();
        private final Path segmento = new Path();
        private final PathMeasure medida;
        private float progreso = 1f; // visible aunque las animaciones estén desactivadas

        TrazoCheck(Context contexto) {
            super(contexto);
            pintura.setColor(Color.WHITE);
            pintura.setStyle(Paint.Style.STROKE);
            pintura.setStrokeCap(Paint.Cap.ROUND);
            pintura.setStrokeJoin(Paint.Join.ROUND);
            medida = new PathMeasure();
        }

        void setProgreso(float valor) {
            progreso = valor;
            invalidate();
        }

        @Override protected void onSizeChanged(int ancho, int alto, int antesAncho, int antesAlto) {
            super.onSizeChanged(ancho, alto, antesAncho, antesAlto);
            float lado = Math.min(ancho, alto) * 0.52f; // check de 44 dp dentro del círculo de 84 dp
            float ox = (ancho - lado) / 2f;
            float oy = (alto - lado) / 2f;
            pintura.setStrokeWidth(3f * lado / 24f);
            ruta.reset();
            ruta.moveTo(ox + lado * 20f / 24f, oy + lado * 6f / 24f);
            ruta.lineTo(ox + lado * 9f / 24f, oy + lado * 17f / 24f);
            ruta.lineTo(ox + lado * 4f / 24f, oy + lado * 12f / 24f);
            medida.setPath(ruta, false);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            segmento.reset();
            if (medida.getLength() > 0 && progreso > 0) {
                medida.getSegment(0, medida.getLength() * Math.min(1f, progreso), segmento, true);
                canvas.drawPath(segmento, pintura);
            }
        }
    }

    /** Partícula de confeti con física sencilla, decay y rotación. */
    private static final class Particula {
        float x, y, vx, vy, gravedad, deriva, decay;
        float giro, velGiro, tamano;
        int color, vida;
        boolean circulo;

        float opacidad() {
            return vida > 60 ? 1f : Math.max(0f, vida / 60f);
        }
    }

    /** Confeti nativo dibujado por delante de la tarjeta, sin librerías externas. */
    private static final class ConfetiVista extends View {
        private static final int[] COLORES = {
                0xFF4CAF50, 0xFF66BB6A, 0xFF81C784, 0xFFFFD54F,
                0xFFFF7043, 0xFF42A5F5, 0xFFAB47BC, 0xFFEC407A,
                0xFFFFEB3B, 0xFF00E5FF};
        private final List<Particula> particulas = new ArrayList<Particula>();
        private final Random azar = new Random();
        private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Handler manejador = new Handler();
        private final float densidad;
        private ValueAnimator bucle;
        private int ancho = 1, alto = 1;
        private boolean activo, desvaneciendo;
        private float opacidad = 1f;

        ConfetiVista(Context contexto) {
            super(contexto);
            densidad = getResources().getDisplayMetrics().density;
        }

        @Override protected void onSizeChanged(int w, int h, int anteriorW, int anteriorH) {
            super.onSizeChanged(w, h, anteriorW, anteriorH);
            ancho = Math.max(1, w);
            alto = Math.max(1, h);
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            for (Particula p : particulas) {
                pintura.setColor(p.color);
                pintura.setAlpha((int) (255 * p.opacidad() * opacidad));
                canvas.save();
                canvas.translate(p.x, p.y);
                canvas.rotate(p.giro);
                if (p.circulo) {
                    canvas.drawCircle(0, 0, p.tamano / 2f, pintura);
                } else {
                    canvas.drawRoundRect(-p.tamano / 2f, -p.tamano / 4f,
                            p.tamano / 2f, p.tamano / 4f,
                            p.tamano / 4f, p.tamano / 4f, pintura);
                }
                canvas.restore();
            }
        }

        /** Equivale a myConfetti({...}) con spread, startVelocity, gravity, scalar, ticks y decay. */
        private void lanzar(int cantidad, float angulo, float dispersion, float velocidad,
                            float origenX, float origenY, float gravedad, float escalar,
                            int ticks, float decay) {
            for (int i = 0; i < cantidad; i++) {
                float anguloReal = angulo + (azar.nextFloat() - 0.5f) * dispersion;
                double radianes = Math.toRadians(anguloReal);
                float vel = velocidad * (0.55f + azar.nextFloat() * 0.45f);
                Particula p = new Particula();
                p.x = origenX * ancho;
                p.y = origenY * alto;
                p.vx = (float) (Math.cos(radianes) * vel * densidad);
                p.vy = (float) (-Math.sin(radianes) * vel * densidad);
                p.gravedad = gravedad * densidad;
                p.decay = decay;
                p.giro = azar.nextFloat() * 360f;
                p.velGiro = (azar.nextFloat() - 0.5f) * 24f;
                p.tamano = (4f + azar.nextFloat() * 6f) * escalar * densidad;
                p.color = COLORES[azar.nextInt(COLORES.length)];
                p.circulo = azar.nextFloat() < 0.35f;
                p.vida = ticks;
                particulas.add(p);
            }
        }

        private void paso() {
            for (int i = particulas.size() - 1; i >= 0; i--) {
                Particula p = particulas.get(i);
                p.vy += p.gravedad;
                p.vx *= p.decay;
                p.vy *= p.decay;
                p.x += p.vx;
                p.y += p.vy;
                p.giro += p.velGiro;
                p.vida--;
                if (p.vida <= 0 || p.y > alto + 80 * densidad) particulas.remove(i);
            }
            // Limpieza suave: las partículas se opacan hasta desaparecer.
            if (desvaneciendo) {
                opacidad -= 0.035f;
                if (opacidad <= 0f) {
                    opacidad = 0f;
                    desvaneciendo = false;
                    particulas.clear();
                    manejador.postDelayed(ciclo, 600);
                }
            }
        }

        /** Explosión → espera 3,2 s → desvanecido → pausa 0,6 s → repetir. */
        private final Runnable ciclo = new Runnable() {
            @Override public void run() {
                if (!activo) return;
                opacidad = 1f;
                desvaneciendo = false;
                // Central: 120 partículas, spread 100, velocity 45, y 0.55.
                lanzar(120, 90, 100, 45, 0.5f, 0.55f, 0.85f, 1.3f, 350, 0.93f);
                // Laterales suaves a los 120 ms.
                manejador.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (!activo) return;
                        lanzar(70, 60, 75, 55, 0f, 0.8f, 0.85f, 1.3f, 350, 0.93f);
                        lanzar(70, 120, 75, 55, 1f, 0.8f, 0.85f, 1.3f, 350, 0.93f);
                    }
                }, 120);
                // Lluvia superior ligera a los 350 ms.
                manejador.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (!activo) return;
                        lanzar(50, 90, 120, 40, azar.nextFloat(), 0.05f,
                                0.8f, 1.2f, 400, 0.94f);
                    }
                }, 350);
                // A los 3,2 s empieza el desvanecido; paso() limpia y reprograma.
                manejador.postDelayed(new Runnable() {
                    @Override public void run() {
                        if (!activo) return;
                        desvaneciendo = true;
                    }
                }, 3200);
            }
        };

        void rafagaFinal() {
            if (!activo) return;
            lanzar(220, 90, 160, 60, 0.5f, 0.5f, 0.8f, 1.5f, 450, 0.94f);
            manejador.postDelayed(new Runnable() {
                @Override public void run() {
                    if (!activo) return;
                    lanzar(100, 60, 100, 65, 0f, 0.7f, 0.8f, 1.4f, 450, 0.94f);
                    lanzar(100, 120, 100, 65, 1f, 0.7f, 0.8f, 1.4f, 450, 0.94f);
                }
            }, 150);
        }

        void iniciar() {
            activo = true;
            bucle = ValueAnimator.ofFloat(0f, 1f);
            bucle.setDuration(16);
            bucle.setRepeatCount(ValueAnimator.INFINITE);
            bucle.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    paso();
                    invalidate();
                }
            });
            bucle.start();
            manejador.postDelayed(ciclo, 150);
        }

        void detener() {
            activo = false;
            desvaneciendo = false;
            opacidad = 1f;
            if (bucle != null) bucle.cancel();
            manejador.removeCallbacksAndMessages(null);
            particulas.clear();
            invalidate();
        }
    }

    /**
     * El pie del menú lateral consulta la última versión publicada y la compara
     * con la instalada. No cierra el menú: el resultado aparece encima.
     */
    private void consultarVersionPie() {
        if (consultaEnCurso) return;
        consultaEnCurso = true;
        mostrarEsperaActualizacion();
        Actualizaciones.buscar(this, new Actualizaciones.Listener() {
            @Override public void alTerminar(Actualizaciones.Resultado resultado) {
                consultaEnCurso = false;
                cerrarEsperaActualizacion();
                if (isFinishing() || isDestroyed()) return;
                if (resultado.estado == Actualizaciones.Estado.SIN_CONEXION) {
                    mostrarDialogoSinConexion();
                } else {
                    mostrarDialogoVersion(resultado);
                }
            }
        });
    }

    /**
     * Modal de espera con doble anillo y barra animada, adaptado del modelo
     * HTML: tarjeta blanca, franja superior del color del tema y giro continuo.
     */
    private void mostrarEsperaActualizacion() {
        cerrarEsperaActualizacion();
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        FrameLayout tarjeta = new FrameLayout(this);
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(Color.WHITE);
        fondo.setCornerRadius(dp(20));
        tarjeta.setBackground(fondo);
        tarjeta.setElevation(dp(24));

        // Franja superior de 5 px, como el border-top del modelo.
        View franja = new View(this);
        GradientDrawable fondoFranja = new GradientDrawable();
        fondoFranja.setColor(ACENTO);
        fondoFranja.setCornerRadii(new float[]{dp(20), dp(20), dp(20), dp(20), 0, 0, 0, 0});
        franja.setBackground(fondoFranja);
        tarjeta.addView(franja, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(5), Gravity.TOP));

        LinearLayout contenido = new LinearLayout(this);
        contenido.setOrientation(LinearLayout.VERTICAL);
        contenido.setGravity(Gravity.CENTER_HORIZONTAL);
        contenido.setPadding(dp(28), dp(31), dp(28), dp(26));
        tarjeta.addView(contenido, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        GiroDoble giro = new GiroDoble(this, ACENTO, mezclar(ACENTO, Color.WHITE, 0.86f));
        contenido.addView(giro, new LinearLayout.LayoutParams(dp(72), dp(72)));

        TextView titulo = new TextView(this);
        titulo.setText("Comprobando actualizaciones");
        titulo.setTextSize(17);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(mezclar(ACENTO, Color.BLACK, 0.45f));
        titulo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitulo.topMargin = dp(22);
        contenido.addView(titulo, lpTitulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Buscando nuevas versiones de Visiones BancoAcred…");
        subtitulo.setTextSize(13.5f);
        subtitulo.setTextColor(mezclar(ACENTO, 0xFF7A8A8A, 0.45f));
        subtitulo.setGravity(Gravity.CENTER);
        subtitulo.setLineSpacing(0, 1.35f);
        LinearLayout.LayoutParams lpSubtitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSubtitulo.topMargin = dp(8);
        contenido.addView(subtitulo, lpSubtitulo);

        BarraEspera barra = new BarraEspera(this, ACENTO,
                mezclar(ACENTO, Color.WHITE, 0.88f));
        LinearLayout.LayoutParams lpBarra = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6));
        lpBarra.topMargin = dp(22);
        contenido.addView(barra, lpBarra);

        dialog.setContentView(tarjeta);
        Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            ventana.setDimAmount(0.65f);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                try { ventana.setBackgroundBlurRadius(dp(10)); } catch (Exception ignorada) { }
            }
        }
        dialog.show();
        if (ventana != null) {
            int ancho = Math.min(dp(300),
                    getResources().getDisplayMetrics().widthPixels - dp(48));
            ventana.setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialogoEsperaActualizacion = dialog;
    }

    /** Doble anillo giratorio del modal de comprobación de actualizaciones. */
    private static final class GiroDoble extends View {
        private final Paint pista = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arco = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arcoInterno = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final float densidad;
        private float angulo = 0f;
        private ValueAnimator animador;

        GiroDoble(Context contexto, int color, int colorSuave) {
            super(contexto);
            densidad = getResources().getDisplayMetrics().density;
            pista.setStyle(Paint.Style.STROKE);
            pista.setStrokeWidth(5f * densidad);
            pista.setColor(colorSuave);
            arco.setStyle(Paint.Style.STROKE);
            arco.setStrokeWidth(5f * densidad);
            arco.setStrokeCap(Paint.Cap.ROUND);
            arco.setColor(color);
            arcoInterno.setStyle(Paint.Style.STROKE);
            arcoInterno.setStrokeWidth(3f * densidad);
            arcoInterno.setStrokeCap(Paint.Cap.ROUND);
            arcoInterno.setColor(mezclar(color, Color.WHITE, 0.4f));
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            float escala = android.provider.Settings.Global.getFloat(
                    getContext().getContentResolver(),
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
            if (escala <= 0f) return;
            animador = ValueAnimator.ofFloat(0f, 360f);
            animador.setDuration(900);
            animador.setRepeatCount(ValueAnimator.INFINITE);
            animador.setInterpolator(new LinearInterpolator());
            animador.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    angulo = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            animador.start();
        }

        @Override protected void onDetachedFromWindow() {
            if (animador != null) {
                animador.cancel();
                animador = null;
            }
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas lienzo) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radio = Math.min(getWidth(), getHeight()) / 2f - 3f * densidad;
            lienzo.drawCircle(cx, cy, radio, pista);

            RectF caja = new RectF(cx - radio, cy - radio, cx + radio, cy + radio);
            lienzo.save();
            lienzo.rotate(angulo, cx, cy);
            lienzo.drawArc(caja, -90f, 120f, false, arco);
            lienzo.restore();

            float ri = radio - 15f * densidad;
            RectF cajaInterna = new RectF(cx - ri, cy - ri, cx + ri, cy + ri);
            lienzo.save();
            lienzo.rotate(-angulo * 0.64f, cx, cy); // giro inverso más lento
            lienzo.drawArc(cajaInterna, 35f, 105f, false, arcoInterno);
            lienzo.restore();
        }
    }

    /** Barra fina que recorre el ancho mientras se comprueba la actualización. */
    private static final class BarraEspera extends View {
        private final Paint pista = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint relleno = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int colorFuerte;
        private final int colorClaro;
        private float progreso = 0f;
        private ValueAnimator animador;

        BarraEspera(Context contexto, int colorFuerte, int colorClaro) {
            super(contexto);
            this.colorFuerte = colorFuerte;
            this.colorClaro = colorClaro;
            pista.setColor(colorClaro);
            relleno.setColor(colorFuerte);
        }

        @Override protected void onSizeChanged(int ancho, int alto, int antesAncho, int antesAlto) {
            relleno.setShader(new LinearGradient(0, 0, Math.max(1, ancho), 0,
                    mezclar(colorFuerte, Color.WHITE, 0.3f), colorFuerte,
                    Shader.TileMode.CLAMP));
        }

        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            float escala = android.provider.Settings.Global.getFloat(
                    getContext().getContentResolver(),
                    android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
            if (escala <= 0f) {
                progreso = 1f;
                invalidate();
                return;
            }
            animador = ValueAnimator.ofFloat(0f, 0.85f, 1f);
            animador.setDuration(3000);
            animador.setRepeatCount(ValueAnimator.INFINITE);
            animador.setInterpolator(new AccelerateDecelerateInterpolator());
            animador.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    progreso = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            animador.start();
        }

        @Override protected void onDetachedFromWindow() {
            if (animador != null) {
                animador.cancel();
                animador = null;
            }
            super.onDetachedFromWindow();
        }

        @Override protected void onDraw(Canvas lienzo) {
            float radio = getHeight() / 2f;
            lienzo.drawRoundRect(0, 0, getWidth(), getHeight(), radio, radio, pista);
            float ancho = getWidth() * progreso;
            if (ancho > 0f) {
                lienzo.drawRoundRect(0, 0, ancho, getHeight(), radio, radio, relleno);
            }
        }
    }

    private void cerrarEsperaActualizacion() {
        Dialog espera = dialogoEsperaActualizacion;
        dialogoEsperaActualizacion = null;
        if (espera != null && espera.isShowing()) {
            try { espera.dismiss(); } catch (Exception ignorada) { }
        }
    }

    /**
     * Tarjeta con la versión instalada y la publicada, la flecha entre ambas y
     * el estado «Al Día» o «Desactualizada». Si hay una nueva, permite actualizar.
     */
    private void mostrarDialogoVersion(final Actualizaciones.Resultado resultado) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(PANEL);
        fondo.setCornerRadius(dp(16));
        fondo.setStroke(dp(1), BORDE);
        caja.setBackground(fondo);
        caja.setElevation(dp(28));

        // Barra de título con el icono de actualizar y la X.
        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fondoBarra = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR,
                new int[]{mezclar(ACENTO, PANEL, 0.55f), PANEL});
        fondoBarra.setCornerRadii(new float[]{dp(16), dp(16), dp(16), dp(16), 0, 0, 0, 0});
        barra.setBackground(fondoBarra);
        barra.setPadding(dp(16), dp(12), dp(12), dp(12));

        ImageView iconoBarra = new ImageView(this);
        iconoBarra.setImageDrawable(iconoColor(drawableId("fa_rotate"), ACENTO));
        barra.addView(iconoBarra, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView titulo = new TextView(this);
        titulo.setText("Actualizaciones");
        titulo.setTextSize(15);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(Color.WHITE);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTitulo.leftMargin = dp(10);
        barra.addView(titulo, lpTitulo);

        ImageButton cerrar = new ImageButton(this);
        cerrar.setImageDrawable(iconoColor(drawableId("fa_xmark"), TEXTO_SUAVE));
        cerrar.setBackgroundColor(Color.TRANSPARENT);
        cerrar.setPadding(dp(6), dp(6), dp(6), dp(6));
        cerrar.setContentDescription("Cerrar");
        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        barra.addView(cerrar, new LinearLayout.LayoutParams(dp(30), dp(30)));
        caja.addView(barra, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout cuerpo = new LinearLayout(this);
        cuerpo.setOrientation(LinearLayout.VERTICAL);
        cuerpo.setPadding(dp(20), dp(16), dp(20), dp(16));

        TextView ayuda = etiqueta(
                "Comparación con la última versión publicada en GitHub", 12, false);
        ayuda.setPadding(0, 0, 0, dp(6));
        cuerpo.addView(ayuda);

        // Instalada  ->  Publicada
        LinearLayout comparacion = new LinearLayout(this);
        comparacion.setOrientation(LinearLayout.HORIZONTAL);
        comparacion.setGravity(Gravity.CENTER_VERTICAL);
        comparacion.setPadding(0, dp(8), 0, dp(4));

        comparacion.addView(columnaVersion("INSTALADA",
                AppInfo.versionCompleta(this)), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView flecha = new TextView(this);
        flecha.setText("→");
        flecha.setTextSize(20);
        flecha.setTypeface(null, android.graphics.Typeface.BOLD);
        flecha.setTextColor(ACENTO);
        LinearLayout.LayoutParams lpFlecha = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFlecha.leftMargin = dp(8);
        lpFlecha.rightMargin = dp(8);
        comparacion.addView(flecha, lpFlecha);

        String publicada = resultado.info == null || resultado.info.etiqueta.isEmpty()
                ? "Sin datos" : resultado.info.etiqueta;
        comparacion.addView(columnaVersion("PUBLICADA", publicada), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        cuerpo.addView(comparacion);

        boolean alDia = resultado.estado == Actualizaciones.Estado.SIN_ACTUALIZACION;
        TextView estado = new TextView(this);
        estado.setText(alDia ? "Al Día" : "Desactualizada");
        estado.setTextSize(13);
        estado.setTypeface(null, android.graphics.Typeface.BOLD);
        estado.setTextColor(alDia ? 0xFF66BB6A : 0xFFFFB74D);
        estado.setBackground(tarjeta(alDia ? 0x1A66BB6A : 0x1AFFB74D, 0, 10, 0));
        estado.setPadding(dp(12), dp(5), dp(12), dp(5));
        LinearLayout.LayoutParams lpEstado = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpEstado.topMargin = dp(8);
        cuerpo.addView(estado, lpEstado);

        if (resultado.info != null) {
            TextView fecha = etiqueta("Publicada el " + resultado.info.fecha, 11, false);
            fecha.setPadding(0, dp(8), 0, 0);
            cuerpo.addView(fecha);
        }

        Button cerrarBoton = boton("Cerrar", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        if (alDia || resultado.info == null) {
            cuerpo.addView(conMargen(cerrarBoton, 14));
        } else {
            Button actualizar = boton("Actualizar", new View.OnClickListener() {
                @Override public void onClick(View v) {
                    dialog.dismiss();
                    mostrarDialogoActualizacion(resultado.info);
                }
            });
            cuerpo.addView(conMargen(fila(cerrarBoton, actualizar), 14));
        }

        caja.addView(cuerpo);
        mostrarModal(dialog, caja, 340);
    }

    /** Columna con una etiqueta pequeña y la versión en una pastilla. */
    private LinearLayout columnaVersion(String rotulo, String valor) {
        LinearLayout columna = new LinearLayout(this);
        columna.setOrientation(LinearLayout.VERTICAL);
        columna.setGravity(Gravity.CENTER_HORIZONTAL);

        TextView arriba = new TextView(this);
        arriba.setText(rotulo);
        arriba.setTextSize(10);
        arriba.setTypeface(null, android.graphics.Typeface.BOLD);
        arriba.setTextColor(TEXTO_SUAVE);
        arriba.setLetterSpacing(0.08f);
        columna.addView(arriba);

        TextView abajo = new TextView(this);
        abajo.setText(valor);
        abajo.setTextSize(13);
        abajo.setTypeface(null, android.graphics.Typeface.BOLD);
        abajo.setTextColor(TEXTO);
        abajo.setBackground(tarjeta(BARRA, BORDE, 10, 1));
        abajo.setPadding(dp(10), dp(5), dp(10), dp(5));
        abajo.setSingleLine(true);
        abajo.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lpAbajo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAbajo.topMargin = dp(5);
        columna.addView(abajo, lpAbajo);
        return columna;
    }

    /** Aviso de actualización disponible (usa el modal de descarga reutilizable). */
    private void mostrarDialogoActualizacion(final Actualizaciones.Info info) {
        mostrarDialogoDescarga(info, true);
    }

    /**
     * Modal de descarga, reutilizable: lo usa el aviso de actualización y el botón
     * «Descargar» de «¡Todo actualizado!».
     */
    private void mostrarDialogoDescarga(final Actualizaciones.Info info, final boolean nueva) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        // Tarjeta oscura redondeada con borde tenue.
        FrameLayout tarjeta = new FrameLayout(this);
        GradientDrawable fondo = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1C1C24, 0xFF14141A});
        fondo.setCornerRadius(dp(32));
        fondo.setStroke(dp(1), 0x14FFFFFF);
        tarjeta.setBackground(fondo);
        tarjeta.setElevation(dp(24));

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setPadding(dp(22), dp(22), dp(22), dp(22));
        tarjeta.addView(caja, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Cierre (cancelar) en la esquina superior derecha.
        ImageButton cerrarX = new ImageButton(this);
        cerrarX.setImageResource(drawableId("fa_xmark"));
        cerrarX.setColorFilter(TEXTO_SUAVE);
        GradientDrawable fondoX = new GradientDrawable();
        fondoX.setShape(GradientDrawable.OVAL);
        fondoX.setColor(0x0FFFFFFF);
        fondoX.setStroke(dp(1), 0x14FFFFFF);
        cerrarX.setBackground(fondoX);
        cerrarX.setPadding(dp(8), dp(8), dp(8), dp(8));
        cerrarX.setContentDescription("Cancelar");
        cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                if (idDescargaActiva >= 0) cancelarDescargaActiva();
                dialog.dismiss();
            }
        });
        FrameLayout.LayoutParams lpX = new FrameLayout.LayoutParams(dp(32), dp(32));
        lpX.gravity = Gravity.TOP | Gravity.RIGHT;
        lpX.setMargins(0, dp(18), dp(18), 0);
        tarjeta.addView(cerrarX, lpX);

        // Cabecera: icono a la izquierda y, a su derecha, título, subtítulo y versión.
        LinearLayout cabecera = new LinearLayout(this);
        cabecera.setOrientation(LinearLayout.HORIZONTAL);
        cabecera.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icono = new ImageView(this);
        icono.setImageResource(drawableId("app_icon"));
        icono.setScaleType(ImageView.ScaleType.FIT_CENTER);
        cabecera.addView(icono, new LinearLayout.LayoutParams(dp(46), dp(46)));

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpTextos = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTextos.leftMargin = dp(14);
        TextView titulo = new TextView(this);
        titulo.setText(nueva ? "Actualización disponible" : "Descargar Visiones BancoAcred");
        titulo.setTextSize(17);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(Color.WHITE);
        titulo.setMaxLines(2);
        textos.addView(titulo);
        TextView subtitulo = new TextView(this);
        subtitulo.setText(nueva
                ? "Nueva versión lista para instalar"
                : "Instálala en este u otro teléfono");
        subtitulo.setTextSize(12);
        subtitulo.setTextColor(0xFF8B8B9A);
        textos.addView(subtitulo);

        // Distintivo con punto pulsante, debajo del subtítulo para no recortar
        // el título cuando la ventana es estrecha.
        LinearLayout badge = new LinearLayout(this);
        badge.setOrientation(LinearLayout.HORIZONTAL);
        badge.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fondoBadge = new GradientDrawable();
        fondoBadge.setCornerRadius(dp(100));
        fondoBadge.setColor(conAlfa(ACENTO, 38));
        fondoBadge.setStroke(dp(1), conAlfa(ACENTO, 77));
        badge.setBackground(fondoBadge);
        badge.setPadding(dp(10), dp(5), dp(10), dp(5));
        final View punto = new View(this);
        GradientDrawable formaPunto = new GradientDrawable();
        formaPunto.setShape(GradientDrawable.OVAL);
        formaPunto.setColor(mezclar(ACENTO, Color.WHITE, 0.35f));
        punto.setBackground(formaPunto);
        badge.addView(punto, new LinearLayout.LayoutParams(dp(6), dp(6)));
        TextView etiquetaVersion = new TextView(this);
        etiquetaVersion.setText(info.etiqueta);
        etiquetaVersion.setTextSize(11);
        etiquetaVersion.setTypeface(null, android.graphics.Typeface.BOLD);
        etiquetaVersion.setTextColor(mezclar(ACENTO, Color.WHITE, 0.35f));
        LinearLayout.LayoutParams lpEtiqueta = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpEtiqueta.leftMargin = dp(6);
        badge.addView(etiquetaVersion, lpEtiqueta);
        LinearLayout.LayoutParams lpBadge = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBadge.topMargin = dp(8);
        textos.addView(badge, lpBadge);
        cabecera.addView(textos, lpTextos);

        float escala = android.provider.Settings.Global.getFloat(getContentResolver(),
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        final ValueAnimator brilloBadge = ValueAnimator.ofFloat(1f, 0.4f);
        brilloBadge.setDuration(2000);
        brilloBadge.setRepeatCount(ValueAnimator.INFINITE);
        brilloBadge.setRepeatMode(ValueAnimator.REVERSE);
        brilloBadge.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                punto.setAlpha((Float) a.getAnimatedValue());
            }
        });
        if (escala > 0f) brilloBadge.start();
        punto.setTag(brilloBadge);
        caja.addView(cabecera, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Tarjeta de información: versión actual -> nueva y fecha.
        LinearLayout infoCard = new LinearLayout(this);
        infoCard.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable fondoInfo = new GradientDrawable();
        fondoInfo.setCornerRadius(dp(18));
        fondoInfo.setColor(0x08FFFFFF);
        fondoInfo.setStroke(dp(1), 0x10FFFFFF);
        infoCard.setBackground(fondoInfo);
        infoCard.setPadding(dp(18), dp(14), dp(18), dp(14));
        LinearLayout.LayoutParams lpInfo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpInfo.topMargin = dp(18);
        caja.addView(infoCard, lpInfo);

        LinearLayout colVersion = new LinearLayout(this);
        colVersion.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpCol = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1.6f);
        TextView lblActual = etiquetaInfo(nueva ? "VERSIÓN ACTUAL" : "VERSIÓN");
        colVersion.addView(lblActual);
        LinearLayout filaVersion = new LinearLayout(this);
        filaVersion.setOrientation(LinearLayout.HORIZONTAL);
        filaVersion.setGravity(Gravity.CENTER_VERTICAL);
        TextView actual = new TextView(this);
        actual.setText(AppInfo.versionCompleta(this));
        actual.setTextSize(13);
        actual.setTextColor(0xFF6B6B7D);
        if (nueva) {
            actual.setPaintFlags(actual.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
        }
        filaVersion.addView(actual);
        TextView flecha = new TextView(this);
        flecha.setText("  →  ");
        flecha.setTextSize(13);
        flecha.setTextColor(0xFF4A4A5C);
        flecha.setVisibility(nueva ? View.VISIBLE : View.GONE);
        filaVersion.addView(flecha);
        TextView nuevaVersion = new TextView(this);
        nuevaVersion.setText(info.etiqueta);
        nuevaVersion.setTextSize(14);
        nuevaVersion.setTypeface(null, android.graphics.Typeface.BOLD);
        nuevaVersion.setTextColor(mezclar(ACENTO, Color.WHITE, 0.35f));
        nuevaVersion.setVisibility(nueva ? View.VISIBLE : View.GONE);
        filaVersion.addView(nuevaVersion);
        colVersion.addView(filaVersion);
        infoCard.addView(colVersion, lpCol);

        LinearLayout colFecha = new LinearLayout(this);
        colFecha.setOrientation(LinearLayout.VERTICAL);
        colFecha.addView(etiquetaInfo("FECHA"));
        TextView fecha = new TextView(this);
        fecha.setText(info.fecha);
        fecha.setTextSize(13);
        fecha.setTextColor(Color.WHITE);
        colFecha.addView(fecha);
        infoCard.addView(colFecha, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // Detalle de descarga: tamaño del APK.
        LinearLayout detalle = new LinearLayout(this);
        detalle.setOrientation(LinearLayout.HORIZONTAL);
        detalle.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fondoDetalle = new GradientDrawable();
        fondoDetalle.setCornerRadius(dp(18));
        fondoDetalle.setColor(0x08FFFFFF);
        fondoDetalle.setStroke(dp(1), 0x10FFFFFF);
        detalle.setBackground(fondoDetalle);
        detalle.setPadding(dp(18), dp(12), dp(18), dp(12));
        LinearLayout.LayoutParams lpDetalle = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDetalle.topMargin = dp(10);
        caja.addView(detalle, lpDetalle);
        TextView tamano = new TextView(this);
        tamano.setText("Tamaño");
        tamano.setTextSize(13);
        tamano.setTextColor(0xFFB8B8C8);
        LinearLayout.LayoutParams lpTam = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        detalle.addView(tamano, lpTam);
        TextView valorTamano = new TextView(this);
        valorTamano.setText(tamanoTexto(info.size));
        valorTamano.setTextSize(13);
        valorTamano.setTypeface(null, android.graphics.Typeface.BOLD);
        valorTamano.setTextColor(Color.WHITE);
        detalle.addView(valorTamano, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Progreso de descarga.
        LinearLayout progreso = new LinearLayout(this);
        progreso.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpProgreso = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpProgreso.topMargin = dp(18);
        caja.addView(progreso, lpProgreso);
        LinearLayout etiquetas = new LinearLayout(this);
        etiquetas.setOrientation(LinearLayout.HORIZONTAL);
        TextView lblProgreso = new TextView(this);
        lblProgreso.setText("Progreso de descarga");
        lblProgreso.setTextSize(11);
        lblProgreso.setTypeface(null, android.graphics.Typeface.BOLD);
        lblProgreso.setTextColor(0xFF7A7A8C);
        etiquetas.addView(lblProgreso, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView textoProgreso = new TextView(this);
        textoProgreso.setText("0%");
        textoProgreso.setTextSize(11);
        textoProgreso.setTypeface(null, android.graphics.Typeface.BOLD);
        textoProgreso.setTextColor(0xFF7A7A8C);
        textoProgreso.setGravity(Gravity.RIGHT);
        etiquetas.addView(textoProgreso, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        progreso.addView(etiquetas);
        final ProgressBar barra = new ProgressBar(this, null,
                android.R.attr.progressBarStyleHorizontal);
        barra.setMax(100);
        barra.getProgressDrawable().setColorFilter(ACENTO, PorterDuff.Mode.SRC_IN);
        progreso.addView(barra, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(8)));

        // Acciones: los dos botones van siempre en la misma fila, cada uno con
        // la mitad del ancho, tanto en «Actualización disponible» (Actualizar y
        // Más tarde) como en el modal de descarga (Descargar y Cerrar).
        final LinearLayout acciones = new LinearLayout(this);
        acciones.setOrientation(LinearLayout.HORIZONTAL);
        acciones.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams lpAcciones = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAcciones.topMargin = dp(20);
        caja.addView(acciones, lpAcciones);

        Button masTarde = botonDialogo(nueva ? "Más tarde" : "Cerrar", 0, 0x20FFFFFF, false);
        masTarde.setTextColor(0xFFD0D0DC);
        masTarde.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId(nueva ? "fa_clock" : "fa_xmark"), 0xFFD0D0DC),
                null, null, null);
        masTarde.setCompoundDrawablePadding(dp(8));
        masTarde.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });

        Button actualizar = botonDialogo(nueva ? "Actualizar" : "Descargar", ACENTO,
                mezclar(ACENTO, Color.WHITE, 0.18f), true);
        actualizar.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_download")), null, null, null);
        actualizar.setCompoundDrawablePadding(dp(8));
        acciones.addView(actualizar, new LinearLayout.LayoutParams(0, dp(50), 1f));
        LinearLayout.LayoutParams lpMasTarde = new LinearLayout.LayoutParams(0, dp(50), 1f);
        lpMasTarde.leftMargin = dp(10);
        acciones.addView(masTarde, lpMasTarde);

        final Button cancelarDescarga = botonDialogo("Cancelar", 0, 0x20FFFFFF, false);
        cancelarDescarga.setTextColor(0xFFD0D0DC);
        cancelarDescarga.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_xmark")), null, null, null);
        cancelarDescarga.setCompoundDrawablePadding(dp(8));
        cancelarDescarga.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpCancelar = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        lpCancelar.topMargin = dp(20);
        caja.addView(cancelarDescarga, lpCancelar);

        // Cuando el APK ya está descargado se ocultan las acciones y aparece
        // una fila con los botones Instalar y Cerrar.
        final LinearLayout filaInstalar = new LinearLayout(this);
        filaInstalar.setOrientation(LinearLayout.HORIZONTAL);
        filaInstalar.setGravity(Gravity.CENTER_VERTICAL);
        filaInstalar.setVisibility(View.GONE);
        LinearLayout.LayoutParams lpFilaInstalar = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFilaInstalar.topMargin = dp(20);
        caja.addView(filaInstalar, lpFilaInstalar);

        final Button instalar = botonDialogo("Instalar", ACENTO,
                mezclar(ACENTO, Color.WHITE, 0.18f), true);
        instalar.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_check")), null, null, null);
        instalar.setCompoundDrawablePadding(dp(8));
        instalar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                Object dato = v.getTag();
                if (dato instanceof Uri) abrirInstalador((Uri) dato);
            }
        });
        filaInstalar.addView(instalar, new LinearLayout.LayoutParams(0, dp(50), 1f));

        Button cerrarInstalar = botonDialogo("Cerrar", 0, 0x20FFFFFF, false);
        cerrarInstalar.setTextColor(0xFFD0D0DC);
        cerrarInstalar.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("fa_xmark"), 0xFFD0D0DC), null, null, null);
        cerrarInstalar.setCompoundDrawablePadding(dp(8));
        cerrarInstalar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        LinearLayout.LayoutParams lpCerrarInstalar = new LinearLayout.LayoutParams(0, dp(50), 1f);
        lpCerrarInstalar.leftMargin = dp(10);
        filaInstalar.addView(cerrarInstalar, lpCerrarInstalar);

        actualizar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                descargarActualizacion(info, barra, textoProgreso,
                        acciones, cancelarDescarga, filaInstalar, instalar);
            }
        });

        mostrarDialogo(dialog, tarjeta);
    }

    private TextView etiquetaInfo(String texto) {
        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextSize(10);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setTextColor(0xFF7A7A8C);
        return t;
    }

    private static String tamanoTexto(long bytes) {
        if (bytes <= 0) return "2.7 MB";
        if (bytes < 1024 * 1024) return (bytes / 1024) + " KB";
        return String.format(java.util.Locale.US, "%.1f MB", bytes / 1048576f);
    }

    /**
     * Descarga el APK con DownloadManager: mientras dura solo se ve Cancelar;
     * al completar se ocultan las acciones y aparecen Instalar y Cerrar.
     */
    private void descargarActualizacion(final Actualizaciones.Info info, final ProgressBar barra,
                                        final TextView textoProgreso, final LinearLayout acciones,
                                        final Button cancelar, final LinearLayout filaInstalar,
                                        final Button instalar) {
        barra.setProgress(0);
        textoProgreso.setText("0%");
        acciones.setVisibility(View.GONE);
        cancelar.setVisibility(View.VISIBLE);
        filaInstalar.setVisibility(View.GONE);
        infoDescargada = info;

        final DownloadManager gestor = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
        gestorDescargas = gestor;
        final Handler manejador = new Handler();

        final Runnable restaurar = new Runnable() {
            @Override public void run() {
                cancelar.setVisibility(View.GONE);
                filaInstalar.setVisibility(View.GONE);
                acciones.setVisibility(View.VISIBLE);
            }
        };

        cancelar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                manejador.removeCallbacksAndMessages(null);
                barra.setProgress(0);
                textoProgreso.setText("0%");
                restaurar.run();
                cancelarDescargaActiva();
            }
        });

        try {
            DownloadManager.Request peticion = new DownloadManager.Request(Uri.parse(info.descarga));
            peticion.setTitle("BancoAcred " + info.etiqueta);
            peticion.setDescription("Descargando actualización…");
            peticion.setMimeType("application/vnd.android.package-archive");
            peticion.setNotificationVisibility(
                    DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
            peticion.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS,
                    "Visiones-BancoAcred.apk");
            idDescargaActiva = gestor.enqueue(peticion);

            manejador.post(new Runnable() {
                @Override public void run() {
                    if (idDescargaActiva < 0) return; // descarga cancelada desde la X del diálogo
                    DownloadManager.Query consulta = new DownloadManager.Query();
                    consulta.setFilterById(idDescargaActiva);
                    Cursor cursor = gestor.query(consulta);
                    boolean continuar = true;
                    try {
                        if (cursor != null && cursor.moveToFirst()) {
                            int estado = cursor.getInt(cursor.getColumnIndex(
                                    DownloadManager.COLUMN_STATUS));
                            long recibidos = cursor.getLong(cursor.getColumnIndex(
                                    DownloadManager.COLUMN_BYTES_DOWNLOADED_SO_FAR));
                            long total = cursor.getLong(cursor.getColumnIndex(
                                    DownloadManager.COLUMN_TOTAL_SIZE_BYTES));
                            int porcentaje = total > 0 ? (int) (recibidos * 100 / total) : 0;
                            if (porcentaje > 100) porcentaje = 100;
                            barra.setProgress(porcentaje);
                            textoProgreso.setText(porcentaje + "%");
                            if (estado == DownloadManager.STATUS_SUCCESSFUL) {
                                continuar = false;
                                barra.setProgress(100);
                                textoProgreso.setText("Completado");
                                final Uri apk = gestor.getUriForDownloadedFile(idDescargaActiva);
                                idDescargaActiva = -1L;
                                if (apk != null) {
                                    cancelar.setVisibility(View.GONE);
                                    acciones.setVisibility(View.GONE);
                                    instalar.setTag(apk);
                                    filaInstalar.setVisibility(View.VISIBLE);
                                } else {
                                    restaurar.run();
                                    aviso("No se pudo preparar el APK descargado");
                                }
                            } else if (estado == DownloadManager.STATUS_FAILED) {
                                continuar = false;
                                idDescargaActiva = -1L;
                                textoProgreso.setText("Error");
                                restaurar.run();
                                aviso("No se pudo descargar la actualización");
                            }
                        }
                    } finally {
                        if (cursor != null) cursor.close();
                    }
                    if (continuar) {
                        manejador.postDelayed(this, 350);
                    }
                }
            });
        } catch (Exception e) {
            restaurar.run();
            aviso("No se pudo iniciar la descarga");
        }
    }

    private void abrirInstalador(Uri uri) {
        if (uri == null) return;
        // Si mientras tanto se instaló una versión igual o más nueva (por ejemplo
        // al probar una compilación local), el instalador daría un «No se instaló».
        // Se avisa con claridad en lugar de lanzar una instalación imposible.
        if (infoDescargada != null
                && !Actualizaciones.esIgualOMasNueva(infoDescargada, this)) {
            aviso("El archivo descargado es más antiguo que la versión instalada ("
                    + AppInfo.versionCompleta(this) + "). Busca actualizaciones de nuevo.");
            return;
        }
        try {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setDataAndType(uri, "application/vnd.android.package-archive");
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } catch (Exception e) {
            aviso("No se pudo abrir el instalador");
        }
    }

    private static int mezclar(int a, int b, float t) {
        return Color.rgb(
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }

    /** Texto con fragmentos en azul claro y negrita, como el modal HTML. */
    private SpannableStringBuilder destacar(String texto, String... frases) {
        SpannableStringBuilder s = new SpannableStringBuilder(texto);
        for (String frase : frases) {
            int inicio = texto.indexOf(frase);
            if (inicio < 0) continue;
            int fin = inicio + frase.length();
            s.setSpan(new ForegroundColorSpan(0xFF90CAF9), inicio, fin,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            s.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), inicio, fin,
                    Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return s;
    }

    /** Modal «Sin conexión a Internet»: misma estructura y animaciones que el diseño HTML. */
    private void mostrarDialogoSinConexion() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable fondo = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF20202E, 0xFF20202E});
        fondo.setCornerRadius(dp(16));
        fondo.setStroke(dp(1), 0x14FFFFFF);
        caja.setBackground(fondo);
        caja.setElevation(dp(28));

        // Barra de título azul/gris con wifi tachado y X.
        LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setPadding(dp(16), dp(12), dp(12), dp(12));
        GradientDrawable fondoBarra = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFF263238, 0xFF1C262B});
        fondoBarra.setCornerRadii(new float[]{dp(16), dp(16), dp(16), dp(16), 0, 0, 0, 0});
        barra.setBackground(fondoBarra);

        ImageView iconoBarra = new ImageView(this);
        iconoBarra.setImageDrawable(iconoColor(drawableId("fa_wifi_slash"), 0xFF90CAF9));
        iconoBarra.setPadding(0, 0, dp(10), 0);
        barra.addView(iconoBarra, new LinearLayout.LayoutParams(dp(20), dp(20)));

        TextView tituloBarra = new TextView(this);
        tituloBarra.setText("Sin conexión a Internet");
        tituloBarra.setTextSize(15);
        tituloBarra.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloBarra.setTextColor(Color.WHITE);
        barra.addView(tituloBarra, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final ImageButton cerrar = new ImageButton(this);
        cerrar.setImageDrawable(iconoColor(drawableId("fa_xmark"), 0xFFB0BEC5));
        cerrar.setBackgroundColor(Color.TRANSPARENT);
        cerrar.setPadding(dp(7), dp(7), dp(7), dp(7));
        cerrar.setContentDescription("Cerrar");
        cerrar.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) cerrar.setBackgroundColor(0xFF37474F);
                else if (e.getAction() == MotionEvent.ACTION_UP
                        || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    cerrar.setBackgroundColor(Color.TRANSPARENT);
                }
                return false;
            }
        });
        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                cerrar.animate().rotation(90).setDuration(200).start();
                cerrarModalAnimado(dialog, caja);
            }
        });
        barra.addView(cerrar, new LinearLayout.LayoutParams(dp(30), dp(30)));
        caja.addView(barra, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Cuerpo: círculo azul con pulso, título, mensaje y caja de ayuda.
        LinearLayout cuerpo = new LinearLayout(this);
        cuerpo.setOrientation(LinearLayout.VERTICAL);
        cuerpo.setGravity(Gravity.CENTER_HORIZONTAL);
        cuerpo.setBackgroundColor(0xFF20202E);
        cuerpo.setPadding(dp(24), dp(28), dp(24), dp(18));

        FrameLayout icono = new FrameLayout(this);
        GradientDrawable circulo = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFF64B5F6, 0xFF1E88E5});
        circulo.setShape(GradientDrawable.OVAL);
        View baseIcono = new View(this);
        baseIcono.setBackground(circulo);
        icono.addView(baseIcono, new FrameLayout.LayoutParams(dp(84), dp(84)));

        ImageView dibujo = new ImageView(this);
        dibujo.setImageDrawable(iconoBlanco(drawableId("fa_wifi_slash")));
        icono.addView(dibujo, new FrameLayout.LayoutParams(dp(46), dp(46), Gravity.CENTER));
        LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(dp(84), dp(84));
        lpIcono.gravity = Gravity.CENTER_HORIZONTAL;
        cuerpo.addView(icono, lpIcono);

        TextView titulo = new TextView(this);
        titulo.setText("No hay conexión a Internet");
        titulo.setTextSize(21);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(0xFFE3F2FD);
        titulo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitulo.topMargin = dp(18);
        cuerpo.addView(titulo, lpTitulo);

        TextView mensaje = new TextView(this);
        mensaje.setText(destacar("No se puede comprobar si existen nuevas versiones o "
                + "actualizaciones de la aplicación.", "nuevas versiones o actualizaciones"));
        mensaje.setTextSize(15);
        mensaje.setTextColor(0xFFD0D0DC);
        mensaje.setGravity(Gravity.CENTER);
        mensaje.setLineSpacing(dp(4), 1f);
        LinearLayout.LayoutParams lpMensaje = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpMensaje.topMargin = dp(14);
        cuerpo.addView(mensaje, lpMensaje);

        LinearLayout pista = new LinearLayout(this);
        pista.setOrientation(LinearLayout.HORIZONTAL);
        GradientDrawable fondoPista = new GradientDrawable();
        fondoPista.setColor(0x1A64B5F6);
        fondoPista.setCornerRadius(dp(10));
        pista.setBackground(fondoPista);
        View borde = new View(this);
        borde.setBackgroundColor(0xFF42A5F5);
        pista.addView(borde, new LinearLayout.LayoutParams(dp(4),
                ViewGroup.LayoutParams.MATCH_PARENT));
        ImageView iconoPista = new ImageView(this);
        iconoPista.setImageDrawable(iconoColor(drawableId("fa_info"), 0xFF90CAF9));
        iconoPista.setPadding(0, 0, dp(6), 0);
        pista.addView(iconoPista, new LinearLayout.LayoutParams(dp(16), dp(16)));
        TextView textoPista = new TextView(this);
        textoPista.setText(destacar("Revisa tu conexión GPRS o WiFi y vuelve a intentarlo. "
                + "Puedes utilizar el método de Activar/Desactivar el Modo Avión.",
                "GPRS o WiFi", "Activar/Desactivar el Modo Avión"));
        textoPista.setTextSize(14);
        textoPista.setTextColor(0xFFB0B0C0);
        textoPista.setPadding(dp(6), dp(12), dp(14), dp(12));
        textoPista.setLineSpacing(dp(3), 1f);
        pista.addView(textoPista, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams lpPista = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpPista.topMargin = dp(14);
        cuerpo.addView(pista, lpPista);
        caja.addView(cuerpo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Pie: Cancelar gris y Reintentar azul, uno al lado del otro.
        LinearLayout pie = new LinearLayout(this);
        pie.setOrientation(LinearLayout.HORIZONTAL);
        pie.setPadding(dp(24), dp(12), dp(24), dp(26));

        Button cancelar = new Button(this);
        cancelar.setText("Cancelar");
        cancelar.setAllCaps(false);
        cancelar.setTextSize(15);
        cancelar.setTypeface(null, android.graphics.Typeface.BOLD);
        cancelar.setTextColor(0xFFC0C0D0);
        cancelar.setPadding(dp(10), dp(13), dp(10), dp(13));
        GradientDrawable fondoCancelar = new GradientDrawable();
        fondoCancelar.setColor(0xFF2E2E3E);
        fondoCancelar.setCornerRadius(dp(10));
        cancelar.setBackground(fondoCancelar);
        cancelar.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("fa_xmark"), 0xFFC0C0D0), null, null, null);
        cancelar.setCompoundDrawablePadding(dp(8));
        cancelar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { cerrarModalAnimado(dialog, caja); }
        });
        pie.addView(cancelar, new LinearLayout.LayoutParams(0, dp(52), 1f));

        Button reintentar = new Button(this);
        reintentar.setText("Reintentar");
        reintentar.setAllCaps(false);
        reintentar.setTextSize(15);
        reintentar.setTypeface(null, android.graphics.Typeface.BOLD);
        reintentar.setTextColor(Color.WHITE);
        reintentar.setPadding(dp(10), dp(13), dp(10), dp(13));
        GradientDrawable fondoReintentar = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFF1E88E5, 0xFF1565C0});
        fondoReintentar.setCornerRadius(dp(10));
        reintentar.setBackground(fondoReintentar);
        reintentar.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_rotate")), null, null, null);
        reintentar.setCompoundDrawablePadding(dp(8));
        reintentar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                cerrarModalAnimado(dialog, caja, new Runnable() {
                    @Override public void run() { comprobarActualizacion(); }
                });
            }
        });
        LinearLayout.LayoutParams lpReintentar = new LinearLayout.LayoutParams(0, dp(52), 1f);
        lpReintentar.leftMargin = dp(14);
        pie.addView(reintentar, lpReintentar);
        caja.addView(pie, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        dialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override public boolean onKey(DialogInterface d, int keyCode, KeyEvent event) {
                if (keyCode == KeyEvent.KEYCODE_BACK && event.getAction() == KeyEvent.ACTION_UP) {
                    cerrarModalAnimado(dialog, caja);
                    return true;
                }
                return false;
            }
        });

        float escala = android.provider.Settings.Global.getFloat(getContentResolver(),
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        if (escala > 0f) {
            caja.setAlpha(0f);
            caja.setScaleX(0.6f);
            caja.setScaleY(0.6f);
            caja.setTranslationY(dp(60));
            caja.setRotation(-2f);
            barra.setAlpha(0f);
            barra.setTranslationY(-dp(100));
            icono.setAlpha(0f);
            icono.setScaleX(0f);
            icono.setScaleY(0f);
            icono.setRotation(-180f);
            titulo.setAlpha(0f);
            titulo.setTranslationY(dp(18));
            mensaje.setAlpha(0f);
            mensaje.setTranslationY(dp(18));
            pista.setAlpha(0f);
            pista.setTranslationY(dp(18));
            pie.setAlpha(0f);
            pie.setTranslationY(dp(24));
        }

        mostrarDialogo(dialog, caja);
        Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setDimAmount(0.75f);
            ventana.setLayout(getResources().getDisplayMetrics().widthPixels - dp(48),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
        }

        if (escala > 0f) {
            caja.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f).rotation(0f)
                    .setDuration(550).setInterpolator(new OvershootInterpolator(1.4f)).start();
            barra.animate().alpha(1f).translationY(0f).setStartDelay(150).setDuration(500)
                    .setInterpolator(new OvershootInterpolator(1.4f)).start();
            icono.animate().alpha(1f).scaleX(1f).scaleY(1f).rotation(0f)
                    .setStartDelay(300).setDuration(600)
                    .setInterpolator(new OvershootInterpolator(1.4f)).start();
            titulo.animate().alpha(1f).translationY(0f).setStartDelay(500).setDuration(450)
                    .setInterpolator(new DecelerateInterpolator()).start();
            mensaje.animate().alpha(1f).translationY(0f).setStartDelay(620).setDuration(450)
                    .setInterpolator(new DecelerateInterpolator()).start();
            pista.animate().alpha(1f).translationY(0f).setStartDelay(740).setDuration(450)
                    .setInterpolator(new DecelerateInterpolator()).start();
            pie.animate().alpha(1f).translationY(0f).setStartDelay(850).setDuration(450)
                    .setInterpolator(new DecelerateInterpolator()).start();

            ObjectAnimator pulso = ObjectAnimator.ofPropertyValuesHolder(icono,
                    PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 1.06f, 1f),
                    PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 1.06f, 1f));
            pulso.setDuration(2200);
            pulso.setStartDelay(1200);
            pulso.setRepeatCount(ObjectAnimator.INFINITE);
            pulso.setInterpolator(new DecelerateInterpolator());
            pulso.start();
            icono.setTag(pulso);
        }
    }

    private void cerrarModalAnimado(final Dialog dialog, final View caja) {
        cerrarModalAnimado(dialog, caja, null);
    }

    /** Cierre con la misma animación que el modelo: encoge, baja y desaparece. */
    private void cerrarModalAnimado(final Dialog dialog, final View caja, final Runnable despues) {
        float escala = android.provider.Settings.Global.getFloat(getContentResolver(),
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        if (escala == 0f) {
            dialog.dismiss();
            if (despues != null) despues.run();
            return;
        }
        caja.animate().alpha(0f).scaleX(0.9f).scaleY(0.9f).translationY(dp(40))
                .setDuration(250).setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        if (despues != null) despues.run();
                    }
                }).start();
    }

    private LinearLayout tarjetaDialogo() {
        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable fondo = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM, new int[]{0xFF1C1C24, 0xFF14141A});
        fondo.setCornerRadius(dp(32));
        fondo.setStroke(dp(1), 0x14FFFFFF);
        caja.setBackground(fondo);
        caja.setElevation(dp(24));
        caja.setPadding(dp(22), dp(22), dp(22), dp(22));
        return caja;
    }

    private TextView tituloDialogo(String texto) {
        TextView titulo = new TextView(this);
        titulo.setText(texto);
        titulo.setTextSize(20);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(TEXTO);
        titulo.setGravity(Gravity.CENTER);
        return titulo;
    }

    private LinearLayout.LayoutParams tituloParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(14);
        return lp;
    }

    private LinearLayout.LayoutParams subParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        return lp;
    }

    private LinearLayout.LayoutParams marcoParams() {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(64), dp(64));
        lp.gravity = Gravity.CENTER_HORIZONTAL;
        return lp;
    }

    /** Círculo con un icono del tema y un latido suave mientras el modal está abierto. */
    private FrameLayout circuloIcono(String nombreIcono, int color, boolean animar) {
        final FrameLayout marco = new FrameLayout(this);
        GradientDrawable circulo = new GradientDrawable();
        circulo.setShape(GradientDrawable.OVAL);
        circulo.setColor(conAlfa(color, 51));
        circulo.setStroke(dp(1), conAlfa(color, 102));
        View aro = new View(this);
        aro.setBackground(circulo);
        marco.addView(aro, new FrameLayout.LayoutParams(dp(64), dp(64)));

        int id = drawableId(nombreIcono);
        if (id != 0) {
            ImageView icono = new ImageView(this);
            Drawable dibujo = getDrawable(id).mutate();
            dibujo.setColorFilter(color, PorterDuff.Mode.SRC_IN);
            icono.setImageDrawable(dibujo);
            marco.addView(icono, new FrameLayout.LayoutParams(dp(30), dp(30), Gravity.CENTER));
        }

        float escala = android.provider.Settings.Global.getFloat(getContentResolver(),
                android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        if (animar && escala > 0f) {
            final ValueAnimator latido = ValueAnimator.ofFloat(0f, 1f);
            latido.setDuration(1600);
            latido.setRepeatCount(ValueAnimator.INFINITE);
            latido.setRepeatMode(ValueAnimator.REVERSE);
            latido.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    float t = (Float) a.getAnimatedValue();
                    marco.setScaleX(1f + 0.06f * t);
                    marco.setScaleY(1f + 0.06f * t);
                    marco.setAlpha(0.75f + 0.25f * t);
                }
            });
            latido.start();
            marco.setTag(latido);
        }
        return marco;
    }

    private Button botonDialogo(String texto, int inicio, int fin, boolean relleno) {
        return botonDialogo(texto, inicio, fin, relleno, null);
    }

    private Button botonDialogo(String texto, int inicio, int fin, boolean relleno,
                                String nombreIcono) {
        Button b = new Button(this);
        b.setText(texto);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setTextColor(relleno ? Color.WHITE : 0xFFD0D0DC);
        // Sin mínimos del tema para que el texto nunca se recorte en dos columnas.
        b.setMinWidth(0);
        b.setMinimumWidth(0);
        b.setMinHeight(0);
        b.setMinimumHeight(0);
        b.setIncludeFontPadding(false);
        b.setSingleLine(true);
        b.setEllipsize(android.text.TextUtils.TruncateAt.END);
        // Si la ventana es estrecha, baja el tamaño en vez de recortar el texto.
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            b.setAutoSizeTextTypeUniformWithConfiguration(11, 14, 1,
                    android.util.TypedValue.COMPLEX_UNIT_SP);
        }
        b.setPadding(dp(10), dp(10), dp(10), dp(10));
        int idIcono = nombreIcono == null ? 0 : drawableId(nombreIcono);
        if (idIcono != 0) {
            Drawable icono = getDrawable(idIcono).mutate();
            icono.setColorFilter(relleno ? Color.WHITE : 0xFFD0D0DC, PorterDuff.Mode.SRC_IN);
            icono.setBounds(0, 0, dp(15), dp(15));
            b.setCompoundDrawables(icono, null, null, null);
            b.setCompoundDrawablePadding(dp(7));
        }
        if (relleno) {
            GradientDrawable fondo = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, new int[]{inicio, fin});
            fondo.setCornerRadius(dp(100));
            b.setBackground(fondo);
            b.setElevation(dp(8));
        } else {
            GradientDrawable fondo = new GradientDrawable();
            fondo.setCornerRadius(dp(100));
            fondo.setColor(0x0DFFFFFF);
            fondo.setStroke(dp(1), fin != 0 ? fin : 0x1AFFFFFF);
            b.setBackground(fondo);
        }
        efectoPresionado(b);
        return b;
    }

    /** Acción del menú lateral para volver a pedir el acceso directo. */
    private void crearAccesoDirectoDesdeMenu() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            aviso("Disponible en Android 8 o superior");
        } else if (!AccesoDirecto.disponible(this)) {
            aviso("Tu launcher no permite crear accesos directos");
        } else if (!AccesoDirecto.pedir(this)) {
            aviso("No se pudo crear el acceso directo");
        }
    }

    /** Primer arranque: ofrece crear el acceso directo en la pantalla de inicio. */
    private void mostrarDialogoAccesoDirecto() {
        if (isFinishing() || isDestroyed()) return;
        AccesoDirecto.marcarPreguntado(this);

        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        LinearLayout caja = tarjetaDialogo();
        caja.addView(circuloIcono("fa_house", ACENTO, true), marcoParams());
        caja.addView(tituloDialogo("Acceso directo"), tituloParams());

        TextView texto = new TextView(this);
        texto.setText("Crea un acceso directo en la pantalla de inicio para abrir Visiones BancoAcred con un solo toque.");
        texto.setTextSize(14);
        texto.setTextColor(TEXTO_SUAVE);
        texto.setGravity(Gravity.CENTER);
        texto.setLineSpacing(dp(3), 1f);
        caja.addView(texto, subParams());

        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams lpFila = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpFila.topMargin = dp(20);

        Button ahoraNo = botonDialogo("Ahora no", 0, 0, false, "fa_xmark");
        ahoraNo.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                continuarChequeoAlEntrar();
            }
        });
        LinearLayout.LayoutParams lpNo = new LinearLayout.LayoutParams(0, dp(48), 1f);
        lpNo.rightMargin = dp(6);
        fila.addView(ahoraNo, lpNo);

        Button crear = botonDialogo("Crear", ACENTO, ACENTO_SUAVE, true, "fa_plus");
        crear.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                if (!AccesoDirecto.pedir(MainActivity.this)) {
                    aviso("El launcher no permite crear accesos directos");
                }
                continuarChequeoAlEntrar();
            }
        });
        LinearLayout.LayoutParams lpSi = new LinearLayout.LayoutParams(0, dp(48), 1f);
        lpSi.leftMargin = dp(6);
        fila.addView(crear, lpSi);

        caja.addView(fila, lpFila);
        mostrarDialogo(dialog, caja);
    }

    /** Tras resolver el acceso directo, continúa con la comprobación automática. */
    private void continuarChequeoAlEntrar() {
        if (contenido == null || isFinishing() || isDestroyed()) return;
        contenido.postDelayed(new Runnable() {
            @Override public void run() {
                if (!isFinishing() && !isDestroyed()) comprobarActualizacionAlEntrar();
            }
        }, 600);
    }

    private void mostrarDialogo(final Dialog dialog, final View caja) {
        dialog.setContentView(caja);
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface d) { cancelarLatidos(caja); }
        });
        Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            ventana.setDimAmount(0.62f);
        }
        dialog.show();
        if (ventana != null) {
            int ancho = Math.min(dp(410),
                    getResources().getDisplayMetrics().widthPixels - dp(28));
            ventana.setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
    }

    private static void cancelarLatidos(View vista) {
        Object marca = vista.getTag();
        if (marca instanceof ValueAnimator) ((ValueAnimator) marca).cancel();
        if (vista instanceof ViewGroup) {
            ViewGroup grupo = (ViewGroup) vista;
            for (int i = 0; i < grupo.getChildCount(); i++) {
                cancelarLatidos(grupo.getChildAt(i));
            }
        }
    }

    private static int conAlfa(int color, int alfa) {
        return Color.argb(alfa, Color.red(color), Color.green(color), Color.blue(color));
    }

    private static String recortar(String texto, int maximo) {
        String limpio = texto.replace("\r", "").trim();
        return limpio.length() <= maximo ? limpio : limpio.substring(0, maximo).trim() + "…";
    }

    private int drawableId(String nombre) {
        return getResources().getIdentifier(nombre, "drawable", getPackageName());
    }

    /** Recorta el margen transparente del logo para que llene todo el círculo. */
    private Bitmap logoRecortado(int idLogo) {
        if (idLogo == 0) return null;
        if (logoRecortadoCache != null && !logoRecortadoCache.isRecycled()) {
            return logoRecortadoCache;
        }
        Bitmap original = BitmapFactory.decodeResource(getResources(), idLogo);
        if (original == null) return null;
        int ancho = original.getWidth();
        int alto = original.getHeight();
        int minX = ancho;
        int minY = alto;
        int maxX = -1;
        int maxY = -1;
        int[] fila = new int[ancho];
        for (int y = 0; y < alto; y++) {
            original.getPixels(fila, 0, ancho, 0, y, ancho, 1);
            for (int x = 0; x < ancho; x++) {
                if ((fila[x] >>> 24) <= 8) continue;
                if (x < minX) minX = x;
                if (x > maxX) maxX = x;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
            }
        }
        if (maxX < minX || maxY < minY) {
            logoRecortadoCache = original;
            return logoRecortadoCache;
        }
        logoRecortadoCache = Bitmap.createBitmap(original, minX, minY,
                maxX - minX + 1, maxY - minY + 1);
        return logoRecortadoCache;
    }

    private void aplicarStatusBar() {
        Window ventana = getWindow();
        ventana.setStatusBarColor(FONDO);
        ventana.setNavigationBarColor(FONDO);
        if (Build.VERSION.SDK_INT >= 23) {
            int flags = ventana.getDecorView().getSystemUiVisibility();
            flags &= ~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            if (Build.VERSION.SDK_INT >= 26) {
                flags &= ~View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
            }
            ventana.getDecorView().setSystemUiVisibility(flags);
        }
    }

    private void cambiarTema(final boolean azul) {
        if (cambiandoTema || Tema.esAzul(this) == azul) return;
        cambiandoTema = true;
        reabrirMenuTrasTema = true;
        Tema.guardar(this, azul);
        // Se recrea en el siguiente ciclo y, al volver, el menú lateral se
        // abre otra vez para que el cambio de tema no lo cierre.
        contenido.post(new Runnable() {
            @Override public void run() {
                try {
                    recreate();
                } catch (Exception e) {
                    cambiandoTema = false;
                }
            }
        });
    }

    /** Menú lateral propio, con animación de entrada y de salida. */
    private void mostrarMenu() {
        if (menuDialog != null && menuDialog.isShowing()) return;
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        menuDialog = dialog;
        // El cierre siempre pasa por cerrar.run() para no perder la animación.
        dialog.setCancelable(false);

        final FrameLayout marco = new FrameLayout(this);
        marco.setBackgroundColor(0xB3000000);

        // Sombra derecha del sidebar: 6px 0 24px rgba(0,0,0,0.5).
        View sombra = new View(this);
        sombra.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{0x80000000, 0x00000000}));
        FrameLayout.LayoutParams lpSombra = new FrameLayout.LayoutParams(
                dp(24), ViewGroup.LayoutParams.MATCH_PARENT);
        lpSombra.leftMargin = dp(280);
        marco.addView(sombra, lpSombra);

        final LinearLayout panel = new LinearLayout(this);
        panel.setOrientation(LinearLayout.VERTICAL);
        panel.setBackground(sidebarPanelFondo());
        panel.setClickable(true);
        panel.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { }
        });

        final boolean[] cerrando = new boolean[1];
        accionPendienteMenu = null;
        final Runnable cerrar = new Runnable() {
            @Override public void run() {
                if (cerrando[0]) return;
                cerrando[0] = true;
                panel.animate().cancel();
                panel.animate().translationX(-dp(280)).setDuration(180)
                        .setInterpolator(new AccelerateInterpolator())
                        .withEndAction(new Runnable() {
                            @Override public void run() {
                                dialog.dismiss();
                                if (menuDialog == dialog) menuDialog = null;
                                Runnable accion = accionPendienteMenu;
                                accionPendienteMenu = null;
                                if (accion != null) accion.run();
                            }
                        }).start();
            }
        };

        // Cabecera con degradado, montañas, sol, estrellas y X de cierre.
        final View cabeceraLateral = sidebarCabecera(cerrar);
        panel.addView(cabeceraLateral, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(100)));

        View separadorSuperior = new View(this);
        separadorSuperior.setBackgroundColor(0x1FFFFFFF);
        panel.addView(separadorSuperior, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1));

        ScrollView nav = new ScrollView(this);
        nav.setBackgroundColor(SIDEBAR_FONDO);
        nav.setPadding(0, dp(8), 0, dp(8));
        nav.setClipToPadding(false);
        nav.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
        nav.setVerticalScrollBarEnabled(true);
        nav.setScrollBarSize(dp(6));
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            nav.setVerticalScrollbarThumbDrawable(tarjeta(0x26FFFFFF, 0, 3, 0));
        }
        LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);

        lista.addView(seccionMenu("OPERACIONES"));
        agregarItemMenu(lista, cerrar, "Trabajadores", "fa_users", 0, new Runnable() {
            @Override public void run() { mostrarTrabajadores(); }
        }, pantalla == 0, String.valueOf(db.listaTrabajadores("").size()));
        agregarItemMenu(lista, cerrar, "Acreditaciones", "fa_money", 0, new Runnable() {
            @Override public void run() { mostrarAcreditaciones(); }
        }, pantalla == 1, String.valueOf(db.listaAcreditaciones().size()));
        agregarItemMenu(lista, cerrar, "Acreditación temporal", "fa_bolt", 0, new Runnable() {
            @Override public void run() { mostrarAcreditacionTemporal(); }
        }, pantalla == 3, filasTemporales.isEmpty() ? null
                : String.valueOf(filasTemporales.size()));
        agregarItemMenu(lista, cerrar, "Domiciliación de Tarjetas", "fa_credit_card", 0, new Runnable() {
            @Override public void run() { preguntarTipoDomiciliacion(); }
        }, pantalla == 4 || pantalla == 5,
                (seleccionDomiciliacion.isEmpty() && filasDomiciliacionOtros.isEmpty()) ? null
                        : String.valueOf(seleccionDomiciliacion.size()
                                + filasDomiciliacionOtros.size()));
        agregarItemMenu(lista, cerrar, "Generador de CRC", "fa_wrench", 0, new Runnable() {
            @Override public void run() { mostrarGeneradorCrc(); }
        }, false, null);
        lista.addView(seccionMenu("PROCESAMIENTO DE LOS DATOS"));
        agregarItemMenu(lista, cerrar, "EXPORTAR DATOS", "fa_export", 0, new Runnable() {
            @Override public void run() { modalExportar(); }
        }, pantalla == 2, null);
        agregarItemMenu(lista, cerrar, "IMPORTAR DATOS", "fa_download", 0, new Runnable() {
            @Override public void run() { modalImportar(); }
        }, false, null);
        agregarItemMenu(lista, cerrar, "ELIMINAR DATOS", "fa_database", BS_DANGER, new Runnable() {
            @Override public void run() { modalMantenimiento(); }
        }, false, null);

        lista.addView(separadorMenu());
        agregarSliderTema(lista, cerrar);

        lista.addView(separadorMenu());
        agregarItemMenu(lista, cerrar, "Crear acceso directo", "fa_house", 0, new Runnable() {
            @Override public void run() { crearAccesoDirectoDesdeMenu(); }
        }, false, null);
        agregarItemMenu(lista, cerrar, "Ayuda", "fa_circle_question", 0, new Runnable() {
            @Override public void run() { mostrarAyuda(); }
        }, false, null);
        agregarItemMenu(lista, cerrar, "Autor y Actualiz.", "fa_rotate", 0, new Runnable() {
            @Override public void run() { mostrarSobre(); }
        }, false, null);
        agregarItemMenu(lista, cerrar, "Salir", "fa_exit", BS_SUCCESS, new Runnable() {
            @Override public void run() { confirmarSalida(); }
        }, false, null);

        nav.addView(lista, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(nav, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        final View pieLateral = sidebarStatus();
        LinearLayout.LayoutParams lpStatus = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        panel.addView(pieLateral, lpStatus);

        FrameLayout.LayoutParams paramsPanel = new FrameLayout.LayoutParams(
                dp(280), ViewGroup.LayoutParams.MATCH_PARENT);
        paramsPanel.gravity = Gravity.START;
        marco.addView(panel, paramsPanel);

        // La ventana del menú ocupa toda la pantalla (Android 15 fuerza edge-to-edge),
        // así que la cabecera y el pie se calculan con las barras reales de cada
        // dispositivo. Antes se sumaba un valor fijo (navigation_bar_height) y el pie
        // quedaba tapado por la barra de gestos o flotando en pantallas grandes.
        marco.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            private int ultimoArriba = -1;
            private int ultimoAbajo = -1;
            private int ultimoIzquierda = -1;

            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int arriba;
                int abajo;
                int izquierda;
                if (Build.VERSION.SDK_INT >= 30) {
                    android.graphics.Insets barras = insets.getInsets(
                            WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    arriba = barras.top;
                    abajo = barras.bottom;
                    izquierda = barras.left;
                } else {
                    arriba = insets.getSystemWindowInsetTop();
                    abajo = insets.getSystemWindowInsetBottom();
                    izquierda = insets.getSystemWindowInsetLeft();
                }
                if (arriba == ultimoArriba && abajo == ultimoAbajo
                        && izquierda == ultimoIzquierda) return insets;
                ultimoArriba = arriba;
                ultimoAbajo = abajo;
                ultimoIzquierda = izquierda;

                // En horizontal el panel queda junto al notch/cámara; se separa
                // lo justo para que el contenido no quede recortado.
                paramsPanel.leftMargin = izquierda;
                panel.setLayoutParams(paramsPanel);
                lpSombra.leftMargin = dp(280) + izquierda;
                sombra.setLayoutParams(lpSombra);

                // Cabecera: el degradado sigue llegando al borde superior, pero el
                // logo, el título y la X bajan para no quedar bajo la barra de estado.
                LinearLayout.LayoutParams lpCab = (LinearLayout.LayoutParams)
                        cabeceraLateral.getLayoutParams();
                lpCab.height = dp(100) + arriba;
                cabeceraLateral.setLayoutParams(lpCab);
                cabeceraLateral.setPadding(0, arriba, 0, 0);

                // Pie: ocupa también la franja de la barra de navegación, con el texto
                // y la pastilla por encima de los gestos, y queda siempre al final.
                LinearLayout.LayoutParams lpPie = (LinearLayout.LayoutParams)
                        pieLateral.getLayoutParams();
                lpPie.height = dp(44) + abajo;
                pieLateral.setLayoutParams(lpPie);
                pieLateral.setPadding(0, 0, 0, abajo);
                return insets;
            }
        });
        marco.post(new Runnable() {
            @Override public void run() { marco.requestApplyInsets(); }
        });
        marco.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { cerrar.run(); }
        });

        dialog.setContentView(marco);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
            dialog.getWindow().setDimAmount(0f);
            // El tema del diálogo trae su propia animación de ventana; sin esto
            // el panel se ve aparecer una vez por la ventana y otra por el slide.
            dialog.getWindow().setWindowAnimations(0);
            // Edge-to-edge: así llegan los insets reales y el pie puede pintar
            // hasta el borde inferior en pantallas con gestos o con botones.
            if (Build.VERSION.SDK_INT >= 30) {
                dialog.getWindow().setDecorFitsSystemWindows(false);
            }
        }
        dialog.setOnKeyListener(new DialogInterface.OnKeyListener() {
            @Override public boolean onKey(DialogInterface d, int tecla, KeyEvent evento) {
                if (tecla == KeyEvent.KEYCODE_BACK && evento.getAction() == KeyEvent.ACTION_UP) {
                    cerrar.run();
                    return true;
                }
                return false;
            }
        });
        // Fuera de pantalla ANTES del primer dibujo: si se mueve después, el
        // usuario ve el panel completo y luego el slide otra vez.
        panel.setTranslationX(-dp(280));
        dialog.show();
        panel.post(new Runnable() {
            @Override public void run() {
                if (cerrando[0]) return;
                panel.animate().translationX(0).setDuration(220)
                        .setInterpolator(new DecelerateInterpolator()).start();
            }
        });
    }

    /** Opción del sidebar clonando .nav-item: icono 22, texto 15, badge y estado activo. */
    private void agregarItemMenu(LinearLayout lista, final Runnable cerrar, String texto,
                                 String icono, int color, final Runnable accion,
                                 boolean activo, String badge) {
        FrameLayout fila = new FrameLayout(this);
        LinearLayout.LayoutParams filaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        filaLp.topMargin = 0;
        filaLp.bottomMargin = 0;
        filaLp.rightMargin = dp(10);

        View barra = new View(this);
        barra.setBackground(barraActivaSidebar());
        barra.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        barra.setVisibility(activo ? View.VISIBLE : View.INVISIBLE);
        FrameLayout.LayoutParams lpBarra = new FrameLayout.LayoutParams(dp(4), dp(24));
        lpBarra.gravity = Gravity.CENTER_VERTICAL;
        fila.addView(barra, lpBarra);

        LinearLayout item = new LinearLayout(this);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER_VERTICAL);
        item.setPadding(dp(20), 0, dp(20), 0);
        item.setClickable(true);
        item.setActivated(activo);
        ColorStateList colores = coloresItemSidebar(activo, color);
        item.setBackground(fondoItemSidebar(activo, 10));

        ImageView imagen = new ImageView(this);
        imagen.setImageResource(drawableId(icono));
        imagen.setImageTintList(colores);
        imagen.setScaleType(ImageView.ScaleType.FIT_CENTER);
        item.addView(imagen, new LinearLayout.LayoutParams(dp(22), dp(22)));

        TextView etiqueta = new TextView(this);
        etiqueta.setText(texto);
        etiqueta.setTextSize(15);
        etiqueta.setTextColor(colores);
        etiqueta.setTypeface(null, activo ? android.graphics.Typeface.BOLD
                : android.graphics.Typeface.NORMAL);
        etiqueta.setSingleLine(true);
        etiqueta.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lpTexto = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTexto.leftMargin = dp(16);
        item.addView(etiqueta, lpTexto);

        if (badge != null) {
            TextView cantidad = new TextView(this);
            cantidad.setText(badge);
            cantidad.setTextSize(11);
            cantidad.setTypeface(null, android.graphics.Typeface.BOLD);
            cantidad.setTextColor(Color.WHITE);
            GradientDrawable fondoBadge = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, new int[]{
                            mezclar(ACENTO_INVERSO, Color.WHITE, 0.18f), ACENTO_INVERSO});
            fondoBadge.setCornerRadius(dp(12));
            cantidad.setBackground(fondoBadge);
            cantidad.setPadding(dp(8), dp(2), dp(8), dp(2));
            cantidad.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lpBadge = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpBadge.leftMargin = dp(16);
            item.addView(cantidad, lpBadge);
        }

        item.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                accionPendienteMenu = accion;
                cerrar.run();
            }
        });
        efectoNavPresionado(item);
        FrameLayout.LayoutParams lpItem = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lpItem.leftMargin = dp(10);
        fila.addView(item, lpItem);
        lista.addView(fila, filaLp);
    }

    /** Mezcla un color con el fondo para obtener un relleno tenue de tarjeta. */
    private int mezclarConFondo(int color, float parteFondo) {
        float parteColor = 1f - parteFondo;
        return Color.rgb(
                (int) (Color.red(color) * parteColor + Color.red(FONDO) * parteFondo),
                (int) (Color.green(color) * parteColor + Color.green(FONDO) * parteFondo),
                (int) (Color.blue(color) * parteColor + Color.blue(FONDO) * parteFondo));
    }

    /** Fondo .nav-item: activo azul, hover blanco 6%, presionado igual al hover. */
    private Drawable fondoItemSidebar(boolean activo, float radio) {
        GradientDrawable activoFondo = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0x401E88E5, 0x401565C0});
        activoFondo.setCornerRadius(dp((int) radio));
        GradientDrawable hover = tarjeta(0x0FFFFFFF, 0, (int) radio, 0);
        GradientDrawable normal = tarjeta(Color.TRANSPARENT, 0, (int) radio, 0);
        StateListDrawable estados = new StateListDrawable();
        estados.addState(new int[]{android.R.attr.state_activated}, activoFondo);
        estados.addState(new int[]{android.R.attr.state_pressed}, hover);
        estados.addState(new int[]{android.R.attr.state_hovered}, hover);
        estados.addState(new int[]{}, normal);
        return estados;
    }

    /** Colores de texto/icono del .nav-item en sus cuatro estados. */
    private ColorStateList coloresItemSidebar(boolean activo, int color) {
        int normal = color == 0 ? 0xFFC0C0D0 : color;
        int sobre = color == 0 ? 0xFFE3F2FD : color;
        int activoColor = color == 0 ? 0xFF90CAF9 : color;
        return new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_activated},
                        new int[]{android.R.attr.state_hovered},
                        new int[]{android.R.attr.state_pressed},
                        new int[]{}
                },
                new int[]{activoColor, sobre, sobre, normal});
    }

    /** Barra izquierda del item activo: degradado vertical y resplandor azul. */
    private Drawable barraActivaSidebar() {
        return new Drawable() {
            private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override public void draw(Canvas canvas) {
                Rect b = getBounds();
                Shader shader = new LinearGradient(b.left, b.top, b.left, b.bottom,
                        new int[]{0xFF64B5F6, 0xFF1E88E5}, null, Shader.TileMode.CLAMP);
                pintura.setShader(shader);
                pintura.setShadowLayer(dp(4), 0, 0, 0xB364B5F6);
                canvas.drawRoundRect(b.left, b.top, b.right, b.bottom, dp(2), dp(2), pintura);
                pintura.setShadowLayer(0, 0, 0, 0);
                pintura.setShader(null);
            }

            @Override public void setAlpha(int alpha) { pintura.setAlpha(alpha); invalidateSelf(); }
            @Override public void setColorFilter(ColorFilter cf) {
                pintura.setColorFilter(cf);
                invalidateSelf();
            }
            @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        };
    }

    /** Hover real con ratón y escala 0.98 al presionar, como :hover / :active. */
    private void efectoNavPresionado(final View vista) {
        vista.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent evento) {
                int accion = evento.getActionMasked();
                if (accion == MotionEvent.ACTION_DOWN) {
                    v.animate().cancel();
                    v.animate().scaleX(0.98f).scaleY(0.98f).setDuration(120).start();
                } else if (accion == MotionEvent.ACTION_UP
                        || accion == MotionEvent.ACTION_CANCEL) {
                    v.animate().cancel();
                    v.animate().scaleX(1f).scaleY(1f).setDuration(120).start();
                }
                return false;
            }
        });
        vista.setOnHoverListener(new View.OnHoverListener() {
            @Override public boolean onHover(View v, MotionEvent evento) {
                int accion = evento.getActionMasked();
                if (accion == MotionEvent.ACTION_HOVER_ENTER) v.setHovered(true);
                else if (accion == MotionEvent.ACTION_HOVER_EXIT) v.setHovered(false);
                return false;
            }
        });
    }

    /** Selector deslizante Azul / Oscuro con el mismo estilo de los nav-items. */
    private void agregarSliderTema(LinearLayout panel, final Runnable cerrar) {
        final boolean azul = Tema.esAzul(this);

        FrameLayout fila = new FrameLayout(this);
        LinearLayout.LayoutParams filaLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(44));
        filaLp.topMargin = 0;
        filaLp.bottomMargin = 0;
        filaLp.rightMargin = dp(10);

        LinearLayout pista = new LinearLayout(this);
        pista.setOrientation(LinearLayout.HORIZONTAL);
        pista.setGravity(Gravity.CENTER_VERTICAL);
        pista.setBackground(tarjeta(SIDEBAR_SELECTOR, 0x14FFFFFF, 22, 1));
        pista.setPadding(dp(4), dp(4), dp(4), dp(4));

        LinearLayout opcionOscuro = opcionTema("OSCURO", !azul, "fa_moon");
        LinearLayout opcionAzul = opcionTema("AZUL", azul, "fa_cloud");
        opcionOscuro.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                accionPendienteMenu = new Runnable() {
                    @Override public void run() { cambiarTema(false); }
                };
                cerrar.run();
            }
        });
        opcionAzul.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                accionPendienteMenu = new Runnable() {
                    @Override public void run() { cambiarTema(true); }
                };
                cerrar.run();
            }
        });

        pista.addView(opcionOscuro, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        pista.addView(opcionAzul, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.MATCH_PARENT, 1f));
        FrameLayout.LayoutParams lpPista = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lpPista.leftMargin = dp(10);
        fila.addView(pista, lpPista);
        panel.addView(fila, filaLp);
    }

    private LinearLayout opcionTema(String texto, boolean activo, String nombreIcono) {
        LinearLayout opcion = new LinearLayout(this);
        opcion.setOrientation(LinearLayout.HORIZONTAL);
        opcion.setGravity(Gravity.CENTER);
        opcion.setPadding(dp(10), dp(10), dp(10), dp(10));
        opcion.setClickable(true);
        opcion.setActivated(activo);
        ColorStateList colores = coloresItemSidebar(activo, 0);
        opcion.setBackground(fondoItemSidebar(activo, 18));

        ImageView icono = new ImageView(this);
        icono.setImageResource(drawableId(nombreIcono));
        icono.setImageTintList(colores);
        icono.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(dp(15), dp(15));
        lpIcono.rightMargin = dp(8);
        opcion.addView(icono, lpIcono);

        TextView textoVista = new TextView(this);
        textoVista.setText(texto);
        textoVista.setTextSize(13);
        textoVista.setTypeface(null, android.graphics.Typeface.BOLD);
        textoVista.setTextColor(colores);
        opcion.addView(textoVista, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        efectoNavPresionado(opcion);
        return opcion;
    }

    private TextView seccionMenu(String texto) {
        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextSize(11);
        t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setTextColor(SIDEBAR_SECCION);
        t.setPadding(dp(20), dp(10), dp(20), dp(2));
        t.setSingleLine(true);
        return t;
    }

    private View separadorMenu() {
        View v = new View(this);
        v.setBackgroundColor(0x1FFFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 1);
        lp.leftMargin = dp(16);
        lp.rightMargin = dp(16);
        lp.topMargin = dp(6);
        lp.bottomMargin = dp(6);
        v.setLayoutParams(lp);
        return v;
    }

    /** Fondo del panel según el tema, con borde derecho blanco 6%. */
    private Drawable sidebarPanelFondo() {
        return new Drawable() {
            private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override public void draw(Canvas canvas) {
                Rect b = getBounds();
                pintura.setColor(SIDEBAR_FONDO);
                canvas.drawRect(b.left, b.top, b.right, b.bottom, pintura);
                pintura.setColor(0x0FFFFFFF);
                canvas.drawRect(b.right - 1, b.top, b.right, b.bottom, pintura);
            }

            @Override public void setAlpha(int alpha) { pintura.setAlpha(alpha); invalidateSelf(); }
            @Override public void setColorFilter(ColorFilter cf) {
                pintura.setColorFilter(cf);
                invalidateSelf();
            }
            @Override public int getOpacity() { return PixelFormat.OPAQUE; }
        };
    }

    /** Cabecera del modelo: icono real, título, versión, crédito y X para cerrar. */
    private View sidebarCabecera(final Runnable cerrar) {
        FrameLayout cabecera = new FrameLayout(this);
        cabecera.setBackground(new SidebarCabeceraDrawable());

        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setPadding(dp(20), dp(16), dp(10), dp(12));

        ImageView logo = new ImageView(this);
        int idLogo = drawableId("visioneslogo");
        Bitmap bitmapLogo = logoRecortado(idLogo != 0 ? idLogo : drawableId("app_icon"));
        if (bitmapLogo != null) {
            logo.setImageBitmap(bitmapLogo);
        } else {
            logo.setImageResource(idLogo != 0 ? idLogo : drawableId("app_icon"));
        }
        logo.setScaleType(ImageView.ScaleType.FIT_XY);
        logo.setAdjustViewBounds(false);
        logo.setBackground(null);
        logo.setPadding(0, 0, 0, 0);
        fila.addView(logo, new LinearLayout.LayoutParams(dp(48), dp(48)));

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpTextos = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTextos.leftMargin = dp(14);
        fila.addView(textos, lpTextos);

        TextView titulo = new TextView(this);
        titulo.setText("BancoAcred");
        titulo.setTextSize(17);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(Color.WHITE);
        titulo.setShadowLayer(dp(6), 0, dp(2), 0x80000000);
        titulo.setSingleLine(true);
        titulo.setEllipsize(android.text.TextUtils.TruncateAt.END);
        titulo.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        textos.addView(titulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText(AppInfo.versionCompleta(this));
        subtitulo.setTextSize(11);
        subtitulo.setTextColor(temaAzul ? 0xFFBBDEFB : 0xFFC9C9D6);
        subtitulo.setShadowLayer(dp(4), 0, dp(1), 0x80000000);
        subtitulo.setSingleLine(true);
        subtitulo.setEllipsize(android.text.TextUtils.TruncateAt.END);
        subtitulo.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        LinearLayout.LayoutParams lpSub = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSub.topMargin = dp(2);
        textos.addView(subtitulo, lpSub);

        TextView credito = new TextView(this);
        credito.setText("Unicornio Software® (USC © "
                + AppInfo.anioActual() + ")");
        credito.setTextSize(11);
        credito.setTextColor(temaAzul ? 0xFFD8E6F5 : 0xFFB0B0BE);
        credito.setShadowLayer(dp(3), 0, dp(1), 0x80000000);
        credito.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
        credito.setSingleLine(true);
        credito.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams lpCredito = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCredito.topMargin = dp(3);
        textos.addView(credito, lpCredito);

        cabecera.addView(fila, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        ImageButton cerrarX = new ImageButton(this);
        Drawable glifoX = iconoColor(drawableId("fa_xmark"),
                temaAzul ? 0xFFE3F2FD : 0xFFE8E8F0);
        if (glifoX != null) glifoX.setBounds(0, 0, dp(18), dp(18));
        cerrarX.setImageDrawable(glifoX);
        cerrarX.setScaleType(ImageView.ScaleType.CENTER);
        GradientDrawable fondoX = new GradientDrawable();
        fondoX.setShape(GradientDrawable.OVAL);
        fondoX.setColor(0x33000000);
        fondoX.setStroke(dp(1), 0x26FFFFFF);
        cerrarX.setBackground(fondoX);
        cerrarX.setPadding(dp(7), dp(7), dp(7), dp(7));
        cerrarX.setContentDescription("Cerrar menú");
        cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { cerrar.run(); }
        });
        efectoXSidebar(cerrarX, glifoX, fondoX);
        FrameLayout.LayoutParams lpX = new FrameLayout.LayoutParams(
                dp(36), dp(36), Gravity.TOP | Gravity.END);
        lpX.topMargin = dp(28);
        lpX.rightMargin = dp(12);
        cabecera.addView(cerrarX, lpX);
        return cabecera;
    }

    /** Barra inferior fija con nombre de la app y versión en pastilla azul. */
    private View sidebarStatus() {
        FrameLayout estado = new FrameLayout(this);
        estado.setBackground(sidebarStatusFondo());

        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_VERTICAL);
        fila.setPadding(dp(20), dp(12), dp(20), dp(12));

        TextView nombre = new TextView(this);
        nombre.setText("BancoAcred");
        nombre.setTextSize(12);
        nombre.setTypeface(null, android.graphics.Typeface.BOLD);
        nombre.setTextColor(0xFFD0D0DC);
        nombre.setSingleLine(true);
        nombre.setEllipsize(android.text.TextUtils.TruncateAt.END);
        fila.addView(nombre, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView version = new TextView(this);
        version.setText(AppInfo.versionCompleta(this));
        version.setTextSize(11);
        version.setTypeface(null, android.graphics.Typeface.BOLD);
        version.setTextColor(SIDEBAR_VERSION);
        GradientDrawable fondo = tarjeta(SIDEBAR_VERSION_FONDO, 0, 10, 0);
        version.setBackground(fondo);
        version.setPadding(dp(8), dp(3), dp(8), dp(3));
        LinearLayout.LayoutParams lpVersion = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVersion.leftMargin = dp(8);
        fila.addView(version, lpVersion);

        estado.addView(fila, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        // Tocar el pie consulta si hay una versión nueva y compara con la instalada.
        estado.setContentDescription("Versión instalada; tocar para buscar actualizaciones");
        estado.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { consultarVersionPie(); }
        });
        return estado;
    }

    private Drawable sidebarStatusFondo() {
        return new Drawable() {
            private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);

            @Override public void draw(Canvas canvas) {
                Rect b = getBounds();
                pintura.setColor(SIDEBAR_ESTADO);
                canvas.drawRect(b.left, b.top, b.right, b.bottom, pintura);
                pintura.setColor(0x14FFFFFF);
                canvas.drawRect(b.left, b.top, b.right, b.top + 1, pintura);
            }

            @Override public void setAlpha(int alpha) { pintura.setAlpha(alpha); invalidateSelf(); }
            @Override public void setColorFilter(ColorFilter cf) {
                pintura.setColorFilter(cf);
                invalidateSelf();
            }
            @Override public int getOpacity() { return PixelFormat.OPAQUE; }
        };
    }

    /** SVG de fondo de la cabecera dibujado de forma nativa (280 x 120). */
    private class SidebarCabeceraDrawable extends Drawable {
        private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private int alfa = 255;

        @Override public void draw(Canvas canvas) {
            Rect b = getBounds();
            if (b.width() <= 0 || b.height() <= 0) return;
            float escala = Math.max(b.width() / 280f, b.height() / 120f);
            float dx = (b.width() - 280f * escala) / 2f;
            float dy = (b.height() - 120f * escala) / 2f;
            canvas.save();
            canvas.translate(dx, dy);
            canvas.scale(escala, escala);
            pintura.setAlpha(alfa);
            pintura.setShader(new LinearGradient(0, 0, 0, 120,
                    new int[]{SB_CAB_INICIO, SB_CAB_MEDIO, SB_CAB_FIN},
                    new float[]{0f, 0.55f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawRect(0, 0, 280, 120, pintura);

            pintura.setShader(new RadialGradient(210, 34, 26,
                    new int[]{0xF2FFF8E1, 0x8CFFD54F, 0x00FFB300},
                    new float[]{0f, 0.6f, 1f}, Shader.TileMode.CLAMP));
            canvas.drawCircle(210, 34, 26, pintura);
            pintura.setShader(null);
            pintura.setColor(0xE6FFF8E1);
            canvas.drawCircle(210, 34, 11, pintura);

            pintura.setShader(new LinearGradient(0, 0, 0, 120,
                    new int[]{SB_MONTE1_INI, SB_MONTE1_FIN}, null, Shader.TileMode.CLAMP));
            Path montana1 = new Path();
            montana1.moveTo(0, 88);
            montana1.lineTo(48, 44);
            montana1.lineTo(92, 76);
            montana1.lineTo(134, 40);
            montana1.lineTo(182, 80);
            montana1.lineTo(228, 52);
            montana1.lineTo(280, 86);
            montana1.lineTo(280, 120);
            montana1.lineTo(0, 120);
            montana1.close();
            canvas.drawPath(montana1, pintura);

            pintura.setShader(new LinearGradient(0, 0, 0, 120,
                    new int[]{SB_MONTE2_INI, SB_MONTE2_FIN}, null, Shader.TileMode.CLAMP));
            Path montana2 = new Path();
            montana2.moveTo(0, 100);
            montana2.lineTo(42, 62);
            montana2.lineTo(84, 92);
            montana2.lineTo(128, 58);
            montana2.lineTo(172, 94);
            montana2.lineTo(220, 70);
            montana2.lineTo(280, 104);
            montana2.lineTo(280, 120);
            montana2.lineTo(0, 120);
            montana2.close();
            canvas.drawPath(montana2, pintura);

            pintura.setShader(null);
            pintura.setColor(SB_OLA);
            Path ola = new Path();
            ola.moveTo(0, 108);
            ola.quadTo(70, 96, 140, 108);
            ola.quadTo(210, 120, 280, 108);
            ola.lineTo(280, 120);
            ola.lineTo(0, 120);
            ola.close();
            canvas.drawPath(ola, pintura);

            canvas.drawCircle(34, 20, 1.2f, estrella(0xB3FFFFFF));
            canvas.drawCircle(72, 14, 1f, estrella(0x8CFFFFFF));
            canvas.drawCircle(118, 26, 1.1f, estrella(0x99FFFFFF));
            canvas.drawCircle(160, 16, 0.9f, estrella(0x80FFFFFF));
            canvas.drawCircle(252, 18, 1f, estrella(0x99FFFFFF));
            canvas.restore();
        }

        private Paint estrella(int color) {
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
            p.setColor(color);
            p.setAlpha(alfa);
            return p;
        }

        @Override public void setAlpha(int alpha) { alfa = alpha; invalidateSelf(); }
        @Override public void setColorFilter(ColorFilter cf) { invalidateSelf(); }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Tarjeta base para los modales de opciones del menú lateral. */
    private LinearLayout cajaOpciones(String etiqueta, String titulo, String mensaje,
                                      int color, String nombreIcono) {
        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, color, 16, 2));
        caja.setPadding(dp(18), dp(18), dp(18), dp(16));

        View franja = new View(this);
        franja.setBackgroundColor(color);
        caja.addView(franja, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        LinearLayout encabezado = new LinearLayout(this);
        encabezado.setOrientation(LinearLayout.HORIZONTAL);
        encabezado.setGravity(Gravity.CENTER_VERTICAL);
        encabezado.setPadding(0, dp(10), 0, 0);
        ImageView icono = new ImageView(this);
        icono.setImageDrawable(iconoBlanco(drawableId(nombreIcono)));
        icono.setBackground(circulo(color));
        icono.setPadding(dp(9), dp(9), dp(9), dp(9));
        encabezado.addView(icono, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.setPadding(dp(12), 0, 0, 0);
        TextView etq = new TextView(this);
        etq.setText(etiqueta);
        etq.setTextSize(11);
        etq.setTypeface(null, android.graphics.Typeface.BOLD);
        etq.setTextColor((color == PELIGRO || color == BS_DANGER) ? AMARILLO_AVISO : color);
        textos.addView(etq);
        TextView tit = new TextView(this);
        tit.setText(titulo);
        tit.setTextSize(19);
        tit.setTypeface(null, android.graphics.Typeface.BOLD);
        tit.setTextColor(TEXTO);
        textos.addView(tit);
        encabezado.addView(textos, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        caja.addView(encabezado);

        TextView detalle = new TextView(this);
        detalle.setText(mensaje);
        detalle.setTextSize(14);
        detalle.setTextColor(TEXTO_SUAVE);
        detalle.setPadding(0, dp(12), 0, dp(6));
        caja.addView(detalle);
        return caja;
    }

    private LinearLayout botonesOpciones() {
        LinearLayout botones = new LinearLayout(this);
        botones.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        botones.setLayoutParams(lp);
        return botones;
    }

    private Button botonOpcion(String texto, int icono, int color, Runnable accion) {
        return botonOpcion(texto, icono, color, 24, accion);
    }

    /** Igual que botonOpcion, pero permite agrandar el icono (por ejemplo, Zapya). */
    private Button botonOpcion(String texto, int icono, int color, int tamanoIconoDp,
                               Runnable accion) {
        Button b = boton(texto, new View.OnClickListener() {
            @Override public void onClick(View v) { accion.run(); }
        });
        b.setBackground(tarjeta(color, 0, 8, 0));
        b.setTextColor(Color.WHITE);
        Drawable dibujo = iconoBlanco(icono);
        if (dibujo != null) {
            int tamano = dp(tamanoIconoDp);
            dibujo.setBounds(0, 0, tamano, tamano);
        }
        b.setCompoundDrawables(dibujo, null, null, null);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(10);
        b.setLayoutParams(lp);
        return b;
    }

    /** Modal no cerrable con las dos opciones de importación de datos. */
    private void modalImportar() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        LinearLayout caja = cajaOpciones("SESIÓN DATOS", "Importar Datos",
                "Seleccione qué desea importar. Se aceptan CSV, XML, DBF v1, DBF v2 y "
                        + "archivos Excel (.xls y .xlsx) y copias SQLite (.db3). "
                        + "No se importan ZIP. "
                        + "El carné de identidad debe tener 11 dígitos.",
                ACENTO, "fa_download");
        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("Importar trabajadores", drawableId("fa_users"),
                ACENTO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        elegirArchivo(REQ_IMPORT_TRABAJADORES);
                    }
                }));
        botones.addView(botonOpcion("Importar acreditaciones", drawableId("fa_money"),
                ACENTO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        elegirArchivo(REQ_IMPORT_ACREDITACIONES);
                    }
                }));
        botones.addView(botonOpcion("Importar Base de Datos (SQLite)",
                drawableId("fa_database"), NARANJA_QUEMADO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        elegirArchivo(REQ_IMPORT_BASE_DATOS);
                    }
                }));

        View separador = new View(this);
        separador.setBackgroundColor(conAlfa(TEXTO_SUAVE, 90));
        LinearLayout.LayoutParams sep = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        sep.topMargin = dp(14);
        separador.setLayoutParams(sep);
        botones.addView(separador);

        botones.addView(botonOpcion("Crear datos de ejemplo", drawableId("fa_user_plus"),
                ROJO_SANGRE_OSCURO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        confirmarCrearDatosEjemplo();
                    }
                }));
        botones.addView(botonOpcion("Cerrar", drawableId("fa_xmark"), BARRA, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    /** Advertencia antes de reemplazar toda la base por datos de ejemplo. */
    private void confirmarCrearDatosEjemplo() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);              // permite la tecla Atrás (Escape)
        dialog.setCanceledOnTouchOutside(false); // pero no se cierra tocando fuera

        final LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable fondo = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFF20202E, 0xFF17171F});
        fondo.setCornerRadius(dp(16));
        fondo.setStroke(dp(1), 0x14FFFFFF);
        tarjeta.setBackground(fondo);
        tarjeta.setElevation(dp(24));

        // Barra de título roja con triángulo y X
        final LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setPadding(dp(16), dp(12), dp(10), dp(12));
        GradientDrawable rojoBarra = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFFB71C1C, 0xFF8E0000});
        rojoBarra.setCornerRadii(new float[]{dp(16), dp(16), dp(16), dp(16), 0, 0, 0, 0});
        barra.setBackground(rojoBarra);
        barra.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView iconoBarra = new ImageView(this);
        iconoBarra.setImageDrawable(
                iconoColor(drawableId("fa_triangle_exclamation"), 0xFFFFCDD2));
        iconoBarra.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        barra.addView(iconoBarra);

        TextView tituloBarra = new TextView(this);
        tituloBarra.setText("Advertencia · Datos de ejemplo");
        tituloBarra.setTextSize(14);
        tituloBarra.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloBarra.setTextColor(Color.WHITE);
        tituloBarra.setLetterSpacing(0.01f);
        tituloBarra.setPadding(dp(10), 0, 0, 0);
        tituloBarra.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        barra.addView(tituloBarra);

        final ImageButton cerrarX = new ImageButton(this);
        final Drawable xNormal = iconoColor(drawableId("fa_xmark"), 0xFFFFCDD2);
        final Drawable xPresionado = iconoColor(drawableId("fa_xmark"), Color.WHITE);
        cerrarX.setImageDrawable(xNormal);
        cerrarX.setBackground(new ColorDrawable(Color.TRANSPARENT));
        cerrarX.setContentDescription("Cerrar");
        cerrarX.setPadding(dp(6), dp(6), dp(6), dp(6));
        cerrarX.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(36)));
        cerrarX.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent e) {
                if (e.getAction() == MotionEvent.ACTION_DOWN) {
                    cerrarX.setImageDrawable(xPresionado);
                    cerrarX.setBackground(tarjeta(0xFFE53935, 0, 8, 0));
                    cerrarX.animate().scaleX(1.08f).scaleY(1.08f).setDuration(120);
                } else if (e.getAction() == MotionEvent.ACTION_UP
                        || e.getAction() == MotionEvent.ACTION_CANCEL) {
                    cerrarX.setImageDrawable(xNormal);
                    cerrarX.setBackground(new ColorDrawable(Color.TRANSPARENT));
                    cerrarX.animate().scaleX(1f).scaleY(1f).setDuration(120);
                }
                return false;
            }
        });
        barra.addView(cerrarX);
        tarjeta.addView(barra);

        // Cuerpo
        LinearLayout cuerpo = new LinearLayout(this);
        cuerpo.setOrientation(LinearLayout.VERTICAL);
        cuerpo.setGravity(Gravity.CENTER_HORIZONTAL);
        cuerpo.setPadding(dp(24), dp(28), dp(24), dp(18));
        cuerpo.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final FrameLayout marco = new FrameLayout(this);
        marco.setLayoutParams(new FrameLayout.LayoutParams(dp(80), dp(80)));
        final View halo = new View(this);
        GradientDrawable anillo = new GradientDrawable();
        anillo.setShape(GradientDrawable.OVAL);
        anillo.setStroke(dp(2), 0xFFC62828);
        halo.setBackground(anillo);
        halo.setAlpha(0f);
        marco.addView(halo, new FrameLayout.LayoutParams(dp(80), dp(80)));

        ImageView icono = new ImageView(this);
        icono.setImageDrawable(iconoBlanco(drawableId("fa_triangle_exclamation")));
        GradientDrawable circuloRojo = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFFC62828, 0xFF7F0000});
        circuloRojo.setShape(GradientDrawable.OVAL);
        icono.setBackground(circuloRojo);
        icono.setPadding(dp(18), dp(18), dp(18), dp(18));
        marco.addView(icono, new FrameLayout.LayoutParams(dp(80), dp(80)));
        cuerpo.addView(marco);

        final TextView titulo = new TextView(this);
        titulo.setText("¿Reemplazar datos locales?");
        titulo.setTextSize(20);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(0xFFFFCDD2);
        titulo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitulo.topMargin = dp(18);
        titulo.setLayoutParams(lpTitulo);
        cuerpo.addView(titulo);

        final TextView mensaje = new TextView(this);
        mensaje.setText("Al crear los datos de ejemplo se borrará todo el contenido "
                + "introducido en la base de datos local.");
        mensaje.setTextSize(14);
        mensaje.setTextColor(0xFFD0D0DC);
        mensaje.setGravity(Gravity.CENTER);
        mensaje.setLineSpacing(dp(2), 1f);
        LinearLayout.LayoutParams lpMensaje = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpMensaje.topMargin = dp(14);
        mensaje.setLayoutParams(lpMensaje);
        cuerpo.addView(mensaje);

        LinearLayout detalle = new LinearLayout(this);
        detalle.setOrientation(LinearLayout.HORIZONTAL);
        detalle.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable fondoDetalle = new GradientDrawable();
        fondoDetalle.setColor(0x1FC62828);
        fondoDetalle.setCornerRadius(dp(10));
        detalle.setBackground(fondoDetalle);
        LinearLayout.LayoutParams lpDetalle = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDetalle.topMargin = dp(12);
        detalle.setLayoutParams(lpDetalle);

        View bordeDetalle = new View(this);
        bordeDetalle.setBackgroundColor(0xFFC62828);
        bordeDetalle.setLayoutParams(new LinearLayout.LayoutParams(dp(4), dp(48)));
        detalle.addView(bordeDetalle);

        TextView textoDetalle = new TextView(this);
        textoDetalle.setText("Se reemplazarán datos de trabajadores y datos de "
                + "acreditaciones existentes.");
        textoDetalle.setTextSize(13);
        textoDetalle.setTextColor(0xFFB0B0C0);
        textoDetalle.setPadding(dp(12), dp(12), dp(14), dp(12));
        textoDetalle.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        detalle.addView(textoDetalle);
        cuerpo.addView(detalle);

        final View[] escalonados = {titulo, mensaje, detalle};
        tarjeta.addView(cuerpo);

        // Pie con Cancelar y Proceder
        final LinearLayout pie = new LinearLayout(this);
        pie.setOrientation(LinearLayout.HORIZONTAL);
        pie.setPadding(dp(24), dp(12), dp(24), dp(26));
        pie.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        Button cancelar = botonPie("Cancelar", 0xFF2E2E3E, 0xFFC0C0D0,
                drawableId("fa_xmark"), new View.OnClickListener() {
                    @Override public void onClick(View v) { dialog.dismiss(); }
                });
        Button proceder = botonPie("Proceder", 0xFFC62828, Color.WHITE,
                drawableId("ic_check_trazo"), new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        dialog.dismiss();
                        DatosEjemplo.Resultado r = DatosEjemplo.generar(db);
                        mostrarTrabajadores();
                        aviso("Datos de ejemplo creados: " + r.trabajadores
                                + " trabajadores y " + r.acreditaciones
                                + " acreditaciones. ID desde 1");
                    }
                });
        GradientDrawable degradadoProceder = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{0xFFC62828, 0xFF8E0000});
        degradadoProceder.setCornerRadius(dp(10));
        proceder.setBackground(degradadoProceder);

        LinearLayout.LayoutParams lpCancelar = new LinearLayout.LayoutParams(0, dp(48), 1f);
        cancelar.setLayoutParams(lpCancelar);
        LinearLayout.LayoutParams lpProceder = new LinearLayout.LayoutParams(0, dp(48), 1f);
        lpProceder.leftMargin = dp(14);
        proceder.setLayoutParams(lpProceder);
        pie.addView(cancelar);
        pie.addView(proceder);
        tarjeta.addView(pie);

        // Estado inicial para la animación de entrada
        tarjeta.setAlpha(0f);
        tarjeta.setScaleX(0.6f);
        tarjeta.setScaleY(0.6f);
        tarjeta.setTranslationY(dp(60));
        tarjeta.setRotation(-2f);
        barra.setAlpha(0f);
        marco.setAlpha(0f);
        marco.setScaleX(0f);
        marco.setScaleY(0f);
        marco.setRotation(-180f);
        for (View v : escalonados) {
            v.setAlpha(0f);
            v.setTranslationY(dp(18));
        }
        pie.setAlpha(0f);
        pie.setTranslationY(dp(24));

        final ValueAnimator[] pulso = new ValueAnimator[1];
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface d) {
                if (pulso[0] != null) pulso[0].cancel();
            }
        });
        cerrarX.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                ObjectAnimator giro = ObjectAnimator.ofFloat(cerrarX, "rotation", 0f, 90f);
                giro.setDuration(200);
                giro.addListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(Animator a) { dialog.dismiss(); }
                });
                giro.start();
            }
        });

        mostrarModalAdvertencia(dialog, tarjeta, 420);
        animarAdvertencia(tarjeta, barra, marco, halo, escalonados, pie, pulso);
    }

    /** Botón del pie del modal de advertencia, con icono a la izquierda. */
    private Button botonPie(String texto, int colorFondo, int colorTexto, int icono,
                            View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(texto);
        b.setTextSize(14);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setAllCaps(true);
        b.setTextColor(colorTexto);
        GradientDrawable fondo = new GradientDrawable();
        fondo.setColor(colorFondo);
        fondo.setCornerRadius(dp(10));
        b.setBackground(fondo);
        Drawable dibujo = iconoColor(icono, colorTexto);
        if (dibujo != null) {
            int tam = dp(18);
            dibujo.setBounds(0, 0, tam, tam);
        }
        b.setCompoundDrawables(dibujo, null, null, null);
        b.setPadding(dp(8), dp(12), dp(8), dp(12));
        b.setOnClickListener(listener);
        efectoPresionado(b);
        return b;
    }

    /** Igual que mostrarModal, pero con oscurecido 0.75, desenfoque y animación propia. */
    private void mostrarModalAdvertencia(final Dialog dialog, View contenido, int anchoDp) {
        ScrollView scroller = new ScrollView(this);
        scroller.setBackgroundColor(Color.TRANSPARENT);
        scroller.addView(contenido, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.setContentView(scroller);

        final int ancho = Math.min(dp(anchoDp),
                getResources().getDisplayMetrics().widthPixels - dp(24));
        final Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            ventana.setGravity(Gravity.CENTER);
            ventana.setDimAmount(0.75f);
            ventana.setLayout(ancho, ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
        scroller.post(new Runnable() {
            @Override public void run() {
                if (ventana == null) return;
                int maximo = getResources().getDisplayMetrics().heightPixels - dp(32);
                int deseado = contenido.getHeight() + dp(4);
                ventana.setLayout(ancho, Math.min(deseado, maximo));
            }
        });
    }

    /** Entrada escalonada del modal de advertencia y latido del círculo rojo. */
    private void animarAdvertencia(final View tarjeta, final View barra, final View marco,
                                   final View halo, final View[] textos, final View pie,
                                   final ValueAnimator[] pulso) {
        tarjeta.post(new Runnable() {
            @Override public void run() {
                final float escala = ValueAnimator.getDurationScale();
                if (escala == 0f) {
                    tarjeta.setAlpha(1f);
                    tarjeta.setScaleX(1f);
                    tarjeta.setScaleY(1f);
                    tarjeta.setTranslationY(0f);
                    tarjeta.setRotation(0f);
                    barra.setAlpha(1f);
                    barra.setTranslationY(0f);
                    marco.setAlpha(1f);
                    marco.setScaleX(1f);
                    marco.setScaleY(1f);
                    marco.setRotation(0f);
                    for (View v : textos) {
                        v.setAlpha(1f);
                        v.setTranslationY(0f);
                    }
                    pie.setAlpha(1f);
                    pie.setTranslationY(0f);
                    return;
                }

                barra.setTranslationY(-barra.getHeight());

                ValueAnimator entrada = ValueAnimator.ofFloat(0f, 1f);
                entrada.setDuration((long) (550 * escala));
                entrada.setInterpolator(new OvershootInterpolator(1.2f));
                entrada.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override public void onAnimationUpdate(ValueAnimator a) {
                        float t = (Float) a.getAnimatedValue();
                        tarjeta.setAlpha(t);
                        tarjeta.setScaleX(0.6f + 0.4f * t);
                        tarjeta.setScaleY(0.6f + 0.4f * t);
                        tarjeta.setTranslationY(dp(60) * (1f - t));
                        tarjeta.setRotation(-2f * (1f - t));
                    }
                });
                entrada.start();

                final float alturaBarra = barra.getHeight();
                ValueAnimator entradaBarra = ValueAnimator.ofFloat(0f, 1f);
                entradaBarra.setDuration((long) (500 * escala));
                entradaBarra.setStartDelay((long) (150 * escala));
                entradaBarra.setInterpolator(new OvershootInterpolator(1.1f));
                entradaBarra.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override public void onAnimationUpdate(ValueAnimator a) {
                        float t = (Float) a.getAnimatedValue();
                        barra.setAlpha(t);
                        barra.setTranslationY(-alturaBarra * (1f - t));
                    }
                });
                entradaBarra.start();

                ValueAnimator entradaIcono = ValueAnimator.ofFloat(0f, 1f);
                entradaIcono.setDuration((long) (600 * escala));
                entradaIcono.setStartDelay((long) (300 * escala));
                entradaIcono.setInterpolator(new OvershootInterpolator(1.4f));
                entradaIcono.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override public void onAnimationUpdate(ValueAnimator a) {
                        float t = (Float) a.getAnimatedValue();
                        marco.setAlpha(t);
                        marco.setScaleX(t);
                        marco.setScaleY(t);
                        marco.setRotation(-180f * (1f - t));
                    }
                });
                entradaIcono.start();

                for (int i = 0; i < textos.length; i++) {
                    final View vista = textos[i];
                    ValueAnimator aparicion = ValueAnimator.ofFloat(0f, 1f);
                    aparicion.setDuration((long) (450 * escala));
                    aparicion.setStartDelay((long) ((500 + 120 * i) * escala));
                    aparicion.setInterpolator(new DecelerateInterpolator());
                    aparicion.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                        @Override public void onAnimationUpdate(ValueAnimator a) {
                            float t = (Float) a.getAnimatedValue();
                            vista.setAlpha(t);
                            vista.setTranslationY(dp(18) * (1f - t));
                        }
                    });
                    aparicion.start();
                }

                ValueAnimator entradaPie = ValueAnimator.ofFloat(0f, 1f);
                entradaPie.setDuration((long) (450 * escala));
                entradaPie.setStartDelay((long) (850 * escala));
                entradaPie.setInterpolator(new DecelerateInterpolator());
                entradaPie.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override public void onAnimationUpdate(ValueAnimator a) {
                        float t = (Float) a.getAnimatedValue();
                        pie.setAlpha(t);
                        pie.setTranslationY(dp(24) * (1f - t));
                    }
                });
                entradaPie.start();

                ValueAnimator latido = ValueAnimator.ofFloat(0f, 1f);
                latido.setDuration((long) (2200 * escala));
                latido.setStartDelay((long) (1200 * escala));
                latido.setRepeatCount(ValueAnimator.INFINITE);
                latido.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override public void onAnimationUpdate(ValueAnimator a) {
                        float t = (Float) a.getAnimatedValue();
                        float fase = t < 0.5f ? t * 2f : (1f - t) * 2f;
                        halo.setAlpha(0.55f * (1f - fase));
                        float tam = 1f + 0.35f * fase;
                        halo.setScaleX(tam);
                        halo.setScaleY(tam);
                    }
                });
                pulso[0] = latido;
                latido.start();
            }
        });
    }

    /** Modal no cerrable con las opciones de exportación de datos. */
    private void modalExportar() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        LinearLayout caja = cajaOpciones("SESIÓN DATOS", "Exportar Datos",
                "Seleccione qué desea exportar: la acreditación bancaria, la ficha de datos "
                        + "de los trabajadores en CSV, XLSX o PDF, o una copia completa de la "
                        + "base de datos SQLite (.db3).",
                ACENTO, "fa_export");
        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("Exportar Acreditaciones", drawableId("fa_money"),
                ACENTO_INVERSO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        mostrarExportar();
                    }
                }));
        botones.addView(botonOpcion("Exportar Ficha Trabajadores (CSV)",
                drawableId("fa_users"), ACENTO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        exportarFichaTrabajadoresCsv();
                    }
                }));
        botones.addView(botonOpcion("Exportar Ficha Trabajadores (XLSX)",
                drawableId("fa_table"), ACENTO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        exportarFichaTrabajadoresXlsx();
                    }
                }));
        botones.addView(botonOpcion("Exportar Ficha Trabajadores (PDF)",
                drawableId("fa_print"), ACENTO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        exportarFichaTrabajadoresPdf();
                    }
                }));
        botones.addView(botonOpcion("Exportar Base de Datos (SQLite)",
                drawableId("fa_database"), NARANJA_QUEMADO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        exportarBaseDatos();
                    }
                }));
        botones.addView(botonOpcion("Cerrar", drawableId("fa_xmark"), BARRA, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    /** Guarda una copia de la base de datos SQLite en la carpeta elegida por el usuario. */
    private void exportarBaseDatos() {
        try {
            byte[] copia = Exporters.generarDb3(this);
            Exporters.guardar(this, "nomina.db3", copia);
            solicitarGuardado("nomina.db3", copia,
                    "Copia completa de la base de datos SQLite");
        } catch (Exception e) {
            aviso("No se pudo exportar la base de datos: " + e.getMessage());
        }
    }

    /** Genera la ficha de trabajadores en CSV con el formato de ejemplo_trabajadores.csv. */
    private void exportarFichaTrabajadoresCsv() {
        try {
            List<Trabajador> filas = db.listaTrabajadores("");
            if (filas.isEmpty()) {
                aviso("No hay trabajadores para exportar");
                return;
            }
            byte[] csv = Exporters.generarCsvTrabajadores(filas);
            Exporters.guardar(this, "ficha_trabajadores.csv", csv);
            solicitarGuardado("ficha_trabajadores.csv", csv,
                    "Ficha de Datos de los Trabajadores en CSV");
        } catch (Exception e) {
            aviso("No se pudo exportar el CSV: " + e.getMessage());
        }
    }

    /** Genera la ficha de trabajadores en XLSX con las mismas 5 columnas del CSV. */
    private void exportarFichaTrabajadoresXlsx() {
        try {
            List<Trabajador> filas = db.listaTrabajadores("");
            if (filas.isEmpty()) {
                aviso("No hay trabajadores para exportar");
                return;
            }
            byte[] xlsx = Exporters.generarXlsxTrabajadores(filas);
            Exporters.guardar(this, "ficha_trabajadores.xlsx", xlsx);
            solicitarGuardado("ficha_trabajadores.xlsx", xlsx,
                    "Ficha de Datos de los Trabajadores en XLSX");
        } catch (Exception e) {
            aviso("No se pudo exportar el XLSX: " + e.getMessage());
        }
    }

    /** Genera la ficha de datos de los trabajadores en PDF y pide dónde guardarla. */
    private void exportarFichaTrabajadoresPdf() {
        try {
            List<Trabajador> filas = db.listaTrabajadores("");
            if (filas.isEmpty()) {
                aviso("No hay trabajadores para exportar");
                return;
            }
            byte[] pdf = Exporters.generarFichaTrabajadoresPdf(this, filas);
            Exporters.guardar(this, "ficha_trabajadores.pdf", pdf);
            solicitarGuardado("ficha_trabajadores.pdf", pdf,
                    "Ficha de Datos de los Trabajadores en PDF");
        } catch (Exception e) {
            aviso("No se pudo exportar la ficha: " + e.getMessage());
        }
    }

    /** Modal no cerrable que agrupa las operaciones de procesamiento de datos. */
    private void modalMantenimiento() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        LinearLayout caja = cajaOpciones("SESIÓN DATOS", "Eliminación de Datos",
                "Seleccione la operación a realizar sobre la base de datos.",
                PELIGRO, "fa_database");
        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("Todo Nuevo", drawableId("fa_database"),
                ROJO_SANGRE_OSCURO,
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        confirmarTodoNuevo();
                    }
                }));
        botones.addView(botonOpcion("Eliminar todos los trabajadores", drawableId("fa_trash"),
                PELIGRO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        confirmarEliminarTodoTrabajadores();
                    }
                }));
        botones.addView(botonOpcion("Eliminar todas las acreditaciones", drawableId("fa_trash"),
                PELIGRO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        confirmarEliminarTodasAcreditaciones();
                    }
                }));
        botones.addView(botonOpcion("Cerrar", drawableId("fa_xmark"), BARRA, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    /** Modal “Sobre...” con barra de título propia, X y botón de cierre con icono. */
    private void mostrarSobre() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, ACENTO, 16, 2));

        LinearLayout barraTitulo = new LinearLayout(this);
        barraTitulo.setOrientation(LinearLayout.HORIZONTAL);
        barraTitulo.setGravity(Gravity.CENTER_VERTICAL);
        barraTitulo.setBackgroundColor(mezclarConFondo(ACENTO, 0.72f));
        barraTitulo.setPadding(dp(14), dp(8), dp(8), dp(8));
        TextView tituloBarra = new TextView(this);
        tituloBarra.setText("SOBRE Visiones BancoAcred " + AppInfo.etiquetaTitulo(this));
        tituloBarra.setTextSize(12.5f);
        tituloBarra.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloBarra.setTextColor(TEXTO);
        tituloBarra.setLetterSpacing(0.04f);
        barraTitulo.addView(tituloBarra, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageButton x = botonX(TEXTO, new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        barraTitulo.addView(x, new LinearLayout.LayoutParams(dp(36), dp(36)));
        caja.addView(barraTitulo);

        LinearLayout cuerpo = new LinearLayout(this);
        cuerpo.setOrientation(LinearLayout.VERTICAL);
        cuerpo.setGravity(Gravity.CENTER_HORIZONTAL);
        cuerpo.setPadding(dp(20), dp(14), dp(20), dp(16));

        // Bitmap completo de app_icon.png: sin máscara adaptativa ni recorte.
        // FIT_CENTER conserva la imagen entera dentro del cuadro de 96 dp.
        ImageView iconoApk = new ImageView(this);
        int idIconoApk = getResources().getIdentifier("app_icon", "drawable", getPackageName());
        if (idIconoApk != 0) {
            iconoApk.setImageResource(idIconoApk);
            iconoApk.setScaleType(ImageView.ScaleType.FIT_CENTER);
            iconoApk.setContentDescription("Icono de Visiones BancoAcred");
            cuerpo.addView(iconoApk, new LinearLayout.LayoutParams(dp(96), dp(96)));
        }

        TextView nombre = new TextView(this);
        nombre.setTextSize(21);
        nombre.setTypeface(null, android.graphics.Typeface.BOLD);
        nombre.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpNombre = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpNombre.topMargin = dp(10);
        cuerpo.addView(nombre, lpNombre);
        final BrilloLetras brilloNombre = new BrilloLetras(nombre, "Visiones BancoAcred", ACENTO);
        brilloNombre.iniciar();
        dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
            @Override public void onDismiss(DialogInterface d) { brilloNombre.detener(); }
        });

        TextView version = new TextView(this);
        version.setText(AppInfo.versionCompleta(this) + " · Base de datos local SQLite");
        version.setTextSize(13);
        version.setTextColor(ACENTO);
        version.setGravity(Gravity.CENTER);
        cuerpo.addView(version, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView descripcion = new TextView(this);
        descripcion.setText("Aplicación para registrar trabajadores y generar los ficheros "
                + "de acreditaciones Bancarias para BANCO en los formatos DBF, XML, CSV, "
                        + "XLSX y SQLite.");
        descripcion.setTextSize(14);
        descripcion.setTextColor(TEXTO_SUAVE);
        descripcion.setGravity(Gravity.CENTER);
        descripcion.setLineSpacing(0, 1.4f);
        LinearLayout.LayoutParams lpDescripcion = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDescripcion.topMargin = dp(12);
        cuerpo.addView(descripcion, lpDescripcion);

        TextView autor = new TextView(this);
        autor.setText("Franklin Ramos Lamadrid (Kaky°)\n"
                + "CEO Unicornio Software Cuba®\n"
                + "Copyright © 2006 USC. All Right Reserved.");
        autor.setTextSize(15);
        autor.setTypeface(null, android.graphics.Typeface.BOLD);
        autor.setTextColor(TEXTO);
        autor.setGravity(Gravity.CENTER);
        autor.setLineSpacing(0, 1.4f);
        LinearLayout.LayoutParams lpAutor = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpAutor.topMargin = dp(14);
        cuerpo.addView(autor, lpAutor);

        Button verFoto = boton("Ver Foto Autor", new View.OnClickListener() {
            @Override public void onClick(View v) { mostrarFotoAutor(); }
        });
        verFoto.setAllCaps(false);
        verFoto.setTextColor(ACENTO);
        verFoto.setBackground(tarjeta(BARRA, ACENTO, 10, 1));
        verFoto.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("fa_image"), ACENTO), null, null, null);
        verFoto.setCompoundDrawablePadding(dp(8));
        LinearLayout.LayoutParams lpVerFoto = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVerFoto.topMargin = dp(14);
        cuerpo.addView(verFoto, lpVerFoto);

        Button buscar = boton("Buscar Actualizaciones", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                comprobarActualizacion(true);
            }
        });
        buscar.setBackground(tarjeta(ACENTO, 0, 8, 0));
        buscar.setTypeface(null, android.graphics.Typeface.BOLD);
        buscar.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_rotate")), null, null, null);
        LinearLayout.LayoutParams lpBuscar = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBuscar.topMargin = dp(16);
        cuerpo.addView(buscar, lpBuscar);

        caja.addView(cuerpo);
        mostrarModal(dialog, caja, 420);
    }

    /**
     * Foto del autor a pantalla completa: barra de título con el nombre y la X
     * para cerrar a la derecha; la imagen se adapta al espacio disponible.
     */
    private void mostrarFotoAutor() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);

        final LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackgroundColor(0xFF08080C);

        LinearLayout barraTitulo = new LinearLayout(this);
        barraTitulo.setOrientation(LinearLayout.HORIZONTAL);
        barraTitulo.setGravity(Gravity.CENTER_VERTICAL);
        barraTitulo.setBackgroundColor(mezclarConFondo(ACENTO, 0.72f));
        barraTitulo.setPadding(dp(16), dp(8), dp(8), dp(8));
        TextView tituloBarra = new TextView(this);
        tituloBarra.setText("Franklin Ramos Lamadrid (Kaky°)");
        tituloBarra.setTextSize(13f);
        tituloBarra.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloBarra.setTextColor(TEXTO);
        tituloBarra.setLetterSpacing(0.04f);
        tituloBarra.setSingleLine(true);
        tituloBarra.setEllipsize(android.text.TextUtils.TruncateAt.END);
        barraTitulo.addView(tituloBarra, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        ImageButton x = botonX(TEXTO, new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        barraTitulo.addView(x, new LinearLayout.LayoutParams(dp(36), dp(36)));
        caja.addView(barraTitulo, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ImageView foto = new ImageView(this);
        int idFoto = getResources().getIdentifier("autor_franklin", "drawable", getPackageName());
        if (idFoto != 0) {
            foto.setImageResource(idFoto);
            foto.setContentDescription("Foto de Franklin Ramos Lamadrid");
        }
        // CENTER_CROP: la foto cubre todo el alto disponible sin franjas negras.
        foto.setScaleType(ImageView.ScaleType.CENTER_CROP);
        foto.setBackgroundColor(0xFF08080C);
        caja.addView(foto, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        dialog.setContentView(caja);
        Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setBackgroundDrawable(new ColorDrawable(0xFF08080C));
            ventana.addFlags(WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN);
            ventana.setDimAmount(0.9f);
            ventana.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        dialog.show();
        if (ventana != null) {
            ventana.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        // En Android 15 la ventana llega al borde; se respetan las barras reales.
        InsetsSistema.respetar(caja);
    }

    // ------------------------------------------------------------------
    // Centro de ayuda: replica nativa del modal HTML de referencia.
    // ------------------------------------------------------------------

    private static final class ArticuloAyuda {
        final String pregunta;
        final String respuesta;
        ArticuloAyuda(String pregunta, String respuesta) {
            this.pregunta = pregunta;
            this.respuesta = respuesta;
        }
    }

    private static final class SeccionAyuda {
        final String icono;
        final String titulo;
        final String corto;
        final String descripcion;
        final String tituloFaq;
        final ArticuloAyuda[] articulos;
        SeccionAyuda(String icono, String titulo, String corto, String descripcion,
                    String tituloFaq, ArticuloAyuda[] articulos) {
            this.icono = icono;
            this.titulo = titulo;
            this.corto = corto;
            this.descripcion = descripcion;
            this.tituloFaq = tituloFaq;
            this.articulos = articulos;
        }
    }

    private static final SeccionAyuda[] SECCIONES_AYUDA = new SeccionAyuda[]{
        new SeccionAyuda("fa_house", "¿Cómo podemos ayudarte?", "Inicio",
                "Respuestas, guías y soluciones para sacar partido a BancoAcred.",
                "Preguntas frecuentes", new ArticuloAyuda[]{
            new ArticuloAyuda("¿Qué es BancoAcred?",
                    "Es una aplicación de trabajo sin conexión para registrar trabajadores y sus "
                            + "acreditaciones. Toda la información se guarda en el propio teléfono y "
                            + "puede exportarse en varios formatos para compartirla o respaldarla."),
            new ArticuloAyuda("¿Cómo comenzar a utilizar la aplicación?",
                    "Abra BancoAcred desde el teléfono. Al entrar verá la pestaña TRABAJADORES "
                            + "con el listado y el buscador listos. Desde el botón ☰ del encabezado "
                            + "se abre el menú lateral con todas las secciones."),
            new ArticuloAyuda("¿Dónde encuentro las diferentes opciones?",
                    "Las tres pestañas superiores (TRABAJADORES, ACREDITACIONES y EXPORTAR) "
                            + "agrupan el trabajo diario. En el menú lateral están además Acreditación "
                            + "temporal (Pagos y Transferencias), Domiciliación de Tarjetas, "
                            + "EXPORTAR DATOS, IMPORTAR DATOS, "
                            + "ELIMINAR DATOS, el selector de tema, AYUDA, ACTUALIZACIONES y SALIR."),
            new ArticuloAyuda("¿La aplicación necesita conexión a Internet?",
                    "No para trabajar: puede crear, editar, importar y exportar sin red. Solo la "
                            + "opción ACTUALIZACIONES usa Internet para comprobar si existe una versión "
                            + "nueva. Si no hay conexión, el resto sigue funcionando con normalidad."),
            new ArticuloAyuda("¿Cómo puedo encontrar rápidamente una opción?",
                    "Use el buscador de este centro de ayuda: escriba una palabra (por ejemplo "
                            + "«exportar», «PDF» o «cuenta») y la lista se filtra al instante. "
                            + "También puede tocar las pestañas de sección."),
            new ArticuloAyuda("¿Cómo interpreto los avisos de la aplicación?",
                    "Los mensajes verdes confirman que la operación terminó bien; los rojos indican "
                            + "un error que conviene corregir; y los ámbar piden una confirmación o "
                            + "avisan de algo importante antes de continuar."),
            new ArticuloAyuda("¿Cómo puedo contactar con soporte?",
                    "Al final de esta sección está la tarjeta «¿Necesitas ayuda?» con el correo "
                            + "kakycu@gmail.com y los teléfonos +53 59860773 (Móvil Personal y "
                            + "WhatsApp) y +53 32 415418 (hogar). Toque el correo para escribir al "
                            + "autor con la versión y la compilación, o use los botones Llamar y "
                            + "WhatsApp: el de WhatsApp abre el chat con esos mismos datos técnicos.")
        }),
        new SeccionAyuda("fa_book_open", "Guía general", "Guía",
                "Información básica para conocer y utilizar correctamente la aplicación.",
                "Guía de uso", new ArticuloAyuda[]{
            new ArticuloAyuda("¿Cómo navegar entre las pestañas?",
                    "Toque los botones TRABAJADORES, ACREDITACIONES o EXPORTAR, o deslice el dedo "
                            + "hacia la izquierda o la derecha sobre el contenido: el cambio es en bucle "
                            + "entre las tres pestañas. En horizontal los botones se ocultan para ganar "
                            + "espacio."),
            new ArticuloAyuda("¿Cómo buscar, filtrar y ordenar?",
                    "Use el buscador de la parte superior para localizar por nombre, NID o cuenta. "
                            + "En ACREDITACIONES puede filtrar por tipo de cuenta y por rango de importe, "
                            + "y tocar el encabezado de una columna para ordenar. Los filtros se "
                            + "conservan al cambiar de pestaña."),
            new ArticuloAyuda("¿Cómo cambio de página en los listados?",
                    "Cuando hay muchos registros aparecen controles de página al final de la lista. "
                            + "Cambie de página sin perder el texto del buscador ni los filtros; al "
                            + "volver a la pestaña se mantiene la última posición."),
            new ArticuloAyuda("¿Cómo seleccionar varios registros?",
                    "Toque las casillas de las filas que necesite o use MARCAR TODO para seleccionar "
                            + "las filas visibles de la página actual. El contador indica cuántos "
                            + "registros están marcados antes de exportar o acreditar."),
            new ArticuloAyuda("¿Para qué sirve la lupa flotante?",
                    "Es un ampliador que puede arrastrar con el dedo a cualquier parte de la "
                            + "pantalla para leer mejor números de cuenta e importes. Suéltela cerca "
                            + "del borde y se queda donde la dejó."),
            new ArticuloAyuda("¿Cómo cambiar el tema de la aplicación?",
                    "En el menú lateral, bajo el separador, use el selector OSCURO / AZUL. El tema "
                            + "se guarda y la aplicación se vuelve a abrir conservando el menú desplegado."),
            new ArticuloAyuda("¿Cómo guardar los cambios?",
                    "En los formularios de trabajador y de acreditación pulse GUARDAR. Los campos "
                            + "obligatorios se validan antes de escribir en la base de datos y el aviso "
                            + "de confirmación indica si el registro se creó o se actualizó."),
            new ArticuloAyuda("¿Cómo salir de la aplicación?",
                    "Use SALIR en el menú lateral o la puerta roja del encabezado. Si hay una "
                            + "exportación pendiente de elegir carpeta, termine antes ese paso para no "
                            + "perder el archivo."),
            new ArticuloAyuda("¿Cómo recomendar la aplicación a un amigo?",
                    "Al final de esta sección, en la tarjeta «Recomendar a un amigo», pulse ENVIAR "
                            + "INVITACIÓN, escriba el correo de su amigo y confirme. Se abrirá un "
                            + "mensaje ya redactado con el enlace de descarga de GitHub para que "
                            + "instale gratis la última versión.")
        }),
        new SeccionAyuda("fa_layer_group", "Funciones del sistema", "Funciones",
                "Consulta las herramientas, módulos y opciones disponibles.",
                "Funciones y herramientas", new ArticuloAyuda[]{
            new ArticuloAyuda("Trabajadores: ¿cómo crear o editar una ficha?",
                    "En TRABAJADORES pulse + NUEVO TRABAJADOR y complete nombre y apellidos, NID y "
                            + "cuenta. Para modificar, toque la fila o el lápiz; para borrar, mantenga "
                            + "pulsada la fila o use el cubo. El buscador y el orden por columna se "
                            + "conservan al volver. La cuenta bancaria es opcional: si el trabajador "
                            + "todavía no tiene tarjeta, el campo puede dejarse en blanco."),
            new ArticuloAyuda("Acreditaciones: ¿cómo registrar un importe?",
                    "En ACREDITACIONES pulse + NUEVA ACREDITACIÓN y elija el trabajador, la cuenta "
                            + "de 14 o 16 dígitos y el importe a acreditar. Puede filtrar por tipo de "
                            + "cuenta y por rango de importe, ordenar por columna y usar MARCAR TODO "
                            + "para seleccionar las filas visibles. + ACREDITAR TODOS LOS TRABAJADORES "
                            + "genera una fila por cada ficha."),
            new ArticuloAyuda("Pagos temporales: ¿qué son y cómo abrirlos?",
                    "La Acreditación temporal (Pagos y Transferencias) sirve para pagos y "
                            + "transferencias puntuales que no dependen de las fichas de trabajadores. "
                            + "Se abre desde el menú lateral o desde ACREDITACIONES. Escriba el Carné, la "
                            + "Cuenta y el Importe de cada persona; el TOTAL se calcula solo mientras "
                            + "escribe. Esta lista NO se guarda en la base de datos: al cerrar la "
                            + "aplicación se pierde, así que expórtela antes de salir."),
            new ArticuloAyuda("Pagos temporales: ¿cómo agregar, validar o quitar filas?",
                    "Pulse + AGREGAR FILA para añadir otra fila. Antes de crearla se revisan "
                            + "todas las que ya hay: el carné debe tener 11 dígitos (AAMMDD#####) y sus "
                            + "6 primeros dígitos una fecha de nacimiento real; la cuenta, 14 o 16 "
                            + "dígitos; y el importe, un número mayor que cero. Si algo falla, el aviso "
                            + "indica el número de fila y el campo que hay que corregir. Para quitar una "
                            + "fila use el cubo de su derecha; para borrar todas, VACIAR LISTA. Con el "
                            + "teclado abierto la pantalla se desplaza sola para que ningún campo quede "
                            + "tapado."),
            new ArticuloAyuda("Pagos temporales: ¿cómo exportar acreditar_otros (ZIP)?",
                    "EXPORTAR ACREDITAR_OTROS.ZIP (DBF V1) crea una DBF v1 de 3 columnas con el "
                            + "carné, la cuenta y el importe de cada fila, igual que la que pide el banco "
                            + "en nomina.zip. El archivo se guarda con la fecha y la hora del momento: "
                            + "acreditar_otros_ddmmaa_hhmmssam|pm.zip (por ejemplo "
                            + "acreditar_otros_021226_082345pm.zip). Si ya existe ese nombre, el sistema "
                            + "lo numera con _1, _2, … No modifica la base de datos."),
            new ArticuloAyuda("Pagos temporales: ¿cómo generar el PDF y el comentario de firma?",
                    "EXPORTAR PDF pide un comentario para el pie de firma (por ejemplo, "
                            + "«Acreditación de Pagos y Transferencias No. 2»). Si se deja en blanco, la "
                            + "aplicación pregunta si desea emitir sin comentario el comprobante de los "
                            + "pagos efectuados: SÍ vuelve al campo con el teclado abierto y NO genera el "
                            + "PDF. El documento lleva el total general, dos pies de firma (Elaborado por "
                            + "y Aprobado por, con Nombre, Apellidos y Firma) y el pie «Comprobante de "
                            + "Pagos y Transferencias desde el Sistema: BandecAcred.». Se guarda como "
                            + "acreditar_otros_ddmmaa_hhmmssam|pm.pdf."),
            new ArticuloAyuda("Domiciliación de Tarjetas: ¿qué es y cómo abrirla?",
                    "Sirve para enviar al banco los datos de los trabajadores cuyos salarios se "
                            + "domiciliarán en tarjeta. Se abre desde el menú lateral, justo debajo de "
                            + "Acreditación temporal. Trabaja sobre las fichas de TRABAJADORES: no pide "
                            + "datos nuevos ni modifica la base de datos, solo selecciona y exporta."),
            new ArticuloAyuda("Domiciliación de Tarjetas: ¿cómo seleccionar y validar?",
                    "Marque la casilla de cada trabajador; las filas marcadas toman el color de "
                            + "acento. MARCAR TODOS LOS VISIBLES marca solo los que cumplen el "
                            + "buscador y los dos filtros (Datos y Cuenta), y QUITAR SELECCIÓN los "
                            + "desmarca todos. Las tarjetas Listos, Incompletos, Con cuenta y Sin "
                            + "cuenta resumen el listado. Toque una fila para ver el detalle de los 16 "
                            + "campos del DBF. Solo se consideran listos los que tienen CI de 11 "
                            + "dígitos con fecha de nacimiento real y nombre y apellidos de 3 o más "
                            + "caracteres; las instrucciones del acordeón lo recuerdan en pantalla."),
            new ArticuloAyuda("Domiciliación de Tarjetas: ¿cómo exportar?",
                    "DBF VACÍA genera la plantilla domiciliacion_plantilla.dbf con los 16 "
                            + "campos y sin registros, para revisarla o completarla aparte. GENERAR "
                            + "BASE DE DATOS (DBF) crea la DBF con los trabajadores seleccionados: "
                            + "solo llena los 5 primeros campos (CI, nombre y apellidos ajustados) y "
                            + "deja vacío el resto para que el banco los complete; el archivo lleva la "
                            + "fecha y la hora en el nombre. Junto a cada DBF se guarda también su "
                            + "código CRC en un archivo con el mismo nombre y extensión .txt. "
                            + "REPORTE PDF imprime la ficha de los seleccionados con el título "
                            + "«Ficha Datos - Domiciliación Trabajadores». Al terminar de guardar, "
                            + "la aplicación vuelve a la pestaña EXPORTAR."),
            new ArticuloAyuda("Domiciliación · Otros: ¿qué es y cómo abrirla?",
                    "Sirve para domiciliar personas que no están registradas en TRABAJADORES. "
                            + "Se abre desde el menú lateral, opción DOMICILIACIÓN DE TARJETAS, "
                            + "eligiendo la opción 2 (Domiciliar Otros). No usa la base de datos ni "
                            + "guarda las filas: son temporales y se pierden al cerrar la aplicación, "
                            + "por eso hay que exportar antes de salir."),
            new ArticuloAyuda("Domiciliación · Otros: ¿cómo agregar y validar filas?",
                    "Pulse + AGREGAR FILA para añadir una fila y escriba el Carné de Identidad, "
                            + "los Nombres, el 1er Apellido y el 2do Apellido de cada persona. "
                            + "Las filas repetidas en Carné o en Cuenta se marcan en rojo. "
                            + "VACIAR LISTA borra todas las filas tras confirmar. Antes de exportar "
                            + "se valida que haya al menos una fila y que no haya duplicados."),
            new ArticuloAyuda("Domiciliación · Otros: ¿cómo exportar?",
                    "EXPORTAR DBF (domiciliación otros) genera el DBF con las filas escritas, "
                            + "con nombre domiciliacion_otros_ddmmaa_hhmmssam|pm.dbf, y guarda "
                            + "junto a él su código CRC en un archivo con el mismo nombre y "
                            + "extensión .txt. EXPORTAR PDF imprime la ficha con el título "
                            + "«Ficha Datos - Domiciliación Otros». Al terminar de guardar, la "
                            + "aplicación vuelve a la pestaña EXPORTAR."),
            new ArticuloAyuda("Generador de CRC: ¿cómo obtener el código de una DBF?",
                    "Abra GENERADOR DE CRC desde el menú lateral (es independiente de Domiciliación "
                            + "de Tarjetas), pulse SELECCIONAR ARCHIVO DBF y elija la tabla. La "
                            + "aplicación calcula el mismo código que gencrc.exe, lo muestra en "
                            + "pantalla y permite copiarlo con COPIAR. Con MOSTRAR/OCULTAR DEPURACIÓN "
                            + "puede ver la fecha, la hora y el tamaño usados, y escribir valores "
                            + "manuales para recalcular: si se dejan vacíos se toman del archivo "
                            + "tal cual (nombre, tamaño y hora de modificación), igual que gencrc.exe."),
            new ArticuloAyuda("¿Qué hace + ACREDITAR TODOS LOS TRABAJADORES?",
                    "Genera una fila de acreditación por cada ficha de trabajador usando su cuenta. "
                            + "Antes de confirmar, revise el listado completo con el dedo: el botón "
                            + "trabaja sobre todos los registros, no solo sobre los visibles."),
            new ArticuloAyuda("¿Cómo exportar los datos?",
                    "En EXPORTAR elija el formato (DBF v1 de 3 columnas, DBF v2 de 5 columnas, XML, "
                            + "CSV, XLSX o la base SQLite .db3) y pulse el botón de exportación. Puede "
                            + "guardar en la carpeta del teléfono o compartir por correo, WhatsApp, Zapya "
                            + "o Bluetooth. También hay ficha en PDF y listados imprimibles."),
            new ArticuloAyuda("¿Qué formato de exportación elijo?",
                    "DBF v1 y v2 son los más compatibles con sistemas antiguos (3 y 5 columnas). "
                            + "CSV y XLSX abren en hojas de cálculo; XML sirve para intercambio entre "
                            + "programas; la base SQLite .db3 es la copia completa; y el PDF es una "
                            + "ficha imprimible."),
            new ArticuloAyuda("¿Cómo comparto o imprimo una exportación?",
                    "Al terminar de exportar puede guardar el archivo en la carpeta del teléfono o "
                            + "compartirlo por correo, WhatsApp, Zapya o Bluetooth. Los listados y la "
                            + "ficha en PDF también pueden enviarse a una impresora desde el menú de "
                            + "compartir de Android."),
            new ArticuloAyuda("¿Cómo importar datos?",
                    "Desde IMPORTAR DATOS seleccione un archivo CSV, XML, DBF, XLS, XLSX o DB3 "
                            + "(no ZIP). El formato se detecta por el contenido, no por la extensión, "
                            + "y al terminar se muestra cuántos registros se importaron y cuántos se "
                            + "omitieron."),
            new ArticuloAyuda("¿Cómo funcionan las actualizaciones?",
                    "Abra ACTUALIZACIONES desde el menú o toque el pie del menú lateral. Con "
                            + "Internet, la aplicación consulta la versión publicada; si hay una nueva, "
                            + "muestra el aviso y permite descargarla e instalarla.")
        }),
        new SeccionAyuda("fa_wrench", "Solución de problemas", "Problemas",
                "Soluciones para los inconvenientes más comunes.",
                "Problemas frecuentes", new ArticuloAyuda[]{
            new ArticuloAyuda("No aparecen los datos",
                    "Compruebe el texto del buscador, el filtro de cuenta o de importe y la página del "
                            + "listado: los filtros se conservan al cambiar de pestaña. Si el listado "
                            + "está vacío, importe o cree los registros de nuevo."),
            new ArticuloAyuda("No puedo guardar la exportación en Android 9 o anterior",
                    "En versiones antiguas el archivo se escribe en la carpeta BancoAcred del "
                            + "almacenamiento del teléfono. Verifique que la app tenga permiso de "
                            + "almacenamiento y que quede espacio libre; el aviso final indica la ruta "
                            + "exacta donde quedó el archivo."),
            new ArticuloAyuda("No encuentro el archivo que exporté",
                    "Revise el aviso final de la exportación: muestra la carpeta elegida o la ruta "
                            + "donde se guardó. En Android moderno el archivo queda en la carpeta que "
                            + "seleccione en el selector de documentos; en versiones antiguas, dentro "
                            + "de BancoAcred."),
            new ArticuloAyuda("El archivo no se importa",
                    "Confirme que no es un ZIP y que el archivo tiene datos. Revise el resumen de la "
                            + "importación: las filas sin NID o sin cuenta válida se omiten y se listan "
                            + "con su motivo. Si el archivo está abierto en otro programa, ciérrelo y "
                            + "vuelva a intentarlo."),
            new ArticuloAyuda("El PDF no muestra el nombre del trabajador",
                    "El nombre se busca por NID y por cuenta en el momento de generar el PDF. Si la "
                            + "acreditación se creó con una cuenta o un NID que ya no existe en "
                            + "TRABAJADORES, la columna muestra un guion. Corrija la ficha o vuelva a "
                            + "acreditar."),
            new ArticuloAyuda("No se detectan actualizaciones",
                    "La consulta necesita conexión a Internet. Si el teléfono no tiene red se muestra "
                            + "el aviso de sin conexión; vuelva a intentarlo desde ACTUALIZACIONES o "
                            + "tocando el pie del menú lateral."),
            new ArticuloAyuda("La aplicación va lenta o se cierra",
                    "Cierre otras aplicaciones y libere espacio de almacenamiento. Vuelva a abrir "
                            + "BancoAcred; si el problema continúa, reinicie el teléfono y compruebe "
                            + "que tiene instalada la última versión."),
            new ArticuloAyuda("La acreditación temporal rechaza el carné",
                    "El carné debe tener 11 dígitos con el formato AAMMDD#####: los seis primeros son "
                            + "la fecha de nacimiento (año de dos cifras, mes y día) y deben formar una "
                            + "fecha real que no esté en el futuro. Por ejemplo, 90010112345 es válido y "
                            + "99133112345 no (mes 13). El aviso indica el número de fila que hay que "
                            + "corregir."),
            new ArticuloAyuda("El teclado tapa el formulario",
                    "Toque el campo que quiera editar para que aparezca el teclado y desplace el "
                            + "formulario hacia arriba. En la acreditación temporal la tabla se "
                            + "desplaza sola con el teclado para que la fila que escribe quede visible. "
                            + "Al terminar, use la flecha de ocultar del teclado para ver de nuevo todos "
                            + "los campos y el botón GUARDAR."),
        }),
        new SeccionAyuda("fa_shield_halved", "Seguridad y privacidad", "Seguridad",
                "Recomendaciones para proteger tu cuenta y la información.",
                "Buenas prácticas", new ArticuloAyuda[]{
            new ArticuloAyuda("¿Dónde se guardan los datos?",
                    "Toda la información se guarda en una base SQLite dentro del teléfono. La "
                            + "aplicación no envía trabajadores ni acreditaciones a ningún servidor; "
                            + "solo consulta Internet para buscar versiones nuevas. La Acreditación "
                            + "temporal es la excepción: esa lista vive solo en memoria y se borra al "
                            + "cerrar la aplicación, así que expórtela antes de salir."),
            new ArticuloAyuda("¿Se comparten mis datos con terceros?",
                    "No. Los datos solo salen del teléfono cuando usted exporta un archivo y decide "
                            + "compartirlo. Los archivos exportados contienen NID, cuentas e importes, "
                            + "así que trátelos como información confidencial."),
            new ArticuloAyuda("¿Cómo protejo la información?",
                    "Use el bloqueo del teléfono, no deje la aplicación abierta en equipos ajenos y "
                            + "trate los archivos exportados como información confidencial: contienen "
                            + "NID, cuentas e importes."),
            new ArticuloAyuda("¿Cómo hago una copia de seguridad?",
                    "Exporte la base SQLite (.db3) desde EXPORTAR y guarde el archivo en un lugar "
                            + "seguro. Para restaurarla, use IMPORTAR DATOS con ese mismo archivo; se "
                            + "añaden los registros que falten."),
            new ArticuloAyuda("¿Qué hago si pierdo o me roban el teléfono?",
                    "Bloquee el dispositivo desde su cuenta de Google y cambie las contraseñas que "
                            + "puedan estar asociadas. Si tenía una copia .db3 reciente, podrá "
                            + "restaurarla en un teléfono nuevo con IMPORTAR DATOS."),
            new ArticuloAyuda("¿Por qué debo cerrar la sesión?",
                    "Al SALIR se cierra la base de datos y se descartan las listas temporales. Si el "
                            + "teléfono es compartido, cierre la aplicación al terminar y use ELIMINAR "
                            + "DATOS solo cuando realmente quiera borrar la información.")
        }),
        new SeccionAyuda("fa_database", "Datos y copias de seguridad", "Copias",
                "Aprende a respaldar, restaurar y mover la información del sistema.",
                "Copias y restauración", new ArticuloAyuda[]{
            new ArticuloAyuda("¿Cómo hago una copia completa?",
                    "Abra EXPORTAR y elija la base SQLite (.db3). Ese archivo contiene trabajadores y "
                            + "acreditaciones. Guárdelo en una carpeta segura o envíelo a otro "
                            + "dispositivo; el aviso final confirma la ruta."),
            new ArticuloAyuda("¿Cómo restauro los datos en un teléfono nuevo?",
                    "Instale BancoAcred, abra IMPORTAR DATOS y seleccione la copia .db3. La "
                            + "aplicación la detecta por el contenido y añade los registros que falten "
                            + "sin pedir la extensión exacta."),
            new ArticuloAyuda("¿Cada cuánto debo respaldar?",
                    "Haga una copia al terminar cada jornada o después de una importación importante. "
                            + "Conserve más de una copia y, si es posible, guárdela fuera del teléfono: "
                            + "tarjeta, correo o equipo de la oficina."),
            new ArticuloAyuda("¿Puedo llevar los datos a la computadora?",
                    "Sí. Exporte XLSX o CSV para abrirlos en una hoja de cálculo, DBF para sistemas "
                            + "antiguos, XML para intercambio o .db3 para conservar la base completa. "
                            + "Puede compartirlos por correo o Bluetooth."),
            new ArticuloAyuda("¿Qué pasa si desinstalo la aplicación?",
                    "Android borra los datos locales al desinstalar. Antes de hacerlo, exporte una "
                            + "copia .db3 y guárdela fuera del teléfono; después podrá restaurarla con "
                            + "IMPORTAR DATOS."),
            new ArticuloAyuda("¿Puedo fusionar dos bases de datos?",
                    "Sí. Importe la segunda base con IMPORTAR DATOS: los registros que ya existan se "
                            + "respetan y se añaden los que falten. Revise el resumen de importación "
                            + "para comprobar cuántos se añadieron y cuántos se omitieron.")
        })
    };

    private void mostrarAyuda() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);
        dialog.setCanceledOnTouchOutside(true);
        final PanelAyuda panel = new PanelAyuda(dialog);
        dialog.setContentView(panel.construir());
        Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            ventana.setDimAmount(0f);
            ventana.setWindowAnimations(0);
            ventana.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            if (Build.VERSION.SDK_INT >= 30) {
                ventana.setDecorFitsSystemWindows(false);
            }
        }
        dialog.show();
        if (ventana != null) {
            ventana.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT);
        }
        panel.animarEntrada();
    }

    private final class PanelAyuda {
        private final Dialog dialogo;
        private final boolean compacto;
        private final boolean muyCompacto;
        private final boolean azul;
        private final int AY_ACENTO;
        private final int AY_INDIGO;
        private final int AY_TEXTO;
        private final int AY_SUAVE;
        private final int AY_BORDE;
        private final int AY_NAV;
        private final int AY_ICONO;
        private final int AY_PANEL;
        private final int AY_SELECCION;
        private final List<LinearLayout> navs = new ArrayList<LinearLayout>();
        private final List<ImageView> navIconos = new ArrayList<ImageView>();
        private final List<TextView> navEtiquetas = new ArrayList<TextView>();
        private final List<LinearLayout> articulos = new ArrayList<LinearLayout>();
        private final List<String> textosArticulos = new ArrayList<String>();
        private LinearLayout listaFaq;
        private TextView tituloPagina;
        private TextView descripcionPagina;
        private TextView tituloFaq;
        private TextView contador;
        private EditText buscador;
        private LinearLayout sinResultados;
        private LinearLayout modal;
        private TextView etiquetaSelector;
        private PopupWindow selectorAbierto;
        private boolean actualizandoSelector;
        private int seccion = 0;

        PanelAyuda(Dialog dialogo) {
            this.dialogo = dialogo;
            azul = Tema.esAzul(MainActivity.this);
            Tema.Paleta pal = Tema.paleta(MainActivity.this);
            AY_ACENTO = pal.acento;
            AY_INDIGO = pal.acentoSuave;
            AY_TEXTO = pal.texto;
            AY_SUAVE = pal.textoSuave;
            AY_BORDE = azul ? 0x3887C4F5 : 0x24FFFFFF;
            AY_NAV = azul ? 0xFFCBE0F7 : 0xFFC4C4CC;
            AY_ICONO = azul ? 0xFF8FB4D9 : 0xFF8E8E98;
            AY_PANEL = azul ? 0xFF0D2038 : 0xFF20202E;
            AY_SELECCION = azul ? 0xFF12395E : 0xFF2B2B2B;
            float densidad = getResources().getDisplayMetrics().density;
            int anchoDp = (int) (getResources().getDisplayMetrics().widthPixels / densidad);
            int menorAnchoDp = getResources().getConfiguration().smallestScreenWidthDp;
            // Un teléfono sigue siendo teléfono al girar: usamos el ancho menor para
            // no mostrar el riel de escritorio en horizontal.
            compacto = menorAnchoDp > 0 ? menorAnchoDp < 600 : anchoDp < 750;
            muyCompacto = anchoDp < 480;
        }

        View construir() {
            final FrameLayout overlay = new FrameLayout(MainActivity.this);
            final int margen = compacto ? 0 : 24;
            overlay.setPadding(dp(margen), dp(margen), dp(margen), dp(margen));
            overlay.setBackgroundColor(compacto ? 0xF2000000 : 0x94000000);
            overlay.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dialogo.dismiss(); }
            });

            modal = new LinearLayout(MainActivity.this);
            modal.setOrientation(LinearLayout.VERTICAL);
            modal.setClickable(true);
            // En el teléfono la ayuda ocupa toda la pantalla; en tablet o escritorio
            // se mantiene como ventana flotante redondeada.
            modal.setBackground(tarjeta(azul ? 0xF00B1B2E : 0xF01D1D22,
                    compacto ? 0 : AY_BORDE, compacto ? 0 : 22, compacto ? 0 : 1));
            modal.setElevation(compacto ? 0 : dp(30));

            overlay.addView(modal, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            // Barras reales del dispositivo (estado, gestos, notch). Así la cabecera
            // y el pie nunca quedan tapados ni flotando.
            overlay.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
                private int ultimoArriba = -1;
                private int ultimoAbajo = -1;
                private int ultimoIzquierda = -1;
                private int ultimoDerecha = -1;

                @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                    int arriba;
                    int abajo;
                    int izquierda;
                    int derecha;
                    if (Build.VERSION.SDK_INT >= 30) {
                        android.graphics.Insets barras = insets.getInsets(
                                WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                        arriba = barras.top;
                        abajo = barras.bottom;
                        izquierda = barras.left;
                        derecha = barras.right;
                    } else {
                        arriba = insets.getSystemWindowInsetTop();
                        abajo = insets.getSystemWindowInsetBottom();
                        izquierda = insets.getSystemWindowInsetLeft();
                        derecha = insets.getSystemWindowInsetRight();
                    }
                    if (arriba == ultimoArriba && abajo == ultimoAbajo
                            && izquierda == ultimoIzquierda && derecha == ultimoDerecha) {
                        return insets;
                    }
                    ultimoArriba = arriba;
                    ultimoAbajo = abajo;
                    ultimoIzquierda = izquierda;
                    ultimoDerecha = derecha;
                    overlay.setPadding(dp(margen) + izquierda, dp(margen) + arriba,
                            dp(margen) + derecha, dp(margen) + abajo);
                    return insets;
                }
            });
            overlay.post(new Runnable() {
                @Override public void run() { overlay.requestApplyInsets(); }
            });

            // Cabecera
            LinearLayout cabecera = new LinearLayout(MainActivity.this);
            cabecera.setOrientation(LinearLayout.HORIZONTAL);
            cabecera.setGravity(Gravity.CENTER_VERTICAL);
            cabecera.setPadding(dp(compacto ? 16 : 24), 0, dp(compacto ? 12 : 24), 0);
            modal.addView(cabecera, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(compacto ? 60 : 70)));

            FrameLayout marcaIcono = new FrameLayout(MainActivity.this);
            GradientDrawable gradienteMarca = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, new int[]{AY_ACENTO, AY_INDIGO});
            gradienteMarca.setCornerRadius(dp(12));
            marcaIcono.setBackground(gradienteMarca);
            ImageView glifoMarca = new ImageView(MainActivity.this);
            Drawable dMarca = iconoColor(drawableId("fa_circle_question"), Color.WHITE);
            if (dMarca != null) dMarca.setBounds(0, 0, dp(17), dp(17));
            glifoMarca.setImageDrawable(dMarca);
            glifoMarca.setScaleType(ImageView.ScaleType.CENTER);
            marcaIcono.addView(glifoMarca, new FrameLayout.LayoutParams(dp(17), dp(17), Gravity.CENTER));
            cabecera.addView(marcaIcono, new LinearLayout.LayoutParams(
                    dp(compacto ? 36 : 40), dp(compacto ? 36 : 40)));

            LinearLayout marcaTextos = new LinearLayout(MainActivity.this);
            marcaTextos.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lpMarcaTextos = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpMarcaTextos.leftMargin = dp(13);
            cabecera.addView(marcaTextos, lpMarcaTextos);

            TextView tituloMarca = new TextView(MainActivity.this);
            tituloMarca.setText("Centro de ayuda");
            tituloMarca.setTextSize(compacto ? 17 : 16);
            tituloMarca.setTypeface(null, android.graphics.Typeface.BOLD);
            tituloMarca.setTextColor(AY_TEXTO);
            tituloMarca.setSingleLine(true);
            tituloMarca.setEllipsize(android.text.TextUtils.TruncateAt.END);
            marcaTextos.addView(tituloMarca);

            TextView subtituloMarca = new TextView(MainActivity.this);
            subtituloMarca.setText("Asistencia y documentación");
            subtituloMarca.setTextSize(12);
            subtituloMarca.setTextColor(AY_SUAVE);
            LinearLayout.LayoutParams lpSubmarca = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpSubmarca.topMargin = dp(3);
            marcaTextos.addView(subtituloMarca, lpSubmarca);
            if (muyCompacto) subtituloMarca.setVisibility(View.GONE);

            LinearLayout acciones = new LinearLayout(MainActivity.this);
            acciones.setOrientation(LinearLayout.HORIZONTAL);
            acciones.setGravity(Gravity.CENTER_VERTICAL);
            cabecera.addView(acciones, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            ImageButton btnCerrar = botonCabecera("fa_xmark", true);
            btnCerrar.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dialogo.dismiss(); }
            });
            if (!compacto) {
                ImageButton btnMin = botonCabecera("fa_minus", false);
                btnMin.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { dialogo.dismiss(); }
                });
                acciones.addView(btnMin, new LinearLayout.LayoutParams(dp(38), dp(38)));
            }
            acciones.addView(btnCerrar, new LinearLayout.LayoutParams(
                    dp(compacto ? 42 : 38), dp(compacto ? 42 : 38)));

            View lineaCabecera = new View(MainActivity.this);
            lineaCabecera.setBackgroundColor(AY_BORDE);
            modal.addView(lineaCabecera, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

            // En el teléfono la sección se elige desde un desplegable cómodo.
            if (compacto) {
                LinearLayout banda = new LinearLayout(MainActivity.this);
                banda.setOrientation(LinearLayout.VERTICAL);
                banda.setPadding(dp(16), dp(10), dp(16), dp(12));
                banda.setBackgroundColor(azul ? 0x0A7FB4E8 : 0x05FFFFFF);
                modal.addView(banda, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                LinearLayout selector = new LinearLayout(MainActivity.this);
                selector.setOrientation(LinearLayout.HORIZONTAL);
                selector.setGravity(Gravity.CENTER_VERTICAL);
                selector.setPadding(dp(14), 0, dp(12), 0);
                selector.setBackground(tarjeta(AY_SELECCION, AY_BORDE, 12, 1));
                selector.setClickable(true);
                selector.setContentDescription("Seleccionar sección de la ayuda");
                banda.addView(selector, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));

                etiquetaSelector = new TextView(MainActivity.this);
                etiquetaSelector.setTextSize(15);
                etiquetaSelector.setTypeface(null, android.graphics.Typeface.BOLD);
                etiquetaSelector.setTextColor(AY_TEXTO);
                etiquetaSelector.setSingleLine(true);
                etiquetaSelector.setEllipsize(android.text.TextUtils.TruncateAt.END);
                selector.addView(etiquetaSelector, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                ImageView flechaSelector = new ImageView(MainActivity.this);
                Drawable dsel = iconoColor(drawableId("fa_chevron_down"), AY_SUAVE);
                if (dsel != null) dsel.setBounds(0, 0, dp(14), dp(14));
                flechaSelector.setImageDrawable(dsel);
                flechaSelector.setScaleType(ImageView.ScaleType.CENTER);
                LinearLayout.LayoutParams lpFsel = new LinearLayout.LayoutParams(dp(14), dp(14));
                lpFsel.leftMargin = dp(10);
                selector.addView(flechaSelector, lpFsel);
                selector.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { abrirSelectorSecciones(v); }
                });

                View lineaTabs = new View(MainActivity.this);
                lineaTabs.setBackgroundColor(AY_BORDE);
                modal.addView(lineaTabs, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
            }

            // Cuerpo
            LinearLayout cuerpo = new LinearLayout(MainActivity.this);
            cuerpo.setOrientation(compacto ? LinearLayout.VERTICAL : LinearLayout.HORIZONTAL);
            modal.addView(cuerpo, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

            // Riel lateral: solo en tablet y escritorio. En el teléfono ocupa
            // toda la anchura el contenido.
            LinearLayout lateral = null;
            if (!compacto) {
                lateral = new LinearLayout(MainActivity.this);
                lateral.setOrientation(LinearLayout.VERTICAL);
                lateral.setBackground(ayudaFondoLateral());
                lateral.setPadding(dp(14), dp(20), dp(14), dp(20));
                cuerpo.addView(lateral, new LinearLayout.LayoutParams(
                        dp(240), ViewGroup.LayoutParams.MATCH_PARENT));

                TextView etiquetaExplorar = new TextView(MainActivity.this);
                etiquetaExplorar.setText("EXPLORAR");
                etiquetaExplorar.setTextSize(11);
                etiquetaExplorar.setTypeface(null, android.graphics.Typeface.BOLD);
                etiquetaExplorar.setTextColor(AY_ICONO);
                etiquetaExplorar.setLetterSpacing(0.1f);
                LinearLayout.LayoutParams lpExpl = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpExpl.leftMargin = dp(12);
                lpExpl.bottomMargin = dp(12);
                lateral.addView(etiquetaExplorar, lpExpl);
            }

            // Riel de secciones solo en tablet y escritorio: en el teléfono se
            // elige la sección desde el desplegable superior.
            for (int i = 0; !compacto && i < SECCIONES_AYUDA.length; i++) {
                final int indice = i;
                SeccionAyuda s = SECCIONES_AYUDA[i];
                LinearLayout item = new LinearLayout(MainActivity.this);
                item.setOrientation(LinearLayout.HORIZONTAL);
                item.setGravity(Gravity.CENTER_VERTICAL);
                item.setClickable(true);
                item.setContentDescription(s.titulo);

                ImageView icono = new ImageView(MainActivity.this);
                Drawable di = iconoColor(drawableId(s.icono), AY_NAV);
                icono.setImageDrawable(di);
                icono.setScaleType(ImageView.ScaleType.FIT_CENTER);

                TextView etiqueta = new TextView(MainActivity.this);
                etiqueta.setText(compacto ? s.corto : s.titulo);
                etiqueta.setSingleLine(true);
                etiqueta.setTextColor(AY_NAV);
                etiqueta.setEllipsize(android.text.TextUtils.TruncateAt.END);

                item.setPadding(dp(12), dp(12), dp(12), dp(12));
                item.setBackground(ayudaFondoNav(false));
                LinearLayout.LayoutParams lpItem = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpItem.bottomMargin = dp(4);
                lateral.addView(item, lpItem);

                if (di != null) di.setBounds(0, 0, dp(15), dp(15));
                item.addView(icono, new LinearLayout.LayoutParams(dp(20), dp(15)));

                etiqueta.setTextSize(14);
                LinearLayout.LayoutParams lpEt = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lpEt.leftMargin = dp(12);
                item.addView(etiqueta, lpEt);

                item.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { mostrar(indice); }
                });
                efectoNavPresionado(item);
                navs.add(item);
                navIconos.add(icono);
                navEtiquetas.add(etiqueta);
            }

            // Espacio flexible + tarjeta de soporte (solo en el riel de escritorio)
            if (!compacto) {
                lateral.addView(new View(MainActivity.this),
                        new LinearLayout.LayoutParams(1, 0, 1f));
                lateral.addView(tarjetaSoporte(), new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                LinearLayout.LayoutParams lpRecLateral = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpRecLateral.topMargin = dp(10);
                lateral.addView(tarjetaRecomendar(), lpRecLateral);
            }

            // Contenido
            ScrollView scroll = new ScrollView(MainActivity.this);
            scroll.setFillViewport(false);
            scroll.setVerticalScrollBarEnabled(true);
            scroll.setScrollBarStyle(View.SCROLLBARS_INSIDE_OVERLAY);
            scroll.setScrollBarSize(dp(6));
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                scroll.setVerticalScrollbarThumbDrawable(tarjeta(
                        azul ? 0x3A2F9BFF : 0x26FFFFFF, 0, 3, 0));
            }
            scroll.setPadding(dp(compacto ? 16 : 32), dp(compacto ? 14 : 28),
                    dp(compacto ? 16 : 32), dp(compacto ? 22 : 32));
            scroll.setClipToPadding(false);
            if (compacto) {
                cuerpo.addView(scroll, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
            } else {
                cuerpo.addView(scroll, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1f));
            }

            LinearLayout contenido = new LinearLayout(MainActivity.this);
            contenido.setOrientation(LinearLayout.VERTICAL);
            scroll.addView(contenido, new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // Bienvenida
            LinearLayout bienvenida = new LinearLayout(MainActivity.this);
            bienvenida.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lpBien = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpBien.bottomMargin = dp(compacto ? 18 : 26);
            contenido.addView(bienvenida, lpBien);

            tituloPagina = new TextView(MainActivity.this);
            tituloPagina.setTextSize(compacto ? 21 : 27);
            tituloPagina.setTypeface(null, android.graphics.Typeface.BOLD);
            tituloPagina.setTextColor(AY_TEXTO);
            tituloPagina.setLetterSpacing(-0.02f);
            bienvenida.addView(tituloPagina, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            descripcionPagina = new TextView(MainActivity.this);
            descripcionPagina.setTextSize(14);
            descripcionPagina.setTextColor(AY_SUAVE);
            descripcionPagina.setLineSpacing(0, 1.6f);
            LinearLayout.LayoutParams lpDesc = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpDesc.topMargin = dp(compacto ? 8 : 10);
            bienvenida.addView(descripcionPagina, lpDesc);

            // Buscador
            FrameLayout cajaBusqueda = new FrameLayout(MainActivity.this);
            cajaBusqueda.setBackground(tarjeta(azul ? 0x0D2F9BFF : 0x0BFFFFFF,
                    azul ? 0x332F9BFF : 0x1AFFFFFF, 12, 1));
            LinearLayout.LayoutParams lpBusq = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(compacto ? 46 : 48));
            lpBusq.topMargin = dp(compacto ? 16 : 24);
            lpBusq.bottomMargin = dp(compacto ? 18 : 24);
            contenido.addView(cajaBusqueda, lpBusq);

            ImageView lupa = new ImageView(MainActivity.this);
            Drawable dl = iconoColor(drawableId("fa_magnifying_glass"), AY_ICONO);
            if (dl != null) dl.setBounds(0, 0, dp(16), dp(16));
            lupa.setImageDrawable(dl);
            // El vector mide 24 dp de origen: FIT_CENTER lo ajusta al recuadro de
            // 16 dp para que no se salga del buscador.
            lupa.setScaleType(ImageView.ScaleType.FIT_CENTER);
            FrameLayout.LayoutParams lpLupa = new FrameLayout.LayoutParams(dp(16), dp(16));
            lpLupa.leftMargin = dp(16);
            lpLupa.gravity = Gravity.CENTER_VERTICAL;
            cajaBusqueda.addView(lupa, lpLupa);

            buscador = new EditText(MainActivity.this);
            buscador.setBackground(null);
            buscador.setHint("Buscar ayuda, funciones o preguntas...");
            buscador.setHintTextColor(AY_ICONO);
            buscador.setTextColor(AY_TEXTO);
            buscador.setTextSize(14);
            buscador.setSingleLine(true);
            buscador.setInputType(android.text.InputType.TYPE_CLASS_TEXT);
            buscador.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
            buscador.setPadding(dp(45), 0, dp(45), 0);
            cajaBusqueda.addView(buscador, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

            if (!compacto) {
                TextView atajo = new TextView(MainActivity.this);
                atajo.setText("ESC");
                atajo.setTextSize(11);
                atajo.setTextColor(AY_ICONO);
                atajo.setBackground(tarjeta(Color.TRANSPARENT, AY_BORDE, 5, 1));
                atajo.setPadding(dp(7), dp(4), dp(7), dp(4));
                FrameLayout.LayoutParams lpAtajo = new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpAtajo.rightMargin = dp(12);
                lpAtajo.gravity = Gravity.END | Gravity.CENTER_VERTICAL;
                cajaBusqueda.addView(atajo, lpAtajo);
            }

            buscador.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View v, boolean hasFocus) {
                    cajaBusqueda.setBackground(tarjeta(
                            hasFocus ? (azul ? 0x1A2F9BFF : 0x26198754)
                                    : (azul ? 0x0D2F9BFF : 0x0BFFFFFF),
                            hasFocus ? AY_ACENTO : AY_BORDE, 12, 1));
                }
            });
            buscador.addTextChangedListener(new android.text.TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int st, int c, int a) { }
                @Override public void onTextChanged(CharSequence s, int st, int b, int c) { filtrar(s.toString()); }
                @Override public void afterTextChanged(android.text.Editable s) { }
            });

            // Tarjetas rápidas: solo en tablet/escritorio. En el teléfono las
            // pestañas de sección ya cumplen esa función.
            if (!compacto) {
                LinearLayout rejilla = new LinearLayout(MainActivity.this);
                rejilla.setOrientation(LinearLayout.HORIZONTAL);
                LinearLayout.LayoutParams lpRej = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpRej.bottomMargin = dp(28);
                contenido.addView(rejilla, lpRej);

                View c1 = tarjetaRapida("fa_book_open", "Guía de uso", "Aprende a utilizar el sistema.", 1);
                View c2 = tarjetaRapida("fa_bolt", "Funciones", "Descubre herramientas y opciones.", 2);
                View c3 = tarjetaRapida("fa_circle_exclamation", "Soluciones", "Resuelve problemas frecuentes.", 3);
                rejilla.addView(c1, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                rejilla.addView(c2, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                rejilla.addView(c3, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            }

            // Titulo de seccion + contador
            LinearLayout tituloSeccion = new LinearLayout(MainActivity.this);
            tituloSeccion.setOrientation(LinearLayout.HORIZONTAL);
            tituloSeccion.setGravity(Gravity.CENTER_VERTICAL);
            tituloSeccion.setPadding(0, 0, 0, dp(14));
            contenido.addView(tituloSeccion, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            tituloFaq = new TextView(MainActivity.this);
            tituloFaq.setTextSize(16);
            tituloFaq.setTypeface(null, android.graphics.Typeface.BOLD);
            tituloFaq.setTextColor(AY_TEXTO);
            tituloSeccion.addView(tituloFaq, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            contador = new TextView(MainActivity.this);
            contador.setTextSize(12);
            contador.setTextColor(AY_SUAVE);
            tituloSeccion.addView(contador, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            listaFaq = new LinearLayout(MainActivity.this);
            listaFaq.setOrientation(LinearLayout.VERTICAL);
            contenido.addView(listaFaq, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            sinResultados = new LinearLayout(MainActivity.this);
            sinResultados.setOrientation(LinearLayout.VERTICAL);
            sinResultados.setGravity(Gravity.CENTER);
            sinResultados.setPadding(dp(30), dp(30), dp(30), dp(30));
            sinResultados.setVisibility(View.GONE);
            ImageView lupaVacia = new ImageView(MainActivity.this);
            Drawable dv = iconoColor(drawableId("fa_magnifying_glass"), AY_SUAVE);
            if (dv != null) dv.setBounds(0, 0, dp(25), dp(25));
            lupaVacia.setImageDrawable(dv);
            lupaVacia.setScaleType(ImageView.ScaleType.CENTER);
            LinearLayout.LayoutParams lpLv = new LinearLayout.LayoutParams(dp(25), dp(25));
            lpLv.bottomMargin = dp(12);
            lpLv.gravity = Gravity.CENTER_HORIZONTAL;
            sinResultados.addView(lupaVacia, lpLv);
            TextView textoVacio = new TextView(MainActivity.this);
            textoVacio.setText("No se encontraron resultados.");
            textoVacio.setTextSize(14);
            textoVacio.setTextColor(AY_SUAVE);
            textoVacio.setGravity(Gravity.CENTER);
            sinResultados.addView(textoVacio, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView subVacio = new TextView(MainActivity.this);
            subVacio.setText("Prueba con otros términos de búsqueda.");
            subVacio.setTextSize(12);
            subVacio.setTextColor(AY_SUAVE);
            subVacio.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lpSv = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpSv.topMargin = dp(4);
            sinResultados.addView(subVacio, lpSv);
            contenido.addView(sinResultados, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            // En el teléfono el contacto de soporte viaja al final del contenido.
            if (compacto) {
                LinearLayout.LayoutParams lpSop = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpSop.topMargin = dp(18);
                contenido.addView(tarjetaSoporte(), lpSop);
                LinearLayout.LayoutParams lpRec = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpRec.topMargin = dp(12);
                contenido.addView(tarjetaRecomendar(), lpRec);
            }

            // Pie
            View lineaPie = new View(MainActivity.this);
            lineaPie.setBackgroundColor(AY_BORDE);
            modal.addView(lineaPie, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

            LinearLayout pie = new LinearLayout(MainActivity.this);
            pie.setOrientation(LinearLayout.HORIZONTAL);
            pie.setGravity(Gravity.CENTER_VERTICAL);
            pie.setPadding(dp(compacto ? 12 : 24), dp(8), dp(compacto ? 12 : 24), dp(8));
            modal.addView(pie, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            LinearLayout estado = new LinearLayout(MainActivity.this);
            estado.setOrientation(LinearLayout.HORIZONTAL);
            estado.setGravity(Gravity.CENTER_VERTICAL);
            pie.addView(estado, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            FrameLayout punto = new FrameLayout(MainActivity.this);
            GradientDrawable aroPunto = new GradientDrawable();
            aroPunto.setShape(GradientDrawable.OVAL);
            aroPunto.setColor(0x404ADE80);
            punto.setBackground(aroPunto);
            punto.setLayerType(View.LAYER_TYPE_SOFTWARE, null);
            punto.setElevation(dp(0));
            View puntoInterior = new View(MainActivity.this);
            GradientDrawable interior = new GradientDrawable();
            interior.setShape(GradientDrawable.OVAL);
            interior.setColor(0xFF4ADE80);
            puntoInterior.setBackground(interior);
            FrameLayout.LayoutParams lpPi = new FrameLayout.LayoutParams(dp(7), dp(7), Gravity.CENTER);
            punto.addView(puntoInterior, lpPi);
            estado.addView(punto, new LinearLayout.LayoutParams(dp(11), dp(11)));

            TextView textoEstado = new TextView(MainActivity.this);
            textoEstado.setText(compacto ? "Ayuda disponible" : "Sistema de ayuda disponible");
            textoEstado.setTextSize(12);
            textoEstado.setTextColor(AY_SUAVE);
            LinearLayout.LayoutParams lpTe = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpTe.leftMargin = dp(8);
            estado.addView(textoEstado, lpTe);

            LinearLayout accionesPie = new LinearLayout(MainActivity.this);
            accionesPie.setOrientation(LinearLayout.HORIZONTAL);
            pie.addView(accionesPie, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            if (!compacto) {
                TextView btnInicio = botonPie("Inicio");
                btnInicio.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) { mostrar(0); }
                });
                LinearLayout.LayoutParams lpBi = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                lpBi.rightMargin = dp(8);
                accionesPie.addView(btnInicio, lpBi);
            }
            TextView btnCerrarPie = botonPie("Cerrar");
            btnCerrarPie.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { dialogo.dismiss(); }
            });
            accionesPie.addView(btnCerrarPie, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            mostrar(0);
            return overlay;
        }

        private ImageButton botonCabecera(String icono, boolean cerrar) {
            ImageButton b = new ImageButton(MainActivity.this);
            Drawable d = iconoColor(drawableId(icono), AY_NAV);
            if (d != null) d.setBounds(0, 0, dp(16), dp(16));
            b.setImageDrawable(d);
            b.setScaleType(ImageView.ScaleType.CENTER);
            b.setPadding(dp(9), dp(9), dp(9), dp(9));
            StateListDrawable estados = new StateListDrawable();
            int colorPresionado = cerrar ? 0x40E5484D : 0x17FFFFFF;
            estados.addState(new int[]{android.R.attr.state_pressed},
                    tarjeta(colorPresionado, 0, 10, 0));
            estados.addState(new int[]{}, tarjeta(Color.TRANSPARENT, 0, 10, 0));
            b.setBackground(estados);
            return b;
        }

        private View tarjetaSoporte() {
            LinearLayout soporte = new LinearLayout(MainActivity.this);
            soporte.setOrientation(LinearLayout.VERTICAL);
            soporte.setPadding(dp(16), dp(15), dp(16), dp(15));
            GradientDrawable fondoSoporte = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, azul
                    ? new int[]{0x212F9BFF, 0x17175A96}
                    : new int[]{0x21198754, 0x17146C43});
            fondoSoporte.setCornerRadius(dp(14));
            fondoSoporte.setStroke(dp(1), (AY_ACENTO & 0x00FFFFFF) | 0x26000000);
            soporte.setBackground(fondoSoporte);

            LinearLayout filaTitulo = new LinearLayout(MainActivity.this);
            filaTitulo.setOrientation(LinearLayout.HORIZONTAL);
            filaTitulo.setGravity(Gravity.CENTER_VERTICAL);

            ImageView iconoSoporte = new ImageView(MainActivity.this);
            Drawable ds = iconoColor(drawableId("fa_headset"), AY_ACENTO);
            if (ds != null) ds.setBounds(0, 0, dp(16), dp(16));
            iconoSoporte.setImageDrawable(ds);
            iconoSoporte.setScaleType(ImageView.ScaleType.CENTER);
            filaTitulo.addView(iconoSoporte, new LinearLayout.LayoutParams(dp(18), dp(18)));

            TextView tituloSoporte = new TextView(MainActivity.this);
            tituloSoporte.setText("¿Necesitas ayuda?");
            tituloSoporte.setTextSize(14);
            tituloSoporte.setTypeface(null, android.graphics.Typeface.BOLD);
            tituloSoporte.setTextColor(AY_TEXTO);
            LinearLayout.LayoutParams lpTS = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpTS.leftMargin = dp(9);
            filaTitulo.addView(tituloSoporte, lpTS);
            soporte.addView(filaTitulo, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView textoSoporte = new TextView(MainActivity.this);
            textoSoporte.setText("Franklin Ramos Lamadrid (Kaky°) · Unicornio Software Cuba®");
            textoSoporte.setTextSize(12);
            textoSoporte.setTextColor(AY_SUAVE);
            textoSoporte.setLineSpacing(0, 1.5f);
            LinearLayout.LayoutParams lpXs = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpXs.topMargin = dp(8);
            soporte.addView(textoSoporte, lpXs);

            LinearLayout.LayoutParams lpFila = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpFila.topMargin = dp(6);
            soporte.addView(filaContacto("fa_gmail", "kakycu@gmail.com",
                    "Escribir un correo al autor",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { correoSoporte(); }
                    }), lpFila);
            soporte.addView(filaContacto("fa_whatsapp", "+53 59860773",
                    "Móvil Personal y WhatsApp",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { marcarTelefono("+53 59860773"); }
                    }), lpFila);
            soporte.addView(filaContacto("fa_house", "+53 32 415418",
                    "Teléfono del hogar",
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { marcarTelefono("+53 32 415418"); }
                    }), lpFila);

            // Dos botones planos: llamar al móvil o escribir por WhatsApp con los datos técnicos.
            LinearLayout accionesSoporte = new LinearLayout(MainActivity.this);
            accionesSoporte.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams lpAcciones = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpAcciones.topMargin = dp(8);

            LinearLayout botonLlamar = botonSoporte("fa_phone", "Llamar", AY_ACENTO,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { marcarTelefono("+53 59860773"); }
                    });
            LinearLayout.LayoutParams lpLlamar = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpLlamar.rightMargin = dp(8);
            accionesSoporte.addView(botonLlamar, lpLlamar);

            LinearLayout botonWhatsApp = botonSoporte("fa_whatsapp", "WhatsApp",
                    0xFF25D366, new View.OnClickListener() {
                        @Override public void onClick(View v) { whatsappSoporte(); }
                    });
            accionesSoporte.addView(botonWhatsApp, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            soporte.addView(accionesSoporte, lpAcciones);

            LinearLayout enlace = new LinearLayout(MainActivity.this);
            enlace.setOrientation(LinearLayout.HORIZONTAL);
            enlace.setGravity(Gravity.CENTER_VERTICAL);
            enlace.setClickable(true);
            enlace.setPadding(0, dp(12), 0, 0);
            TextView textoEnlace = new TextView(MainActivity.this);
            textoEnlace.setText("Escribir un correo al autor");
            textoEnlace.setTextSize(13);
            textoEnlace.setTextColor(AY_ACENTO);
            enlace.addView(textoEnlace, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            ImageView flechaEnlace = new ImageView(MainActivity.this);
            Drawable de = iconoColor(drawableId("fa_arrow_right"), AY_ACENTO);
            if (de != null) de.setBounds(0, 0, dp(12), dp(12));
            flechaEnlace.setImageDrawable(de);
            flechaEnlace.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lpFe = new LinearLayout.LayoutParams(dp(12), dp(12));
            lpFe.leftMargin = dp(5);
            enlace.addView(flechaEnlace, lpFe);
            enlace.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { correoSoporte(); }
            });
            soporte.addView(enlace, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return soporte;
        }

        /** Tarjeta para invitar a otra persona a descargar la aplicación. */
        private View tarjetaRecomendar() {
            LinearLayout tarjeta = new LinearLayout(MainActivity.this);
            tarjeta.setOrientation(LinearLayout.VERTICAL);
            tarjeta.setPadding(dp(16), dp(15), dp(16), dp(15));
            GradientDrawable fondo = new GradientDrawable(
                    GradientDrawable.Orientation.TL_BR, azul
                    ? new int[]{0x142F9BFF, 0x0A175A96}
                    : new int[]{0x14198754, 0x0A146C43});
            fondo.setCornerRadius(dp(14));
            fondo.setStroke(dp(1), AY_BORDE);
            tarjeta.setBackground(fondo);

            LinearLayout filaTitulo = new LinearLayout(MainActivity.this);
            filaTitulo.setOrientation(LinearLayout.HORIZONTAL);
            filaTitulo.setGravity(Gravity.CENTER_VERTICAL);
            ImageView icono = new ImageView(MainActivity.this);
            Drawable di = iconoColor(drawableId("fa_share"), AY_ACENTO);
            if (di != null) di.setBounds(0, 0, dp(16), dp(16));
            icono.setImageDrawable(di);
            icono.setScaleType(ImageView.ScaleType.CENTER);
            filaTitulo.addView(icono, new LinearLayout.LayoutParams(dp(18), dp(18)));

            TextView titulo = new TextView(MainActivity.this);
            titulo.setText("Recomendar a un amigo");
            titulo.setTextSize(14);
            titulo.setTypeface(null, android.graphics.Typeface.BOLD);
            titulo.setTextColor(AY_TEXTO);
            LinearLayout.LayoutParams lpTi = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpTi.leftMargin = dp(9);
            filaTitulo.addView(titulo, lpTi);
            tarjeta.addView(filaTitulo, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView texto = new TextView(MainActivity.this);
            texto.setText("Comparte Visiones BancoAcred con un amigo: escribe su correo y le "
                    + "enviaremos el enlace de descarga de GitHub.");
            texto.setTextSize(12);
            texto.setTextColor(AY_SUAVE);
            texto.setLineSpacing(0, 1.5f);
            LinearLayout.LayoutParams lpTexto = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpTexto.topMargin = dp(8);
            tarjeta.addView(texto, lpTexto);

            LinearLayout enlace = new LinearLayout(MainActivity.this);
            enlace.setOrientation(LinearLayout.HORIZONTAL);
            enlace.setGravity(Gravity.CENTER_VERTICAL);
            enlace.setClickable(true);
            enlace.setPadding(0, dp(10), 0, 0);
            TextView textoEnlace = new TextView(MainActivity.this);
            textoEnlace.setText("Enviar invitación");
            textoEnlace.setTextSize(13);
            textoEnlace.setTextColor(AY_ACENTO);
            enlace.addView(textoEnlace, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            ImageView flecha = new ImageView(MainActivity.this);
            Drawable df = iconoColor(drawableId("fa_arrow_right"), AY_ACENTO);
            if (df != null) df.setBounds(0, 0, dp(12), dp(12));
            flecha.setImageDrawable(df);
            flecha.setScaleType(ImageView.ScaleType.FIT_CENTER);
            LinearLayout.LayoutParams lpFlecha = new LinearLayout.LayoutParams(dp(12), dp(12));
            lpFlecha.leftMargin = dp(5);
            enlace.addView(flecha, lpFlecha);
            enlace.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { recomendarAmigo(); }
            });
            tarjeta.addView(enlace, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return tarjeta;
        }

        /** Pide el correo del amigo y prepara la invitación con el enlace de descarga. */
        private void recomendarAmigo() {
            final Dialog dialogo = new Dialog(MainActivity.this,
                    android.R.style.Theme_Translucent_NoTitleBar);
            dialogo.setCancelable(true);
            LinearLayout caja = cajaOpciones("RECOMENDAR", "Recomendar a un amigo",
                    "Escriba el correo de su amigo y le enviaremos una invitación para "
                            + "descargar Visiones BancoAcred desde GitHub.",
                    ACENTO, "fa_share");

            final EditText campoCorreo = campo("correo@ejemplo.com", 120, null, "");
            campoCorreo.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
            LinearLayout.LayoutParams lpCampo = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpCampo.topMargin = dp(6);
            caja.addView(campoCorreo, lpCampo);

            LinearLayout botones = botonesOpciones();
            botones.addView(botonOpcion("Enviar invitación", drawableId("fa_gmail"), ACENTO,
                    new Runnable() {
                        @Override public void run() {
                            String destino = campoCorreo.getText().toString().trim();
                            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(destino).matches()) {
                                campoCorreo.setError("Escriba un correo válido.");
                                campoCorreo.requestFocus();
                                return;
                            }
                            dialogo.dismiss();
                            enviarInvitacion(destino);
                        }
                    }));
            botones.addView(botonOpcion("Cancelar", drawableId("fa_xmark"), BORDE, new Runnable() {
                @Override public void run() { dialogo.dismiss(); }
            }));
            caja.addView(botones);
            mostrarModal(dialogo, caja, 380);
            // El cursor queda en el correo, pero el teclado solo se abre al tocar el campo.
            Window ventana = dialogo.getWindow();
            if (ventana != null) {
                ventana.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
            }
            campoCorreo.post(new Runnable() {
                @Override public void run() {
                    campoCorreo.requestFocus();
                    campoCorreo.setSelection(campoCorreo.getText().length());
                }
            });
        }

        /** Abre la app de correo con la invitación y el enlace público del APK. */
        /**
         * Abre un correo ya redactado. Se usa ACTION_SEND porque Gmail y otras apps
         * ignoran el cuerpo al enviar con ACTION_SENDTO: solo mostraban el destinatario.
         */
        private void abrirCorreo(String destino, String asunto, String cuerpo,
                                 String tituloChooser, String mensajeAlterno) {
            Intent correo = new Intent(Intent.ACTION_SEND);
            correo.setType("message/rfc822");
            correo.putExtra(Intent.EXTRA_EMAIL, new String[]{destino});
            correo.putExtra(Intent.EXTRA_SUBJECT, asunto);
            correo.putExtra(Intent.EXTRA_TEXT, cuerpo);
            Intent envio;
            if (correo.resolveActivity(getPackageManager()) != null) {
                envio = Intent.createChooser(correo, tituloChooser);
            } else {
                // Respaldo para apps que solo entienden mailto.
                Intent alterno = new Intent(Intent.ACTION_SENDTO,
                        Uri.fromParts("mailto", destino, null));
                alterno.putExtra(Intent.EXTRA_SUBJECT, asunto);
                alterno.putExtra(Intent.EXTRA_TEXT, cuerpo);
                envio = Intent.createChooser(alterno, tituloChooser);
            }
            try {
                startActivity(envio);
            } catch (Exception e) {
                avisoModal("CORREO", "Unicornio Software Cuba®", mensajeAlterno);
            }
        }

        private void enviarInvitacion(String destino) {
            String version = AppInfo.versionCompleta(MainActivity.this);
            String asunto = "Te recomiendo Visiones BancoAcred (descarga gratis)";
            String cuerpo = "Hola:\n\n"
                    + "Te recomiendo Visiones BancoAcred, la aplicación de Unicornio Software "
                    + "Cuba® para llevar los trabajadores y sus acreditaciones bancarias en el "
                    + "teléfono, sin necesidad de conexión a Internet.\n\n"
                    + "Descarga gratis la última versión desde GitHub:\n"
                    + URL_DESCARGA_APK + "\n\n"
                    + "Página del proyecto:\n" + URL_PROYECTO + "\n\n"
                    + "Cómo instalarla:\n"
                    + "1. Abre el enlace en el teléfono y descarga el archivo .apk.\n"
                    + "2. Si Android lo pide, permite instalar aplicaciones de esta fuente.\n"
                    + "3. Abre el archivo descargado y pulsa Instalar.\n\n"
                    + "Versión recomendada: " + version + "\n\n"
                    + "Un saludo,\n"
                    + "— Enviado desde Visiones BancoAcred.\n";
            abrirCorreo(destino, asunto, cuerpo, "Enviar invitación",
                    "Copie este enlace y compártalo con su amigo:\n" + URL_DESCARGA_APK);
        }

        /**
         * Botón plano de la tarjeta de ayuda: icono y texto en una sola línea, con borde
         * suave y estado presionado. El alto supera los 40 dp para que el toque sea cómodo.
         */
        private LinearLayout botonSoporte(String icono, String texto, int color,
                                          View.OnClickListener accion) {
            LinearLayout b = new LinearLayout(MainActivity.this);
            b.setOrientation(LinearLayout.HORIZONTAL);
            b.setGravity(Gravity.CENTER);
            b.setPadding(dp(12), dp(11), dp(12), dp(11));
            b.setClickable(true);
            b.setFocusable(true);
            StateListDrawable estados = new StateListDrawable();
            estados.addState(new int[]{android.R.attr.state_pressed},
                    tarjeta(0x26FFFFFF, (color & 0x00FFFFFF) | 0x73000000, 10, 1));
            estados.addState(new int[]{},
                    tarjeta(0x0DFFFFFF, (color & 0x00FFFFFF) | 0x40000000, 10, 1));
            b.setBackground(estados);

            ImageView i = new ImageView(MainActivity.this);
            Drawable di = iconoColor(drawableId(icono), color);
            if (di != null) di.setBounds(0, 0, dp(15), dp(15));
            i.setImageDrawable(di);
            i.setScaleType(ImageView.ScaleType.CENTER);
            b.addView(i, new LinearLayout.LayoutParams(dp(16), dp(16)));

            TextView t = new TextView(MainActivity.this);
            t.setText(texto);
            t.setTextSize(12);
            t.setTypeface(null, android.graphics.Typeface.BOLD);
            t.setTextColor(color);
            LinearLayout.LayoutParams lpTexto = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpTexto.leftMargin = dp(7);
            b.addView(t, lpTexto);
            b.setOnClickListener(accion);
            return b;
        }

        /** Fila de contacto con icono, dato principal y detalle; toda la fila es pulsable. */
        private View filaContacto(String icono, String valor, String detalle,
                                  View.OnClickListener accion) {
            LinearLayout fila = new LinearLayout(MainActivity.this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            fila.setPadding(dp(10), dp(9), dp(10), dp(9));
            fila.setClickable(true);
            fila.setFocusable(true);
            StateListDrawable estados = new StateListDrawable();
            estados.addState(new int[]{android.R.attr.state_pressed},
                    tarjeta(0x24FFFFFF, 0, 10, 0));
            estados.addState(new int[]{},
                    tarjeta((AY_ACENTO & 0x00FFFFFF) | 0x12000000, 0, 10, 0));
            fila.setBackground(estados);

            ImageView i = new ImageView(MainActivity.this);
            Drawable di = iconoColor(drawableId(icono), AY_ACENTO);
            if (di != null) di.setBounds(0, 0, dp(15), dp(15));
            i.setImageDrawable(di);
            i.setScaleType(ImageView.ScaleType.CENTER);
            fila.addView(i, new LinearLayout.LayoutParams(dp(17), dp(17)));

            LinearLayout textos = new LinearLayout(MainActivity.this);
            textos.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams lpTextos = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpTextos.leftMargin = dp(10);

            TextView principal = new TextView(MainActivity.this);
            principal.setText(valor);
            principal.setTextSize(13);
            principal.setTypeface(null, android.graphics.Typeface.BOLD);
            principal.setTextColor(AY_ACENTO);
            textos.addView(principal, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView secundario = new TextView(MainActivity.this);
            secundario.setText(detalle);
            secundario.setTextSize(11);
            secundario.setTextColor(AY_SUAVE);
            textos.addView(secundario, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            fila.addView(textos, lpTextos);
            fila.setOnClickListener(accion);
            return fila;
        }

        /** Datos técnicos que acompañan al correo y al mensaje de WhatsApp. */
        private String datosTecnicosSoporte() {
            String fecha = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm",
                    Locale.getDefault()).format(new java.util.Date());
            String dispositivo = Build.MANUFACTURER + " " + Build.MODEL
                    + " · Android " + Build.VERSION.RELEASE + " (API " + Build.VERSION.SDK_INT + ")";
            return "· Aplicación: Visiones BancoAcred\n"
                    + "· Versión: " + AppInfo.versionCompleta(MainActivity.this) + "\n"
                    + "· Compilación (versionCode): " + AppInfo.compilacion(MainActivity.this) + "\n"
                    + "· Dispositivo: " + dispositivo + "\n"
                    + "· Fecha del mensaje: " + fecha + "\n";
        }

        /** Abre la app de correo con destinatario, asunto y cuerpo ya redactados. */
        private void correoSoporte() {
            String version = AppInfo.versionCompleta(MainActivity.this);
            int compilacion = AppInfo.compilacion(MainActivity.this);
            String asunto = "Soporte BancoAcred · " + version
                    + " (compilación " + compilacion + ")";
            String cuerpo = "Hola Franklin Ramos Lamadrid (Unicornio Software Cuba®):\n\n"
                    + "Necesito contactar con usted sobre su APK Visiones BancoAcred.\n\n"
                    + "Mi nombre: \n"
                    + "Mis datos (teléfono o correo para responder): \n"
                    + "Tipo de consulta (error, sugerencia, duda de uso, licencia...): \n\n"
                    + "Descripción:\n"
                    + "(Explique aquí lo que ocurre, paso a paso. Si es un error, indique qué "
                    + "estaba haciendo antes de que apareciera y adjunte una captura si puede.)\n\n"
                    + "Datos técnicos incluidos automáticamente:\n"
                    + datosTecnicosSoporte()
                    + "\nGracias por su tiempo.\n"
                    + "— Mensaje creado desde el Centro de ayuda de BancoAcred.\n";
            abrirCorreo("kakycu@gmail.com", asunto, cuerpo, "Enviar correo a soporte",
                    "Escriba a kakycu@gmail.com\n\n"
                            + "Versión instalada: " + version
                            + " (compilación " + compilacion + ").");
        }

        /**
         * Abre WhatsApp con el chat del autor y el mismo mensaje técnico que el correo.
         * Si WhatsApp no está instalado se intenta el enlace wa.me y, si tampoco hay
         * navegador, se muestra el número para escribir a mano.
         */
        private void whatsappSoporte() {
            String texto = "Hola Franklin Ramos Lamadrid (Unicornio Software Cuba®):\n\n"
                    + "Necesito contactar con usted sobre su APK Visiones BancoAcred.\n\n"
                    + "Mi nombre: \n"
                    + "Tipo de consulta (error, sugerencia, duda de uso, licencia...): \n\n"
                    + "Descripción:\n"
                    + "(Explique aquí lo que ocurre, paso a paso. Si es un error, indique qué "
                    + "estaba haciendo antes de que apareciera y adjunte una captura si puede.)\n\n"
                    + "Datos técnicos incluidos automáticamente:\n"
                    + datosTecnicosSoporte()
                    + "\nGracias por su tiempo.\n"
                    + "— Mensaje creado desde el Centro de ayuda de BancoAcred.";
            Uri enlace = Uri.parse("https://wa.me/5359860773?text=" + Uri.encode(texto));
            Intent directo = new Intent(Intent.ACTION_VIEW, enlace);
            directo.setPackage("com.whatsapp");
            try {
                startActivity(directo);
                return;
            } catch (Exception e) {
                // Sin WhatsApp instalado: se prueba el enlace universal, que abre la web.
            }
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, enlace));
            } catch (Exception e) {
                avisoModal("WHATSAPP", "Unicornio Software Cuba®",
                        "No se pudo abrir WhatsApp.\n\nEscriba al +53 59860773");
            }
        }

        /** Abre el marcador con el número indicado, sin llamar automáticamente. */
        private void marcarTelefono(String numero) {
            try {
                Intent llamar = new Intent(Intent.ACTION_DIAL,
                        Uri.parse("tel:" + numero.replace(" ", "")));
                startActivity(llamar);
            } catch (Exception e) {
                avisoModal("TELÉFONO DE SOPORTE", "Unicornio Software Cuba®", numero);
            }
        }

        private View tarjetaRapida(String icono, String titulo, String texto, final int destino) {
            LinearLayout tarjeta = new LinearLayout(MainActivity.this);
            tarjeta.setOrientation(compacto ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
            tarjeta.setGravity(compacto ? Gravity.CENTER_VERTICAL : Gravity.TOP);
            tarjeta.setPadding(dp(17), dp(17), dp(17), dp(17));
            tarjeta.setBackground(tarjeta(0x09FFFFFF, AY_BORDE, 14, 1));
            tarjeta.setClickable(true);
            LinearLayout.LayoutParams lpT = new LinearLayout.LayoutParams(
                    compacto ? ViewGroup.LayoutParams.MATCH_PARENT : 0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    compacto ? 0f : 1f);
            if (compacto) lpT.bottomMargin = dp(12);
            else lpT.rightMargin = dp(12);

            FrameLayout cajaIcono = new FrameLayout(MainActivity.this);
            cajaIcono.setBackground(tarjeta((AY_ACENTO & 0x00FFFFFF) | 0x1F000000, 0, 10, 0));
            ImageView i = new ImageView(MainActivity.this);
            Drawable di = iconoColor(drawableId(icono), AY_ACENTO);
            if (di != null) di.setBounds(0, 0, dp(16), dp(16));
            i.setImageDrawable(di);
            i.setScaleType(ImageView.ScaleType.CENTER);
            cajaIcono.addView(i, new FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER));
            LinearLayout.LayoutParams lpIcono = new LinearLayout.LayoutParams(dp(35), dp(35));
            if (compacto) lpIcono.rightMargin = dp(13);
            else lpIcono.bottomMargin = dp(13);
            tarjeta.addView(cajaIcono, lpIcono);

            LinearLayout textos = new LinearLayout(MainActivity.this);
            textos.setOrientation(LinearLayout.VERTICAL);
            TextView h = new TextView(MainActivity.this);
            h.setText(titulo);
            h.setTextSize(13);
            h.setTypeface(null, android.graphics.Typeface.BOLD);
            h.setTextColor(AY_TEXTO);
            textos.addView(h, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView p = new TextView(MainActivity.this);
            p.setText(texto);
            p.setTextSize(12);
            p.setTextColor(AY_SUAVE);
            p.setLineSpacing(0, 1.5f);
            LinearLayout.LayoutParams lpP = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpP.topMargin = dp(7);
            textos.addView(p, lpP);
            tarjeta.addView(textos, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            tarjeta.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { mostrar(destino); }
            });
            efectoNavPresionado(tarjeta);
            tarjeta.setLayoutParams(lpT);
            return tarjeta;
        }

        private TextView botonPie(String texto) {
            TextView b = new TextView(MainActivity.this);
            b.setText(texto);
            b.setTextSize(12);
            b.setTextColor(AY_NAV);
            b.setPadding(dp(compacto ? 16 : 12), dp(compacto ? 11 : 8),
                    dp(compacto ? 16 : 12), dp(compacto ? 11 : 8));
            StateListDrawable estados = new StateListDrawable();
            estados.addState(new int[]{android.R.attr.state_pressed},
                    tarjeta(0x12FFFFFF, AY_BORDE, 8, 1));
            estados.addState(new int[]{}, tarjeta(Color.TRANSPARENT, AY_BORDE, 8, 1));
            b.setBackground(estados);
            b.setClickable(true);
            efectoNavPresionado(b);
            return b;
        }

        private void mostrar(int indice) {
            seccion = indice;
            SeccionAyuda s = SECCIONES_AYUDA[indice];
            tituloPagina.setText(s.titulo);
            descripcionPagina.setText(s.descripcion);
            tituloFaq.setText(s.tituloFaq);
            if (buscador != null) buscador.setText("");
            listaFaq.removeAllViews();
            articulos.clear();
            textosArticulos.clear();
            for (ArticuloAyuda a : s.articulos) {
                listaFaq.addView(filaFaq(a));
            }
            if (etiquetaSelector != null) {
                etiquetaSelector.setText(s.titulo);
            }
            for (int i = 0; i < navs.size(); i++) {
                boolean activo = i == indice;
                navs.get(i).setActivated(activo);
                navs.get(i).setBackground(ayudaFondoNav(activo));
                int color = activo ? AY_ACENTO : AY_NAV;
                Drawable di = iconoColor(drawableId(SECCIONES_AYUDA[i].icono), color);
                if (di != null) di.setBounds(0, 0, dp(15), dp(15));
                navIconos.get(i).setImageDrawable(di);
                if (navEtiquetas.get(i).getVisibility() != View.GONE) {
                    navEtiquetas.get(i).setTextColor(activo ? AY_TEXTO : AY_NAV);
                    navEtiquetas.get(i).setTypeface(null,
                            activo ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
                }
            }
            filtrar("");
        }

        private void abrirSelectorSecciones(View ancla) {
            if (selectorAbierto != null && selectorAbierto.isShowing()) {
                selectorAbierto.dismiss();
                selectorAbierto = null;
                return;
            }
            LinearLayout lista = new LinearLayout(MainActivity.this);
            lista.setOrientation(LinearLayout.VERTICAL);
            lista.setPadding(dp(6), dp(6), dp(6), dp(6));

            for (int i = 0; i < SECCIONES_AYUDA.length; i++) {
                final int indice = i;
                SeccionAyuda s = SECCIONES_AYUDA[i];
                boolean activo = i == seccion;

                LinearLayout fila = new LinearLayout(MainActivity.this);
                fila.setOrientation(LinearLayout.HORIZONTAL);
                fila.setGravity(Gravity.CENTER_VERTICAL);
                fila.setPadding(dp(12), 0, dp(12), 0);
                fila.setBackground(tarjeta(activo ? (azul ? 0x332F9BFF : 0x2E198754)
                        : Color.TRANSPARENT, Color.TRANSPARENT, 9, 0));
                fila.setClickable(true);

                ImageView icono = new ImageView(MainActivity.this);
                Drawable di = iconoColor(drawableId(s.icono), activo ? AY_ACENTO : AY_NAV);
                if (di != null) di.setBounds(0, 0, dp(16), dp(16));
                icono.setImageDrawable(di);
                icono.setScaleType(ImageView.ScaleType.CENTER);
                fila.addView(icono, new LinearLayout.LayoutParams(dp(16), dp(16)));

                TextView etiqueta = new TextView(MainActivity.this);
                etiqueta.setText(s.corto + "  ·  " + s.titulo);
                etiqueta.setTextSize(14);
                etiqueta.setSingleLine(true);
                etiqueta.setEllipsize(android.text.TextUtils.TruncateAt.END);
                etiqueta.setTextColor(activo ? AY_TEXTO : AY_NAV);
                etiqueta.setTypeface(null,
                        activo ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
                LinearLayout.LayoutParams lpEt = new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
                lpEt.leftMargin = dp(11);
                fila.addView(etiqueta, lpEt);

                ImageView marca = new ImageView(MainActivity.this);
                Drawable dm = iconoColor(drawableId("fa_check"), AY_ACENTO);
                if (dm != null) dm.setBounds(0, 0, dp(14), dp(14));
                marca.setImageDrawable(dm);
                marca.setScaleType(ImageView.ScaleType.CENTER);
                marca.setVisibility(activo ? View.VISIBLE : View.INVISIBLE);
                LinearLayout.LayoutParams lpMarca = new LinearLayout.LayoutParams(dp(14), dp(14));
                lpMarca.leftMargin = dp(8);
                fila.addView(marca, lpMarca);

                fila.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (selectorAbierto != null) {
                            selectorAbierto.dismiss();
                            selectorAbierto = null;
                        }
                        mostrar(indice);
                    }
                });
                efectoNavPresionado(fila);
                LinearLayout.LayoutParams lpFila = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
                lpFila.bottomMargin = dp(1);
                lista.addView(fila, lpFila);
            }

            int ancho = ancla.getWidth();
            final PopupWindow popup = new PopupWindow(lista,
                    ancho > 0 ? ancho : dp(220), ViewGroup.LayoutParams.WRAP_CONTENT, true);
            popup.setBackgroundDrawable(tarjeta(azul ? 0xFF0F2541 : 0xFF26262F, AY_BORDE, 14, 1));
            popup.setOutsideTouchable(true);
            popup.setElevation(dp(16));
            popup.setOnDismissListener(new PopupWindow.OnDismissListener() {
                @Override public void onDismiss() {
                    if (selectorAbierto == popup) selectorAbierto = null;
                }
            });
            selectorAbierto = popup;
            popup.showAsDropDown(ancla, 0, dp(6));
        }

        private Drawable ayudaFondoNav(boolean activo) {
            GradientDrawable d = new GradientDrawable();
            d.setCornerRadius(dp(10));
            d.setColor(activo ? ((AY_ACENTO & 0x00FFFFFF) | 0x21000000) : Color.TRANSPARENT);
            d.setStroke(dp(1), activo ? ((AY_ACENTO & 0x00FFFFFF) | 0x2E000000) : Color.TRANSPARENT);
            return d;
        }

        private LinearLayout filaFaq(ArticuloAyuda a) {
            final LinearLayout item = new LinearLayout(MainActivity.this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setBackground(tarjeta(0x06FFFFFF, AY_BORDE, 14, 1));
            LinearLayout.LayoutParams lpItem = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpItem.bottomMargin = dp(10);
            item.setLayoutParams(lpItem);

            final LinearLayout pregunta = new LinearLayout(MainActivity.this);
            pregunta.setOrientation(LinearLayout.HORIZONTAL);
            pregunta.setGravity(Gravity.CENTER_VERTICAL);
            pregunta.setPadding(dp(16), dp(compacto ? 15 : 16), dp(16), dp(compacto ? 15 : 16));
            pregunta.setMinimumHeight(dp(52));
            pregunta.setClickable(true);
            item.addView(pregunta, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            TextView t = new TextView(MainActivity.this);
            t.setText(a.pregunta);
            t.setTextSize(compacto ? 14 : 13);
            t.setTypeface(null, android.graphics.Typeface.BOLD);
            t.setTextColor(AY_TEXTO);
            t.setLineSpacing(0, 1.4f);
            pregunta.addView(t, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final ImageView flecha = new ImageView(MainActivity.this);
            Drawable df = iconoColor(drawableId("fa_chevron_down"), AY_ICONO);
            if (df != null) df.setBounds(0, 0, dp(12), dp(12));
            flecha.setImageDrawable(df);
            flecha.setScaleType(ImageView.ScaleType.CENTER);
            LinearLayout.LayoutParams lpFlecha = new LinearLayout.LayoutParams(dp(12), dp(12));
            lpFlecha.leftMargin = dp(15);
            pregunta.addView(flecha, lpFlecha);

            final TextView respuesta = new TextView(MainActivity.this);
            respuesta.setText(a.respuesta);
            respuesta.setTextSize(compacto ? 14 : 13);
            respuesta.setTextColor(AY_SUAVE);
            respuesta.setLineSpacing(0, compacto ? 1.6f : 1.75f);
            respuesta.setPadding(dp(16), 0, dp(16), dp(16));
            respuesta.setVisibility(View.GONE);
            item.addView(respuesta, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            item.setTag(new View[]{flecha, respuesta});
            pregunta.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) {
                    boolean abierto = respuesta.getVisibility() == View.VISIBLE;
                    for (int i = 0; i < articulos.size(); i++) {
                        cerrarFaq(articulos.get(i));
                    }
                    if (!abierto) {
                        respuesta.setVisibility(View.VISIBLE);
                        respuesta.setAlpha(0f);
                        respuesta.animate().alpha(1f).setDuration(200).start();
                        flecha.animate().rotation(180f).setDuration(200).start();
                        flecha.setColorFilter(AY_ACENTO, PorterDuff.Mode.SRC_IN);
                    }
                }
            });

            articulos.add(item);
            textosArticulos.add(a.pregunta + " " + a.respuesta);
            return item;
        }

        private void cerrarFaq(LinearLayout item) {
            Object etiqueta = item.getTag();
            if (!(etiqueta instanceof View[])) return;
            View[] partes = (View[]) etiqueta;
            partes[1].setVisibility(View.GONE);
            partes[0].animate().rotation(0f).setDuration(200).start();
            ((ImageView) partes[0]).setColorFilter(AY_ICONO, PorterDuff.Mode.SRC_IN);
        }

        private void filtrar(String consulta) {
            String q = normalizar(consulta);
            int visibles = 0;
            for (int i = 0; i < articulos.size(); i++) {
                boolean coincide = q.isEmpty() || normalizar(textosArticulos.get(i)).contains(q);
                articulos.get(i).setVisibility(coincide ? View.VISIBLE : View.GONE);
                if (coincide) visibles++;
            }
            sinResultados.setVisibility(visibles == 0 ? View.VISIBLE : View.GONE);
            contador.setText(visibles + (visibles == 1 ? " resultado" : " resultados"));
        }

        private String normalizar(String t) {
            String base = java.text.Normalizer.normalize(t == null ? "" : t,
                    java.text.Normalizer.Form.NFD);
            return base.replaceAll("\\p{InCombiningDiacriticalMarks}+", "")
                    .toLowerCase(java.util.Locale.ROOT);
        }

        private Drawable ayudaFondoLateral() {
            return new Drawable() {
                private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
                @Override public void draw(Canvas canvas) {
                    Rect b = getBounds();
                    pintura.setColor(azul ? 0x0A2F9BFF : 0x05FFFFFF);
                    canvas.drawRect(b.left, b.top, b.right, b.bottom, pintura);
                    pintura.setColor(AY_BORDE);
                    canvas.drawRect(b.right - 1, b.top, b.right, b.bottom, pintura);
                }
                @Override public void setAlpha(int alpha) { pintura.setAlpha(alpha); invalidateSelf(); }
                @Override public void setColorFilter(ColorFilter cf) {
                    pintura.setColorFilter(cf); invalidateSelf();
                }
                @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
            };
        }

        void animarEntrada() {
            if (modal == null) return;
            modal.setAlpha(0f);
            modal.setScaleX(0.96f);
            modal.setScaleY(0.96f);
            modal.setTranslationY(dp(15));
            modal.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                    .setDuration(300).setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    /** Abre el selector sin filtrar por extensión: el formato se detecta por el contenido. */
    private void elegirArchivo(int requestCode) {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        try {
            startActivityForResult(intent, requestCode);
        } catch (Exception e) {
            Intent alterno = new Intent(Intent.ACTION_GET_CONTENT);
            alterno.addCategory(Intent.CATEGORY_OPENABLE);
            alterno.setType("*/*");
            startActivityForResult(alterno, requestCode);
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_GUARDAR) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                try {
                    guardarEnCarpeta(data.getData());
                } catch (Exception e) {
                    pendienteDatos = null;
                    pendienteNombre = null;
                    pendienteCrc = false;
                    aviso("No se pudo guardar: " + e.getMessage());
                }
            }
            return;
        }
        if (requestCode == REQ_CRC_ARCHIVO) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null) {
                if (crcUi != null) crcUi.procesarArchivo(data.getData());
            }
            return;
        }
        if (requestCode == REQ_CRC_TXT) {
            if (resultCode == RESULT_OK && data != null && data.getData() != null
                    && pendienteCrcTxtCodigo != null) {
                Uri destino = data.getData();
                String nombreArchivo = nombreDeUri(destino);
                if (nombreArchivo == null || nombreArchivo.isEmpty()) {
                    nombreArchivo = pendienteCrcTxtNombre == null
                            ? "CRC_" + pendienteCrcTxtCodigo + ".txt"
                            : pendienteCrcTxtNombre;
                }
                String rutaCompleta = rutaCompletaDeUri(destino, nombreArchivo);
                String rutaCarpeta = rutaCompleta;
                if (rutaCarpeta.startsWith("/")) {
                    int corte = rutaCarpeta.lastIndexOf('/');
                    if (corte > 0) rutaCarpeta = rutaCarpeta.substring(0, corte);
                }
                String fecha = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss",
                        java.util.Locale.getDefault()).format(new java.util.Date());
                String contenido = construirTextoCrcTxt(pendienteCrcTxtCodigo,
                        pendienteCrcTxtDbf, fecha, rutaCarpeta, nombreArchivo);
                java.io.OutputStream salida = null;
                try {
                    salida = getContentResolver().openOutputStream(destino, "wt");
                    if (salida != null) {
                        salida.write(contenido.getBytes(java.nio.charset.StandardCharsets.UTF_8));
                        salida.flush();
                        aviso("CRC exportado a TXT");
                    }
                } catch (Exception e) {
                    aviso("No se pudo guardar el TXT: " + e.getMessage());
                } finally {
                    if (salida != null) {
                        try { salida.close(); } catch (Exception ignorado) { }
                    }
                    pendienteCrcTxtCodigo = null;
                    pendienteCrcTxtDbf = null;
                    pendienteCrcTxtNombre = null;
                }
            } else {
                pendienteCrcTxtCodigo = null;
                pendienteCrcTxtDbf = null;
                pendienteCrcTxtNombre = null;
            }
            return;
        }
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();
        try (InputStream entrada = getContentResolver().openInputStream(uri)) {
            if (entrada == null) {
                avisoModal("IMPORTACIÓN", "No se pudo leer el archivo",
                        "El archivo seleccionado no está disponible.");
                return;
            }
            if (requestCode == REQ_IMPORT_TRABAJADORES) {
                Importers.Resultado r = Importers.importarTrabajadores(this, entrada, db);
                mostrarTrabajadores();
                resumenImportacion("Trabajadores importados", r);
            } else if (requestCode == REQ_IMPORT_ACREDITACIONES) {
                Importers.Resultado r = Importers.importarAcreditaciones(this, entrada, db);
                mostrarAcreditaciones();
                resumenImportacion("Acreditaciones importadas", r);
            } else if (requestCode == REQ_IMPORT_BASE_DATOS) {
                byte[] copia = leerBytes(entrada);
                Importers.Resultado trabajadores = Importers.importarTrabajadores(this,
                        new ByteArrayInputStream(copia), db);
                Importers.Resultado acreditaciones = Importers.importarAcreditaciones(this,
                        new ByteArrayInputStream(copia), db);
                mostrarAcreditaciones();
                resumenImportacionBaseDatos(trabajadores, acreditaciones);
            }
        } catch (Exception e) {
            avisoModal("IMPORTACIÓN", "No se pudo importar",
                    "Revise el archivo (CSV, XML, DBF, XLS, XLSX o DB3; no ZIP) "
                            + "e inténtelo de nuevo.\n\n"
                            + e.getMessage());
        }
    }

    private void resumenImportacion(String titulo, Importers.Resultado r) {
        StringBuilder mensaje = new StringBuilder();
        if (r.formato != null && r.formato.length() > 0) {
            mensaje.append("Formato detectado: ").append(r.formato).append('\n');
        }
        mensaje.append("Importados: ").append(r.importados)
                .append("\nOmitidos: ").append(r.omitidos());
        if (!r.errores.isEmpty()) {
            mensaje.append("\n\n");
            int limite = Math.min(6, r.errores.size());
            for (int i = 0; i < limite; i++) {
                mensaje.append("• ").append(r.errores.get(i)).append("\n");
            }
            if (r.errores.size() > limite) {
                mensaje.append("• … y ").append(r.errores.size() - limite).append(" más.");
            }
        }
        avisoModal("IMPORTACIÓN", titulo, mensaje.toString().trim(),
                r.importados > 0 ? BS_SUCCESS : BS_DANGER,
                r.importados > 0 ? "fa_check" : "fa_xmark");
    }

    private static byte[] leerBytes(InputStream entrada) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int leidos;
        while ((leidos = entrada.read(buffer)) != -1) {
            salida.write(buffer, 0, leidos);
        }
        return salida.toByteArray();
    }

    private void resumenImportacionBaseDatos(Importers.Resultado trabajadores,
                                             Importers.Resultado acreditaciones) {
        StringBuilder mensaje = new StringBuilder();
        String formato = trabajadores.formato;
        if (formato == null || formato.length() == 0) formato = acreditaciones.formato;
        if (formato != null && formato.length() > 0) {
            mensaje.append("Formato detectado: ").append(formato).append('\n');
        }
        mensaje.append("Trabajadores importados: ").append(trabajadores.importados)
                .append(" · Omitidos: ").append(trabajadores.omitidos()).append('\n');
        mensaje.append("Acreditaciones importadas: ").append(acreditaciones.importados)
                .append(" · Omitidos: ").append(acreditaciones.omitidos());

        List<String> errores = new ArrayList<String>();
        for (String e : trabajadores.errores) errores.add("Trabajadores: " + e);
        for (String e : acreditaciones.errores) errores.add("Acreditaciones: " + e);
        if (!errores.isEmpty()) {
            mensaje.append("\n\n");
            int limite = Math.min(6, errores.size());
            for (int i = 0; i < limite; i++) {
                mensaje.append("• ").append(errores.get(i)).append('\n');
            }
            if (errores.size() > limite) {
                mensaje.append("• … y ").append(errores.size() - limite).append(" más.");
            }
        }

        boolean ok = trabajadores.importados > 0 || acreditaciones.importados > 0;
        avisoModal("IMPORTACIÓN", "Base de datos importada", mensaje.toString().trim(),
                ok ? BS_SUCCESS : BS_DANGER, ok ? "fa_check" : "fa_xmark");
    }

    private void confirmarEliminarTodoTrabajadores() {
        confirmarEliminar("Eliminar todos los trabajadores",
                "Se eliminarán todos los trabajadores y sus acreditaciones. "
                        + "Esta acción no se puede deshacer.",
                "SÍ, eliminar todo", new Runnable() {
                    @Override public void run() {
                        db.eliminarTodosTrabajadores();
                        mostrarTrabajadores();
                        aviso("Todos los trabajadores fueron eliminados");
                    }
                });
    }

    private void confirmarEliminarTodasAcreditaciones() {
        confirmarEliminar("Eliminar todas las acreditaciones",
                "Se eliminarán todas las filas de acreditación. "
                        + "Esta acción no se puede deshacer.",
                "SÍ, eliminar todo", new Runnable() {
                    @Override public void run() {
                        db.eliminarTodasAcreditaciones();
                        mostrarAcreditaciones();
                        aviso("Todas las acreditaciones fueron eliminadas");
                    }
                });
    }

    /** "Todo Nuevo": modal propio con Sí / No / Cancelar antes de reiniciar la base. */
    private void confirmarTodoNuevo() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, PELIGRO, 16, 2));
        caja.setPadding(dp(20), dp(20), dp(20), dp(16));

        View franja = new View(this);
        franja.setBackgroundColor(PELIGRO);
        caja.addView(franja, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        LinearLayout encabezado = new LinearLayout(this);
        encabezado.setOrientation(LinearLayout.HORIZONTAL);
        encabezado.setGravity(Gravity.CENTER_VERTICAL);
        encabezado.setPadding(0, dp(12), 0, 0);
        ImageView icono = new ImageView(this);
        icono.setImageDrawable(iconoBlanco(drawableId("fa_database")));
        icono.setBackground(circulo(PELIGRO));
        icono.setPadding(dp(9), dp(9), dp(9), dp(9));
        encabezado.addView(icono, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.setPadding(dp(12), 0, 0, 0);
        TextView etiqueta = new TextView(this);
        etiqueta.setText("REINICIAR BASE DE DATOS");
        etiqueta.setTextSize(11);
        etiqueta.setTypeface(null, android.graphics.Typeface.BOLD);
        etiqueta.setTextColor(AMARILLO_AVISO);
        textos.addView(etiqueta);
        TextView tituloVista = new TextView(this);
        tituloVista.setText("Todo Nuevo");
        tituloVista.setTextSize(19);
        tituloVista.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloVista.setTextColor(TEXTO);
        textos.addView(tituloVista);
        encabezado.addView(textos, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        caja.addView(encabezado);

        TextView mensajeVista = new TextView(this);
        mensajeVista.setText("¿Desea eliminar todos los trabajadores y las acreditaciones, "
                + "y borrar los archivos temporales de exportación? "
                + "La base se optimizará y los próximos registros comenzarán en el número 1. "
                + "Esta acción no se puede deshacer.");
        mensajeVista.setTextSize(15);
        mensajeVista.setTextColor(TEXTO_SUAVE);
        mensajeVista.setPadding(0, dp(14), 0, dp(18));
        caja.addView(mensajeVista);

        // Los tres botones comparten tamaño, padding e icono: solo cambian el color.
        final Button si = boton("Sí", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                db.reiniciarBaseDatos();
                vaciarArchivosInternos();
                seleccionArchivos.clear();
                seleccionandoArchivos = false;
                mostrarTrabajadores();
                aviso("Base reiniciada y archivos temporales borrados: los ID comienzan en 1");
            }
        });
        si.setBackground(tarjeta(PELIGRO, 0, 8, 0));
        si.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_check")), null, null, null);
        final Button no = boton("No", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                aviso("Los datos se conservaron");
            }
        });
        no.setBackground(tarjeta(BARRA, 0, 8, 0));
        no.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_xmark")), null, null, null);
        final Button cancelar = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        cancelar.setBackground(tarjeta(0xFF2E2E3E, 0, 8, 0));
        cancelar.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_xmark")), null, null, null);
        caja.addView(fila(si, no, cancelar));

        // Debajo de los tres: guarda una copia de la base antes de decidir.
        Button salvar = boton("Salvar Datos Antes", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                exportarBaseDatos();
            }
        });
        salvar.setBackground(tarjeta(ACENTO_INVERSO, 0, 8, 0));
        salvar.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_save")), null, null, null);
        LinearLayout.LayoutParams lpSalvar = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        lpSalvar.topMargin = dp(10);
        caja.addView(salvar, lpSalvar);

        mostrarModal(dialog, caja, 400);
    }

    /** Icono FontAwesome local, teñido de blanco para el tema oscuro. */
    private Drawable iconoBlanco(int id) {
        return iconoColor(id, Color.WHITE);
    }

    private Drawable iconoColor(int id, int color) {
        if (id == 0) return null;
        Drawable d = getResources().getDrawable(id).mutate();
        d.setColorFilter(color, PorterDuff.Mode.SRC_IN);
        return d;
    }

    /** X de cierre con su tarjeta de siempre; solo se ajusta el glifo al botón. */
    private ImageButton botonX(int colorIcono, View.OnClickListener listener) {
        return botonIcono(drawableId("fa_xmark"), colorIcono, listener);
    }

    /** Botón de icono local con la misma tarjeta y feedback que la X. */
    private ImageButton botonIcono(int idIcono, int colorIcono, View.OnClickListener listener) {
        ImageButton b = new ImageButton(this);
        Drawable d = iconoColor(idIcono, colorIcono);
        if (d != null) d.setBounds(0, 0, dp(20), dp(20));
        b.setImageDrawable(d);
        b.setScaleType(ImageView.ScaleType.CENTER);
        b.setBackground(tarjeta(BARRA, BORDE, 9, 1));
        b.setPadding(dp(6), dp(6), dp(6), dp(6));
        b.setContentDescription("Cerrar");
        b.setOnClickListener(listener);
        efectoPresionado(b);
        return b;
    }

    /** Botón cuadrado de acción rápida con el glifo centrado y sin texto. */
    private ImageButton botonAccionIcono(int idIcono, int fondo, int borde, int tamIcono,
                                         String descripcion, View.OnClickListener listener) {
        ImageButton b = new ImageButton(this);
        Drawable d = iconoBlanco(idIcono);
        if (d != null) d.setBounds(0, 0, tamIcono, tamIcono);
        b.setImageDrawable(d);
        b.setScaleType(ImageView.ScaleType.CENTER);
        b.setBackground(tarjeta(fondo, borde, 8, borde == 0 ? 0 : 2));
        b.setPadding(dp(4), dp(4), dp(4), dp(4));
        b.setContentDescription(descripcion);
        b.setOnClickListener(listener);
        efectoPresionado(b);
        return b;
    }

    /** Salida de la barra: puerta roja, tarjeta roja y rojo más fuerte al tocar. */
    private ImageButton botonSalida(int colorIcono, View.OnClickListener listener) {
        ImageButton b = new ImageButton(this);
        Drawable d = iconoColor(drawableId("fa_exit"), colorIcono);
        if (d != null) d.setBounds(0, 0, dp(20), dp(20));
        b.setImageDrawable(d);
        b.setScaleType(ImageView.ScaleType.CENTER);

        StateListDrawable fondo = new StateListDrawable();
        fondo.addState(new int[]{android.R.attr.state_pressed},
                tarjeta(BS_DANGER, BS_DANGER, 9, 1));
        fondo.addState(new int[]{}, tarjeta(mezclarConFondo(BS_DANGER, 0.78f), BS_DANGER, 9, 1));
        b.setBackground(fondo);
        b.setPadding(dp(6), dp(6), dp(6), dp(6));
        b.setContentDescription("Cerrar aplicación");
        b.setOnClickListener(listener);
        return b;
    }

    /**
     * Muestra cualquier modal dentro de un ScrollView y limita su altura al viewport,
     * de modo que nunca quede cortado en pantallas pequeñas.
     */
    private void mostrarModal(final Dialog dialog, View contenidoModal, int anchoDp) {
        ScrollView scroller = new ScrollView(this);
        scroller.setBackgroundColor(Color.TRANSPARENT);
        scroller.setFillViewport(false);
        scroller.addView(contenidoModal, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        dialog.setContentView(scroller);

        final android.util.DisplayMetrics medidas = getResources().getDisplayMetrics();
        final int ancho = Math.min(dp(anchoDp), medidas.widthPixels - dp(24));
        final int altoMaximo = medidas.heightPixels - dp(48);
        // Se mide antes de mostrar: la ventana nace con su tamaño final, así el
        // área que recibe los toques coincide con la tarjeta que se ve.
        scroller.measure(android.view.View.MeasureSpec.makeMeasureSpec(ancho,
                        android.view.View.MeasureSpec.EXACTLY),
                android.view.View.MeasureSpec.makeMeasureSpec(altoMaximo,
                        android.view.View.MeasureSpec.AT_MOST));
        final int alto = Math.min(scroller.getMeasuredHeight(), altoMaximo);

        final Window ventana = dialog.getWindow();
        if (ventana != null) {
            ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            ventana.setGravity(Gravity.CENTER);
            ventana.setDimAmount(0.65f);
            ventana.setLayout(ancho, alto > 0 ? alto : ViewGroup.LayoutParams.WRAP_CONTENT);
        }
        dialog.show();
    }

    /**
     * Deja visible la fila del importe que tiene el cursor cuando aparece el teclado.
     * Se ejecuta al enfocar, otra vez al cambiar el alto del teclado y una última vez
     * después de que el sistema haya recolocado la ventana.
     */
    private void mantenerFilaVisible(final ScrollView scroller, final View fila) {
        final Runnable ajustar = new Runnable() {
            @Override public void run() {
                Rect visible = new Rect();
                scroller.getWindowVisibleDisplayFrame(visible);
                int[] posScroll = new int[2];
                scroller.getLocationOnScreen(posScroll);
                int[] posFila = new int[2];
                fila.getLocationOnScreen(posFila);
                // Alto realmente visible: lo que queda de lista por encima del teclado.
                int alto = Math.min(scroller.getHeight() - scroller.getPaddingBottom(),
                        visible.bottom - posScroll[1] - scroller.getPaddingBottom());
                if (alto <= 0) return;
                int arriba = posFila[1] - posScroll[1];
                int abajo = arriba + fila.getHeight();
                if (abajo + dp(16) > alto) scroller.scrollBy(0, abajo + dp(16) - alto);
                else if (arriba < dp(8)) scroller.scrollBy(0, arriba - dp(8));
            }
        };
        scroller.post(ajustar);
        scroller.postDelayed(ajustar, 350);
        scroller.postDelayed(ajustar, 600);
    }

    /** Anima el ancho de una vista (buscador flotante que se despliega). */
    private void animarAncho(final View vista, int desde, int hasta) {
        ValueAnimator animacion = ValueAnimator.ofInt(desde, hasta);
        animacion.setDuration(190);
        animacion.setInterpolator(new DecelerateInterpolator());
        animacion.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator valor) {
                ViewGroup.LayoutParams lp = vista.getLayoutParams();
                if (lp == null) return;
                lp.width = (Integer) valor.getAnimatedValue();
                vista.setLayoutParams(lp);
            }
        });
        animacion.start();
    }

    /**
     * Prepara un formulario para teclado: espacio inferior para poder desplazar el
     * último campo por encima del teclado y desplazamiento automático al enfocar.
     */
    private void prepararFormulario(final ScrollView scroll, LinearLayout vista, View... campos) {
        vista.setPadding(dp(16), dp(14), dp(16), dp(300));
        final View[] camposFormulario = campos;
        final Runnable ajustar = new Runnable() {
            @Override public void run() {
                View foco = getCurrentFocus();
                if (foco == null) return;
                boolean esCampo = false;
                for (View campo : camposFormulario) if (campo == foco) esCampo = true;
                if (!esCampo) return;
                Rect visible = new Rect();
                scroll.getWindowVisibleDisplayFrame(visible);
                int[] pos = new int[2];
                foco.getLocationOnScreen(pos);
                int exceso = pos[1] + foco.getHeight() + dp(16) - visible.bottom;
                if (exceso > 0 && visible.bottom > 0) {
                    scroll.scrollBy(0, exceso);
                }
            }
        };
        for (final View campo : campos) {
            campo.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View v, boolean tieneFoco) {
                    if (!tieneFoco) return;
                    campo.postDelayed(ajustar, 220);
                }
            });
        }
        scroll.getViewTreeObserver().addOnGlobalLayoutListener(
                new android.view.ViewTreeObserver.OnGlobalLayoutListener() {
                    @Override public void onGlobalLayout() {
                        ajustar.run();
                    }
                });
    }

    /** X del sidebar: al toque se pone roja, crece y gira; al soltar vuelve a su estado. */
    private void efectoXSidebar(final ImageButton boton, final Drawable glifo,
                                final GradientDrawable fondo) {
        final int fondoNormal = 0x33000000;
        final int bordeNormal = 0x26FFFFFF;
        final int[] colorActual = {fondoNormal};
        final ValueAnimator[] animador = new ValueAnimator[1];

        boton.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent evento) {
                if (!v.isEnabled()) return false;
                int accion = evento.getActionMasked();
                if (accion != MotionEvent.ACTION_DOWN
                        && accion != MotionEvent.ACTION_UP
                        && accion != MotionEvent.ACTION_CANCEL) return false;

                boolean presionado = accion == MotionEvent.ACTION_DOWN;
                if (animador[0] != null) animador[0].cancel();
                animador[0] = ValueAnimator.ofObject(new android.animation.ArgbEvaluator(),
                        colorActual[0], presionado ? BS_DANGER : fondoNormal);
                animador[0].setDuration(presionado ? 110 : 150);
                animador[0].addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                    @Override public void onAnimationUpdate(ValueAnimator a) {
                        colorActual[0] = (Integer) a.getAnimatedValue();
                        fondo.setColor(colorActual[0]);
                    }
                });
                animador[0].start();

                fondo.setStroke(dp(1), presionado ? 0x80FFFFFF : bordeNormal);
                if (glifo != null) {
                    glifo.setColorFilter(presionado ? Color.WHITE : 0xFFE3F2FD,
                            PorterDuff.Mode.SRC_IN);
                }
                v.animate().cancel();
                v.animate().scaleX(presionado ? 1.14f : 1f)
                        .scaleY(presionado ? 1.14f : 1f)
                        .rotation(presionado ? -12f : 0f)
                        .setDuration(presionado ? 110 : 150).start();
                return false;
            }
        });
    }

    /** Realimentación visual al mantener presionado (Android no tiene hover). */
    private void efectoPresionado(final View vista) {
        vista.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent evento) {
                if (!v.isEnabled()) return false;
                int accion = evento.getActionMasked();
                if (accion == MotionEvent.ACTION_DOWN) {
                    v.animate().cancel();
                    v.animate().alpha(0.62f).setDuration(80).start();
                } else if (accion == MotionEvent.ACTION_UP
                        || accion == MotionEvent.ACTION_CANCEL) {
                    v.animate().cancel();
                    v.animate().alpha(1f).setDuration(130).start();
                }
                return false;
            }
        });
    }

    /** Botón de paginación con la flecha FontAwesome dibujada (no caracteres). */
    private Button botonPagina(String texto, boolean atras) {
        Button b = boton(texto, null);
        Drawable flecha = iconoBlanco(drawableId(atras ? "fa_arrow_left" : "fa_arrow_right"));
        if (flecha != null) flecha.setBounds(0, 0, dp(18), dp(18));
        b.setCompoundDrawables(atras ? flecha : null, null, atras ? null : flecha, null);
        b.setCompoundDrawablePadding(dp(8));
        return b;
    }

    /** Icono de basura de la columna de acciones de las tablas. */
    private ImageButton botonBasura(int color, final Runnable alTocar) {
        ImageButton b = new ImageButton(this);
        b.setImageDrawable(iconoColor(drawableId("fa_trash"), color));
        b.setBackgroundColor(Color.TRANSPARENT);
        b.setPadding(dp(6), dp(6), dp(6), dp(6));
        b.setContentDescription("Eliminar");
        // En un ListView, un hijo enfocable desactiva el toque largo de la fila
        // (mantener pulsado para editar o eliminar). El cubo no debe tomar foco.
        b.setFocusable(false);
        b.setFocusableInTouchMode(false);
        b.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { alTocar.run(); }
        });
        return b;
    }

    /** Botón de paginación con aspecto deshabilitado cuando no aplica. */
    private void estadoPaginacion(Button boton, boolean habilitado) {
        boton.setEnabled(habilitado);
        boton.setAlpha(habilitado ? 1f : 0.4f);
        boton.setTextColor(habilitado ? Color.WHITE : TEXTO_SUAVE);
    }

    /** Coloca una "x" pequeña al final del input para limpiar los filtros. */
    private void activarBorrado(final EditText campo, final Runnable alBorrar) {
        final Drawable x = iconoColor(drawableId("fa_xmark"), TEXTO_SUAVE);
        if (x != null) {
            x.setBounds(0, 0, dp(20), dp(20));
            x.setVisible(campo.length() > 0, false);
        }
        campo.setCompoundDrawables(campo.getCompoundDrawables()[0], null, x, null);
        campo.setCompoundDrawablePadding(dp(6));
        campo.setPadding(dp(12), dp(10), dp(12), dp(10));
        campo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (x != null) x.setVisible(s.length() > 0, false);
            }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });
        campo.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent event) {
                if (x == null) return false;
                int accion = event.getActionMasked();
                if (accion == MotionEvent.ACTION_DOWN) {
                    x.setColorFilter(ACENTO, PorterDuff.Mode.SRC_IN);
                    x.invalidateSelf();
                } else if (accion == MotionEvent.ACTION_UP
                        || accion == MotionEvent.ACTION_CANCEL) {
                    x.setColorFilter(TEXTO_SUAVE, PorterDuff.Mode.SRC_IN);
                    x.invalidateSelf();
                    if (accion == MotionEvent.ACTION_UP && x.isVisible()) {
                        Drawable end = campo.getCompoundDrawables()[2];
                        int limite = campo.getWidth() - campo.getPaddingRight()
                                - (end == null ? 0 : end.getBounds().width()) - dp(6);
                        if (event.getX() >= limite) {
                            alBorrar.run();
                            return true;
                        }
                    }
                }
                return false;
            }
        });
    }

    /** Todos los botones llevan un icono FontAwesome según su acción. */
    private int iconoPara(String texto) {
        String t = texto.toLowerCase(Locale.getDefault());
        if (t.contains("cancelar") || t.contains("cerrar") || t.contains("salir")
                || t.contains("ocultar")) return drawableId("fa_xmark");
        if (t.contains("entendido") || t.contains("limpiar")) return drawableId("fa_check");
        if (t.contains("eliminar")) return drawableId("fa_trash");
        if (t.contains("guardar")) return drawableId("fa_save");
        if (t.contains("fecha")) return drawableId("fa_calendar");
        if (t.contains("imprimir")) return drawableId("fa_print");
        if (t.contains("todo") || t.contains("zip")) return drawableId("fa_archive");
        if (t.contains("exportar") || t.contains("compartir")) return drawableId("fa_export");
        if (t.contains("nueva fila")) return drawableId("fa_user_check");
        if (t.contains("agregar")) return drawableId("fa_plus");
        if (t.contains("vaciar")) return drawableId("fa_trash");
        if (t.contains("nuevo trabajador")) return drawableId("fa_user_plus");
        if (t.contains("trabajadores")) return drawableId("fa_users");
        if (t.contains("acreditaciones")) return drawableId("fa_money");
        return drawableId("fa_check");
    }

    private GradientDrawable tarjeta(int relleno, int borde, int radio, int grosorBorde) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(dp(radio));
        d.setColor(relleno);
        d.setStroke(dp(grosorBorde), borde);
        return d;
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }

    /** Botones que llevan el acento del tema contrario, según el diseño solicitado. */
    private boolean usaAcentoInverso(String texto) {
        if (texto == null) return false;
        String t = texto.toLowerCase(java.util.Locale.ROOT);
        return t.contains("acreditar todos los trabajadores")
                || t.contains("seleccionar")
                || t.contains("guardar");
    }

    /** Color único por texto para que botones sueltos e igualados coincidan siempre. */
    private int colorBoton(String texto) {
        if (texto == null) return ACENTO;
        String t = texto.toLowerCase(java.util.Locale.ROOT);
        if (t.contains("acreditar todos los trabajadores")) return AMARILLO_QUEMADO;
        if (t.contains("cancelar")) return BARRA;
        if (t.contains("eliminar")) return PELIGRO;
        return usaAcentoInverso(texto) ? ACENTO_INVERSO : ACENTO;
    }

    private Button boton(String texto, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(texto);
        b.setTextSize(14);
        b.setAllCaps(true);
        b.setOnClickListener(listener);
        b.setBackground(tarjeta(colorBoton(texto), 0, 8, 0));
        b.setTextColor(Color.WHITE);
        b.setPadding(dp(12), dp(10), dp(12), dp(10));
        b.setCompoundDrawablesWithIntrinsicBounds(iconoBlanco(iconoPara(texto)), null, null, null);
        b.setCompoundDrawablePadding(dp(8));
        efectoPresionado(b);
        return b;
    }

    private TextView etiqueta(String texto, float tam, boolean negrita) {
        TextView t = new TextView(this);
        t.setText(texto);
        t.setTextSize(tam);
        t.setTextColor(negrita ? TEXTO : TEXTO_SUAVE);
        t.setPadding(0, dp(6), 0, dp(6));
        if (negrita) {
            t.setTypeface(null, android.graphics.Typeface.BOLD);
        }
        return t;
    }

    /** Celda de texto para los listados tipo tabla. */
    private TextView celdaTabla(String texto, boolean encabezado) {
        return celdaTabla(texto, encabezado, encabezado ? 12 : 14);
    }

    private TextView celdaTabla(String texto, boolean encabezado, float tam) {
        TextView t = new TextView(this);
        t.setText(texto == null ? "" : texto);
        t.setTextSize(tam);
        t.setTextColor(encabezado ? TEXTO_SUAVE : TEXTO);
        t.setSingleLine(!encabezado);
        if (encabezado) t.setTypeface(null, android.graphics.Typeface.BOLD);
        t.setPadding(dp(4), dp(2), dp(2), dp(2));
        return t;
    }

    /** Fila de encabezado de una tabla, con los mismos pesos que las celdas. */
    private LinearLayout cabeceraTabla(String[] titulos, float[] pesos) {
        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setBackgroundColor(BARRA);
        fila.setPadding(dp(8), dp(8), dp(8), dp(8));
        for (int i = 0; i < titulos.length; i++) {
            fila.addView(celdaTabla(titulos[i], true),
                    new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, pesos[i]));
        }
        return fila;
    }

    /** Cabecera de tabla cuyos títulos se pueden tocar para ordenar por esa columna. */
    private LinearLayout cabeceraOrdenable(String[] titulos, float[] pesos,
            final int[] columna, final boolean[] ascendente, final TextView[] celdas,
            final Runnable alCambiar) {
        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setBackgroundColor(BARRA);
        fila.setPadding(dp(8), dp(8), dp(8), dp(8));
        for (int i = 0; i < titulos.length; i++) {
            final int col = i;
            TextView t = celdaTabla(titulos[i], true);
            t.setTextColor(ACENTO);
            // La columna de acciones (título vacío) no ordena la tabla.
            if (titulos[i] != null && titulos[i].length() > 0) {
                t.setOnClickListener(new View.OnClickListener() {
                    @Override public void onClick(View v) {
                        if (columna[0] == col) ascendente[0] = !ascendente[0];
                        else { columna[0] = col; ascendente[0] = true; }
                        alCambiar.run();
                    }
                });
                efectoPresionado(t);
            }
            celdas[i] = t;
            fila.addView(t, new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, pesos[i]));
        }
        return fila;
    }

    /** Muestra ▲/▼ únicamente en la columna que manda el orden. */
    private void marcarOrden(String[] titulos, TextView[] celdas, int columna, boolean asc) {
        for (int i = 0; i < celdas.length; i++) {
            if (celdas[i] == null) continue;
            String flecha = i == columna ? (asc ? " ▲" : " ▼") : "";
            celdas[i].setText(titulos[i] + flecha);
        }
    }

    /** X al final del input: aparece al escribir y limpia el campo al tocarla. */
    private void ponerX(final EditText campo) {
        final Drawable x = iconoColor(drawableId("fa_xmark"), TEXTO_SUAVE);
        if (x != null) {
            x.setBounds(0, 0, dp(20), dp(20));
            x.setVisible(campo.length() > 0, false);
        }
        Drawable izquierda = campo.getCompoundDrawables()[0];
        campo.setCompoundDrawables(izquierda, null, x, null);
        campo.setCompoundDrawablePadding(dp(6));
        campo.setPadding(dp(12), dp(10), dp(12), dp(10));
        campo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (x != null) x.setVisible(s.length() > 0, false);
            }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });
        campo.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent evento) {
                if (x == null) return false;
                int accion = evento.getActionMasked();
                if (accion == MotionEvent.ACTION_DOWN) {
                    x.setColorFilter(ACENTO, PorterDuff.Mode.SRC_IN);
                    x.invalidateSelf();
                } else if (accion == MotionEvent.ACTION_UP
                        || accion == MotionEvent.ACTION_CANCEL) {
                    x.setColorFilter(TEXTO_SUAVE, PorterDuff.Mode.SRC_IN);
                    x.invalidateSelf();
                    if (accion == MotionEvent.ACTION_UP && x.isVisible()) {
                        int limite = campo.getWidth() - campo.getPaddingRight()
                                - x.getBounds().width() - dp(6);
                        if (evento.getX() >= limite) {
                            campo.setText("");
                            campo.requestFocus();
                            return true;
                        }
                    }
                }
                return false;
            }
        });
    }

    /**
     * El botón de limpiar (X) solo se dibuja cuando el campo tiene texto. En
     * listas largas evita que cada fila parezca tener un botón de eliminar.
     */
    private void limpiarSoloConTexto(final EditText campo) {
        final Drawable derecha = campo.getCompoundDrawables()[2];
        if (derecha == null) return;
        final Drawable izquierda = campo.getCompoundDrawables()[0];
        final int separacion = campo.getCompoundDrawablePadding();
        final int padIzq = campo.getPaddingLeft();
        final int padArr = campo.getPaddingTop();
        final int padDer = campo.getPaddingRight();
        final int padAba = campo.getPaddingBottom();
        final Runnable refrescar = new Runnable() {
            @Override public void run() {
                boolean hayTexto = campo.getText().length() > 0;
                campo.setCompoundDrawables(izquierda, null, hayTexto ? derecha : null, null);
                campo.setCompoundDrawablePadding(separacion);
                campo.setPadding(padIzq, padArr, hayTexto ? padDer : dp(12), padAba);
            }
        };
        campo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                refrescar.run();
            }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });
        refrescar.run();
    }

    private EditText campo(String hint, int maxLongitud, String digitos, String valor) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(TEXTO_SUAVE);
        e.setSingleLine(true);
        e.setTextSize(16);
        e.setTextColor(TEXTO);
        e.setBackground(tarjeta(BARRA, BORDE, 6, 1));
        e.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (digitos != null) {
            e.setKeyListener(DigitsKeyListener.getInstance(digitos));
        }
        if (maxLongitud > 0) {
            e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(maxLongitud)});
        }
        if (valor != null) e.setText(valor);
        ponerX(e);
        return e;
    }

    private EditText campoConIcono(String hint, String valor, int icono) {
        EditText e = campo(hint, 0, null, valor);
        Drawable izquierda = iconoBlanco(icono);
        if (izquierda != null) izquierda.setBounds(0, 0, dp(16), dp(16));
        Drawable derecha = e.getCompoundDrawables()[2];
        e.setCompoundDrawables(izquierda, null, derecha, null);
        e.setCompoundDrawablePadding(dp(8));
        return e;
    }

    /** Campo transparente que vive dentro de la lupa flotante de las listas. */
    private EditText campoBusquedaFlotante(String hint, String valor) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(TEXTO_SUAVE);
        e.setTextColor(TEXTO);
        e.setTextSize(15);
        e.setSingleLine(true);
        e.setBackgroundColor(Color.TRANSPARENT);
        e.setPadding(dp(16), 0, dp(4), 0);
        e.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        if (valor != null) e.setText(valor);
        return e;
    }

    /**
     * Coloca la lista dentro de un marco con la lupa flotante de la búsqueda,
     * con la misma lógica de Acreditación rápida: al tocarla se despliega el
     * campo hacia la izquierda, la x lo vacía y lo cierra, y se puede arrastrar
     * hacia arriba para no tapar la fila que se está mirando.
     */
    private FrameLayout listaConLupa(final View lista, final EditText campo,
                                     final Runnable alVaciar) {
        final FrameLayout marco = new FrameLayout(this);
        marco.addView(lista, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final LinearLayout barra = new LinearLayout(this);
        barra.setOrientation(LinearLayout.HORIZONTAL);
        barra.setGravity(Gravity.CENTER_VERTICAL);
        barra.setBackground(tarjeta(PANEL, ACENTO, 26, 1));
        if (Build.VERSION.SDK_INT >= 21) barra.setElevation(dp(10));

        campo.setVisibility(View.GONE);
        barra.addView(campo, new LinearLayout.LayoutParams(0, dp(46), 1f));

        final ImageButton lupa = new ImageButton(this);
        lupa.setImageDrawable(iconoColor(drawableId("fa_magnifying_glass"), ACENTO));
        lupa.setBackgroundColor(Color.TRANSPARENT);
        lupa.setPadding(dp(14), dp(14), dp(14), dp(14));
        lupa.setContentDescription("Buscar en la lista");
        barra.addView(lupa, new LinearLayout.LayoutParams(dp(52), dp(52)));

        // La lupa queda siempre arriba, para que no la tape el teclado ni el
        // contenido al desplazarse.
        final FrameLayout.LayoutParams lpBarra = new FrameLayout.LayoutParams(
                dp(52), dp(52), Gravity.TOP | Gravity.END);
        lpBarra.setMargins(0, dp(10), dp(14), 0);
        marco.addView(barra, lpBarra);

        final boolean[] abierto = {false};
        final boolean[] enfocarAlAbrir = {true};
        final Runnable alternar = new Runnable() {
            @Override public void run() {
                if (!abierto[0]) {
                    abierto[0] = true;
                    int ancho = Math.max(dp(220), marco.getWidth() - dp(28));
                    campo.setVisibility(View.VISIBLE);
                    animarAncho(barra, dp(52), ancho);
                    lupa.setImageDrawable(iconoColor(drawableId("fa_xmark"), ACENTO));
                    if (enfocarAlAbrir[0]) enfocarCampo(campo);
                } else {
                    abierto[0] = false;
                    if (alVaciar != null && campo.length() > 0) alVaciar.run();
                    campo.setText("");
                    campo.setVisibility(View.GONE);
                    ocultarTeclado();
                    animarAncho(barra, barra.getWidth(), dp(52));
                    lupa.setImageDrawable(iconoColor(
                            drawableId("fa_magnifying_glass"), ACENTO));
                }
            }
        };

        // Un toque corto abre o cierra el buscador; al arrastrar la lupa solo se
        // cambia su margen superior (la lista de debajo no se desplaza).
        final int umbral = android.view.ViewConfiguration.get(this).getScaledTouchSlop();
        final float[] inicioY = new float[1];
        final int[] inicioMargen = new int[1];
        final boolean[] arrastrando = {false};
        lupa.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View vista, MotionEvent evento) {
                FrameLayout.LayoutParams lp =
                        (FrameLayout.LayoutParams) barra.getLayoutParams();
                if (lp == null) return false;
                switch (evento.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        if (marco.getParent() instanceof ViewGroup) {
                            ((ViewGroup) marco.getParent())
                                    .requestDisallowInterceptTouchEvent(true);
                        }
                        inicioY[0] = evento.getRawY();
                        inicioMargen[0] = lp.topMargin;
                        arrastrando[0] = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float avance = evento.getRawY() - inicioY[0];
                        if (!arrastrando[0] && Math.abs(avance) > umbral) {
                            arrastrando[0] = true;
                        }
                        if (arrastrando[0]) {
                            int maximo = Math.max(0,
                                    marco.getHeight() - barra.getHeight() - dp(10));
                            int nuevo = inicioMargen[0] + (int) avance;
                            lp.topMargin = Math.max(0, Math.min(maximo, nuevo));
                            barra.setLayoutParams(lp);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (!arrastrando[0]) alternar.run();
                        return true;
                }
                return false;
            }
        });

        // Si la búsqueda venía de la otra pestaña, la barra se abre mostrándola
        // (sin teclado), para que el filtro activo nunca quede oculto.
        if (campo.length() > 0) {
            marco.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
                @Override public void onLayoutChange(View v, int izquierda, int arriba,
                                                     int derecha, int abajo,
                                                     int izqAntes, int arribaAntes,
                                                     int derAntes, int abajoAntes) {
                    if (marco.getWidth() <= 0) return;
                    marco.removeOnLayoutChangeListener(this);
                    enfocarAlAbrir[0] = false;
                    alternar.run();
                    enfocarAlAbrir[0] = true;
                }
            });
        }
        return marco;
    }

    /**
     * Spinner con el mismo tema oscuro que el resto de tarjetas y el chevron
     * a la derecha, para que se vea que es un desplegable. El fondo propio
     * sustituye al del sistema, que es el que dibuja la flecha por defecto.
     */
    /**
     * Adaptador con el tema de la app para los desplegables. Se crea uno nuevo
     * cada vez que cambian las opciones: en Android reciente la lista interna de
     * un ArrayAdapter hecho con un arreglo es de tamaño fijo y clear()/add()
     * lanzan UnsupportedOperationException.
     */
    private ArrayAdapter<String> adaptadorFiltro(String[] opciones) {
        ArrayAdapter<String> adaptador = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, opciones) {
            @Override public View getView(int pos, View convertible, ViewGroup padre) {
                TextView t = (TextView) super.getView(pos, convertible, padre);
                t.setTextColor(TEXTO);
                t.setTextSize(14);
                t.setPadding(dp(12), dp(8), dp(12), dp(8));
                Drawable flecha = iconoColor(drawableId("fa_chevron_down"), TEXTO_SUAVE);
                if (flecha != null) {
                    flecha.setBounds(0, 0, dp(12), dp(12));
                    t.setCompoundDrawables(null, null, flecha, null);
                    t.setCompoundDrawablePadding(dp(6));
                }
                return t;
            }
            @Override public View getDropDownView(int pos, View convertible, ViewGroup padre) {
                TextView t = (TextView) super.getDropDownView(pos, convertible, padre);
                t.setTextColor(TEXTO);
                t.setTextSize(14);
                t.setBackgroundColor(PANEL);
                t.setPadding(dp(12), dp(10), dp(12), dp(10));
                return t;
            }
        };
        adaptador.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        return adaptador;
    }

    private Spinner spinnerFiltro(String[] opciones, int seleccion) {
        Spinner s = new Spinner(this);
        s.setAdapter(adaptadorFiltro(opciones));
        s.setBackground(tarjeta(BARRA, BORDE, 6, 1));
        s.setPopupBackgroundDrawable(tarjeta(PANEL, BORDE, 8, 1));
        s.setSelection(seleccion, false);
        return s;
    }

    private String tamCuentaSeleccion(int pos) {
        if (pos == 1) return "14";
        if (pos == 2) return "16";
        if (pos == 3) return "sin";
        return null;
    }

    /** Clave del filtro por acreditación: con, sin o ninguna (todos). */
    private String acreditacionSeleccion(int pos) {
        if (pos == 1) return "con";
        if (pos == 2) return "sin";
        return null;
    }

    /** Clave de orden de trabajadores según la columna pulsada y la dirección. */
    private String ordenTrabajadores() {
        if (columnaOrdenTrabajadores == 1) return ascTrabajadores ? "ci" : "ci_desc";
        if (columnaOrdenTrabajadores == 2) return ascTrabajadores ? "cuenta" : "cuenta_desc";
        return ascTrabajadores ? "apellido" : "apellido_desc";
    }

    private String rangoImporteSeleccion(int pos) {
        switch (pos) {
            case 1: return "hasta1000";
            case 2: return "1000a3000";
            case 3: return "mas3000";
            default: return null;
        }
    }

    /** Clave de orden de acreditaciones según la columna pulsada y la dirección. */
    private String ordenAcreditaciones() {
        if (columnaOrdenAcreditaciones == 1) return ascAcreditaciones ? "ci" : "ci_desc";
        if (columnaOrdenAcreditaciones == 2) return ascAcreditaciones ? "cuenta" : "cuenta_desc";
        if (columnaOrdenAcreditaciones == 3) return ascAcreditaciones ? "importe_asc" : "importe_desc";
        return ascAcreditaciones ? "trabajador" : "trabajador_desc";
    }

    private LinearLayout columna() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackground(tarjeta(PANEL, BORDE, 12, 1));
        l.setPadding(dp(16), dp(14), dp(16), dp(16));
        return l;
    }

    private boolean ciValido(String ci) {
        return Validaciones.ciValido(ci);
    }

    private LinearLayout fila(View... vistas) {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.HORIZONTAL);
        for (View v : vistas) {
            LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0,
                    v instanceof Button ? dp(48) : ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            p.setMargins(dp(2), 0, dp(2), 0);
            l.addView(v, p);
        }
        return l;
    }

    /** Añade separación vertical entre bloques de la misma pantalla. */
    private View conMargen(View vista, int topDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(topDp);
        vista.setLayoutParams(lp);
        return vista;
    }

    /** Fila de botones con una etiqueta legible encima de cada uno (clave en vertical). */
    private LinearLayout filaConEtiquetas(String[] etiquetas, View... vistas) {
        LinearLayout fila = new LinearLayout(this);
        fila.setOrientation(LinearLayout.HORIZONTAL);
        fila.setGravity(Gravity.CENTER_HORIZONTAL);
        for (int i = 0; i < vistas.length; i++) {
            LinearLayout celda = new LinearLayout(this);
            celda.setOrientation(LinearLayout.VERTICAL);
            TextView titulo = etiqueta(i < etiquetas.length ? etiquetas[i] : "", 10, true);
            titulo.setTextColor(TEXTO_SUAVE);
            titulo.setGravity(Gravity.CENTER);
            titulo.setSingleLine(true);
            celda.addView(titulo, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            boolean esBoton = vistas[i] instanceof Button || vistas[i] instanceof ImageButton;
            LinearLayout.LayoutParams pb = new LinearLayout.LayoutParams(
                    esBoton ? dp(72) : ViewGroup.LayoutParams.MATCH_PARENT,
                    esBoton ? dp(64) : ViewGroup.LayoutParams.WRAP_CONTENT);
            pb.gravity = Gravity.CENTER_HORIZONTAL;
            celda.addView(vistas[i], pb);
            LinearLayout.LayoutParams pc = esBoton
                    ? new LinearLayout.LayoutParams(dp(76), ViewGroup.LayoutParams.WRAP_CONTENT)
                    : new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            pc.setMargins(dp(1), 0, dp(1), 0);
            fila.addView(celda, pc);
        }
        return fila;
    }

    /** Deja los botones exactamente iguales en ancho, color, alto y padding. */
    private void igualarBotones(Button... botones) {
        for (Button b : botones) {
            b.setBackground(tarjeta(colorBoton(b.getText().toString()), 0, 8, 0));
            b.setTextColor(Color.WHITE);
            b.setMinHeight(dp(48));
            b.setSingleLine(true);
            // El ancho mínimo por defecto del Button impedía que fila() los igualara.
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setPadding(dp(12), dp(12), dp(12), dp(12));
            ViewGroup.LayoutParams lp = b.getLayoutParams();
            if (lp instanceof LinearLayout.LayoutParams) {
                ((LinearLayout.LayoutParams) lp).width = 0;
                ((LinearLayout.LayoutParams) lp).weight = 1f;
            }
        }
    }

    private void actualizarBotonSeleccion(Button boton, View acciones, boolean activo) {
        String texto = activo ? "Cancelar" : "Seleccionar";
        boton.setText(texto);
        boton.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(iconoPara(texto)), null, null, null);
        acciones.setVisibility(activo ? View.VISIBLE : View.GONE);
    }

    private void alternarSeleccionTrabajador(long id) {
        if (!seleccionTrabajadores.remove(id)) seleccionTrabajadores.add(id);
    }

    private void alternarSeleccionAcreditacion(long id) {
        if (!seleccionAcreditaciones.remove(id)) seleccionAcreditaciones.add(id);
    }

    /** Nombre legible cuando el registro duplicado no tiene ficha de trabajador. */
    private String nombreSeguro(String nombre) {
        return nombre == null || nombre.trim().isEmpty()
                ? "otro trabajador registrado" : nombre.trim();
    }

    /** Modal de duplicados: tarjeta propia, sin AlertDialog nativo. */
    private void avisoModal(String titulo, CharSequence mensaje) {
        avisoModal("AVISO DE DUPLICADO", titulo, mensaje);
    }

    /** Modal propio de aviso, con etiqueta configurable. */
    private void avisoModal(String etiquetaAviso, String titulo, CharSequence mensaje) {
        avisoModal(etiquetaAviso, titulo, mensaje, BS_DANGER, "fa_xmark");
    }

    private void avisoModal(String etiquetaAviso, String titulo, CharSequence mensaje,
                            int color, String nombreIcono) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, color, 16, 2));
        caja.setPadding(dp(20), dp(18), dp(20), dp(16));

        View franja = new View(this);
        franja.setBackgroundColor(color);
        caja.addView(franja, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        LinearLayout encabezado = new LinearLayout(this);
        encabezado.setOrientation(LinearLayout.HORIZONTAL);
        encabezado.setGravity(Gravity.CENTER_VERTICAL);
        encabezado.setPadding(0, dp(12), 0, 0);

        ImageView icono = new ImageView(this);
        icono.setImageDrawable(iconoBlanco(drawableId(nombreIcono)));
        icono.setBackground(circulo(color));
        icono.setPadding(dp(9), dp(9), dp(9), dp(9));
        encabezado.addView(icono, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.setPadding(dp(12), 0, 0, 0);
        TextView etiqueta = new TextView(this);
        etiqueta.setText(etiquetaAviso);
        etiqueta.setTextSize(11);
        etiqueta.setTypeface(null, android.graphics.Typeface.BOLD);
        etiqueta.setTextColor(color == BS_DANGER || color == PELIGRO ? AMARILLO_AVISO : color);
        textos.addView(etiqueta);
        TextView tituloVista = new TextView(this);
        tituloVista.setText(titulo);
        tituloVista.setTextSize(19);
        tituloVista.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloVista.setTextColor(TEXTO);
        textos.addView(tituloVista);
        encabezado.addView(textos, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        caja.addView(encabezado);

        TextView mensajeVista = new TextView(this);
        mensajeVista.setText(mensaje);
        mensajeVista.setTextSize(15);
        mensajeVista.setTextColor(TEXTO_SUAVE);
        mensajeVista.setPadding(0, dp(14), 0, dp(18));
        caja.addView(mensajeVista);

        Button entendido = boton("Entendido", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        entendido.setBackground(tarjeta(color, 0, 8, 0));
        caja.addView(entendido, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        mostrarModal(dialog, caja, 400);
    }

    /** Confirmación de guardado: nombre del archivo y ruta exacta de exportación. */
    private void modalGuardado(final String nombre, final String ruta, final Uri documento) {
        modalGuardado(nombre, ruta, documento, null, null);
    }

    /** Confirmación de guardado con el código CRC que acompaña a un DBF. */
    private void modalGuardado(final String nombre, final String ruta, final Uri documento,
                               final String crcNombre, final String crcCodigo) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        String detalle = crcCodigo != null
                ? "¿Desea abrir el archivo ahora? El archivo y su código CRC quedaron guardados en el teléfono."
                : "¿Desea abrir el archivo ahora? El archivo quedó guardado en el teléfono.";
        LinearLayout caja = cajaOpciones("EXPORTACIÓN COMPLETADA", "Archivo guardado",
                detalle, BS_SUCCESS, "fa_check");

        TextView etiquetaArchivo = new TextView(this);
        etiquetaArchivo.setText("Archivo:");
        etiquetaArchivo.setTextSize(12);
        etiquetaArchivo.setTypeface(null, android.graphics.Typeface.BOLD);
        etiquetaArchivo.setTextColor(ACENTO);
        etiquetaArchivo.setPadding(0, dp(12), 0, dp(2));
        caja.addView(etiquetaArchivo);

        TextView valorArchivo = new TextView(this);
        valorArchivo.setText(nombre);
        valorArchivo.setTextSize(16);
        valorArchivo.setTextColor(TEXTO);
        caja.addView(valorArchivo);

        TextView etiquetaRuta = new TextView(this);
        etiquetaRuta.setText("Exportado a:");
        etiquetaRuta.setTextSize(12);
        etiquetaRuta.setTypeface(null, android.graphics.Typeface.BOLD);
        etiquetaRuta.setTextColor(ACENTO);
        etiquetaRuta.setPadding(0, dp(12), 0, dp(2));
        caja.addView(etiquetaRuta);

        TextView valorRuta = new TextView(this);
        valorRuta.setText(ruta);
        valorRuta.setTextSize(14);
        valorRuta.setTextColor(TEXTO);
        caja.addView(valorRuta);

        if (crcCodigo != null) {
            TextView etiquetaCrc = new TextView(this);
            etiquetaCrc.setText("Código CRC:");
            etiquetaCrc.setTextSize(12);
            etiquetaCrc.setTypeface(null, Typeface.BOLD);
            etiquetaCrc.setTextColor(ACENTO);
            etiquetaCrc.setPadding(0, dp(12), 0, dp(2));
            caja.addView(etiquetaCrc);

            TextView valorCrc = new TextView(this);
            valorCrc.setText(crcCodigo);
            valorCrc.setTextSize(20);
            valorCrc.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            valorCrc.setTextColor(0xFF7DD3FC);
            valorCrc.setLetterSpacing(0.08f);
            valorCrc.setTextIsSelectable(true);
            caja.addView(valorCrc);

            if (crcNombre != null && !crcNombre.isEmpty()) {
                TextView valorCrcNombre = new TextView(this);
                valorCrcNombre.setText("Archivo CRC: " + crcNombre);
                valorCrcNombre.setTextSize(12);
                valorCrcNombre.setTextColor(TEXTO_SUAVE);
                valorCrcNombre.setPadding(0, dp(2), 0, 0);
                caja.addView(valorCrcNombre);
            }
        }

        LinearLayout botones = botonesOpciones();
                botones.addView(botonOpcion("Abrir archivo", drawableId("fa_archive"), ACENTO_INVERSO,
                new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                        mostrarExportar();
                        if (documento != null && documento != Uri.EMPTY) abrirDocumento(documento);
                        else abrirArchivo(new File(ruta, nombre));
                    }
                }));
        botones.addView(botonOpcion("Entendido", drawableId("fa_check"), BS_SUCCESS,
                new Runnable() {
                    @Override
                    public void run() {
                        dialog.dismiss();
                        mostrarExportar();
                    }
                }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    /** Modal de salida totalmente personalizado (sin botones nativos). */
    private void confirmarSalida() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, ACENTO, 16, 2));
        caja.setPadding(dp(20), dp(20), dp(20), dp(16));

        LinearLayout encabezado = new LinearLayout(this);
        encabezado.setOrientation(LinearLayout.HORIZONTAL);
        encabezado.setGravity(Gravity.CENTER_VERTICAL);
        ImageView icono = new ImageView(this);
        icono.setImageResource(drawableId("fa_exit"));
        icono.setColorFilter(ACENTO);
        encabezado.addView(icono, new LinearLayout.LayoutParams(dp(34), dp(34)));
        TextView titulo = new TextView(this);
        titulo.setText("  Cerrar aplicación");
        titulo.setTextSize(20);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setTextColor(TEXTO);
        encabezado.addView(titulo, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        caja.addView(encabezado);

        TextView mensaje = new TextView(this);
        mensaje.setText("¿Desea cerrar Visiones BancoAcred?");
        mensaje.setTextSize(15);
        mensaje.setTextColor(TEXTO_SUAVE);
        mensaje.setPadding(0, dp(14), 0, dp(18));
        caja.addView(mensaje);

        Button salir = boton("Salir", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                AppInfo.salir(MainActivity.this);
            }
        });
        salir.setBackground(tarjeta(PELIGRO, 0, 8, 0));
        Button cancelar = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        caja.addView(fila(salir, cancelar));

        mostrarModal(dialog, caja, 380);
    }

    private void confirmarEliminar(String titulo, CharSequence mensaje, final Runnable accion) {
        confirmarEliminar(titulo, mensaje, "Eliminar", accion);
    }

    /** Modal de sí/no con el lenguaje visual de la app (no destructivo). */
    private void preguntar(String etiqueta, String titulo, CharSequence mensaje,
                           String textoSi, final Runnable alSi) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, ACENTO, 16, 2));
        caja.setPadding(dp(20), dp(20), dp(20), dp(16));

        View franja = new View(this);
        franja.setBackgroundColor(ACENTO);
        caja.addView(franja, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        TextView etiquetaVista = new TextView(this);
        etiquetaVista.setText(etiqueta);
        etiquetaVista.setTextSize(11);
        etiquetaVista.setTypeface(null, android.graphics.Typeface.BOLD);
        etiquetaVista.setTextColor(ACENTO);
        etiquetaVista.setPadding(0, dp(12), 0, 0);
        caja.addView(etiquetaVista);

        TextView tituloVista = new TextView(this);
        tituloVista.setText(titulo);
        tituloVista.setTextSize(19);
        tituloVista.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloVista.setTextColor(TEXTO);
        caja.addView(tituloVista);

        TextView mensajeVista = new TextView(this);
        mensajeVista.setText(mensaje);
        mensajeVista.setTextSize(15);
        mensajeVista.setTextColor(TEXTO_SUAVE);
        mensajeVista.setPadding(0, dp(14), 0, dp(18));
        caja.addView(mensajeVista);

        Button si = boton(textoSi, new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                alSi.run();
            }
        });
        Button no = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        caja.addView(fila(si, no));

        mostrarModal(dialog, caja, 400);
    }

    /**
     * Compone un texto con tramos alternos: los impares (1, 3, 5...) salen en negrita.
     * Se usa para resaltar los nombres de los trabajadores dentro de los modales.
     */
    private CharSequence conNegrita(Object... tramos) {
        SpannableStringBuilder texto = new SpannableStringBuilder();
        for (int i = 0; i < tramos.length; i++) {
            int inicio = texto.length();
            texto.append(String.valueOf(tramos[i]));
            if (i % 2 == 1) {
                texto.setSpan(new StyleSpan(android.graphics.Typeface.BOLD), inicio,
                        texto.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return texto;
    }

    /**
     * Aviso al acreditar a un trabajador cuya ficha no tiene cuenta bancaria:
     * ofrece ir a su edición para escribir el número de cuenta.
     */
    private void confirmarCuentaPendiente(final Trabajador t) {
        preguntar("CUENTA BANCARIA PENDIENTE", "Trabajador sin cuenta asociada",
                conNegrita("El trabajador ", t.nombreCompleto(),
                        " no tiene cuenta asignada en la base de datos de trabajadores. "
                                + "¿Desea editar para implementar la entrada del número de la "
                                + "cuenta?"),
                "SÍ, editar", new Runnable() {
                    @Override public void run() {
                        pantalla = 0;
                        campoBusqueda = null;
                        actualizarNav();
                        editarTrabajador(t);
                    }
                });
    }

    /**
     * Aviso al acreditar trabajadores sin cuenta: si falta uno, se nombra a ese; si
     * faltan varios, se enumeran todos en una lista con desplazamiento y con cada
     * nombre en negrita.
     */
    private void confirmarCuentasPendientes(final List<Trabajador> pendientes) {
        if (pendientes.size() == 1) {
            confirmarCuentaPendiente(pendientes.get(0));
            return;
        }
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, ACENTO, 16, 2));
        caja.setPadding(dp(20), dp(20), dp(20), dp(16));

        View franja = new View(this);
        franja.setBackgroundColor(ACENTO);
        caja.addView(franja, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        TextView etiquetaVista = new TextView(this);
        etiquetaVista.setText("CUENTA BANCARIA PENDIENTE");
        etiquetaVista.setTextSize(11);
        etiquetaVista.setTypeface(null, android.graphics.Typeface.BOLD);
        etiquetaVista.setTextColor(ACENTO);
        etiquetaVista.setPadding(0, dp(12), 0, 0);
        caja.addView(etiquetaVista);

        TextView tituloVista = new TextView(this);
        tituloVista.setText("Trabajador sin cuenta asociada");
        tituloVista.setTextSize(19);
        tituloVista.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloVista.setTextColor(TEXTO);
        caja.addView(tituloVista);

        TextView mensajeVista = new TextView(this);
        mensajeVista.setText(conNegrita("Estos ", String.valueOf(pendientes.size()),
                " trabajadores tienen importe y no tienen cuenta asignada en la base de "
                        + "datos de trabajadores. Complete la cuenta de cada uno antes de "
                        + "guardar la acreditación:"));
        mensajeVista.setTextSize(15);
        mensajeVista.setTextColor(TEXTO_SUAVE);
        mensajeVista.setPadding(0, dp(14), 0, dp(8));
        caja.addView(mensajeVista);

        LinearLayout columna = new LinearLayout(this);
        columna.setOrientation(LinearLayout.VERTICAL);
        for (Trabajador p : pendientes) {
            TextView nombre = new TextView(this);
            nombre.setText("•  " + p.nombreCompleto());
            nombre.setTextSize(15);
            nombre.setTypeface(null, android.graphics.Typeface.BOLD);
            nombre.setTextColor(TEXTO);
            nombre.setPadding(0, dp(5), 0, dp(5));
            columna.addView(nombre);
        }

        ScrollView lista = new ScrollView(this);
        lista.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        lista.setPadding(dp(10), dp(6), dp(10), dp(6));
        lista.addView(columna, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        // Con pocos nombres la lista se ajusta; con muchos se detiene y se desplaza.
        caja.addView(lista, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                Math.min(dp(220), dp(20) + dp(30) * pendientes.size())));

        Button si = boton("SÍ, editarlos", new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                pantalla = 0;
                campoBusqueda = null;
                filtroCuentaTrabajadores = 3;   // solo los que no tienen cuenta
                actualizarNav();
                mostrarTrabajadores();
            }
        });
        Button no = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        LinearLayout botones = fila(si, no);
        LinearLayout.LayoutParams lpBotones = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBotones.topMargin = dp(14);
        caja.addView(botones, lpBotones);

        mostrarModal(dialog, caja, 420);
    }

    /**
     * No se permite exportar mientras haya trabajadores acreditados sin cuenta
     * bancaria: sin ese dato la acreditación salarial no es efectiva. Usa el mismo
     * aviso que al acreditar, con la lista de todos los que faltan.
     */
    private boolean exportacionAcreditacionesPermitida() {
        List<Trabajador> pendientes = db.listaTrabajadores("", "sin", "con", null);
        if (pendientes.isEmpty()) return true;
        confirmarCuentasPendientes(pendientes);
        return false;
    }

    /** Modal de borrado con tarjeta propia, mismo lenguaje visual que el de salida. */
    private void confirmarEliminar(String titulo, CharSequence mensaje, String etiquetaConfirmar,
                                   final Runnable accion) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.VERTICAL);
        caja.setBackground(tarjeta(PANEL, PELIGRO, 16, 2));
        caja.setPadding(dp(20), dp(20), dp(20), dp(16));

        View franja = new View(this);
        franja.setBackgroundColor(PELIGRO);
        caja.addView(franja, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(4)));

        LinearLayout encabezado = new LinearLayout(this);
        encabezado.setOrientation(LinearLayout.HORIZONTAL);
        encabezado.setGravity(Gravity.CENTER_VERTICAL);
        encabezado.setPadding(0, dp(12), 0, 0);

        ImageView icono = new ImageView(this);
        icono.setImageDrawable(iconoBlanco(drawableId("fa_trash")));
        icono.setBackground(circulo(PELIGRO));
        icono.setPadding(dp(9), dp(9), dp(9), dp(9));
        encabezado.addView(icono, new LinearLayout.LayoutParams(dp(44), dp(44)));

        LinearLayout textos = new LinearLayout(this);
        textos.setOrientation(LinearLayout.VERTICAL);
        textos.setPadding(dp(12), 0, 0, 0);
        TextView etiqueta = new TextView(this);
        etiqueta.setText("CONFIRMAR ELIMINACIÓN");
        etiqueta.setTextSize(11);
        etiqueta.setTypeface(null, android.graphics.Typeface.BOLD);
        etiqueta.setTextColor(AMARILLO_AVISO);
        textos.addView(etiqueta);
        TextView tituloVista = new TextView(this);
        tituloVista.setText(titulo);
        tituloVista.setTextSize(19);
        tituloVista.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloVista.setTextColor(TEXTO);
        textos.addView(tituloVista);
        encabezado.addView(textos, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        caja.addView(encabezado);

        TextView mensajeVista = new TextView(this);
        mensajeVista.setText(mensaje);
        mensajeVista.setTextSize(15);
        mensajeVista.setTextColor(TEXTO_SUAVE);
        mensajeVista.setPadding(0, dp(14), 0, dp(18));
        caja.addView(mensajeVista);

        Button eliminar = boton(etiquetaConfirmar, new View.OnClickListener() {
            @Override public void onClick(View v) {
                dialog.dismiss();
                accion.run();
            }
        });
        eliminar.setBackground(tarjeta(PELIGRO, 0, 8, 0));
        Button cancelar = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View v) { dialog.dismiss(); }
        });
        caja.addView(fila(eliminar, cancelar));

        mostrarModal(dialog, caja, 400);
    }

    /** Confirmación de borrado de trabajador, avisando si tiene acreditaciones ligadas. */
    private void confirmarEliminarTrabajador(final Trabajador t) {
        final List<Acreditacion> vinculadas = db.acreditacionesDeTrabajador(t.id, t.ci);
        CharSequence mensaje;
        String etiqueta = "Eliminar";

        if (vinculadas.isEmpty()) {
            mensaje = conNegrita("¿Está seguro de que desea eliminar a: ", t.nombreCompleto(),
                    "? Esta acción no se puede deshacer.");
        } else {
            etiqueta = "SÍ, eliminar";
            mensaje = conNegrita("¿Está seguro de que desea eliminar a: ", t.nombreCompleto(),
                    "? El trabajador existe en las acreditaciones con Importe a Acreditar. "
                            + "Si selecciona SÍ, eliminar, también se eliminará su acreditación correspondiente.");
        }

        confirmarEliminar("Eliminar trabajador", mensaje, etiqueta, new Runnable() {
            @Override public void run() {
                if (!vinculadas.isEmpty()) {
                    db.eliminarAcreditacionesDeTrabajador(t.id, t.ci);
                }
                db.eliminarTrabajador(t.id);
                aviso(vinculadas.isEmpty() ? "Trabajador eliminado"
                        : "Trabajador y acreditación eliminados");
                mostrarTrabajadores();
            }
        });
    }

    /** Confirmación de borrado de una acreditación, nombrando al trabajador. */
    private void confirmarEliminarAcreditacion(final Acreditacion a) {
        Trabajador worker = a.trabajadorId > 0 ? db.trabajadorPorId(a.trabajadorId) : null;
        String nombre = worker == null ? "CI " + a.ci : worker.nombreCompleto();
        confirmarEliminar("Eliminar fila",
                conNegrita("¿Está seguro de que desea eliminar la acreditación de: ", nombre,
                        "? Esta acción no se puede deshacer."),
                new Runnable() {
                    @Override public void run() {
                        db.eliminarAcreditacion(a.id);
                        aviso("Fila eliminada");
                        mostrarAcreditaciones();
                    }
                });
    }

    private GradientDrawable circulo(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setShape(GradientDrawable.OVAL);
        d.setColor(color);
        return d;
    }

    /** Aviso propio: tarjeta Bootstrap local (estilo HTML/CSS), nunca el toast nativo. */
    private void aviso(String mensaje) {
        String m = mensaje.toLowerCase(Locale.getDefault());
        int color = BS_PRIMARY;
        int icono = drawableId("fa_check");
        String etiqueta = "INFORMACIÓN";

        if (m.contains("error") || m.contains("no hay") || m.contains("seleccione")
                || m.contains("no está") || m.contains("no disponible")
                || m.contains("no se pudo")) {
            color = BS_DANGER;
            icono = drawableId("fa_xmark");
            etiqueta = "ERROR";
        } else if (m.contains("guardado") || m.contains("generado") || m.contains("eliminado")) {
            color = BS_SUCCESS;
            icono = drawableId("fa_check");
            etiqueta = "ÉXITO";
        } else if (m.contains("zip") || m.contains("compartir")) {
            color = BS_INFO;
            icono = drawableId("fa_archive");
            etiqueta = "ARCHIVO";
        }

        final int colorFinal = color;
        final int anchoMax = Math.min(dp(460),
                getResources().getDisplayMetrics().widthPixels - dp(24));

        // ---------- Contenedor principal (tarjeta) ----------
        final LinearLayout caja = new LinearLayout(this);
        caja.setOrientation(LinearLayout.HORIZONTAL);
        caja.setGravity(Gravity.CENTER_VERTICAL);
        // Fondo degradado + borde izquierdo de color (equivale a border-left + gradiente).
        caja.setBackground(tarjetaEstilo(colorFinal, 14, 4));
        caja.setPadding(dp(14), dp(14), dp(44), dp(14)); // hueco derecho para la X
        caja.setClipToOutline(false);

        // ---------- Icono circular con halo ----------
        FrameLayout iconoWrap = new FrameLayout(this);
        ImageView halo = new ImageView(this);
        halo.setBackground(circuloConHalo(colorFinal));
        iconoWrap.addView(halo, new FrameLayout.LayoutParams(dp(42), dp(42), Gravity.CENTER));

        ImageView ico = new ImageView(this);
        ico.setImageDrawable(iconoBlanco(icono));
        ico.setBackground(circulo(colorFinal));
        ico.setPadding(dp(9), dp(9), dp(9), dp(9));
        FrameLayout.LayoutParams icoLp = new FrameLayout.LayoutParams(
                dp(42), dp(42), Gravity.CENTER);
        iconoWrap.addView(ico, icoLp);

        caja.addView(iconoWrap, new LinearLayout.LayoutParams(dp(42), dp(42)));

        // ---------- Bloque de texto ----------
        LinearLayout texto = new LinearLayout(this);
        texto.setOrientation(LinearLayout.VERTICAL);
        texto.setPadding(dp(12), 0, 0, 0);

        TextView titulo = new TextView(this);
        titulo.setText(etiqueta);
        titulo.setTextSize(11);
        titulo.setTypeface(null, android.graphics.Typeface.BOLD);
        titulo.setLetterSpacing(0.06f);
        titulo.setTextColor(colorFinal == BS_DANGER ? AMARILLO_AVISO : colorFinal);

        TextView detalle = new TextView(this);
        detalle.setText(mensaje);
        detalle.setTextSize(14);
        detalle.setTextColor(TEXTO);
        detalle.setLineSpacing(dp(1), 1.1f);
        detalle.setMaxLines(4);
        detalle.setEllipsize(android.text.TextUtils.TruncateAt.END);

        texto.addView(titulo);
        texto.addView(detalle);
        caja.addView(texto, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        // ---------- Botón X a la derecha ----------
        final TextView btnCerrar = new TextView(this);
        btnCerrar.setText("✕");
        btnCerrar.setTextSize(13);
        btnCerrar.setTextColor(0xFFB6BCC6);
        btnCerrar.setGravity(Gravity.CENTER);
        btnCerrar.setBackground(botonCerrar(colorFinal));
        btnCerrar.setClickable(true);
        btnCerrar.setFocusable(true);
        btnCerrar.setContentDescription("Cerrar aviso");

        FrameLayout.LayoutParams xLp = new FrameLayout.LayoutParams(dp(28), dp(28));
        xLp.gravity = Gravity.TOP | Gravity.END;
        xLp.topMargin = dp(10);
        xLp.rightMargin = dp(10);

        // Contenedor para posicionar la X en la esquina.
        FrameLayout contenedor = new FrameLayout(this);
        contenedor.addView(caja, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        contenedor.addView(btnCerrar, xLp);

        // ---------- Barra de progreso de auto-cierre (3 px) ----------
        final View progreso = new View(this);
        progreso.setBackgroundColor(colorFinal);
        progreso.setAlpha(0.85f);
        FrameLayout.LayoutParams progLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(3));
        progLp.gravity = Gravity.BOTTOM;
        contenedor.addView(progreso, progLp);

        // ---------- WindowManager ----------
        final WindowManager wm = (WindowManager) getSystemService(Context.WINDOW_SERVICE);
        final WindowManager.LayoutParams params = new WindowManager.LayoutParams(
                anchoMax,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_PANEL,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                        | WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
                PixelFormat.TRANSLUCENT);
        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = dp(72);
        params.token = getWindow().getDecorView().getWindowToken();

        // ---------- Animaciones entrada / salida ----------
        final Runnable quitar = new Runnable() {
            @Override public void run() {
                if (contenedor.getParent() == null) return;
                contenedor.animate()
                        .alpha(0f)
                        .translationY(-dp(14))
                        .scaleX(0.98f).scaleY(0.98f)
                        .setDuration(220)
                        .withEndAction(new Runnable() {
                            @Override public void run() {
                                try { wm.removeView(contenedor); } catch (Exception ignored) { }
                            }
                        }).start();
            }
        };

        // Cierre con X (no propaga al click de la tarjeta).
        btnCerrar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                caja.removeCallbacks(quitar);
                quitar.run();
            }
        });

        // Tocar la tarjeta también cierra.
        caja.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) {
                caja.removeCallbacks(quitar);
                quitar.run();
            }
        });

        try {
            wm.addView(contenedor, params);

            // Animación de entrada.
            contenedor.setAlpha(0f);
            contenedor.setTranslationY(-dp(16));
            contenedor.setScaleX(0.96f);
            contenedor.setScaleY(0.96f);
            contenedor.animate()
                    .alpha(1f)
                    .translationY(0f)
                    .scaleX(1f).scaleY(1f)
                    .setInterpolator(new android.view.animation.OvershootInterpolator(1.2f))
                    .setDuration(320)
                    .start();

            // Barra de progreso: de 1 a 0 en 4,2 s.
            progreso.setPivotX(0f);
            progreso.setScaleX(1f);
            progreso.animate()
                    .scaleX(0f)
                    .setDuration(4200L)
                    .setInterpolator(new android.view.animation.LinearInterpolator())
                    .start();

            // Auto-cierre a los 4,2 s.
            caja.postDelayed(quitar, 4200L);

        } catch (Exception e) {
            // Fallback para dispositivos que no permiten paneles propios.
            Toast toast = new Toast(this);
            toast.setView(contenedor);
            toast.setDuration(Toast.LENGTH_LONG);
            toast.setGravity(Gravity.TOP | Gravity.CENTER_HORIZONTAL, 0, dp(72));
            toast.show();
        }
    }

    // ================= Helpers de estilo del aviso =================

    /** Tarjeta con degradado vertical y borde izquierdo de color (equivalente al CSS). */
    private Drawable tarjetaEstilo(int color, int radioDp, int bordeIzqDp) {
        int r = dp(radioDp);
        int borde = dp(bordeIzqDp);

        GradientDrawable base = new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{0xFF22222B, 0xFF1B1B22});
        base.setCornerRadius(r);
        base.setStroke(dp(1), 0x14FFFFFF); // borde sutil blanco 8%

        // Borde izquierdo de color (simula border-left).
        GradientDrawable izquierda = new GradientDrawable();
        izquierda.setColor(color);
        izquierda.setCornerRadii(new float[]{r, r, 0, 0, 0, 0, r, r});

        // La capa de color queda debajo; la tarjeta se desplaza `borde` a la
        // derecha para dejar visible solo la franja izquierda.
        LayerDrawable layers = new LayerDrawable(new Drawable[]{izquierda, base});
        layers.setLayerInset(1, borde, 0, 0, 0);
        return layers;
    }

    /** Círculo de color con halo (equivalente al box-shadow de color). */
    private Drawable circuloConHalo(int color) {
        GradientDrawable halo = new GradientDrawable();
        halo.setShape(GradientDrawable.OVAL);
        halo.setColor((color & 0x00FFFFFF) | 0x38000000); // ~22% de alfa
        return halo;
    }

    /** Botón X con fondo sutil y borde redondeado. */
    private Drawable botonCerrar(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.RECTANGLE);
        g.setCornerRadius(dp(8));
        g.setColor(0x0DFFFFFF);         // blanco 5%
        g.setStroke(dp(1), 0x1FFFFFFF); // borde blanco 12%
        return g;
    }

    /** Fondo de pestaña: esquinas redondeadas arriba y una línea inferior de activo. */
    private Drawable fondoTab(boolean activo) {
        GradientDrawable base = new GradientDrawable();
        base.setShape(GradientDrawable.RECTANGLE);
        base.setColor(activo ? ACENTO_SUAVE : BARRA);
        base.setCornerRadii(new float[]{dp(12), dp(12), dp(12), dp(12),
                0, 0, 0, 0});
        GradientDrawable linea = new GradientDrawable();
        linea.setShape(GradientDrawable.RECTANGLE);
        linea.setColor(activo ? ACENTO : BORDE);
        LayerDrawable capas = new LayerDrawable(new Drawable[]{base, linea});
        capas.setLayerInset(1, 0, dp(58), 0, 0);
        return capas;
    }

    private void actualizarNav() {
        Button[] bots = {navTrabajadores, navAcreditaciones, navExportar};
        for (int i = 0; i < bots.length; i++) {
            boolean activo = i == pantalla;
            bots[i].setBackground(fondoTab(activo));
            bots[i].setTextColor(activo ? Color.WHITE : TEXTO_SUAVE);
            bots[i].setTypeface(null, activo ? android.graphics.Typeface.BOLD
                    : android.graphics.Typeface.NORMAL);
        }
    }

    /**
     * El teclado encoge la ventana solo en la acreditación rápida, donde todo el
     * contenido es desplazable. En el resto de pantallas se mantiene el
     * desplazamiento de ventana (adjustPan).
     */
    private void ajustarTeclado(boolean encoger) {
        if (!encoger) alCambiarInsetTeclado = null;
        getWindow().setSoftInputMode(encoger
                ? WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_UNCHANGED
                : WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN);
    }

    /**
     * Reserva como espacio inferior el alto real del teclado. Android 15/16 puede
     * ignorar adjustResize (edge-to-edge), así que la ventana no se encoge y los
     * botones quedarían debajo del teclado; con el inset de la IME se mantienen
     * visibles y la lista se desplaza en el espacio que queda.
     */
    private void aplicarInsetTeclado(final View vista) {
        final int izquierda = vista.getPaddingLeft();
        final int arriba = vista.getPaddingTop();
        final int derecha = vista.getPaddingRight();
        final int abajo = vista.getPaddingBottom();
        vista.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int teclado = 0;
                if (acreditacionRapida) {
                    if (Build.VERSION.SDK_INT >= 30) {
                        teclado = insets.getInsets(WindowInsets.Type.ime()).bottom;
                    } else {
                        teclado = Math.max(0, insets.getSystemWindowInsetBottom()
                                - insets.getStableInsetBottom());
                    }
                }
                altoTecladoActual = teclado;
                v.setPadding(izquierda, arriba, derecha, abajo + teclado);
                if (alCambiarInsetTeclado != null) v.post(alCambiarInsetTeclado);
                return insets;
            }
        });
        vista.requestApplyInsets();
    }

    /** Cierra el teclado si hay un campo con el foco. */
    private void ocultarTeclado() {
        View foco = getCurrentFocus();
        if (foco == null) return;
        InputMethodManager teclado = (InputMethodManager)
                getSystemService(INPUT_METHOD_SERVICE);
        if (teclado != null) {
            teclado.hideSoftInputFromWindow(foco.getWindowToken(), 0);
        }
    }

    /**
     * Detecta los deslizamientos horizontales de toda la pantalla para pasar de
     * pestaña. Se engancha aquí, en la actividad, porque los toques llegan a los
     * hijos (listas, botones) y un OnTouchListener en la raíz nunca los vería; así
     * solo se observa el gesto y no se roba el toque a los controles.
     */
    @Override
    public boolean dispatchTouchEvent(MotionEvent evento) {
        if (gestosDeslizar == null) {
            gestosDeslizar = new GestureDetector(this,
                    new GestureDetector.SimpleOnGestureListener() {
                        @Override
                        public boolean onFling(MotionEvent desde, MotionEvent hasta,
                                               float velocidadX, float velocidadY) {
                            return cambiarTabConDeslizamiento(desde, hasta,
                                    velocidadX, velocidadY);
                        }
                    });
        }
        if (contenido != null) gestosDeslizar.onTouchEvent(evento);
        return super.dispatchTouchEvent(evento);
    }

    /**
     * Pasa a la pestaña siguiente o anterior en bucle (Trabajadores →
     * Acreditaciones → Exportar → Trabajadores). Devuelve si el gesto se usó.
     */
    private boolean cambiarTabConDeslizamiento(MotionEvent desde, MotionEvent hasta,
                                               float velocidadX, float velocidadY) {
        if (desde == null || hasta == null) return false;
        // En Acreditar todos se está editando: el deslizamiento no cambia de pestaña.
        if (acreditacionRapida || menuDialog != null) return false;
        float dx = hasta.getX() - desde.getX();
        float dy = hasta.getY() - desde.getY();
        // Debe ser un gesto claramente horizontal y con recorrido suficiente.
        if (Math.abs(dx) < dp(64)) return false;
        if (Math.abs(dx) < Math.abs(dy) * 1.5f) return false;
        if (Math.abs(velocidadX) < 200) return false;
        abrirTabEnBucle(dx < 0 ? 1 : -1);
        return true;
    }

    /** Abre la pestaña anterior (-1) o siguiente (+1) dando la vuelta a la lista. */
    private void abrirTabEnBucle(int paso) {
        int destino = ((pantalla + paso) % 3 + 3) % 3;
        if (destino == 1) {
            mostrarAcreditaciones();
        } else if (destino == 2) {
            mostrarExportar();
        } else {
            mostrarTrabajadores();
        }
    }

    @Override
    public void onBackPressed() {
        if (acreditacionRapida) {
            ocultarTeclado();
            mostrarAcreditaciones();
            return;
        }
        super.onBackPressed();
    }

    // ==================================================================
    // PANTALLA 1: TRABAJADORES
    // ==================================================================

    private void mostrarTrabajadores() {
        pantalla = 0;
        acreditacionRapida = false;
        ajustarTeclado(false);
        // Al recrearse por el cambio de tema se conservan las marcas; al
        // navegar normalmente la selección se reinicia.
        if (restaurarSeleccionTrabajadores) restaurarSeleccionTrabajadores = false;
        else {
            seleccionandoTrabajadores = false;
            seleccionTrabajadores.clear();
        }
        paginaTrabajadores = 0;
        actualizarNav();
        contenido.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        LinearLayout v = columna();

        TextView tituloTrabajadores = etiqueta("Ficha de Trabajadores ("
                + db.listaTrabajadores("").size() + ")", 20, true);
        // Deja libre la esquina donde flota la lupa de búsqueda.
        tituloTrabajadores.setPadding(0, 0, dp(60), 0);
        v.addView(tituloTrabajadores);
        v.addView(etiqueta("Campos: Nombre, 1er Apellido, 2do Apellido, CI y Cuenta bancaria (14 o 16 dígitos, opcional).", 14, false));

        final EditText buscar = campoBusquedaFlotante(
                "Buscar por nombre, apellido, CI o cuenta…", busquedaTrabajadores);
        campoBusqueda = buscar;

        final Spinner filtroCuentaT = spinnerFiltro(FILTRO_CUENTA, filtroCuentaTrabajadores);
        final Spinner filtroAcred = spinnerFiltro(FILTRO_ACREDITACION,
                filtroAcreditacionTrabajadores);

        v.addView(fila(filtroCuentaT, filtroAcred));
        v.addView(etiqueta("Filtros: tipo de cuenta y acreditación. "
                + "Toque el título de una columna para ordenar por ese campo.",
                13, false));

        Button nuevo = boton("+ Nuevo trabajador", new View.OnClickListener() {
            @Override public void onClick(View view) { editarTrabajador(null); }
        });

        final TextView contador = etiqueta("", 13, false);
        v.addView(conMargen(contador, 8));

        final ListView lista = new ListView(this);
        lista.setBackgroundColor(PANEL);
        lista.setDivider(new ColorDrawable(BORDE));
        lista.setDividerHeight(1);
        final ArrayAdapter<Trabajador> adapter = new ArrayAdapter<Trabajador>(this,
                android.R.layout.simple_list_item_1) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                final Trabajador x = getItem(position);
                boolean marcado = seleccionandoTrabajadores && seleccionTrabajadores.contains(x.id);
                LinearLayout fila = new LinearLayout(MainActivity.this);
                fila.setOrientation(LinearLayout.HORIZONTAL);
                fila.setPadding(dp(8), dp(9), dp(8), dp(9));
                fila.setBackgroundColor(marcado ? ACENTO_SUAVE
                        : (position % 2 == 0 ? PANEL : BARRA));
                String prefijo = seleccionandoTrabajadores ? (marcado ? "☑  " : "☐  ") : "";
                fila.addView(celdaTabla(prefijo + x.nombreCompleto(), false, 13.5f),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 3f));
                fila.addView(celdaTabla(x.ci, false, 12.5f),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.7f));
                fila.addView(celdaTabla(x.cuenta == null || x.cuenta.trim().isEmpty()
                                ? "—" : x.cuenta, false, 11f),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2.3f));
                fila.addView(botonBasura(marcado ? Color.WHITE : PELIGRO, new Runnable() {
                            @Override public void run() { confirmarEliminarTrabajador(x); }
                        }), new LinearLayout.LayoutParams(dp(30), dp(30)));
                efectoPresionado(fila);
                return fila;
            }
        };

        final TextView paginaInfo = etiqueta("", 13, false);
        paginaInfo.setGravity(Gravity.CENTER);
        final Button anterior = botonPagina("Anterior", true);
        final Button siguiente = botonPagina("Siguiente", false);

        final String[] titulos = {"Trabajador", "CI", "Cuenta", ""};
        final float[] pesos = {3f, 1.7f, 2.3f, 0.9f};
        final int[] columna = {columnaOrdenTrabajadores};
        final boolean[] asc = {ascTrabajadores};
        final TextView[] celdas = new TextView[titulos.length];

        final Runnable refrescar = new Runnable() {
            @Override public void run() {
                columnaOrdenTrabajadores = columna[0];
                ascTrabajadores = asc[0];
                List<Trabajador> todos = db.listaTrabajadores(buscar.getText().toString(),
                        tamCuentaSeleccion(filtroCuentaT.getSelectedItemPosition()),
                        acreditacionSeleccion(filtroAcred.getSelectedItemPosition()),
                        ordenTrabajadores());
                int total = todos.size();
                int paginas = Math.max(1, (total + FILAS_POR_PAGINA - 1) / FILAS_POR_PAGINA);
                if (paginaTrabajadores >= paginas) paginaTrabajadores = paginas - 1;
                if (paginaTrabajadores < 0) paginaTrabajadores = 0;
                int desde = paginaTrabajadores * FILAS_POR_PAGINA;
                int hasta = Math.min(desde + FILAS_POR_PAGINA, total);

                adapter.clear();
                if (desde < hasta) adapter.addAll(todos.subList(desde, hasta));
                adapter.notifyDataSetChanged();

                int primerVisible = total == 0 ? 0 : desde + 1;
                if (seleccionandoTrabajadores) {
                    contador.setText(seleccionTrabajadores.size()
                            + " seleccionado(s) de " + total
                            + " · toque para marcar o desmarcar");
                } else {
                    contador.setText("Mostrando " + primerVisible + " a " + hasta
                            + " de " + total + " trabajadores");
                }
                marcarOrden(titulos, celdas, columna[0], asc[0]);
                paginaInfo.setText("Página " + (paginaTrabajadores + 1) + " de " + paginas);
                estadoPaginacion(anterior, paginaTrabajadores > 0);
                estadoPaginacion(siguiente, paginaTrabajadores < paginas - 1);
            }
        };
        anterior.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (paginaTrabajadores > 0) {
                    paginaTrabajadores--;
                    refrescar.run();
                }
            }
        });
        siguiente.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                paginaTrabajadores++;
                refrescar.run();
            }
        });

        final LinearLayout accionesTrabajadores = new LinearLayout(this);
        accionesTrabajadores.setOrientation(LinearLayout.VERTICAL);
        accionesTrabajadores.setVisibility(View.GONE);
        final Button seleccionar = boton("Seleccionar", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionandoTrabajadores = !seleccionandoTrabajadores;
                seleccionTrabajadores.clear();
                actualizarBotonSeleccion((Button) view, accionesTrabajadores,
                        seleccionandoTrabajadores);
                refrescar.run();
            }
        });
        igualarBotones(nuevo, seleccionar);
        final Button eliminarSel = boton("Eliminar seleccionados", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (seleccionTrabajadores.isEmpty()) {
                    aviso("Seleccione al menos un trabajador");
                    return;
                }
                confirmarEliminar("Eliminar trabajadores",
                        "¿Eliminar " + seleccionTrabajadores.size()
                                + " trabajador(es) seleccionado(s) y sus acreditaciones? "
                                + "Esta acción no se puede deshacer.",
                        "SÍ, eliminar", new Runnable() {
                            @Override public void run() {
                                for (Long id : new HashSet<>(seleccionTrabajadores)) {
                                    Trabajador t = db.trabajadorPorId(id);
                                    if (t != null) {
                                        db.eliminarAcreditacionesDeTrabajador(t.id, t.ci);
                                        db.eliminarTrabajador(t.id);
                                    }
                                }
                                seleccionTrabajadores.clear();
                                seleccionandoTrabajadores = false;
                                mostrarTrabajadores();
                                aviso("Trabajadores seleccionados eliminados");
                            }
                        });
            }
        });
        final Button cancelarSel = boton("Cancelar selección", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionandoTrabajadores = false;
                seleccionTrabajadores.clear();
                actualizarBotonSeleccion(seleccionar, accionesTrabajadores, false);
                refrescar.run();
            }
        });
        final Button todosSel = boton("Seleccionar todos", new View.OnClickListener() {
            @Override public void onClick(View view) {
                for (Trabajador t : db.listaTrabajadores(buscar.getText().toString(),
                        tamCuentaSeleccion(filtroCuentaT.getSelectedItemPosition()),
                        acreditacionSeleccion(filtroAcred.getSelectedItemPosition()),
                        ordenTrabajadores())) {
                    seleccionTrabajadores.add(t.id);
                }
                refrescar.run();
            }
        });
        final Button ningunoSel = boton("Deseleccionar todos", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionTrabajadores.clear();
                refrescar.run();
            }
        });
        ningunoSel.setBackground(tarjeta(BARRA, BORDE, 8, 1));

        accionesTrabajadores.addView(conMargen(fila(todosSel, ningunoSel), 0));
        accionesTrabajadores.addView(conMargen(fila(eliminarSel, cancelarSel), 10));

        v.addView(conMargen(fila(nuevo, seleccionar), 10));
        v.addView(conMargen(accionesTrabajadores, 8));
        // Si las marcas vienen de un cambio de tema, la barra de selección
        // aparece ya desplegada en lugar de quedar oculta.
        if (seleccionandoTrabajadores) {
            actualizarBotonSeleccion(seleccionar, accionesTrabajadores, true);
        }

        // Separador visible: la tabla no queda pegada a los botones de arriba.
        View separador = new View(this);
        separador.setBackgroundColor(BORDE);
        LinearLayout.LayoutParams lpSeparador = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
        lpSeparador.topMargin = dp(18);
        lpSeparador.bottomMargin = dp(2);
        v.addView(separador, lpSeparador);

        v.addView(conMargen(cabeceraOrdenable(titulos, pesos, columna, asc, celdas,
                new Runnable() {
                    @Override public void run() {
                        paginaTrabajadores = 0;
                        refrescar.run();
                    }
                }), 10));

        lista.setAdapter(adapter);
        lista.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View view, int pos, long id) {
                if (seleccionandoTrabajadores) {
                    alternarSeleccionTrabajador(adapter.getItem(pos).id);
                    refrescar.run();
                } else {
                    editarTrabajador(adapter.getItem(pos));
                }
            }
        });
        lista.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> p, View view, int pos, long id) {
                if (seleccionandoTrabajadores) {
                    alternarSeleccionTrabajador(adapter.getItem(pos).id);
                    refrescar.run();
                    return true;
                }
                confirmarEliminarTrabajador(adapter.getItem(pos));
                return true;
            }
        });

        buscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(android.text.Editable s) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                busquedaTrabajadores = s.toString();
                refrescar.run();
            }
        });

        AdapterView.OnItemSelectedListener cambioFiltroT = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> padre, View vista, int pos, long id) {
                if (padre == filtroCuentaT) filtroCuentaTrabajadores = pos;
                else filtroAcreditacionTrabajadores = pos;
                paginaTrabajadores = 0;
                refrescar.run();
            }
            @Override public void onNothingSelected(AdapterView<?> padre) { }
        };
        filtroCuentaT.setOnItemSelectedListener(cambioFiltroT);
        filtroAcred.setOnItemSelectedListener(cambioFiltroT);

        // Al cerrar la lupa con la x se limpian también los filtros y el orden.
        final Runnable limpiarBusquedaT = new Runnable() {
            @Override public void run() {
                busquedaTrabajadores = "";
                filtroCuentaTrabajadores = 0;
                filtroAcreditacionTrabajadores = 0;
                filtroCuentaT.setSelection(0, false);
                filtroAcred.setSelection(0, false);
                columna[0] = 0;
                asc[0] = true;
                paginaTrabajadores = 0;
                refrescar.run();
            }
        };

        LinearLayout.LayoutParams lpListaTrabajadores = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(400));
        lpListaTrabajadores.topMargin = dp(10);
        v.addView(lista, lpListaTrabajadores);
        refrescar.run();
        scroll.addView(v);

        // El pie con la paginación queda fijo abajo; solo se desplaza el contenido.
        LinearLayout pieTrabajadores = new LinearLayout(this);
        pieTrabajadores.setOrientation(LinearLayout.VERTICAL);
        pieTrabajadores.setBackgroundColor(FONDO);
        View lineaPieTrabajadores = new View(this);
        lineaPieTrabajadores.setBackgroundColor(BORDE);
        pieTrabajadores.addView(lineaPieTrabajadores, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        pieTrabajadores.addView(conMargen(fila(anterior, paginaInfo, siguiente), 10));

        LinearLayout cuerpoTrabajadores = new LinearLayout(this);
        cuerpoTrabajadores.setOrientation(LinearLayout.VERTICAL);
        cuerpoTrabajadores.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        cuerpoTrabajadores.addView(pieTrabajadores, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // La lupa flota sobre toda la pantalla, siempre visible arriba.
        contenido.addView(listaConLupa(cuerpoTrabajadores, buscar, limpiarBusquedaT),
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private void editarTrabajador(final Trabajador original) {
        contenido.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        LinearLayout v = columna();

        v.addView(etiqueta(original == null ? "Nuevo trabajador" : "Editar trabajador", 20, true));

        final EditText nombre = campo("Nombre *", 60, null, original == null ? "" : capitalizarNombre(original.nombre));
        final EditText ap1 = campo("1er Apellido *", 60, null, original == null ? "" : capitalizarNombre(original.apellido1));
        final EditText ap2 = campo("2do Apellido", 60, null, original == null ? "" : capitalizarNombre(original.apellido2));
        final EditText ci = campo("No. CI *", 11, "0123456789", original == null ? "" : original.ci);
        final EditText cuenta = campo("No. Cuenta Bancaria (14 o 16 dígitos, opcional)", 16, "0123456789",
                original == null ? "" : original.cuenta);

        aplicarCapitalizacion(nombre);
        aplicarCapitalizacion(ap1);
        aplicarCapitalizacion(ap2);
        v.addView(etiqueta("Nombre *", 14, false));
        v.addView(nombre);
        v.addView(etiqueta("1er Apellido *", 14, false));
        v.addView(ap1);
        v.addView(etiqueta("2do Apellido", 14, false));
        v.addView(ap2);
        v.addView(etiqueta("No. CI *", 14, false));
        v.addView(ci);

        v.addView(etiqueta("No. Cuenta Bancaria (14 o 16 dígitos, opcional)", 14, false));
        v.addView(cuenta);

        Button guardar = boton("Guardar", new View.OnClickListener() {
            @Override public void onClick(View view) {
                String sNombre = capitalizarNombre(nombre.getText().toString());
                String sAp1 = capitalizarNombre(ap1.getText().toString());
                String sAp2 = capitalizarNombre(ap2.getText().toString());
                String sCi = ci.getText().toString().trim();
                String sCuenta = cuenta.getText().toString().trim();

                nombre.setError(null);
                ap1.setError(null);
                ci.setError(null);
                cuenta.setError(null);

                if (sNombre.length() == 0) { nombre.setError("Requerido"); return; }
                if (sAp1.length() == 0) { ap1.setError("Requerido"); return; }
                if (!ciValido(sCi)) {
                    ci.setError("CI no válido");
                    return;
                }
                // La cuenta puede quedar en blanco: no todos los trabajadores tienen tarjeta.
                if (!sCuenta.isEmpty() && !sCuenta.matches("\\d{14}|\\d{16}")) {
                    cuenta.setError("La cuenta debe tener 14 o 16 dígitos (o dejarse en blanco)");
                    return;
                }

                long idActual = original == null ? 0 : original.id;
                if (db.existeCiTrabajador(sCi, idActual)) {
                    ci.setError("Ya existe");
                    String otro = db.nombreTrabajadorPorCi(sCi, idActual);
                    avisoModal("CI duplicado",
                            conNegrita("El CI " + sCi + " ya pertenece a ",
                                    nombreSeguro(otro), ". No pueden existir dobles."));
                    return;
                }
                if (!sCuenta.isEmpty() && db.existeCuentaTrabajador(sCuenta, idActual)) {
                    cuenta.setError("Ya existe");
                    String otro = db.nombreTrabajadorPorCuenta(sCuenta, idActual);
                    avisoModal("Cuenta duplicada",
                            conNegrita("La cuenta " + sCuenta + " ya pertenece a ",
                                    nombreSeguro(otro), ". No pueden existir dobles."));
                    return;
                }

                Trabajador t = new Trabajador();
                t.id = idActual;
                t.nombre = sNombre;
                t.apellido1 = sAp1;
                t.apellido2 = sAp2;
                t.ci = sCi;
                t.cuenta = sCuenta;
                try {
                    if (original == null) db.insertarTrabajador(t);
                    else db.actualizarTrabajador(t);
                    aviso("Trabajador guardado");
                    mostrarTrabajadores();
                } catch (Exception e) {
                    avisoModal("No se pudo guardar",
                            "El CI y la cuenta deben ser únicos. No pueden existir dobles.");
                }
            }
        });

        Button cancelar = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View view) { mostrarTrabajadores(); }
        });
        igualarBotones(guardar, cancelar);
        v.addView(conMargen(fila(guardar, cancelar), 14));

        if (original != null) {
            Button eliminar = boton("Eliminar", new View.OnClickListener() {
                @Override public void onClick(View view) {
                    confirmarEliminarTrabajador(original);
                }
            });
            eliminar.setBackground(tarjeta(PELIGRO, 0, 8, 0));
            eliminar.setTextColor(Color.WHITE);
            v.addView(conMargen(eliminar, 10));
        }

        prepararFormulario(scroll, v, nombre, ap1, ap2, ci, cuenta);
        scroll.addView(v);
        contenido.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        enfocarCampo(nombre);
    }

    // ==================================================================
    // PANTALLA 2: ACREDITACIONES (segunda tabla)
    // ==================================================================

    private void mostrarAcreditaciones() {
        pantalla = 1;
        acreditacionRapida = false;
        ajustarTeclado(false);
        if (restaurarSeleccionAcreditaciones) restaurarSeleccionAcreditaciones = false;
        else {
            seleccionandoAcreditaciones = false;
            seleccionAcreditaciones.clear();
        }
        paginaAcreditaciones = 0;
        actualizarNav();
        contenido.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        LinearLayout v = columna();

        TextView tituloAcreditaciones = etiqueta("Acreditaciones Bancarias ("
                + db.listaAcreditaciones().size() + ")", 20, true);
        // Deja libre la esquina donde flota la lupa de búsqueda.
        tituloAcreditaciones.setPadding(0, 0, dp(60), 0);
        v.addView(tituloAcreditaciones);
        v.addView(etiqueta("Tabla: No. CI · No. Cuenta · Importe. Toque una fila para editarla; mantenga pulsada para eliminarla.", 14, false));

        final EditText buscar = campoBusquedaFlotante(
                "Buscar por CI, cuenta, importe o trabajador…", busquedaAcreditaciones);
        campoBusqueda = buscar;
        final Spinner filtroCuenta = spinnerFiltro(FILTRO_CUENTA, filtroCuentaAcreditaciones);
        final Spinner rango = spinnerFiltro(RANGO_IMPORTE, rangoImporteAcreditaciones);
        final TextView contador = etiqueta("", 13, false);

        final ListView lista = new ListView(this);
        lista.setBackgroundColor(PANEL);
        lista.setDivider(new ColorDrawable(BORDE));
        lista.setDividerHeight(1);
        final ArrayAdapter<Acreditacion> adapter = new ArrayAdapter<Acreditacion>(this,
                android.R.layout.simple_list_item_1) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                final Acreditacion a = getItem(position);
                boolean marcado = seleccionandoAcreditaciones
                        && seleccionAcreditaciones.contains(a.id);
                LinearLayout fila = new LinearLayout(MainActivity.this);
                fila.setOrientation(LinearLayout.HORIZONTAL);
                fila.setPadding(dp(8), dp(9), dp(8), dp(9));
                fila.setBackgroundColor(marcado ? ACENTO_SUAVE
                        : (position % 2 == 0 ? PANEL : BARRA));
                Trabajador worker = a.trabajadorId > 0 ? db.trabajadorPorId(a.trabajadorId) : null;
                String nombre = worker == null ? "—" : worker.nombreCompleto();
                String prefijo = seleccionandoAcreditaciones ? (marcado ? "☑  " : "☐  ") : "";
                fila.addView(celdaTabla(prefijo + nombre, false, 13f),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2.8f));
                fila.addView(celdaTabla(a.ci, false, 12.5f),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.9f));
                fila.addView(celdaTabla(a.cuenta, false, 11f),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 2.2f));
                fila.addView(celdaTabla(Exporters.importe2(a.importe), false, 12.5f),
                        new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.4f));
                fila.addView(botonBasura(marcado ? Color.WHITE : PELIGRO, new Runnable() {
                            @Override public void run() { confirmarEliminarAcreditacion(a); }
                        }), new LinearLayout.LayoutParams(dp(30), dp(30)));
                efectoPresionado(fila);
                return fila;
            }
        };

        final TextView paginaInfo = etiqueta("", 13, false);
        paginaInfo.setGravity(Gravity.CENTER);
        final Button anterior = botonPagina("Anterior", true);
        final Button siguiente = botonPagina("Siguiente", false);

        final TextView valorTotal = etiqueta("", 13, true);
        valorTotal.setGravity(Gravity.RIGHT);
        valorTotal.setSingleLine(true);
        valorTotal.setPadding(dp(8), dp(2), 0, dp(2));
        LinearLayout pie = new LinearLayout(this);
        pie.setOrientation(LinearLayout.HORIZONTAL);
        pie.setBackgroundColor(ACENTO_SUAVE);
        pie.setPadding(dp(8), dp(10), dp(8), dp(10));
        TextView etiquetaTotal = celdaTabla("TOTAL GENERAL (todas las filas)", true, 13f);
        etiquetaTotal.setSingleLine(true);
        etiquetaTotal.setEllipsize(android.text.TextUtils.TruncateAt.END);
        etiquetaTotal.setTextColor(Color.WHITE);
        valorTotal.setTextColor(Color.WHITE);
        // La etiqueta ocupa el espacio restante y el importe mide su propio ancho:
        // así el número nunca baja a una segunda línea, por grande que sea.
        pie.addView(etiquetaTotal, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pie.addView(valorTotal, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final String[] titulos = {"Trabajador", "CI", "Cuenta", "Importe", ""};
        final float[] pesos = {2.8f, 1.9f, 2.2f, 1.4f, 0.9f};
        final int[] columna = {columnaOrdenAcreditaciones};
        final boolean[] asc = {ascAcreditaciones};
        final TextView[] celdas = new TextView[titulos.length];

        final Runnable refrescar = new Runnable() {
            @Override public void run() {
                columnaOrdenAcreditaciones = columna[0];
                ascAcreditaciones = asc[0];
                List<Acreditacion> todas = db.listaAcreditaciones(buscar.getText().toString(),
                        tamCuentaSeleccion(filtroCuenta.getSelectedItemPosition()),
                        rangoImporteSeleccion(rango.getSelectedItemPosition()),
                        ordenAcreditaciones());
                int total = todas.size();
                int paginas = Math.max(1, (total + FILAS_POR_PAGINA - 1) / FILAS_POR_PAGINA);
                if (paginaAcreditaciones >= paginas) paginaAcreditaciones = paginas - 1;
                if (paginaAcreditaciones < 0) paginaAcreditaciones = 0;
                int desde = paginaAcreditaciones * FILAS_POR_PAGINA;
                int hasta = Math.min(desde + FILAS_POR_PAGINA, total);

                adapter.clear();
                if (desde < hasta) adapter.addAll(todas.subList(desde, hasta));
                adapter.notifyDataSetChanged();

                int primerVisible = total == 0 ? 0 : desde + 1;
                if (seleccionandoAcreditaciones) {
                    contador.setText(seleccionAcreditaciones.size()
                            + " seleccionada(s) de " + total
                            + " · toque para marcar o desmarcar");
                } else {
                    contador.setText("Mostrando " + primerVisible + " a " + hasta
                            + " de " + total + " acreditaciones");
                }
                valorTotal.setText(Exporters.importe2(
                        Exporters.total(db.listaAcreditaciones()).toPlainString()));
                marcarOrden(titulos, celdas, columna[0], asc[0]);
                paginaInfo.setText("Página " + (paginaAcreditaciones + 1) + " de " + paginas);
                estadoPaginacion(anterior, paginaAcreditaciones > 0);
                estadoPaginacion(siguiente, paginaAcreditaciones < paginas - 1);
            }
        };
        anterior.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (paginaAcreditaciones > 0) {
                    paginaAcreditaciones--;
                    refrescar.run();
                }
            }
        });
        siguiente.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                paginaAcreditaciones++;
                refrescar.run();
            }
        });

        v.addView(etiqueta("Filtros: tipo de cuenta y rango de importe. "
                + "Para ordenar, toque el título de una columna.", 13, false));
        v.addView(fila(filtroCuenta, rango));

        // Al cerrar la lupa con la x se limpian también los filtros y el orden.
        final Runnable limpiarBusquedaA = new Runnable() {
            @Override public void run() {
                busquedaAcreditaciones = "";
                filtroCuentaAcreditaciones = 0;
                rangoImporteAcreditaciones = 0;
                columna[0] = 0;
                asc[0] = true;
                filtroCuenta.setSelection(0, false);
                rango.setSelection(0, false);
                paginaAcreditaciones = 0;
                refrescar.run();
            }
        };

        Button nueva = boton("+ Nueva fila", new View.OnClickListener() {
            @Override public void onClick(View view) { editarAcreditacion(null); }
        });
        Button irExportar = boton("Exportar", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (exportacionAcreditacionesPermitida()) modalExportar();
            }
        });
        Button autoTodos = boton("+ Acreditar todos los trabajadores", new View.OnClickListener() {
            @Override public void onClick(View view) { mostrarAcreditarTodos(); }
        });

        final LinearLayout accionesAcreditaciones = new LinearLayout(this);
        accionesAcreditaciones.setOrientation(LinearLayout.VERTICAL);
        accionesAcreditaciones.setVisibility(View.GONE);
        final Button seleccionar = boton("Seleccionar", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionandoAcreditaciones = !seleccionandoAcreditaciones;
                seleccionAcreditaciones.clear();
                actualizarBotonSeleccion((Button) view, accionesAcreditaciones,
                        seleccionandoAcreditaciones);
                refrescar.run();
            }
        });
        igualarBotones(nueva, seleccionar, irExportar, autoTodos);
        final Button eliminarSel = boton("Eliminar seleccionadas", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (seleccionAcreditaciones.isEmpty()) {
                    aviso("Seleccione al menos una acreditación");
                    return;
                }
                confirmarEliminar("Eliminar acreditaciones",
                        "¿Eliminar " + seleccionAcreditaciones.size()
                                + " acreditación(es) seleccionada(s)? "
                                + "Esta acción no se puede deshacer.",
                        "SÍ, eliminar", new Runnable() {
                            @Override public void run() {
                                for (Long id : new HashSet<>(seleccionAcreditaciones)) {
                                    db.eliminarAcreditacion(id);
                                }
                                seleccionAcreditaciones.clear();
                                seleccionandoAcreditaciones = false;
                                mostrarAcreditaciones();
                                aviso("Acreditaciones seleccionadas eliminadas");
                            }
                        });
            }
        });
        final Button cancelarSel = boton("Cancelar selección", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionandoAcreditaciones = false;
                seleccionAcreditaciones.clear();
                actualizarBotonSeleccion(seleccionar, accionesAcreditaciones, false);
                refrescar.run();
            }
        });
        final Button todosSel = boton("Seleccionar todos", new View.OnClickListener() {
            @Override public void onClick(View view) {
                for (Acreditacion a : db.listaAcreditaciones(buscar.getText().toString(),
                        tamCuentaSeleccion(filtroCuenta.getSelectedItemPosition()),
                        rangoImporteSeleccion(rango.getSelectedItemPosition()),
                        ordenAcreditaciones())) {
                    seleccionAcreditaciones.add(a.id);
                }
                refrescar.run();
            }
        });
        final Button ningunoSel = boton("Deseleccionar todos", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionAcreditaciones.clear();
                refrescar.run();
            }
        });
        ningunoSel.setBackground(tarjeta(BARRA, BORDE, 8, 1));

        accionesAcreditaciones.addView(conMargen(fila(todosSel, ningunoSel), 0));
        accionesAcreditaciones.addView(conMargen(fila(eliminarSel, cancelarSel), 10));

        v.addView(conMargen(fila(nueva, seleccionar, irExportar), 10));
        v.addView(conMargen(autoTodos, 10));
        Button temporal = boton("Acreditación temporal (Pagos y Transferencias)",
                new View.OnClickListener() {
                    @Override public void onClick(View view) { mostrarAcreditacionTemporal(); }
                });
        temporal.setBackground(tarjeta(BARRA, ACENTO, 8, 1));
        temporal.setTextColor(ACENTO);
        // Icono de tarjeta de pago, no el billete genérico de acreditaciones.
        temporal.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_credit_card")), null, null, null);
        v.addView(conMargen(temporal, 10));
        v.addView(conMargen(accionesAcreditaciones, 8));
        v.addView(conMargen(contador, 8));
        if (seleccionandoAcreditaciones) {
            actualizarBotonSeleccion(seleccionar, accionesAcreditaciones, true);
        }

        v.addView(cabeceraOrdenable(titulos, pesos, columna, asc, celdas,
                new Runnable() {
                    @Override public void run() {
                        paginaAcreditaciones = 0;
                        refrescar.run();
                    }
                }));

        lista.setAdapter(adapter);
        lista.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View view, int pos, long id) {
                if (seleccionandoAcreditaciones) {
                    alternarSeleccionAcreditacion(adapter.getItem(pos).id);
                    refrescar.run();
                } else {
                    editarAcreditacion(adapter.getItem(pos));
                }
            }
        });
        lista.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> p, View view, int pos, long id) {
                if (seleccionandoAcreditaciones) {
                    alternarSeleccionAcreditacion(adapter.getItem(pos).id);
                    refrescar.run();
                    return true;
                }
                confirmarEliminarAcreditacion(adapter.getItem(pos));
                return true;
            }
        });

        buscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(android.text.Editable s) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                busquedaAcreditaciones = s.toString();
                refrescar.run();
            }
        });

        AdapterView.OnItemSelectedListener cambioFiltro = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> padre, View vista, int pos, long id) {
                if (padre == filtroCuenta) filtroCuentaAcreditaciones = pos;
                else rangoImporteAcreditaciones = pos;
                refrescar.run();
            }
            @Override public void onNothingSelected(AdapterView<?> padre) { }
        };
        filtroCuenta.setOnItemSelectedListener(cambioFiltro);
        rango.setOnItemSelectedListener(cambioFiltro);

        LinearLayout.LayoutParams lpListaAcreditaciones = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(400));
        lpListaAcreditaciones.topMargin = dp(10);
        v.addView(lista, lpListaAcreditaciones);
        refrescar.run();

        scroll.addView(v);

        // El total general y la paginación quedan fijos abajo; solo se desplaza el contenido.
        LinearLayout pieAcreditaciones = new LinearLayout(this);
        pieAcreditaciones.setOrientation(LinearLayout.VERTICAL);
        pieAcreditaciones.setBackgroundColor(FONDO);
        View lineaPieAcreditaciones = new View(this);
        lineaPieAcreditaciones.setBackgroundColor(BORDE);
        pieAcreditaciones.addView(lineaPieAcreditaciones, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));
        pieAcreditaciones.addView(conMargen(pie, 8));
        pieAcreditaciones.addView(conMargen(fila(anterior, paginaInfo, siguiente), 10));

        LinearLayout cuerpoAcreditaciones = new LinearLayout(this);
        cuerpoAcreditaciones.setOrientation(LinearLayout.VERTICAL);
        cuerpoAcreditaciones.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        cuerpoAcreditaciones.addView(pieAcreditaciones, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // La lupa flota sobre toda la pantalla, siempre visible arriba.
        contenido.addView(listaConLupa(cuerpoAcreditaciones, buscar, limpiarBusquedaA),
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
    }

    // ------------------------------------------------------------------
    // Acreditación temporal (Pagos y Transferencias, sin base de datos)
    // ------------------------------------------------------------------

    /** Pantalla de acreditación temporal: filas manuales que no tocan la base de datos. */
    private void mostrarAcreditacionTemporal() {
        pantalla = 3;
        acreditacionRapida = false;
        // Con el teclado abierto la pantalla se puede desplazar en lugar de
        // quedar tapada: la ventana se encoge o se reserva la altura del teclado.
        ajustarTeclado(true);
        seleccionandoAcreditaciones = false;
        seleccionAcreditaciones.clear();
        actualizarNav();
        contenido.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        final LinearLayout v = columna();

        // Cabecera con Volver, igual que en Acreditación rápida.
        LinearLayout cabeceraTemp = new LinearLayout(this);
        cabeceraTemp.setOrientation(LinearLayout.HORIZONTAL);
        cabeceraTemp.setGravity(Gravity.CENTER_VERTICAL);
        Button volverTemp = boton("Volver", new View.OnClickListener() {
            @Override public void onClick(View view) {
                ocultarTeclado();
                mostrarAcreditaciones();
            }
        });
        volverTemp.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        volverTemp.setTextColor(TEXTO);
        volverTemp.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("fa_arrow_left"), TEXTO), null, null, null);
        volverTemp.setCompoundDrawablePadding(dp(8));
        cabeceraTemp.addView(volverTemp, new LinearLayout.LayoutParams(dp(110), dp(44)));
        LinearLayout.LayoutParams lpTituloTemp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTituloTemp.leftMargin = dp(12);
        lpTituloTemp.rightMargin = dp(66);
        cabeceraTemp.addView(etiqueta("Acreditación temporal", 20, true), lpTituloTemp);
        v.addView(cabeceraTemp);
        v.addView(etiqueta("Pagos y Transferencias · no se guarda en la base de datos", 14, false));

        // Card acordeón con instrucciones (igual que Domiciliación de Tarjetas)
        final LinearLayout acordeonTemp = new LinearLayout(this);
        acordeonTemp.setOrientation(LinearLayout.VERTICAL);
        acordeonTemp.setBackground(tarjeta(BARRA, BORDE, 10, 1));
        final LinearLayout encabezadoAcTemp = new LinearLayout(this);
        encabezadoAcTemp.setOrientation(LinearLayout.HORIZONTAL);
        encabezadoAcTemp.setGravity(Gravity.CENTER_VERTICAL);
        final TextView tituloAcTemp = new TextView(this);
        tituloAcTemp.setText("Instrucciones");
        tituloAcTemp.setTextSize(13);
        tituloAcTemp.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloAcTemp.setTextColor(ACENTO);
        tituloAcTemp.setPadding(dp(14), dp(10), dp(4), dp(10));
        encabezadoAcTemp.addView(tituloAcTemp, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final ImageView chevronAcTemp = new ImageView(this);
        chevronAcTemp.setImageResource(drawableId("fa_chevron_down"));
        chevronAcTemp.setPadding(dp(4), dp(10), dp(14), dp(10));
        encabezadoAcTemp.addView(chevronAcTemp, new LinearLayout.LayoutParams(dp(30), dp(30)));
        acordeonTemp.addView(encabezadoAcTemp);
        final TextView cuerpoAcTemp = new TextView(this);
        cuerpoAcTemp.setText("Solo para pagos puntuales que no dependen de los trabajadores. Escriba el "
                + "Carné de Identidad, la Cuenta y el Importe de cada persona, y agregue o elimine "
                + "filas libremente. Al cerrar la aplicación esta lista se pierde: antes de salir "
                + "exporte el acreditar_otros (DBF v1) o el PDF.");
        cuerpoAcTemp.setTextSize(13);
        cuerpoAcTemp.setTextColor(TEXTO_SUAVE);
        cuerpoAcTemp.setLineSpacing(0, 1.35f);
        cuerpoAcTemp.setPadding(dp(14), 0, dp(14), dp(12));
        cuerpoAcTemp.setVisibility(View.GONE);
        acordeonTemp.addView(cuerpoAcTemp);
        encabezadoAcTemp.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (cuerpoAcTemp.getVisibility() == View.VISIBLE) {
                    cuerpoAcTemp.setVisibility(View.GONE);
                    chevronAcTemp.setRotation(0f);
                } else {
                    cuerpoAcTemp.setVisibility(View.VISIBLE);
                    chevronAcTemp.setRotation(180f);
                }
            }
        });
        v.addView(conMargen(acordeonTemp, 10));

        final LinearLayout cajaFilas = new LinearLayout(this);
        cajaFilas.setOrientation(LinearLayout.VERTICAL);

        final TextView totalVista = etiqueta("", 15, true);
        totalVista.setGravity(Gravity.RIGHT);
        totalVista.setTextColor(ACENTO);
        totalVista.setPadding(0, dp(6), dp(4), dp(6));

        final Runnable[] refrescar = new Runnable[1];
        refrescar[0] = new Runnable() {
            @Override public void run() {
                pintarFilasTemporales(cajaFilas, totalVista, refrescar[0]);
            }
        };

        LinearLayout tabla = new LinearLayout(this);
        tabla.setOrientation(LinearLayout.VERTICAL);
        tabla.setBackground(tarjeta(PANEL, BORDE, 10, 1));
        tabla.setPadding(dp(6), dp(6), dp(6), dp(6));
        LinearLayout cabecera = new LinearLayout(this);
        cabecera.setOrientation(LinearLayout.HORIZONTAL);
        cabecera.setGravity(Gravity.CENTER_VERTICAL);
        cabecera.setPadding(dp(2), 0, dp(2), dp(6));
        cabecera.addView(celdaTabla("No.", true, 11f), new LinearLayout.LayoutParams(
                dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));
        cabecera.addView(celdaTabla("Carné", true, 11f), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.7f));
        cabecera.addView(celdaTabla("Cuenta", true, 11f), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f));
        cabecera.addView(celdaTabla("Importe", true, 11f), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f));
        cabecera.addView(new View(this), new LinearLayout.LayoutParams(dp(30), 1));
        tabla.addView(cabecera);
        tabla.addView(cajaFilas);
        v.addView(conMargen(tabla, 8));
        v.addView(totalVista);

        Button agregar = boton("+ Agregar fila", new View.OnClickListener() {
            @Override public void onClick(View view) {
                // Antes de añadir otra fila se revisan los campos de las que ya hay.
                if (!validarFilasTemporales()) return;
                Acreditacion a = new Acreditacion();
                a.ci = "";
                a.cuenta = "";
                a.importe = "";
                filasTemporales.add(a);
                // El cursor va al carné de la fila recién creada, sin teclado.
                filaEnfocarTemporal = filasTemporales.size() - 1;
                refrescar[0].run();
            }
        });
        agregar.setTextSize(13);
        agregar.setBackground(tarjeta(ACENTO_INVERSO, 0, 24, 0));
        agregar.setTextColor(Color.WHITE);
        agregar.setElevation(dp(3));
        agregar.setSingleLine(true);
        agregar.setMinWidth(0);
        agregar.setMinimumWidth(0);

        Button vaciar = boton("Vaciar lista", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (filasTemporales.isEmpty()) return;
                confirmarEliminar("Vaciar acreditación temporal",
                        "¿Eliminar las " + filasTemporales.size()
                                + " fila(s) de la acreditación temporal? No se guarda nada "
                                + "en la base de datos.", "SÍ, vaciar", new Runnable() {
                            @Override public void run() {
                                filasTemporales.clear();
                                refrescar[0].run();
                            }
                        });
            }
        });
        vaciar.setTextSize(13);
        vaciar.setBackground(tarjeta(BARRA, BORDE, 24, 1));
        vaciar.setTextColor(TEXTO_SUAVE);
        vaciar.setElevation(dp(1));
        vaciar.setSingleLine(true);
        vaciar.setMinWidth(0);
        vaciar.setMinimumWidth(0);
        // Dos píldoras una al lado de la otra: se leen como botones, no como pestañas.
        v.addView(conMargen(fila(agregar, vaciar), 12));

        Button zip = boton("Exportar acreditar_otros.zip (DBF v1)", new View.OnClickListener() {
            @Override public void onClick(View view) { exportarTemporalZip(); }
        });
        zip.setBackground(tarjeta(ACENTO_INVERSO, 0, 8, 0));
        zip.setTextColor(Color.WHITE);

        Button pdf = boton("Exportar PDF", new View.OnClickListener() {
            @Override public void onClick(View view) { pedirComentarioTemporal(); }
        });
        pdf.setBackground(tarjeta(BARRA, ACENTO, 8, 1));
        pdf.setTextColor(ACENTO);
        v.addView(conMargen(zip, 14));
        v.addView(conMargen(pdf, 10));
        v.addView(etiqueta("El PDF pedirá un comentario para el pie de firma. Si se deja en "
                + "blanco, la aplicación preguntará si desea emitir el comprobante sin "
                + "comentario.", 12, false));

        scroll.addView(v);
        contenido.addView(scroll);
        aplicarTecladoTemporal(scroll, v);
        refrescar[0].run();
    }

    /**
     * Reserva la altura del teclado al final de la acreditación temporal y sube
     * la fila que se está editando. Android 15 dibuja por debajo del teclado, así
     * que sin esto los últimos campos quedan tapados y no se pueden alcanzar.
     */
    private void aplicarTecladoTemporal(final ScrollView scroll, final LinearLayout cuerpo) {
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override public WindowInsets onApplyWindowInsets(View vista, WindowInsets insets) {
                int teclado;
                if (Build.VERSION.SDK_INT >= 30) {
                    teclado = insets.getInsets(WindowInsets.Type.ime()).bottom;
                } else {
                    teclado = Math.max(0, insets.getSystemWindowInsetBottom()
                            - insets.getStableInsetBottom());
                }
                int abajo = teclado > 0 ? teclado + dp(12) : 0;
                if (cuerpo.getPaddingBottom() != abajo) {
                    cuerpo.setPadding(cuerpo.getPaddingLeft(), cuerpo.getPaddingTop(),
                            cuerpo.getPaddingRight(), abajo);
                }
                if (teclado > 0) {
                    final View foco = getCurrentFocus();
                    if (foco != null) {
                        vista.post(new Runnable() {
                            @Override public void run() {
                                Rect r = new Rect(0, 0, foco.getWidth(), foco.getHeight());
                                foco.requestRectangleOnScreen(r, true);
                            }
                        });
                    }
                }
                return insets;
            }
        });
        scroll.requestApplyInsets();
    }

    // ------------------------------------------------------------------
    // Domiciliación de Tarjetas (DBF para el banco, 16 campos)
    // ------------------------------------------------------------------

    /** Pregunta qué tipo de domiciliación se va a realizar. */
    private void preguntarTipoDomiciliacion() {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);
        LinearLayout caja = cajaOpciones("DOMICILIACIÓN DE TARJETAS", "¿Qué desea domiciliar?",
                "Elija si va a domiciliar trabajadores registrados en la base de datos o "
                        + "personas que no están en ella (Otros).",
                ACENTO, "fa_credit_card");
        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("1. Domiciliar trabajadores en base de datos",
                drawableId("fa_users"), ACENTO_INVERSO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        mostrarDomiciliacionTarjetas();
                    }
                }));
        botones.addView(botonOpcion("2. Domiciliar Otros",
                drawableId("fa_user_plus"), ACENTO_INVERSO, new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        mostrarDomiciliacionOtros();
                    }
                }));
        botones.addView(botonOpcion("Cancelar", drawableId("fa_xmark"), BARRA, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    // ------------------------------------------------------------------
    // Domiciliación de Tarjetas · Otros (filas manuales, sin base de datos)
    // ------------------------------------------------------------------

    /** Pantalla de domiciliación para personas que no están en TRABAJADORES. */
    private void mostrarDomiciliacionOtros() {
        pantalla = 5;
        acreditacionRapida = false;
        ajustarTeclado(true);
        actualizarNav();
        contenido.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        final LinearLayout v = columna();

        LinearLayout cabecera = new LinearLayout(this);
        cabecera.setOrientation(LinearLayout.HORIZONTAL);
        cabecera.setGravity(Gravity.CENTER_VERTICAL);
        Button volver = boton("Volver", new View.OnClickListener() {
            @Override public void onClick(View view) {
                ocultarTeclado();
                preguntarTipoDomiciliacion();
            }
        });
        volver.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        volver.setTextColor(TEXTO);
        volver.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("fa_arrow_left"), TEXTO), null, null, null);
        volver.setCompoundDrawablePadding(dp(8));
        cabecera.addView(volver, new LinearLayout.LayoutParams(dp(110), dp(44)));
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTitulo.leftMargin = dp(12);
        lpTitulo.rightMargin = dp(66);
        cabecera.addView(etiqueta("Domiciliación · Otros", 20, true), lpTitulo);
        v.addView(cabecera);
        v.addView(etiqueta("Personas que no están en TRABAJADORES · no se guarda en la base de datos", 14, false));

        // Card acordeón con instrucciones (igual que Acreditación temporal)
        final LinearLayout acordeon = new LinearLayout(this);
        acordeon.setOrientation(LinearLayout.VERTICAL);
        acordeon.setBackground(tarjeta(BARRA, BORDE, 10, 1));
        final LinearLayout encabezadoAc = new LinearLayout(this);
        encabezadoAc.setOrientation(LinearLayout.HORIZONTAL);
        encabezadoAc.setGravity(Gravity.CENTER_VERTICAL);
        final TextView tituloAc = new TextView(this);
        tituloAc.setText("Instrucciones");
        tituloAc.setTextSize(13);
        tituloAc.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloAc.setTextColor(ACENTO);
        tituloAc.setPadding(dp(14), dp(10), dp(4), dp(10));
        encabezadoAc.addView(tituloAc, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final ImageView chevronAc = new ImageView(this);
        chevronAc.setImageResource(drawableId("fa_chevron_down"));
        chevronAc.setPadding(dp(4), dp(10), dp(14), dp(10));
        encabezadoAc.addView(chevronAc, new LinearLayout.LayoutParams(dp(30), dp(30)));
        acordeon.addView(encabezadoAc);
        final TextView cuerpoAc = new TextView(this);
        cuerpoAc.setText("Solo para personas que no están registradas en TRABAJADORES. Escriba el "
                + "Carné de Identidad, los Nombres, el 1er Apellido y el 2do Apellido de cada "
                + "persona, y agregue o elimine filas libremente. Al cerrar la aplicación esta "
                + "lista se pierde: antes de salir exporte el DBF o el PDF.");
        cuerpoAc.setTextSize(13);
        cuerpoAc.setTextColor(TEXTO_SUAVE);
        cuerpoAc.setLineSpacing(0, 1.35f);
        cuerpoAc.setPadding(dp(14), 0, dp(14), dp(12));
        cuerpoAc.setVisibility(View.GONE);
        acordeon.addView(cuerpoAc);
        encabezadoAc.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (cuerpoAc.getVisibility() == View.VISIBLE) {
                    cuerpoAc.setVisibility(View.GONE);
                    chevronAc.setRotation(0f);
                } else {
                    cuerpoAc.setVisibility(View.VISIBLE);
                    chevronAc.setRotation(180f);
                }
            }
        });
        v.addView(conMargen(acordeon, 10));

        final LinearLayout cajaFilas = new LinearLayout(this);
        cajaFilas.setOrientation(LinearLayout.VERTICAL);

        final TextView totalVista = etiqueta("", 15, true);
        totalVista.setGravity(Gravity.RIGHT);
        totalVista.setTextColor(ACENTO);
        totalVista.setPadding(0, dp(6), dp(4), dp(6));

        final Runnable[] refrescar = new Runnable[1];
        refrescar[0] = new Runnable() {
            @Override public void run() {
                pintarFilasDomiciliacionOtros(cajaFilas, totalVista, refrescar[0]);
            }
        };

        LinearLayout tabla = new LinearLayout(this);
        tabla.setOrientation(LinearLayout.VERTICAL);
        tabla.setBackground(tarjeta(PANEL, BORDE, 10, 1));
        tabla.setPadding(dp(6), dp(6), dp(6), dp(6));
        LinearLayout cabeceraTabla = new LinearLayout(this);
        cabeceraTabla.setOrientation(LinearLayout.HORIZONTAL);
        cabeceraTabla.setGravity(Gravity.CENTER_VERTICAL);
        cabeceraTabla.setPadding(dp(2), 0, dp(2), dp(6));
        cabeceraTabla.addView(celdaTabla("No.", true, 11f), new LinearLayout.LayoutParams(
                dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));
        cabeceraTabla.addView(celdaTabla("Carné", true, 11f), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.6f));
        cabeceraTabla.addView(celdaTabla("Nombres", true, 11f), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.8f));
        cabeceraTabla.addView(celdaTabla("1er Apell.", true, 11f), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));
        cabeceraTabla.addView(celdaTabla("2do Apell.", true, 11f), new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f));
        cabeceraTabla.addView(new View(this), new LinearLayout.LayoutParams(dp(44), 1));
        tabla.addView(cabeceraTabla);
        tabla.addView(cajaFilas);
        v.addView(conMargen(tabla, 8));
        v.addView(totalVista);

        Button agregar = boton("+ Agregar fila", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (!validarFilasDomiciliacionOtros(false)) return;
                Trabajador t = new Trabajador();
                t.ci = "";
                t.nombre = "";
                t.apellido1 = "";
                t.apellido2 = "";
                filasDomiciliacionOtros.add(t);
                filaEnfocarDomOtros = filasDomiciliacionOtros.size() - 1;
                refrescar[0].run();
            }
        });
        agregar.setTextSize(13);
        agregar.setBackground(tarjeta(ACENTO_INVERSO, 0, 24, 0));
        agregar.setTextColor(Color.WHITE);
        agregar.setElevation(dp(3));
        agregar.setSingleLine(true);
        agregar.setMinWidth(0);
        agregar.setMinimumWidth(0);

        Button vaciar = boton("Vaciar lista", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (filasDomiciliacionOtros.isEmpty()) return;
                confirmarEliminar("Vaciar domiciliación · Otros",
                        "¿Eliminar las " + filasDomiciliacionOtros.size()
                                + " fila(s) de la domiciliación de otros? No se guarda nada "
                                + "en la base de datos.", "SÍ, vaciar", new Runnable() {
                            @Override public void run() {
                                filasDomiciliacionOtros.clear();
                                refrescar[0].run();
                            }
                        });
            }
        });
        vaciar.setTextSize(13);
        vaciar.setBackground(tarjeta(BARRA, BORDE, 24, 1));
        vaciar.setTextColor(TEXTO_SUAVE);
        vaciar.setElevation(dp(1));
        vaciar.setSingleLine(true);
        vaciar.setMinWidth(0);
        vaciar.setMinimumWidth(0);
        v.addView(conMargen(fila(agregar, vaciar), 12));

        Button dbf = boton("Exportar DBF (domiciliación otros)", new View.OnClickListener() {
            @Override public void onClick(View view) { exportarDomiciliacionOtrosDbf(); }
        });
        dbf.setBackground(tarjeta(ACENTO_INVERSO, 0, 8, 0));
        dbf.setTextColor(Color.WHITE);

        Button pdf = boton("Exportar PDF", new View.OnClickListener() {
            @Override public void onClick(View view) { exportarDomiciliacionOtrosPdf(); }
        });
        pdf.setBackground(tarjeta(BARRA, ACENTO, 8, 1));
        pdf.setTextColor(ACENTO);
        v.addView(conMargen(dbf, 14));
        v.addView(conMargen(pdf, 10));
        v.addView(etiqueta("El DBF se guarda como domiciliacion_otros_ddmmaa_hhmmssam|pm.dbf "
                + "y su código CRC en un archivo con el mismo nombre (.txt).", 12, false));

        scroll.addView(v);
        contenido.addView(scroll);
        aplicarTecladoTemporal(scroll, v);
        refrescar[0].run();
    }

    /** Pinta las filas editables de «Domiciliar Otros» y actualiza el contador. */
    private void pintarFilasDomiciliacionOtros(final LinearLayout caja, final TextView totalVista,
                                               final Runnable refrescar) {
        caja.removeAllViews();
        if (filasDomiciliacionOtros.isEmpty()) {
            TextView vacio = etiqueta("Sin filas todavía. Pulse «Agregar fila» para comenzar.",
                    13, false);
            vacio.setGravity(Gravity.CENTER);
            vacio.setPadding(0, dp(16), 0, dp(16));
            caja.addView(vacio);
        }
        for (int i = 0; i < filasDomiciliacionOtros.size(); i++) {
            final Trabajador t = filasDomiciliacionOtros.get(i);
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            fila.setPadding(0, dp(4), 0, dp(4));

            TextView numero = celdaTabla(String.valueOf(i + 1), false, 12f);
            numero.setGravity(Gravity.CENTER);
            fila.addView(numero, new LinearLayout.LayoutParams(
                    dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));

            final EditText ci = campoTabla("Carné", t.ci, 11, "0123456789");
            final EditText nombre = campoTabla("Nombres", capitalizarNombre(t.nombre), 60, null);
            final EditText ap1 = campoTabla("1er Apell.", capitalizarNombre(t.apellido1), 60, null);
            final EditText ap2 = campoTabla("2do Apell.", capitalizarNombre(t.apellido2), 60, null);

            aplicarCapitalizacion(nombre);
            aplicarCapitalizacion(ap1);
            aplicarCapitalizacion(ap2);

            ci.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void onTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    t.ci = s.toString();
                    int dup = filaDuplicadaDomOtros(t);
                    if (dup >= 0) ci.setError("Carné repetido en la fila " + (dup + 1));
                    else ci.setError(null);
                }
            });
            nombre.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void onTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    t.nombre = capitalizarNombre(s.toString());
                }
            });
            ap1.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void onTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    t.apellido1 = capitalizarNombre(s.toString());
                }
            });
            ap2.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void onTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    t.apellido2 = capitalizarNombre(s.toString());
                }
            });

            int dupInicial = filaDuplicadaDomOtros(t);
            if (dupInicial >= 0) ci.setError("Carné repetido en la fila " + (dupInicial + 1));

            LinearLayout.LayoutParams lpCi = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.6f);
            lpCi.rightMargin = dp(3);
            fila.addView(ci, lpCi);
            LinearLayout.LayoutParams lpNombre = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.8f);
            lpNombre.rightMargin = dp(3);
            fila.addView(nombre, lpNombre);
            LinearLayout.LayoutParams lpAp1 = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f);
            lpAp1.rightMargin = dp(3);
            fila.addView(ap1, lpAp1);
            LinearLayout.LayoutParams lpAp2 = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.5f);
            lpAp2.rightMargin = dp(3);
            fila.addView(ap2, lpAp2);

            ImageButton borrar = new ImageButton(this);
            borrar.setImageResource(drawableId("fa_trash"));
            borrar.setColorFilter(0xFFFF6B75);
            borrar.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FF6B75),
                    tarjeta(BARRA, BORDE, 8, 1), null));
            borrar.setPadding(dp(10), dp(10), dp(10), dp(10));
            borrar.setScaleType(ImageView.ScaleType.FIT_CENTER);
            final int numeroFila = i + 1;
            borrar.setContentDescription("Eliminar fila " + numeroFila);
            borrar.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    if (filaDomiciliacionOtrosVacia(t)) {
                        filasDomiciliacionOtros.remove(t);
                        refrescar.run();
                        return;
                    }
                    confirmarEliminar("Eliminar la fila " + numeroFila,
                            "¿Eliminar la fila " + numeroFila + " de la domiciliación de otros? "
                                    + "Esta acción no se puede deshacer y la lista no se guarda "
                                    + "en la base de datos.",
                            "SÍ, eliminar", new Runnable() {
                                @Override public void run() {
                                    filasDomiciliacionOtros.remove(t);
                                    refrescar.run();
                                }
                            });
                }
            });
            fila.addView(borrar, new LinearLayout.LayoutParams(dp(44), dp(44)));
            caja.addView(fila);
            if (i == filaEnfocarDomOtros) {
                filaEnfocarDomOtros = -1;
                caja.post(new Runnable() {
                    @Override public void run() {
                        ci.requestFocus();
                        ci.setSelection(ci.getText().length());
                        InputMethodManager teclado = (InputMethodManager)
                                getSystemService(INPUT_METHOD_SERVICE);
                        if (teclado != null) {
                            teclado.hideSoftInputFromWindow(ci.getWindowToken(), 0);
                        }
                    }
                });
            }
        }
        totalVista.setText("REGISTROS: " + filasDomiciliacionOtros.size());
    }

    private boolean filaDomiciliacionOtrosVacia(Trabajador t) {
        if (t == null) return true;
        return vacio(t.ci) && vacio(t.nombre) && vacio(t.apellido1) && vacio(t.apellido2);
    }

    /** Índice de otra fila de «Otros» con el mismo Carné, o -1. */
    private int filaDuplicadaDomOtros(Trabajador actual) {
        if (actual == null || vacio(actual.ci)) return -1;
        String valor = actual.ci.trim();
        for (int i = 0; i < filasDomiciliacionOtros.size(); i++) {
            Trabajador otra = filasDomiciliacionOtros.get(i);
            if (otra == actual) continue;
            if (!vacio(otra.ci) && otra.ci.trim().equals(valor)) return i;
        }
        return -1;
    }

    /**
     * Valida las filas manuales de «Domiciliar Otros». Si exigirFilas es false
     * (al agregar una fila nueva) permite que la lista esté vacía.
     */
    private boolean validarFilasDomiciliacionOtros(boolean exigirFilas) {
        if (filasDomiciliacionOtros.isEmpty()) {
            if (exigirFilas) {
                aviso("Agregue al menos una fila a la domiciliación de otros");
                return false;
            }
            return true;
        }
        for (int i = 0; i < filasDomiciliacionOtros.size(); i++) {
            Trabajador t = filasDomiciliacionOtros.get(i);
            String ci = t.ci == null ? "" : t.ci.trim();
            String nombre = t.nombre == null ? "" : t.nombre.trim();
            String ap1 = t.apellido1 == null ? "" : t.apellido1.trim();
            String ap2 = t.apellido2 == null ? "" : t.apellido2.trim();
            int fila = i + 1;
            if (ci.isEmpty() || nombre.isEmpty() || ap1.isEmpty() || ap2.isEmpty()) {
                avisoModal("DOMICILIACIÓN · OTROS", "Fila " + fila + " incompleta",
                        "Fila " + fila + ": complete el Carné, los Nombres, el 1er Apellido "
                                + "y el 2do Apellido, o elimine la fila.");
                return false;
            }
            for (int j = 0; j < i; j++) {
                Trabajador anterior = filasDomiciliacionOtros.get(j);
                String ciAnterior = anterior.ci == null ? "" : anterior.ci.trim();
                if (ci.equals(ciAnterior)) {
                    avisoModal("DOMICILIACIÓN · OTROS", "Carné repetido",
                            "Fila " + fila + ": el Carné " + ci + " ya está en la fila "
                                    + (j + 1) + ". No pueden repetirse Carnés.");
                    return false;
                }
            }
            t.ci = ci;
            t.nombre = capitalizarNombre(nombre);
            t.apellido1 = capitalizarNombre(ap1);
            t.apellido2 = capitalizarNombre(ap2);
            List<String> errs = Domiciliacion.validar(t);
            if (!errs.isEmpty()) {
                avisoModal("DOMICILIACIÓN · OTROS", "Fila " + fila + " · Datos",
                        "Fila " + fila + ": " + TextUtils.join(" · ", errs));
                return false;
            }
        }
        return true;
    }

    private void exportarDomiciliacionOtrosDbf() {
        if (!validarFilasDomiciliacionOtros(true)) return;
        try {
            byte[] dbf = Domiciliacion.generarDbf(filasDomiciliacionOtros);
            String nombre = "domiciliacion_otros_" + Exporters.sufijoFechaHora() + ".dbf";
            Exporters.guardar(this, nombre, dbf);
            solicitarGuardado(nombre, dbf,
                    "DBF de domiciliación de otros (" + filasDomiciliacionOtros.size()
                            + " registro(s))", true);
        } catch (Exception e) {
            aviso("Error al generar: " + e.getMessage());
        }
    }

    private void exportarDomiciliacionOtrosPdf() {
        if (!validarFilasDomiciliacionOtros(true)) return;
        try {
            byte[] pdf = Exporters.generarFichaTrabajadoresPdf(this, filasDomiciliacionOtros,
                    "Ficha Datos - Domiciliación Otros");
            String nombre = "domiciliacion_otros_" + Exporters.sufijoFechaHora() + ".pdf";
            Exporters.guardar(this, nombre, pdf);
            solicitarGuardado(nombre, pdf, "PDF de domiciliación de otros");
        } catch (Exception e) {
            aviso("Error al generar el PDF: " + e.getMessage());
        }
    }

    /** Pantalla de domiciliación de tarjetas: selecciona trabajadores y genera el DBF. */
    private void mostrarDomiciliacionTarjetas() {
        pantalla = 4;
        acreditacionRapida = false;
        ajustarTeclado(false);
        seleccionandoAcreditaciones = false;
        seleccionAcreditaciones.clear();
        actualizarNav();
        contenido.removeAllViews();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        final LinearLayout v = columna();

        v.addView(etiqueta("Domiciliación de Tarjetas", 20, true));
        v.addView(etiqueta("Selecciona trabajadores y genera el archivo DBF para el banco", 14, false));

        // Card acordeón con instrucciones
        final LinearLayout acordeon = new LinearLayout(this);
        acordeon.setOrientation(LinearLayout.VERTICAL);
        acordeon.setBackground(tarjeta(BARRA, BORDE, 10, 1));
        final LinearLayout encabezadoAc = new LinearLayout(this);
        encabezadoAc.setOrientation(LinearLayout.HORIZONTAL);
        encabezadoAc.setGravity(Gravity.CENTER_VERTICAL);
        final TextView tituloAc = new TextView(this);
        tituloAc.setText("Instrucciones");
        tituloAc.setTextSize(13);
        tituloAc.setTypeface(null, android.graphics.Typeface.BOLD);
        tituloAc.setTextColor(ACENTO);
        tituloAc.setPadding(dp(14), dp(10), dp(4), dp(10));
        encabezadoAc.addView(tituloAc, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        final ImageView chevronAc = new ImageView(this);
        chevronAc.setImageResource(drawableId("fa_chevron_down"));
        chevronAc.setPadding(dp(4), dp(10), dp(14), dp(10));
        encabezadoAc.addView(chevronAc, new LinearLayout.LayoutParams(dp(30), dp(30)));
        acordeon.addView(encabezadoAc);
        final TextView cuerpoAc = new TextView(this);
        cuerpoAc.setText("Selecciona los trabajadores cuyos datos se enviarán al banco para domiciliar "
                + "sus salarios. Solo se exportan los 5 primeros campos del DBF (CI, nombre y "
                + "apellidos ajustados); el resto queda vacío para que el banco los complete. "
                + "Los datos deben cumplir: CI de 11 dígitos con fecha de nacimiento real, "
                + "nombre y apellidos de 3 o mas caracteres.");
        cuerpoAc.setTextSize(13);
        cuerpoAc.setTextColor(TEXTO_SUAVE);
        cuerpoAc.setLineSpacing(0, 1.35f);
        cuerpoAc.setPadding(dp(14), 0, dp(14), dp(12));
        cuerpoAc.setVisibility(View.GONE);
        acordeon.addView(cuerpoAc);
        encabezadoAc.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (cuerpoAc.getVisibility() == View.VISIBLE) {
                    cuerpoAc.setVisibility(View.GONE);
                    chevronAc.setRotation(0f);
                } else {
                    cuerpoAc.setVisibility(View.VISIBLE);
                    chevronAc.setRotation(180f);
                }
            }
        });
        v.addView(conMargen(acordeon, 10));

        // Resumen
        final TextView txtListos = new TextView(this);
        final TextView txtIncompletos = new TextView(this);
        final TextView txtConCuenta = new TextView(this);
        final TextView txtSinCuenta = new TextView(this);
        final TextView txtTotal = new TextView(this);
        final TextView txtSeleccionados = new TextView(this);

        LinearLayout filaResumen = new LinearLayout(this);
        filaResumen.setOrientation(LinearLayout.HORIZONTAL);
        filaResumen.setWeightSum(4);
        filaResumen.addView(tarjetaResumenDom("Listos", txtListos, ACENTO),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        filaResumen.addView(tarjetaResumenDom("Incompletos", txtIncompletos, BS_DANGER),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        filaResumen.addView(tarjetaResumenDom("Con cuenta", txtConCuenta, 0xFFC084FC),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        filaResumen.addView(tarjetaResumenDom("Sin cuenta", txtSinCuenta, 0xFFFBBF24),
                new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        v.addView(conMargen(filaResumen, 8));

        final Runnable[] refrescar = new Runnable[1];

        // Búsqueda
        final EditText buscar = campo("Buscar por CI, nombre, apellido o cuenta", 0, null, busquedaDomiciliacion);
        buscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
            @Override public void afterTextChanged(Editable s) {
                busquedaDomiciliacion = s.toString();
                refrescar[0].run();
            }
        });
        v.addView(conMargen(buscar, 8));

        // Filtros en dos dropdowns lado a lado
        LinearLayout filaFiltros = new LinearLayout(this);
        filaFiltros.setOrientation(LinearLayout.HORIZONTAL);
        filaFiltros.setWeightSum(2);

        final Spinner spDatos = new Spinner(this);
        String[] opDatos = new String[]{"Datos: Todos", "Solo listos", "Con inconsistencias"};
        ArrayAdapter<String> adDatos = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, opDatos);
        adDatos.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spDatos.setAdapter(adDatos);
        spDatos.setSelection(filtroDatosDomiciliacion);
        spDatos.setBackgroundColor(Color.TRANSPARENT);
        spDatos.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (filtroDatosDomiciliacion != position) {
                    filtroDatosDomiciliacion = position;
                    mostrarDomiciliacionTarjetas();
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        LinearLayout contD = new LinearLayout(this);
        contD.setOrientation(LinearLayout.HORIZONTAL);
        contD.setGravity(Gravity.CENTER_VERTICAL);
        contD.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        contD.setPadding(dp(8), 0, dp(4), 0);
        contD.addView(spDatos, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView flechaD = new ImageView(this);
        flechaD.setImageResource(drawableId("fa_chevron_down"));
        flechaD.setPadding(0, 0, dp(4), 0);
        contD.addView(flechaD, new LinearLayout.LayoutParams(dp(18), dp(18)));
        LinearLayout.LayoutParams lpD = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lpD.rightMargin = dp(4);
        filaFiltros.addView(contD, lpD);

        final Spinner spCuenta = new Spinner(this);
        String[] opCuenta = new String[]{"Cuenta: Todas", "Con cuenta", "Sin cuenta"};
        ArrayAdapter<String> adCuenta = new ArrayAdapter<String>(this,
                android.R.layout.simple_spinner_item, opCuenta);
        adCuenta.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCuenta.setAdapter(adCuenta);
        spCuenta.setSelection(filtroCuentaDomiciliacion);
        spCuenta.setBackgroundColor(Color.TRANSPARENT);
        spCuenta.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if (filtroCuentaDomiciliacion != position) {
                    filtroCuentaDomiciliacion = position;
                    mostrarDomiciliacionTarjetas();
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        LinearLayout contC = new LinearLayout(this);
        contC.setOrientation(LinearLayout.HORIZONTAL);
        contC.setGravity(Gravity.CENTER_VERTICAL);
        contC.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        contC.setPadding(dp(8), 0, dp(4), 0);
        contC.addView(spCuenta, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
        ImageView flechaC = new ImageView(this);
        flechaC.setImageResource(drawableId("fa_chevron_down"));
        flechaC.setPadding(0, 0, dp(4), 0);
        contC.addView(flechaC, new LinearLayout.LayoutParams(dp(18), dp(18)));
        LinearLayout.LayoutParams lpC = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        filaFiltros.addView(contC, lpC);

        v.addView(conMargen(filaFiltros, 8));

        // Lista
        final LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        v.addView(lista);

        // Acciones
        txtSeleccionados.setText("Seleccionados: 0");
        txtSeleccionados.setTextSize(13);
        txtSeleccionados.setTextColor(ACENTO);
        txtSeleccionados.setPadding(0, dp(8), 0, dp(4));
        v.addView(txtSeleccionados);

        Button marcarTodos = boton("Marcar todos los visibles", new View.OnClickListener() {
            @Override public void onClick(View view) {
                String b = busquedaDomiciliacion.trim().toLowerCase();
                for (Trabajador t : db.listaTrabajadores("")) {
                    if (!Domiciliacion.validar(t).isEmpty()) continue;
                    boolean tieneCuenta = t.cuenta != null && !t.cuenta.trim().isEmpty();
                    if (filtroDatosDomiciliacion == 1) { }
                    if (filtroDatosDomiciliacion == 2) continue;
                    if (filtroCuentaDomiciliacion == 1 && !tieneCuenta) continue;
                    if (filtroCuentaDomiciliacion == 2 && tieneCuenta) continue;
                    String hay = (t.ci + " " + t.nombre + " " + t.apellido1 + " " + t.apellido2 + " " + (t.cuenta == null ? "" : t.cuenta)).toLowerCase();
                    if (!b.isEmpty() && !hay.contains(b)) continue;
                    seleccionDomiciliacion.add(t.id);
                }
                refrescar[0].run();
            }
        });
        marcarTodos.setBackground(tarjeta(ACENTO_INVERSO, 0, 8, 0));
        marcarTodos.setTextColor(Color.WHITE);

        Button quitar = boton("Quitar selección", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionDomiciliacion.clear();
                refrescar[0].run();
            }
        });
        quitar.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        quitar.setTextColor(TEXTO_SUAVE);
        v.addView(conMargen(fila(marcarTodos, quitar), 8));

        Button plantilla = boton("DBF Vacía", new View.OnClickListener() {
            @Override public void onClick(View view) {
                try {
                    byte[] dbf = Domiciliacion.generarDbf(new ArrayList<Trabajador>());
                    String nombre = "domiciliacion_plantilla.dbf";
                    Exporters.guardar(MainActivity.this, nombre, dbf);
                    solicitarGuardado(nombre, dbf, "Plantilla DBF vacía de domiciliación", true);
                } catch (Exception e) { aviso("Error: " + e.getMessage()); }
            }
        });
        plantilla.setBackground(tarjeta(BARRA, ACENTO, 8, 1));
        plantilla.setTextColor(ACENTO);
        plantilla.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_print")), null, null, null);

        Button pdfDom = boton("Reporte PDF", new View.OnClickListener() {
            @Override public void onClick(View view) {
                List<Trabajador> sel = new ArrayList<Trabajador>();
                for (Trabajador t : db.listaTrabajadores("")) {
                    if (seleccionDomiciliacion.contains(t.id)) sel.add(t);
                }
                if (sel.isEmpty()) { aviso("Seleccione al menos un trabajador"); return; }
                try {
                    byte[] pdf = Exporters.generarFichaTrabajadoresPdf(MainActivity.this, sel,
                            "Ficha Datos - Domiciliación Trabajadores");
                    lanzarImpresion(pdf, "domiciliacion_tarjetas.pdf", "Ficha Datos - Domiciliación Trabajadores");
                } catch (IOException e) { aviso("Error al generar el PDF: " + e.getMessage()); }
            }
        });
        pdfDom.setBackground(tarjeta(BARRA, ACENTO, 8, 1));
        pdfDom.setTextColor(ACENTO);
        pdfDom.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_print")), null, null, null);

        Button generar = boton("Generar base de datos (DBF)", new View.OnClickListener() {
            @Override public void onClick(View view) {
                List<Trabajador> sel = new ArrayList<Trabajador>();
                for (Trabajador t : db.listaTrabajadores("")) {
                    if (seleccionDomiciliacion.contains(t.id)) sel.add(t);
                }
                if (sel.isEmpty()) { aviso("Seleccione al menos un trabajador"); return; }
                try {
                    byte[] dbf = Domiciliacion.generarDbf(sel);
                    String nombre = "domiciliacion_tarjetas_" + Exporters.sufijoFechaHora() + ".dbf";
                    Exporters.guardar(MainActivity.this, nombre, dbf);
                    solicitarGuardado(nombre, dbf,
                            "DBF de domiciliación de tarjetas (" + sel.size() + " registro(s))", true);
                } catch (Exception e) { aviso("Error al generar: " + e.getMessage()); }
            }
        });
        generar.setBackground(tarjeta(ACENTO_INVERSO, 0, 8, 0));
        generar.setTextColor(Color.WHITE);
        v.addView(conMargen(fila(plantilla, pdfDom), 10));
        v.addView(conMargen(generar, 10));

        scroll.addView(v);
        contenido.addView(scroll);

        refrescar[0] = new Runnable() {
            @Override public void run() {
                List<Trabajador> todos = db.listaTrabajadores("");
                // filtrar
                String b = busquedaDomiciliacion.trim().toLowerCase();
                List<Trabajador> filtrados = new ArrayList<Trabajador>();
                int listos = 0, incompletos = 0, conCuenta = 0, sinCuenta = 0;
                for (Trabajador t : todos) {
                    List<String> errs = Domiciliacion.validar(t);
                    boolean valido = errs.isEmpty();
                    if (valido) listos++; else incompletos++;
                    boolean tieneCuenta = t.cuenta != null && !t.cuenta.trim().isEmpty();
                    if (tieneCuenta) conCuenta++; else sinCuenta++;
                    // search
                    String hay = (t.ci + " " + t.nombre + " " + t.apellido1 + " "
                            + t.apellido2 + " " + (t.cuenta == null ? "" : t.cuenta)).toLowerCase();
                    if (!b.isEmpty() && !hay.contains(b)) continue;
                    // datos filter
                    if (filtroDatosDomiciliacion == 1 && !valido) continue;
                    if (filtroDatosDomiciliacion == 2 && valido) continue;
                    // cuenta filter
                    if (filtroCuentaDomiciliacion == 1 && !tieneCuenta) continue;
                    if (filtroCuentaDomiciliacion == 2 && tieneCuenta) continue;
                    filtrados.add(t);
                }
                // sort by apellido, nombre
                java.util.Collections.sort(filtrados, new java.util.Comparator<Trabajador>() {
                    @Override public int compare(Trabajador a, Trabajador b) {
                        int c = (a.apellido1 == null ? "" : a.apellido1).compareToIgnoreCase(b.apellido1 == null ? "" : b.apellido1);
                        if (c != 0) return c;
                        c = (a.nombre == null ? "" : a.nombre).compareToIgnoreCase(b.nombre == null ? "" : b.nombre);
                        return c;
                    }
                });
                txtListos.setText(String.valueOf(listos));
                txtIncompletos.setText(String.valueOf(incompletos));
                txtConCuenta.setText(String.valueOf(conCuenta));
                txtSinCuenta.setText(String.valueOf(sinCuenta));
                txtTotal.setText("Total: " + todos.size());
                txtSeleccionados.setText("Seleccionados: " + seleccionDomiciliacion.size());

                lista.removeAllViews();
                for (Trabajador t : filtrados) {
                    final Trabajador tt = t;
                    List<String> errs = Domiciliacion.validar(t);
                    boolean valido = errs.isEmpty();
                    boolean sel = seleccionDomiciliacion.contains(t.id);

                    final LinearLayout card = new LinearLayout(MainActivity.this);
                    card.setOrientation(LinearLayout.VERTICAL);
                    card.setBackground(tarjeta(sel ? ACENTO_INVERSO : PANEL, sel ? 0 : BORDE, 10, sel ? 0 : 1));
                    card.setPadding(dp(12), dp(10), dp(12), dp(10));
                    LinearLayout.LayoutParams lpCard = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    lpCard.bottomMargin = dp(8);
                    card.setLayoutParams(lpCard);

                    LinearLayout filaTop = new LinearLayout(MainActivity.this);
                    filaTop.setOrientation(LinearLayout.HORIZONTAL);
                    filaTop.setGravity(Gravity.CENTER_VERTICAL);
                    CheckBox chk = new CheckBox(MainActivity.this);
                    chk.setChecked(sel);
                    chk.setEnabled(valido);
                    chk.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
                        @Override public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                            if (isChecked) seleccionDomiciliacion.add(tt.id);
                            else seleccionDomiciliacion.remove(tt.id);
                            // Se repinta la lista: las filas marcadas usan texto blanco
                            // para que resalte sobre el fondo de acento.
                            refrescar[0].run();
                        }
                    });
                    filaTop.addView(chk, new LinearLayout.LayoutParams(dp(32), ViewGroup.LayoutParams.WRAP_CONTENT));
                    TextView nombre = new TextView(MainActivity.this);
                    nombre.setText((t.nombre == null ? "" : t.nombre) + " "
                            + (t.apellido1 == null ? "" : t.apellido1) + " "
                            + (t.apellido2 == null ? "" : t.apellido2));
                    nombre.setTextSize(14);
                    nombre.setTypeface(null, android.graphics.Typeface.BOLD);
                    nombre.setTextColor(sel ? Color.WHITE : (valido ? TEXTO : TEXTO_SUAVE));
                    filaTop.addView(nombre, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1));
                    TextView badge = new TextView(MainActivity.this);
                    badge.setText(valido ? "Listo" : "Incompleto");
                    badge.setTextSize(10);
                    badge.setTypeface(null, android.graphics.Typeface.BOLD);
                    badge.setTextColor(Color.WHITE);
                    badge.setPadding(dp(8), dp(2), dp(8), dp(2));
                    badge.setBackground(tarjeta(valido ? ACENTO : BS_DANGER, 0, 12, 0));
                    filaTop.addView(badge);
                    card.addView(filaTop);

                    TextView ci = new TextView(MainActivity.this);
                    ci.setText("CI: " + (t.ci == null ? "" : t.ci));
                    ci.setTextSize(12);
                    ci.setTextColor(sel ? Color.WHITE : TEXTO_SUAVE);
                    ci.setPadding(dp(32), dp(2), 0, 0);
                    card.addView(ci);

                    // DBF preview
                    try {
                        Domiciliacion.Registro reg = Domiciliacion.preparar(t);
                        TextView dbf = new TextView(MainActivity.this);
                        dbf.setText("DBF · NOMBRE: " + reg.valores[1] + "  ·  NOMB_APELL: " + reg.valores[4]);
                        dbf.setTextSize(11);
                        dbf.setTypeface(android.graphics.Typeface.MONOSPACE);
                        dbf.setTextColor(sel ? Color.WHITE : 0xFF34D399);
                        dbf.setPadding(dp(32), dp(2), 0, dp(4));
                        card.addView(dbf);
                    } catch (Exception ignored) { }

                    if (!valido) {
                        TextView err = new TextView(MainActivity.this);
                        err.setText("• " + TextUtils.join(" · ", errs));
                        err.setTextSize(11);
                        err.setTextColor(0xFFF87171);
                        err.setPadding(dp(32), dp(2), 0, 0);
                        card.addView(err);
                    }

                    // tap card to show full DBF detail
                    card.setOnClickListener(new View.OnClickListener() {
                        @Override public void onClick(View view) {
                            mostrarDetalleDbf(tt);
                        }
                    });

                    lista.addView(card);
                }
                if (filtrados.isEmpty()) {
                    TextView vacio = new TextView(MainActivity.this);
                    vacio.setText("Sin resultados con los filtros aplicados.");
                    vacio.setTextSize(13);
                    vacio.setTextColor(TEXTO_SUAVE);
                    vacio.setGravity(Gravity.CENTER);
                    vacio.setPadding(0, dp(20), 0, dp(20));
                    lista.addView(vacio);
                }
            }
        };
        refrescar[0].run();
    }

    private LinearLayout tarjetaResumenDom(String titulo, TextView valor, int color) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(tarjeta(PANEL, BORDE, 8, 1));
        c.setPadding(dp(8), dp(6), dp(8), dp(6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1);
        lp.rightMargin = dp(4);
        c.setLayoutParams(lp);
        TextView t = new TextView(this);
        t.setText(titulo);
        t.setTextSize(10);
        t.setTextColor(TEXTO_SUAVE);
        c.addView(t);
        valor.setTextSize(18);
        valor.setTypeface(null, android.graphics.Typeface.BOLD);
        valor.setTextColor(color);
        c.addView(valor);
        return c;
    }

    private Button botonFiltroDom(String texto, boolean activo) {
        Button b = new Button(this);
        b.setText(texto);
        b.setTextSize(11);
        b.setAllCaps(false);
        b.setBackground(tarjeta(activo ? ACENTO_INVERSO : BARRA, activo ? 0 : BORDE, 8, activo ? 0 : 1));
        b.setTextColor(activo ? Color.WHITE : TEXTO_SUAVE);
        b.setPadding(dp(4), dp(6), dp(4), dp(6));
        return b;
    }

    /** Muestra el detalle completo del registro DBF de un trabajador. */
    private void mostrarDetalleDbf(Trabajador t) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);
        LinearLayout caja = cajaOpciones("DBF DOMICILIACIÓN", "Registro del trabajador",
                (t.nombre == null ? "" : t.nombre) + " " + (t.apellido1 == null ? "" : t.apellido1)
                        + " " + (t.apellido2 == null ? "" : t.apellido2),
                ACENTO, "fa_credit_card");
        Domiciliacion.Registro reg = Domiciliacion.preparar(t);
        for (int i = 0; i < Domiciliacion.CAMPOS.length; i++) {
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setPadding(0, dp(2), 0, dp(2));
            TextView k = new TextView(this);
            k.setText(Domiciliacion.CAMPOS[i] + " (" + Domiciliacion.ANCHOS[i] + ")");
            k.setTextSize(11);
            k.setTypeface(android.graphics.Typeface.MONOSPACE);
            k.setTextColor(TEXTO_SUAVE);
            k.setLayoutParams(new LinearLayout.LayoutParams(dp(150), ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView val = new TextView(this);
            val.setText("\"" + reg.valores[i] + "\"");
            val.setTextSize(11);
            val.setTypeface(android.graphics.Typeface.MONOSPACE);
            val.setTextColor(0xFF34D399);
            fila.addView(k);
            fila.addView(val);
            caja.addView(fila);
        }
        List<String> errs = Domiciliacion.validar(t);
        if (!errs.isEmpty()) {
            TextView e = new TextView(this);
            e.setText("Inconsistencias: " + TextUtils.join(" · ", errs));
            e.setTextSize(12);
            e.setTextColor(0xFFF87171);
            e.setPadding(0, dp(8), 0, 0);
            caja.addView(e);
        }
        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("Cerrar", drawableId("fa_xmark"), BARRA, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    /** Pinta las filas editables de la acreditación temporal y recalcula el total. */
    private void pintarFilasTemporales(final LinearLayout caja, final TextView totalVista,
                                       final Runnable refrescar) {
        caja.removeAllViews();
        if (filasTemporales.isEmpty()) {
            TextView vacio = etiqueta("Sin filas todavía. Pulse «Agregar fila» para comenzar.",
                    13, false);
            vacio.setGravity(Gravity.CENTER);
            vacio.setPadding(0, dp(16), 0, dp(16));
            caja.addView(vacio);
        }
        for (int i = 0; i < filasTemporales.size(); i++) {
            final Acreditacion a = filasTemporales.get(i);
            LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            fila.setPadding(0, dp(4), 0, dp(4));

            TextView numero = celdaTabla(String.valueOf(i + 1), false, 12f);
            numero.setGravity(Gravity.CENTER);
            fila.addView(numero, new LinearLayout.LayoutParams(
                    dp(24), ViewGroup.LayoutParams.WRAP_CONTENT));

            final EditText ci = campoTabla("Carné", a.ci, 11, "0123456789");
            final EditText cuenta = campoTabla("Cuenta", a.cuenta, 16, "0123456789");
            final EditText importe = campoTabla("Importe", a.importe, 20, "0123456789.");

            ci.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void onTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    a.ci = s.toString();
                    int dup = filaDuplicadaTemporal(a, true);
                    if (dup >= 0) ci.setError("Carné repetido en la fila " + (dup + 1));
                    else ci.setError(null);
                }
            });
            cuenta.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void onTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    a.cuenta = s.toString();
                    int dup = filaDuplicadaTemporal(a, false);
                    if (dup >= 0) cuenta.setError("Cuenta repetida en la fila " + (dup + 1));
                    else cuenta.setError(null);
                }
            });
            importe.addTextChangedListener(new TextWatcher() {
                @Override public void beforeTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void onTextChanged(CharSequence s, int x, int y, int z) { }
                @Override public void afterTextChanged(android.text.Editable s) {
                    a.importe = s.toString();
                    totalVista.setText("TOTAL: " + Exporters.importe2(
                            Exporters.total(filasTemporales).toPlainString()));
                }
            });

            int dupCiInicial = filaDuplicadaTemporal(a, true);
            if (dupCiInicial >= 0) ci.setError("Carné repetido en la fila " + (dupCiInicial + 1));
            int dupCuentaInicial = filaDuplicadaTemporal(a, false);
            if (dupCuentaInicial >= 0) {
                cuenta.setError("Cuenta repetida en la fila " + (dupCuentaInicial + 1));
            }

            LinearLayout.LayoutParams lpCi = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.7f);
            lpCi.rightMargin = dp(4);
            fila.addView(ci, lpCi);
            LinearLayout.LayoutParams lpCuenta = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f);
            lpCuenta.rightMargin = dp(4);
            fila.addView(cuenta, lpCuenta);
            LinearLayout.LayoutParams lpImporte = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.3f);
            lpImporte.rightMargin = dp(4);
            fila.addView(importe, lpImporte);

            ImageButton borrar = new ImageButton(this);
            borrar.setImageResource(drawableId("fa_trash"));
            borrar.setColorFilter(0xFFFF6B75);
            // Zona táctil de 44 dp con onda al pulsar: antes medía 30×34 dp y el
            // toque casi nunca acertaba en el teléfono.
            borrar.setBackground(new RippleDrawable(ColorStateList.valueOf(0x40FF6B75),
                    tarjeta(BARRA, BORDE, 8, 1), null));
            borrar.setPadding(dp(10), dp(10), dp(10), dp(10));
            borrar.setScaleType(ImageView.ScaleType.FIT_CENTER);
            final int numeroFila = i + 1;
            borrar.setContentDescription("Eliminar fila " + numeroFila);
            borrar.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) {
                    // Una fila nueva y vacía se quita sin preguntar: no hay nada que perder.
                    if (filaTemporalVacia(a)) {
                        filasTemporales.remove(a);
                        refrescar.run();
                        return;
                    }
                    // Con datos escritos siempre se pide confirmación.
                    confirmarEliminar("Eliminar la fila " + numeroFila,
                            "¿Eliminar la fila " + numeroFila + " de la acreditación "
                                    + "temporal? Esta acción no se puede deshacer y la lista "
                                    + "no se guarda en la base de datos.",
                            "SÍ, eliminar", new Runnable() {
                                @Override public void run() {
                                    filasTemporales.remove(a);
                                    refrescar.run();
                                }
                            });
                }
            });
            fila.addView(borrar, new LinearLayout.LayoutParams(dp(44), dp(44)));
            caja.addView(fila);
            if (i == filaEnfocarTemporal) {
                filaEnfocarTemporal = -1;
                // El cursor queda en el carné de la fila nueva para escribir directo,
                // pero el teclado no se abre hasta que el usuario toque el campo.
                caja.post(new Runnable() {
                    @Override public void run() {
                        ci.requestFocus();
                        ci.setSelection(ci.getText().length());
                        InputMethodManager teclado = (InputMethodManager)
                                getSystemService(INPUT_METHOD_SERVICE);
                        if (teclado != null) {
                            teclado.hideSoftInputFromWindow(ci.getWindowToken(), 0);
                        }
                    }
                });
            }
        }
        totalVista.setText("TOTAL: " + Exporters.importe2(
                Exporters.total(filasTemporales).toPlainString()));
    }

    /** Campo compacto para editar una celda de la tabla temporal. */
    private EditText campoTabla(String hint, String valor, int max, String digitos) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setHintTextColor(TEXTO_SUAVE);
        e.setSingleLine(true);
        e.setTextSize(12.5f);
        e.setTextColor(TEXTO);
        e.setBackground(tarjeta(BARRA, BORDE, 6, 1));
        e.setPadding(dp(5), dp(7), dp(5), dp(7));
        e.setMinWidth(0);
        if (digitos != null) e.setKeyListener(DigitsKeyListener.getInstance(digitos));
        if (max > 0) e.setFilters(new InputFilter[]{new InputFilter.LengthFilter(max)});
        if (valor != null) e.setText(valor);
        return e;
    }

    /**
     * Una fila sin Carné, Cuenta ni Importe es la que acaba de crearse: se puede
     * quitar sin modal de confirmación porque no tiene ningún dato escrito.
     */
    private boolean filaTemporalVacia(Acreditacion a) {
        if (a == null) return true;
        return vacio(a.ci) && vacio(a.cuenta) && vacio(a.importe);
    }

    private boolean vacio(String valor) {
        return valor == null || valor.trim().isEmpty();
    }

    /** Convierte un nombre o apellido a formato de iniciales mayúsculas (cada
     *  palabra empieza con mayúscula y el resto en minúscula). */
    private String capitalizarNombre(String valor) {
        if (valor == null) return "";
        String texto = valor.trim();
        if (texto.isEmpty()) return "";
        String[] palabras = texto.split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String p : palabras) {
            if (p.isEmpty()) continue;
            if (sb.length() > 0) sb.append(' ');
            sb.append(Character.toUpperCase(p.charAt(0)));
            if (p.length() > 1) sb.append(p.substring(1).toLowerCase(java.util.Locale.getDefault()));
        }
        return sb.toString();
    }

    /** Filtro de entrada que capitaliza la primera letra de cada palabra mientras se escribe. */
    private static class FiltroCapitalizarPalabras implements android.text.InputFilter {
        @Override
        public CharSequence filter(CharSequence source, int start, int end,
                                  android.text.Spanned dest, int dstart, int dend) {
            if (source == null || start >= end) return null;
            StringBuilder sb = new StringBuilder();
            boolean mayuscula = (dstart == 0)
                    || (dstart > 0 && Character.isWhitespace(dest.charAt(dstart - 1)));
            for (int i = start; i < end; i++) {
                char c = source.charAt(i);
                if (mayuscula && Character.isLetter(c)) {
                    sb.append(Character.toUpperCase(c));
                    mayuscula = false;
                } else {
                    sb.append(Character.toLowerCase(c));
                }
                if (Character.isWhitespace(c)) mayuscula = true;
            }
            return sb.toString();
        }
    }

    private void aplicarCapitalizacion(android.widget.EditText campo) {
        if (campo == null) return;
        android.text.InputFilter[] actuales = campo.getFilters();
        android.text.InputFilter[] nuevos;
        if (actuales == null || actuales.length == 0) {
            nuevos = new android.text.InputFilter[]{new FiltroCapitalizarPalabras()};
        } else {
            nuevos = new android.text.InputFilter[actuales.length + 1];
            System.arraycopy(actuales, 0, nuevos, 0, actuales.length);
            nuevos[actuales.length] = new FiltroCapitalizarPalabras();
        }
        campo.setFilters(nuevos);
    }

    /**
     * Devuelve el índice (0-based) de otra fila temporal que repite el mismo
     * Carné o la misma Cuenta, o -1 si no hay repetición.
     */
    private int filaDuplicadaTemporal(Acreditacion actual, boolean carnet) {
        if (actual == null) return -1;
        String valor = carnet ? actual.ci : actual.cuenta;
        if (vacio(valor)) return -1;
        valor = valor.trim();
        for (int i = 0; i < filasTemporales.size(); i++) {
            Acreditacion otra = filasTemporales.get(i);
            if (otra == actual) continue;
            String otroValor = carnet ? otra.ci : otra.cuenta;
            if (!vacio(otroValor) && otroValor.trim().equals(valor)) return i;
        }
        return -1;
    }

    /** Revisa que todas las filas tengan Carné, Cuenta e Importe válidos. */
    private boolean validarTemporales() {
        if (filasTemporales.isEmpty()) {
            aviso("Agregue al menos una fila a la acreditación temporal");
            return false;
        }
        return validarFilasTemporales();
    }

    /** Valida los campos de cada fila existente; avisa la primera con problemas. */
    private boolean validarFilasTemporales() {
        for (int i = 0; i < filasTemporales.size(); i++) {
            Acreditacion a = filasTemporales.get(i);
            String ci = a.ci == null ? "" : a.ci.trim();
            String cuenta = a.cuenta == null ? "" : a.cuenta.trim();
            String importe = a.importe == null ? "" : a.importe.trim();
            int fila = i + 1;
            if (ci.isEmpty() || cuenta.isEmpty() || importe.isEmpty()) {
                avisoModal("ACREDITACIÓN TEMPORAL", "Fila " + fila + " incompleta",
                        "Fila " + fila + ": complete el Carné, la Cuenta y el Importe, "
                                + "o elimine la fila antes de exportar.");
                return false;
            }
            for (int j = 0; j < i; j++) {
                Acreditacion anterior = filasTemporales.get(j);
                String ciAnterior = anterior.ci == null ? "" : anterior.ci.trim();
                String cuentaAnterior = anterior.cuenta == null ? "" : anterior.cuenta.trim();
                if (ci.equals(ciAnterior)) {
                    avisoModal("ACREDITACIÓN TEMPORAL", "Carné repetido",
                            "Fila " + fila + ": el Carné " + ci + " ya está en la fila "
                                    + (j + 1) + ". No pueden repetirse Carnés.");
                    return false;
                }
                if (cuenta.equals(cuentaAnterior)) {
                    avisoModal("ACREDITACIÓN TEMPORAL", "Cuenta repetida",
                            "Fila " + fila + ": la Cuenta " + cuenta + " ya está en la fila "
                                    + (j + 1) + ". No pueden repetirse Cuentas.");
                    return false;
                }
            }
            if (!ciValido(ci)) {
                String motivo = Validaciones.motivoCiInvalido(ci);
                avisoModal("ACREDITACIÓN TEMPORAL", "Fila " + fila + " · Carné",
                        "Fila " + fila + ": " + (motivo == null
                                ? "el carné de identidad no es válido." : motivo));
                return false;
            }
            if (!cuenta.matches("\\d{14}|\\d{16}")) {
                avisoModal("ACREDITACIÓN TEMPORAL", "Fila " + fila + " · Cuenta",
                        "Fila " + fila + ": la cuenta bancaria debe tener 14 o 16 dígitos.");
                return false;
            }
            if (!importe.matches("\\d+(\\.\\d{1,2})?")) {
                avisoModal("ACREDITACIÓN TEMPORAL", "Fila " + fila + " · Importe",
                        "Fila " + fila + ": use un número con hasta 2 decimales.");
                return false;
            }
            if (new BigDecimal(importe).compareTo(BigDecimal.ZERO) <= 0) {
                avisoModal("ACREDITACIÓN TEMPORAL", "Fila " + fila + " · Importe",
                        "Fila " + fila + ": el importe debe ser mayor que cero.");
                return false;
            }
        }
        return true;
    }

    /** Genera el acreditar_otros.zip con DBF v1 (3 columnas), sin tocar la base de datos. */
    private void exportarTemporalZip() {
        if (!validarTemporales()) return;
        try {
            byte[] dbf = Exporters.generarDbf(filasTemporales, false);
            Map<String, byte[]> contenido = new LinkedHashMap<String, byte[]>();
            contenido.put("nomina.dbf", dbf);
            byte[] zip = Exporters.composeZip(contenido);
            // Las acreditaciones temporales no son la nómina: se guardan como
            // acreditar_otros_ddmmaa_hhmmss.zip, con fecha y hora de 12 horas.
            String nombreZip = "acreditar_otros_" + Exporters.sufijoFechaHora() + ".zip";
            Exporters.guardar(this, nombreZip, zip);
            solicitarGuardado(nombreZip, zip,
                    "DBF v1 (3 columnas) de la acreditación temporal");
        } catch (Exception e) {
            aviso("Error al generar el ZIP: " + e.getMessage());
        }
    }

    /** Pide el comentario del pie de firma antes de generar el PDF temporal. */
    private void pedirComentarioTemporal() {
        if (!validarTemporales()) return;
        final Dialog dialogo = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialogo.setCancelable(true);
        LinearLayout caja = cajaOpciones("PDF TEMPORAL", "Comentario del pie de firma",
                "Escriba el texto que aparecerá al pie del PDF, por ejemplo: «Acreditación de "
                        + "Pagos y Transferencias No. 2, Ramos y José A.». Si lo deja en blanco, "
                        + "la aplicación preguntará si desea emitir el comprobante sin comentario.",
                ACENTO, "fa_print");

        final EditText comentario = campo("Ej.: Acreditación de Pagos y Transferencias No. 2", 0,
                null, "");
        comentario.setSingleLine(false);
        comentario.setMinLines(3);
        comentario.setGravity(Gravity.TOP | Gravity.START);
        LinearLayout.LayoutParams lpCampo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpCampo.topMargin = dp(6);
        caja.addView(comentario, lpCampo);

        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("Generar PDF", drawableId("fa_save"), ACENTO,
                new Runnable() {
                    @Override public void run() {
                        if (comentario.getText().toString().trim().isEmpty()) {
                            preguntarSinComentario(dialogo, comentario);
                            return;
                        }
                        dialogo.dismiss();
                        generarPdfTemporal(comentario.getText().toString());
                    }
                }));
        botones.addView(botonOpcion("Cancelar", drawableId("fa_xmark"), BORDE, new Runnable() {
            @Override public void run() { dialogo.dismiss(); }
        }));
        caja.addView(botones);
        mostrarModal(dialogo, caja, 400);
        Window ventana = dialogo.getWindow();
        if (ventana != null) {
            ventana.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        }
    }

    /**
     * Comentario en blanco: pregunta si el comprobante se emite sin comentario.
     * «SÍ» devuelve el foco al campo; «NO» genera el PDF sin comentario.
     */
    private void preguntarSinComentario(final Dialog dialogoComentario,
                                        final EditText comentario) {
        final Dialog pregunta = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        pregunta.setCancelable(true);
        LinearLayout caja = cajaOpciones("PDF SIN COMENTARIO", "¿Generar sin comentario?",
                "El comentario está en blanco: se emitirá sin comentario el comprobante de los "
                        + "pagos efectuados. ¿Desea continuar?", ACENTO, "fa_circle_question");

        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("SÍ, escribirlo", drawableId("fa_arrow_left"), ACENTO,
                new Runnable() {
                    @Override public void run() {
                        pregunta.dismiss();
                        comentario.requestFocus();
                        comentario.setSelection(comentario.getText().length());
                        Window ventana = dialogoComentario.getWindow();
                        if (ventana != null) {
                            ventana.setSoftInputMode(WindowManager.LayoutParams
                                    .SOFT_INPUT_STATE_ALWAYS_VISIBLE);
                        }
                        InputMethodManager teclado = (InputMethodManager)
                                getSystemService(Context.INPUT_METHOD_SERVICE);
                        if (teclado != null) {
                            teclado.showSoftInput(comentario, InputMethodManager.SHOW_IMPLICIT);
                        }
                    }
                }));
        botones.addView(botonOpcion("NO, generar", drawableId("fa_print"), ACENTO_INVERSO,
                new Runnable() {
                    @Override public void run() {
                        pregunta.dismiss();
                        dialogoComentario.dismiss();
                        generarPdfTemporal("");
                    }
                }));
        caja.addView(botones);
        mostrarModal(pregunta, caja, 400);
    }

    /** Genera y guarda el PDF temporal con el comentario de firma indicado. */
    private void generarPdfTemporal(String comentario) {
        try {
            byte[] pdf = Exporters.generarPdfTemporal(this, filasTemporales, comentario);
            // Mismo nombre que el ZIP, con fecha y hora de 12 horas y extensión .pdf.
            String nombrePdf = "acreditar_otros_" + Exporters.sufijoFechaHora() + ".pdf";
            Exporters.guardar(this, nombrePdf, pdf);
            solicitarGuardado(nombrePdf, pdf,
                    "PDF de la acreditación temporal con el comentario de firma");
        } catch (Exception e) {
            aviso("Error al generar el PDF: " + e.getMessage());
        }
    }

    private void editarAcreditacion(final Acreditacion original) {
        contenido.removeAllViews();
        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        LinearLayout v = columna();

        TextView tituloFila = etiqueta(original == null
                ? "Nueva fila de acreditación" : "Editar fila", 20, true);
        // Deja libre la esquina donde flota la lupa que filtra el desplegable.
        tituloFila.setPadding(0, 0, dp(64), 0);
        v.addView(tituloFila);

        final EditText ci = campo("No. CI *", 11, "0123456789", original == null ? "" : original.ci);
        final EditText cuenta = campo("No. Cuenta (14 o 16 dígitos) *", 16, "0123456789",
                original == null ? "" : original.cuenta);
        final EditText importe = campo("Importe a Acreditar", 20, "0123456789.",
                original == null ? "" : original.importe);

        // Desplegable con los trabajadores ya registrados, ordenados por nombre
        // y apellidos.
        final List<Trabajador> trabajadores = db.listaTrabajadores("", null, "apellido");
        final List<Trabajador> visibles = new ArrayList<Trabajador>(trabajadores);
        String[] opciones = new String[visibles.size() + 1];
        opciones[0] = trabajadores.isEmpty()
                ? "-- No hay trabajadores registrados --"
                : "-- Seleccione un trabajador registrado --";
        for (int i = 0; i < visibles.size(); i++) {
            Trabajador t = visibles.get(i);
            opciones[i + 1] = t.nombreCompleto() + " · CI " + t.ci;
        }
        final Spinner selector = spinnerFiltro(opciones, 0);
        final long[] idTrabajador = {original == null ? 0 : original.trabajadorId};
        final boolean[] cargando = {true};
        selector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View vista, int pos, long id) {
                if (cargando[0]) return;
                if (pos > 0 && pos <= visibles.size()) {
                    Trabajador t = visibles.get(pos - 1);
                    ci.setText(t.ci);
                    cuenta.setText(t.cuenta);
                    idTrabajador[0] = t.id;
                }
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { }
        });
        if (original != null && original.trabajadorId > 0) {
            for (int i = 0; i < visibles.size(); i++) {
                if (visibles.get(i).id == original.trabajadorId) {
                    selector.setSelection(i + 1, false);
                    break;
                }
            }
        }
        cargando[0] = false;

        // La lupa flotante filtra el desplegable de trabajadores por nombre,
        // CI o cuenta sin tener que subir hasta él.
        final EditText buscarTrabajador = campoBusquedaFlotante(
                "Buscar trabajador, CI o cuenta…", "");
        final Runnable filtrarTrabajadores = new Runnable() {
            @Override public void run() {
                String q = buscarTrabajador.getText().toString().trim()
                        .toLowerCase(Locale.getDefault());
                visibles.clear();
                for (Trabajador t : trabajadores) {
                    String cuentaTexto = t.cuenta == null ? "" : t.cuenta;
                    if (q.isEmpty()
                            || t.nombreCompleto().toLowerCase(Locale.getDefault()).contains(q)
                            || t.ci.toLowerCase(Locale.getDefault()).contains(q)
                            || cuentaTexto.toLowerCase(Locale.getDefault()).contains(q)) {
                        visibles.add(t);
                    }
                }
                String[] nuevas = new String[visibles.size() + 1];
                nuevas[0] = trabajadores.isEmpty()
                        ? "-- No hay trabajadores registrados --"
                        : visibles.isEmpty()
                                ? "-- Sin coincidencias --"
                                : "-- Seleccione un trabajador registrado --";
                for (int i = 0; i < visibles.size(); i++) {
                    Trabajador t = visibles.get(i);
                    nuevas[i + 1] = t.nombreCompleto() + " · CI " + t.ci;
                }
                selector.setAdapter(adaptadorFiltro(nuevas));
                // Si el trabajador elegido sigue en la lista filtrada, se conserva.
                if (idTrabajador[0] > 0) {
                    for (int i = 0; i < visibles.size(); i++) {
                        if (visibles.get(i).id == idTrabajador[0]) {
                            selector.setSelection(i + 1, false);
                            break;
                        }
                    }
                }
            }
        };
        buscarTrabajador.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(android.text.Editable s) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                filtrarTrabajadores.run();
            }
        });

        if (!trabajadores.isEmpty()) {
            ci.setEnabled(false);
            cuenta.setEnabled(false);
        }

        v.addView(etiqueta("Trabajador registrado (al elegirlo se llenan CI y cuenta)", 14, false));
        v.addView(selector);
        v.addView(etiqueta("No. CI *", 14, false));
        v.addView(ci);
        v.addView(etiqueta("No. Cuenta Bancaria (14 o 16 dígitos) *", 14, false));
        v.addView(cuenta);
        v.addView(etiqueta("Importe a Acreditar *", 14, false));
        v.addView(importe);

        Button guardar = boton("Guardar fila", new View.OnClickListener() {
            @Override public void onClick(View view) {
                String sCi = ci.getText().toString().trim();
                String sCuenta = cuenta.getText().toString().trim();
                String sImporte = importe.getText().toString().trim();

                ci.setError(null);
                cuenta.setError(null);
                importe.setError(null);

                if (!trabajadores.isEmpty() && idTrabajador[0] == 0) {
                    aviso("Seleccione un trabajador registrado");
                    return;
                }
                // La ficha del trabajador debe tener cuenta antes de acreditarlo.
                for (Trabajador t : trabajadores) {
                    if (t.id == idTrabajador[0]
                            && (t.cuenta == null || t.cuenta.trim().isEmpty())) {
                        confirmarCuentaPendiente(t);
                        return;
                    }
                }
                if (!ciValido(sCi)) {
                    ci.setError("CI no válido");
                    return;
                }
                if (!sCuenta.matches("\\d{14}|\\d{16}")) {
                    cuenta.setError("La cuenta debe tener 14 o 16 dígitos");
                    return;
                }
                if (!sImporte.matches("\\d+(\\.\\d{1,2})?")) {
                    importe.setError("Use un número con hasta 2 decimales");
                    return;
                }
                if (new BigDecimal(sImporte).compareTo(BigDecimal.ZERO) <= 0) {
                    avisoModal("IMPORTE NO VÁLIDO", "Importe a Acreditar",
                            "El importe debe ser mayor a cero.");
                    return;
                }

                long idActual = original == null ? 0 : original.id;
                boolean dupCi = db.existeCiAcreditacion(sCi, idActual);
                boolean dupCuenta = db.existeCuentaAcreditacion(sCuenta, idActual);
                if (dupCi || dupCuenta) {
                    String cual = dupCi && dupCuenta
                            ? "ese carné de identidad y esa cuenta bancaria"
                            : dupCi ? "ese carné de identidad" : "esa cuenta bancaria";
                    String otro = dupCi
                            ? db.nombreAcreditacionPorCi(sCi, idActual)
                            : db.nombreAcreditacionPorCuenta(sCuenta, idActual);
                    avisoModal("No se puede acreditar",
                            conNegrita("Ya existe una acreditación con " + cual + " de ",
                                    nombreSeguro(otro), ". No pueden existir dobles."));
                    return;
                }

                Acreditacion a = new Acreditacion();
                a.id = idActual;
                a.trabajadorId = idTrabajador[0];
                a.ci = sCi;
                a.cuenta = sCuenta;
                a.importe = Exporters.importe2(sImporte);
                try {
                    if (original == null) db.insertarAcreditacion(a);
                    else db.actualizarAcreditacion(a);
                    aviso("Fila guardada");
                    mostrarAcreditaciones();
                } catch (Exception e) {
                    String otro = db.nombreAcreditacionPorCi(sCi, idActual);
                    if (otro.isEmpty()) otro = db.nombreAcreditacionPorCuenta(sCuenta, idActual);
                    avisoModal("No se puede acreditar",
                            conNegrita("Ya existe una acreditación de ",
                                    nombreSeguro(otro),
                                    " con ese carné de identidad o cuenta bancaria. "
                                            + "No pueden existir dobles."));
                }
            }
        });

        Button cancelar = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View view) { mostrarAcreditaciones(); }
        });
        igualarBotones(guardar, cancelar);
        v.addView(conMargen(fila(guardar, cancelar), 14));

        if (original != null) {
            Button eliminar = boton("Eliminar fila", new View.OnClickListener() {
                @Override public void onClick(View view) {
                    confirmarEliminar("Eliminar fila",
                            "¿Eliminar la acreditación de CI " + original.ci
                                    + "? Esta acción no se puede deshacer.",
                            new Runnable() {
                                @Override public void run() {
                                    db.eliminarAcreditacion(original.id);
                                    aviso("Fila eliminada");
                                    mostrarAcreditaciones();
                                }
                            });
                }
            });
            eliminar.setBackground(tarjeta(PELIGRO, 0, 8, 0));
            eliminar.setTextColor(Color.WHITE);
            v.addView(conMargen(eliminar, 10));
        }

        prepararFormulario(scroll, v, selector, ci, cuenta, importe);
        scroll.addView(v);
        contenido.addView(listaConLupa(scroll, buscarTrabajador, null),
                new FrameLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT));
        enfocarCampo(ci.isEnabled() ? ci : importe);
    }

    /** Pantalla completa para asignar importes a todos los trabajadores. */
    private void mostrarAcreditarTodos() {
        final List<Trabajador> trabajadores = db.listaTrabajadores("");
        if (trabajadores.isEmpty()) {
            acreditacionRapida = false;
            aviso("No hay trabajadores registrados para acreditar");
            return;
        }

        acreditacionRapida = true;
        pantalla = 1;
        actualizarNav();
        // El teclado encoge la ventana en lugar de desplazarla y la lista ocupa
        // el espacio que queda; todo lo demás se puede desplazar.
        ajustarTeclado(true);
        campoBusqueda = null;
        contenido.removeAllViews();

        // Cabecera fija: título, filtros, búsqueda y contador.
        final LinearLayout v = columna();
        v.setPadding(dp(16), dp(14), dp(16), dp(10));
        // Todo lo que hay encima de la lista (ayuda, orden, estado, búsqueda y
        // contador) vive dentro del desplazamiento, para que en pantallas
        // pequeñas o giradas siempre se pueda subir a ver cualquier importe.
        final ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(Color.TRANSPARENT);
        final LinearLayout cuerpoLista = new LinearLayout(this);
        cuerpoLista.setOrientation(LinearLayout.VERTICAL);
        cuerpoLista.setPadding(dp(2), dp(10), dp(2), dp(84));
        scroll.addView(cuerpoLista, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout cabecera = new LinearLayout(this);
        cabecera.setOrientation(LinearLayout.HORIZONTAL);
        cabecera.setGravity(Gravity.CENTER_VERTICAL);
        Button volver = boton("Volver", new View.OnClickListener() {
            @Override public void onClick(View view) {
                ocultarTeclado();
                mostrarAcreditaciones();
            }
        });
        volver.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        volver.setTextColor(TEXTO);
        volver.setCompoundDrawablesWithIntrinsicBounds(
                iconoColor(drawableId("fa_arrow_left"), TEXTO), null, null, null);
        volver.setCompoundDrawablePadding(dp(8));
        cabecera.addView(volver, new LinearLayout.LayoutParams(dp(110), dp(44)));
        TextView titulo = etiqueta("ACREDITACIÓN RÁPIDA", 20, true);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTitulo.leftMargin = dp(12);
        // Deja libre la esquina donde flota la lupa de búsqueda.
        lpTitulo.rightMargin = dp(66);
        cabecera.addView(titulo, lpTitulo);
        // Volver y el título también se desplazan: así, con el teclado abierto o
        // el teléfono girado, la lista conserva toda la altura posible y se
        // puede subir a ver cualquier importe. Para salir sigue estando el
        // botón atrás del teléfono.
        cuerpoLista.addView(cabecera);
        final TextView ayuda = etiqueta("Escriba el importe de cada trabajador. Los que "
                + "tengan importe se añadirán o actualizarán.", 14, false);
        cuerpoLista.addView(ayuda);

        final LinearLayout lista = new LinearLayout(this);
        lista.setOrientation(LinearLayout.VERTICAL);
        final List<EditText> importes = new ArrayList<EditText>();
        final List<LinearLayout> filas = new ArrayList<LinearLayout>();

        for (int i = 0; i < trabajadores.size(); i++) {
            Trabajador t = trabajadores.get(i);
            // Sin cuenta bancaria la fila va en rojo: no se podrá acreditar.
            final boolean sinCuenta = t.cuenta == null || t.cuenta.trim().isEmpty();
            final LinearLayout fila = new LinearLayout(this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            fila.setGravity(Gravity.CENTER_VERTICAL);
            fila.setBackground(sinCuenta ? tarjeta(PELIGRO, 0, 8, 0)
                    : tarjeta(BARRA, BORDE, 8, 1));
            fila.setPadding(dp(10), dp(8), dp(10), dp(8));

            LinearLayout datos = new LinearLayout(this);
            datos.setOrientation(LinearLayout.VERTICAL);
            TextView nombre = new TextView(this);
            nombre.setText(t.nombreCompleto());
            nombre.setTextSize(14);
            nombre.setTextColor(sinCuenta ? Color.WHITE : TEXTO);
            nombre.setTypeface(null, android.graphics.Typeface.BOLD);
            TextView detalle = new TextView(this);
            List<Acreditacion> ya = db.acreditacionesDeTrabajador(t.id, t.ci);
            detalle.setText("CI " + t.ci + " · Cuenta "
                    + (sinCuenta ? "(sin cuenta)" : t.cuenta));
            detalle.setTextSize(11);
            detalle.setTextColor(sinCuenta ? 0xFFFFD7D9 : TEXTO_SUAVE);
            datos.addView(nombre);
            datos.addView(detalle);
            fila.addView(datos, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            final EditText importe = campo("Importe", 20, "0123456789.",
                    ya.isEmpty() ? "" : ya.get(0).importe);
            importe.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            // La tecla del teclado pasa al importe siguiente en lugar de cerrarlo.
            importe.setImeOptions(i == trabajadores.size() - 1
                    ? EditorInfo.IME_ACTION_DONE : EditorInfo.IME_ACTION_NEXT);
            limpiarSoloConTexto(importe);
            importe.setOnFocusChangeListener(new View.OnFocusChangeListener() {
                @Override public void onFocusChange(View campo, boolean tieneFoco) {
                    fila.setBackground(tieneFoco
                            ? tarjeta(mezclarConFondo(ACENTO, 0.24f),
                                    ACENTO, 8, 2)
                            : sinCuenta ? tarjeta(PELIGRO, 0, 8, 0)
                                    : tarjeta(BARRA, BORDE, 8, 1));
                    if (tieneFoco) mantenerFilaVisible(scroll, fila);
                }
            });
            fila.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View view) { importe.requestFocus(); }
            });
            importes.add(importe);
            // 150 dp dejan ver importes de hasta 8 caracteres (65250.00) con la X
            // de limpiar dentro del campo, sin recortar los decimales.
            fila.addView(importe, new LinearLayout.LayoutParams(dp(150),
                    ViewGroup.LayoutParams.WRAP_CONTENT));
            lista.addView(conMargen(fila, i == 0 ? 0 : 6));
            filas.add(fila);
        }

        Button guardar = boton("Guardar", new View.OnClickListener() {
            @Override public void onClick(View view) {
                int guardados = 0;
                EditText primerInvalido = null;
                // Ningún trabajador con importe puede quedarse sin cuenta bancaria:
                // se avisa y se ofrece completar su ficha antes de guardar. Si son varios,
                // el modal los enumera todos en una lista con desplazamiento.
                List<Trabajador> sinCuenta = new ArrayList<>();
                for (int i = 0; i < trabajadores.size(); i++) {
                    if (importes.get(i).getText().toString().trim().isEmpty()) continue;
                    Trabajador t = trabajadores.get(i);
                    if (t.cuenta == null || t.cuenta.trim().isEmpty()) sinCuenta.add(t);
                }
                if (!sinCuenta.isEmpty()) {
                    confirmarCuentasPendientes(sinCuenta);
                    return;
                }
                for (int i = 0; i < trabajadores.size(); i++) {
                    EditText campoImporte = importes.get(i);
                    String texto = campoImporte.getText().toString().trim();
                    campoImporte.setError(null);
                    if (texto.isEmpty()) continue;
                    if (!texto.matches("\\d+(\\.\\d{1,2})?")) {
                        campoImporte.setError("Use hasta 2 decimales");
                        if (primerInvalido == null) primerInvalido = campoImporte;
                        continue;
                    }
                    if (new BigDecimal(texto).compareTo(BigDecimal.ZERO) <= 0) {
                        campoImporte.setError("Debe ser mayor que cero");
                        if (primerInvalido == null) primerInvalido = campoImporte;
                        continue;
                    }
                    Trabajador t = trabajadores.get(i);
                    Acreditacion a = new Acreditacion();
                    a.trabajadorId = t.id;
                    a.ci = t.ci;
                    a.cuenta = t.cuenta;
                    a.importe = Exporters.importe2(texto);
                    List<Acreditacion> existentes = db.acreditacionesDeTrabajador(t.id, t.ci);
                    try {
                        if (existentes.isEmpty()) db.insertarAcreditacion(a);
                        else {
                            a.id = existentes.get(0).id;
                            db.actualizarAcreditacion(a);
                        }
                        guardados++;
                    } catch (Exception e) {
                        avisoModal("No se pudo acreditar",
                                conNegrita("El CI o la cuenta de ", t.nombreCompleto(),
                                        " ya pertenece a otra acreditación."));
                    }
                }
                if (primerInvalido != null) {
                    primerInvalido.requestFocus();
                    return;
                }
                ocultarTeclado();
                mostrarAcreditaciones();
                aviso(guardados + " acreditación(es) guardada(s)");
            }
        });
        Button cancelar = boton("Cancelar", new View.OnClickListener() {
            @Override public void onClick(View view) {
                ocultarTeclado();
                mostrarAcreditaciones();
            }
        });
        igualarBotones(guardar, cancelar);

        final EditText buscar = campoConIcono("Buscar trabajador, CI o cuenta…", "",
                drawableId("fa_users"));
        final int[] ordenSeleccionado = {0};
        final int[] estadoSeleccionado = {0};
        final List<Integer> visibles = new ArrayList<Integer>();
        final TextView contador = etiqueta("", 13, false);
        final Runnable aplicarOrdenFiltro = new Runnable() {
            @Override public void run() {
                String q = buscar.getText().toString().trim().toLowerCase(Locale.getDefault());
                visibles.clear();
                for (int i = 0; i < trabajadores.size(); i++) {
                    Trabajador t = trabajadores.get(i);
                    boolean conImporte = importes.get(i).getText().toString().trim().length() > 0;
                    boolean estadoOk = estadoSeleccionado[0] == 0
                            || (estadoSeleccionado[0] == 1 && conImporte)
                            || (estadoSeleccionado[0] == 2 && !conImporte);
                    boolean coincide = q.isEmpty()
                            || t.nombreCompleto().toLowerCase(Locale.getDefault()).contains(q)
                            || t.ci.toLowerCase(Locale.getDefault()).contains(q)
                            || t.cuenta.toLowerCase(Locale.getDefault()).contains(q);
                    if (estadoOk && coincide) visibles.add(i);
                }
                final int criterio = ordenSeleccionado[0];
                Collections.sort(visibles, new Comparator<Integer>() {
                    @Override public int compare(Integer a, Integer b) {
                        Trabajador ta = trabajadores.get(a);
                        Trabajador tb = trabajadores.get(b);
                        switch (criterio) {
                            case 1: return compararTexto(ta.apellido1, tb.apellido1);
                            case 2: return compararTexto(ta.apellido2, tb.apellido2);
                            case 3: return compararTexto(ta.ci, tb.ci);
                            case 4: return compararTexto(ta.cuenta, tb.cuenta);
                            case 5: return importeDe(importes.get(a))
                                    .compareTo(importeDe(importes.get(b)));
                            default: return compararTexto(ta.nombre, tb.nombre);
                        }
                    }
                });
                lista.removeAllViews();
                for (Integer i : visibles) lista.addView(filas.get(i));
                contador.setText(visibles.size() + " de " + trabajadores.size()
                        + " trabajadores · toque un importe para escribirlo");
            }
        };
        buscar.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                aplicarOrdenFiltro.run();
            }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });

        Spinner orden = spinnerFiltro(new String[]{
                "Ordenar: Nombre", "Ordenar: 1er Apellido", "Ordenar: 2do Apellido",
                "Ordenar: CI", "Ordenar: Cuenta", "Ordenar: Importe"}, 0);
        Spinner estado = spinnerFiltro(new String[]{
                "Todos", "Acreditados (con importe)", "Sin acreditar (sin importe)"}, 0);
        AdapterView.OnItemSelectedListener cambioLista =
                new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> padre, View vista,
                                                 int pos, long id) {
                if (padre == orden) ordenSeleccionado[0] = pos;
                else estadoSeleccionado[0] = pos;
                aplicarOrdenFiltro.run();
            }
            @Override public void onNothingSelected(AdapterView<?> padre) { }
        };
        orden.setOnItemSelectedListener(cambioLista);
        estado.setOnItemSelectedListener(cambioLista);

        LinearLayout controles = new LinearLayout(this);
        controles.setOrientation(LinearLayout.HORIZONTAL);
        controles.addView(orden, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        controles.addView(estado, new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        final TextView tituloOrden = etiqueta("Orden y estado de la lista", 13, false);
        cuerpoLista.addView(conMargen(tituloOrden, 10));
        cuerpoLista.addView(conMargen(controles, 2));
        LinearLayout.LayoutParams lpBuscar = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpBuscar.topMargin = dp(10);
        cuerpoLista.addView(buscar, lpBuscar);
        cuerpoLista.addView(contador);

        // La lista y sus filtros comparten el desplazamiento; los botones quedan
        // siempre visibles al pie, por encima del teclado.
        cuerpoLista.addView(lista);

        LinearLayout.LayoutParams lpLista = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);

        // Botón flotante de búsqueda rápida: al tocarlo se despliega un input
        // hacia la izquierda sin tener que subir hasta el buscador de la lista.
        final FrameLayout marcoLista = new FrameLayout(this);
        marcoLista.addView(scroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final LinearLayout barraBusqueda = new LinearLayout(this);
        barraBusqueda.setOrientation(LinearLayout.HORIZONTAL);
        barraBusqueda.setGravity(Gravity.CENTER_VERTICAL);
        barraBusqueda.setBackground(tarjeta(PANEL, ACENTO, 26, 1));
        if (Build.VERSION.SDK_INT >= 21) barraBusqueda.setElevation(dp(10));

        final EditText buscarFlotante = new EditText(this);
        buscarFlotante.setHint("Buscar trabajador, CI o cuenta…");
        buscarFlotante.setHintTextColor(TEXTO_SUAVE);
        buscarFlotante.setTextColor(TEXTO);
        buscarFlotante.setTextSize(15);
        buscarFlotante.setSingleLine(true);
        buscarFlotante.setBackgroundColor(Color.TRANSPARENT);
        buscarFlotante.setPadding(dp(16), 0, dp(4), 0);
        buscarFlotante.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
        buscarFlotante.setVisibility(View.GONE);
        barraBusqueda.addView(buscarFlotante, new LinearLayout.LayoutParams(
                0, dp(46), 1f));

        final ImageButton lupa = new ImageButton(this);
        lupa.setImageDrawable(iconoColor(drawableId("fa_magnifying_glass"), ACENTO));
        lupa.setBackgroundColor(Color.TRANSPARENT);
        lupa.setPadding(dp(14), dp(14), dp(14), dp(14));
        lupa.setContentDescription("Buscar en la lista");
        barraBusqueda.addView(lupa, new LinearLayout.LayoutParams(dp(52), dp(52)));

        // La lupa queda siempre arriba, para que no la tape el teclado ni el
        // contenido al desplazarse.
        final FrameLayout.LayoutParams lpBarra = new FrameLayout.LayoutParams(
                dp(52), dp(52), Gravity.TOP | Gravity.END);
        lpBarra.setMargins(0, dp(10), dp(14), 0);
        marcoLista.addView(barraBusqueda, lpBarra);

        final boolean[] buscadorAbierto = {false};
        final Runnable alternarBuscador = new Runnable() {
            @Override public void run() {
                if (!buscadorAbierto[0]) {
                    buscadorAbierto[0] = true;
                    int ancho = Math.max(dp(220), marcoLista.getWidth() - dp(28));
                    buscarFlotante.setVisibility(View.VISIBLE);
                    animarAncho(barraBusqueda, dp(52), ancho);
                    lupa.setImageDrawable(iconoColor(drawableId("fa_xmark"), ACENTO));
                    enfocarCampo(buscarFlotante);
                } else {
                    buscadorAbierto[0] = false;
                    buscarFlotante.setText("");
                    buscarFlotante.setVisibility(View.GONE);
                    ocultarTeclado();
                    animarAncho(barraBusqueda, barraBusqueda.getWidth(), dp(52));
                    lupa.setImageDrawable(iconoColor(
                            drawableId("fa_magnifying_glass"), ACENTO));
                }
            }
        };

        // La lupa se puede arrastrar hacia arriba o hacia abajo para que no tape
        // la fila que se está mirando. Un toque corto (sin mover) abre o cierra
        // el buscador; al arrastrarla se cambia solo su margen superior.
        final int umbralToque = android.view.ViewConfiguration.get(this).getScaledTouchSlop();
        final float[] inicioY = new float[1];
        final int[] inicioMargen = new int[1];
        final boolean[] arrastrando = {false};
        final View.OnTouchListener moverLupa = new View.OnTouchListener() {
            @Override public boolean onTouch(View vista, MotionEvent evento) {
                FrameLayout.LayoutParams lp =
                        (FrameLayout.LayoutParams) barraBusqueda.getLayoutParams();
                if (lp == null) return false;
                switch (evento.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        inicioY[0] = evento.getRawY();
                        inicioMargen[0] = lp.topMargin;
                        arrastrando[0] = false;
                        return true;
                    case MotionEvent.ACTION_MOVE:
                        float avance = evento.getRawY() - inicioY[0];
                        if (!arrastrando[0] && Math.abs(avance) > umbralToque) {
                            arrastrando[0] = true;
                        }
                        if (arrastrando[0]) {
                            int maximo = Math.max(0,
                                    marcoLista.getHeight() - barraBusqueda.getHeight() - dp(10));
                            int nuevo = inicioMargen[0] + (int) avance;
                            lp.topMargin = Math.max(0, Math.min(maximo, nuevo));
                            barraBusqueda.setLayoutParams(lp);
                        }
                        return true;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (!arrastrando[0]) alternarBuscador.run();
                        return true;
                }
                return false;
            }
        };
        lupa.setOnTouchListener(moverLupa);
        buscarFlotante.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                if (!buscar.getText().toString().equals(s.toString())) {
                    buscar.setText(s);
                    buscar.setSelection(buscar.length());
                }
            }
            @Override public void afterTextChanged(android.text.Editable s) { }
        });

        v.addView(marcoLista, lpLista);
        v.addView(conMargen(fila(guardar, cancelar), 14));

        contenido.addView(v, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // Al abrirse o cerrarse el teclado se reserva su altura y se recoloca la
        // fila que está escribiendo el usuario, para que nunca quede tapada.
        alCambiarInsetTeclado = new Runnable() {
            @Override public void run() {
                // La fila que se está escribiendo se desplaza sola para verse
                // completa por encima del teclado.
                View foco = getCurrentFocus();
                if (foco == null) return;
                for (int i = 0; i < importes.size(); i++) {
                    if (importes.get(i) == foco) {
                        mantenerFilaVisible(scroll, filas.get(i));
                        return;
                    }
                }
            }
        };
        aplicarInsetTeclado(v);

        aplicarOrdenFiltro.run();
    }

    // ==================================================================
    // PANTALLA 3: EXPORTAR / IMPRIMIR / ZIP
    // ==================================================================

    private void mostrarExportar() {
        pantalla = 2;
        acreditacionRapida = false;
        ajustarTeclado(false);
        actualizarNav();
        campoBusqueda = null;
        contenido.removeAllViews();

        final List<Acreditacion> filas = db.listaAcreditaciones();

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(FONDO);
        LinearLayout v = columna();

        v.addView(etiqueta("Exportar Acreditación Digital Bancaria", 20, true));
        v.addView(etiqueta("Seleccione el tipo de formato.", 14, false));
        SpannableStringBuilder resumen = new SpannableStringBuilder();
        resumen.append("Registros: ");
        int inicioCantidad = resumen.length();
        resumen.append(String.valueOf(filas.size()));
        resumen.setSpan(new ForegroundColorSpan(AMARILLO_VISIBLE), inicioCantidad,
                resumen.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        resumen.append("    Total: ");
        int inicioTotal = resumen.length();
        resumen.append(Exporters.total(filas).toPlainString());
        resumen.setSpan(new ForegroundColorSpan(AMARILLO_VISIBLE), inicioTotal,
                resumen.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        TextView resumenVista = etiqueta("", 16, true);
        resumenVista.setText(resumen);
        v.addView(resumenVista);

        final RadioGroup grupo = new RadioGroup(this);
        grupo.setOrientation(LinearLayout.VERTICAL);
        int[] formatos = {
                Exporters.FMT_DBF_V1,
                Exporters.FMT_DBF_V2,
                Exporters.FMT_XML,
                Exporters.FMT_CSV,
                Exporters.FMT_XLSX,
                Exporters.FMT_DB3
        };
        String[] nombres = new String[formatos.length];
        int[] iconosFormato = {
                drawableId("fa_database"), drawableId("fa_database"),
                drawableId("fa_share"), drawableId("fa_archive"),
                drawableId("fa_table"), drawableId("fa_database")
        };
        for (int i = 0; i < formatos.length; i++) {
            nombres[i] = Exporters.nombreFormato(formatos[i]);
            RadioButton rb = new RadioButton(this);
            rb.setId(100 + i);
            SpannableStringBuilder textoFormato = new SpannableStringBuilder(nombres[i]);
            if (formatos[i] == Exporters.FMT_DBF_V1) {
                // La etiqueta va en amarillo quemado; "Predetrm." conserva el color del tema.
                int inicio = textoFormato.length();
                textoFormato.append("   Predetrm.");
                textoFormato.setSpan(new StyleSpan(android.graphics.Typeface.BOLD),
                        0, textoFormato.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                textoFormato.setSpan(new ForegroundColorSpan(AMARILLO_VISIBLE),
                        0, inicio, Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
                textoFormato.setSpan(new ForegroundColorSpan(BS_SUCCESS),
                        inicio, textoFormato.length(), Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
            rb.setText(textoFormato);
            rb.setTextSize(16);
            rb.setTextColor(TEXTO);
            rb.setCompoundDrawablesWithIntrinsicBounds(iconoBlanco(iconosFormato[i]), null, null, null);
            rb.setCompoundDrawablePadding(dp(8));
            if (formatos[i] == formatoExportarSeleccionado) rb.setChecked(true);
            efectoPresionado(rb);
            grupo.addView(rb);
        }
        // Recuerda la opción elegida aunque se reconstruya la pantalla tras guardar.
        grupo.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (checkedId >= 100 && checkedId <= 105) {
                    formatoExportarSeleccionado = formatoDesdeId(checkedId);
                }
            }
        });
        v.addView(conMargen(grupo, 10));

        v.addView(conMargen(etiqueta(
                "El ZIP nomina.zip contendrá únicamente el formato seleccionado en las opciones.",
                14, false), 8));

        Button generar = boton("Exportar archivo acreditación bancaria (nomina.zip)", new View.OnClickListener() {
            @Override public void onClick(View view) { generarArchivo(filas, grupo); }
        });
        generar.setBackground(tarjeta(ACENTO_INVERSO, 0, 8, 0));
        generar.setTextColor(Color.WHITE);
        Button todo = boton("Exportar todos los formatos y BD (compactado)", new View.OnClickListener() {
            @Override public void onClick(View view) { generarZip(filas); }
        });
        Button imprimir = boton("Reporte Acredit.", new View.OnClickListener() {
            @Override public void onClick(View view) { imprimirListado(filas); }
        });
        Button imprimirTrabajadores = boton("Reporte Trabajadores",
                new View.OnClickListener() {
                    @Override public void onClick(View view) { imprimirFichaTrabajadores(); }
                });
        imprimir.setSingleLine(true);
        imprimirTrabajadores.setSingleLine(true);
        imprimir.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_print")), null, null, null);
        imprimirTrabajadores.setCompoundDrawablesWithIntrinsicBounds(
                iconoBlanco(drawableId("fa_print")), null, null, null);
        v.addView(conMargen(generar, 14));
        v.addView(conMargen(todo, 10));
        v.addView(conMargen(fila(imprimir, imprimirTrabajadores), 10));

        v.addView(conMargen(etiqueta(
                "Archivos generados (toque para abrir o compartir; mantenga pulsado para marcar):",
                15, true), 20));
        final ListView listaArchivos = new ListView(this);
        listaArchivos.setBackgroundColor(PANEL);
        listaArchivos.setDivider(new ColorDrawable(BORDE));
        listaArchivos.setDividerHeight(1);
        // Evita que el primer elemento aparezca resaltado al recibir el foco:
        // el feedback táctil ya lo da efectoPresionado(fila).
        listaArchivos.setSelector(new ColorDrawable(Color.TRANSPARENT));
        final List<File> archivos = new ArrayList<File>();
        Map<String, File> vistos = new LinkedHashMap<String, File>();
        // Solo se listan los archivos guardados en el teléfono. Las copias de
        // trabajo de /files/exports siguen generándose, pero nunca se muestran.
        for (File f : archivosGuardados()) {
            vistos.put(claveArchivo(f), f);
        }
        archivos.addAll(vistos.values());
        if (archivos.isEmpty()) {
            seleccionandoArchivos = false;
            seleccionArchivos.clear();
        }
        final ArrayAdapter<File> adaptadorArchivos = new ArrayAdapter<File>(this,
                android.R.layout.simple_list_item_1, archivos) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                LinearLayout fila = (convertView instanceof LinearLayout)
                        ? (LinearLayout) convertView : new LinearLayout(MainActivity.this);
                fila.removeAllViews();
                fila.setOrientation(LinearLayout.VERTICAL);
                fila.setPadding(dp(8), dp(8), dp(8), dp(8));
                File f = getItem(position);
                boolean marcado = seleccionandoArchivos
                        && seleccionArchivos.contains(f.getAbsolutePath());
                // La fila marcada cambia de color mientras el check esté activo.
                fila.setBackgroundColor(marcado ? ACENTO_SUAVE : Color.TRANSPARENT);
                String marca = seleccionandoArchivos ? (marcado ? "☑  " : "☐  ") : "";
                TextView nombre = new TextView(MainActivity.this);
                nombre.setText(marca + f.getName() + "  (" + tamanoArchivo(f) + ")");
                nombre.setTextSize(15);
                nombre.setTextColor(TEXTO);
                TextView ruta = new TextView(MainActivity.this);
                ruta.setText(rutaLegibleArchivo(f));
                ruta.setTextSize(11);
                ruta.setTextColor(TEXTO_SUAVE);
                fila.addView(nombre);
                fila.addView(ruta);
                efectoPresionado(fila);
                return fila;
            }
        };
        listaArchivos.setAdapter(adaptadorArchivos);
        // El ListView vive dentro de un ScrollView: se expande a la altura real de
        // todas sus filas para que el último archivo no quede cortado.
        listaArchivos.post(new Runnable() {
            @Override public void run() {
                int altura = listaArchivos.getPaddingTop() + listaArchivos.getPaddingBottom();
                int ancho = View.MeasureSpec.makeMeasureSpec(listaArchivos.getWidth(),
                        View.MeasureSpec.EXACTLY);
                for (int i = 0; i < adaptadorArchivos.getCount(); i++) {
                    View item = adaptadorArchivos.getView(i, null, listaArchivos);
                    item.measure(ancho, View.MeasureSpec.makeMeasureSpec(0,
                            View.MeasureSpec.UNSPECIFIED));
                    altura += item.getMeasuredHeight();
                }
                altura += listaArchivos.getDividerHeight()
                        * Math.max(0, adaptadorArchivos.getCount() - 1);
                ViewGroup.LayoutParams lp = listaArchivos.getLayoutParams();
                lp.height = altura + dp(4);
                listaArchivos.setLayoutParams(lp);
            }
        });

        final TextView contadorArchivos = etiqueta("", 13, false);

        // Barra de estado fija: se rellena más abajo, cuando ya existen los botones.
        final TextView estadoSeleccion = etiqueta("", 13, true);
        final TextView estadoDetalle = etiqueta("", 11, false);
        estadoDetalle.setTextColor(TEXTO_SUAVE);
        estadoDetalle.setGravity(Gravity.RIGHT);
        final LinearLayout barraEstado = new LinearLayout(this);
        barraEstado.setOrientation(LinearLayout.VERTICAL);
        barraEstado.setBackgroundColor(BARRA);
        barraEstado.setPadding(dp(14), dp(4), dp(14), dp(4));
        View separadorEstado = new View(this);
        separadorEstado.setBackgroundColor(BORDE);
        barraEstado.addView(separadorEstado,
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));

        final Runnable refrescarArchivos = new Runnable() {
            @Override public void run() {
                adaptadorArchivos.notifyDataSetChanged();
                List<File> marcados = archivosMarcados();
                String resumen = seleccionandoArchivos
                        ? marcados.size() + " de " + archivos.size() + " archivos marcados"
                        : archivos.size() + " archivo(s) disponible(s)";
                contadorArchivos.setText(resumen);
                estadoSeleccion.setText(resumen);
                estadoDetalle.setText(seleccionandoArchivos
                        ? tamanoLegible(bytesArchivos(marcados)) + " seleccionados"
                        : "Toque para abrir · mantenga para marcar");
                // Las acciones rápidas solo aparecen cuando hay al menos un archivo marcado.
                int visibilidad = marcados.isEmpty() ? View.GONE : View.VISIBLE;
                if (etiquetaBotonesBarraExportar != null) {
                    etiquetaBotonesBarraExportar.setVisibility(visibilidad);
                }
                if (botonesBarraExportar != null) {
                    botonesBarraExportar.setVisibility(visibilidad);
                }
            }
        };

        final LinearLayout accionesArchivos = new LinearLayout(this);
        accionesArchivos.setOrientation(LinearLayout.VERTICAL);
        accionesArchivos.setVisibility(seleccionandoArchivos ? View.VISIBLE : View.GONE);
        final Button seleccionarArchivos = boton("Seleccionar", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionandoArchivos = !seleccionandoArchivos;
                if (!seleccionandoArchivos) seleccionArchivos.clear();
                actualizarBotonSeleccion((Button) view, accionesArchivos, seleccionandoArchivos);
                refrescarArchivos.run();
            }
        });
        igualarBotones(seleccionarArchivos);

        listaArchivos.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override public void onItemClick(AdapterView<?> p, View view, int pos, long id) {
                File archivo = adaptadorArchivos.getItem(pos);
                if (seleccionandoArchivos) {
                    alternarSeleccionArchivo(archivo);
                    refrescarArchivos.run();
                } else {
                    mostrarAccionesArchivo(archivo);
                }
            }
        });
        listaArchivos.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override public boolean onItemLongClick(AdapterView<?> p, View view, int pos, long id) {
                if (!seleccionandoArchivos) {
                    seleccionandoArchivos = true;
                    actualizarBotonSeleccion(seleccionarArchivos, accionesArchivos, true);
                }
                alternarSeleccionArchivo(adaptadorArchivos.getItem(pos));
                refrescarArchivos.run();
                return true;
            }
        });

        final Button todosArchivos = boton("Seleccionar todos", new View.OnClickListener() {
            @Override public void onClick(View view) {
                for (File f : archivos) seleccionArchivos.add(f.getAbsolutePath());
                refrescarArchivos.run();
            }
        });
        final Button ningunoArchivos = boton("Deseleccionar todos", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionArchivos.clear();
                refrescarArchivos.run();
            }
        });
        ningunoArchivos.setBackground(tarjeta(BARRA, BORDE, 8, 1));
        final Button eliminarArchivos = boton("Eliminar seleccionados", new View.OnClickListener() {
            @Override public void onClick(View view) {
                if (seleccionArchivos.isEmpty()) {
                    aviso("Marque al menos un archivo");
                    return;
                }
                final int cantidad = seleccionArchivos.size();
                confirmarEliminar("Eliminar archivos",
                        "¿Eliminar " + cantidad + " archivo(s) marcado(s)? "
                                + "Esta acción no se puede deshacer.",
                        "SÍ, eliminar", new Runnable() {
                            @Override public void run() {
                                int borrados = 0;
                                for (String ruta : new HashSet<String>(seleccionArchivos)) {
                                    File f = new File(ruta);
                                    boolean borrado = f.delete();
                                    if (eliminarRegistroExportado(f.getName())) borrado = true;
                                    if (borrado) borrados++;
                                }
                                seleccionArchivos.clear();
                                seleccionandoArchivos = false;
                                mostrarExportar();
                                aviso(borrados + " archivo(s) eliminado(s)");
                            }
                        });
            }
        });
        final Button cancelarArchivos = boton("Cancelar selección", new View.OnClickListener() {
            @Override public void onClick(View view) {
                seleccionandoArchivos = false;
                seleccionArchivos.clear();
                actualizarBotonSeleccion(seleccionarArchivos, accionesArchivos, false);
                refrescarArchivos.run();
            }
        });
        accionesArchivos.addView(conMargen(fila(todosArchivos, ningunoArchivos), 0));
        accionesArchivos.addView(conMargen(fila(eliminarArchivos, cancelarArchivos), 10));

        // Acciones rápidas de la barra inferior fija: icono centrado, sin texto.
        String[] nombresBarra = {"MARCAR TODO", "COMPARTIR", "BORRAR", "CERRAR"};
        String[] descBarra = {"Marcar todos los archivos", "Compartir archivos marcados",
                "Borrar archivos marcados", "Cerrar selección"};
        int[] iconosBarra = {drawableId("fa_check"), drawableId("fa_share"),
                drawableId("fa_trash"), drawableId("fa_xmark")};
        // MARCAR TODO usa el acento del tema contrario (verde en AZUL y azul en
        // OSCURO) para no confundirse con COMPARTIR, que va con el acento del tema.
        int[] fondosBarra = {ACENTO_INVERSO, ACENTO, PELIGRO, BARRA};
        View.OnClickListener[] listenersBarra = {
            new View.OnClickListener() {
                @Override public void onClick(View view) {
                    for (File f : archivos) seleccionArchivos.add(f.getAbsolutePath());
                    refrescarArchivos.run();
                }
            },
            new View.OnClickListener() {
                @Override public void onClick(View view) {
                    List<File> marcados = archivosMarcados();
                    if (marcados.isEmpty()) {
                        aviso("Marque al menos un archivo");
                        return;
                    }
                    mostrarCompartirArchivo(marcados);
                }
            },
            new View.OnClickListener() {
                @Override public void onClick(View view) { eliminarArchivos.performClick(); }
            },
            new View.OnClickListener() {
                @Override public void onClick(View view) { cancelarArchivos.performClick(); }
            }
        };
        ImageButton[] botonesBarra = new ImageButton[iconosBarra.length];
        for (int i = 0; i < iconosBarra.length; i++) {
            boolean cerrar = i == iconosBarra.length - 1;
            botonesBarra[i] = botonAccionIcono(iconosBarra[i], fondosBarra[i],
                    cerrar ? Color.WHITE : 0, cerrar ? dp(20) : dp(18),
                    descBarra[i], listenersBarra[i]);
        }

        LinearLayout infoBarra = new LinearLayout(this);
        infoBarra.setOrientation(LinearLayout.HORIZONTAL);
        infoBarra.addView(estadoSeleccion, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 3f));
        infoBarra.addView(estadoDetalle, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 2f));
        barraEstado.addView(infoBarra);

        TextView etiquetaAcciones = etiqueta("ACCIONES RÁPIDAS SOBRE LA SELECCIÓN", 11, true);
        etiquetaAcciones.setTypeface(null, android.graphics.Typeface.BOLD);
        etiquetaAcciones.setTextColor(TEXTO_SUAVE);
        etiquetaAcciones.setGravity(Gravity.CENTER);
        etiquetaBotonesBarraExportar = etiquetaAcciones;
        botonesBarraExportar = filaConEtiquetas(nombresBarra, botonesBarra);
        barraEstado.addView(conMargen(etiquetaBotonesBarraExportar, 2));
        barraEstado.addView(conMargen(botonesBarraExportar, 1));

        if (!archivos.isEmpty()) {
            // Las acciones de selección solo se muestran en la barra inferior fija.
            LinearLayout.LayoutParams lpLista = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpLista.topMargin = dp(8);
            v.addView(listaArchivos, lpLista);
        } else {
            v.addView(conMargen(etiqueta("Aún no hay archivos generados.", 14, false), 8));
        }
        refrescarArchivos.run();

        scroll.addView(v);
        LinearLayout pantalla = new LinearLayout(this);
        pantalla.setOrientation(LinearLayout.VERTICAL);
        pantalla.addView(scroll, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        pantalla.addView(barraEstado, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        contenido.addView(pantalla, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    /** Traduce el id del radio button al formato real (la opción XLSX va antes que DB3). */
    private static int formatoDesdeId(int id) {
        if (id == 101) return Exporters.FMT_DBF_V2;
        if (id == 102) return Exporters.FMT_XML;
        if (id == 103) return Exporters.FMT_CSV;
        if (id == 104) return Exporters.FMT_XLSX;
        if (id == 105) return Exporters.FMT_DB3;
        return Exporters.FMT_DBF_V1;
    }

    private void generarArchivo(List<Acreditacion> filas, RadioGroup grupo) {
        int fmt = formatoDesdeId(grupo.getCheckedRadioButtonId());

        formatoExportarSeleccionado = fmt;
        if (filas.isEmpty() && fmt != Exporters.FMT_DB3) {
            aviso("No hay filas de acreditación para exportar");
            return;
        }

        try {
            byte[] datos;
            switch (fmt) {
                case Exporters.FMT_DBF_V2:
                    datos = Exporters.generarDbf(filas, true);
                    break;
                case Exporters.FMT_XML:
                    datos = Exporters.generarXml(filas);
                    break;
                case Exporters.FMT_CSV:
                    datos = Exporters.generarCsv(filas);
                    break;
                case Exporters.FMT_XLSX:
                    datos = Exporters.generarXlsx(filas);
                    break;
                case Exporters.FMT_DB3:
                    datos = Exporters.generarDb3(this);
                    break;
                default:
                    datos = Exporters.generarDbf(filas, false);
                    break;
            }
            String nombreInterno = "nomina." + Exporters.extension(fmt);
            Map<String, byte[]> contenido = new LinkedHashMap<String, byte[]>();
            contenido.put(nombreInterno, datos);
            byte[] zip = Exporters.composeZip(contenido);
            Exporters.guardar(this, "nomina.zip", zip);
            solicitarGuardado("nomina.zip", zip, "Generado con " + nombreInterno);
        } catch (IOException e) {
            aviso("Error al generar: " + e.getMessage());
        }
    }

    private void generarZip(List<Acreditacion> filas) {
        if (filas.isEmpty()) {
            aviso("No hay filas de acreditación para exportar");
            return;
        }
        try {
            byte[] zip = Exporters.paqueteCompleto(this, filas);
            String nombre = "nomina_completo.zip";
            Exporters.guardar(this, nombre, zip);
            solicitarGuardado(nombre, zip, "Generado con 7 archivos");
        } catch (Exception e) {
            aviso("Error al generar ZIP: " + e.getMessage());
        }
    }

    private void imprimirListado(List<Acreditacion> filas) {
        if (filas.isEmpty()) {
            aviso("No hay filas para imprimir");
            return;
        }
        final byte[] pdf;
        try {
            pdf = Exporters.generarPdf(this, "LISTADO DE ACREDITACIÓN BANCARIA", filas);
        } catch (IOException e) {
            aviso("Error al generar el PDF: " + e.getMessage());
            return;
        }
        lanzarImpresion(pdf, "nomina_listado.pdf", "Listado de acreditación");
    }

    /** Imprime la ficha de trabajadores con el mismo formato que el listado de acreditación. */
    private void imprimirFichaTrabajadores() {
        List<Trabajador> filas = db.listaTrabajadores("");
        if (filas.isEmpty()) {
            aviso("No hay trabajadores para imprimir");
            return;
        }
        final byte[] pdf;
        try {
            pdf = Exporters.generarFichaTrabajadoresPdf(this, filas);
        } catch (IOException e) {
            aviso("Error al generar el PDF: " + e.getMessage());
            return;
        }
        lanzarImpresion(pdf, "ficha_trabajadores.pdf", "Datos de trabajadores");
    }

    private void lanzarImpresion(final byte[] pdf, final String nombre, String tituloImpresion) {
        PrintManager pm = (PrintManager) getSystemService(Context.PRINT_SERVICE);
        if (pm == null) {
            aviso("El servicio de impresión no está disponible");
            return;
        }
        PrintDocumentAdapter adapter = new PrintDocumentAdapter() {
            @Override
            public void onLayout(PrintAttributes oldAttributes, PrintAttributes newAttributes,
                                 CancellationSignal cancellationSignal, LayoutResultCallback callback,
                                 Bundle extras) {
                PrintDocumentInfo info = new PrintDocumentInfo.Builder(nombre)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build();
                callback.onLayoutFinished(info, true);
            }

            @Override
            public void onWrite(PageRange[] pages, ParcelFileDescriptor destino,
                                CancellationSignal cancellationSignal, WriteResultCallback callback) {
                try {
                    FileOutputStream out = new FileOutputStream(destino.getFileDescriptor());
                    out.write(pdf);
                    out.flush();
                    callback.onWriteFinished(new PageRange[]{PageRange.ALL_PAGES});
                } catch (IOException e) {
                    callback.onWriteFailed(e.getMessage());
                }
            }
        };
        pm.print(tituloImpresion, adapter, new PrintAttributes.Builder().build());
    }

    private void alternarSeleccionArchivo(File archivo) {
        String clave = archivo.getAbsolutePath();
        if (!seleccionArchivos.remove(clave)) seleccionArchivos.add(clave);
    }

    /** Archivos marcados que siguen existiendo (los borrados se descartan). */
    private List<File> archivosMarcados() {
        List<File> lista = new ArrayList<File>();
        for (String ruta : seleccionArchivos) {
            File f = new File(ruta);
            if (archivoDisponible(f)) lista.add(f);
        }
        return lista;
    }

    /**
     * Un archivo exportado puede existir solo como documento de MediaStore (sin
     * ruta de archivo visible). Se comprueba el registro para no descartarlo al
     * marcarlo, compartirlo o contar su tamaño.
     */
    private boolean archivoDisponible(File archivo) {
        if (archivo.exists()) return true;
        String uriTexto = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE)
                .getString(archivo.getName(), null);
        return uriTexto != null && documentoExiste(uriTexto);
    }

    /** Borra todas las copias de trabajo de files/exports al reiniciar la base. */
    private void vaciarArchivosInternos() {
        File raiz = new File(getFilesDir(), "exports");
        File[] contenido = raiz.listFiles();
        if (contenido == null) return;
        for (File f : contenido) borrarRecursivo(f);
    }

    private void borrarRecursivo(File f) {
        if (f.isDirectory()) {
            File[] hijos = f.listFiles();
            if (hijos != null) {
                for (File h : hijos) borrarRecursivo(h);
            }
        }
        if (f.exists()) f.delete();
    }

    /** Bytes totales de una lista, usando el tamaño guardado si el sistema no lo expone. */
    private long bytesArchivos(List<File> lista) {
        long total = 0;
        SharedPreferences prefs = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE);
        for (File f : lista) {
            long n = f.length();
            if (n == 0) n = prefs.getLong(f.getName() + "_size", 0);
            total += n;
        }
        return total;
    }

    /** Menú propio para abrir o compartir un archivo ya generado. */
    private void mostrarAccionesArchivo(final File archivo) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        LinearLayout caja = cajaOpciones("ARCHIVO GENERADO", archivo.getName(),
                tamanoArchivo(archivo) + ". Elija qué desea hacer con este archivo.",
                ACENTO, "fa_archive");
        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("Abrir archivo", drawableId("fa_check"), ACENTO,
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        abrirArchivo(archivo);
                    }
                }));
        botones.addView(botonOpcion("Compartir archivo", drawableId("fa_share"), ACENTO_INVERSO,
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        mostrarCompartirArchivo(archivo);
                    }
                }));
        botones.addView(botonOpcion("Cancelar", drawableId("fa_xmark"), BARRA,
                new Runnable() {
                    @Override public void run() { dialog.dismiss(); }
                }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    private Uri uriDeArchivo(File archivo) {
        SharedPreferences prefs = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE);
        String guardado = prefs.getString(archivo.getName(), null);
        if (guardado != null && !guardado.isEmpty()) {
            Uri uri = Uri.parse(guardado);
            String nombreGuardado = nombreDocumento(uri);
            // Un registro antiguo puede apuntar al último número (_1, _2...); se valida.
            if (nombreGuardado == null || nombreGuardado.equals(archivo.getName())) return uri;
        }
        String ruta = prefs.getString(archivo.getName() + "_ruta", null);
        if (ruta != null && ruta.startsWith("/storage/emulated/0/")) {
            String relativa = ruta.substring("/storage/emulated/0/".length());
            Uri media = uriMediaStore(relativa, archivo.getName());
            if (media != null) return media;
        }
        return AppFileProvider.uriPara(archivo);
    }

    /** Nombre real de un documento guardado, para detectar registros desactualizados. */
    private String nombreDocumento(Uri uri) {
        Cursor c = null;
        try {
            c = getContentResolver().query(uri,
                    new String[]{android.provider.OpenableColumns.DISPLAY_NAME}, null, null, null);
            if (c != null && c.moveToFirst()) return c.getString(0);
        } catch (Exception ignorado) {
            // El permiso pudo caducar; se mantiene el URI registrado.
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    /** Localiza en MediaStore un archivo ya guardado en una carpeta relativa. */
    private Uri uriMediaStore(String carpetaRelativa, String nombre) {
        Cursor c = null;
        try {
            c = getContentResolver().query(MediaStore.Files.getContentUri("external"),
                    new String[]{MediaStore.Files.FileColumns._ID},
                    MediaStore.Files.FileColumns.RELATIVE_PATH + "=? AND "
                            + MediaStore.Files.FileColumns.DISPLAY_NAME + "=?",
                    new String[]{carpetaRelativa + "/", nombre}, null);
            if (c != null && c.moveToFirst()) {
                return android.content.ContentUris.withAppendedId(
                        MediaStore.Files.getContentUri("external"), c.getLong(0));
            }
        } catch (Exception ignorado) {
            // Si no se puede consultar, se usa el proveedor de archivos de la app.
        } finally {
            if (c != null) c.close();
        }
        return null;
    }

    private String tipoDeArchivo(Uri uri) {
        String tipo = getContentResolver().getType(uri);
        return tipo == null ? "application/octet-stream" : tipo;
    }

    private void abrirArchivo(File archivo) {
        abrirDocumento(uriDeArchivo(archivo));
    }

    /** Abre el archivo exportado, ya sea por ruta real o por Uri de almacenamiento. */
    private void abrirDocumento(Uri uri) {
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setDataAndType(uri, tipoDeArchivo(uri));
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        try {
            startActivity(intent);
        } catch (Exception e) {
            aviso("No hay una aplicación para abrir este archivo");
        }
    }

    /** Submenú para compartir por correo, WhatsApp, Zapya o Bluetooth. */
    private void mostrarCompartirArchivo(File archivo) {
        List<File> lista = new ArrayList<File>();
        lista.add(archivo);
        mostrarCompartirArchivo(lista);
    }

    /** Variante del submenú para varios archivos marcados en la lista de EXPORTAR. */
    private void mostrarCompartirArchivo(final List<File> archivos) {
        if (archivos == null || archivos.isEmpty()) {
            aviso("Marque al menos un archivo");
            return;
        }
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(true);

        String titulo = archivos.size() == 1
                ? archivos.get(0).getName() : archivos.size() + " archivos marcados";
        String detalle = "Elija el medio por el que desea enviar el archivo"
                + (archivos.size() > 1 ? "s." : ".");
        LinearLayout caja = cajaOpciones("COMPARTIR ARCHIVO", titulo, detalle,
                BS_SUCCESS, "fa_share");
        LinearLayout botones = botonesOpciones();
        botones.addView(botonOpcion("Correo (Gmail)", drawableId("fa_gmail"), 0xFFEA4335,
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        compartirPorCorreo(archivos);
                    }
                }));
        botones.addView(botonOpcion("WhatsApp", drawableId("fa_whatsapp"), 0xFF128C7E,
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        compartirPorWhatsApp(archivos);
                    }
                }));
        botones.addView(botonOpcion("Zapya", drawableId("fa_zapya"), 0xFFE53935, 30,
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        compartirPorZapya(archivos);
                    }
                }));
        botones.addView(botonOpcion("Bluetooth", drawableId("fa_cloud"), COLOR_BLUETOOTH,
                new Runnable() {
                    @Override public void run() {
                        dialog.dismiss();
                        compartirPorBluetooth(archivos);
                    }
                }));
        botones.addView(botonOpcion("Cancelar", drawableId("fa_xmark"), BARRA,
                new Runnable() {
                    @Override public void run() { dialog.dismiss(); }
                }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    /** Prepara ACTION_SEND para uno o ACTION_SEND_MULTIPLE para varios archivos. */
    private Intent intentCompartir(List<File> archivos) {
        ArrayList<Uri> uris = new ArrayList<Uri>();
        for (File archivo : archivos) uris.add(uriDeArchivo(archivo));
        Uri primera = uris.get(0);
        Intent intent = new Intent(archivos.size() == 1
                ? Intent.ACTION_SEND : Intent.ACTION_SEND_MULTIPLE);
        if (archivos.size() == 1) {
            intent.setType(tipoDeArchivo(primera));
            intent.putExtra(Intent.EXTRA_STREAM, primera);
            intent.setClipData(ClipData.newUri(
                    getContentResolver(), archivos.get(0).getName(), primera));
        } else {
            intent.setType("*/*");
            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            ClipData clip = ClipData.newUri(
                    getContentResolver(), archivos.get(0).getName(), primera);
            for (int i = 1; i < uris.size(); i++) clip.addItem(new ClipData.Item(uris.get(i)));
            intent.setClipData(clip);
        }
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
        return intent;
    }

    private boolean lanzarCompartir(Intent intent) {
        try {
            startActivity(intent);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private void compartirPorCorreo(List<File> archivos) {
        String asunto = archivos.size() == 1
                ? "Archivo " + archivos.get(0).getName() : archivos.size() + " archivos";
        String texto = "Adjunto " + asunto + ".";
        Intent correo = intentCompartir(archivos);
        correo.setPackage("com.google.android.gm");
        correo.putExtra(Intent.EXTRA_SUBJECT, asunto);
        correo.putExtra(Intent.EXTRA_TEXT, texto);
        if (lanzarCompartir(correo)) return;

        Intent alterno = intentCompartir(archivos);
        alterno.putExtra(Intent.EXTRA_SUBJECT, asunto);
        alterno.putExtra(Intent.EXTRA_TEXT, texto);
        if (!lanzarCompartir(Intent.createChooser(alterno, "Enviar por correo"))) {
            aviso("Gmail no está instalado en este teléfono");
        }
    }

    private void compartirPorWhatsApp(List<File> archivos) {
        Intent whatsapp = intentCompartir(archivos);
        whatsapp.setPackage("com.whatsapp");
        if (lanzarCompartir(whatsapp)) return;

        Intent business = intentCompartir(archivos);
        business.setPackage("com.whatsapp.w4b");
        if (!lanzarCompartir(business)) {
            aviso("WhatsApp no está instalado en este teléfono");
        }
    }

    private void compartirPorZapya(List<File> archivos) {
        Intent zapya = intentCompartir(archivos);
        zapya.setPackage("com.dewmobile.kuaiya.play");
        if (lanzarCompartir(zapya)) return;

        Intent alterno = intentCompartir(archivos);
        alterno.setPackage("com.dewmobile.kuaiya");
        if (!lanzarCompartir(alterno)) {
            aviso("Zapya no está instalado en este teléfono");
        }
    }

    private void compartirPorBluetooth(List<File> archivos) {
        Intent bluetooth = intentCompartir(archivos);
        bluetooth.setPackage("com.android.bluetooth");
        if (lanzarCompartir(bluetooth)) return;

        Intent alterno = intentCompartir(archivos);
        if (!lanzarCompartir(Intent.createChooser(alterno, "Compartir por Bluetooth"))) {
            aviso("Bluetooth no está disponible en este teléfono");
        }
    }

    /**
     * En lugar de abrir el menú “Compartir”, pide al usuario que elija la carpeta
     * del teléfono donde debe quedar guardada la exportación.
     */
    private void solicitarGuardado(final String nombre, final byte[] datos, String detalle) {
        solicitarGuardado(nombre, datos, detalle, false);
    }

    /**
     * Pide el destino de exportación. Si conCrc es true (DBF de Domiciliación),
     * después de guardar el archivo se crea junto a él un .txt con su código.
     */
    private void solicitarGuardado(final String nombre, final byte[] datos, String detalle,
                                   final boolean conCrc) {
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Translucent_NoTitleBar);
        dialog.setCancelable(false);
        dialog.setCanceledOnTouchOutside(false);

        LinearLayout caja = cajaOpciones("DESTINO DE EXPORTACIÓN", "Guardar en el teléfono",
                detalle + (conCrc ? ". También se guardará su código CRC en un archivo con el mismo nombre (.txt)." : "")
                        + " Guarde en " + CARPETA_EXPORTACION
                        + " o elija otra carpeta para " + nombre
                        + ". Si ya existe, se numerará automáticamente.",
                BS_SUCCESS, "fa_archive");
        LinearLayout botones = botonesOpciones();
        final String rutaImplicita = Build.VERSION.SDK_INT >= 29
                ? "/storage/emulated/0/" + Environment.DIRECTORY_DOCUMENTS + "/"
                        + CARPETA_EXPORTACION
                : "/storage/emulated/0/" + Environment.DIRECTORY_DOCUMENTS + "/"
                        + CARPETA_EXPORTACION;
        LinearLayout implicita = new LinearLayout(this);
        implicita.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpImplicita = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpImplicita.topMargin = dp(10);
        implicita.setLayoutParams(lpImplicita);
        Button botonImplicita = botonOpcion("Ubicación implícita", drawableId("fa_archive"),
                ACENTO_INVERSO, new Runnable() {
                    @Override public void run() {
                        pendienteNombre = nombre;
                        pendienteDatos = datos;
                        pendienteCrc = conCrc;
                        dialog.dismiss();
                        guardarEnBancoAcred();
                    }
                });
        botonImplicita.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        implicita.addView(botonImplicita);
        TextView destinoImplicita = new TextView(this);
        destinoImplicita.setText(rutaImplicita);
        destinoImplicita.setTextSize(11);
        destinoImplicita.setTextColor(TEXTO_SUAVE);
        destinoImplicita.setGravity(Gravity.CENTER);
        implicita.addView(destinoImplicita, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        botones.addView(implicita);
        botones.addView(botonOpcion("Elegir carpeta", drawableId("fa_download"), ACENTO_INVERSO,
                new Runnable() {
                    @Override public void run() {
                        pendienteNombre = nombre;
                        pendienteDatos = datos;
                        pendienteCrc = conCrc;
                        dialog.dismiss();
                        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT_TREE);
                        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION
                                | Intent.FLAG_GRANT_WRITE_URI_PERMISSION
                                | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
                        try {
                            startActivityForResult(intent, REQ_GUARDAR);
                        } catch (Exception e) {
                            aviso("No hay un administrador de archivos disponible");
                        }
                    }
                }));
        botones.addView(botonOpcion("Cancelar", drawableId("fa_xmark"), BARRA, new Runnable() {
            @Override public void run() { dialog.dismiss(); }
        }));
        caja.addView(botones);
        mostrarModal(dialog, caja, 420);
    }

    /** Copia el archivo generado al árbol de documentos elegido por el usuario. */
    private void guardarEnCarpeta(Uri arbol) {
        if (pendienteDatos == null || pendienteNombre == null) return;
        final byte[] datos = pendienteDatos;
        final String nombrePedido = pendienteNombre;
        final boolean conCrc = pendienteCrc;
        pendienteDatos = null;
        pendienteNombre = null;
        pendienteCrc = false;
        ContentResolver resolver = getContentResolver();
        try {
            resolver.takePersistableUriPermission(arbol, Intent.FLAG_GRANT_READ_URI_PERMISSION
                    | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        } catch (Exception ignorado) {
            // Algunos proveedores no conceden permiso persistente; la copia igual se realiza.
        }

        String nombre = nombreLibre(arbol, nombrePedido);
        java.io.OutputStream salida = null;
        try {
            // ACTION_OPEN_DOCUMENT_TREE devuelve un URI de árbol, pero createDocument
            // exige el URI de documento correspondiente a esa carpeta.
            Uri carpeta = DocumentsContract.buildDocumentUriUsingTree(arbol,
                    DocumentsContract.getTreeDocumentId(arbol));
            Uri documento = DocumentsContract.createDocument(resolver, carpeta,
                    "application/octet-stream", nombre);
            if (documento == null) {
                aviso("No se pudo guardar en la carpeta elegida");
                return;
            }
            salida = resolver.openOutputStream(documento, "w");
            if (salida == null) throw new IOException("Salida no disponible");
            salida.write(datos);
            salida.flush();
            salida.close();
            salida = null;
            String rutaGuardada = rutaDeArbol(arbol);
            // Se registra únicamente el nombre con el que quedó el documento. Antes
            // se guardaba también el nombre pedido y, cuando el proveedor numeraba
            // el archivo (nomina_1.zip), ese registro extra aparecía luego en la
            // lista como un «archivo fantasma» que no existía en la carpeta.
            String nombreReal = nombreDocumento(documento);
            if (nombreReal == null || nombreReal.isEmpty()) nombreReal = nombre;
            registrarExportado(nombreReal, documento, rutaGuardada, datos.length);

            String crcNombre = null;
            String crcCodigo = null;
            if (conCrc) {
                try {
                    crcCodigo = calcularCrcGuardado(documento, nombreReal, datos.length);
                    String nombreCrcDeseado = ArchivoInfo.nombreBase(nombreReal) + ".txt";
                    String nombreCrc = nombreLibre(arbol, nombreCrcDeseado);
                    Uri documentoCrc = DocumentsContract.createDocument(resolver, carpeta,
                            "application/octet-stream", nombreCrc);
                    if (documentoCrc == null) throw new IOException("No se pudo crear el archivo CRC");
                    String fechaCrc = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss",
                            java.util.Locale.getDefault()).format(new java.util.Date());
                    byte[] bytesCrc = construirTextoCrcTxt(crcCodigo, nombreReal, fechaCrc,
                            rutaGuardada, nombreCrc).getBytes(StandardCharsets.UTF_8);
                    java.io.OutputStream salidaCrc = null;
                    try {
                        salidaCrc = resolver.openOutputStream(documentoCrc, "w");
                        if (salidaCrc == null) throw new IOException("Salida CRC no disponible");
                        salidaCrc.write(bytesCrc);
                        salidaCrc.flush();
                    } finally {
                        if (salidaCrc != null) {
                            try { salidaCrc.close(); } catch (IOException ignorado) { }
                        }
                    }
                    crcNombre = nombreDocumento(documentoCrc);
                    if (crcNombre == null || crcNombre.isEmpty()) crcNombre = nombreCrc;
                    registrarExportado(crcNombre, documentoCrc, rutaGuardada, bytesCrc.length);
                } catch (Exception eCrc) {
                    crcCodigo = null;
                    crcNombre = null;
                }
            }
            modalGuardado(nombreReal, rutaGuardada, documento, crcNombre, crcCodigo);
        } catch (Exception e) {
            aviso("Error al guardar: " + e.getMessage());
        } finally {
            if (salida != null) {
                try { salida.close(); } catch (IOException ignorado) { }
            }
        }
    }

    /**
     * Calcula el CRC de un DBF recién guardado con su nombre, tamaño y última
     * modificación reales. Si el proveedor no informa la fecha, se usa el reloj.
     */
    private String calcularCrcGuardado(Uri documento, String nombreRespaldo, long tamanoRespaldo) {
        ArchivoInfo info = ArchivoInfo.desdeUri(this, documento, nombreRespaldo, tamanoRespaldo);
        long mtime = info.lastModifiedRaw;
        long ahora = System.currentTimeMillis();
        // En Android 7 el proveedor trunca la fecha a segundos; si el archivo
        // acaba de escribirse, se recuperan los milisegundos con el reloj para
        // que el .crc coincida con el redondeo de 2 s que hará gencrc.exe.
        if (mtime > 0 && Math.floorMod(mtime, 1000L) == 0L
                && Math.abs(ahora - mtime) < 2000L) {
            mtime = ahora;
        }
        return Crc.calcularDesdeArchivo(info.nombre, mtime, info.tamano,
                "", "", "", "Android").resultado.etiqueta;
    }

    /**
     * Guarda sin abrir el selector: crea/usa la carpeta BancoAcred en el almacenamiento.
     * Android 10+ impide escribir en la raíz mediante MediaStore; se intenta primero
     * la raíz y, si el proveedor lo rechaza, se usa Documentos/BancoAcred (que se
     * crea automáticamente y queda visible en el administrador de archivos).
     */
    private void guardarEnBancoAcred() {
        if (pendienteDatos == null || pendienteNombre == null) return;
        final byte[] datos = pendienteDatos;
        final String nombre = pendienteNombre;
        final boolean conCrc = pendienteCrc;
        pendienteDatos = null;
        pendienteNombre = null;
        pendienteCrc = false;
        String ruta = Build.VERSION.SDK_INT >= 29
                ? "/storage/emulated/0/" + CARPETA_EXPORTACION
                : "/storage/emulated/0/" + Environment.DIRECTORY_DOCUMENTS + "/"
                        + CARPETA_EXPORTACION;
        java.io.OutputStream salida = null;
        Uri documento = null;
        boolean pendienteMediaStore = false;
        String nombreReal = nombre;
        Uri arbolRaiz = null;
        Uri carpetaDoc = null;
        String relPathMedia = null;
        File carpetaArchivo = null;
        File archivoDestino = null;
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                // 1) Raíz del almacenamiento (sin pedir carpeta al usuario).
                try {
                    arbolRaiz = DocumentsContract.buildTreeDocumentUri(
                            "com.android.externalstorage.documents", "primary:");
                    Uri raiz = DocumentsContract.buildDocumentUriUsingTree(arbolRaiz, "primary:");
                    Uri carpeta = DocumentsContract.createDocument(getContentResolver(), raiz,
                            DocumentsContract.Document.MIME_TYPE_DIR, CARPETA_EXPORTACION);
                    if (carpeta != null) {
                        Set<String> existentes = new HashSet<String>();
                        Uri hijos = DocumentsContract.buildChildDocumentsUriUsingTree(
                                arbolRaiz, DocumentsContract.getDocumentId(carpeta));
                        Cursor c = null;
                        try {
                            c = getContentResolver().query(hijos,
                                    new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},
                                    null, null, null);
                            if (c != null) {
                                while (c.moveToNext()) existentes.add(c.getString(0));
                            }
                        } catch (Exception ignorado) {
                            // Sin listado se usa el nombre original.
                        } finally {
                            if (c != null) c.close();
                        }
                        String destino = nombreEnumerado(nombre, existentes);
                        documento = DocumentsContract.createDocument(getContentResolver(), carpeta,
                                "application/octet-stream", destino);
                        if (documento != null) {
                            nombreReal = destino;
                            carpetaDoc = carpeta;
                        } else {
                            arbolRaiz = null;
                        }
                    } else {
                        arbolRaiz = null;
                    }
                } catch (Exception ignorado) {
                    documento = null;
                    arbolRaiz = null;
                    carpetaDoc = null;
                }
                // 2) Respaldo permitido por el sistema en Android 10+.
                if (documento == null) {
                    File documentsDir = new File(Environment.getExternalStorageDirectory(),
                            Environment.DIRECTORY_DOCUMENTS);
                    if (!documentsDir.exists()) documentsDir.mkdirs();
                    ruta = "/storage/emulated/0/" + Environment.DIRECTORY_DOCUMENTS
                            + "/" + CARPETA_EXPORTACION;
                    relPathMedia = Environment.DIRECTORY_DOCUMENTS + "/" + CARPETA_EXPORTACION;
                    Set<String> existentes = nombresEnMediaStore(relPathMedia);
                    String destino = nombreEnumerado(nombre, existentes);
                    nombreReal = destino;
                    ContentValues valores = new ContentValues();
                    valores.put(MediaStore.Files.FileColumns.DISPLAY_NAME, destino);
                    valores.put(MediaStore.Files.FileColumns.MIME_TYPE, "application/octet-stream");
                    valores.put(MediaStore.Files.FileColumns.RELATIVE_PATH, relPathMedia);
                    valores.put(MediaStore.Files.FileColumns.IS_PENDING, 1);
                    documento = getContentResolver().insert(
                            MediaStore.Files.getContentUri("external"), valores);
                    if (documento == null) throw new IOException("No se pudo crear el archivo");
                    pendienteMediaStore = true;
                }
                Cursor cur = getContentResolver().query(documento,
                        new String[]{MediaStore.MediaColumns.DISPLAY_NAME}, null, null, null);
                if (cur != null) {
                    if (cur.moveToFirst()) {
                        String real = cur.getString(0);
                        if (real != null && !real.isEmpty()) nombreReal = real;
                    }
                    cur.close();
                }
                salida = getContentResolver().openOutputStream(documento, "w");
            } else {
                File documentsDir = new File(Environment.getExternalStorageDirectory(),
                        Environment.DIRECTORY_DOCUMENTS);
                if (!documentsDir.exists() && !documentsDir.mkdirs())
                    throw new IOException("No se pudo crear la carpeta Documents");
                carpetaArchivo = new File(documentsDir, CARPETA_EXPORTACION);
                if (!carpetaArchivo.exists() && !carpetaArchivo.mkdirs())
                    throw new IOException("No se pudo crear la carpeta");
                Set<String> existentes = new HashSet<String>();
                File[] archivos = carpetaArchivo.listFiles();
                if (archivos != null) {
                    for (File f : archivos) existentes.add(f.getName());
                }
                String destino = nombreEnumerado(nombre, existentes);
                nombreReal = destino;
                archivoDestino = new File(carpetaArchivo, destino);
                salida = new FileOutputStream(archivoDestino);
            }
            if (salida == null) throw new IOException("Salida no disponible");
            salida.write(datos);
            salida.flush();
            salida.close();
            salida = null;
            if (pendienteMediaStore) {
                ContentValues listo = new ContentValues();
                listo.put(MediaStore.Files.FileColumns.IS_PENDING, 0);
                getContentResolver().update(documento, listo, null, null);
            }
            Uri uriGuardado = documento == null ? Uri.EMPTY : documento;
            // Solo el nombre real: un alias con el nombre pedido quedaría como
            // fila fantasma si el sistema renombró el archivo (_1, _2...).
            String nombreFinal = nombreReal == null || nombreReal.isEmpty()
                    ? nombre : nombreReal;
            registrarExportado(nombreFinal, uriGuardado, ruta, datos.length);

            String crcNombre = null;
            String crcCodigo = null;
            if (conCrc) {
                try {
                    String crc;
                    if (archivoDestino != null) {
                        long mtime = archivoDestino.lastModified();
                        long ahora = System.currentTimeMillis();
                        if (mtime > 0 && Math.floorMod(mtime, 1000L) == 0L
                                && Math.abs(ahora - mtime) < 2000L) {
                            mtime = ahora;
                        }
                        crc = Crc.calcularDesdeArchivo(archivoDestino.getName(),
                                mtime, archivoDestino.length(),
                                "", "", "", "Archivo").resultado.etiqueta;
                    } else {
                        crc = calcularCrcGuardado(documento, nombreFinal, datos.length);
                    }
                    String nombreCrcDeseado = ArchivoInfo.nombreBase(nombreFinal) + ".txt";
                    if (carpetaDoc != null && arbolRaiz != null) {
                        String nombreCrc = nombreLibreEnCarpeta(arbolRaiz, carpetaDoc,
                                nombreCrcDeseado);
                        Uri docCrc = DocumentsContract.createDocument(getContentResolver(),
                                carpetaDoc, "application/octet-stream", nombreCrc);
                        if (docCrc == null) throw new IOException("No se pudo crear el archivo CRC");
                        String fechaCrc = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss",
                                java.util.Locale.getDefault()).format(new java.util.Date());
                        byte[] bytesCrc = construirTextoCrcTxt(crc, nombreFinal, fechaCrc,
                                ruta, nombreCrc).getBytes(StandardCharsets.UTF_8);
                        java.io.OutputStream salidaCrc = null;
                        try {
                            salidaCrc = getContentResolver().openOutputStream(docCrc, "w");
                            if (salidaCrc == null) throw new IOException("Salida CRC no disponible");
                            salidaCrc.write(bytesCrc);
                            salidaCrc.flush();
                        } finally {
                            if (salidaCrc != null) {
                                try { salidaCrc.close(); } catch (IOException ignorado) { }
                            }
                        }
                        crcNombre = nombreDocumento(docCrc);
                        if (crcNombre == null || crcNombre.isEmpty()) crcNombre = nombreCrc;
                        registrarExportado(crcNombre, docCrc, ruta, bytesCrc.length);
                    } else if (relPathMedia != null) {
                        Set<String> existentes = nombresEnMediaStore(relPathMedia);
                        String nombreCrc = nombreEnumerado(nombreCrcDeseado, existentes);
                        String fechaCrc = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss",
                                java.util.Locale.getDefault()).format(new java.util.Date());
                        byte[] bytesCrc = construirTextoCrcTxt(crc, nombreFinal, fechaCrc,
                                ruta, nombreCrc).getBytes(StandardCharsets.UTF_8);
                        ContentValues valoresCrc = new ContentValues();
                        valoresCrc.put(MediaStore.Files.FileColumns.DISPLAY_NAME, nombreCrc);
                        valoresCrc.put(MediaStore.Files.FileColumns.MIME_TYPE,
                                "application/octet-stream");
                        valoresCrc.put(MediaStore.Files.FileColumns.RELATIVE_PATH, relPathMedia);
                        valoresCrc.put(MediaStore.Files.FileColumns.IS_PENDING, 1);
                        Uri docCrc = getContentResolver().insert(
                                MediaStore.Files.getContentUri("external"), valoresCrc);
                        if (docCrc == null) throw new IOException("No se pudo crear el archivo CRC");
                        java.io.OutputStream salidaCrc = null;
                        try {
                            salidaCrc = getContentResolver().openOutputStream(docCrc, "w");
                            if (salidaCrc == null) throw new IOException("Salida CRC no disponible");
                            salidaCrc.write(bytesCrc);
                            salidaCrc.flush();
                            salidaCrc.close();
                            salidaCrc = null;
                            ContentValues listoCrc = new ContentValues();
                            listoCrc.put(MediaStore.Files.FileColumns.IS_PENDING, 0);
                            getContentResolver().update(docCrc, listoCrc, null, null);
                        } finally {
                            if (salidaCrc != null) {
                                try { salidaCrc.close(); } catch (IOException ignorado) { }
                            }
                        }
                        crcNombre = nombreDocumento(docCrc);
                        if (crcNombre == null || crcNombre.isEmpty()) crcNombre = nombreCrc;
                        registrarExportado(crcNombre, docCrc, ruta, bytesCrc.length);
                    } else if (carpetaArchivo != null) {
                        Set<String> existentes = new HashSet<String>();
                        File[] archivos = carpetaArchivo.listFiles();
                        if (archivos != null) {
                            for (File f : archivos) existentes.add(f.getName());
                        }
                        String nombreCrc = nombreEnumerado(nombreCrcDeseado, existentes);
                        String fechaCrc = new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss",
                                java.util.Locale.getDefault()).format(new java.util.Date());
                        byte[] bytesCrc = construirTextoCrcTxt(crc, nombreFinal, fechaCrc,
                                ruta, nombreCrc).getBytes(StandardCharsets.UTF_8);
                        File archivoCrc = new File(carpetaArchivo, nombreCrc);
                        FileOutputStream salidaCrc = null;
                        try {
                            salidaCrc = new FileOutputStream(archivoCrc);
                            salidaCrc.write(bytesCrc);
                            salidaCrc.flush();
                        } finally {
                            if (salidaCrc != null) {
                                try { salidaCrc.close(); } catch (IOException ignorado) { }
                            }
                        }
                        crcNombre = archivoCrc.getName();
                        registrarExportado(crcNombre, Uri.EMPTY, ruta, bytesCrc.length);
                    }
                    crcCodigo = crc;
                } catch (Exception eCrc) {
                    crcCodigo = null;
                    crcNombre = null;
                }
            }
            if (conCrc) {
                modalGuardado(nombreFinal, ruta, uriGuardado, crcNombre, crcCodigo);
            } else {
                modalGuardado(nombreFinal, ruta, uriGuardado);
            }
        } catch (Exception e) {
            aviso("No se pudo guardar en " + CARPETA_EXPORTACION + ": " + e.getMessage());
        } finally {
            if (salida != null) {
                try { salida.close(); } catch (IOException ignorado) { }
            }
        }
    }

    /** Evita sobrescribir dentro de una carpeta de documento ya conocida. */
    private String nombreLibreEnCarpeta(Uri arbol, Uri carpeta, String nombre) {
        Set<String> existentes = new HashSet<String>();
        Uri hijos = DocumentsContract.buildChildDocumentsUriUsingTree(arbol,
                DocumentsContract.getDocumentId(carpeta));
        Cursor c = null;
        try {
            c = getContentResolver().query(hijos,
                    new String[]{DocumentsContract.Document.COLUMN_DISPLAY_NAME},
                    null, null, null);
            if (c != null) {
                while (c.moveToNext()) existentes.add(c.getString(0));
            }
        } catch (Exception ignorado) {
            // Si el proveedor no permite listar, se usa el nombre original.
        } finally {
            if (c != null) c.close();
        }
        return nombreEnumerado(nombre, existentes);
    }




    /**
     * Si el nombre ya existe, devuelve base_1.ext, base_2.ext... usando siempre
     * el último número encontrado + 1. Vale para las dos formas de guardar.
     */
    private String nombreEnumerado(String nombre, Set<String> existentes) {
        if (!existentes.contains(nombre)) return nombre;
        int punto = nombre.lastIndexOf('.');
        String base = punto > 0 ? nombre.substring(0, punto) : nombre;
        String extension = punto > 0 ? nombre.substring(punto) : "";
        int ultimo = 0;
        for (String existente : existentes) {
            if (!existente.startsWith(base + "_") || !existente.endsWith(extension)) continue;
            String medio = existente.substring(base.length() + 1,
                    existente.length() - extension.length());
            if (medio.length() == 0) continue;
            boolean digitos = true;
            for (int i = 0; i < medio.length(); i++) {
                if (!Character.isDigit(medio.charAt(i))) { digitos = false; break; }
            }
            if (digitos) {
                try {
                    int numero = Integer.parseInt(medio);
                    if (numero > ultimo) ultimo = numero;
                } catch (NumberFormatException ignorado) { }
            }
        }
        return base + "_" + (ultimo + 1) + extension;
    }

    /** Nombres ya guardados por MediaStore en una carpeta relativa del almacenamiento.
     *  Los registros huérfanos (archivo borrado fuera de la app) se descartan y se limpian
     *  para que no sigan numerando las exportaciones con _1, _2, ... */
    private Set<String> nombresEnMediaStore(String carpetaRelativa) {
        Set<String> nombres = new HashSet<String>();
        Cursor c = null;
        try {
            c = getContentResolver().query(
                    MediaStore.Files.getContentUri("external"),
                    new String[]{MediaStore.Files.FileColumns._ID,
                            MediaStore.Files.FileColumns.DISPLAY_NAME},
                    MediaStore.Files.FileColumns.RELATIVE_PATH + "=?",
                    new String[]{carpetaRelativa + "/"}, null);
            if (c != null) {
                while (c.moveToNext()) {
                    String nombre = c.getString(1);
                    if (nombre == null || nombre.isEmpty()) continue;
                    Uri uri = ContentUris.withAppendedId(
                            MediaStore.Files.getContentUri("external"), c.getLong(0));
                    if (documentoExiste(uri.toString())) {
                        nombres.add(nombre);
                    } else {
                        try {
                            getContentResolver().delete(uri, null, null);
                        } catch (Exception ignorado) { }
                    }
                }
            }
        } catch (Exception ignorado) {
            // Si no se puede consultar, se mantiene el nombre original.
        } finally {
            if (c != null) c.close();
        }
        return nombres;
    }

    /** Evita sobrescribir: numeriza con _1, _2... en la carpeta elegida. */
    private String nombreLibre(Uri arbol, String nombre) {
        String[] columnas = {DocumentsContract.Document.COLUMN_DISPLAY_NAME};
        Uri hijos = DocumentsContract.buildChildDocumentsUriUsingTree(arbol,
                DocumentsContract.getTreeDocumentId(arbol));
        Set<String> existentes = new HashSet<String>();
        Cursor c = null;
        try {
            c = getContentResolver().query(hijos, columnas, null, null, null);
            if (c != null) {
                while (c.moveToNext()) existentes.add(c.getString(0));
            }
        } catch (Exception ignorado) {
            // Si el proveedor no permite listar, se usa el nombre original.
        } finally {
            if (c != null) c.close();
        }
        return nombreEnumerado(nombre, existentes);
    }

    /**
     * Registra un archivo guardado. Un mismo documento nunca debe quedar anotado
     * con dos nombres distintos: eso producía filas «fantasma» en EXPORTAR, con
     * el nombre que se pidió al guardar en vez del nombre real del archivo.
     */
    private void registrarExportado(String nombreInterno, Uri documento, String ruta,
                                    long tamaño) {
        if (nombreInterno == null || nombreInterno.isEmpty()) return;
        SharedPreferences prefs = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE);
        String uriTexto = documento == null ? "" : documento.toString();
        SharedPreferences.Editor editor = prefs.edit();
        if (!uriTexto.isEmpty()) {
            Map<String, ?> registros = new HashMap<String, Object>(prefs.getAll());
            for (Map.Entry<String, ?> entrada : registros.entrySet()) {
                String clave = entrada.getKey();
                if (clave.endsWith("_ruta") || clave.endsWith("_size")) continue;
                if (clave.equals(nombreInterno)) continue;
                if (uriTexto.equals(entrada.getValue())) {
                    // El mismo documento ya estaba anotado con otro nombre: se quita
                    // ese registro viejo para que no genere una segunda fila.
                    editor.remove(clave).remove(clave + "_ruta").remove(clave + "_size");
                }
            }
        }
        editor.putString(nombreInterno, uriTexto)
                .putString(nombreInterno + "_ruta", ruta)
                .putLong(nombreInterno + "_size", tamaño)
                .apply();
    }

    /**
     * Borra el documento guardado y su registro. Devuelve si se eliminó algo.
     * También limpia los registros antiguos que apuntaban al mismo documento con
     * otro nombre (los alias que antes se creaban al guardar).
     */
    private boolean eliminarRegistroExportado(String nombreInterno) {
        SharedPreferences prefs = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE);
        String valor = prefs.getString(nombreInterno, null);
        boolean borrado = false;
        if (valor != null && !valor.isEmpty()) {
            Uri uri = Uri.parse(valor);
            try {
                if ("media".equals(uri.getAuthority())) {
                    // Los archivos de MediaStore (Documents/BancoAcred) no se borran
                    // con DocumentsContract; hay que usar el proveedor de medios.
                    borrado = getContentResolver().delete(uri, null, null) > 0;
                } else {
                    borrado = DocumentsContract.deleteDocument(getContentResolver(), uri);
                }
            } catch (Exception ignorado) {
                // Si el archivo ya no existe o el permiso caducó, solo se quita el registro.
            }
            SharedPreferences.Editor editor = prefs.edit();
            Map<String, ?> registros = new HashMap<String, Object>(prefs.getAll());
            for (Map.Entry<String, ?> entrada : registros.entrySet()) {
                String clave = entrada.getKey();
                if (clave.endsWith("_ruta") || clave.endsWith("_size")) continue;
                if (clave.equals(nombreInterno) || valor.equals(entrada.getValue())) {
                    editor.remove(clave).remove(clave + "_ruta").remove(clave + "_size");
                }
            }
            editor.apply();
        } else {
            prefs.edit().remove(nombreInterno).remove(nombreInterno + "_ruta")
                    .remove(nombreInterno + "_size").apply();
        }
        return borrado;
    }

    /**
     * Todos los archivos guardados en el teléfono, según el registro de exportaciones.
     *
     * Se validan los registros antiguos antes de mostrarlos: si la app pidió guardar
     * «nomina.zip» pero el sistema creó «nomina_1.zip», el registro se corrige al
     * nombre real (o se descarta si ya existe) para que la lista de EXPORTAR nunca
     * muestre un archivo que no está en la carpeta. De paso se eliminan los registros
     * de archivos borrados y los duplicados del mismo documento.
     */
    private List<File> archivosGuardados() {
        List<File> resultado = new ArrayList<File>();
        SharedPreferences prefs = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE);
        // Se recorre una copia porque los registros de archivos ya borrados se limpian.
        Map<String, ?> registros = new HashMap<String, Object>(prefs.getAll());
        SharedPreferences.Editor limpieza = null;
        Set<String> documentosVistos = new HashSet<String>();

        // Primero, restos de registros borrados antes (_ruta / _size sin archivo base).
        for (String clave : new ArrayList<String>(registros.keySet())) {
            if (!clave.endsWith("_ruta") && !clave.endsWith("_size")) continue;
            String base = clave.substring(0, clave.length() - 5);
            if (registros.containsKey(base)) continue;
            if (limpieza == null) limpieza = prefs.edit();
            limpieza.remove(clave);
        }

        for (Map.Entry<String, ?> entrada : registros.entrySet()) {
            String nombre = entrada.getKey();
            if (nombre.endsWith("_ruta") || nombre.endsWith("_size")) continue;
            if (!(entrada.getValue() instanceof String)) continue;
            String valor = (String) entrada.getValue();
            if (valor.isEmpty()) {
                // Guardado por ruta (Android 9 o anterior): no hay Uri de documento.
                String carpetaRuta = prefs.getString(nombre + "_ruta", null);
                if (carpetaRuta != null && !carpetaRuta.isEmpty()) {
                    File porRuta = new File(carpetaRuta, nombre);
                    if (porRuta.exists() && !resultado.contains(porRuta)) {
                        resultado.add(porRuta);
                        continue;
                    }
                }
                if (limpieza == null) limpieza = prefs.edit();
                limpieza.remove(nombre).remove(nombre + "_ruta").remove(nombre + "_size");
                continue;
            }
            String carpeta = prefs.getString(nombre + "_ruta", null);
            if (carpeta == null || carpeta.isEmpty()) continue;

            String nombreDoc = nombreDocumento(Uri.parse(valor));
            if (nombreDoc != null && !nombreDoc.isEmpty() && !nombreDoc.equals(nombre)) {
                // El nombre anotado no es el del documento: es un registro antiguo
                // creado con el nombre que se pidió al guardar. Nunca se muestra así.
                if (registros.containsKey(nombreDoc)) {
                    // Ya hay un registro con el nombre real: este alias sobra.
                    if (limpieza == null) limpieza = prefs.edit();
                    limpieza.remove(nombre).remove(nombre + "_ruta").remove(nombre + "_size");
                    continue;
                }
                if (!documentosVistos.contains(valor)) {
                    // Se conserva el archivo corrigiendo su nombre, sin fila falsa.
                    if (limpieza == null) limpieza = prefs.edit();
                    limpieza.putString(nombreDoc, valor)
                            .putString(nombreDoc + "_ruta", carpeta)
                            .putLong(nombreDoc + "_size",
                                    prefs.getLong(nombre + "_size", 0))
                            .remove(nombre).remove(nombre + "_ruta").remove(nombre + "_size");
                    nombre = nombreDoc;
                } else {
                    if (limpieza == null) limpieza = prefs.edit();
                    limpieza.remove(nombre).remove(nombre + "_ruta").remove(nombre + "_size");
                    continue;
                }
            }

            File archivo = new File(carpeta, nombre);
            boolean existeArchivo = archivo.exists();
            boolean existeDocumento = existeArchivo || documentoExiste(valor);
            if (!existeDocumento) {
                // Si el archivo fue borrado desde el administrador de archivos, se
                // descarta y se elimina su registro para que no reaparezca al abrir.
                if (limpieza == null) limpieza = prefs.edit();
                limpieza.remove(nombre).remove(nombre + "_ruta").remove(nombre + "_size");
                continue;
            }
            if (nombreDoc == null && !existeArchivo) {
                // No se pudo confirmar el nombre del documento ni verlo como archivo:
                // no se muestra una fila que podría ser fantasma (el registro se
                // conserva por si el proveedor vuelve a estar disponible).
                continue;
            }
            if (!documentosVistos.add(valor)) {
                // El mismo documento ya está listado con otro nombre.
                if (limpieza == null) limpieza = prefs.edit();
                limpieza.remove(nombre).remove(nombre + "_ruta").remove(nombre + "_size");
                continue;
            }
            if (!resultado.contains(archivo)) resultado.add(archivo);
        }
        if (limpieza != null) limpieza.apply();
        return resultado;
    }

    /** Comprueba si el documento registrado todavía existe en el proveedor. */
    private boolean documentoExiste(String uriTexto) {
        if (uriTexto == null || uriTexto.isEmpty()) return false;
        ParcelFileDescriptor descriptor = null;
        try {
            Uri uri = Uri.parse(uriTexto);
            if (uri.getScheme() == null) return false;
            descriptor = getContentResolver().openFileDescriptor(uri, "r");
            return descriptor != null;
        } catch (Exception e) {
            return false;
        } finally {
            if (descriptor != null) {
                try { descriptor.close(); } catch (IOException ignorado) { }
            }
        }
    }

    /** Tamaño del archivo, usando el registrado si el sistema no permite leerlo. */
    private String tamanoArchivo(File archivo) {
        long tamaño = archivo.length();
        if (tamaño == 0) {
            tamaño = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE)
                    .getLong(archivo.getName() + "_size", 0);
        }
        return tamanoLegible(tamaño);
    }

    /** Ruta legible de la carpeta elegida con ACTION_OPEN_DOCUMENT_TREE. */
    private String rutaDeArbol(Uri arbol) {
        String id = DocumentsContract.getTreeDocumentId(arbol);
        if (id == null || id.isEmpty()) return "Carpeta elegida";
        if (id.startsWith("raw:")) return id.substring(4);
        int separador = id.indexOf(':');
        String tipo = separador > 0 ? id.substring(0, separador) : "primary";
        String resto = separador > 0 ? id.substring(separador + 1) : id;
        if ("primary".equals(tipo)) return "/storage/emulated/0/" + resto;
        return tipo + "/" + resto;
    }

    /** Tamaños legibles: bytes, Kb, Mb o Gb con dos decimales (1024 bytes = 1 Kb). */
    private String tamanoLegible(long bytes) {
        if (bytes < 1024L) return bytes + " bytes";
        if (bytes < 1024L * 1024L)
            return String.format(Locale.US, "%.2f Kb", bytes / 1024.0);
        if (bytes < 1024L * 1024L * 1024L)
            return String.format(Locale.US, "%.2f Mb", bytes / (1024.0 * 1024.0));
        return String.format(Locale.US, "%.2f Gb", bytes / (1024.0 * 1024.0 * 1024.0));
    }

    /**
     * Clave de deduplicación de la lista de archivos. Se usa la ruta completa:
     * dos exportaciones pueden llamarse igual (nomina.zip) en carpetas distintas
     * y son archivos diferentes; antes se colapsaban en una sola fila.
     */
    private String claveArchivo(File archivo) {
        return archivo.getAbsolutePath();
    }

    /** Texto de la segunda línea de cada archivo generado: dónde quedó guardado. */
    private String rutaLegibleArchivo(File archivo) {
        String guardada = getSharedPreferences(PREFS_EXPORTADOS, Context.MODE_PRIVATE)
                .getString(archivo.getName() + "_ruta", null);
        if (guardada != null && !guardada.isEmpty()) {
            // Solo se muestra la ruta guardada si es exactamente este archivo; si no,
            // la copia temporal interna heredaba la ruta de otro y parecía duplicado.
            File registrado = new File(guardada, archivo.getName());
            if (registrado.getAbsolutePath().equals(archivo.getAbsolutePath())) {
                return "Guardado en: " + guardada;
            }
        }
        return "Archivo interno: " + archivo.getParent();
    }

    // ------------------------------------------------------------------
    // Generador de CRC (nativo, sin WebView)
    // ------------------------------------------------------------------

    private String nombreDeUri(Uri uri) {
        if (uri == null) return null;
        if ("file".equals(uri.getScheme()) && uri.getPath() != null) {
            String ruta = uri.getPath();
            int corte = ruta.lastIndexOf('/');
            return corte >= 0 ? ruta.substring(corte + 1) : ruta;
        }
        Cursor c = null;
        try {
            c = getContentResolver().query(uri,
                    new String[]{android.provider.OpenableColumns.DISPLAY_NAME},
                    null, null, null);
            if (c != null && c.moveToFirst()) {
                String nombre = c.getString(0);
                if (nombre != null && !nombre.isEmpty()) return nombre;
            }
        } catch (Exception ignorado) {
            // Se intenta con el último segmento del URI.
        } finally {
            if (c != null) {
                try { c.close(); } catch (Exception ignorado) { }
            }
        }
        String segmento = uri.getLastPathSegment();
        if (segmento == null) return null;
        int barra = segmento.lastIndexOf('/');
        if (barra >= 0) segmento = segmento.substring(barra + 1);
        int dosPuntos = segmento.lastIndexOf(':');
        if (dosPuntos >= 0) segmento = segmento.substring(dosPuntos + 1);
        return segmento;
    }

    /** Intenta obtener la ruta completa del archivo exportado para el TXT. */
    private String rutaCompletaDeUri(Uri uri, String nombreFallback) {
        if (uri == null) return "";
        if ("file".equals(uri.getScheme()) && uri.getPath() != null) {
            return uri.getPath();
        }
        Cursor c = null;
        try {
            c = getContentResolver().query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                String[] columnas = c.getColumnNames();
                for (int i = 0; i < columnas.length; i++) {
                    String col = columnas[i] == null ? "" : columnas[i].toLowerCase(Locale.ROOT);
                    if (col.equals("_data") || col.equals("path")) {
                        int idx = c.getColumnIndex(columnas[i]);
                        if (idx >= 0 && !c.isNull(idx)) {
                            String valor = c.getString(idx);
                            if (valor != null && valor.startsWith("/")) return valor;
                        }
                    }
                }
            }
        } catch (Exception ignorado) {
            // Algunos proveedores no exponen columnas de ruta.
        } finally {
            if (c != null) {
                try { c.close(); } catch (Exception ignorado) { }
            }
        }
        try {
            String authority = uri.getAuthority();
            String docId = DocumentsContract.getDocumentId(uri);
            if (docId != null) {
                if (docId.startsWith("raw:")) return docId.substring(4);
                if (authority != null && authority.contains("externalstorage")) {
                    int dosPuntos = docId.indexOf(':');
                    if (dosPuntos > 0) {
                        String volumen = docId.substring(0, dosPuntos);
                        String relativo = docId.substring(dosPuntos + 1);
                        if (volumen.equalsIgnoreCase("primary")) {
                            return Environment.getExternalStorageDirectory().getAbsolutePath()
                                    + "/" + relativo;
                        }
                        return "/storage/" + volumen + "/" + relativo;
                    }
                }
                if ("com.visiones.crcshare.provider".equals(authority)) {
                    if (!"root".equals(docId)) {
                        return "/mnt/windows/BstSharedFolder/Pruebas/" + docId;
                    }
                }
            }
        } catch (Exception ignorado) {
            // Se usa el URI como última referencia.
        }
        if (nombreFallback != null && !nombreFallback.isEmpty()) {
            String uriTexto = uri.toString();
            int corte = uriTexto.lastIndexOf('/');
            if (corte >= 0 && !uriTexto.substring(corte + 1).equals(nombreFallback)) {
                return uriTexto + "/" + nombreFallback;
            }
        }
        return uri.toString();
    }

    private String construirTextoCrcTxt(String codigo, String dbf, String fecha,
                                        String ruta, String archivo) {
        String separador = "-----------------------------------------------------------------------";
        String responde = dbf == null ? "" : dbf.trim();
        if (!responde.isEmpty() && !responde.startsWith("[")) responde = "[" + responde + "]";
        if (responde.isEmpty()) responde = "[]";
        return "Archivo de Exportaciones VisionesBancoAcred v"
                + AppInfo.versionSinCompilacion(this)
                + " Compil. " + AppInfo.etiquetaCompilacion(this) + "\n"
                + separador + "\n"
                + "Fecha: " + fecha + "\n"
                + "Ruta: " + (ruta == null ? "" : ruta) + "\n"
                + "Archivo: " + (archivo == null ? "" : archivo) + "\n"
                + "Responde a: " + responde + "\n"
                + separador + "\n"
                + "CRC GENERADO:\n"
                + separador + "\n"
                + (codigo == null ? "" : codigo) + "\n"
                + separador + "\n"
                + "Copie el Código Generado, en caso de pérdida podrá generarlo\n"
                + "nuevamente en Herramientas > Generador CRC\n";
    }

    private void mostrarGeneradorCrc() {
        if (crcUi != null) return;
        ocultarTeclado();
        crcUi = new CrcGeneradorUi();
    }

    /** Botón de estilo sobrio para el generador de CRC. */
    private Button botonCrc(String texto, String icono, int fondo, int borde,
                            int colorTexto, View.OnClickListener listener) {
        Button b = new Button(this);
        b.setText(texto);
        b.setAllCaps(false);
        b.setTextSize(14);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(colorTexto);
        b.setBackground(tarjeta(fondo, borde, 8, borde == 0 ? 0 : 1));
        b.setPadding(dp(12), dp(9), dp(12), dp(9));
        Drawable dibujo = iconoBlanco(drawableId(icono));
        if (dibujo != null) {
            int tamano = dp(18);
            dibujo.setBounds(0, 0, tamano, tamano);
        }
        b.setCompoundDrawables(dibujo, null, null, null);
        b.setCompoundDrawablePadding(dp(8));
        b.setOnClickListener(listener);
        efectoPresionado(b);
        return b;
    }

    private class CrcGeneradorUi {
        final Dialog dialog;
        final ScrollView scroller;
        final LinearLayout caja;
        final EditText fFecha;
        final EditText fHora;
        final EditText fTam;
        final LinearLayout manualPanel;
        final Button btnRecalc;
        final LinearLayout debugPanel;
        final Button btnDebug;
        ArchivoInfo archivoActual;
        Crc.Resultado ultimoRes;
        Crc.Info ultimaInfo;
        boolean debugVisible;
        boolean cerrado;
        CrcOverlay overlay;

        CrcGeneradorUi() {
            dialog = new Dialog(MainActivity.this,
                    android.R.style.Theme_Translucent_NoTitleBar);
            dialog.setCancelable(true);

            caja = cajaOpciones("HERRAMIENTA", "Generador de CRC",
                    "Seleccione la tabla DBF para generar su código CRC.",
                    ACENTO, "fa_wrench");

            // Selector de archivo con el mismo aspecto del ejemplo HTML.
            LinearLayout selector = new LinearLayout(MainActivity.this);
            selector.setOrientation(LinearLayout.HORIZONTAL);
            selector.setGravity(Gravity.CENTER_VERTICAL);
            selector.setBackground(tarjeta(BARRA, BORDE, 12, 1));
            selector.setPadding(dp(14), dp(12), dp(14), dp(12));
            selector.setClickable(true);
            selector.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { seleccionarArchivo(); }
            });
            efectoPresionado(selector);

            ImageView icono = new ImageView(MainActivity.this);
            icono.setImageDrawable(iconoColor(drawableId("fa_upload"), ACENTO));
            selector.addView(icono, new LinearLayout.LayoutParams(dp(28), dp(28)));

            LinearLayout textos = new LinearLayout(MainActivity.this);
            textos.setOrientation(LinearLayout.VERTICAL);
            textos.setPadding(dp(14), 0, 0, 0);
            TextView tituloSelector = new TextView(MainActivity.this);
            tituloSelector.setText("Seleccionar archivo DBF");
            tituloSelector.setTextSize(15);
            tituloSelector.setTypeface(null, Typeface.BOLD);
            tituloSelector.setTextColor(TEXTO);
            textos.addView(tituloSelector);
            TextView subSelector = new TextView(MainActivity.this);
            subSelector.setText("Haga clic para elegir la tabla");
            subSelector.setTextSize(12);
            subSelector.setTextColor(TEXTO_SUAVE);
            subSelector.setPadding(0, dp(2), 0, 0);
            textos.addView(subSelector);
            selector.addView(textos, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            LinearLayout.LayoutParams lpSelector = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpSelector.topMargin = dp(12);
            caja.addView(selector, lpSelector);

            btnDebug = botonCrc("Mostrar/ocultar depuración", "fa_wrench",
                    BARRA, BORDE, TEXTO, new View.OnClickListener() {
                        @Override public void onClick(View v) { alternarDebug(); }
                    });
            LinearLayout.LayoutParams lpDebug = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpDebug.topMargin = dp(12);
            caja.addView(btnDebug, lpDebug);

            manualPanel = new LinearLayout(MainActivity.this);
            manualPanel.setOrientation(LinearLayout.VERTICAL);
            manualPanel.setVisibility(View.GONE);
            LinearLayout.LayoutParams lpManual = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpManual.topMargin = dp(8);
            caja.addView(manualPanel, lpManual);

            fFecha = campo("28/12/26", 8, null, "");
            fHora = campo("13:47:31", 8, null, "");
            fTam = campo("674", 12, null, "");
            prepararCampoManual(manualPanel, "Fecha (DD/MM/YY)", fFecha);
            prepararCampoManual(manualPanel, "Hora (HH:MM:SS)", fHora);
            prepararCampoManual(manualPanel, "Tamaño (bytes)", fTam);

            TextView notaManual = new TextView(MainActivity.this);
            notaManual.setText("Vacío = valor automático del archivo (hora real).");
            notaManual.setTextSize(11);
            notaManual.setTextColor(TEXTO_SUAVE);
            notaManual.setPadding(0, dp(6), 0, dp(2));
            manualPanel.addView(notaManual);

            btnRecalc = botonCrc("Recalcular", "fa_rotate", BARRA, BORDE, TEXTO,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { recalcular(); }
                    });
            btnRecalc.setVisibility(View.GONE);
            LinearLayout.LayoutParams lpRecalc = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpRecalc.topMargin = dp(10);
            caja.addView(btnRecalc, lpRecalc);

            debugPanel = new LinearLayout(MainActivity.this);
            debugPanel.setOrientation(LinearLayout.VERTICAL);
            debugPanel.setBackground(tarjeta(0x33000000, 0x14FFFFFF, 8, 1));
            debugPanel.setPadding(dp(12), dp(10), dp(12), dp(10));
            debugPanel.setVisibility(View.GONE);
            LinearLayout.LayoutParams lpPanelDebug = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpPanelDebug.topMargin = dp(12);
            caja.addView(debugPanel, lpPanelDebug);

            Button cerrarBtn = botonCrc("Cerrar", "fa_xmark", BARRA, BORDE, TEXTO,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { dialog.dismiss(); }
                    });
            LinearLayout.LayoutParams lpCerrar = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpCerrar.topMargin = dp(10);
            caja.addView(cerrarBtn, lpCerrar);

            scroller = new ScrollView(MainActivity.this);
            scroller.setBackgroundColor(Color.TRANSPARENT);
            scroller.setFillViewport(false);
            scroller.addView(caja, new ScrollView.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            dialog.setContentView(scroller);
            Window ventana = dialog.getWindow();
            if (ventana != null) {
                ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                ventana.setGravity(Gravity.CENTER);
                ventana.setDimAmount(0.65f);
                ventana.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            }
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override public void onDismiss(DialogInterface d) {
                    cerrado = true;
                    if (overlay != null) {
                        overlay.cerrar();
                        overlay = null;
                    }
                    if (crcUi == CrcGeneradorUi.this) crcUi = null;
                }
            });
            ajustarTamano();
            dialog.show();
        }

        private void prepararCampoManual(LinearLayout panel, String titulo, EditText campo) {
            TextView etiqueta = new TextView(MainActivity.this);
            etiqueta.setText(titulo);
            etiqueta.setTextSize(12);
            etiqueta.setTypeface(null, Typeface.BOLD);
            etiqueta.setTextColor(TEXTO_SUAVE);
            etiqueta.setPadding(0, dp(8), 0, dp(3));
            panel.addView(etiqueta);
            campo.setTextSize(14);
            campo.setTypeface(Typeface.MONOSPACE);
            panel.addView(campo, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        void ajustarTamano() {
            final android.util.DisplayMetrics medidas = getResources().getDisplayMetrics();
            final int ancho = Math.min(dp(460), medidas.widthPixels - dp(24));
            final int altoMaximo = medidas.heightPixels - dp(48);
            scroller.measure(
                    android.view.View.MeasureSpec.makeMeasureSpec(ancho,
                            android.view.View.MeasureSpec.EXACTLY),
                    android.view.View.MeasureSpec.makeMeasureSpec(altoMaximo,
                            android.view.View.MeasureSpec.AT_MOST));
            final int alto = Math.min(scroller.getMeasuredHeight(), altoMaximo);
            Window ventana = dialog.getWindow();
            if (ventana != null) {
                ventana.setLayout(ancho, alto > 0 ? alto : ViewGroup.LayoutParams.WRAP_CONTENT);
            }
        }

        void programarAjuste() {
            scroller.post(new Runnable() {
                @Override public void run() {
                    if (!cerrado) ajustarTamano();
                }
            });
        }

        void seleccionarArchivo() {
            ocultarTeclado();
            elegirArchivo(REQ_CRC_ARCHIVO);
        }

        void limpiarManuales() {
            fFecha.setText("");
            fHora.setText("");
            fTam.setText("");
        }

        void procesarArchivo(Uri uri) {
            if (cerrado) return;
            limpiarManuales();
            ocultarTeclado();
            archivoActual = ArchivoInfo.desdeUri(MainActivity.this, uri);
            recalcular();
        }

        void recalcular() {
            if (cerrado || archivoActual == null) return;
            ocultarTeclado();
            final ArchivoInfo info = archivoActual;
            final String fechaManual = fFecha.getText().toString().trim();
            final String horaManual = fHora.getText().toString().trim();
            final String tamManual = fTam.getText().toString().trim();
            if (overlay != null) {
                overlay.cerrar();
                overlay = null;
            }
            overlay = new CrcOverlay();
            overlay.mostrarCargando();
            overlay.ejecutarTras(600, new Runnable() {
                @Override public void run() {
                    if (cerrado) return;
                    Crc.Calculo calc = Crc.calcularDesdeArchivo(info.nombre,
                            info.lastModifiedRaw, info.tamano,
                            fechaManual, horaManual, tamManual, "Android");
                    ultimoRes = calc.resultado;
                    ultimaInfo = calc.info;
                    renderDebug();
                    if (overlay != null) {
                        overlay.mostrarResultado(calc.resultado.etiqueta, info.nombre);
                    }
                }
            });
        }

        void alternarDebug() {
            debugVisible = !debugVisible;
            manualPanel.setVisibility(debugVisible ? View.VISIBLE : View.GONE);
            btnRecalc.setVisibility(debugVisible ? View.VISIBLE : View.GONE);
            debugPanel.setVisibility(debugVisible ? View.VISIBLE : View.GONE);
            if (!debugVisible) ocultarTeclado();
            renderDebug();
        }

        private TextView etiquetaDebug(String texto, boolean titulo) {
            TextView t = new TextView(MainActivity.this);
            t.setText(texto);
            t.setTextSize(titulo ? 11 : 11);
            if (titulo) {
                t.setTypeface(null, Typeface.BOLD);
                t.setTextColor(0xFFCBD5E1);
                t.setLetterSpacing(0.06f);
                t.setPadding(0, dp(3), 0, dp(5));
            } else {
                t.setTextColor(TEXTO_SUAVE);
            }
            return t;
        }

        private View filaDebug(String nombre, String valor) {
            LinearLayout fila = new LinearLayout(MainActivity.this);
            fila.setOrientation(LinearLayout.HORIZONTAL);
            TextView etiqueta = new TextView(MainActivity.this);
            etiqueta.setText(nombre);
            etiqueta.setTextSize(11);
            etiqueta.setTextColor(TEXTO_SUAVE);
            etiqueta.setPadding(0, dp(1), dp(8), dp(1));
            fila.addView(etiqueta, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView dato = new TextView(MainActivity.this);
            dato.setText(valor == null ? "" : valor);
            dato.setTextSize(11);
            dato.setTypeface(Typeface.MONOSPACE);
            dato.setTextColor(0xFF7DD3FC);
            dato.setGravity(Gravity.END);
            dato.setPadding(0, dp(1), 0, dp(1));
            fila.addView(dato, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            return fila;
        }

        private View separadorDebug() {
            View sep = new View(MainActivity.this);
            sep.setBackgroundColor(0x14FFFFFF);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1));
            lp.topMargin = dp(8);
            lp.bottomMargin = dp(6);
            sep.setLayoutParams(lp);
            return sep;
        }

        void renderDebug() {
            debugPanel.removeAllViews();
            if (!debugVisible) {
                debugPanel.setVisibility(View.GONE);
                programarAjuste();
                return;
            }
            debugPanel.setVisibility(View.VISIBLE);
            if (ultimoRes == null || ultimaInfo == null) {
                TextView vacio = new TextView(MainActivity.this);
                vacio.setText("Seleccione un archivo para ver el desglose del cálculo.");
                vacio.setTextSize(11);
                vacio.setTextColor(TEXTO_SUAVE);
                debugPanel.addView(vacio);
                programarAjuste();
                return;
            }
            String fuente = ultimaInfo.fuente == null || ultimaInfo.fuente.isEmpty()
                    ? "Android" : ultimaInfo.fuente;
            debugPanel.addView(etiquetaDebug(
                    "Datos del archivo analizado (" + fuente + ")", true));
            debugPanel.addView(filaDebug("nombre", ultimaInfo.nombre));
            debugPanel.addView(filaDebug("lastModified raw",
                    String.valueOf(ultimaInfo.lastModifiedRaw)));
            debugPanel.addView(filaDebug("desfase aplicado", "+" + Crc.DESFASE_MS + " ms"));
            debugPanel.addView(filaDebug("redondeo ADIR (2 s)", "+" + ultimaInfo.ajusteAdirMs + " ms"));
            debugPanel.addView(filaDebug("fecha usada", ultimaInfo.fecha));
            debugPanel.addView(filaDebug("hora usada", ultimaInfo.hora));
            debugPanel.addView(filaDebug("tamaño", ultimaInfo.tamano));
            debugPanel.addView(separadorDebug());
            debugPanel.addView(etiquetaDebug("Cálculo CRC", true));

            Crc.Debug d = ultimoRes.debug;
            debugPanel.addView(filaDebug("nombre1", d.nombre1));
            debugPanel.addView(filaDebug("ext", d.ext));
            debugPanel.addView(filaDebug("temp", d.temp));
            debugPanel.addView(filaDebug("ultimwrite", d.ultimwrite));
            debugPanel.addView(filaDebug("h", d.h));
            debugPanel.addView(filaDebug("tamanno", d.tamanno));
            debugPanel.addView(filaDebug("aux2", d.aux2));
            debugPanel.addView(filaDebug("aux3", d.aux3));
            debugPanel.addView(filaDebug("aux4", d.aux4));
            debugPanel.addView(filaDebug("aux5", d.aux5));
            debugPanel.addView(filaDebug("aux6", d.aux6));
            debugPanel.addView(filaDebug("pos1..9", d.cadenaPos));
            debugPanel.addView(filaDebug("CRC final", ultimoRes.etiqueta));
            programarAjuste();
        }
    }

    /** Superposición de carga/resultado del generador de CRC (como el overlay HTML). */
    private class CrcOverlay {
        final Dialog dialog;
        final FrameLayout raiz;
        final LinearLayout tarjeta;
        final LinearLayout cargando;
        final LinearLayout resultado;
        final TextView mensaje;
        final AnilloCrc anillo;
        final BarraCrc barra;
        final TextView codigo;
        final TextView archivo;
        final Button btnCopiar;
        final Handler handler = new Handler(Looper.getMainLooper());
        int pasoDots = 0;
        Runnable tareaProgramada;
        Runnable restaurarCopiar;
        boolean cerrado;

        CrcOverlay() {
            dialog = new Dialog(MainActivity.this,
                    android.R.style.Theme_Translucent_NoTitleBar);
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);

            raiz = new FrameLayout(MainActivity.this);
            raiz.setBackgroundColor(0x8C000000);
            raiz.setPadding(dp(16), dp(16), dp(16), dp(16));

            tarjeta = new LinearLayout(MainActivity.this);
            tarjeta.setOrientation(LinearLayout.VERTICAL);
            tarjeta.setGravity(Gravity.CENTER_HORIZONTAL);
            tarjeta.setBackground(tarjeta(0xFF202020, 0x14FFFFFF, 10, 1));
            tarjeta.setClipToOutline(true);
            tarjeta.setClickable(true);
            tarjeta.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { }
            });

            // Titlebar rojo sangre coagulada (#5c0a0a) como el modal HTML.
            LinearLayout titlebar = new LinearLayout(MainActivity.this);
            titlebar.setOrientation(LinearLayout.HORIZONTAL);
            titlebar.setGravity(Gravity.CENTER_VERTICAL);
            titlebar.setBackgroundColor(0xFF5C0A0A);
            titlebar.setPadding(dp(12), dp(8), dp(8), dp(8));

            ImageView iconoEscudo = new ImageView(MainActivity.this);
            iconoEscudo.setImageDrawable(iconoColor(drawableId("fa_file_shield"), 0xFFFFD6D6));
            titlebar.addView(iconoEscudo, new LinearLayout.LayoutParams(dp(12), dp(12)));

            TextView titulo = new TextView(MainActivity.this);
            titulo.setText("Código CRC para el Archivo");
            titulo.setTextSize(12);
            titulo.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            titulo.setTextColor(Color.WHITE);
            LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpTitulo.leftMargin = dp(6);
            titlebar.addView(titulo, lpTitulo);

            ImageButton btnX = new ImageButton(MainActivity.this);
            Drawable dibujoX = iconoColor(drawableId("fa_xmark"), 0xFFA0A0A0);
            if (dibujoX != null) dibujoX.setBounds(0, 0, dp(12), dp(12));
            btnX.setImageDrawable(dibujoX);
            btnX.setScaleType(ImageView.ScaleType.CENTER);
            StateListDrawable fondoX = new StateListDrawable();
            fondoX.addState(new int[]{android.R.attr.state_pressed},
                    tarjeta(0xFFA52216, 0xFFA52216, 4, 0));
            fondoX.addState(new int[]{}, tarjeta(Color.TRANSPARENT, Color.TRANSPARENT, 4, 0));
            btnX.setBackground(fondoX);
            btnX.setPadding(0, 0, 0, 0);
            btnX.setContentDescription("Cerrar");
            btnX.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { cerrar(); }
            });
            titlebar.addView(btnX, new LinearLayout.LayoutParams(dp(24), dp(24)));
            tarjeta.addView(titlebar, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            View lineaTitulo = new View(MainActivity.this);
            lineaTitulo.setBackgroundColor(0x14FFFFFF);
            tarjeta.addView(lineaTitulo, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(1)));

            LinearLayout cuerpo = new LinearLayout(MainActivity.this);
            cuerpo.setOrientation(LinearLayout.VERTICAL);
            cuerpo.setGravity(Gravity.CENTER_HORIZONTAL);
            cuerpo.setPadding(dp(16), dp(14), dp(16), dp(16));

            cargando = new LinearLayout(MainActivity.this);
            cargando.setOrientation(LinearLayout.VERTICAL);
            cargando.setGravity(Gravity.CENTER_HORIZONTAL);

            anillo = new AnilloCrc(MainActivity.this);
            LinearLayout.LayoutParams lpAnillo = new LinearLayout.LayoutParams(
                    dp(50), dp(50));
            lpAnillo.bottomMargin = dp(18);
            cargando.addView(anillo, lpAnillo);

            mensaje = new TextView(MainActivity.this);
            mensaje.setText("CALCULANDO CRC");
            mensaje.setTextSize(14);
            mensaje.setTypeface(null, Typeface.BOLD);
            mensaje.setTextColor(0xFFE8EEF8);
            mensaje.setLetterSpacing(0.08f);
            mensaje.setGravity(Gravity.CENTER);
            cargando.addView(mensaje);

            barra = new BarraCrc(MainActivity.this);
            LinearLayout.LayoutParams lpBarra = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(4));
            lpBarra.topMargin = dp(20);
            cargando.addView(barra, lpBarra);
            cuerpo.addView(cargando, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            resultado = new LinearLayout(MainActivity.this);
            resultado.setOrientation(LinearLayout.VERTICAL);
            resultado.setGravity(Gravity.CENTER_HORIZONTAL);
            resultado.setVisibility(View.GONE);

            TextView lbl = new TextView(MainActivity.this);
            lbl.setText("Se ha Generado el Código CRC:");
            lbl.setTextSize(11.5f);
            lbl.setTextColor(0xFFD4D4D4);
            lbl.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lpLbl = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpLbl.bottomMargin = dp(8);
            resultado.addView(lbl, lpLbl);

            codigo = new TextView(MainActivity.this);
            codigo.setTextSize(18);
            codigo.setTypeface(Typeface.MONOSPACE, Typeface.BOLD);
            codigo.setTextColor(Color.WHITE);
            codigo.setLetterSpacing(1.5f / 18f);
            codigo.setGravity(Gravity.CENTER);
            codigo.setTextIsSelectable(true);
            LinearLayout.LayoutParams lpCodigo = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpCodigo.bottomMargin = dp(10);
            resultado.addView(codigo, lpCodigo);

            archivo = new TextView(MainActivity.this);
            archivo.setTextSize(11.5f);
            archivo.setTypeface(Typeface.create("sans-serif", Typeface.BOLD));
            archivo.setTextColor(0xFFFBBF24);
            archivo.setGravity(Gravity.CENTER);
            LinearLayout.LayoutParams lpArchivo = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpArchivo.bottomMargin = dp(12);
            resultado.addView(archivo, lpArchivo);

            TextView pista = new TextView(MainActivity.this);
            pista.setText("Copie este código o puede volverlo a generar más tarde");
            pista.setTextSize(11.5f);
            pista.setTextColor(0xFF8A8A8A);
            pista.setGravity(Gravity.CENTER);
            pista.setLineSpacing(0f, 1.15f);
            LinearLayout.LayoutParams lpPista = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            lpPista.bottomMargin = dp(14);
            resultado.addView(pista, lpPista);

            LinearLayout acciones = new LinearLayout(MainActivity.this);
            acciones.setOrientation(LinearLayout.HORIZONTAL);
            acciones.setGravity(Gravity.CENTER_VERTICAL);

            Button btnExportar = botonCrcModal("TXT", "fa_file_arrow_down", 0xFF16A34A,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { exportarTxt(); }
                    });
            LinearLayout.LayoutParams lpExportar = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpExportar.rightMargin = dp(4);
            acciones.addView(btnExportar, lpExportar);

            btnCopiar = botonCrcModal("Copiar", "fa_copy", 0xFF2563EB,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { copiar(); }
                    });
            LinearLayout.LayoutParams lpCopiar = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpCopiar.leftMargin = dp(4);
            lpCopiar.rightMargin = dp(4);
            acciones.addView(btnCopiar, lpCopiar);

            Button btnCerrar = botonCrcModal("Cerrar", "fa_xmark", 0xFFC2691E,
                    new View.OnClickListener() {
                        @Override public void onClick(View v) { cerrar(); }
                    });
            LinearLayout.LayoutParams lpCerrar = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            lpCerrar.leftMargin = dp(4);
            acciones.addView(btnCerrar, lpCerrar);
            resultado.addView(acciones, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            cuerpo.addView(resultado, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            tarjeta.addView(cuerpo, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

            final int ancho = Math.min(dp(280),
                    getResources().getDisplayMetrics().widthPixels - dp(32));
            FrameLayout.LayoutParams lpTarjeta = new FrameLayout.LayoutParams(
                    ancho, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER);
            raiz.addView(tarjeta, lpTarjeta);

            dialog.setContentView(raiz);
            Window ventana = dialog.getWindow();
            if (ventana != null) {
                ventana.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
                ventana.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT);
                ventana.setDimAmount(0f);
            }
            dialog.setOnDismissListener(new DialogInterface.OnDismissListener() {
                @Override public void onDismiss(DialogInterface d) {
                    cerrarInterno();
                }
            });
        }

        /** Botón plano de la fila de acciones del modal CRC (TXT/Copiar/Cerrar). */
        private Button botonCrcModal(String texto, String icono, int fondo,
                                     View.OnClickListener listener) {
            Button b = new Button(MainActivity.this);
            b.setText(texto);
            b.setAllCaps(false);
            b.setTextSize(12);
            b.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
            b.setTextColor(Color.WHITE);
            b.setBackground(tarjeta(fondo, 0x1FFFFFFF, 6, 1));
            b.setPadding(dp(10), dp(7), dp(10), dp(7));
            b.setMinHeight(0);
            b.setMinimumHeight(0);
            b.setMinWidth(0);
            b.setMinimumWidth(0);
            b.setStateListAnimator(null);
            Drawable dibujo = iconoBlanco(drawableId(icono));
            if (dibujo != null) dibujo.setBounds(0, 0, dp(11), dp(11));
            b.setCompoundDrawables(dibujo, null, null, null);
            b.setCompoundDrawablePadding(dp(5));
            b.setOnClickListener(listener);
            efectoPresionado(b);
            return b;
        }

        void ejecutarTras(long ms, final Runnable accion) {
            tareaProgramada = accion;
            handler.postDelayed(new Runnable() {
                @Override public void run() {
                    if (cerrado) return;
                    tareaProgramada = null;
                    accion.run();
                }
            }, ms);
        }

        void iniciarDots() {
            pasoDots = 0;
            handler.post(new Runnable() {
                @Override public void run() {
                    if (cerrado) return;
                    StringBuilder dots = new StringBuilder();
                    for (int i = 0; i < pasoDots; i++) dots.append('.');
                    mensaje.setText("CALCULANDO CRC" + dots);
                    pasoDots = (pasoDots + 1) % 4;
                    handler.postDelayed(this, 280);
                }
            });
        }

        void mostrarCargando() {
            crcOverlayDialog = dialog;
            cargando.setVisibility(View.VISIBLE);
            resultado.setVisibility(View.GONE);
            dialog.setCancelable(false);
            dialog.setCanceledOnTouchOutside(false);
            raiz.setOnClickListener(null);
            tarjeta.setAlpha(0f);
            tarjeta.setScaleX(0.94f);
            tarjeta.setScaleY(0.94f);
            tarjeta.setTranslationY(dp(8));
            dialog.show();
            tarjeta.animate().alpha(1f).scaleX(1f).scaleY(1f).translationY(0f)
                    .setDuration(200).setInterpolator(new DecelerateInterpolator()).start();
            anillo.iniciar();
            barra.iniciar();
            iniciarDots();
        }

        void mostrarResultado(String texto, String nombreArchivo) {
            handler.removeCallbacksAndMessages(null);
            tareaProgramada = null;
            anillo.detener();
            barra.detener();
            codigo.setText(texto);
            archivo.setText("[" + (nombreArchivo == null ? "" : nombreArchivo) + "]");
            cargando.setVisibility(View.GONE);
            resultado.setVisibility(View.VISIBLE);
            resultado.setAlpha(0f);
            resultado.animate().alpha(1f).setDuration(180).start();
            dialog.setCancelable(true);
            dialog.setCanceledOnTouchOutside(true);
            raiz.setOnClickListener(new View.OnClickListener() {
                @Override public void onClick(View v) { cerrar(); }
            });
        }

        void copiar() {
            String texto = codigo.getText() == null ? "" : codigo.getText().toString();
            if (texto.isEmpty()) return;
            try {
                ClipboardManager portapapeles = (ClipboardManager)
                        getSystemService(CLIPBOARD_SERVICE);
                if (portapapeles != null) {
                    portapapeles.setPrimaryClip(ClipData.newPlainText("CRC", texto));
                }
            } catch (Exception ignorado) {
                // Si el portapapeles no está disponible, el código sigue visible.
            }
            btnCopiar.setText("Copiado");
            Drawable visto = iconoBlanco(drawableId("fa_check"));
            if (visto != null) {
                int tam = dp(11);
                visto.setBounds(0, 0, tam, tam);
            }
            btnCopiar.setCompoundDrawables(visto, null, null, null);
            if (restaurarCopiar != null) handler.removeCallbacks(restaurarCopiar);
            restaurarCopiar = new Runnable() {
                @Override public void run() {
                    if (cerrado) return;
                    btnCopiar.setText("Copiar");
                    Drawable copia = iconoBlanco(drawableId("fa_copy"));
                    if (copia != null) {
                        int tam = dp(11);
                        copia.setBounds(0, 0, tam, tam);
                    }
                    btnCopiar.setCompoundDrawables(copia, null, null, null);
                }
            };
            handler.postDelayed(restaurarCopiar, 1500);
        }

        /** Exporta el TXT con ruta, fecha, app y el CRC generado. */
        void exportarTxt() {
            String code = codigo.getText() == null ? "" : codigo.getText().toString();
            String file = archivo.getText() == null ? "" : archivo.getText().toString();
            if (code.isEmpty()) return;
            pendienteCrcTxtCodigo = code;
            pendienteCrcTxtDbf = file;
            String nombreSugerido = "CRC_" + code + ".txt";
            pendienteCrcTxtNombre = nombreSugerido;
            Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
            intent.addCategory(Intent.CATEGORY_OPENABLE);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TITLE, nombreSugerido);
            try {
                startActivityForResult(intent, REQ_CRC_TXT);
            } catch (Exception e) {
                pendienteCrcTxtCodigo = null;
                pendienteCrcTxtDbf = null;
                pendienteCrcTxtNombre = null;
                aviso("No se pudo abrir el selector para guardar el TXT");
            }
        }

        void cerrar() {
            if (cerrado) return;
            cerrarInterno();
            if (dialog.isShowing()) dialog.dismiss();
        }

        void cerrarInterno() {
            if (cerrado) return;
            cerrado = true;
            handler.removeCallbacksAndMessages(null);
            if (anillo != null) anillo.detener();
            if (barra != null) barra.detener();
            if (crcOverlayDialog == dialog) crcOverlayDialog = null;
            if (crcUi != null && crcUi.overlay == this) crcUi.overlay = null;
        }
    }

    /** Anillo giratorio de carga del CRC (óvalo gris con arco azul). */
    private class AnilloCrc extends View {
        private final Paint pista = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint arco = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private ObjectAnimator animador;

        AnilloCrc(Context context) {
            super(context);
            pista.setStyle(Paint.Style.STROKE);
            pista.setStrokeWidth(dp(4));
            pista.setColor(0x14FFFFFF);
            arco.setStyle(Paint.Style.STROKE);
            arco.setStrokeWidth(dp(4));
            arco.setColor(0xFF60A5FA);
            arco.setStrokeCap(Paint.Cap.ROUND);
        }

        @Override protected void onDraw(Canvas canvas) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float radio = Math.max(0f, Math.min(cx, cy) - dp(2));
            canvas.drawCircle(cx, cy, radio, pista);
            rect.set(cx - radio, cy - radio, cx + radio, cy + radio);
            canvas.drawArc(rect, -90f, 110f, false, arco);
        }

        void iniciar() {
            detener();
            setRotation(0f);
            animador = ObjectAnimator.ofFloat(this, View.ROTATION, 0f, 360f);
            animador.setDuration(900);
            animador.setInterpolator(new LinearInterpolator());
            animador.setRepeatCount(ValueAnimator.INFINITE);
            animador.start();
        }

        void detener() {
            if (animador != null) {
                animador.cancel();
                animador = null;
            }
            setRotation(0f);
        }
    }

    /** Barra deslizante de progreso del CRC (como la animación del HTML). */
    private class BarraCrc extends View {
        private final Paint pista = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint relleno = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF rect = new RectF();
        private ValueAnimator animador;
        private float avance;

        BarraCrc(Context context) {
            super(context);
            pista.setColor(0x14FFFFFF);
            relleno.setColor(0xFF60A5FA);
        }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            if (w > 0) {
                relleno.setShader(new LinearGradient(0, 0, w, 0,
                        new int[]{0xFF3B82F6, 0xFF60A5FA}, null, Shader.TileMode.CLAMP));
            }
        }

        @Override protected void onDraw(Canvas canvas) {
            float w = getWidth();
            float h = getHeight();
            float radio = h / 2f;
            rect.set(0, 0, w, h);
            canvas.drawRoundRect(rect, radio, radio, pista);
            float ancho = w * 0.35f;
            float izquierda = -ancho + avance * (w + ancho);
            rect.set(izquierda, 0, izquierda + ancho, h);
            canvas.drawRoundRect(rect, radio, radio, relleno);
        }

        void iniciar() {
            detener();
            avance = 0f;
            animador = ValueAnimator.ofFloat(0f, 1f);
            animador.setDuration(1100);
            animador.setInterpolator(new AccelerateDecelerateInterpolator());
            animador.setRepeatCount(ValueAnimator.INFINITE);
            animador.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
                @Override public void onAnimationUpdate(ValueAnimator a) {
                    avance = (Float) a.getAnimatedValue();
                    invalidate();
                }
            });
            animador.start();
        }

        void detener() {
            if (animador != null) {
                animador.cancel();
                animador = null;
            }
        }
    }
}
