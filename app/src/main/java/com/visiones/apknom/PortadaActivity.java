package com.visiones.apknom;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.text.Spannable;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.view.animation.AlphaAnimation;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

/** Portada de lanzamiento: muestra el icono de la app durante 4 segundos antes del splash. */
public class PortadaActivity extends Activity {

    private static final long ESPERA = 4000L;
    private static final long DESVANECER = 300L;

    /** Evita que un temporizador pendiente vuelva a abrir el splash tras salir. */
    private boolean activa = true;

    @Override
    protected void onDestroy() {
        activa = false;
        super.onDestroy();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        InsetsSistema.preparar(getWindow());

        Tema.Paleta paleta = Tema.paleta(this);
        getWindow().setStatusBarColor(paleta.fondo);
        getWindow().setNavigationBarColor(paleta.fondo);

        int dp = (int) getResources().getDisplayMetrics().density;
        LinearLayout raiz = new LinearLayout(this);
        raiz.setOrientation(LinearLayout.VERTICAL);
        raiz.setGravity(Gravity.CENTER);
        raiz.setBackgroundColor(paleta.fondo);
        raiz.setPadding(24 * dp, 24 * dp, 24 * dp, 24 * dp);

        ImageView icono = new ImageView(this);
        // Arte original completo: el icono del launcher está recortado a cuadrado.
        // Se prefiere la tarjeta de presentación si está disponible.
        int idIcono = getResources().getIdentifier("portada_tarjetas", "drawable", getPackageName());
        if (idIcono == 0) {
            idIcono = getResources().getIdentifier("portada_icono", "drawable", getPackageName());
        }
        if (idIcono == 0) {
            idIcono = getResources().getIdentifier("ic_launcher", "mipmap", getPackageName());
        }
        Drawable arte = null;
        if (idIcono != 0) {
            icono.setImageResource(idIcono);
            icono.setScaleType(ImageView.ScaleType.FIT_CENTER);
            arte = icono.getDrawable();
        }
        if (arte != null && arte.getIntrinsicWidth() > 0) {
            // Ancho fluido: la tarjeta se ve grande sin cortarse en pantallas
            // estrechas ni empujar el texto fuera en horizontal.
            int anchoPantalla = getResources().getDisplayMetrics().widthPixels;
            int altoPantalla = getResources().getDisplayMetrics().heightPixels;
            boolean horizontal = anchoPantalla > altoPantalla;
            int ancho = Math.min(horizontal ? 340 * dp : 280 * dp, anchoPantalla - 64 * dp);
            int alto = Math.round(ancho * (float) arte.getIntrinsicHeight()
                    / arte.getIntrinsicWidth());
            int altoMax = Math.round(altoPantalla * (horizontal ? 0.50f : 0.42f));
            if (alto > altoMax) {
                alto = altoMax;
                ancho = Math.round(alto * arte.getIntrinsicWidth()
                        / (float) arte.getIntrinsicHeight());
            }
            raiz.addView(icono, new LinearLayout.LayoutParams(ancho, alto));
        }

        TextView nombre = new TextView(this);
        String textoNombre = "Visiones BancoAcred";
        SpannableString nombreSpan = new SpannableString(textoNombre);
        nombreSpan.setSpan(new StyleSpan(Typeface.BOLD), 0, 8,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        nombreSpan.setSpan(new ForegroundColorSpan(0xFFFFD400), 0, 8,
                Spannable.SPAN_EXCLUSIVE_EXCLUSIVE);
        nombre.setText(nombreSpan);
        nombre.setTextSize(24);
        nombre.setTypeface(null, Typeface.BOLD);
        nombre.setTextColor(paleta.texto);
        nombre.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpNombre = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpNombre.topMargin = 24 * dp;
        raiz.addView(nombre, lpNombre);

        TextView aviso = new TextView(this);
        aviso.setText("Preparando la aplicación…");
        aviso.setTextSize(14);
        aviso.setTextColor(paleta.textoSuave);
        aviso.setGravity(Gravity.CENTER);
        raiz.addView(aviso, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView version = new TextView(this);
        version.setText(AppInfo.linea(this));
        version.setTextSize(12);
        version.setTextColor(paleta.textoSuave);
        version.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lpVersion = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpVersion.topMargin = 0;
        raiz.addView(version, lpVersion);

        setContentView(raiz, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        InsetsSistema.respetar(raiz);

        AlphaAnimation entrada = new AlphaAnimation(0f, 1f);
        entrada.setDuration(500);
        raiz.startAnimation(entrada);

        raiz.postDelayed(new Runnable() {
            @Override public void run() {
                if (!activa || isFinishing()) return;
                AlphaAnimation salida = new AlphaAnimation(1f, 0f);
                salida.setDuration(DESVANECER);
                salida.setFillAfter(true);
                raiz.startAnimation(salida);
            }
        }, ESPERA - DESVANECER);
        raiz.postDelayed(new Runnable() {
            @Override public void run() {
                if (!activa || isFinishing()) return;
                startActivity(new Intent(PortadaActivity.this, SplashActivity.class));
                finish();
            }
        }, ESPERA);
    }
}
