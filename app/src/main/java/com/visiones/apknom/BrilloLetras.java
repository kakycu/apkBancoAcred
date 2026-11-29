package com.visiones.apknom;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.provider.Settings;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.widget.TextView;

/**
 * Brillo que recorre el texto letra por letra, igual que el indicador «Pensando 3s».
 * Una sola pasada de izquierda a derecha, continua y sin parpadeo al cerrar el ciclo.
 *
 * Nota: TextView.setText(..., SPANNABLE) copia el texto, por eso aquí se construye
 * un SpannableString nuevo en cada frame y se vuelve a asignar.
 */
final class BrilloLetras {

    private static final long PERIODO = 3400L; // ms por pasada
    private static final int COLA = 6;         // letras de hueco antes de volver a empezar

    private static final int BLANCO = 0xFFFFFFFF;

    private final TextView vista;
    private final String texto;
    private final int base;
    private final int brillo; // mismo tono del tema, más vivo (verde o azul)
    private ValueAnimator animador;

    BrilloLetras(TextView vista, String texto, int base) {
        this.vista = vista;
        this.texto = texto;
        this.base = base;
        this.brillo = realzar(base);
        pintar(0f);
    }

    /** Arranca el recorrido continuo de izquierda a derecha. */
    void iniciar() {
        detener();
        // Si el usuario desactivó las animaciones del sistema, se muestra el texto quieto.
        float escala = Settings.Global.getFloat(vista.getContext().getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f);
        if (escala == 0f) {
            aplicarBase();
            return;
        }
        animador = ValueAnimator.ofFloat(0f, 1f);
        animador.setDuration(PERIODO);
        animador.setRepeatCount(ValueAnimator.INFINITE);
        animador.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override public void onAnimationUpdate(ValueAnimator a) {
                pintar((Float) a.getAnimatedValue());
            }
        });
        animador.start();
    }

    /** Texto quieto en el color base, para estados finales o al reconstruir la pantalla. */
    void aplicarBase() {
        detener();
        vista.setText(armar(-1f), TextView.BufferType.SPANNABLE);
    }

    void detener() {
        if (animador != null) {
            animador.cancel();
            animador = null;
        }
    }

    private void pintar(float fase) {
        vista.setText(armar(fase), TextView.BufferType.SPANNABLE);
    }

    private SpannableString armar(float fase) {
        SpannableString sp = new SpannableString(texto);
        int largo = texto.length() + COLA;
        float pos = fase * largo;
        for (int i = 0; i < texto.length(); i++) {
            int c = base;
            if (fase >= 0f) {
                float u = (((i - pos) % largo) + largo) % largo / (float) largo;
                c = colorDe(u);
            }
            sp.setSpan(new ForegroundColorSpan(c), i, i + 1,
                    SpannableString.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return sp;
    }

    /** u en [0,1): base -> brillo del tema -> blanco -> brillo del tema -> base. Sin salto. */
    private int colorDe(float u) {
        if (u < 0.22f || u >= 0.78f) return base;
        if (u < 0.36f) return mezclar(base, brillo, (u - 0.22f) / 0.14f);
        if (u < 0.40f) return mezclar(brillo, BLANCO, (u - 0.36f) / 0.04f);
        if (u < 0.60f) return BLANCO;
        if (u < 0.64f) return mezclar(BLANCO, brillo, (u - 0.60f) / 0.04f);
        return mezclar(brillo, base, (u - 0.64f) / 0.14f);
    }

    /** Mismo tono del acento, subido a brillo máximo y aclarado un poco. */
    private static int realzar(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hsv[2] = 1f;                                  // valor máximo
        hsv[1] = Math.min(1f, hsv[1] * 0.9f + 0.08f); // saturación alta
        return mezclar(Color.HSVToColor(hsv), BLANCO, 0.22f);
    }

    private static int mezclar(int a, int b, float t) {
        return Color.rgb(
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * t),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * t),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * t));
    }
}
