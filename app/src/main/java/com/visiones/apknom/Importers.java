package com.visiones.apknom;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Xml;

import org.xmlpull.v1.XmlPullParser;
import org.xmlpull.v1.XmlPullParserException;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

/**
 * Importación de trabajadores y acreditaciones. El formato se detecta por el
 * contenido del archivo, no por su extensión: CSV (coma, punto y coma, tabulador
 * o pipe), XML, DBF dBase III (v1 de 3 columnas y v2 de 5), Excel (.xls y .xlsx)
 * y SQLite (.db3). Los ZIP normales no se importan: hay que seleccionar el
 * archivo suelto, salvo que el ZIP sea un libro XLSX.
 *
 * En todos los formatos se busca el campo del carné de identidad de 11 dígitos
 * (AAMMDD#####): admite NID, No CI, NUM_IDEPER, ci, carnet, cédula, etc. y,
 * si la columna no tiene nombre, la reconoce por sus valores de 11 dígitos.
 */
public final class Importers {

    private Importers() { }

    public static class Resultado {
        public int total;
        public int importados;
        public String formato = "";
        public final List<String> errores = new ArrayList<>();

        public int omitidos() {
            return Math.max(0, total - importados);
        }
    }

    private static final String[] CLAVES_TRABAJADOR = {
            "nombre", "apellido1", "apellido2", "ci", "cuenta"
    };

    private static final String[] CLAVES_ACREDITACION = {
            "ci", "cuenta", "importe"
    };

    private static final String[] TODAS_LAS_CLAVES = {
            "nombre", "apellido1", "apellido2", "ci", "cuenta", "importe"
    };

    /** Tabla intermedia con nombres de columna ya normalizados a las claves de la app. */
    private static final class Tabla {
        String formato = "CSV";
        String[] cabecera = new String[0];
        final List<String[]> filas = new ArrayList<>();
    }

    // ------------------------------------------------------------------
    // API pública
    // ------------------------------------------------------------------

    public static Resultado importarTrabajadores(Context ctx, InputStream entrada, DbHelper db)
            throws IOException {
        Tabla tabla = leerTabla(ctx, entrada, true);
        Resultado r = new Resultado();
        r.formato = tabla.formato;
        if (tabla.filas.isEmpty()) {
            r.errores.add("El archivo " + tabla.formato + " está vacío.");
            return r;
        }

        Map<String, Integer> idx = indices(tabla.cabecera, CLAVES_TRABAJADOR);
        if (idx == null) idx = new HashMapIndices(CLAVES_TRABAJADOR);

        Set<String> vistos = new HashSet<String>();
        Set<String> cuentasVistas = new HashSet<String>();
        for (int i = 0; i < tabla.filas.size(); i++) {
            String[] f = tabla.filas.get(i);
            if (vacia(f)) continue;
            r.total++;
            String nombre = valor(f, idx.get("nombre"));
            String apellido1 = valor(f, idx.get("apellido1"));
            String apellido2 = valor(f, idx.get("apellido2"));
            String ci = valor(f, idx.get("ci"));
            String cuenta = valor(f, idx.get("cuenta"));

            if (nombre.length() == 0 || apellido1.length() == 0) {
                r.errores.add("Fila " + (i + 1) + ": nombre y primer apellido son obligatorios.");
                continue;
            }
            if (!Validaciones.ciValido(ci)) {
                r.errores.add("Fila " + (i + 1) + ": el carné de identidad debe tener 11 dígitos "
                        + "(AAMMDD#####). Valor: " + ci + ".");
                continue;
            }
            // La cuenta es opcional en la ficha: si viene en blanco se acepta.
            if (cuenta.length() > 0 && !Validaciones.cuentaValida(cuenta)) {
                r.errores.add("Fila " + (i + 1) + ": la cuenta debe tener 14 o 16 dígitos.");
                continue;
            }
            if (vistos.contains(ci) || db.existeCiTrabajador(ci, 0)) {
                r.errores.add("Fila " + (i + 1) + ": ya existe un trabajador con CI " + ci + ".");
                continue;
            }
            if (cuenta.length() > 0
                    && (cuentasVistas.contains(cuenta) || db.existeCuentaTrabajador(cuenta, 0))) {
                r.errores.add("Fila " + (i + 1) + ": ya existe un trabajador con esa cuenta.");
                continue;
            }

            DbHelper.Trabajador t = new DbHelper.Trabajador();
            t.nombre = nombre;
            t.apellido1 = apellido1;
            t.apellido2 = apellido2;
            t.ci = ci;
            t.cuenta = cuenta;
            long id = db.insertarTrabajador(t);
            if (id <= 0) {
                r.errores.add("Fila " + (i + 1) + ": no se pudo guardar el trabajador.");
            } else {
                vistos.add(ci);
                cuentasVistas.add(cuenta);
                r.importados++;
            }
        }
        return r;
    }

