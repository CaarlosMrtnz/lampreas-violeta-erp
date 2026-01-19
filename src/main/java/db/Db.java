package db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class Db {

    // Clase de utilidad para gestionar la conexión a la base de datos.
    // Se define como 'final' para evitar herencia, ya que solo contiene métodos estáticos.

    // ----------------------------------------------------------
    // CONFIGURACIÓN DE CONEXIÓN
    // ----------------------------------------------------------

    // Leemos la configuración de variables de entorno (System.getenv).
    // getOrDefault: Si la variable no existe, usa el segundo parámetro como valor por defecto.

    private static final String HOST = System.getenv().getOrDefault("PG_HOST", "localhost");
    private static final String PORT = System.getenv().getOrDefault("PG_PORT", "5432");
    private static final String DB = System.getenv().getOrDefault("PG_DB", "LampreasDB");
    private static final String USER = System.getenv().getOrDefault("PG_USER", "");
    private static final String PASS = System.getenv().getOrDefault("PG_PASS", "");

    // Construimos la URL JDBC estándar para PostgreSQL: jdbc:postgresql://host:port/database
    private static final String URL = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB;

    private Db() {}

    // ----------------------------------------------------------
    // MÉTODOS PÚBLICOS
    // ----------------------------------------------------------

    public static Connection getConnection() throws SQLException {
        Properties p = new Properties();
        p.setProperty("user", USER);
        p.setProperty("password", PASS);
        return DriverManager.getConnection(URL, p);
    }

}
