package com.visiones.apknom;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/** Consulta la última Release del repositorio para avisar de una versión nueva. */
public final class Actualizaciones {

    private static final String API =
            "https://api.github.com/repos/kakycu/apkBancoAcred/releases/latest";

    private Actualizaciones() { }

    /** Datos de la última versión publicada. */
    public static final class Info {
        public final String version;   // 1.0.4
        public final int build;        // 1
        public final String etiqueta;  // v1.0.4-b1
        public final String descarga;  // URL directa del APK
        public final String notas;     // descripción de la release
        public final long size;        // bytes del APK
        public final String fecha;     // fecha publicada, ya formateada

        Info(String version, int build, String etiqueta, String descarga, String notas,
             long size, String fecha) {
            this.version = version;
            this.build = build;
            this.etiqueta = etiqueta;
            this.descarga = descarga;
            this.notas = notas;
            this.size = size;
            this.fecha = fecha;
        }
    }

    public enum Estado { ACTUALIZACION, SIN_ACTUALIZACION, SIN_CONEXION }

    public static final class Resultado {
        public final Estado estado;
        public final Info info; // última versión consultada; null si no hubo datos

        Resultado(Estado estado, Info info) {
            this.estado = estado;
            this.info = info;
        }
    }

    public interface Listener {
        void alTerminar(Resultado resultado);
    }

    /** Consulta en segundo plano y responde en el hilo principal. */
    public static void buscar(final Context contexto, final Listener listener) {
        final Handler principal = new Handler(Looper.getMainLooper());
        new Thread(new Runnable() {
            @Override public void run() {
                final Resultado resultado = evaluar(contexto);
                principal.post(new Runnable() {
                    @Override public void run() { listener.alTerminar(resultado); }
                });
            }
        }, "consulta-actualizacion").start();
    }

    private static Resultado evaluar(Context contexto) {
        Consulta consulta = consultar();
        if (!consulta.conexion) return new Resultado(Estado.SIN_CONEXION, null);
        if (consulta.info != null && esMasNueva(consulta.info, contexto)) {
            return new Resultado(Estado.ACTUALIZACION, consulta.info);
        }
        return new Resultado(Estado.SIN_ACTUALIZACION, consulta.info);
    }

    /**
     * Indica si la release consultada es igual o más nueva que la instalada.
     * Sirve para no lanzar el instalador con un APK que Android rechazaría
     * por ser una versión anterior.
     */
    public static boolean esIgualOMasNueva(Info info, Context contexto) {
        if (info == null) return true;
        int cambio = compararVersiones(info.version, AppInfo.versionSinCompilacion(contexto));
        if (cambio != 0) return cambio > 0;
        if (info.build > 0) return info.build >= AppInfo.etiquetaCompilacion(contexto);
        return true; // misma versión sin número de compilación
    }

    private static boolean esMasNueva(Info info, Context contexto) {
        // Primero manda el número de versión (1.0.4 sobre 1.0.3); si es el mismo,
        // se compara el número de compilación (b2 sobre b1).
        int cambio = compararVersiones(info.version, AppInfo.versionSinCompilacion(contexto));
        if (cambio != 0) return cambio > 0;
        if (info.build > 0) return info.build > AppInfo.etiquetaCompilacion(contexto);
        return false;
    }

    private static final class Consulta {
        final Info info;
        final boolean conexion;

        Consulta(Info info, boolean conexion) {
            this.info = info;
            this.conexion = conexion;
        }
    }

    private static Consulta consultar() {
        HttpURLConnection conexion = null;
        try {
            conexion = (HttpURLConnection) new URL(API).openConnection();
            conexion.setRequestMethod("GET");
            conexion.setConnectTimeout(4000);
            conexion.setReadTimeout(5000);
            conexion.setRequestProperty("User-Agent", "BancoAcred");
            conexion.setRequestProperty("Accept", "application/vnd.github+json");
            int codigo = conexion.getResponseCode();
            if (codigo != HttpURLConnection.HTTP_OK) {
                // Hubo respuesta del servidor: hay conexión, pero sin release utilizable.
                return new Consulta(null, true);
            }

            InputStream entrada = conexion.getInputStream();
            BufferedReader lector = new BufferedReader(new InputStreamReader(entrada, "UTF-8"));
            StringBuilder texto = new StringBuilder();
            String linea;
            while ((linea = lector.readLine()) != null) texto.append(linea).append('\n');
            lector.close();

            JSONObject json = new JSONObject(texto.toString());
            String etiqueta = json.optString("tag_name", "");
            String notas = json.optString("body", "");
            String descarga = json.optString("html_url", "");
            String publicado = json.optString("published_at", "");
            String fecha = formatearFecha(publicado);
            long tamano = 0;

            JSONArray activos = json.optJSONArray("assets");
            if (activos != null) {
                for (int i = 0; i < activos.length(); i++) {
                    JSONObject activo = activos.optJSONObject(i);
                    if (activo == null) continue;
                    String nombre = activo.optString("name", "");
                    if (nombre.toLowerCase().endsWith(".apk")) {
                        descarga = activo.optString("browser_download_url", descarga);
                        tamano = activo.optLong("size", tamano);
                        if (nombre.equalsIgnoreCase("Visiones-BancoAcred.apk")) break;
                    }
                }
            }

            String version = etiqueta;
            if (version.startsWith("v") || version.startsWith("V")) version = version.substring(1);
            int build = 0;
            int marca = version.lastIndexOf("-b");
            if (marca > 0) {
                try {
                    build = Integer.parseInt(version.substring(marca + 2).trim());
                } catch (NumberFormatException ignorada) {
                    build = 0;
                }
                version = version.substring(0, marca);
            }
            return new Consulta(new Info(version, build, etiqueta, descarga, notas,
                    tamano, fecha), true);
        } catch (Exception e) {
            return new Consulta(null, false);
        } finally {
            if (conexion != null) conexion.disconnect();
        }
    }

    private static String formatearFecha(String iso) {
        if (iso == null || iso.length() < 10) return "—";
        String[] partes = iso.substring(0, 10).split("-");
        if (partes.length != 3) return "—";
        String[] meses = {"ene", "feb", "mar", "abr", "may", "jun",
                "jul", "ago", "sep", "oct", "nov", "dic"};
        try {
            int mes = Integer.parseInt(partes[1]) - 1;
            if (mes < 0 || mes > 11) return "—";
            return partes[2] + " " + meses[mes] + " " + partes[0];
        } catch (NumberFormatException e) {
            return "—";
        }
    }

    private static int compararVersiones(String a, String b) {
        String[] pa = a.split("[^0-9]+");
        String[] pb = b.split("[^0-9]+");
        int n = Math.max(pa.length, pb.length);
        for (int i = 0; i < n; i++) {
            int va = i < pa.length && pa[i].length() > 0 ? Integer.parseInt(pa[i]) : 0;
            int vb = i < pb.length && pb[i].length() > 0 ? Integer.parseInt(pb[i]) : 0;
            if (va != vb) return va - vb;
        }
        return 0;
    }
}
