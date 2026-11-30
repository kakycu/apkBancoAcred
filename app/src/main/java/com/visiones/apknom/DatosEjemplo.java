package com.visiones.apknom;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;

/**
 * Generador permanente de datos de ejemplo para la base de datos local.
 *
 * Vacía la base (ID desde 1), crea 40 trabajadores y 38 acreditaciones tomadas
 * de esos trabajadores. Los carnés cumplen el formato AAMMDD##### validado por
 * Validaciones.ciValido y las cuentas tienen siempre 16 dígitos. Los importes
 * van de 3210.00 a 65250.00 con dos decimales.
 */
final class DatosEjemplo {

    private static final int TRABAJADORES = 40;
    private static final int ACREDITACIONES = 38;
    private static final BigDecimal IMPORTE_MIN = new BigDecimal("3210.00");
    private static final BigDecimal IMPORTE_MAX = new BigDecimal("65250.00");

    private static final String[] NOMBRES = {
            "Juan", "María", "Carlos", "Ana", "Luis", "Yolanda", "Miguel", "Elena",
            "Javier", "Dayana", "Roberto", "Katy", "Gilberto", "Ivis", "Ariel", "Niurka",
            "Enrique", "Rosa", "Yasser", "Mayra", "Odalys", "Iván", "Ledys", "Eugenio",
            "Yoandy", "Yudith", "Alberto", "Zenia", "Ronaldo", "Milagros", "Jorge", "Yamilé",
            "Edilio", "Neyda", "Félix", "Yaima", "Sergio", "Danay", "Osmel", "Lidianne"
    };

    private static final String[] APELLIDOS1 = {
            "Pérez", "Rodríguez", "Martínez", "González", "Hernández", "Castillo", "Torres", "Flores",
            "Ramos", "Peña", "Núñez", "León", "Díaz", "Romero", "Mendoza", "Valdés",
            "Vega", "Estrada", "Pacheco", "Rojas", "Guerra", "Cortés", "Fontes", "Salas",
            "Fuentes", "Cruz", "Soto", "Ruiz", "Vázquez", "Campos", "Mederos", "Ortega",
            "Sosa", "Alfaro", "Prieto", "Ríos", "Lima", "Vidal", "Naranjo", "Roque"
    };

    private static final String[] APELLIDOS2 = {
            "Gómez", "León", "Ruiz", "Díaz", "Pérez", "Rodríguez", "Vázquez", "Campos",
            "Mederos", "Ortega", "Sosa", "Fuentes", "Vega", "Alfaro", "Cruz", "Prieto",
            "Soto", "Ríos", "Lima", "Vidal", "Naranjo", "Roque", "Martínez", "Hernández",
            "Castillo", "Torres", "Flores", "Ramos", "Peña", "Núñez", "Díaz", "Romero",
            "Mendoza", "Valdés", "Estrada", "Pacheco", "Rojas", "Guerra", "Cortés", "Pérez"
    };

    /** Resultado de la generación, para el resumen que se muestra al usuario. */
    static final class Resultado {
        int trabajadores;
        int acreditaciones;
    }

    private DatosEjemplo() {
    }

    /** Borra la base, reinicia los ID y siembra los datos de ejemplo. */
    static Resultado generar(DbHelper db) {
        db.reiniciarBaseDatos();

        Random azar = new Random();
        Set<String> cis = new HashSet<String>();
        Set<String> cuentas = new HashSet<String>();
        List<DbHelper.Trabajador> trabajadores = new ArrayList<DbHelper.Trabajador>();

        for (int i = 0; i < TRABAJADORES; i++) {
            DbHelper.Trabajador t = new DbHelper.Trabajador();
            t.nombre = NOMBRES[i % NOMBRES.length];
            t.apellido1 = APELLIDOS1[(i * 7) % APELLIDOS1.length];
            t.apellido2 = APELLIDOS2[(i * 11) % APELLIDOS2.length];
            t.ci = ciAleatorio(azar, cis);
            t.cuenta = cuentaAleatoria(azar, cuentas);
            t.id = db.insertarTrabajador(t);
            trabajadores.add(t);
        }

        for (int i = 0; i < ACREDITACIONES; i++) {
            DbHelper.Trabajador t = trabajadores.get(i);
            DbHelper.Acreditacion a = new DbHelper.Acreditacion();
            a.trabajadorId = t.id;
            a.ci = t.ci;
            a.cuenta = t.cuenta;
            a.importe = importeAleatorio(azar);
            db.insertarAcreditacion(a);
        }

        Resultado resultado = new Resultado();
        resultado.trabajadores = TRABAJADORES;
        resultado.acreditaciones = ACREDITACIONES;
        return resultado;
    }

    /** CI cubano AAMMDD##### con fecha real y cinco dígitos de secuencia. */
    private static String ciAleatorio(Random azar, Set<String> usados) {
        while (true) {
            int anio = 55 + azar.nextInt(40);
            int mes = 1 + azar.nextInt(12);
            int dia = 1 + azar.nextInt(diasDelMes(anio, mes));
            String ci = String.format(Locale.ROOT, "%02d%02d%02d%05d",
                    anio, mes, dia, azar.nextInt(100000));
            if (!usados.contains(ci) && Validaciones.ciValido(ci)) {
                usados.add(ci);
                return ci;
            }
        }
    }

    private static int diasDelMes(int anio, int mes) {
        Calendar c = Calendar.getInstance();
        c.setLenient(false);
        c.clear();
        c.set(2000 + anio, mes - 1, 1);
        return c.getActualMaximum(Calendar.DAY_OF_MONTH);
    }

    /** Cuenta aleatoria de 16 dígitos, sin ceros a la izquierda y única. */
    private static String cuentaAleatoria(Random azar, Set<String> usados) {
        while (true) {
            StringBuilder cuenta = new StringBuilder(16);
            cuenta.append(1 + azar.nextInt(9));
            for (int i = 1; i < 16; i++) cuenta.append(azar.nextInt(10));
            String valor = cuenta.toString();
            if (!usados.contains(valor)) {
                usados.add(valor);
                return valor;
            }
        }
    }

    /** Importe entre 3210.00 y 65250.00, con dos decimales y punto. */
    private static String importeAleatorio(Random azar) {
        BigDecimal rango = IMPORTE_MAX.subtract(IMPORTE_MIN);
        BigDecimal valor = IMPORTE_MIN.add(new BigDecimal(rango.doubleValue() * azar.nextDouble())
                .setScale(2, RoundingMode.HALF_UP));
        if (valor.compareTo(IMPORTE_MAX) > 0) valor = IMPORTE_MAX;
        return Exporters.importe2(valor.toPlainString());
    }
}
