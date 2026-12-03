package com.visiones.apknom;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

import java.util.Calendar;

/** Datos de versión y compilación, tomados del APK para que siempre coincidan. */
public final class AppInfo {

    private AppInfo() { }

    public static String version(Context contexto) {
        try {
            PackageInfo info = contexto.getPackageManager()
                    .getPackageInfo(contexto.getPackageName(), 0);
            return info.versionName == null ? "1.0" : info.versionName;
        } catch (Exception e) {
            return "1.0";
        }
    }

    public static int compilacion(Context contexto) {
        try {
            PackageInfo info = contexto.getPackageManager()
                    .getPackageInfo(contexto.getPackageName(), 0);
            return info.versionCode;
        } catch (Exception e) {
            return 1;
        }
    }

    /** Versión principal (1.0 dentro de 1.0.3) para la línea de texto corta. */
    public static String versionBase(Context contexto) {
        String completa = version(contexto);
        int primera = completa.indexOf('.');
        int segunda = primera < 0 ? -1 : completa.indexOf('.', primera + 1);
        return segunda < 0 ? completa : completa.substring(0, segunda);
    }

    /** Versión sin el sufijo de compilación, por ejemplo 1.0.4 dentro de 1.0.4-b1. */
    public static String versionSinCompilacion(Context contexto) {
        String completa = version(contexto);
        int marca = completa.lastIndexOf("-b");
        return marca > 0 ? completa.substring(0, marca) : completa;
    }

    /** Número de compilación que ve el usuario; si no viene en el nombre, usa el versionCode. */
    public static int etiquetaCompilacion(Context contexto) {
        String completa = version(contexto);
        int marca = completa.lastIndexOf("-b");
        if (marca > 0) {
            try {
                return Integer.parseInt(completa.substring(marca + 2).trim());
            } catch (NumberFormatException ignorado) {
                // Se cae al versionCode del APK.
            }
        }
        return compilacion(contexto);
    }

    /** Versión completa con compilación, por ejemplo v1.0.4-b1. */
    /** Etiqueta corta para barras de título: v1.0.5 b-24. */
    public static String etiquetaTitulo(Context contexto) {
        return "v" + versionSinCompilacion(contexto)
                + " b-" + etiquetaCompilacion(contexto);
    }

    /** VersiÃ³n completa con compilaciÃ³n, por ejemplo v1.0.4-b1. */
    public static String versionCompleta(Context contexto) {
        String completa = version(contexto);
        return completa.contains("-b")
                ? "v" + completa
                : "v" + completa + "-b" + compilacion(contexto);
    }

    /** Línea corta en portada y splash: incluye siempre el número de compilación. */
    public static String linea(Context contexto) {
        return "Versión " + versionSinCompilacion(contexto)
                + " · Compilación " + etiquetaCompilacion(contexto);
    }

    /** Año actual según la fecha del teléfono, sin valores fijos en el código. */
    public static String anioActual() {
        return String.valueOf(Calendar.getInstance().get(Calendar.YEAR));
    }

    /** Cierra la aplicación por completo: ni el back ni un temporizador la reabren. */
    public static void salir(Activity actividad) {
        actividad.finishAffinity();
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override public void run() {
                Process.killProcess(Process.myPid());
                System.exit(0);
            }
        }, 200);
    }
}
