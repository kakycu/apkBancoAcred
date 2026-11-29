package com.visiones.apknom;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageInfo;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;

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

    /** Versión completa con compilación, por ejemplo v1.0.3-b15. */
    public static String versionCompleta(Context contexto) {
        return "v" + version(contexto) + "-b" + compilacion(contexto);
    }

    /** Línea corta que se muestra en la portada, el splash y el modal «Sobre...». */
    public static String linea(Context contexto) {
        return "Versión " + versionBase(contexto) + " · Compilación " + compilacion(contexto);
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
