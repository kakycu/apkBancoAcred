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
 * exportar_bandec.php (DBF dBase III, XML, CSV y XLSX), una copia SQLite (.db3)
 * de la base de datos y el informe PDF para imprimir. El XLSX se construye como
 * OOXML mínimo con java.util.zip, sin librerías externas.
 */
public final class Exporters {

    public static final int FMT_DBF_V1 = 0; // NID(C11), CUENTA(C16), IMPORTE(N18,2)
    public static final int FMT_DBF_V2 = 1; // NUM_IDEPER(C15), CTA_MNAC(C16), IMPORTE_N(N16,2), CTA_MLC(C16), IMPORTE_D(N16,2)
    public static final int FMT_XML = 2;
    public static final int FMT_CSV = 3;
    public static final int FMT_DB3 = 4; // Copia completa de la base de datos SQLite
    public static final int FMT_XLSX = 5; // Microsoft Excel (OOXML, sin librerías)

    private Exporters() {
    }

    public static String nombreFormato(int fmt) {
        switch (fmt) {
            case FMT_DBF_V1: return "DBF v1 (3 columnas)";
            case FMT_DBF_V2: return "DBF v2 (5 columnas)";
            case FMT_XML: return "XML (eXtensible Markup Language)";
            case FMT_CSV: return "CSV (Datos separados por coma)";
            case FMT_DB3: return "Base de datos SQLite (.db3)";
            case FMT_XLSX: return "XLSX (Microsoft Excel)";
            default: return "Desconocido";
        }
    }

