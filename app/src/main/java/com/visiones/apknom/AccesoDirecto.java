package com.visiones.apknom;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import android.os.Build;

/**
 * Acceso directo en la pantalla de inicio. Android 8 (API 26) y superiores
 * permiten pedirle al launcher que ancle un acceso directo; en versiones
 * anteriores no se puede hacer sin el permiso obsoleto INSTALL_SHORTCUT.
 */
public final class AccesoDirecto {

    private static final String PREFS = "acceso_directo";
    private static final String CLAVE_PREGUNTADO = "preguntado";
    private static final String ID = "visiones_portada";

    private AccesoDirecto() { }

    /** El launcher de este dispositivo puede anclar accesos directos. */
    public static boolean disponible(Context contexto) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return false;
        try {
            ShortcutManager gestor = (ShortcutManager) contexto.getSystemService(
                    Context.SHORTCUT_SERVICE);
            return gestor != null && gestor.isRequestPinShortcutSupported();
        } catch (Exception e) {
            return false;
        }
    }

    /** Solo se pregunta la primera vez que se entra en la aplicación. */
    public static boolean debePreguntar(Context contexto) {
        if (!disponible(contexto) || yaPreguntado(contexto)) return false;
        // Si el acceso ya está anclado (por ejemplo, tras borrar los datos de la
        // app), no tiene sentido volver a ofrecerlo.
        try {
            ShortcutManager gestor = (ShortcutManager) contexto.getSystemService(
                    Context.SHORTCUT_SERVICE);
            if (gestor != null) {
                for (ShortcutInfo acceso : gestor.getPinnedShortcuts()) {
                    if (ID.equals(acceso.getId())) {
                        marcarPreguntado(contexto);
                        return false;
                    }
                }
            }
        } catch (Exception ignorado) {
            // Si el launcher falla al consultar, se mantiene la pregunta normal.
        }
        return true;
    }

    public static boolean yaPreguntado(Context contexto) {
        return preferencias(contexto).getBoolean(CLAVE_PREGUNTADO, false);
    }

    public static void marcarPreguntado(Context contexto) {
        preferencias(contexto).edit().putBoolean(CLAVE_PREGUNTADO, true).apply();
    }

    /**
     * Pide al launcher que cree el acceso directo. El sistema muestra su propio
     * diálogo de confirmación; devuelve false si esta versión de Android o el
     * launcher no lo permiten.
     */
    public static boolean pedir(Activity actividad) {
        if (!disponible(actividad)) return false;
        try {
            ShortcutManager gestor = (ShortcutManager) actividad.getSystemService(
                    Context.SHORTCUT_SERVICE);
            if (gestor == null) return false;

            Intent abrir = new Intent(actividad, PortadaActivity.class);
            abrir.setAction(Intent.ACTION_MAIN);
            abrir.addCategory(Intent.CATEGORY_LAUNCHER);
            abrir.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);

            int idIcono = actividad.getApplicationInfo().icon;
            if (idIcono == 0) return false;

            ShortcutInfo acceso = new ShortcutInfo.Builder(actividad, ID)
                    .setShortLabel("BancoAcred")
                    .setLongLabel("Visiones BancoAcred")
                    .setIcon(Icon.createWithResource(actividad, idIcono))
                    .setIntent(abrir)
                    .build();

            return gestor.requestPinShortcut(acceso, null);
        } catch (Exception e) {
            return false;
        }
    }

    private static SharedPreferences preferencias(Context contexto) {
        return contexto.getApplicationContext()
                .getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
