package com.visiones.apknom;

import com.visiones.apknom.DbHelper.Trabajador;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

/**
 * Lógica de la domiciliación de tarjetas (DBF dBase III de 16 campos),
 * portada de includes/domiciliacion_dbf.php. Solo se llenan los 5 primeros
 * campos; el resto queda vacío (espacios).
 */
public final class Domiciliacion {

    public static final String[] CAMPOS = new String[]{
            "NUM_IDEPER", "NOMBRE", "APELLIDO_1", "APELLIDO_2", "NOMB_APELL",
            "DIR_PERSO1", "DIR_PERSO2", "DIR_PERSO3", "NUM_IDEBEN", "NOMBRE_B",
            "AP1_BENEF", "AP2_BENEF", "NOM_MNAC", "EST_MLC", "CTA_MLC", "CTA_MNAC"
    };
    public static final int[] ANCHOS = new int[]{
            15, 15, 15, 15, 23, 35, 35, 35, 15, 15, 15, 15, 1, 1, 16, 16
    };
    public static final String[] TIPOS = new String[]{
            "C", "C", "C", "C", "C", "C", "C", "C", "C", "C", "C", "C", "L", "L", "C", "C"
    };

    public static int anchoCampo(String campo) {
        for (int i = 0; i < CAMPOS.length; i++) if (CAMPOS[i].equals(campo)) return ANCHOS[i];
        return 0;
    }

    public static class Registro {
        public final Trabajador trabajador;
        public final String[] valores;
        public Registro(Trabajador t, String[] v) { trabajador = t; valores = v; }
    }

    public static String textoLegible(String valor) {
        if (valor == null) return "";
        return valor.trim().replaceAll("\\s+", " ");
    }

    private static String ltrimChars(String s, String chars) {
        int i = 0;
        while (i < s.length() && chars.indexOf(s.charAt(i)) >= 0) i++;
        return s.substring(i);
    }

    public static String abreviarNombres(String nombres) {
        nombres = textoLegible(nombres);
        if (nombres.isEmpty()) return "";
        String[] partes = nombres.split(" ");
        String primero = partes[0];
        if (partes.length <= 1) return primero;
        String segundo = ltrimChars(partes[1], "'`.");
        if (segundo.isEmpty()) return primero;
        return primero + " " + segundo.substring(0, 1).toUpperCase() + ".";
    }

    public static class Variantes {
        public List<String> nombre = new ArrayList<String>();
        public List<String> corto = new ArrayList<String>();
    }

    public static Variantes variantesNombre(String nombres) {
        nombres = textoLegible(nombres);
        Variantes r = new Variantes();
        if (nombres.isEmpty()) return r;
        List<String> partes = new ArrayList<String>();
        for (String p : nombres.split(" ")) {
            String q = ltrimChars(p, "'`.");
            if (!q.isEmpty()) partes.add(q);
        }
        if (partes.isEmpty()) return r;

        StringBuilder iniciales = new StringBuilder();
        for (String p : partes) iniciales.append(p.substring(0, 1).toUpperCase()).append(". ");

        java.util.function.Function<List<String>, List<String>> limpiar = (lista) -> {
            List<String> out = new ArrayList<String>();
            for (String v : lista) {
                String t = v.trim();
                if (!t.isEmpty() && !out.contains(t)) out.add(t);
            }
            return out;
        };

        r.nombre = limpiar.apply(java.util.Arrays.asList(abreviarNombres(nombres), partes.get(0)));
        List<String> cortoLista = new ArrayList<String>();
        cortoLista.add(iniciales.toString().trim());
        String p0 = partes.get(0);
        cortoLista.add(p0.substring(0, Math.min(3, p0.length())));
        r.corto = limpiar.apply(cortoLista);
        return r;
    }

    public static String nombreAjustado(String nombres) {
        return nombreAjustado(nombres, anchoCampo("NOMBRE"));
    }

    public static String nombreAjustado(String nombres, int maximo) {
        if (maximo <= 0) maximo = anchoCampo("NOMBRE");
        Variantes v = variantesNombre(nombres);
        List<String> lista = new ArrayList<String>();
        lista.addAll(v.nombre);
        lista.addAll(v.corto);
        if (lista.isEmpty() || maximo <= 0) return "";
        for (String cand : lista) {
            if (cand.length() <= maximo) return cand;
        }
        String first = lista.get(0);
        String res = first.substring(0, Math.min(maximo, first.length()));
        while (res.length() > 0 && (res.endsWith(" ") || res.endsWith(".") || res.endsWith("'"))) {
            res = res.substring(0, res.length() - 1);
        }
        return res;
    }

