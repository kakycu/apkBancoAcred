package com.visiones.apknom;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;

import java.io.File;
import java.io.FileNotFoundException;

/** Proveedor mínimo para compartir los archivos generados dentro de la app. */
public class AppFileProvider extends ContentProvider {

    public static final String AUTHORITY = "com.visiones.apknom.fileprovider";

    public static Uri uriPara(File archivo) {
        return Uri.parse("content://" + AUTHORITY + "/" + Uri.encode(archivo.getName()));
    }

    @Override
    public boolean onCreate() {
        return true;
    }

    @Override
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        File raiz = new File(getContext().getFilesDir(), "exports");
        String nombre = uri.getLastPathSegment();
        if (nombre == null || nombre.length() == 0) throw new FileNotFoundException("Nombre vacío");
        File archivo = new File(raiz, nombre);
        try {
            String r = raiz.getCanonicalPath() + File.separator;
            String f = archivo.getCanonicalPath();
            if (!f.startsWith(r)) throw new FileNotFoundException("Ruta no permitida");
        } catch (Exception e) {
            throw new FileNotFoundException("Ruta no permitida");
        }
        if (!archivo.exists()) throw new FileNotFoundException(archivo.getAbsolutePath());
        int flags = ParcelFileDescriptor.MODE_READ_ONLY;
        if (mode != null && mode.contains("w")) flags = ParcelFileDescriptor.MODE_READ_WRITE;
        return ParcelFileDescriptor.open(archivo, flags);
    }

    @Override
    public String getType(Uri uri) {
        String n = uri.getLastPathSegment() == null ? "" : uri.getLastPathSegment().toLowerCase();
        if (n.endsWith(".zip")) return "application/zip";
        if (n.endsWith(".pdf")) return "application/pdf";
        if (n.endsWith(".xml")) return "application/xml";
        if (n.endsWith(".csv")) return "text/csv";
        if (n.endsWith(".dbf")) return "application/octet-stream";
        return "application/octet-stream";
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        throw new UnsupportedOperationException("Solo lectura");
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Solo lectura");
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        throw new UnsupportedOperationException("Solo lectura");
    }
}
