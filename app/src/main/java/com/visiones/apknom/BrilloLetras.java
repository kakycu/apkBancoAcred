package com.visiones.apknom;

import android.animation.ValueAnimator;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Shader;
import android.provider.Settings;
import android.text.TextPaint;
import android.widget.TextView;

/**
 * Brillo que recorre el texto de forma continua, como el indicador «Pensando 3s».
 *
 * El texto se escribe una sola vez y el brillo es un degradado que se desplaza sobre
 * la propia Paint del TextView. No hay spans por letra ni setText por frame: las
 * letras no se vuelven a medir y no pueden moverse ni cambiar de ancho.
 */
final class BrilloLetras {

    private static final long PERIODO = 3400L; // ms por pasada

    private static final int BLANCO = 0xFFFFFFFF;

    private final TextView vista;
    private final TextPaint pintura;
    private final Shader degradado;
    private final Matrix matriz = new Matrix();
    private final float anchoTexto;
    private ValueAnimator animador;

    BrilloLetras(TextView vista, String texto, int base) {
        this.vista = vista;

        int brillo = realzar(base);
        vista.setText(texto);
        pintura = vista.getPaint();
        anchoTexto = Math.max(1f, pintura.measureText(texto));

        degradado = new LinearGradient(
                0f, 0f, anchoTexto, 0f,
                new int[]{base, base, brillo, BLANCO, BLANCO, brillo, base, base},
                new float[]{0f, 0.22f, 0.36f, 0.44f, 0.56f, 0.64f, 0.78f, 1f},
                Shader.TileMode.REPEAT);
        pintura.setShader(degradado);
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
        pintura.setShader(degradado);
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
        pintura.setShader(null);
        vista.invalidate();
    }

    void detener() {
        if (animador != null) {
            animador.cancel();
            animador = null;
        }
    }

    /** Solo desplaza el degradado: ni setText ni requestLayout. */
    private void pintar(float fase) {
        matriz.setTranslate(fase * anchoTexto, 0f);
        degradado.setLocalMatrix(matriz);
        vista.invalidate();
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
