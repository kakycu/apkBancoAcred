package com.visiones.apknom;

import android.content.Context;

/** Paletas de la aplicación y preferencia de tema (oscuro / azul). */
public final class Tema {

    private static final String PREFS = "visiones_prefs";
    private static final String CLAVE_AZUL = "tema_azul";

    private Tema() { }

    public static final class Paleta {
        public final int fondo;
        public final int panel;
        public final int borde;
        public final int acento;
        public final int acentoSuave;
        public final int peligro;
        public final int texto;
        public final int textoSuave;
        public final int barra;

        Paleta(int fondo, int panel, int borde, int acento, int acentoSuave,
               int peligro, int texto, int textoSuave, int barra) {
            this.fondo = fondo;
            this.panel = panel;
            this.borde = borde;
            this.acento = acento;
            this.acentoSuave = acentoSuave;
            this.peligro = peligro;
            this.texto = texto;
            this.textoSuave = textoSuave;
            this.barra = barra;
        }
    }

    private static final Paleta OSCURO = new Paleta(
            0xFF202020, 0xFF2B2B2B, 0xFF3B3B3B, 0xFF0078D4, 0xFF1F5E96,
            0xFFC42B1C, 0xFFF3F3F3, 0xFFB8C4D0, 0xFF333333);

    private static final Paleta AZUL = new Paleta(
            0xFF071426, 0xFF0D2038, 0xFF1E4D7B, 0xFF2FBF71, 0xFF17663D,
            0xFFE5534B, 0xFFF2F8FF, 0xFFB6CCE4, 0xFF12395E);

    public static boolean esAzul(Context contexto) {
        return contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .getBoolean(CLAVE_AZUL, true);
    }

    public static void guardar(Context contexto, boolean azul) {
        contexto.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putBoolean(CLAVE_AZUL, azul).apply();
    }

    public static Paleta paleta(Context contexto) {
        return esAzul(contexto) ? AZUL : OSCURO;
    }
}
