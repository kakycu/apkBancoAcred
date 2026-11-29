package com.visiones.apknom;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.graphics.pdf.PdfDocument;

import com.visiones.apknom.DbHelper.Acreditacion;
import com.visiones.apknom.DbHelper.Trabajador;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * Genera los archivos de exportación con el mismo formato que el exportador PHP
 * exportar_bandec.php (DBF dBase III, XML y CSV), una copia SQLite (.db3) de la
 * base de datos y el informe PDF para imprimir.
 */
public final class Exporters {

    public static final int FMT_DBF_V1 = 0; // NID(C11), CUENTA(C16), IMPORTE(N18,2)
    public static final int FMT_DBF_V2 = 1; // NUM_IDEPER(C15), CTA_MNAC(C16), IMPORTE_N(N16,2), CTA_MLC(C16), IMPORTE_D(N16,2)
    public static final int FMT_XML = 2;
    public static final int FMT_CSV = 3;
    public static final int FMT_DB3 = 4; // Copia completa de la base de datos SQLite

    private Exporters() {
    }

    public static String nombreFormato(int fmt) {
        switch (fmt) {
            case FMT_DBF_V1: return "DBF v1 (3 columnas)";
            case FMT_DBF_V2: return "DBF v2 (5 columnas)";
            case FMT_XML: return "XML (eXtensible Markup Language)";
            case FMT_CSV: return "CSV (Datos separados por coma)";
            case FMT_DB3: return "Base de datos SQLite (.db3)";
            default: return "Desconocido";
        }
    }

    public static String extension(int fmt) {
        switch (fmt) {
            case FMT_XML: return "xml";
            case FMT_CSV: return "csv";
            case FMT_DB3: return "db3";
            default: return "dbf";
        }
    }

    private static String nulo(String s) {
        return s == null ? "" : s;
    }

    public static String importe2(String valor) {
        try {
            BigDecimal bd = new BigDecimal(nulo(valor).trim().length() == 0 ? "0" : nulo(valor).trim());
            return bd.setScale(2, RoundingMode.HALF_UP).toPlainString();
        } catch (NumberFormatException e) {
            return "0.00";
        }
    }

    public static BigDecimal total(List<Acreditacion> rows) {
        BigDecimal t = BigDecimal.ZERO;
        for (Acreditacion a : rows) {
            t = t.add(new BigDecimal(importe2(a.importe)));
        }
        return t.setScale(2, RoundingMode.HALF_UP);
    }

    // ------------------------------------------------------------------
    // DBF
    // ------------------------------------------------------------------

