package com.visiones.apknom;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.app.Activity;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Outline;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewOutlineProvider;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import java.util.Random;

/** Pantalla de presentación: arte, carga con degradado animado y botones Entrar / Cerrar. */
public class SplashActivity extends Activity {

    private static final int FONDO = 0xFF0A0F1E;
    private static final int FONDO_CLARO = 0xFF112240;
    private static final int TEXTO = 0xFFEDF2FA;
    private static final int SUAVE = 0xFFA0B8D4;
    private static final int BORDE = 0xFF1A3650;

    private static final int VERDE = 0xFF0F9D58;
    private static final int VERDE_OSCURO = 0xFF0B7B42;
    private static final int VERDE_BRILLO = 0xFF1DE9B6;
    private static final int ROJO = 0xFFC62828;
    private static final int ROJO_OSCURO = 0xFF9E1B1B;

    private static final int[] COLOR_BARRA = {
            0xFF0A2A5E, 0xFF1E88E5, 0xFF00ACC1, 0xFF00C853, 0xFFB2FF59
    };

    /** Evita que el bucle de carga siga tras cerrar la pantalla. */
    private boolean activa = true;
    private boolean transicionActiva = false;
    private boolean finalizado = false;
    private String textoActual = "Preparando base de datos...";

    /** Estado de la carga: se conserva al girar el teléfono. */
    private float avance = 0f;
    private final Random azar = new Random();
    private final Handler manejador = new Handler();
    private FrameLayout raiz;
    private ValueAnimator brillo;
    private ValueAnimator pulso;
    private ValueAnimator brilloBoton;
    private FondoEntrar fondoEntrar;
    private BrilloLetras brilloTexto;

