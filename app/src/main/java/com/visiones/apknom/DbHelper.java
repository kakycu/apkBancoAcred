package com.visiones.apknom;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Base de datos local con dos tablas independientes:
 *  - trabajadores: ficha del trabajador (Nombre, 1er y 2do apellido, CI y cuenta bancaria)
 *  - acreditaciones: filas que se exportan a DBF (ci, cuenta, importe)
 */
public class DbHelper extends SQLiteOpenHelper {

    public static final String DB_NAME = "visiones_apknom.db";
    private static final int DB_VERSION = 5;

    public static final String T_TRABAJADORES = "trabajadores";
    public static final String T_ACREDITACIONES = "acreditaciones";

    public DbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + T_TRABAJADORES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "nombre TEXT NOT NULL," +
                "apellido1 TEXT NOT NULL," +
                "apellido2 TEXT," +
                "ci TEXT NOT NULL," +
                "cuenta TEXT NOT NULL)");
        db.execSQL("CREATE UNIQUE INDEX idx_trabajadores_ci ON " + T_TRABAJADORES + "(ci)");
        // La cuenta bancaria es opcional: el índice solo vigila las cuentas escritas,
        // así varias fichas pueden quedar en blanco sin chocar entre ellas.
        db.execSQL("CREATE UNIQUE INDEX idx_trabajadores_cuenta ON " + T_TRABAJADORES
                + "(cuenta) WHERE cuenta IS NOT NULL AND cuenta <> ''");

        db.execSQL("CREATE TABLE " + T_ACREDITACIONES + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "trabajador_id INTEGER," +
                "ci TEXT NOT NULL," +
                "cuenta TEXT NOT NULL," +
                "importe TEXT NOT NULL," +
                "creado TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP)");
        db.execSQL("CREATE UNIQUE INDEX idx_acreditaciones_ci ON " + T_ACREDITACIONES + "(ci)");
        db.execSQL("CREATE UNIQUE INDEX idx_acreditaciones_cuenta ON " + T_ACREDITACIONES + "(cuenta)");
        sembrarEjemplos(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 2) sembrarEjemplos(db);
        if (oldVersion < 3) {
            limpiarDuplicados(db, T_ACREDITACIONES, "ci");
            limpiarDuplicados(db, T_ACREDITACIONES, "cuenta");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_acreditaciones_ci ON "
                    + T_ACREDITACIONES + "(ci)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_acreditaciones_cuenta ON "
                    + T_ACREDITACIONES + "(cuenta)");
        }
        if (oldVersion < 4) {
            limpiarDuplicados(db, T_TRABAJADORES, "ci");
            limpiarDuplicados(db, T_TRABAJADORES, "cuenta");
            limpiarDuplicados(db, T_ACREDITACIONES, "ci");
            limpiarDuplicados(db, T_ACREDITACIONES, "cuenta");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_trabajadores_ci ON "
                    + T_TRABAJADORES + "(ci)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_trabajadores_cuenta ON "
                    + T_TRABAJADORES + "(cuenta)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_acreditaciones_ci ON "
                    + T_ACREDITACIONES + "(ci)");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_acreditaciones_cuenta ON "
                    + T_ACREDITACIONES + "(cuenta)");
        }
        if (oldVersion < 5) {
            // La cuenta bancaria de la ficha pasa a ser opcional. Se rehace el índice
            // único para que solo compare las cuentas escritas: dos o más fichas pueden
            // dejar la cuenta en blanco, pero dos cuentas iguales siguen sin permitirse.
            db.execSQL("DROP INDEX IF EXISTS idx_trabajadores_cuenta");
            db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS idx_trabajadores_cuenta ON "
                    + T_TRABAJADORES + "(cuenta) WHERE cuenta IS NOT NULL AND cuenta <> ''");
        }
    }

    private void limpiarDuplicados(SQLiteDatabase db, String tabla, String columna) {
        db.execSQL("DELETE FROM " + tabla + " WHERE id NOT IN "
                + "(SELECT MIN(id) FROM " + tabla + " GROUP BY " + columna + ")");
    }

    // ---------------- Datos de prueba ----------------

    private static final String[][] EJEMPLOS_TRABAJADORES = {
            {"Juan", "Pérez", "Gómez", "85031212345", "12345678901234"},
            {"María", "Rodríguez", "León", "92072367890", "1234567890123456"},
            {"Carlos", "Martínez", "Ruiz", "78110523456", "22145678901234"},
            {"Ana", "González", "Díaz", "89042898765", "2214567890123456"},
            {"Luis", "Hernández", "Pérez", "95061734567", "33123456789012"},
            {"Yolanda", "Castillo", "Ruiz", "83020145678", "3312345678901234"},
            {"Miguel", "Torres", "Vázquez", "90090956789", "44123456789012"},
            {"Elena", "Flores", "Campos", "76041267890", "4412345678901234"},
            {"Javier", "Ramos", "Mederos", "88123078901", "55123456789012"},
            {"Dayana", "Peña", "Ortega", "93110689012", "5512345678901234"},
            {"Roberto", "Núñez", "Sosa", "80022490123", "66123456789012"},
            {"Katy", "León", "Fuentes", "97070801234", "6612345678901234"},
            {"Gilberto", "Díaz", "Vega", "74051512345", "77123456789012"},
            {"Ivis", "Romero", "Alfaro", "86093023456", "7712345678901234"},
            {"Ariel", "Mendoza", "Cruz", "91031334567", "88123456789012"},
            {"Niurka", "Valdés", "Prieto", "79080645678", "8812345678901234"},
            {"Enrique", "Vega", "Soto", "94010156789", "99123456789012"},
            {"Rosa", "Estrada", "Ríos", "84092267890", "9912345678901234"},
            {"Yasser", "Pacheco", "Lima", "96052978901", "10123456789012"},
            {"Mayra", "Rojas", "Díaz", "77121789012", "1012345678901234"},
            {"Odalys", "Guerra", "Vidal", "89021490123", "11123456789012"},
            {"Iván", "Cortés", "Naranjo", "82110301234", "1112345678901234"},
            {"Ledys", "Fontes", "Ramos", "98040512345", "12123456789012"},
            {"Eugenio", "Salas", "Roque", "73123123456", "1212345678901234"}
    };

    private static final String[][] EJEMPLOS_ACREDITACIONES = {
            {"85031212345", "12345678901234", "1250.00"},
            {"92072367890", "1234567890123456", "2345.50"},
            {"78110523456", "22145678901234", "987.25"},
            {"89042898765", "2214567890123456", "4100.00"},
            {"95061734567", "33123456789012", "760.75"},
            {"83020145678", "3312345678901234", "1890.00"},
            {"90090956789", "44123456789012", "3250.40"},
            {"76041267890", "4412345678901234", "1125.00"},
            {"88123078901", "55123456789012", "2450.90"},
            {"93110689012", "5512345678901234", "5300.00"},
            {"80022490123", "66123456789012", "675.30"},
            {"97070801234", "6612345678901234", "3120.00"},
            {"74051512345", "77123456789012", "1499.99"},
            {"86093023456", "7712345678901234", "2875.50"},
            {"91031334567", "88123456789012", "920.00"},
            {"79080645678", "8812345678901234", "1760.25"},
            {"94010156789", "99123456789012", "4650.00"},
            {"84092267890", "9912345678901234", "1290.80"},
            {"96052978901", "10123456789012", "2050.00"},
            {"77121789012", "1012345678901234", "3380.45"},
            {"89021490123", "11123456789012", "855.00"},
            {"82110301234", "1112345678901234", "2740.60"},
            {"98040512345", "12123456789012", "1195.00"},
            {"73123123456", "1212345678901234", "5025.75"}
    };

    private void sembrarEjemplos(SQLiteDatabase db) {
        db.beginTransaction();
        try {
            for (String[] w : EJEMPLOS_TRABAJADORES) {
                ContentValues cv = new ContentValues();
                cv.put("nombre", w[0]);
                cv.put("apellido1", w[1]);
                cv.put("apellido2", w[2]);
                cv.put("ci", w[3]);
                cv.put("cuenta", w[4]);
                db.insertWithOnConflict(T_TRABAJADORES, null, cv, SQLiteDatabase.CONFLICT_IGNORE);
            }
            for (String[] a : EJEMPLOS_ACREDITACIONES) {
                if (existeAcreditacion(db, a[0], a[1], a[2])) continue;
                ContentValues cv = new ContentValues();
                long id = idTrabajadorPorCi(db, a[0]);
                cv.put("trabajador_id", id > 0 ? Long.valueOf(id) : null);
                cv.put("ci", a[0]);
                cv.put("cuenta", a[1]);
                cv.put("importe", a[2]);
                db.insert(T_ACREDITACIONES, null, cv);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private long idTrabajadorPorCi(SQLiteDatabase db, String ci) {
        Cursor c = db.rawQuery("SELECT id FROM " + T_TRABAJADORES + " WHERE ci=?", new String[]{ci});
        try {
            return c.moveToFirst() ? c.getLong(0) : 0L;
        } finally {
            c.close();
        }
    }

    private boolean existeAcreditacion(SQLiteDatabase db, String ci, String cuenta, String importe) {
        Cursor c = db.rawQuery("SELECT 1 FROM " + T_ACREDITACIONES
                + " WHERE ci=? AND cuenta=? AND importe=? LIMIT 1",
                new String[]{ci, cuenta, importe});
        try {
            return c.moveToFirst();
        } finally {
            c.close();
        }
    }

    // ---------------- Modelos ----------------

    public static class Trabajador {
        public long id;
        public String nombre;
        public String apellido1;
        public String apellido2;
        public String ci;
        public String cuenta;

        public String nombreCompleto() {
            StringBuilder sb = new StringBuilder();
            if (nombre != null) sb.append(nombre);
            if (apellido1 != null && apellido1.length() > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(apellido1);
            }
            if (apellido2 != null && apellido2.length() > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(apellido2);
            }
            return sb.toString();
        }
    }

    public static class Acreditacion {
        public long id;
        public long trabajadorId;
        public String ci;
        public String cuenta;
        public String importe;

        public String nombreArchivo() {
            return ci + "_" + cuenta;
        }
    }

    // ---------------- Validaciones de unicidad ----------------

    public boolean existeCiTrabajador(String ci, long excluirId) {
        return existeValor(T_TRABAJADORES, "ci", ci, excluirId);
    }

    public boolean existeCuentaTrabajador(String cuenta, long excluirId) {
        return existeValor(T_TRABAJADORES, "cuenta", cuenta, excluirId);
    }

    public boolean existeCiAcreditacion(String ci, long excluirId) {
        return existeValor(T_ACREDITACIONES, "ci", ci, excluirId);
    }

    public boolean existeCuentaAcreditacion(String cuenta, long excluirId) {
        return existeValor(T_ACREDITACIONES, "cuenta", cuenta, excluirId);
    }

    private boolean existeValor(String tabla, String columna, String valor, long excluirId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT 1 FROM " + tabla + " WHERE " + columna + "=? AND id<>? LIMIT 1",
                new String[]{valor, String.valueOf(excluirId)});
        try {
            return c.moveToFirst();
        } finally {
            c.close();
        }
    }

    // ---------------- Nombre del registro que ya existe ----------------

    public String nombreTrabajadorPorCi(String ci, long excluirId) {
        return nombreTrabajador(T_TRABAJADORES, "ci", ci, excluirId);
    }

    public String nombreTrabajadorPorCuenta(String cuenta, long excluirId) {
        return nombreTrabajador(T_TRABAJADORES, "cuenta", cuenta, excluirId);
    }

    public String nombreAcreditacionPorCi(String ci, long excluirId) {
        return nombreDesdeAcreditacion("ci", ci, excluirId);
    }

    public String nombreAcreditacionPorCuenta(String cuenta, long excluirId) {
        return nombreDesdeAcreditacion("cuenta", cuenta, excluirId);
    }

    private String nombreTrabajador(String tabla, String columna, String valor, long excluirId) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT nombre, apellido1, apellido2 FROM " + tabla
                        + " WHERE " + columna + "=? AND id<>? LIMIT 1",
                new String[]{valor, String.valueOf(excluirId)});
        try {
            return nombreDeCursor(c);
        } finally {
            c.close();
        }
    }

    private String nombreDesdeAcreditacion(String columna, String valor, long excluirId) {
        String[] argumentos = {valor, String.valueOf(excluirId)};
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT t.nombre, t.apellido1, t.apellido2 FROM " + T_ACREDITACIONES + " a "
                        + "LEFT JOIN " + T_TRABAJADORES + " t ON t.id=a.trabajador_id "
                        + "WHERE a." + columna + "=? AND a.id<>? LIMIT 1", argumentos);
        String nombre;
        try {
            nombre = nombreDeCursor(c);
        } finally {
            c.close();
        }
        if (!nombre.isEmpty()) return nombre;

        c = getReadableDatabase().rawQuery(
                "SELECT t.nombre, t.apellido1, t.apellido2 FROM " + T_ACREDITACIONES + " a "
                        + "JOIN " + T_TRABAJADORES + " t ON t.ci=a.ci OR t.cuenta=a.cuenta "
                        + "WHERE a." + columna + "=? AND a.id<>? LIMIT 1", argumentos);
        try {
            return nombreDeCursor(c);
        } finally {
            c.close();
        }
    }

    private String nombreDeCursor(Cursor c) {
        if (c == null || !c.moveToFirst()) return "";
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < 3; i++) {
            String parte = c.getString(i);
            if (parte != null && parte.length() > 0) {
                if (sb.length() > 0) sb.append(' ');
                sb.append(parte);
            }
        }
        return sb.toString().trim();
    }

    // ---------------- Trabajadores ----------------

    public long insertarTrabajador(Trabajador t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", t.nombre);
        cv.put("apellido1", t.apellido1);
        cv.put("apellido2", t.apellido2 == null ? "" : t.apellido2);
        cv.put("ci", t.ci);
        cv.put("cuenta", t.cuenta);
        return db.insert(T_TRABAJADORES, null, cv);
    }

    public int actualizarTrabajador(Trabajador t) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("nombre", t.nombre);
        cv.put("apellido1", t.apellido1);
        cv.put("apellido2", t.apellido2 == null ? "" : t.apellido2);
        cv.put("ci", t.ci);
        cv.put("cuenta", t.cuenta);
        return db.update(T_TRABAJADORES, cv, "id=?", new String[]{String.valueOf(t.id)});
    }

    public int eliminarTrabajador(long id) {
        return getWritableDatabase().delete(T_TRABAJADORES, "id=?", new String[]{String.valueOf(id)});
    }

    public List<Trabajador> listaTrabajadores(String filtro) {
        return listaTrabajadores(filtro, null, null);
    }

    /**
     * Lista de trabajadores con búsqueda libre, filtro por longitud de cuenta y orden configurable.
     * El orden siempre se toma de una lista blanca para evitar inyección SQL.
     */
    public List<Trabajador> listaTrabajadores(String filtro, String tamCuenta, String orden) {
        return listaTrabajadores(filtro, tamCuenta, null, orden);
    }

    /**
     * Igual que la versión de tres argumentos, con filtro por acreditación:
     * "con" deja solo los trabajadores con alguna acreditación y "sin" los que
     * no tienen ninguna.
     */
    public List<Trabajador> listaTrabajadores(String filtro, String tamCuenta,
                                             String acreditacion, String orden) {
        List<Trabajador> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT id,nombre,apellido1,apellido2,ci,cuenta FROM " + T_TRABAJADORES);
        List<String> args = new ArrayList<>();
        boolean primeraCondicion = true;

        if (filtro != null && filtro.trim().length() > 0) {
            sql.append(" WHERE (nombre LIKE ? OR apellido1 LIKE ? OR apellido2 LIKE ?"
                    + " OR ci LIKE ? OR cuenta LIKE ?)");
            String f = "%" + filtro.trim() + "%";
            for (int i = 0; i < 5; i++) args.add(f);
            primeraCondicion = false;
        }
        if ("14".equals(tamCuenta) || "16".equals(tamCuenta)) {
            sql.append(primeraCondicion ? " WHERE " : " AND ").append("LENGTH(cuenta)=?");
            args.add(tamCuenta);
            primeraCondicion = false;
        }
        if ("sin".equals(tamCuenta)) {
            sql.append(primeraCondicion ? " WHERE " : " AND ")
                    .append("(cuenta IS NULL OR TRIM(cuenta)='')");
            primeraCondicion = false;
        }
        if ("con".equals(acreditacion) || "sin".equals(acreditacion)) {
            sql.append(primeraCondicion ? " WHERE " : " AND ")
                    .append("con".equals(acreditacion) ? "" : "NOT ")
                    .append("EXISTS (SELECT 1 FROM " + T_ACREDITACIONES + " ac"
                            + " WHERE ac.trabajador_id=" + T_TRABAJADORES + ".id)");
            primeraCondicion = false;
        }

        String orderBy = "apellido1,nombre";
        if ("apellido".equals(orden)) orderBy = "nombre,apellido1,apellido2";
        else if ("apellido_desc".equals(orden)) orderBy = "nombre DESC,apellido1 DESC,apellido2 DESC";
        else if ("nombre".equals(orden)) orderBy = "nombre,apellido1";
        else if ("nombre_desc".equals(orden)) orderBy = "nombre DESC,apellido1 DESC";
        else if ("ci".equals(orden)) orderBy = "ci";
        else if ("ci_desc".equals(orden)) orderBy = "ci DESC";
        else if ("cuenta".equals(orden)) orderBy = "cuenta";
        else if ("cuenta_desc".equals(orden)) orderBy = "cuenta DESC";
        sql.append(" ORDER BY ").append(orderBy);

        Cursor c = getReadableDatabase().rawQuery(sql.toString(),
                args.toArray(new String[0]));
        try {
            while (c.moveToNext()) {
                Trabajador t = new Trabajador();
                t.id = c.getLong(0);
                t.nombre = c.getString(1);
                t.apellido1 = c.getString(2);
                t.apellido2 = c.getString(3);
                t.ci = c.getString(4);
                t.cuenta = c.getString(5);
                lista.add(t);
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public Trabajador trabajadorPorId(long id) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,nombre,apellido1,apellido2,ci,cuenta FROM " + T_TRABAJADORES + " WHERE id=?",
                new String[]{String.valueOf(id)});
        try {
            if (c.moveToFirst()) return leerTrabajador(c);
        } finally {
            c.close();
        }
        return null;
    }

    public Trabajador trabajadorPorCi(String ci) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,nombre,apellido1,apellido2,ci,cuenta FROM " + T_TRABAJADORES + " WHERE ci=?",
                new String[]{ci});
        try {
            if (c.moveToFirst()) return leerTrabajador(c);
        } finally {
            c.close();
        }
        return null;
    }

    private Trabajador leerTrabajador(Cursor c) {
        Trabajador t = new Trabajador();
        t.id = c.getLong(0);
        t.nombre = c.getString(1);
        t.apellido1 = c.getString(2);
        t.apellido2 = c.getString(3);
        t.ci = c.getString(4);
        t.cuenta = c.getString(5);
        return t;
    }

    /** Borra trabajadores y sus acreditaciones en una sola transacción. */
    public void eliminarTodosTrabajadores() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(T_ACREDITACIONES, null, null);
            db.delete(T_TRABAJADORES, null, null);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    /** "Todo nuevo": vacía ambas tablas, reinicia los ID y compacta la base. */
    public void reiniciarBaseDatos() {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete(T_ACREDITACIONES, null, null);
            db.delete(T_TRABAJADORES, null, null);
            db.execSQL("DELETE FROM sqlite_sequence WHERE name IN (?,?)",
                    new Object[]{T_ACREDITACIONES, T_TRABAJADORES});
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
        // VACUUM debe ir fuera de la transacción: optimiza el archivo de la base.
        db.execSQL("VACUUM");
    }

    public int eliminarTodasAcreditaciones() {
        return getWritableDatabase().delete(T_ACREDITACIONES, null, null);
    }

    // ---------------- Acreditaciones ----------------

    public long insertarAcreditacion(Acreditacion a) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("trabajador_id", a.trabajadorId > 0 ? a.trabajadorId : null);
        cv.put("ci", a.ci);
        cv.put("cuenta", a.cuenta);
        cv.put("importe", a.importe);
        return db.insert(T_ACREDITACIONES, null, cv);
    }

    public int actualizarAcreditacion(Acreditacion a) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("trabajador_id", a.trabajadorId > 0 ? a.trabajadorId : null);
        cv.put("ci", a.ci);
        cv.put("cuenta", a.cuenta);
        cv.put("importe", a.importe);
        return db.update(T_ACREDITACIONES, cv, "id=?", new String[]{String.valueOf(a.id)});
    }

    public int eliminarAcreditacion(long id) {
        return getWritableDatabase().delete(T_ACREDITACIONES, "id=?", new String[]{String.valueOf(id)});
    }

    /** Acreditaciones vinculadas a un trabajador, por id o por CI. */
    public List<Acreditacion> acreditacionesDeTrabajador(long trabajadorId, String ci) {
        List<Acreditacion> lista = new ArrayList<>();
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id,trabajador_id,ci,cuenta,importe FROM " + T_ACREDITACIONES
                        + " WHERE trabajador_id=? OR ci=? ORDER BY id",
                new String[]{String.valueOf(trabajadorId), ci == null ? "" : ci});
        try {
            while (c.moveToNext()) {
                Acreditacion a = new Acreditacion();
                a.id = c.getLong(0);
                if (!c.isNull(1)) a.trabajadorId = c.getLong(1);
                a.ci = c.getString(2);
                a.cuenta = c.getString(3);
                a.importe = c.getString(4);
                lista.add(a);
            }
        } finally {
            c.close();
        }
        return lista;
    }

    public int eliminarAcreditacionesDeTrabajador(long trabajadorId, String ci) {
        return getWritableDatabase().delete(T_ACREDITACIONES,
                "trabajador_id=? OR ci=?",
                new String[]{String.valueOf(trabajadorId), ci == null ? "" : ci});
    }

    public List<Acreditacion> listaAcreditaciones() {
        return listaAcreditaciones("", null, null, null);
    }

    /**
     * Lista de acreditaciones con búsqueda por CI, cuenta, importe o trabajador,
     * filtro por cuenta, rango de importe y orden configurable.
     */
    public List<Acreditacion> listaAcreditaciones(String filtro, String tamCuenta,
                                                  String rangoImporte, String orden) {
        List<Acreditacion> lista = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT a.id,a.trabajador_id,a.ci,a.cuenta,a.importe FROM " + T_ACREDITACIONES
                        + " a LEFT JOIN " + T_TRABAJADORES + " t ON a.trabajador_id=t.id");
        List<String> args = new ArrayList<>();
        boolean primeraCondicion = true;

        if (filtro != null && filtro.trim().length() > 0) {
            sql.append(" WHERE (a.ci LIKE ? OR a.cuenta LIKE ? OR a.importe LIKE ?"
                    + " OR t.nombre LIKE ? OR t.apellido1 LIKE ? OR t.apellido2 LIKE ?)");
            String f = "%" + filtro.trim() + "%";
            for (int i = 0; i < 6; i++) args.add(f);
            primeraCondicion = false;
        }
        if ("14".equals(tamCuenta) || "16".equals(tamCuenta)) {
            sql.append(primeraCondicion ? " WHERE " : " AND ").append("LENGTH(a.cuenta)=?");
            args.add(tamCuenta);
            primeraCondicion = false;
        }
        if ("sin".equals(tamCuenta)) {
            sql.append(primeraCondicion ? " WHERE " : " AND ")
                    .append("(a.cuenta IS NULL OR TRIM(a.cuenta)='')");
            primeraCondicion = false;
        }
        if (rangoImporte != null) {
            String condicion = null;
            if ("hasta1000".equals(rangoImporte)) {
                condicion = "CAST(a.importe AS REAL)<=1000";
            } else if ("1000a3000".equals(rangoImporte)) {
                condicion = "CAST(a.importe AS REAL)>1000 AND CAST(a.importe AS REAL)<=3000";
            } else if ("mas3000".equals(rangoImporte)) {
                condicion = "CAST(a.importe AS REAL)>3000";
            }
            if (condicion != null) {
                sql.append(primeraCondicion ? " WHERE " : " AND ").append(condicion);
            }
        }

        String orderBy = "a.id";
        if ("creado".equals(orden)) orderBy = "a.creado DESC,a.id DESC";
        else if ("trabajador".equals(orden)) orderBy = "t.nombre,t.apellido1,t.apellido2";
        else if ("trabajador_desc".equals(orden)) orderBy = "t.nombre DESC,t.apellido1 DESC,t.apellido2 DESC";
        else if ("ci".equals(orden)) orderBy = "a.ci";
        else if ("ci_desc".equals(orden)) orderBy = "a.ci DESC";
        else if ("cuenta".equals(orden)) orderBy = "a.cuenta";
        else if ("cuenta_desc".equals(orden)) orderBy = "a.cuenta DESC";
        else if ("importe_desc".equals(orden)) orderBy = "CAST(a.importe AS REAL) DESC";
        else if ("importe_asc".equals(orden)) orderBy = "CAST(a.importe AS REAL) ASC";
        sql.append(" ORDER BY ").append(orderBy);

        Cursor c = getReadableDatabase().rawQuery(sql.toString(),
                args.toArray(new String[0]));
        try {
            while (c.moveToNext()) {
                Acreditacion a = new Acreditacion();
                a.id = c.getLong(0);
                if (!c.isNull(1)) a.trabajadorId = c.getLong(1);
                a.ci = c.getString(2);
                a.cuenta = c.getString(3);
                a.importe = c.getString(4);
                lista.add(a);
            }
        } finally {
            c.close();
        }
        return lista;
    }
}
