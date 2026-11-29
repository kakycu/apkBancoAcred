package com.visiones.apknom;

import android.os.Build;
import android.view.View;
import android.view.Window;
import android.view.WindowInsets;

/**
 * Hace que el contenido respete la barra de estado y la de navegación incluso
 * en Android 15/16, donde el sistema puede forzar el modo edge-to-edge y
 * ignorar la opción del manifiesto.
 *
 * Se usa junto con windowOptOutEdgeToEdgeEnforcement en el manifiesto. Si el
 * sistema respeta la opción, los insets llegan a cero y no cambia nada; si no,
 * este listener añade el espacio exacto de las barras al layout principal.
 */
public final class InsetsSistema {

    private InsetsSistema() { }

    /** Solicita a la ventana que no se dibuje por encima de las barras. */
    public static void preparar(Window ventana) {
        if (Build.VERSION.SDK_INT >= 30) {
            ventana.setDecorFitsSystemWindows(true);
        }
    }

    /** Aplica los insets reales al layout raíz, conservando su padding original. */
    public static void respetar(final View raiz) {
        final int izquierda = raiz.getPaddingLeft();
        final int arriba = raiz.getPaddingTop();
        final int derecha = raiz.getPaddingRight();
        final int abajo = raiz.getPaddingBottom();

        raiz.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int l, t, r, b;
                if (Build.VERSION.SDK_INT >= 30) {
                    l = insets.getInsets(WindowInsets.Type.navigationBars()).left;
                    t = insets.getInsets(WindowInsets.Type.statusBars()).top;
                    r = insets.getInsets(WindowInsets.Type.navigationBars()).right;
                    b = insets.getInsets(WindowInsets.Type.navigationBars()).bottom;
                } else {
                    l = insets.getSystemWindowInsetLeft();
                    t = insets.getSystemWindowInsetTop();
                    r = insets.getSystemWindowInsetRight();
                    b = insets.getSystemWindowInsetBottom();
                }
                v.setPadding(izquierda + l, arriba + t, derecha + r, abajo + b);
                return insets;
            }
        });
        raiz.requestApplyInsets();
    }
}
