package com.visiones.apknom;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.util.Locale;

/**
 * Lee nombre, tamaño y última modificación de un archivo elegido o guardado
 * mediante ContentResolver, con respaldos para proveedores que no exponen
 * todas las columnas.
 */
public final class ArchivoInfo {

    public final String nombre;
    public final long tamano;
    public final long lastModifiedRaw;

    public ArchivoInfo(String nombre, long tamano, long lastModifiedRaw) {
        this.nombre = nombre == null ? "" : nombre;
        this.tamano = tamano;
        this.lastModifiedRaw = lastModifiedRaw;
    }

    public static ArchivoInfo desdeUri(Context ctx, Uri uri) {
        return desdeUri(ctx, uri, null, -1);
    }

    public static ArchivoInfo desdeUri(Context ctx, Uri uri, String nombreRespaldo,
                                       long tamanoRespaldo) {
        if (uri == null) {
            return new ArchivoInfo(nombreRespaldo == null ? "" : nombreRespaldo,
                    tamanoRespaldo < 0 ? 0 : tamanoRespaldo, System.currentTimeMillis());
        }
        if ("file".equals(uri.getScheme()) && uri.getPath() != null) {
            File f = new File(uri.getPath());
            if (f.exists()) {
                return new ArchivoInfo(nombreRespaldo == null ? f.getName() : nombreRespaldo,
                        f.length(), f.lastModified());
            }
        }

        ContentResolver cr = ctx.getContentResolver();
        String nombre = null;
        long tamano = -1;
        long lastModified = -1;
        long dateModified = -1;

        Cursor c = null;
        try {
            c = cr.query(uri, null, null, null, null);
            if (c != null && c.moveToFirst()) {
                String[] columnas = c.getColumnNames();
                for (int i = 0; i < columnas.length; i++) {
                    String col = columnas[i] == null ? "" : columnas[i].toLowerCase(Locale.ROOT);
                    int idx = c.getColumnIndex(columnas[i]);
                    if (idx < 0) continue;
                    if (nombre == null && (col.equals("_display_name")
                            || col.equals("display_name"))) {
                        if (!c.isNull(idx)) nombre = c.getString(idx);
                    } else if (tamano < 0 && (col.equals("_size")
                            || col.equals("size"))) {
                        if (!c.isNull(idx)) tamano = c.getLong(idx);
                    } else if (lastModified < 0 && (col.equals("last_modified")
                            || col.equals("lastmodified")
                            || col.equals("last_modified_ms"))) {
                        if (!c.isNull(idx)) lastModified = c.getLong(idx);
                    } else if (dateModified < 0 && (col.equals("date_modified")
                            || col.equals("datemodified")
                            || col.equals("modified"))) {
                        if (!c.isNull(idx)) dateModified = c.getLong(idx);
                    }
                }
            }
        } catch (Exception ignorado) {
            // Algunos proveedores no permiten consultar todas las columnas.
        } finally {
            if (c != null) {
                try { c.close(); } catch (Exception ignorado) { }
            }
        }

        if (lastModified <= 0 && dateModified > 0) lastModified = dateModified;
        // date_modified de MediaStore viene en segundos; el resto en milisegundos.
        if (lastModified > 0 && lastModified < 100000000000L) lastModified *= 1000L;

        if (tamano < 0) {
            ParcelFileDescriptor pfd = null;
            try {
                pfd = cr.openFileDescriptor(uri, "r");
                if (pfd != null) {
                    long stat = pfd.getStatSize();
                    if (stat >= 0) tamano = stat;
                }
            } catch (Exception ignorado) {
                // Sin descriptor: se usa el tamaño de respaldo.
            } finally {
                if (pfd != null) {
                    try { pfd.close(); } catch (Exception ignorado) { }
                }
            }
        }

        if (nombre == null || nombre.isEmpty()) {
            nombre = uri.getLastPathSegment();
            if (nombre != null) {
                int slash = nombre.lastIndexOf('/');
                if (slash >= 0) nombre = nombre.substring(slash + 1);
                int colon = nombre.lastIndexOf(':');
                if (colon >= 0) nombre = nombre.substring(colon + 1);
            }
        }
        if ((nombre == null || nombre.isEmpty()) && nombreRespaldo != null) {
            nombre = nombreRespaldo;
        }
        if (tamano < 0 && tamanoRespaldo >= 0) tamano = tamanoRespaldo;
        if (lastModified <= 0) lastModified = System.currentTimeMillis();

        return new ArchivoInfo(nombre == null ? "" : nombre,
                tamano < 0 ? 0 : tamano, lastModified);
    }

    /** Nombre sin la extensión final, para crear el CRC con la misma base. */
    public static String nombreBase(String nombre) {
        if (nombre == null) return "";
        int punto = nombre.lastIndexOf('.');
        return punto > 0 ? nombre.substring(0, punto) : nombre;
    }
}
