package mx.cafeteria.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/** Entrega conexiones JDBC usando la configuración de db.properties. */
public final class ConexionBD {

    private static final Properties CONFIG = new Properties();

    static {
        try (InputStream in = ConexionBD.class.getClassLoader().getResourceAsStream("db.properties")) {
            CONFIG.load(in);
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (IOException | ClassNotFoundException | NullPointerException e) {
            throw new ExceptionInInitializerError("No se pudo cargar la configuración de BD: " + e);
        }
    }

    private ConexionBD() { }

    /**
     * Lee una propiedad de db.properties (por ejemplo, la clave de firma del JWT).
     * Una variable de entorno con el mismo nombre en mayúsculas y "_" (db.password -> DB_PASSWORD) tiene prioridad,
     * para no guardar secretos en el repositorio.
     */
    public static String propiedad(String clave, String defecto) {
        String entorno = System.getenv(clave.toUpperCase().replace('.', '_'));
        return entorno != null && !entorno.isBlank() ? entorno : CONFIG.getProperty(clave, defecto);
    }

    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(
                propiedad("db.url", null),
                propiedad("db.user", null),
                propiedad("db.password", null));
    }
}