    public static Resultado importarAcreditaciones(Context ctx, InputStream entrada, DbHelper db)
            throws IOException {
        Tabla tabla = leerTabla(ctx, entrada, false);
        Resultado r = new Resultado();
        r.formato = tabla.formato;
        if (tabla.filas.isEmpty()) {
            r.errores.add("El archivo " + tabla.formato + " está vacío.");
            return r;
        }

        Map<String, Integer> idx = indices(tabla.cabecera, CLAVES_ACREDITACION);
        if (idx == null) idx = new HashMapIndices(CLAVES_ACREDITACION);

        Set<String> cis = new HashSet<String>();
        Set<String> cuentas = new HashSet<String>();
        for (int i = 0; i < tabla.filas.size(); i++) {
            String[] f = tabla.filas.get(i);
            if (vacia(f)) continue;
            r.total++;
            String ci = valor(f, idx.get("ci"));
            String cuenta = valor(f, idx.get("cuenta"));
            String importe = valor(f, idx.get("importe"));

            if (!Validaciones.ciValido(ci)) {
                r.errores.add("Fila " + (i + 1) + ": el carné de identidad debe tener 11 dígitos "
                        + "(AAMMDD#####). Valor: " + ci + ".");
                continue;
            }
            if (!Validaciones.cuentaValida(cuenta)) {
                r.errores.add("Fila " + (i + 1) + ": la cuenta debe tener 14 o 16 dígitos.");
                continue;
            }
            BigDecimal monto = Validaciones.importeValido(importe);
            if (monto == null) {
                r.errores.add("Fila " + (i + 1) + ": el importe debe ser mayor a cero.");
                continue;
            }
            DbHelper.Trabajador trabajador = db.trabajadorPorCi(ci);
            if (trabajador == null) {
                r.errores.add("Fila " + (i + 1) + ": no existe un trabajador con CI " + ci + ".");
                continue;
            }
            if (cis.contains(ci) || db.existeCiAcreditacion(ci, 0)) {
                r.errores.add("Fila " + (i + 1) + ": ya existe una acreditación con CI " + ci + ".");
                continue;
            }
            if (cuentas.contains(cuenta) || db.existeCuentaAcreditacion(cuenta, 0)) {
                r.errores.add("Fila " + (i + 1) + ": ya existe una acreditación con esa cuenta.");
                continue;
            }

            DbHelper.Acreditacion a = new DbHelper.Acreditacion();
            a.trabajadorId = trabajador.id;
            a.ci = ci;
            a.cuenta = cuenta;
            a.importe = Exporters.importe2(monto.toPlainString());
            long id = db.insertarAcreditacion(a);
            if (id <= 0) {
                r.errores.add("Fila " + (i + 1) + ": no se pudo guardar la acreditación.");
            } else {
                cis.add(ci);
                cuentas.add(cuenta);
                r.importados++;
            }
        }
        return r;
    }

    /** Mapa pequeño para la asignación posicional cuando el archivo no tiene cabecera. */
    private static final class HashMapIndices extends LinkedHashMap<String, Integer> {
        HashMapIndices(String[] claves) {
            for (int i = 0; i < claves.length; i++) put(claves[i], i);
        }
    }

    // ------------------------------------------------------------------
    // Detección y lectura de formatos
    // ------------------------------------------------------------------

    private static Tabla leerTabla(Context ctx, InputStream entrada, boolean trabajadores)
            throws IOException {
        byte[] datos = leerBytes(entrada);
        if (datos.length == 0) {
            Tabla t = new Tabla();
            t.formato = "archivo vacío";
            return t;
        }
        if (esZip(datos)) {
            if (esXlsx(datos)) return tablaXlsx(datos, trabajadores);
            throw new IOException("Los archivos ZIP no se importan. Seleccione el CSV, "
                    + "XML, DBF, XLS, XLSX o DB3 suelto.");
        }
        if (esSqlite(datos)) return tablaSqlite(ctx, datos, trabajadores);
        if (esDbf(datos)) return tablaDbf(datos);
        if (esXls(datos)) return tablaXls(datos, trabajadores);

        String texto = textoSeguro(datos);
        if (texto.replace("\uFEFF", "").trim().startsWith("<")) return tablaXml(texto);
        return tablaCsv(texto, trabajadores);
    }

