package com.visiones.apknom;

import java.math.BigDecimal;
import java.util.Calendar;

/** Reglas de validación compartidas por formularios e importación. */
public final class Validaciones {

    private Validaciones() { }

    /** CI cubana en formato AAMMDD#####; los 6 primeros dígitos son la fecha de nacimiento. */
    public static boolean ciValido(String ci) {
        if (ci == null || !ci.matches("\\d{11}")) return false;
        int anio = Integer.parseInt(ci.substring(0, 2));
        int mes = Integer.parseInt(ci.substring(2, 4));
        int dia = Integer.parseInt(ci.substring(4, 6));
        if (mes < 1 || mes > 12 || dia < 1) return false;
        Calendar c = Calendar.getInstance();
        c.setLenient(false);
        c.clear();
        c.set(2000 + anio, mes - 1, dia);
        try {
            c.getTime();
            return true;
        } catch (Exception e) {
            return false;
        }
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