    public static String abreviarApellido(String apellido) {
        apellido = textoLegible(apellido);
        if (apellido.isEmpty()) return "";
        List<String> partes = new ArrayList<String>();
        for (String p : apellido.split(" ")) {
            String q = ltrimChars(p, "'`.");
            if (!q.isEmpty()) partes.add(q);
        }
        if (partes.isEmpty()) return "";
        if (partes.size() == 1) return partes.get(0).substring(0, 1).toUpperCase() + ".";
        return partes.get(0).substring(0, 1).toUpperCase() + ". " + partes.get(partes.size() - 1);
    }

    public static String nombApell(String nombres, String primerApellido, String segundoApellido) {
        int maximo = anchoCampo("NOMB_APELL");
        int anchoApellido = anchoCampo("APELLIDO_1");
        String ap1 = textoLegible(primerApellido);
        if (ap1.length() > anchoApellido) ap1 = ap1.substring(0, anchoApellido);
        String ap2 = textoLegible(segundoApellido);
        if (ap2.length() > anchoApellido) ap2 = ap2.substring(0, anchoApellido);

        String ap1c = abreviarApellido(ap1);
        String ap2c = abreviarApellido(ap2);

        List<String> completos = new ArrayList<String>();
        String[][] pares = new String[][]{{ap1, ap2}, {ap1, ap2c}};
        for (String[] par : pares) {
            String base = (par[0] + " " + par[1]).trim();
            if (!base.isEmpty() && !completos.contains(base)) completos.add(base);
        }
        List<String> reducidos = new ArrayList<String>();
        String baseR = (ap1c + " " + ap2c).trim();
        if (!baseR.isEmpty()) reducidos.add(baseR);

        List<String> apellidos = new ArrayList<String>();
        apellidos.addAll(completos);
        apellidos.addAll(reducidos);

        if (apellidos.isEmpty()) return nombreAjustado(nombres, maximo);

        Variantes vn = variantesNombre(nombres);
        List<String> nombresLista = new ArrayList<String>();
        nombresLista.addAll(vn.nombre);
        nombresLista.addAll(vn.corto);

        List<List<String>> grupos = new ArrayList<List<String>>();
        grupos.add(completos);
        grupos.add(reducidos);
        for (List<String> grupo : grupos) {
            for (String nombre : nombresLista) {
                for (String base : grupo) {
                    if (base.length() >= maximo) continue;
                    if (nombre.length() + 1 + base.length() <= maximo) {
                        return nombre + " " + base;
                    }
                }
            }
        }
        for (String base : apellidos) {
            if (base.length() <= maximo) return base;
        }
        return apellidos.get(0).substring(0, Math.min(maximo, apellidos.get(0).length()));
    }

    public static List<String> validarCi(String ci) {
        List<String> errores = new ArrayList<String>();
        String ciLimpio = ci == null ? "" : ci.replaceAll("\\D", "");
        if (ciLimpio.isEmpty()) { errores.add("Falta el carnet de identidad"); return errores; }
        if (ciLimpio.length() != 11) { errores.add("El carnet debe tener 11 digitos"); return errores; }
        String anio = ciLimpio.substring(0, 2);
        String mes = ciLimpio.substring(2, 4);
        String dia = ciLimpio.substring(4, 6);
        int anioC = (Integer.parseInt(anio) < 24) ? 2000 + Integer.parseInt(anio) : 1900 + Integer.parseInt(anio);
        int m = Integer.parseInt(mes);
        int d = Integer.parseInt(dia);
        if (m < 1 || m > 12) { errores.add("Fecha de nacimiento del carnet invalida"); return errores; }
        int[] diasMes = {31, (esBisiesto(anioC) ? 29 : 28), 31, 30, 31, 30, 31, 31, 30, 31, 30, 31};
        if (d < 1 || d > diasMes[m - 1]) { errores.add("Fecha de nacimiento del carnet invalida"); }
        return errores;
    }

    private static boolean esBisiesto(int anio) {
        return (anio % 4 == 0 && anio % 100 != 0) || (anio % 400 == 0);
    }

