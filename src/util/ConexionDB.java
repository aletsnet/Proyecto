package util;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.UUID;

public class ConexionDB {
    private static String DB_PATH;
    private static String DB_NAME;
    private static Connection conexion;

    public static void inicializar() throws IOException {
        File appDir = new File(System.getProperty("user.home"), ".restaurante");
        if (!appDir.exists()) {
            appDir.mkdirs();
        }

        File configFile = new File(appDir, "config.dat");
        
        if (!configFile.exists()) {
            DB_NAME = "restaurante_" + UUID.randomUUID().toString().substring(0, 8) + ".db";
            try (FileWriter fw = new FileWriter(configFile)) {
                fw.write(DB_NAME);
            }
        } else {
            DB_NAME = new String(Files.readAllBytes(configFile.toPath())).trim();
        }

        DB_PATH = new File(appDir, DB_NAME).getAbsolutePath();
    }

    public static boolean esPrimeraEjecucion() {
        File dbFile = new File(DB_PATH);
        return !dbFile.exists();
    }

    public static Connection getConexion() throws SQLException {
        if (conexion == null || conexion.isClosed()) {
            try {
                Class.forName("org.sqlite.JDBC");
            } catch (ClassNotFoundException e) {
                throw new SQLException("Driver SQLite no encontrado", e);
            }
            conexion = DriverManager.getConnection("jdbc:sqlite:" + DB_PATH);
            conexion.setAutoCommit(true);
        }
        return conexion;
    }

    public static void crearEsquema() throws SQLException {
        String[] sqls = {
            "CREATE TABLE IF NOT EXISTS configuracion (" +
            "    id INTEGER PRIMARY KEY," +
            "    nombre_restaurante TEXT," +
            "    direccion TEXT," +
            "    telefono TEXT," +
            "    rfc TEXT" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS usuarios (" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    nombre TEXT NOT NULL," +
            "    usuario TEXT UNIQUE NOT NULL," +
            "    password TEXT NOT NULL," +
            "    rol TEXT CHECK(rol IN ('gerente','cocina','mesero')) NOT NULL," +
            "    activo INTEGER DEFAULT 1," +
            "    fecha_creacion TEXT DEFAULT CURRENT_TIMESTAMP" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS categorias (" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    nombre TEXT NOT NULL," +
            "    descripcion TEXT" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS productos (" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    nombre TEXT NOT NULL," +
            "    categoria_id INTEGER REFERENCES categorias(id)," +
            "    unidad_medida TEXT DEFAULT 'pz'," +
            "    precio_compra REAL DEFAULT 0," +
            "    precio_venta REAL DEFAULT 0," +
            "    stock_actual REAL DEFAULT 0," +
            "    stock_minimo REAL DEFAULT 10" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS movimientos_inventario (" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    producto_id INTEGER REFERENCES productos(id)," +
            "    tipo TEXT CHECK(tipo IN ('entrada','salida_merma','salida_venta')) NOT NULL," +
            "    cantidad REAL NOT NULL," +
            "    fecha TEXT DEFAULT CURRENT_TIMESTAMP," +
            "    usuario_id INTEGER REFERENCES usuarios(id)," +
            "    notas TEXT" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS mesas (" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    numero INTEGER UNIQUE NOT NULL," +
            "    capacidad INTEGER DEFAULT 4," +
            "    estado TEXT DEFAULT 'disponible' CHECK(estado IN ('disponible','ocupada'))" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS comandas (" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    mesa_id INTEGER REFERENCES mesas(id)," +
            "    mesero_id INTEGER REFERENCES usuarios(id)," +
            "    num_comensales INTEGER DEFAULT 1," +
            "    estado TEXT DEFAULT 'abierta' CHECK(estado IN ('abierta','cerrada','cancelada'))," +
            "    subtotal REAL DEFAULT 0," +
            "    total REAL DEFAULT 0," +
            "    fecha_apertura TEXT DEFAULT CURRENT_TIMESTAMP," +
            "    fecha_cierre TEXT" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS detalle_comandas (" +
            "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
            "    comanda_id INTEGER REFERENCES comandas(id)," +
            "    producto_id INTEGER REFERENCES productos(id)," +
            "    cantidad INTEGER NOT NULL," +
            "    precio_unitario REAL NOT NULL," +
            "    subtotal REAL NOT NULL," +
            "    notas TEXT," +
            "    estado TEXT DEFAULT 'pendiente' CHECK(estado IN ('pendiente','preparando','listo','entregado'))" +
            ")"
        };

        Connection conn = getConexion();
        for (String sql : sqls) {
            conn.createStatement().execute(sql);
        }
    }

    public static void cerrar() {
        try {
            if (conexion != null && !conexion.isClosed()) {
                conexion.close();
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