    public static byte[] generarDbf(List<Acreditacion> rows, boolean version5) throws IOException {
        String[][] campos;
        if (version5) {
            campos = new String[][]{
                    {"NUM_IDEPER", "C", "15", "0"},
                    {"CTA_MNAC", "C", "16", "0"},
                    {"IMPORTE_N", "N", "16", "2"},
                    {"CTA_MLC", "C", "16", "0"},
                    {"IMPORTE_D", "N", "16", "2"}
            };
        } else {
            campos = new String[][]{
                    {"NID", "C", "11", "0"},
                    {"CUENTA", "C", "16", "0"},
                    {"IMPORTE", "N", "18", "2"}
            };
        }

        int recordLen = 1;
        for (String[] f : campos) recordLen += Integer.parseInt(f[2]);
        int headerLen = 32 + (campos.length * 32) + 1;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Calendar now = Calendar.getInstance();

        // Cabecera dBase III (32 bytes), idéntica a la del PHP.
        out.write(0x03);
        out.write(now.get(Calendar.YEAR) - 1900);
        out.write(now.get(Calendar.MONTH) + 1);
        out.write(now.get(Calendar.DAY_OF_MONTH));
        writeLE32(out, rows.size());
        writeLE16(out, headerLen);
        writeLE16(out, recordLen);
        for (int i = 0; i < 17; i++) out.write(0x00);
        out.write(0x03);           // marca de página de códigos, como en el PHP
        out.write(0x00);
        out.write(0x00);

        // Descriptores de campo (32 bytes cada uno).
        for (String[] f : campos) {
            byte[] nombre = f[0].getBytes("US-ASCII");
            byte[] nombre11 = new byte[11];
            System.arraycopy(nombre, 0, nombre11, 0, Math.min(nombre.length, 11));
            out.write(nombre11);
            out.write(f[1].charAt(0));
            writeLE32(out, 0);     // dirección de datos del campo
            out.write(Integer.parseInt(f[2]));
            out.write(Integer.parseInt(f[3]));
            for (int i = 0; i < 14; i++) out.write(0x00);
        }
        out.write(0x0D);           // fin de cabecera

        Charset cp1252 = Charset.forName("Windows-1252");
        for (Acreditacion a : rows) {
            out.write(0x20);       // registro activo (no borrado)
            String ci = nulo(a.ci);
            String cuenta = nulo(a.cuenta);
            String importe = importe2(a.importe);
            if (!version5) {
                escribirCaracter(out, ci, 11, cp1252);
                escribirCaracter(out, cuenta, 16, cp1252);
                escribirNumero(out, importe, 18);
            } else {
                escribirCaracter(out, ci, 15, cp1252);
                escribirCaracter(out, cuenta, 16, cp1252);
                escribirNumero(out, importe, 16);
                escribirCaracter(out, "", 16, cp1252);  // CTA_MLC vacío
                escribirNumero(out, "", 16);            // IMPORTE_D vacío
            }
        }
        out.write(0x1A);           // fin de archivo
        return out.toByteArray();
    }