    public static List<String> validar(Trabajador t) {
        List<String> errores = new ArrayList<String>();
        if (t == null) { errores.add("Fila vacia"); return errores; }
        if (textoLegible(t.nombre).isEmpty()) errores.add("Falta el nombre");
        else if (textoLegible(t.nombre).length() < 3) errores.add("El nombre debe tener 3 o mas caracteres");
        if (textoLegible(t.apellido1).isEmpty()) errores.add("Falta el primer apellido");
        else if (textoLegible(t.apellido1).length() < 3) errores.add("El primer apellido debe tener 3 o mas caracteres");
        if (textoLegible(t.apellido2).isEmpty()) errores.add("Falta el segundo apellido");
        else if (textoLegible(t.apellido2).length() < 3) errores.add("El segundo apellido debe tener 3 o mas caracteres");
        errores.addAll(validarCi(t.ci));
        return errores;
    }

    public static Registro preparar(Trabajador t) {
        String nombres = textoLegible(t == null ? "" : t.nombre);
        String ap1 = textoLegible(t == null ? "" : t.apellido1);
        int anchoApellido = anchoCampo("APELLIDO_1");
        if (ap1.length() > anchoApellido) ap1 = ap1.substring(0, anchoApellido);
        String ap2 = textoLegible(t == null ? "" : t.apellido2);
        if (ap2.length() > anchoApellido) ap2 = ap2.substring(0, anchoApellido);

        String ci = t == null || t.ci == null ? "" : t.ci.replaceAll("\\D", "");

        String[] valores = new String[CAMPOS.length];
        for (int i = 0; i < valores.length; i++) valores[i] = "";
        valores[0] = ci;
        valores[1] = nombreAjustado(nombres);
        valores[2] = ap1;
        valores[3] = ap2;
        valores[4] = nombApell(nombres, ap1, ap2);
        return new Registro(t, valores);
    }

    private static String ajustarTexto(String valor, int maximo) {
        Charset cp = Charset.forName("Windows-1252");
        String v = valor == null ? "" : valor;
        while (!v.isEmpty() && v.getBytes(cp).length > maximo) {
            v = v.substring(0, v.length() - 1);
        }
        return v;
    }

    public static byte[] generarDbf(List<Trabajador> rows) throws IOException {
        return generarDbf(rows, false);
    }

    public static byte[] generarDbf(List<Trabajador> rows, boolean plantilla) throws IOException {
        if (rows == null) rows = new ArrayList<Trabajador>();
        Charset cp1252 = Charset.forName("Windows-1252");
        int recordLen = 1;
        for (int i = 0; i < ANCHOS.length; i++) recordLen += ANCHOS[i];
        int headerLen = 32 + (CAMPOS.length * 32) + 1;

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Calendar now = Calendar.getInstance();

        out.write(0x03);
        out.write(now.get(Calendar.YEAR) - 1900);
        out.write(now.get(Calendar.MONTH) + 1);
        out.write(now.get(Calendar.DAY_OF_MONTH));
        writeLE32(out, rows.size());
        writeLE16(out, headerLen);
        writeLE16(out, recordLen);
        for (int i = 0; i < 17; i++) out.write(0x00);
        out.write(0x03);
        out.write(0x00);
        out.write(0x00);

        for (int i = 0; i < CAMPOS.length; i++) {
            byte[] nombre = CAMPOS[i].getBytes("US-ASCII");
            byte[] nombre11 = new byte[11];
            System.arraycopy(nombre, 0, nombre11, 0, Math.min(nombre.length, 11));
            out.write(nombre11);
            out.write(TIPOS[i].charAt(0));
            writeLE32(out, 0);
            out.write(ANCHOS[i]);
            out.write(0);
            for (int j = 0; j < 14; j++) out.write(0x00);
        }
        out.write(0x0D);

        for (Trabajador t : rows) {
            out.write(0x20);
            Registro reg = preparar(t);
            for (int i = 0; i < CAMPOS.length; i++) {
                String valor = reg.valores[i];
                if (valor == null) valor = "";
                // limpiar controles
                valor = valor.replaceAll("[\\x00-\\x1F\\x7F]", "");
                String ajustado = ajustarTexto(valor, ANCHOS[i]);
                byte[] b = ajustado.getBytes(cp1252);
                out.write(b);
                for (int j = b.length; j < ANCHOS[i]; j++) out.write(' ');
            }
        }
        out.write(0x1A);
        return out.toByteArray();
    }

    private static void writeLE16(ByteArrayOutputStream out, int v) throws IOException {
        out.write(v & 0xFF);
        out.write((v >> 8) & 0xFF);
    }
    private static void writeLE32(ByteArrayOutputStream out, int v) throws IOException {
        out.write(v & 0xFF);
        out.write((v >> 8) & 0xFF);
        out.write((v >> 16) & 0xFF);
        out.write((v >> 24) & 0xFF);
    }
}