    public static String extension(int fmt) {
        switch (fmt) {
            case FMT_XML: return "xml";
            case FMT_CSV: return "csv";
            case FMT_DB3: return "db3";
            case FMT_XLSX: return "xlsx";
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
    // XLSX (Microsoft Excel) — OOXML mínimo generado sin librerías
    // ------------------------------------------------------------------

    /** Devuelve un libro XLSX válido con una hoja «Acreditaciones» y las 3 columnas del CSV. */
    public static byte[] generarXlsx(List<Acreditacion> rows) throws IOException {
        Map<String, byte[]> partes = new LinkedHashMap<String, byte[]>();
        partes.put("[Content_Types].xml", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>"));

        partes.put("_rels/.rels", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>"));

        partes.put("xl/workbook.xml", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
                + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"Acreditaciones\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                + "</workbook>"));

        partes.put("xl/_rels/workbook.xml.rels", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>"));

        partes.put("xl/styles.xml", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\">"
                + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "</fonts>"
                + "<fills count=\"2\">"
                + "<fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                + "</fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"3\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"
                + "<xf numFmtId=\"2\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
                + "</cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "</styleSheet>"));

        StringBuilder hoja = new StringBuilder();
        hoja.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
                .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
                .append("<dimension ref=\"A1:C").append(rows.size() + 1).append("\"/>")
                .append("<sheetViews><sheetView workbookViewId=\"0\"/></sheetViews>")
                .append("<sheetFormatPr defaultRowHeight=\"15\"/>")
                .append("<cols><col min=\"1\" max=\"1\" width=\"16\" customWidth=\"1\"/>")
                .append("<col min=\"2\" max=\"2\" width=\"20\" customWidth=\"1\"/>")
                .append("<col min=\"3\" max=\"3\" width=\"14\" customWidth=\"1\"/></cols>")
                .append("<sheetData>")
                .append("<row r=\"1\">")
                .append(celdaTexto("A1", "NID", 1))
                .append(celdaTexto("B1", "CUENTA", 1))
                .append(celdaTexto("C1", "IMPORTE", 1))
                .append("</row>");
        for (int i = 0; i < rows.size(); i++) {
            Acreditacion a = rows.get(i);
            int fila = i + 2;
            hoja.append("<row r=\"").append(fila).append("\">")
                    .append(celdaTexto("A" + fila, a.ci, 0))
                    .append(celdaTexto("B" + fila, a.cuenta, 0))
                    .append(celdaNumero("C" + fila, importe2(a.importe)))
                    .append("</row>");
        }
        hoja.append("</sheetData></worksheet>");
        partes.put("xl/worksheets/sheet1.xml", bytesXml(hoja.toString()));

        return composeZip(partes);
    }

    private static byte[] bytesXml(String xml) {
        return xml.getBytes(Charset.forName("UTF-8"));
    }

    private static String celdaTexto(String referencia, String valor, int estilo) {
        String s = "<c r=\"" + referencia + "\"";
        if (estilo > 0) s += " s=\"" + estilo + "\"";
        return s + " t=\"inlineStr\"><is><t>" + xmlEscape(nulo(valor)) + "</t></is></c>";
    }

    private static String celdaNumero(String referencia, String valor) {
        return "<c r=\"" + referencia + "\" s=\"2\"><v>" + importe2(valor) + "</v></c>";
    }

    private static String columnaXlsx(int indice) {
        return String.valueOf((char) ('A' + indice));
    }

    /** Devuelve un libro XLSX con la ficha de trabajadores: las 5 columnas del CSV. */
    public static byte[] generarXlsxTrabajadores(List<Trabajador> rows) throws IOException {
        Map<String, byte[]> partes = new LinkedHashMap<String, byte[]>();
        partes.put("[Content_Types].xml", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">"
                + "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>"
                + "<Default Extension=\"xml\" ContentType=\"application/xml\"/>"
                + "<Override PartName=\"/xl/workbook.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml\"/>"
                + "<Override PartName=\"/xl/worksheets/sheet1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml\"/>"
                + "<Override PartName=\"/xl/styles.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.spreadsheetml.styles+xml\"/>"
                + "</Types>"));
        partes.put("_rels/.rels", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/officeDocument\" Target=\"xl/workbook.xml\"/>"
                + "</Relationships>"));
        partes.put("xl/workbook.xml", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<workbook xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\""
                + " xmlns:r=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships\">"
                + "<sheets><sheet name=\"Trabajadores\" sheetId=\"1\" r:id=\"rId1\"/></sheets>"
                + "</workbook>"));
        partes.put("xl/_rels/workbook.xml.rels", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<Relationships xmlns=\"http://schemas.openxmlformats.org/package/2006/relationships\">"
                + "<Relationship Id=\"rId1\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/worksheet\" Target=\"worksheets/sheet1.xml\"/>"
                + "<Relationship Id=\"rId2\" Type=\"http://schemas.openxmlformats.org/officeDocument/2006/relationships/styles\" Target=\"styles.xml\"/>"
                + "</Relationships>"));
        partes.put("xl/styles.xml", bytesXml(
                "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
                + "<styleSheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">"
                + "<fonts count=\"2\">"
                + "<font><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "<font><b/><sz val=\"11\"/><name val=\"Calibri\"/></font>"
                + "</fonts>"
                + "<fills count=\"2\">"
                + "<fill><patternFill patternType=\"none\"/></fill>"
                + "<fill><patternFill patternType=\"gray125\"/></fill>"
                + "</fills>"
                + "<borders count=\"1\"><border><left/><right/><top/><bottom/><diagonal/></border></borders>"
                + "<cellStyleXfs count=\"1\"><xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\"/></cellStyleXfs>"
                + "<cellXfs count=\"3\">"
                + "<xf numFmtId=\"0\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\"/>"
                + "<xf numFmtId=\"0\" fontId=\"1\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyFont=\"1\"/>"
                + "<xf numFmtId=\"2\" fontId=\"0\" fillId=\"0\" borderId=\"0\" xfId=\"0\" applyNumberFormat=\"1\"/>"
                + "</cellXfs>"
                + "<cellStyles count=\"1\"><cellStyle name=\"Normal\" xfId=\"0\" builtinId=\"0\"/></cellStyles>"
                + "</styleSheet>"));

        String[] cabeceras = {"Nombre", "1er Apellido", "2do Apellido", "No CI", "Cuenta"};
        int[] anchos = {18, 18, 18, 16, 20};
        StringBuilder hoja = new StringBuilder();
        hoja.append("<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n")
                .append("<worksheet xmlns=\"http://schemas.openxmlformats.org/spreadsheetml/2006/main\">")
                .append("<dimension ref=\"A1:E").append(rows.size() + 1).append("\"/>")
                .append("<sheetViews><sheetView workbookViewId=\"0\"/></sheetViews>")
                .append("<sheetFormatPr defaultRowHeight=\"15\"/>")
                .append("<cols>");
        for (int c = 0; c < anchos.length; c++) {
            hoja.append("<col min=\"").append(c + 1).append("\" max=\"").append(c + 1)
                    .append("\" width=\"").append(anchos[c]).append("\" customWidth=\"1\"/>");
        }
        hoja.append("</cols><sheetData><row r=\"1\">");
        for (int c = 0; c < cabeceras.length; c++) {
            hoja.append(celdaTexto(columnaXlsx(c) + "1", cabeceras[c], 1));
        }
        hoja.append("</row>");
        for (int i = 0; i < rows.size(); i++) {
            Trabajador t = rows.get(i);
            int fila = i + 2;
            String[] valores = {t.nombre, t.apellido1, t.apellido2, t.ci, t.cuenta};
            hoja.append("<row r=\"").append(fila).append("\">");
            for (int c = 0; c < valores.length; c++) {
                hoja.append(celdaTexto(columnaXlsx(c) + fila, valores[c], 0));
            }
            hoja.append("</row>");
        }
        hoja.append("</sheetData></worksheet>");
        partes.put("xl/worksheets/sheet1.xml", bytesXml(hoja.toString()));
        return composeZip(partes);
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

        // El nombre no viene en la acreditación: se busca en los trabajadores por
        // el carné de identidad y, si no coincide, por el número de cuenta.
        Map<String, String> nombres = nombresTrabajadores(ctx);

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
            c.drawText(recortarTexto(nombreAcreditacion(nombres, a), 390, cuerpoPaint),
                    margen + 60, y, cuerpoPaint);
            c.drawText(nulo(a.ci), margen + 470, y, cuerpoPaint);
            c.drawText(nulo(a.cuenta), margen + 660, y, cuerpoPaint);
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

    /**
     * PDF de la acreditación temporal (Pagos y Transferencias). No busca nombres en la
     * base de datos, estampa el comentario indicado y dos pies de firma
     * (Elaborado por / Aprobado por).
     */
    public static byte[] generarPdfTemporal(Context ctx, List<Acreditacion> rows,
                                            String comentario) throws IOException {
        PdfDocument doc = new PdfDocument();
        int ancho = 1240;
        int alto = 1754;
        int margen = 70;

        Paint tituloPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        tituloPaint.setTextSize(32);
        tituloPaint.setFakeBoldText(true);
        tituloPaint.setColor(Color.rgb(25, 55, 85));

        Paint subPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        subPaint.setTextSize(21);
        subPaint.setColor(Color.rgb(80, 80, 80));

        Paint cabeceraPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cabeceraPaint.setTextSize(21);
        cabeceraPaint.setFakeBoldText(true);
        cabeceraPaint.setColor(Color.WHITE);

        Paint cuerpoPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        cuerpoPaint.setTextSize(21);
        cuerpoPaint.setColor(Color.rgb(30, 30, 30));

        Paint piePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        piePaint.setTextSize(18);
        piePaint.setColor(Color.rgb(110, 110, 110));

        Paint fondoBarra = new Paint(Paint.ANTI_ALIAS_FLAG);
        fondoBarra.setColor(Color.rgb(25, 55, 85));

        Paint linea = new Paint(Paint.ANTI_ALIAS_FLAG);
        linea.setColor(Color.rgb(25, 55, 85));
        linea.setStrokeWidth(2f);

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
        c.drawText("ACREDITACIÓN TEMPORAL", textoX, y, tituloPaint);
        y += 32;
        c.drawText("PAGOS Y TRANSFERENCIAS · SIN BASE DE DATOS", textoX, y, subPaint);
        y += 30;
        c.drawText("GENERADO: " + fechaLarga(), textoX, y, subPaint);
        y += 30;
        c.drawText("REGISTROS: " + rows.size(), textoX, y, subPaint);
        y += 30;
        c.drawText("TOTAL A ACREDITAR: " + total(rows).toPlainString(), textoX, y, subPaint);
        y = Math.max(y + 44, margen + tamanoIcono + 28);

        y = dibujarCabeceraTemporal(c, margen, ancho, y, cabeceraPaint, fondoBarra);
        for (int i = 0; i < rows.size(); i++) {
            if (y > alto - margen - 170) {
                c.drawText("Página " + numPagina, ancho - margen - 100,
                        alto - margen + 10, piePaint);
                doc.finishPage(pagina);
                numPagina++;
                pagina = doc.startPage(
                        new PdfDocument.PageInfo.Builder(ancho, alto, numPagina).create());
                c = pagina.getCanvas();
                c.drawColor(Color.WHITE);
                y = dibujarCabeceraTemporal(c, margen, ancho, margen, cabeceraPaint, fondoBarra);
            }
            Acreditacion a = rows.get(i);
            c.drawText(String.valueOf(i + 1), margen, y, cuerpoPaint);
            c.drawText(nulo(a.ci), margen + 50, y, cuerpoPaint);
            c.drawText(nulo(a.cuenta), margen + 390, y, cuerpoPaint);
            Paint derecha = new Paint(cuerpoPaint);
            derecha.setTextAlign(Paint.Align.RIGHT);
            c.drawText(importe2(a.importe), ancho - margen, y, derecha);
            y += 38;
        }

        // Total general.
        y += 4;
        c.drawLine(margen, y, ancho - margen, y, linea);
        y += 30;
        Paint totalPaint = new Paint(cuerpoPaint);
        totalPaint.setTextSize(24);
        totalPaint.setFakeBoldText(true);
        totalPaint.setColor(Color.rgb(25, 55, 85));
        Paint totalDerecha = new Paint(totalPaint);
        totalDerecha.setTextAlign(Paint.Align.RIGHT);
        c.drawText("TOTAL GENERAL A ACREDITAR:", margen, y, totalPaint);
        c.drawText(total(rows).toPlainString(), ancho - margen, y, totalDerecha);

        // Pie de firma: el comentario solicitado (o constancia de que quedó vacío).
        y += 70;
        if (y > alto - margen - 250) {
            c.drawText("Página " + numPagina, ancho - margen - 100, alto - margen + 10, piePaint);
            doc.finishPage(pagina);
            numPagina++;
            pagina = doc.startPage(new PdfDocument.PageInfo.Builder(ancho, alto, numPagina).create());
            c = pagina.getCanvas();
            c.drawColor(Color.WHITE);
            y = margen;
        }
        c.drawLine(margen, y, ancho - margen, y, linea);
        y += 36;
        Paint rotuloFirma = new Paint(cuerpoPaint);
        rotuloFirma.setTextSize(20);
        rotuloFirma.setFakeBoldText(true);
        rotuloFirma.setColor(Color.rgb(25, 55, 85));
        c.drawText("COMENTARIO / FIRMA", margen, y, rotuloFirma);
        y += 34;

        String texto = comentario == null ? "" : comentario.trim();
        if (texto.isEmpty()) texto = "(VACÍO)";
        Paint comentarioPaint = new Paint(cuerpoPaint);
        comentarioPaint.setTextSize(22);
        y = dibujarParrafo(c, "Comentario: " + texto, margen, y, ancho - 2 * margen,
                comentarioPaint, 34);
        y += 46;
        // Dos pies de firma: quién elabora y quién aprueba el documento.
        if (y > alto - margen - 190) {
            c.drawText("Página " + numPagina, ancho - margen - 100, alto - margen + 10, piePaint);
            doc.finishPage(pagina);
            numPagina++;
            pagina = doc.startPage(new PdfDocument.PageInfo.Builder(ancho, alto, numPagina).create());
            c = pagina.getCanvas();
            c.drawColor(Color.WHITE);
            y = margen + 20;
        }
        y = dibujarFirmasTemporal(c, margen, ancho, y, linea, piePaint);
        c.drawText("Comprobante de Pagos y Transferencias desde el Sistema: BandecAcred.",
                margen, alto - margen + 10, piePaint);
        c.drawText("Página " + numPagina, ancho - margen - 100, alto - margen + 10, piePaint);
        doc.finishPage(pagina);

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        doc.writeTo(out);
        doc.close();
        return out.toByteArray();
    }

    /**
     * Dos pies de firma en paralelo: «Elaborado por» a la izquierda y «Aprobado
     * por» a la derecha, con nombre, apellidos y espacio para firmar en cada uno.
     */
    private static int dibujarFirmasTemporal(Canvas c, int margen, int ancho, int y,
                                             Paint linea, Paint pie) {
        int separacion = 60;
        int anchoBloque = (ancho - 2 * margen - separacion) / 2;
        int[] inicios = {margen, margen + anchoBloque + separacion};
        String[] cargos = {"Elaborado por:", "Aprobado por:"};

        Paint etiqueta = new Paint(pie);
        etiqueta.setTextSize(19);
        etiqueta.setColor(Color.rgb(40, 40, 40));
        Paint derecha = new Paint(etiqueta);
        derecha.setTextAlign(Paint.Align.RIGHT);
        Paint cargo = new Paint(etiqueta);
        cargo.setFakeBoldText(true);
        cargo.setColor(Color.rgb(25, 55, 85));
        cargo.setTextAlign(Paint.Align.CENTER);

        for (int i = 0; i < inicios.length; i++) {
            int x = inicios[i];
            int fin = x + anchoBloque;
            c.drawText("Nombre, Apellidos", x, y, etiqueta);
            c.drawText("Firma", fin, y, derecha);
            int lineaY = y + 70;
            int anchoFirma = 140;
            c.drawLine(x, lineaY, fin - anchoFirma - 30, lineaY, linea);
            c.drawLine(fin - anchoFirma, lineaY, fin, lineaY, linea);
            c.drawText(cargos[i], x + anchoBloque / 2, lineaY + 36, cargo);
        }
        return y + 70 + 36 + 34;
    }

    private static int dibujarCabeceraTemporal(Canvas c, int margen, int ancho, int y,
                                               Paint cabeceraPaint, Paint fondoBarra) {
        c.drawRect(margen, y, ancho - margen, y + 42, fondoBarra);
        int texto = y + 29;
        c.drawText("No.", margen + 10, texto, cabeceraPaint);
        c.drawText("CARNÉ", margen + 50, texto, cabeceraPaint);
        c.drawText("CUENTA", margen + 390, texto, cabeceraPaint);
        Paint derecha = new Paint(cabeceraPaint);
        derecha.setTextAlign(Paint.Align.RIGHT);
        c.drawText("IMPORTE", ancho - margen - 10, texto, derecha);
        return y + 78;
    }

    /** Dibuja un párrafo ajustado al ancho indicado y devuelve la nueva Y. */
    private static int dibujarParrafo(Canvas c, String texto, int x, int y, int ancho,
                                      Paint p, int salto) {
        if (texto == null || texto.trim().isEmpty()) return y;
        String[] palabras = texto.trim().split("\\s+");
        StringBuilder linea = new StringBuilder();
        for (String palabra : palabras) {
            String prueba = linea.length() == 0 ? palabra : linea + " " + palabra;
            if (p.measureText(prueba) > ancho && linea.length() > 0) {
                c.drawText(linea.toString(), x, y, p);
                y += salto;
                linea.setLength(0);
                linea.append(palabra);
            } else {
                if (linea.length() > 0) linea.append(' ');
                linea.append(palabra);
            }
        }
        if (linea.length() > 0) {
            c.drawText(linea.toString(), x, y, p);
            y += salto;
        }
        return y;
    }

    /** Ficha en PDF con todos los trabajadores: nombre, apellidos, carné y cuenta. */
    public static byte[] generarFichaTrabajadoresPdf(Context ctx, List<Trabajador> rows)
            throws IOException {
        return generarFichaTrabajadoresPdf(ctx, rows, "Ficha de Datos de los Trabajadores");
    }

    public static byte[] generarFichaTrabajadoresPdf(Context ctx, List<Trabajador> rows, String titulo)
            throws IOException {
        if (titulo == null || titulo.trim().isEmpty()) titulo = "Ficha de Datos de los Trabajadores";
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
        c.drawText(titulo, textoX, y, tituloPaint);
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

    /**
     * Sufijo con la fecha y la hora de 12 horas para nombrar los archivos de la
     * acreditación temporal: ddmmaa_hhmmssam|pm (ej. 021226_082345pm).
     */
    public static String sufijoFechaHora() {
        Locale en = Locale.US;
        Date ahora = new Date();
        String fecha = new SimpleDateFormat("ddMMyy", en).format(ahora);
        String hora = new SimpleDateFormat("hhmmss", en).format(ahora);
        Calendar calendario = Calendar.getInstance();
        String marca = calendario.get(Calendar.AM_PM) == Calendar.AM ? "am" : "pm";
        return fecha + "_" + hora + marca;
    }

    private static void dibujarCabeceraTabla(Canvas c, Rect barra, int y, int margen, int ancho, Paint p) {
        barra.set(margen, y - 26, ancho - margen, y + 12);
        Paint fondo = new Paint();
        fondo.setColor(Color.rgb(25, 55, 85));
        c.drawRect(barra, fondo);
        c.drawText("No.", margen + 6, y + 4, p);
        c.drawText("NOMBRE Y APELLIDOS", margen + 60, y + 4, p);
        c.drawText("NID (CI)", margen + 470, y + 4, p);
        c.drawText("CUENTA", margen + 660, y + 4, p);
        Paint derecha = new Paint(p);
        derecha.setTextAlign(Paint.Align.RIGHT);
        c.drawText("IMPORTE", ancho - margen - 4, y + 4, derecha);
    }

    /**
     * Nombres de los trabajadores indexados por carné («ci:…») y por número de
     * cuenta («cuenta:…»), para poner el nombre en el PDF de acreditación.
     */
    private static Map<String, String> nombresTrabajadores(Context ctx) {
        Map<String, String> nombres = new LinkedHashMap<String, String>();
        DbHelper db = new DbHelper(ctx);
        try {
            for (Trabajador t : db.listaTrabajadores("")) {
                String nombre = t.nombreCompleto().trim();
                if (nombre.isEmpty()) continue;
                String ci = clave(t.ci);
                if (!ci.isEmpty()) nombres.put("ci:" + ci, nombre);
                String cuenta = clave(t.cuenta);
                if (!cuenta.isEmpty()) nombres.put("cuenta:" + cuenta, nombre);
            }
        } finally {
            db.close();
        }
        return nombres;
    }

    /** Nombre del trabajador de una acreditación: primero por carné, luego por cuenta. */
    private static String nombreAcreditacion(Map<String, String> nombres, Acreditacion a) {
        String nombre = nombres.get("ci:" + clave(a.ci));
        if (nombre == null) nombre = nombres.get("cuenta:" + clave(a.cuenta));
        return nombre == null || nombre.isEmpty() ? "—" : nombre;
    }

    private static String clave(String valor) {
        return valor == null ? "" : valor.trim();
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

    /** Genera todos los formatos (DBF v1/v2, XML, CSV y XLSX) + PDF + SQLite en un ZIP. */
    public static byte[] paqueteCompleto(Context ctx, List<Acreditacion> rows) throws IOException {
        Map<String, byte[]> archivos = new LinkedHashMap<>();
        archivos.put("nomina_dbf_v1-3col.dbf", generarDbf(rows, false));
        archivos.put("nomina_dbf_v2-5col.dbf", generarDbf(rows, true));
        archivos.put("nomina_acreditacion.xml", generarXml(rows));
        archivos.put("nomina_acreditacion.csv", generarCsv(rows));
        archivos.put("nomina_acreditacion.xlsx", generarXlsx(rows));
        archivos.put("nomina_listado.pdf",
                generarPdf(ctx, "LISTADO DE ACREDITACIÓN BANCARIA", rows));
        archivos.put("nomina.db3", generarDb3(ctx));
        return composeZip(archivos);
    }
}