    private static void writeLE16(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >> 8) & 0xFF);
    }

    private static void writeLE32(ByteArrayOutputStream out, int v) {
        out.write(v & 0xFF);
        out.write((v >> 8) & 0xFF);
        out.write((v >> 16) & 0xFF);
        out.write((v >> 24) & 0xFF);
    }

    private static void escribirCaracter(ByteArrayOutputStream out, String valor, int longitud, Charset cs) {
        byte[] b = valor.getBytes(cs);
        if (b.length > longitud) b = Arrays.copyOf(b, longitud);
        out.write(b, 0, b.length);
        for (int i = b.length; i < longitud; i++) out.write(' ');
    }

    private static void escribirNumero(ByteArrayOutputStream out, String valor, int longitud) {
        String s = valor == null ? "" : valor;
        if (s.length() > longitud) s = s.substring(s.length() - longitud);
        for (int i = s.length(); i < longitud; i++) out.write(' ');
        byte[] b = s.getBytes(Charset.forName("US-ASCII"));
        out.write(b, 0, b.length);
    }

    // ------------------------------------------------------------------
    // XML y CSV (mismo formato que el PHP)
    // ------------------------------------------------------------------

    public static byte[] generarXml(List<Acreditacion> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("<acreditacion>\n");
        for (Acreditacion a : rows) {
            sb.append("  <registro  Nid=\"").append(xmlEscape(nulo(a.ci)))
                    .append("\" Cuenta=\"").append(xmlEscape(nulo(a.cuenta)))
                    .append("\" Importe=\"").append(importe2(a.importe))
                    .append("\" />\n");
        }
        sb.append("</acreditacion>");
        return sb.toString().getBytes(Charset.forName("UTF-8"));
    }

    private static String xmlEscape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&apos;");
    }

    /** CSV con coma como carácter separador, tal como exige el formato de exportación. */
    public static byte[] generarCsv(List<Acreditacion> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("NID,CUENTA,IMPORTE\n");
        for (Acreditacion a : rows) {
            sb.append(nulo(a.ci)).append(',')
                    .append(nulo(a.cuenta)).append(',')
                    .append(importe2(a.importe)).append('\n');
        }
        return sb.toString().getBytes(Charset.forName("UTF-8"));
    }

    /** CSV de trabajadores con el formato de ejemplo_trabajadores.csv. */
    public static byte[] generarCsvTrabajadores(List<Trabajador> rows) {
        StringBuilder sb = new StringBuilder();
        sb.append("Nombre,1er Apellido,2do Apellido,No CI,Cuenta\n");
        for (Trabajador t : rows) {
            sb.append(csvCampo(t.nombre)).append(',')
                    .append(csvCampo(t.apellido1)).append(',')
                    .append(csvCampo(t.apellido2)).append(',')
                    .append(csvCampo(t.ci)).append(',')
                    .append(csvCampo(t.cuenta)).append('\n');
        }
        return sb.toString().getBytes(Charset.forName("UTF-8"));
    }

    private static String csvCampo(String s) {
        String valor = nulo(s);
        if (valor.indexOf(',') < 0 && valor.indexOf('"') < 0
                && valor.indexOf('\n') < 0 && valor.indexOf('\r') < 0) {
            return valor;
        }
        return '"' + valor.replace("\"", "\"\"") + '"';
    }

    // ------------------------------------------------------------------
    // PDF / impresión
    // ------------------------------------------------------------------

    public static byte[] generarPdf(Context ctx, String titulo, List<Acreditacion> rows)
            throws IOException {
        PdfDocument doc = new PdfDocument();
        int ancho = 1240;
        int alto = 1754;
        int margen = 70;

        Paint tituloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tituloPaint.setTextSize(34);
        tituloPaint.setFakeBoldText(true);
        tituloPaint.setColor(Color.rgb(25, 55, 85));

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setTextSize(21);
        subPaint.setColor(Color.rgb(80, 80, 80));

        Paint cabeceraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cabeceraPaint.setTextSize(22);
        cabeceraPaint.setFakeBoldText(true);
        cabeceraPaint.setColor(Color.WHITE);

        Paint cuerpoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cuerpoPaint.setTextSize(21);
        cuerpoPaint.setColor(Color.rgb(30, 30, 30));

        Paint piePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        piePaint.setTextSize(18);
        piePaint.setColor(Color.rgb(110, 110, 110));

        Rect barra = new Rect(margen, 0, ancho - margen, 0);

        int numPagina = 1;
        PdfDocument.Page pagina = doc.startPage(new PdfDocument.PageInfo.Builder(ancho, alto, numPagina).create());
        Canvas c = pagina.getCanvas();
        c.drawColor(Color.WHITE);

        // Cabecera: icono de la aplicación arriba a la izquierda y datos a su derecha.
        int tamanoIcono = 96;
        Bitmap icono = iconoAplicacion(ctx, tamanoIcono);
        int textoX = margen;
        if (icono != null) {
            c.drawBitmap(icono, margen, margen, null);
            textoX = margen + tamanoIcono + 26;
        }
        int y = margen + 24;
        c.drawText(titulo, textoX, y, tituloPaint);
        y += 36;
        c.drawText("GENERADO: " + fechaLarga(), textoX, y, subPaint);
        y += 30;
        c.drawText("REGISTROS: " + rows.size(), textoX, y, subPaint);
        y += 30;
        c.drawText("TOTAL A ACREDITAR: " + total(rows).toPlainString(), textoX, y, subPaint);

        // La tabla empieza siempre por debajo del icono, aunque el texto sea corto.
        y = Math.max(y + 44, margen + tamanoIcono + 28);

        dibujarCabeceraTabla(c, barra, y, margen, ancho, cabeceraPaint);
        y += 46;

        for (int i = 0; i < rows.size(); i++) {
            // Se reserva espacio al final de cada página para el total general.
            if (y > alto - margen - 120) {
                c.drawText("Página " + numPagina, ancho - margen - 100, alto - margen + 10, piePaint);
                doc.finishPage(pagina);
                numPagina++;
                pagina = doc.startPage(new PdfDocument.PageInfo.Builder(ancho, alto, numPagina).create());
                c = pagina.getCanvas();
                c.drawColor(Color.WHITE);
                y = margen;
                dibujarCabeceraTabla(c, barra, y, margen, ancho, cabeceraPaint);
                y += 46;
            }
            Acreditacion a = rows.get(i);
            c.drawText(String.valueOf(i + 1), margen, y, cuerpoPaint);
            c.drawText(nulo(a.ci), margen + 90, y, cuerpoPaint);
            c.drawText(nulo(a.cuenta), margen + 330, y, cuerpoPaint);
            String imp = importe2(a.importe);
            Paint derecha = new Paint(cuerpoPaint);
            derecha.setTextAlign(Paint.Align.RIGHT);
            c.drawText(imp, ancho - margen, y, derecha);
            y += 38;
        }

        // Total general al final de la tabla, con línea divisoria y en negrita.
        Paint linea = new Paint(Paint.ANTI_ALIAS_FLAG);
        linea.setColor(Color.rgb(25, 55, 85));
        linea.setStrokeWidth(2f);
        c.drawLine(margen, y - 20, ancho - margen, y - 20, linea);
        y += 22;
        Paint totalPaint = new Paint(cuerpoPaint);
        totalPaint.setTextSize(24);
        totalPaint.setFakeBoldText(true);
        totalPaint.setColor(Color.rgb(25, 55, 85));
        Paint totalDerecha = new Paint(totalPaint);
        totalDerecha.setTextAlign(Paint.Align.RIGHT);
        c.drawText("TOTAL GENERAL A ACREDITAR:", margen, y, totalPaint);
        c.drawText(total(rows).toPlainString(), ancho - margen, y, totalDerecha);

        c.drawText("Página " + numPagina, ancho - margen - 100, alto - margen + 10, piePaint);
        doc.finishPage(pagina);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.writeTo(out);
        doc.close();
        return out.toByteArray();
    }

    /** Ficha en PDF con todos los trabajadores: nombre, apellidos, carné y cuenta. */
    public static byte[] generarFichaTrabajadoresPdf(Context ctx, List<Trabajador> rows)
            throws IOException {
        PdfDocument doc = new PdfDocument();
        int ancho = 1240;
        int alto = 1754;
        int margen = 70;

        Paint tituloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tituloPaint.setTextSize(34);
        tituloPaint.setFakeBoldText(true);
        tituloPaint.setColor(Color.rgb(25, 55, 85));

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setTextSize(21);
        subPaint.setColor(Color.rgb(80, 80, 80));

        Paint cabeceraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cabeceraPaint.setTextSize(22);
        cabeceraPaint.setFakeBoldText(true);
        cabeceraPaint.setColor(Color.WHITE);

        Paint cuerpoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cuerpoPaint.setTextSize(21);
        cuerpoPaint.setColor(Color.rgb(30, 30, 30));

        Paint piePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        piePaint.setTextSize(18);
        piePaint.setColor(Color.rgb(110, 110, 110));

        int numPagina = 1;
        PdfDocument.Page pagina = doc.startPage(
                new PdfDocument.PageInfo.Builder(ancho, alto, numPagina).create());
        Canvas c = pagina.getCanvas();
        c.drawColor(Color.WHITE);

        int tamanoIcono = 96;
        Bitmap icono = iconoAplicacion(ctx, tamanoIcono);
        int textoX = margen;
        if (icono != null) {
            c.drawBitmap(icono, margen, margen, null);
            textoX = margen + tamanoIcono + 26;
        }
        int y = margen + 24;
        c.drawText("Ficha de Datos de los Trabajadores", textoX, y, tituloPaint);
        y += 36;
        c.drawText("GENERADO: " + fechaLarga(), textoX, y, subPaint);
        y += 30;
        c.drawText("TRABAJADORES: " + rows.size(), textoX, y, subPaint);

        y = Math.max(y + 44, margen + tamanoIcono + 28);
        dibujarCabeceraTrabajadores(c, margen, ancho, y, cabeceraPaint);
        y += 46;

        for (int i = 0; i < rows.size(); i++) {
            if (y > alto - margen - 90) {
                c.drawText("Página " + numPagina, ancho - margen - 100,
                        alto - margen + 10, piePaint);
                doc.finishPage(pagina);
                numPagina++;
                pagina = doc.startPage(
                        new PdfDocument.PageInfo.Builder(ancho, alto, numPagina).create());
                c = pagina.getCanvas();
                c.drawColor(Color.WHITE);
                y = margen;
                dibujarCabeceraTrabajadores(c, margen, ancho, y, cabeceraPaint);
                y += 46;
            }
            Trabajador t = rows.get(i);
            c.drawText(String.valueOf(i + 1), margen, y, cuerpoPaint);
            c.drawText(recortarTexto(t.nombreCompleto(), 430, cuerpoPaint),
                    margen + 70, y, cuerpoPaint);
            c.drawText(nulo(t.ci), margen + 620, y, cuerpoPaint);
            c.drawText(nulo(t.cuenta), margen + 800, y, cuerpoPaint);
            y += 38;
        }

        c.drawText("Página " + numPagina, ancho - margen - 100,
                alto - margen + 10, piePaint);
        doc.finishPage(pagina);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.writeTo(out);
        doc.close();
        return out.toByteArray();
    }

    private static void dibujarCabeceraTrabajadores(Canvas c, int margen, int ancho,
                                                     int y, Paint p) {
        Paint fondo = new Paint();
        fondo.setColor(Color.rgb(25, 55, 85));
        c.drawRect(new Rect(margen, y - 26, ancho - margen, y + 12), fondo);
        c.drawText("No.", margen + 6, y + 4, p);
        c.drawText("NOMBRE Y APELLIDOS", margen + 70, y + 4, p);
        c.drawText("NID (CI)", margen + 620, y + 4, p);
        c.drawText("CUENTA", margen + 800, y + 4, p);
    }

    private static String recortarTexto(String texto, int ancho, Paint p) {
        String s = nulo(texto);
        if (p.measureText(s) <= ancho) return s;
        int disponible = (int) (ancho - p.measureText("..."));
        if (disponible <= 0) return "...";
        int caracteres = p.breakText(s, true, disponible, null);
        return s.substring(0, Math.max(0, caracteres)) + "...";
    }

    /** Logo normal de la app (no el icono circular de lanzamiento) para el PDF. */
    private static Bitmap iconoAplicacion(Context ctx, int tamano) {
        try {
            int idLogo = ctx.getResources().getIdentifier(
                    "app_icon", "drawable", ctx.getPackageName());
            if (idLogo == 0) return null;
            Drawable dibujo = ctx.getResources().getDrawable(idLogo).mutate();
            Bitmap bitmap = Bitmap.createBitmap(tamano, tamano, Bitmap.Config.ARGB_8888);
            Canvas lienzo = new Canvas(bitmap);
            dibujo.setBounds(0, 0, tamano, tamano);
            dibujo.draw(lienzo);
            return bitmap;
        } catch (Exception e) {
            return null;
        }
    }

    /** Fecha y hora completas en español, con formato de 12 horas. */
    private static String fechaLarga() {
        Locale es = new Locale("es", "ES");
        Date ahora = new Date();
        String texto = new SimpleDateFormat(
                "EEEE, d 'de' MMMM 'de' yyyy, hh:mm:ss", es).format(ahora);
        Calendar calendario = Calendar.getInstance();
        texto += calendario.get(Calendar.AM_PM) == Calendar.AM ? " a.m." : " p.m.";
        return texto;
    }

    private static void dibujarCabeceraTabla(Canvas c, Rect barra, int y, int margen, int ancho, Paint p) {
        barra.set(margen, y - 26, ancho - margen, y + 12);
        Paint fondo = new Paint();
        fondo.setColor(Color.rgb(25, 55, 85));
        c.drawRect(barra, fondo);
        c.drawText("No.", margen + 6, y + 4, p);
        c.drawText("NID (CI)", margen + 90, y + 4, p);
        c.drawText("CUENTA", margen + 330, y + 4, p);
        Paint derecha = new Paint(p);
        derecha.setTextAlign(Paint.Align.RIGHT);
        c.drawText("IMPORTE", ancho - margen - 4, y + 4, derecha);
    }

    // ------------------------------------------------------------------
    // Copia de la base de datos SQLite
    // ------------------------------------------------------------------

    /** Devuelve la base de datos completa como un archivo .db3 (copia coherente). */
    public static byte[] generarDb3(Context ctx) throws IOException {
        SQLiteDatabase lectura = new DbHelper(ctx).getReadableDatabase();
        try {
            // Si la base está en modo WAL, vuelca los cambios pendientes al archivo principal.
            Cursor chequeo = lectura.rawQuery("PRAGMA wal_checkpoint(FULL)", null);
            if (chequeo != null) {
                try {
                    if (chequeo.moveToFirst()) { /* checkpoint ejecutado */ }
                } finally {
                    chequeo.close();
                }
            }
            File archivo = ctx.getDatabasePath(DbHelper.DB_NAME);
            FileInputStream entrada = new FileInputStream(archivo);
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            try {
                byte[] buffer = new byte[8192];
                int leidos;
                while ((leidos = entrada.read(buffer)) != -1) salida.write(buffer, 0, leidos);
            } finally {
                entrada.close();
            }
            return salida.toByteArray();
        } finally {
            lectura.close();
        }
    }

    // ------------------------------------------------------------------
    // ZIP y archivos
    // ------------------------------------------------------------------

    public static byte[] composeZip(Map<String, byte[]> archivos) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ZipOutputStream zip = new ZipOutputStream(out);
        for (Map.Entry<String, byte[]> e : archivos.entrySet()) {
            ZipEntry entry = new ZipEntry(e.getKey());
            entry.setTime(System.currentTimeMillis());
            zip.putNextEntry(entry);
            zip.write(e.getValue());
            zip.closeEntry();
        }
        zip.close();
        return out.toByteArray();
    }

    public static File guardar(Context ctx, String nombre, byte[] datos) throws IOException {
        File dir = new File(ctx.getFilesDir(), "exports");
        if (!dir.exists() && !dir.mkdirs()) {
            throw new IOException("No se pudo crear la carpeta de exportación");
        }
        File archivo = new File(dir, nombreSeguro(nombre));
        FileOutputStream fos = new FileOutputStream(archivo);
        try {
            fos.write(datos);
        } finally {
            fos.close();
        }
        return archivo;
    }

    public static String nombreSeguro(String nombre) {
        return nulo(nombre).replaceAll("[^A-Za-z0-9._()-]", "_");
    }

    public static List<File> listarArchivos(Context ctx) {
        File dir = new File(ctx.getFilesDir(), "exports");
        List<File> lista = new ArrayList<>();
        File[] files = dir.listFiles();
        if (files != null) {
            lista.addAll(Arrays.asList(files));
            java.util.Collections.sort(lista, new Comparator<File>() {
                @Override
                public int compare(File a, File b) {
                    return Long.valueOf(b.lastModified()).compareTo(a.lastModified());
                }
            });
        }
        return lista;
    }

    /** Genera los 4 formatos + el informe PDF + la base SQLite y los empaqueta en un ZIP. */
    public static byte[] paqueteCompleto(Context ctx, List<Acreditacion> rows) throws IOException {
        Map<String, byte[]> archivos = new LinkedHashMap<>();
        archivos.put("nomina_dbf_v1-3col.dbf", generarDbf(rows, false));
        archivos.put("nomina_dbf_v2-5col.dbf", generarDbf(rows, true));
        archivos.put("nomina_acreditacion.xml", generarXml(rows));
        archivos.put("nomina_acreditacion.csv", generarCsv(rows));
        archivos.put("nomina_listado.pdf",
                generarPdf(ctx, "LISTADO DE ACREDITACIÓN BANCARIA", rows));
        archivos.put("nomina.db3", generarDb3(ctx));
        return composeZip(archivos);
    }
}
