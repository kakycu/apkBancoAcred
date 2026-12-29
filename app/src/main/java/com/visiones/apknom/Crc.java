package com.visiones.apknom;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Réplica nativa en Java de PROCEDURE gencrc de gencrc.exe (VFP7).
 *
 * La función calcularCRC() reproduce paso a paso SUBSTR/VAL/STR/LENC/DTOC
 * del programa original, incluido el recorte de aux4 con LENC(aux4)-1 y el
 * Upper final que muestra el ejecutable compilado. El cálculo automático de
 * un archivo usa la hora de modificación del archivo (ADIR) sin desfase y
 * con el redondeo de 2 segundos de VFP7, para coincidir con gencrc.exe.
 */
public final class Crc {

    /** Sin desfase: se usa la hora real del archivo, igual que ADIR en VFP. */
    public static final long DESFASE_MS = 0L;

    private Crc() {
    }

    public static class Debug {
        public String nombre = "";
        public String nombre1 = "";
        public String ext = "";
        public String temp = "";
        public String temp1 = "";
        public String ultimwrite = "";
        public String h = "";
        public String tamanno = "";
        public String aux1 = "";
        public String aux2 = "";
        public String aux3 = "";
        public String aux4 = "";
        public String aux5 = "";
        public String aux6 = "";
        public String cadenaPos = "";
    }

    public static class Resultado {
        public final String etiqueta;
        public final String cruda;
        public final Debug debug;

        public Resultado(String etiqueta, String cruda, Debug debug) {
            this.etiqueta = etiqueta;
            this.cruda = cruda;
            this.debug = debug;
        }
    }

    /** Datos usados para el cálculo y que muestra el panel de depuración. */
    public static class Info {
        public String fuente = "";
        public String nombre = "";
        public long lastModifiedRaw;
        public long ajusteAdirMs;
        public String fecha = "";
        public String hora = "";
        public String tamano = "";
    }

    public static class Calculo {
        public final Resultado resultado;
        public final Info info;

        public Calculo(Resultado resultado, Info info) {
            this.resultado = resultado;
            this.info = info;
        }
    }

    /** Equivalente a parseInt(c, 10) de un solo carácter; no dígito => 0. */
    private static int valDigit(String s, int pos1based) {
        String str = s == null ? "" : s;
        int p = pos1based;
        if (p <= 0) p = 1;
        if (p > str.length()) return 0;
        char c = str.charAt(p - 1);
        if (c < '0' || c > '9') return 0;
        return c - '0';
    }

    /** Equivalente a String.prototype.substr(pos1based - 1, len) de JavaScript. */
    private static String substr(String s, int pos1based, int len) {
        String str = s == null ? "" : s;
        int p = pos1based;
        if (p <= 0) p = 1;
        if (p > str.length()) return "";
        if (len <= 0) return "";
        int inicio = p - 1;
        int fin = Math.min(str.length(), inicio + len);
        return str.substring(inicio, fin);
    }

    private static int lenc(String s) {
        return s == null ? 0 : s.length();
    }

    /** Equivalente a String(Math.trunc(n)) de JavaScript, con isFinite(). */
    private static String strTrim(double n) {
        if (Double.isNaN(n) || Double.isInfinite(n)) return "";
        if (n == 0.0d) return "0";
        return String.valueOf((long) n);
    }