    @Override
    protected void onDestroy() {
        activa = false;
        cancelarAnimaciones();
        manejador.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    /**
     * El giro no recrea la actividad (ver configChanges en el manifiesto): solo
     * se recoloca la interfaz a la nueva orientación y continúa la misma carga.
     */
    @Override
    public void onConfigurationChanged(Configuration nueva) {
        super.onConfigurationChanged(nueva);
        if (!activa || isFinishing()) return;
        manejador.removeCallbacksAndMessages(null);
        cancelarAnimaciones();
        transicionActiva = false;
        construirInterfaz();
    }

    private void cancelarAnimaciones() {
        if (brillo != null) brillo.cancel();
        if (pulso != null) pulso.cancel();
        if (brilloBoton != null) brilloBoton.cancel();
        if (brilloTexto != null) brilloTexto.detener();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsSistema.preparar(getWindow());
        getWindow().setStatusBarColor(FONDO);
        getWindow().setNavigationBarColor(FONDO);
        construirInterfaz();
    }

    /** Construye la interfaz según la orientación actual, sin reiniciar el progreso. */
    private void construirInterfaz() {
        // Fondo radial: #112240 en el centro alto → #0A0F1E en los bordes.
        GradientDrawable fondo = new GradientDrawable();
        fondo.setGradientType(GradientDrawable.RADIAL_GRADIENT);
        fondo.setGradientCenter(0.5f, 0.2f);
        fondo.setColors(new int[]{FONDO_CLARO, FONDO});
        fondo.setGradientRadius(getResources().getDisplayMetrics().heightPixels);
        raiz = new FrameLayout(this);
        raiz.setBackground(fondo);

        // El splash también debe caber en horizontal: si el contenido es más alto
        // que la pantalla, la tarjeta se puede desplazar y nunca se cortan los botones.
        ScrollView scrollRaiz = new ScrollView(this);
        scrollRaiz.setFillViewport(true);
        scrollRaiz.setVerticalScrollBarEnabled(false);
        scrollRaiz.addView(raiz, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        int anchoPantalla = getResources().getDisplayMetrics().widthPixels;
        int altoPantalla = getResources().getDisplayMetrics().heightPixels;
        final boolean horizontal = anchoPantalla > altoPantalla;

        // Tarjeta translúcida con borde suave y sombra elevada.
        LinearLayout tarjeta = new LinearLayout(this);
        tarjeta.setOrientation(horizontal ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        tarjeta.setGravity(horizontal ? Gravity.CENTER_VERTICAL : Gravity.CENTER_HORIZONTAL);
        tarjeta.setPadding(dp(horizontal ? 16 : 12), dp(horizontal ? 16 : 32),
                dp(horizontal ? 16 : 12), dp(horizontal ? 16 : 24));
        GradientDrawable fondoCard = new GradientDrawable();
        fondoCard.setCornerRadius(dp(horizontal ? 28 : 40));
        fondoCard.setColor(0xA60A0F1E);              // rgba(10,15,30,0.65)
        fondoCard.setStroke(dp(1), 0x4D1E4D7B);     // rgba(30,77,123,0.30)
        tarjeta.setBackground(fondoCard);
        tarjeta.setElevation(dp(12));
        tarjeta.setOutlineProvider(ViewOutlineProvider.BACKGROUND);

        int anchoTarjeta = horizontal
                ? Math.min(dp(880), anchoPantalla - dp(20))
                : Math.min(dp(520), anchoPantalla - dp(16));
        FrameLayout.LayoutParams lpTarjeta = new FrameLayout.LayoutParams(
                anchoTarjeta, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTarjeta.gravity = Gravity.CENTER;
        raiz.addView(tarjeta, lpTarjeta);

        // Columna con títulos, barra, créditos y botones. En horizontal va a la
        // derecha del arte; en vertical, debajo.
        LinearLayout info = new LinearLayout(this);
        info.setOrientation(LinearLayout.VERTICAL);
        info.setGravity(Gravity.CENTER_HORIZONTAL);
        if (horizontal) info.setPadding(dp(20), 0, 0, 0);

        // Arte del splash dentro de su recuadro redondeado.
        ImageView arte = new ImageView(this);
        int idArte = getResources().getIdentifier("splash", "drawable", getPackageName());
        if (idArte == 0) {
            idArte = getResources().getIdentifier("visioneslogo", "drawable", getPackageName());
        }
        if (idArte != 0) {
            // El arte es PNG transparente: degradado celeste muy claro, no blanco.
            GradientDrawable marco = new GradientDrawable(
                    GradientDrawable.Orientation.TOP_BOTTOM,
                    new int[]{0xFFD4ECFF, 0xFF96C9EE});
            marco.setCornerRadius(dp(20));
            marco.setStroke(dp(1), 0xFF5A9FD0);
            arte.setBackground(marco);
            arte.setImageResource(idArte);
            arte.setScaleType(ImageView.ScaleType.FIT_CENTER);
            arte.setPadding(dp(2), dp(2), dp(2), dp(2));
            Drawable dibujoArte = arte.getDrawable();
            int anchoArte = horizontal
                    ? Math.min(dp(330), Math.round(anchoTarjeta * 0.38f))
                    : anchoTarjeta - dp(24);
            int altoArte = Math.round(anchoArte * 2f / 3f);
            if (dibujoArte != null && dibujoArte.getIntrinsicWidth() > 0
                    && dibujoArte.getIntrinsicHeight() > 0) {
                altoArte = Math.round((anchoArte - dp(4)) * (float)
                        dibujoArte.getIntrinsicHeight() / dibujoArte.getIntrinsicWidth());
            }
            if (horizontal) {
                // En horizontal el arte nunca debe empujar los botones fuera.
                altoArte = Math.min(altoArte, altoPantalla - dp(48));
                tarjeta.addView(arte, new LinearLayout.LayoutParams(anchoArte, altoArte));
            } else {
                tarjeta.addView(arte, new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT, altoArte));
            }
        }

        // "Visiones" en negrita amarilla y "BancoAcred" en azul claro.
        final TextView titulo = new TextView(this);
        String textoTitle = "Visiones BancoAcred";
        SpannableString tituloSpan = new SpannableString(textoTitle);
        tituloSpan.setSpan(new StyleSpan(Typeface.BOLD), 0, 8,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        tituloSpan.setSpan(new ForegroundColorSpan(0xFFFFD400), 0, 8,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        tituloSpan.setSpan(new ForegroundColorSpan(0xFFB0D0FF), 8, textoTitle.length(),
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        titulo.setText(tituloSpan);
        titulo.setTextSize(horizontal ? 22 : 26);
        titulo.setTypeface(null, Typeface.BOLD);
        titulo.setGravity(Gravity.CENTER);
        titulo.setLetterSpacing(-0.02f);
        LinearLayout.LayoutParams lpTitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpTitulo.topMargin = dp(horizontal ? 0 : 12);
        info.addView(titulo, lpTitulo);

        TextView subtitulo = new TextView(this);
        subtitulo.setText("Acreditación Bancaria Digital");
        subtitulo.setTextSize(horizontal ? 13 : 14);
        subtitulo.setTypeface(null, Typeface.BOLD);
        subtitulo.setTextColor(0xFFB0D0FF);
        subtitulo.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpSubtitulo = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSubtitulo.topMargin = dp(2);
        info.addView(subtitulo, lpSubtitulo);

        TextView lema = new TextView(this);
        lema.setText("Rápida ● Segura ● Confiable");
        lema.setTextSize(horizontal ? 11.5f : 12.5f);
        lema.setTypeface(null, Typeface.BOLD);
        lema.setTextColor(0xFFFFD400);
        lema.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpLema = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpLema.topMargin = dp(2);
        info.addView(lema, lpLema);

        // Estado de carga, con transiciones suaves entre mensajes.
        final TextView estado = new TextView(this);
        estado.setText(textoActual);
        estado.setTextSize(horizontal ? 12.5f : 13.5f);
        estado.setTextColor(SUAVE);
        estado.setGravity(Gravity.CENTER);
        estado.setMinHeight(dp(22));
        LinearLayout.LayoutParams lpEstado = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpEstado.topMargin = dp(horizontal ? 10 : 16);
        lpEstado.bottomMargin = dp(horizontal ? 6 : 10);
        info.addView(estado, lpEstado);

        // Riel de la barra con sombra interior y borde casi invisible.
        GradientDrawable riel = new GradientDrawable();
        riel.setCornerRadius(dp(10));
        riel.setColor(BORDE);
        riel.setStroke(dp(1), 0x0AFFFFFF);
        final FrameLayout contenedorBarra = new FrameLayout(this);
        contenedorBarra.setBackground(riel);

        final ProgresoDrawable relleno = new ProgresoDrawable();
        ProgressBar progreso = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progreso.setMax(100);
        progreso.setIndeterminate(false);
        progreso.setProgressDrawable(relleno);
        contenedorBarra.addView(progreso, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(16)));
        info.addView(contenedorBarra, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(16)));

        // Créditos y versión.
        TextView legales = new TextView(this);
        String textoLegales = "Cortesía de Unicornio Software® para\nMiPyMe \"Visiones\"\n"
                + "Copyright © " + AppInfo.anioActual() + ". All Right Reserved";
        SpannableString legalesSpan = new SpannableString(textoLegales);
        int inicioVisiones = textoLegales.indexOf("\"Visiones\"") + 1;
        int finVisiones = inicioVisiones + 8;
        legalesSpan.setSpan(new StyleSpan(Typeface.BOLD), inicioVisiones, finVisiones,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        legalesSpan.setSpan(new ForegroundColorSpan(0xFFFFD400), inicioVisiones, finVisiones,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        legales.setText(legalesSpan);
        legales.setTextSize(horizontal ? 10.5f : 11.5f);
        legales.setTextColor(SUAVE);
        legales.setAlpha(0.85f);
        legales.setGravity(Gravity.CENTER);
        legales.setLineSpacing(0, horizontal ? 1.35f : 1.5f);
        LinearLayout.LayoutParams lpLegales = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpLegales.topMargin = dp(horizontal ? 12 : 20);
        info.addView(legales, lpLegales);

        TextView version = new TextView(this);
        version.setText(AppInfo.linea(this));
        version.setTextSize(horizontal ? 10 : 11);
        version.setTextColor(SUAVE);
        version.setAlpha(0.6f);
        version.setGravity(Gravity.CENTER);
        version.setLetterSpacing(0.02f);
        LinearLayout.LayoutParams lpVersion = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVersion.topMargin = dp(4);
        info.addView(version, lpVersion);

        // Botones: mismo tamaño, Entrar con resplandor y Cerrar sin animación infinita.
        LinearLayout botones = new LinearLayout(this);
        botones.setOrientation(LinearLayout.HORIZONTAL);
        botones.setGravity(Gravity.CENTER_VERTICAL);
        botones.setClipChildren(false);

        // Botones como en el modelo: Entrar pegado al borde izquierdo del
        // contenedor y Cerrar al derecho, con el lado exterior recto y el
        // interior redondeado a media altura (mitad de píldora). El ancho sale
        // del propio contenedor, así se ajusta a cualquier pantalla.
        final int altoBoton = dp(horizontal ? 48 : 52);
        final int radioBoton = altoBoton / 2;
        final int separacion = dp(horizontal ? 16 : 24);

        FrameLayout marcoEntrar = new FrameLayout(this);
        marcoEntrar.setClipChildren(false);
        View halo = new View(this);
        GradientDrawable formaHalo = new GradientDrawable();
        formaHalo.setShape(GradientDrawable.RECTANGLE);
        float radioHalo = radioBoton + dp(6);
        formaHalo.setCornerRadii(new float[]{0, 0, radioHalo, radioHalo,
                radioHalo, radioHalo, 0, 0});
        formaHalo.setColor(VERDE_BRILLO);
        halo.setBackground(formaHalo);
        halo.setAlpha(0.10f);
        halo.setVisibility(View.INVISIBLE);   // no se ve hasta que termina la carga
        FrameLayout.LayoutParams lpHalo = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
        lpHalo.setMargins(0, -dp(6), -dp(6), -dp(6));
        marcoEntrar.addView(halo, lpHalo);

        final Button entrar = botonAccion("Entrar", VERDE, VERDE_OSCURO,
                "fa_enter", radioBoton, true);
        // Fondo propio: degradado verde con un brillo que lo recorre en bucle.
        fondoEntrar = new FondoEntrar(VERDE, VERDE_OSCURO,
                new float[]{0, 0, radioBoton, radioBoton, radioBoton, radioBoton, 0, 0});
        entrar.setBackground(fondoEntrar);
        // El fondo propio no aporta contorno: se lo damos para conservar la sombra.
        entrar.setOutlineProvider(new ViewOutlineProvider() {
            @Override public void getOutline(View v, Outline contorno) {
                contorno.setRoundRect(0, 0, v.getWidth(), v.getHeight(), radioBoton);
                contorno.setAlpha(1f);
            }
        });
        entrar.setVisibility(View.INVISIBLE);
        entrar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { entrarApp(); }
        });
        marcoEntrar.addView(entrar, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        final Button cerrar = botonAccion("Cerrar", ROJO, ROJO_OSCURO,
                "fa_xmark", radioBoton, false);
        efectoBoton(entrar);
        efectoBoton(cerrar);
        cerrar.setVisibility(View.INVISIBLE);
        cerrar.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View v) { AppInfo.salir(SplashActivity.this); }
        });

        LinearLayout.LayoutParams lpEntrar = new LinearLayout.LayoutParams(0, altoBoton, 1f);
        botones.addView(marcoEntrar, lpEntrar);
        LinearLayout.LayoutParams lpCerrar = new LinearLayout.LayoutParams(0, altoBoton, 1f);
        lpCerrar.leftMargin = separacion;
        botones.addView(cerrar, lpCerrar);

        // Márgenes negativos: el ancho del renglón crece hasta el borde real del
        // contenedor (descontando su relleno) para que ambos botones queden pegados.
        LinearLayout.LayoutParams lpFila = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, altoBoton);
        lpFila.leftMargin = horizontal ? 0 : -dp(12);
        lpFila.rightMargin = -dp(horizontal ? 16 : 12);
        lpFila.topMargin = dp(horizontal ? 14 : 22);
        lpFila.gravity = Gravity.CENTER_HORIZONTAL;
        info.addView(botones, lpFila);

        if (horizontal) {
            tarjeta.addView(info, new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        } else {
            tarjeta.addView(info, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        setContentView(scrollRaiz, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        InsetsSistema.respetar(scrollRaiz);

        // La barra necesita sus medidas reales para crear los degradados.
        contenedorBarra.post(new Runnable() {
            @Override public void run() {
                relleno.preparar(contenedorBarra.getWidth(), contenedorBarra.getHeight(), dp(10));
            }
        });

        // Brillo que recorre el relleno continuamente.
        brillo = ValueAnimator.ofFloat(0f, 1f);
        brillo.setDuration(2000);
        brillo.setRepeatCount(ValueAnimator.INFINITE);
        brillo.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                relleno.setFase((Float) a.getAnimatedValue());
            }
        });
        brillo.start();

        // Brillo del botón Entrar: recorre el fondo y descansa antes de repetir.
        brilloBoton = ValueAnimator.ofFloat(0f, 1f);
        brilloBoton.setDuration(2600);
        brilloBoton.setRepeatCount(ValueAnimator.INFINITE);
        brilloBoton.setInterpolator(new LinearInterpolator());
        brilloBoton.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                if (!activa || fondoEntrar == null) return;
                fondoEntrar.setFase((Float) a.getAnimatedValue());
            }
        });
        brilloBoton.start();

