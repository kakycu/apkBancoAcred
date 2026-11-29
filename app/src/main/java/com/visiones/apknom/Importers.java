package com.visiones.apknom;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.text.Normalizer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/** Importación de trabajadores y acreditaciones desde archivos CSV. */
public final class Importers {

    private Importers() { }

    public static class Resultado {
        public int total;
        public int importados;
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

    public static Resultado importarTrabajadores(InputStream entrada, DbHelper db) throws IOException {
        Resultado r = new Resultado();
        List<String[]> filas = leerCsv(entrada);
        if (filas.isEmpty()) {
            r.errores.add("El archivo está vacío.");
            return r;
        }

        Map<String, Integer> idx = indices(filas.get(0), CLAVES_TRABAJADOR);
        int inicio = idx != null ? 1 : 0;
        if (idx == null) {
            idx = new HashMap<>();
            for (int i = 0; i < CLAVES_TRABAJADOR.length; i++) idx.put(CLAVES_TRABAJADOR[i], i);
        }

        Set<String> vistos = new HashSet<>();
        Set<String> cuentasVistas = new HashSet<>();
        for (int i = inicio; i < filas.size(); i++) {
            String[] f = filas.get(i);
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
                r.errores.add("Fila " + (i + 1) + ": CI no válido (" + ci + ").");
                continue;
            }
            if (!Validaciones.cuentaValida(cuenta)) {
                r.errores.add("Fila " + (i + 1) + ": la cuenta debe tener 14 o 16 dígitos.");
                continue;
            }
            if (vistos.contains(ci) || db.existeCiTrabajador(ci, 0)) {
                r.errores.add("Fila " + (i + 1) + ": ya existe un trabajador con CI " + ci + ".");
                continue;
            }
            if (cuentasVistas.contains(cuenta) || db.existeCuentaTrabajador(cuenta, 0)) {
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

    public static Resultado importarAcreditaciones(InputStream entrada, DbHelper db) throws IOException {
        Resultado r = new Resultado();
        List<String[]> filas = leerCsv(entrada);
        if (filas.isEmpty()) {
            r.errores.add("El archivo está vacío.");
            return r;
        }

        Map<String, Integer> idx = indices(filas.get(0), CLAVES_ACREDITACION);
        int inicio = idx != null ? 1 : 0;
        if (idx == null) {
            idx = new HashMap<>();
            for (int i = 0; i < CLAVES_ACREDITACION.length; i++) idx.put(CLAVES_ACREDITACION[i], i);
        }

        Set<String> cis = new HashSet<>();
        Set<String> cuentas = new HashSet<>();
        for (int i = inicio; i < filas.size(); i++) {
            String[] f = filas.get(i);
            if (vacia(f)) continue;
            r.total++;
            String ci = valor(f, idx.get("ci"));
            String cuenta = valor(f, idx.get("cuenta"));
            String importe = valor(f, idx.get("importe"));

            if (!Validaciones.ciValido(ci)) {
                r.errores.add("Fila " + (i + 1) + ": CI no válido (" + ci + ").");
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

    // ---------------- CSV ----------------

    private static List<String[]> leerCsv(InputStream entrada) throws IOException {
        String texto = leerTexto(entrada);
        if (texto.length() > 0 && texto.charAt(0) == '\uFEFF') texto = texto.substring(1);
        String[] lineas = texto.split("\\r?\\n", -1);
        char delimitador = detectarDelimitador(lineas);
        List<String[]> filas = new ArrayList<>();
        for (String linea : lineas) {
            if (linea.trim().length() == 0) continue;
            filas.add(separar(linea, delimitador));
        }
        return filas;
    }

    private static String leerTexto(InputStream entrada) throws IOException {
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        byte[] buffer = new byte[8192];
        int leidos;
        while ((leidos = entrada.read(buffer)) != -1) salida.write(buffer, 0, leidos);
        byte[] datos = salida.toByteArray();
        try {
            return StandardCharsets.UTF_8.newDecoder()
                    .onMalformedInput(CodingErrorAction.REPORT)
                    .onUnmappableCharacter(CodingErrorAction.REPORT)
                    .decode(ByteBuffer.wrap(datos)).toString();
        } catch (CharacterCodingException e) {
            return new String(datos, Charset.forName("windows-1252"));
        }
    }

    private static char detectarDelimitador(String[] lineas) {
        for (String linea : lineas) {
            if (linea.trim().length() == 0) continue;
            int puntoYComa = contar(linea, ';');
            int coma = contar(linea, ',');
            return puntoYComa >= coma ? ';' : ',';
        }
        return ';';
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

    private static Map<String, Integer> indices(String[] cabecera, String[] claves) {
        Map<String, Integer> encontrados = new HashMap<>();
        for (int i = 0; i < cabecera.length; i++) {
            String n = normalizar(cabecera[i]);
            for (String clave : claves) {
                if (coincide(n, clave)) {
                    encontrados.put(clave, i);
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
            return normalizado.equals("nid") || normalizado.startsWith("noci")
                    || normalizado.startsWith("carnet") || normalizado.equals("numeroci")
                    || normalizado.equals("numerocarnet");
        }
        if ("cuenta".equals(clave)) {
            return normalizado.startsWith("nocuenta") || normalizado.equals("ncuenta")
                    || normalizado.equals("numerocuenta") || normalizado.equals("cuentabancaria")
                    || normalizado.equals("cta") || normalizado.equals("ctamn")
                    || normalizado.equals("ctamnac");
        }
        if ("apellido1".equals(clave)) {
            return normalizado.equals("primerapellido") || normalizado.equals("1erapellido")
                    || normalizado.equals("apellido");
        }
        if ("apellido2".equals(clave)) {
            return normalizado.equals("segundoapellido") || normalizado.equals("2doapellido");
        }
        if ("importe".equals(clave)) {
            return normalizado.equals("importeacreditar") || normalizado.equals("monto");
        }
        return false;
    }

    private static String normalizar(String texto) {
        String sinAcentos = Normalizer.normalize(texto == null ? "" : texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.getDefault()).replaceAll("[^a-z0-9]", "");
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