    /**
     * Cálculo exacto del CRC a partir del nombre, fecha, hora y tamaño.
     * Fecha con formato DD/MM/YY, hora HH:MM:SS, tamaño en bytes como texto.
     */
    public static Resultado calcularCRC(String nombreArchivo, String fechaTexto,
                                        String horaTexto, String tamanoTexto) {
        String nombre = nombreArchivo == null ? "" : nombreArchivo.trim();
        String ultimwrite = fechaTexto == null ? "" : fechaTexto.trim();
        String h = horaTexto == null ? "" : horaTexto.trim();
        String tamanno = tamanoTexto == null ? "" : tamanoTexto.trim();

        int i = 1;
        boolean bandera = false;
        String ext = "";
        String nombre1 = "";
        while (i < lenc(nombre)) {
            String ch = substr(nombre, i, 1);
            if (!".".equals(ch) && !bandera) nombre1 = nombre1 + ch;
            if (".".equals(ch)) bandera = true;
            if (bandera) ext = ext + substr(nombre, i + 1, 1);
            i = i + 1;
        }

        String temp = nombre1.toUpperCase(Locale.ROOT);
        String temp1 = ext.toUpperCase(Locale.ROOT);

        String aux1 = strTrim(
                valDigit(ultimwrite, lenc(ultimwrite) - 2)
                        * valDigit(ultimwrite, lenc(ultimwrite) - 1)
                        / (double) valDigit(ultimwrite, lenc(ultimwrite))
        );

        String aux2 = strTrim(valDigit(h, 4) + valDigit(h, 7));
        if (lenc(aux2) > 1) aux2 = substr(aux2, lenc(aux2), 1);

        String aux3 = strTrim(valDigit(h, 4) + valDigit(h, 5));

        String aux4 = strTrim(valDigit(h, 7) + valDigit(h, 8));
        if (lenc(aux4) > 1) aux4 = substr(aux4, lenc(aux4) - 1, 1);

        String aux5;
        if (lenc(tamanno) >= 2) {
            aux5 = strTrim(valDigit(tamanno, 1) + valDigit(tamanno, 2));
        } else {
            aux5 = strTrim(valDigit(tamanno, 1));
        }

        String aux6 = strTrim(
                valDigit(h, 1) + valDigit(h, 2) + valDigit(h, 4) + valDigit(h, 5)
        );
        if (lenc(aux6) > 1) aux6 = substr(aux6, lenc(aux6), 1);

        String[] pos = new String[10];
        pos[1] = substr(temp, lenc(temp), 1);
        pos[2] = substr(ultimwrite, lenc(ultimwrite), 1);
        pos[3] = aux4;
        pos[4] = aux2;
        pos[5] = substr(ext, 2, 1);
        pos[6] = aux3;
        pos[7] = substr(aux5, 1, 1);
        pos[8] = substr(nombre1, lenc(nombre1), 1);
        pos[9] = aux6;

        StringBuilder etiqueta = new StringBuilder();
        int k = 1;
        while (k <= 9) {
            etiqueta.append(pos[k]);
            k = k + 1;
        }

        String cruda = etiqueta.toString();
        Debug debug = new Debug();
        debug.nombre = nombre;
        debug.nombre1 = nombre1;
        debug.ext = ext;
        debug.temp = temp;
        debug.temp1 = temp1;
        debug.ultimwrite = ultimwrite;
        debug.h = h;
        debug.tamanno = tamanno;
        debug.aux1 = aux1;
        debug.aux2 = aux2;
        debug.aux3 = aux3;
        debug.aux4 = aux4;
        debug.aux5 = aux5;
        debug.aux6 = aux6;
        debug.cadenaPos = cruda;

        return new Resultado(cruda.toUpperCase(Locale.ROOT), cruda, debug);
    }

    public static String formatearFecha(Date fecha) {
        return new SimpleDateFormat("dd/MM/yy", Locale.US).format(fecha);
    }

    public static String formatearHora(Date fecha) {
        return new SimpleDateFormat("HH:mm:ss", Locale.US).format(fecha);
    }

    /**
     * VFP7 obtiene la hora con ADIR()/FindFirstFile y la convierte con la
     * precisión de 2 segundos de MS-DOS (FileTimeToDosDateTime): cualquier
     * fracción de tiempo se redondea hacia arriba al siguiente múltiplo de
     * 2 segundos. Un archivo en un segundo par con milisegundos, por ejemplo
     * 17:03:06.419, se usa como 17:03:08; 18:28:18.000 queda igual.
     */
    private static long ajustarHoraAdirMs(long ms) {
        long resto = Math.floorMod(ms, 2000L);
        if (resto != 0L) ms += 2000L - resto;
        return ms;
    }

    /**
     * Procesa un archivo con su nombre, tamaño y hora real de modificación
     * (ADIR), aplicando el redondeo de 2 segundos de VFP7, y usa los valores
     * manuales solo si no están vacíos.
     */
    public static Calculo calcularDesdeArchivo(String nombre, long lastModifiedRaw, long tamano,
                                               String fechaManual, String horaManual,
                                               String tamanoManual, String fuente) {
        String fManual = fechaManual == null ? "" : fechaManual.trim();
        String hManual = horaManual == null ? "" : horaManual.trim();
        String tManual = tamanoManual == null ? "" : tamanoManual.trim();

        long msBase = lastModifiedRaw + DESFASE_MS;
        long msAdir = ajustarHoraAdirMs(msBase);
        long ajusteAdir = msAdir - msBase;
        Date ajustada = new Date(msAdir);
        String fechaBase = fManual.isEmpty() ? formatearFecha(ajustada) : fManual;
        String horaBase = hManual.isEmpty() ? formatearHora(ajustada) : hManual;
        String tamBase = tManual.isEmpty() ? String.valueOf(tamano) : tManual;

        Resultado res = calcularCRC(nombre, fechaBase, horaBase, tamBase);

        Info info = new Info();
        info.fuente = fuente == null ? "" : fuente;
        info.nombre = nombre == null ? "" : nombre;
        info.lastModifiedRaw = lastModifiedRaw;
        info.ajusteAdirMs = ajusteAdir;
        info.fecha = fechaBase;
        info.hora = horaBase;
        info.tamano = tamBase;
        return new Calculo(res, info);
    }

    /** Variante automática para un archivo guardado (sin valores manuales). */
    public static Resultado calcularDesdeArchivo(String nombre, long lastModifiedRaw, long tamano) {
        return calcularDesdeArchivo(nombre, lastModifiedRaw, tamano, "", "", "", "Archivo").resultado;
    }
}