        // Al volver a crear la interfaz tras un giro se muestra el avance real.
        progreso.setProgress((int) avance);
        if (finalizado) {
            aplicarEstadoFinal(estado, entrar, cerrar, halo);
            return;
        }

        manejador.postDelayed(new Runnable() {
            @Override public void run() {
                if (!activa || isFinishing()) return;
                avance = Math.min(100, avance + (0.8f + azar.nextFloat() * 2.8f));
                progreso.setProgress((int) avance);

                if (avance < 40) {
                    cambiarTexto(estado, "Preparando base de datos...");
                } else if (avance < 80) {
                    cambiarTexto(estado, "Cargando datos locales...");
                } else if (avance < 100) {
                    cambiarTexto(estado, "Finalizando...");
                }

                if (avance < 100) {
                    manejador.postDelayed(this, 120);
                } else {
                    manejador.postDelayed(new Runnable() {
                        @Override public void run() {
                            if (activa) {
                                finalizado = true;
                                mostrarMensajeFinal(estado, entrar, cerrar, halo);
                            }
                        }
                    }, 300);
                }
            }
        }, 120);
    }

    /** Reemplaza el texto con fade-out / fade-in, sin solapar transiciones. */
    private void cambiarTexto(final TextView estado, final String nuevo) {
        if (transicionActiva || nuevo.equals(textoActual)) return;
        transicionActiva = true;
        textoActual = nuevo;
        estado.animate().cancel();
        estado.animate().alpha(0f).translationY(-dp(6)).setDuration(300)
                .setListener(new AnimatorListenerAdapter() {
                    @Override public void onAnimationEnd(Animator a) {
                        if (!activa || finalizado) {
                            transicionActiva = false;
                            return;
                        }
                        estado.setText(nuevo);
                        estado.setAlpha(0f);
                        estado.setTranslationY(dp(10));
                        estado.animate().alpha(1f).translationY(0).setDuration(450)
                                .setListener(new AnimatorListenerAdapter() {
                                    @Override public void onAnimationEnd(Animator b) {
                                        transicionActiva = false;
                                    }
                                }).start();
                    }
                }).start();
    }

    /** Letra del estado final: algo más grande para que el brillo se aprecie mejor. */
    private float tamanoTextoFinal() {
        return getResources().getConfiguration().orientation == Configuration.ORIENTATION_LANDSCAPE
                ? 15.5f : 18f;
    }

    /** Texto final en verde brillante: sin fade ni desplazamiento, solo brillo continuo. */
    private void mostrarMensajeFinal(final TextView estado, final Button entrar,
                                     final Button cerrar, final View halo) {
        // Cualquier transición pendiente se descarta para que no mueva el texto después.
        transicionActiva = false;
        estado.animate().cancel();

        textoActual = "BASE DE DATOS PREPARADA";
        estado.setText(textoActual);
        estado.setTextSize(tamanoTextoFinal());
        estado.setTextColor(VERDE_BRILLO);
        estado.setTypeface(null, android.graphics.Typeface.BOLD);
        estado.setLetterSpacing(0.01f);
        estado.setAlpha(1f);
        estado.setTranslationY(0f);
        estado.setScaleX(1f);
        estado.setScaleY(1f);
        estado.setShadowLayer(dp(12), 0, 0, Color.argb(150, 29, 233, 182));

        brilloTexto = new BrilloLetras(estado, textoActual, VERDE_BRILLO);
        brilloTexto.iniciar();

        aparecer(entrar);
        aparecer(cerrar);
        halo.setVisibility(View.VISIBLE);
        halo.setAlpha(0.10f);
        estado.postDelayed(new Runnable() {
            @Override public void run() {
                if (activa) pulsarEntrar(entrar, halo);
            }
        }, 450);
    }

    /** Estado final al reconstruir la pantalla tras girar: el brillo sigue animado. */
    private void aplicarEstadoFinal(TextView estado, Button entrar, Button cerrar, View halo) {
        textoActual = "BASE DE DATOS PREPARADA";
        transicionActiva = false;
        estado.setText(textoActual);
        estado.setTextSize(tamanoTextoFinal());
        estado.setTextColor(VERDE_BRILLO);
        estado.setTypeface(null, Typeface.BOLD);
        estado.setLetterSpacing(0.01f);
        estado.setAlpha(1f);
        estado.setTranslationY(0);
        estado.setScaleX(1f);
        estado.setScaleY(1f);
        estado.setShadowLayer(dp(12), 0, 0, Color.argb(150, 29, 233, 182));
        brilloTexto = new BrilloLetras(estado, textoActual, VERDE_BRILLO);
        brilloTexto.iniciar();

        entrar.setVisibility(View.VISIBLE);
        entrar.setAlpha(1f);
        entrar.setTranslationY(0);
        entrar.setScaleX(1f);
        entrar.setScaleY(1f);
        cerrar.setVisibility(View.VISIBLE);
        cerrar.setAlpha(1f);
        cerrar.setTranslationY(0);
        halo.setVisibility(View.VISIBLE);
        halo.setAlpha(0.25f);
        pulsarEntrar(entrar, halo);
    }

    private void entrarApp() {
        startActivity(new Intent(SplashActivity.this, MainActivity.class));
        finish();
    }

    private void aparecer(View vista) {
        vista.setVisibility(View.VISIBLE);
        vista.setAlpha(0f);
        vista.setTranslationY(dp(10));
        vista.setScaleX(0.96f);
        vista.setScaleY(0.96f);
        vista.animate().alpha(1f).translationY(0).scaleX(1f).scaleY(1f)
                .setDuration(400).start();
    }

    /** Pulso continuo del botón Entrar: halo, escala y resplandor del texto. */
    private void pulsarEntrar(final Button entrar, final View halo) {
        pulso = ValueAnimator.ofFloat(0f, 1f);
        pulso.setDuration(1800);
        pulso.setRepeatCount(ValueAnimator.INFINITE);
        pulso.setRepeatMode(ValueAnimator.REVERSE);
        // Curva suave: el brillo respira en lugar de parpadear.
        pulso.setInterpolator(new AccelerateDecelerateInterpolator());
        pulso.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                if (!activa) return;
                float t = (Float) a.getAnimatedValue();
                halo.setAlpha(0.10f + 0.35f * t);
                // Sin escalar: el botón está pegado al borde del contenedor y
                // cualquier crecimiento se recortaría. El pulso va en el halo.
                entrar.setShadowLayer(dp(3) + dp(13) * t, 0, 0,
                        Color.argb((int) (70 + 150 * t), 29, 233, 182));
            }
        });
        pulso.start();
    }

    /**
     * Respuesta al toque: el botón se hunde al presionar y vuelve con un rebote
     * corto al soltar. Con ratón o lápiz (los únicos que envían hover en Android)
     * se ilumina ligeramente al pasar por encima.
     */
    private void efectoBoton(final Button b) {
        b.setOnTouchListener(new View.OnTouchListener() {
            @Override public boolean onTouch(View v, MotionEvent evento) {
                switch (evento.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        hundirBoton(v, true);
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        hundirBoton(v, false);
                        break;
                    default:
                        break;
                }
                return false;   // no consume el toque: el clic sigue funcionando
            }
        });
        b.setOnHoverListener(new View.OnHoverListener() {
            @Override public boolean onHover(View v, MotionEvent evento) {
                int accion = evento.getActionMasked();
                if (accion == MotionEvent.ACTION_HOVER_ENTER) {
                    v.animate().cancel();
                    v.animate().scaleX(1.015f).scaleY(1.015f).setDuration(120)
                            .setInterpolator(new DecelerateInterpolator()).start();
                } else if (accion == MotionEvent.ACTION_HOVER_EXIT) {
                    v.animate().cancel();
                    v.animate().scaleX(1f).scaleY(1f).setDuration(160)
                            .setInterpolator(new DecelerateInterpolator()).start();
                }
                return false;
            }
        });
    }

    /** Hundimiento al presionar y vuelta con rebote al soltar. */
    private void hundirBoton(View v, boolean presionado) {
        v.animate().cancel();
        if (presionado) {
            v.animate().scaleX(0.975f).scaleY(0.975f).alpha(0.88f).setDuration(90)
                    .setInterpolator(new DecelerateInterpolator()).start();
        } else {
            v.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(220)
                    .setInterpolator(new OvershootInterpolator(2.5f)).start();
        }
    }

    /**
     * Botón idéntico para Entrar y Cerrar. Solo cambian los colores y el icono.
     * Con haciaDerecha = true el lado recto es el izquierdo y el redondeado el
     * derecho (Entrar, pegado al borde izquierdo); con false, al revés (Cerrar).
     * El icono se coloca hacia el centro de la pantalla.
     */
    private Button botonAccion(String texto, int colorInicio, int colorFin,
                               String nombreIcono, int radio, boolean haciaDerecha) {
        Button b = new Button(this);
        b.setText(texto);
        b.setTextSize(14);
        b.setAllCaps(true);
        b.setTypeface(null, android.graphics.Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        GradientDrawable fondo = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{colorInicio, colorFin});
        fondo.setShape(GradientDrawable.RECTANGLE);
        float r = radio;
        fondo.setCornerRadii(haciaDerecha
                ? new float[]{0, 0, r, r, r, r, 0, 0}
                : new float[]{r, r, 0, 0, 0, 0, r, r});
        b.setBackground(fondo);
        b.setElevation(dp(5));
        b.setOutlineProvider(ViewOutlineProvider.BACKGROUND);
        int id = getResources().getIdentifier(nombreIcono, "drawable", getPackageName());
        if (id != 0) {
            Drawable icono = getDrawable(id).mutate();
            icono.setColorFilter(Color.WHITE, android.graphics.PorterDuff.Mode.SRC_IN);
            icono.setBounds(0, 0, dp(18), dp(18));
            if (haciaDerecha) b.setCompoundDrawables(null, null, icono, null);
            else b.setCompoundDrawables(icono, null, null, null);
            b.setCompoundDrawablePadding(dp(8));
        }
        b.setPadding(dp(12), 0, dp(12), 0);
        return b;
    }

    private int dp(int valor) {
        return (int) (valor * getResources().getDisplayMetrics().density);
    }

    /**
     * Fondo del botón Entrar: degradado verde con el lado interior redondeado
     * y una franja de luz que lo recorre de izquierda a derecha y luego descansa.
     */
    private static class FondoEntrar extends Drawable {
        private final int colorInicio;
        private final int colorFin;
        private final float[] radios;
        private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint luzPintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF area = new RectF();
        private final Path forma = new Path();
        private final Matrix matriz = new Matrix();
        private LinearGradient base;
        private LinearGradient luz;
        private int ancho;
        private float fase = 1f;

        FondoEntrar(int colorInicio, int colorFin, float[] radios) {
            this.colorInicio = colorInicio;
            this.colorFin = colorFin;
            this.radios = radios;
        }

        /** fase 0..1: la franja cruza durante el primer 70 % y luego se apaga. */
        void setFase(float valor) {
            fase = valor;
            if (luz == null) return;
            float t = Math.min(1f, Math.max(0f, valor / 0.7f));
            matriz.setTranslate((t * 2f - 1f) * ancho, 0);
            luz.setLocalMatrix(matriz);
            luzPintura.setAlpha(valor <= 0.7f ? 255 : 0);
            invalidateSelf();
        }

        @Override protected void onBoundsChange(Rect limites) {
            ancho = Math.max(1, limites.width());
            area.set(limites);
            forma.reset();
            forma.addRoundRect(area, radios, Path.Direction.CW);
            base = new LinearGradient(limites.left, limites.top, limites.right,
                    limites.bottom, colorInicio, colorFin, Shader.TileMode.CLAMP);
            luz = new LinearGradient(0, 0, limites.width(), 0,
                    new int[]{0x00FFFFFF, 0x00FFFFFF, 0x5CFFFFFF, 0x00FFFFFF, 0x00FFFFFF},
                    new float[]{0f, 0.34f, 0.5f, 0.66f, 1f}, Shader.TileMode.CLAMP);
        }

        @Override public void draw(Canvas c) {
            if (base == null) return;
            pintura.setShader(base);
            c.drawPath(forma, pintura);
            if (luz == null || luzPintura.getAlpha() == 0) return;
            c.save();
            c.clipPath(forma);
            luzPintura.setShader(luz);
            c.drawRect(area, luzPintura);
            c.restore();
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }

    /** Relleno de la barra: degradado de 5 paradas + brillo que se desplaza. */
    private static class ProgresoDrawable extends Drawable {
        private final Paint pintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint brilloPintura = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final RectF recta = new RectF();
        private final Matrix matriz = new Matrix();
        private LinearGradient degradado;
        private LinearGradient brillo;
        private int ancho;
        private float radio;

        void preparar(int w, int h, float r) {
            ancho = Math.max(1, w);
            radio = r;
            degradado = new LinearGradient(0, 0, ancho, 0, COLOR_BARRA, null, Shader.TileMode.CLAMP);
            brillo = new LinearGradient(0, 0, ancho, 0,
                    new int[]{0x00000000, 0x40FFFFFF, 0x00000000}, null, Shader.TileMode.CLAMP);
            setBounds(0, 0, ancho, Math.max(1, h));
        }

        void setFase(float fase) {
            if (brillo == null) return;
            matriz.setTranslate((2f * fase - 1f) * ancho, 0);
            brillo.setLocalMatrix(matriz);
            invalidateSelf();
        }

        @Override public void draw(Canvas c) {
            if (degradado == null) return;
            int visible = getBounds().width() * getLevel() / 10000;
            c.save();
            c.clipRect(0, 0, visible, getBounds().height());
            recta.set(0, 0, getBounds().width(), getBounds().height());
            pintura.setShader(degradado);
            c.drawRoundRect(recta, radio, radio, pintura);
            brilloPintura.setShader(brillo);
            c.drawRoundRect(recta, radio, radio, brilloPintura);
            c.restore();
        }

        @Override protected boolean onLevelChange(int level) {
            invalidateSelf();
            return true;
        }

        @Override public void setAlpha(int alpha) { }
        @Override public void setColorFilter(ColorFilter cf) { }
        @Override public int getOpacity() { return PixelFormat.TRANSLUCENT; }
    }
}