    private static byte[] leerBytes(InputStream entrada) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int leidos;
        while ((leidos = entrada.read(buffer)) != -1) salida.write(buffer, 0, leidos);
        return salida.toByteArray();
    }

    private static String textoSeguro(byte[] datos) {
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(datos)).toString();
        } catch (CharacterCodingException e) {
            return new String(datos, Charset.forName("Windows-1252"));
        }
    }

    private static boolean esSqlite(byte[] datos) {
        byte[] firma = "SQLite format 3\0".getBytes(StandardCharsets.US_ASCII);
        if (datos.length < firma.length) return false;
        for (int i = 0; i < firma.length; i++) if (datos[i] != firma[i]) return false;
        return true;
    }

    private static boolean esZip(byte[] datos) {
        if (datos.length < 4 || datos[0] != 'P' || datos[1] != 'K') return false;
        return (datos[2] == 3 && datos[3] == 4)   // archivos
                || (datos[2] == 5 && datos[3] == 6)   // ZIP vacío
                || (datos[2] == 7 && datos[3] == 8);  // datos comprimidos
    }

    private static boolean esDbf(byte[] datos) {
        if (datos.length < 33) return false;
        int version = datos[0] & 0xFF;
        if (version != 0x03 && version != 0x83) return false;
        int headerLen = le16(datos, 8);
        int recordLen = le16(datos, 10);
        return headerLen >= 33 && headerLen < datos.length && recordLen > 1;
    }

    // ---------------- CSV ----------------

    private static Tabla tablaCsv(String texto, boolean trabajadores) {
        if (texto.length() > 0 && texto.charAt(0) == '\uFEFF') texto = texto.substring(1);
        String[] lineas = texto.split("\\r?\\n", -1);
        char delimitador = detectarDelimitador(lineas);
        List<String[]> filas = new ArrayList<>();
        for (String linea : lineas) {
            if (linea.trim().length() == 0) continue;
            filas.add(separar(linea, delimitador));
        }

        return tablaDeFilas("CSV", filas, trabajadores);
    }

    /** Detecta encabezados por nombre; si no los hay, usa el orden posicional. */
    private static Tabla tablaDeFilas(String formato, List<String[]> filas,
                                      boolean trabajadores) {
        Tabla t = new Tabla();
        t.formato = formato;
        if (filas.isEmpty()) return t;

        String[] claves = trabajadores ? CLAVES_TRABAJADOR : CLAVES_ACREDITACION;
        Map<String, Integer> idx = indices(filas.get(0), claves);
        boolean tieneCabecera = idx != null && idx.containsKey("ci");
        if (tieneCabecera) {
            t.cabecera = filas.get(0);
            t.filas.addAll(filas.subList(1, filas.size()));
        } else {
            int columnas = filas.get(0).length;
            t.cabecera = cabeceraPosicional(columnas, trabajadores);
            t.filas.addAll(filas);
        }
        asegurarCi(t, trabajadores);
        return t;
    }

    private static String[] cabeceraPosicional(int columnas, boolean trabajadores) {
        String[] porDefecto = trabajadores ? CLAVES_TRABAJADOR : CLAVES_ACREDITACION;
        if (columnas == porDefecto.length) return porDefecto.clone();
        String[] resultado = new String[columnas];
        for (int i = 0; i < columnas; i++) resultado[i] = "columna" + (i + 1);
        return resultado;
    }

    private static char detectarDelimitador(String[] lineas) {
        for (String linea : lineas) {
            if (linea.trim().length() == 0) continue;
            int coma = contar(linea, ',');
            int puntoYComa = contar(linea, ';');
            int tabulador = contar(linea, '\t');
            int pipe = contar(linea, '|');
            if (coma >= puntoYComa && coma >= tabulador && coma >= pipe) return ',';
            if (puntoYComa >= tabulador && puntoYComa >= pipe) return ';';
            if (tabulador >= pipe) return '\t';
            return '|';
        }
        return ',';
    }

    private static int contar(String texto, char c) {
        int n = 0;
        boolean comillas = false;
        for (int i = 0; i < texto.length(); i++) {
            char x = texto.charAt(i);
            if (x == '"') comillas = !comillas;
            else if (x == c && !comillas) n++;
        }
        return n;
    }

    private static String[] separar(String linea, char delimitador) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean comillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (c == '"') {
                if (comillas && i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                    actual.append('"');
                    i++;
                } else {
                    comillas = !comillas;
                }
            } else if (c == delimitador && !comillas) {
                campos.add(actual.toString().trim());
                actual.setLength(0);
            } else {
                actual.append(c);
            }
        }
        campos.add(actual.toString().trim());
        return campos.toArray(new String[0]);
    }

    // ---------------- XLSX (OOXML) ----------------

    private static boolean esXlsx(byte[] datos) {
        ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(datos));
        try {
            ZipEntry entrada;
            while ((entrada = zip.getNextEntry()) != null) {
                String nombre = entrada.getName();
                if (nombre.equals("xl/workbook.xml")
                        || nombre.startsWith("xl/worksheets/sheet")
                        || nombre.equals("xl/sharedStrings.xml")) return true;
            }
        } catch (IOException ignorado) {
            // No es un XLSX: se trata como ZIP normal y se rechaza más adelante.
        } finally {
            try { zip.close(); } catch (IOException ignorado) { }
        }
        return false;
    }

    private static Tabla tablaXlsx(byte[] datos, boolean trabajadores) throws IOException {
        List<String> compartidos = new ArrayList<>();
        byte[] hoja = null;
        ZipInputStream zip = new ZipInputStream(new ByteArrayInputStream(datos));
        try {
            ZipEntry entrada;
            while ((entrada = zip.getNextEntry()) != null) {
                String nombre = entrada.getName();
                if (nombre.equals("xl/sharedStrings.xml")) {
                    compartidos.addAll(cadenasXlsx(leerBytes(zip)));
                } else if (hoja == null && nombre.matches("xl/worksheets/sheet\\d+\\.xml")) {
                    hoja = leerBytes(zip);
                }
            }
        } finally {
            try { zip.close(); } catch (IOException ignorado) { }
        }
        if (hoja == null) throw new IOException("El XLSX no tiene una hoja de cálculo.");
        return tablaDeFilas("XLSX", filasXlsx(hoja, compartidos), trabajadores);
    }

    private static List<String> cadenasXlsx(byte[] xml) throws IOException {
        List<String> resultado = new ArrayList<>();
        XmlPullParser parser = Xml.newPullParser();
        iniciarXml(parser, xml);
        boolean dentro = false;
        StringBuilder texto = new StringBuilder();
        int evento = eventoXml(parser);
        while (evento != XmlPullParser.END_DOCUMENT) {
            if (evento == XmlPullParser.START_TAG && "si".equals(parser.getName())) {
                dentro = true;
                texto.setLength(0);
            } else if (dentro && evento == XmlPullParser.TEXT) {
                texto.append(parser.getText());
            } else if (dentro && evento == XmlPullParser.END_TAG
                    && "si".equals(parser.getName())) {
                resultado.add(texto.toString().trim());
                dentro = false;
            }
            evento = siguienteXml(parser);
        }
        return resultado;
    }

    private static List<String[]> filasXlsx(byte[] xml, List<String> compartidos)
            throws IOException {
        Map<Integer, Map<Integer, String>> celdas = new TreeMap<>();
        XmlPullParser parser = Xml.newPullParser();
        iniciarXml(parser, xml);
        Map<Integer, String> fila = null;
        String referencia = "";
        String tipo = "";
        StringBuilder valor = new StringBuilder();
        boolean leyendo = false;
        int filaNum = -1;
        int colNum = -1;
        int evento = eventoXml(parser);
        while (evento != XmlPullParser.END_DOCUMENT) {
            if (evento == XmlPullParser.START_TAG) {
                String nombre = parser.getName();
                if ("row".equals(nombre)) {
                    filaNum = atributoEntero(parser, "r", filaNum + 1) - 1;
                    colNum = -1;
                    fila = new HashMap<>();
                    celdas.put(filaNum, fila);
                } else if ("c".equals(nombre) && fila != null) {
                    referencia = nulo(parser.getAttributeValue(null, "r"));
                    tipo = nulo(parser.getAttributeValue(null, "t"));
                    colNum = indiceColumna(referencia, colNum + 1);
                    valor.setLength(0);
                    leyendo = false;
                } else if (("v".equals(nombre) || "t".equals(nombre)) && fila != null) {
                    leyendo = true;
                    valor.setLength(0);
                }
            } else if (evento == XmlPullParser.TEXT && leyendo) {
                valor.append(parser.getText());
            } else if (evento == XmlPullParser.END_TAG) {
                String nombre = parser.getName();
                if (("v".equals(nombre) || "t".equals(nombre)) && leyendo && fila != null) {
                    String texto = valor.toString().trim();
                    if ("s".equals(tipo)) {
                        int indice = enteroSeguro(texto, -1);
                        texto = indice >= 0 && indice < compartidos.size()
                                ? compartidos.get(indice) : "";
                    }
                    fila.put(colNum, texto);
                    leyendo = false;
                }
            }
            evento = siguienteXml(parser);
        }
        return filasDeCeldas(celdas);
    }

    private static void iniciarXml(XmlPullParser parser, byte[] xml) throws IOException {
        try {
            parser.setInput(new StringReader(textoSeguro(xml)));
        } catch (XmlPullParserException e) {
            throw new IOException("El XML no es válido: " + e.getMessage());
        }
    }

    private static int eventoXml(XmlPullParser parser) throws IOException {
        try {
            return parser.getEventType();
        } catch (XmlPullParserException e) {
            throw new IOException("El XML no es válido: " + e.getMessage());
        }
    }

    private static int siguienteXml(XmlPullParser parser) throws IOException {
        try {
            return parser.next();
        } catch (XmlPullParserException e) {
            throw new IOException("El XML no es válido: " + e.getMessage());
        }
    }

    private static int atributoEntero(XmlPullParser parser, String nombre, int defecto) {
        String valor = parser.getAttributeValue(null, nombre);
        return enteroSeguro(valor, defecto);
    }

    private static int enteroSeguro(String texto, int defecto) {
        try {
            return texto == null ? defecto : Integer.parseInt(texto.trim());
        } catch (NumberFormatException e) {
            return defecto;
        }
    }

    private static int indiceColumna(String referencia, int defecto) {
        if (referencia == null) return defecto;
        int indice = 0;
        boolean encontrada = false;
        for (int i = 0; i < referencia.length(); i++) {
            char c = referencia.charAt(i);
            if (c >= 'A' && c <= 'Z') {
                encontrada = true;
                indice = indice * 26 + (c - 'A' + 1);
            } else if (c >= 'a' && c <= 'z') {
                encontrada = true;
                indice = indice * 26 + (c - 'a' + 1);
            } else {
                break;
            }
        }
        return encontrada ? indice - 1 : defecto;
    }

    private static List<String[]> filasDeCeldas(Map<Integer, Map<Integer, String>> celdas) {
        List<String[]> filas = new ArrayList<>();
        if (celdas.isEmpty()) return filas;
        int columnas = 0;
        for (Map<Integer, String> fila : celdas.values()) {
            for (Integer col : fila.keySet()) columnas = Math.max(columnas, col + 1);
        }
        for (Map.Entry<Integer, Map<Integer, String>> entrada : celdas.entrySet()) {
            String[] vector = new String[columnas];
            for (int i = 0; i < columnas; i++) vector[i] = "";
            for (Map.Entry<Integer, String> celda : entrada.getValue().entrySet()) {
                int col = celda.getKey();
                if (col >= 0 && col < columnas) vector[col] = nulo(celda.getValue()).trim();
            }
            if (!vacia(vector)) filas.add(vector);
        }
        return filas;
    }

    // ---------------- XLS (BIFF8 dentro de un contenedor OLE2) ----------------

    private static boolean esXls(byte[] datos) {
        byte[] firma = {(byte) 0xD0, (byte) 0xCF, 0x11, (byte) 0xE0,
                (byte) 0xA1, (byte) 0xB1, 0x1A, (byte) 0xE1};
        if (datos.length < firma.length) return false;
        for (int i = 0; i < firma.length; i++) if (datos[i] != firma[i]) return false;
        return true;
    }

    private static Tabla tablaXls(byte[] datos, boolean trabajadores) throws IOException {
        byte[] libro = leerLibroXls(datos);
        if (libro == null || libro.length < 4) {
            throw new IOException("No se pudo leer la hoja del archivo XLS.");
        }
        List<String> compartidos = new ArrayList<>();
        Map<Integer, Map<Integer, String>> celdas = new TreeMap<>();
        int pos = 0;
        while (pos + 4 <= libro.length) {
            int id = u16(libro, pos);
            int longitud = u16(libro, pos + 2);
            pos += 4;
            if (longitud < 0 || pos + longitud > libro.length) break;
            byte[] registro = Arrays.copyOfRange(libro, pos, pos + longitud);
            pos += longitud;

            if (id == 0x00FC) {
                compartidos.addAll(cadenasSst(registro));
            } else if (id == 0x00FD && registro.length >= 10) {
                ponerCelda(celdas, u16(registro, 0), u16(registro, 2),
                        textoCompartido(compartidos, (int) u32(registro, 6)));
            } else if (id == 0x0204 && registro.length >= 9) {
                int cant = u16(registro, 6);
                int banderas = registro[8] & 0xFF;
                ponerCelda(celdas, u16(registro, 0), u16(registro, 2),
                        textoBiff(registro, 9, cant, banderas));
            } else if (id == 0x0203 && registro.length >= 14) {
                ponerCelda(celdas, u16(registro, 0), u16(registro, 2),
                        numeroBiff(Double.longBitsToDouble(u64(registro, 6))));
            } else if (id == 0x027E && registro.length >= 10) {
                ponerCelda(celdas, u16(registro, 0), u16(registro, 2),
                        numeroBiff(valorRk((int) u32(registro, 6))));
            } else if (id == 0x00BD && registro.length >= 10) {
                int fila = u16(registro, 0);
                int primera = u16(registro, 2);
                int ultima = u16(registro, 4);
                for (int col = primera; col <= ultima && col <= 255; col++) {
                    int base = 6 + (col - primera) * 6 + 2;
                    if (base + 4 > registro.length) break;
                    ponerCelda(celdas, fila, col,
                            numeroBiff(valorRk((int) u32(registro, base))));
                }
            } else if (id == 0x000A) {
                break;
            }
        }
        return tablaDeFilas("XLS", filasDeCeldas(celdas), trabajadores);
    }

    private static void ponerCelda(Map<Integer, Map<Integer, String>> celdas,
                                   int fila, int columna, String valor) {
        Map<Integer, String> destino = celdas.get(fila);
        if (destino == null) {
            destino = new HashMap<>();
            celdas.put(fila, destino);
        }
        destino.put(columna, valor);
    }

    private static String textoCompartido(List<String> compartidos, int indice) {
        return indice >= 0 && indice < compartidos.size() ? compartidos.get(indice) : "";
    }

    private static String textoBiff(byte[] datos, int inicio, int caracteres, int banderas) {
        if (caracteres <= 0 || inicio >= datos.length) return "";
        Charset juego = (banderas & 0x01) != 0
                ? StandardCharsets.UTF_16LE : Charset.forName("Windows-1252");
        int disponibles = ((banderas & 0x01) != 0 ? datos.length - inicio : datos.length - inicio);
        int longitud = Math.min(disponibles, (banderas & 0x01) != 0
                ? caracteres * 2 : caracteres);
        return new String(datos, inicio, longitud, juego).trim();
    }

    private static List<String> cadenasSst(byte[] registro) throws IOException {
        List<String> resultado = new ArrayList<>();
        if (registro.length < 8) return resultado;
        int cantidad = (int) Math.min(u32(registro, 4), 100000L);
        int pos = 8;
        for (int n = 0; n < cantidad && pos + 3 <= registro.length; n++) {
            int caracteres = u16(registro, pos);
            pos += 2;
            int banderas = registro[pos++] & 0xFF;
            int ricos = ((banderas & 0x08) != 0 && pos + 2 <= registro.length)
                    ? u16(registro, pos) : 0;
            if ((banderas & 0x08) != 0) pos += 2;
            int foneticos = ((banderas & 0x04) != 0 && pos + 4 <= registro.length)
                    ? (int) u32(registro, pos) : 0;
            if ((banderas & 0x04) != 0) pos += 4;
            int longitud = Math.min(registro.length - pos,
                    ((banderas & 0x01) != 0 ? caracteres * 2 : caracteres));
            String texto = textoBiff(registro, pos, caracteres, banderas);
            resultado.add(texto);
            pos += longitud + ricos * 4 + foneticos * 4;
        }
        return resultado;
    }

    private static String numeroBiff(double valor) {
        if (Double.isNaN(valor) || Double.isInfinite(valor)) return "";
        return BigDecimal.valueOf(valor).toPlainString();
    }

    private static double valorRk(int rk) {
        double valor;
        if ((rk & 0x02) != 0) {
            valor = rk >> 2;
        } else {
            valor = Double.longBitsToDouble(((long) (rk & 0xFFFFFFFC)) << 32);
        }
        if ((rk & 0x01) != 0) valor /= 100d;
        return valor;
    }

    private static byte[] leerLibroXls(byte[] datos) throws IOException {
        int sectorSize = 1 << u16(datos, 0x1E);
        int miniSize = 1 << u16(datos, 0x20);
        int cantidadFat = (int) u32(datos, 0x2C);
        int primerDirectorio = (int) u32(datos, 0x30);
        int corteMini = (int) u32(datos, 0x38);
        int primerMiniFat = (int) u32(datos, 0x3C);
        int primerDifat = (int) u32(datos, 0x44);
        int cantidadDifat = (int) u32(datos, 0x48);

        List<Integer> sectoresFat = new ArrayList<>();
        for (int i = 0; i < 109; i++) {
            int sector = (int) u32(datos, 0x4C + i * 4);
            if (sector >= 0) sectoresFat.add(sector);
        }
        int difat = primerDifat;
        for (int i = 0; i < cantidadDifat && difat >= 0
                && i < datos.length / Math.max(1, sectorSize) + 4; i++) {
            byte[] sector = sectorXls(datos, difat, sectorSize);
            if (sector == null) break;
            int entradas = sectorSize / 4 - 1;
            for (int j = 0; j < entradas; j++) {
                int s = (int) u32(sector, j * 4);
                if (s >= 0) sectoresFat.add(s);
            }
            difat = (int) u32(sector, entradas * 4);
        }

        int[] fat = new int[Math.max(0, cantidadFat) * (sectorSize / 4)];
        int destino = 0;
        for (Integer sector : sectoresFat) {
            byte[] bloque = sectorXls(datos, sector, sectorSize);
            if (bloque == null) continue;
            for (int j = 0; j + 4 <= bloque.length && destino < fat.length; j += 4) {
                fat[destino++] = (int) u32(bloque, j);
            }
        }

        byte[] directorio = cadenaXls(datos, primerDirectorio, fat, sectorSize);
        int inicioLibro = -1;
        long tamañoLibro = -1;
        int raiz = -1;
        for (int off = 0; off + 128 <= directorio.length; off += 128) {
            int longitudNombre = u16(directorio, off + 0x40);
            if (longitudNombre < 2 || longitudNombre > 64) continue;
            String nombre = new String(directorio, off, longitudNombre - 2,
                    StandardCharsets.UTF_16LE).replace("\0", "").trim();
            int tipo = directorio[off + 0x42] & 0xFF;
            int comienzo = (int) u32(directorio, off + 0x74);
            long tamaño = u32(directorio, off + 0x78)
                    | ((u32(directorio, off + 0x7C) & 0xFFFFFFFFL) << 32);
            if (tipo == 5) raiz = comienzo;
            if ((tipo == 2 || tipo == 5)
                    && ("Workbook".equals(nombre) || "Book".equals(nombre))) {
                inicioLibro = comienzo;
                tamañoLibro = tamaño;
                break;
            }
        }
        if (inicioLibro < 0 || tamañoLibro <= 0) return null;

        if (tamañoLibro < corteMini) {
            if (raiz < 0) return null;
            byte[] miniFlujo = cadenaXls(datos, raiz, fat, sectorSize);
            byte[] miniFat = cadenaXls(datos, primerMiniFat, fat, sectorSize);
            return cadenaMiniXls(miniFlujo, miniFat, inicioLibro,
                    (int) tamañoLibro, miniSize);
        }
        byte[] libro = cadenaXls(datos, inicioLibro, fat, sectorSize);
        return libro.length > tamañoLibro
                ? Arrays.copyOfRange(libro, 0, (int) tamañoLibro) : libro;
    }

    private static byte[] sectorXls(byte[] datos, int sector, int sectorSize) {
        if (sector < 0 || sectorSize <= 0) return null;
        long principio = (long) (sector + 1) * sectorSize;
        if (principio < 0 || principio >= datos.length) return null;
        int fin = (int) Math.min(datos.length, principio + sectorSize);
        return Arrays.copyOfRange(datos, (int) principio, fin);
    }

    private static byte[] cadenaXls(byte[] datos, int inicio, int[] fat, int sectorSize) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Set<Integer> vistos = new HashSet<>();
        int sector = inicio;
        int tope = datos.length / Math.max(1, sectorSize) + 4;
        while (sector >= 0 && sector < fat.length
                && !vistos.contains(sector) && tope-- > 0) {
            byte[] bloque = sectorXls(datos, sector, sectorSize);
            if (bloque == null) break;
            salida.write(bloque, 0, bloque.length);
            vistos.add(sector);
            sector = fat[sector];
        }
        return salida.toByteArray();
    }

    private static byte[] cadenaMiniXls(byte[] flujo, byte[] miniFat, int inicio,
                                        int tamaño, int miniSize) {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        Set<Integer> vistos = new HashSet<>();
        int sector = inicio;
        int tope = tamaño / Math.max(1, miniSize) + 4;
        while (sector >= 0 && sector * miniSize < flujo.length
                && !vistos.contains(sector) && tope-- > 0) {
            int desde = sector * miniSize;
            int hasta = Math.min(flujo.length, desde + miniSize);
            salida.write(flujo, desde, hasta - desde);
            vistos.add(sector);
            if (sector * 4 + 4 > miniFat.length) break;
            sector = (int) u32(miniFat, sector * 4);
        }
        byte[] resultado = salida.toByteArray();
        return resultado.length > tamaño ? Arrays.copyOfRange(resultado, 0, tamaño) : resultado;
    }

    private static int u16(byte[] datos, int i) {
        if (i < 0 || i + 2 > datos.length) return 0;
        return (datos[i] & 0xFF) | ((datos[i + 1] & 0xFF) << 8);
    }

    private static long u32(byte[] datos, int i) {
        if (i < 0 || i + 4 > datos.length) return 0;
        return (datos[i] & 0xFFL) | ((datos[i + 1] & 0xFFL) << 8)
                | ((datos[i + 2] & 0xFFL) << 16) | ((datos[i + 3] & 0xFFL) << 24);
    }

    private static long u64(byte[] datos, int i) {
        long valor = 0;
        for (int j = 7; j >= 0; j--) valor = (valor << 8) | (datos[i + j] & 0xFFL);
        return valor;
    }

    // ---------------- DBF ----------------

    private static Tabla tablaDbf(byte[] datos) throws IOException {
        int registros = le32(datos, 4);
        int headerLen = le16(datos, 8);
        int recordLen = le16(datos, 10);
        List<String> nombres = new ArrayList<>();
        List<Integer> longitudes = new ArrayList<>();

        int pos = 32;
        while (pos + 32 <= datos.length && (datos[pos] & 0xFF) != 0x0D) {
            byte[] nb = Arrays.copyOfRange(datos, pos, pos + 11);
            String nombre = new String(nb, StandardCharsets.US_ASCII).trim();
            int longitud = datos[pos + 16] & 0xFF;
            if (nombre.length() > 0 && longitud > 0) {
                nombres.add(nombre);
                longitudes.add(longitud);
            }
            pos += 32;
        }
        if (nombres.isEmpty()) throw new IOException("El DBF no tiene campos válidos.");

        Tabla t = new Tabla();
        boolean v2 = contiene(nombres, "NUM_IDEPER");
        t.formato = v2 ? "DBF v2 (5 columnas)" : "DBF v1 (3 columnas)";
        t.cabecera = nombres.toArray(new String[0]);
        Charset cp1252 = Charset.forName("Windows-1252");
        for (int r = 0; r < registros; r++) {
            int base = headerLen + r * recordLen;
            if (base + recordLen > datos.length) break;
            if ((datos[base] & 0xFF) == 0x2A) continue; // registro borrado
            String[] fila = new String[nombres.size()];
            int p = base + 1;
            for (int i = 0; i < nombres.size(); i++) {
                int len = longitudes.get(i);
                if (p + len > datos.length) len = Math.max(0, datos.length - p);
                fila[i] = new String(datos, p, len, cp1252).trim();
                p += len;
            }
            t.filas.add(fila);
        }
        return t;
    }

    private static boolean contiene(List<String> nombres, String buscado) {
        for (String n : nombres) if (normalizar(n).equals(normalizar(buscado))) return true;
        return false;
    }

    private static int le16(byte[] b, int i) {
        return (b[i] & 0xFF) | ((b[i + 1] & 0xFF) << 8);
    }

    private static int le32(byte[] b, int i) {
        return (b[i] & 0xFF) | ((b[i + 1] & 0xFF) << 8)
                | ((b[i + 2] & 0xFF) << 16) | ((b[i + 3] & 0xFF) << 24);
    }

    // ---------------- XML ----------------

    private static Tabla tablaXml(String texto) throws IOException {
        Tabla t = new Tabla();
        t.formato = "XML";
        LinkedHashSet<String> columnas = new LinkedHashSet<>();
        List<Map<String, String>> filas = new ArrayList<>();
        try {
            XmlPullParser parser = Xml.newPullParser();
            parser.setInput(new StringReader(texto));
            List<Map<String, String>> pila = new ArrayList<>();
            List<StringBuilder> textos = new ArrayList<>();
            int evento = eventoXml(parser);
            while (evento != XmlPullParser.END_DOCUMENT) {
                if (evento == XmlPullParser.START_TAG) {
                    Map<String, String> mapa = new LinkedHashMap<>();
                    for (int i = 0; i < parser.getAttributeCount(); i++) {
                        mapa.put(parser.getAttributeName(i), parser.getAttributeValue(i));
                    }
                    pila.add(mapa);
                    textos.add(new StringBuilder());
                } else if (evento == XmlPullParser.TEXT) {
                    if (!textos.isEmpty()) {
                        textos.get(textos.size() - 1).append(parser.getText());
                    }
                } else if (evento == XmlPullParser.END_TAG && !pila.isEmpty()) {
                    Map<String, String> mapa = pila.remove(pila.size() - 1);
                    String contenido = textos.remove(textos.size() - 1).toString().trim();
                    if (contenido.length() > 0 && !pila.isEmpty()) {
                        pila.get(pila.size() - 1).put(parser.getName(), contenido);
                    }
                    if (esFilaXml(mapa)) filas.add(mapa);
                }
                evento = siguienteXml(parser);
            }
        } catch (Exception e) {
            throw new IOException("El XML no es válido: " + e.getMessage());
        }

        for (Map<String, String> fila : filas) columnas.addAll(fila.keySet());
        t.cabecera = columnas.toArray(new String[0]);
        for (Map<String, String> fila : filas) {
            String[] vector = new String[t.cabecera.length];
            for (int i = 0; i < t.cabecera.length; i++) {
                vector[i] = nulo(fila.get(t.cabecera[i]));
            }
            t.filas.add(vector);
        }
        return t;
    }

    private static boolean esFilaXml(Map<String, String> mapa) {
        if (mapa.isEmpty()) return false;
        for (String clave : mapa.keySet()) {
            for (String conocida : TODAS_LAS_CLAVES) {
                if (coincide(normalizar(clave), conocida)) return true;
            }
        }
        return false;
    }

    // ---------------- SQLite (.db3) ----------------

    private static Tabla tablaSqlite(Context ctx, byte[] datos, boolean trabajadores)
            throws IOException {
        File copia = File.createTempFile("import_bancoacred_", ".db3", ctx.getCacheDir());
        FileOutputStream salida = new FileOutputStream(copia);
        try {
            salida.write(datos);
        } finally {
            salida.close();
        }
        SQLiteDatabase bd = null;
        try {
            bd = SQLiteDatabase.openDatabase(copia.getAbsolutePath(), null,
                    SQLiteDatabase.OPEN_READONLY);
            String tabla = trabajadores ? DbHelper.T_TRABAJADORES : DbHelper.T_ACREDITACIONES;
            String[] columnas = trabajadores ? CLAVES_TRABAJADOR : CLAVES_ACREDITACION;
            StringBuilder sql = new StringBuilder("SELECT ");
            for (int i = 0; i < columnas.length; i++) {
                if (i > 0) sql.append(',');
                sql.append(columnas[i]);
            }
            sql.append(" FROM ").append(tabla);
            Cursor cursor = bd.rawQuery(sql.toString(), null);
            Tabla t = new Tabla();
            t.formato = "SQLite (.db3)";
            t.cabecera = columnas.clone();
            try {
                while (cursor.moveToNext()) {
                    String[] fila = new String[columnas.length];
                    for (int i = 0; i < columnas.length; i++) fila[i] = nulo(cursor.getString(i));
                    t.filas.add(fila);
                }
            } finally {
                cursor.close();
            }
            return t;
        } catch (RuntimeException e) {
            throw new IOException("No se pudo leer la base de datos SQLite: " + e.getMessage());
        } finally {
            if (bd != null) {
                try { bd.close(); } catch (RuntimeException ignorado) { }
            }
            copia.delete();
        }
    }

    // ---------------- Utilidades de columnas ----------------

    /** Si no hay columna de CI reconocida, busca la de 11 dígitos por sus valores. */
    private static void asegurarCi(Tabla t, boolean trabajadores) {
        String[] claves = trabajadores ? CLAVES_TRABAJADOR : CLAVES_ACREDITACION;
        Map<String, Integer> idx = indices(t.cabecera, claves);
        if (idx != null && idx.containsKey("ci")) return;
        for (int c = 0; c < t.cabecera.length; c++) {
            int revisadas = 0;
            int con11 = 0;
            for (int f = 0; f < t.filas.size() && revisadas < 6; f++) {
                String v = valor(t.filas.get(f), c);
                if (v.length() == 0) continue;
                revisadas++;
                if (v.matches("\\d{11}")) con11++;
            }
            if (revisadas > 0 && con11 == revisadas) {
                t.cabecera[c] = "ci";
                return;
            }
        }
    }

    private static Map<String, Integer> indices(String[] cabecera, String[] claves) {
        Map<String, Integer> encontrados = new HashMap<String, Integer>();
        for (int i = 0; i < cabecera.length; i++) {
            String n = normalizar(cabecera[i]);
            for (String clave : claves) {
                if (coincide(n, clave)) {
                    if (!encontrados.containsKey(clave)) encontrados.put(clave, i);
                    break;
                }
            }
        }
        for (String clave : claves) {
            if (!encontrados.containsKey(clave) && !"apellido2".equals(clave)) return null;
        }
        return encontrados;
    }

    private static boolean coincide(String normalizado, String clave) {
        if (normalizado.equals(clave)) return true;
        if ("ci".equals(clave)) {
            return normalizado.equals("nid") || normalizado.equals("noci")
                    || normalizado.startsWith("nid") || normalizado.startsWith("numideper")
                    || normalizado.startsWith("numeroci") || normalizado.startsWith("carnet")
                    || normalizado.startsWith("cedula") || normalizado.equals("ci")
                    || normalizado.equals("carneidentidad");
        }
        if ("cuenta".equals(clave)) {
            return normalizado.startsWith("nocuenta") || normalizado.equals("ncuenta")
                    || normalizado.equals("numerocuenta") || normalizado.equals("cuentabancaria")
                    || normalizado.equals("cta") || normalizado.equals("ctamn")
                    || normalizado.equals("ctamnac") || normalizado.equals("cuenta");
        }
        if ("apellido1".equals(clave)) {
            return normalizado.equals("primerapellido") || normalizado.equals("1erapellido")
                    || normalizado.equals("apellido") || normalizado.equals("apellidopaterno");
        }
        if ("apellido2".equals(clave)) {
            return normalizado.equals("segundoapellido") || normalizado.equals("2doapellido")
                    || normalizado.equals("apellidomaterno");
        }
        if ("importe".equals(clave)) {
            return normalizado.startsWith("importe") || normalizado.equals("monto");
        }
        if ("nombre".equals(clave)) {
            return normalizado.equals("nombres") || normalizado.equals("nombrecompleto");
        }
        return false;
    }

    private static String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }

    private static String nulo(String s) {
        return s == null ? "" : s;
    }

    private static String valor(String[] fila, Integer indice) {
        if (indice == null || indice < 0 || indice >= fila.length) return "";
        String v = fila[indice];
        return v == null ? "" : v.trim();
    }

    private static boolean vacia(String[] fila) {
        for (String v : fila) if (v != null && v.trim().length() > 0) return false;
        return true;
    }
}
