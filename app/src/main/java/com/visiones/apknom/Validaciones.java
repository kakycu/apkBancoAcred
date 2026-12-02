package com.visiones.apknom;

import java.math.BigDecimal;
import java.util.Calendar;

/** Reglas de validación compartidas por formularios e importación. */
public final class Validaciones {

    private Validaciones() { }

    /** CI cubana en formato AAMMDD#####; los 6 primeros dígitos son la fecha de nacimiento. */
    public static boolean ciValido(String ci) {
        return motivoCiInvalido(ci) == null;
    }

    /**
     * Explica por qué un carné no es válido, o devuelve null si lo es. Los seis
     * primeros dígitos se leen como fecha de nacimiento AAMMDD: año de dos cifras
     * (siglo 19 o 20 según el año actual), mes y día reales, nunca en el futuro.
     */
    public static String motivoCiInvalido(String ci) {
        if (ci == null || !ci.matches("\\d{11}")) {
            return "El carné debe tener 11 dígitos (AAMMDD#####).";
        }
        int anio = Integer.parseInt(ci.substring(0, 2));
        int mes = Integer.parseInt(ci.substring(2, 4));
        int dia = Integer.parseInt(ci.substring(4, 6));
        if (mes < 1 || mes > 12) {
            return "El mes del carné (dígitos 3 y 4) no existe: use 01 a 12.";
        }
        if (dia < 1 || dia > 31) {
            return "El día del carné (dígitos 5 y 6) no existe: use 01 a 31.";
        }
        Calendar hoy = Calendar.getInstance();
        int siglo = 2000 + anio;
        if (siglo > hoy.get(Calendar.YEAR)) siglo = 1900 + anio;
        Calendar c = Calendar.getInstance();
        c.setLenient(false);
        c.clear();
        c.set(siglo, mes - 1, dia);
        try {
            c.getTime();
        } catch (Exception e) {
            return "La fecha del carné (AAMMDD) no existe: " + String.format("%02d/%02d/%04d", dia, mes, siglo) + ".";
        }
        if (c.after(hoy)) {
            return "La fecha de nacimiento del carné no puede estar en el futuro.";
        }
        return null;
    }

    public static boolean cuentaValida(String cuenta) {
        return cuenta != null && cuenta.matches("\\d{14}|\\d{16}");
    }

    /** Devuelve el importe normalizado o null si no es un número mayor que cero. */
    public static BigDecimal importeValido(String valor) {
        if (valor == null) return null;
        String s = valor.trim().replace(',', '.');
        if (!s.matches("\\d+(\\.\\d{1,2})?")) return null;
        try {
            BigDecimal bd = new BigDecimal(s);
            return bd.compareTo(BigDecimal.ZERO) > 0 ? bd : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
