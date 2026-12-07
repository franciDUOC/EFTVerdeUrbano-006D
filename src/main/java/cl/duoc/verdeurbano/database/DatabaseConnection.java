package cl.duoc.verdeurbano.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Parámetros de conexión centralizados y métodos de apertura y cierre.
 * Si MySQL usa el puerto 3307, cambiar solo PUERTO. Si root tiene contraseña, cambiar CLAVE.
 * No publicar credenciales reales en el repositorio.
 */
public class DatabaseConnection {

    private static final String HOST = "localhost";
    private static final int PUERTO = 3306;
    private static final String BASE_DE_DATOS = "verdeurbano_eft";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DE_DATOS
            + "?useSSL=false&allowPublicKeyRetrieval=true&connectTimeout=5000";

    private DatabaseConnection() { }

    /** Abre una conexión nueva. Quien la reciba debe cerrarla (try-with-resources). */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra una conexión sin lanzar excepción (útil en bloques finally o de compensación). */
    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                conexion.close();
            } catch (SQLException e) {
                System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
            }
        }
    }
}
