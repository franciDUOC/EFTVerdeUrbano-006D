package cl.duoc.verdeurbano.database;

import java.sql.Connection;
import java.sql.SQLException;

/** Clase de apoyo: ejecuta main para comprobar la conexión antes de usar la aplicación. */
public class TestConexion {

    public static void main(String[] args) {
        try (Connection conexion = DatabaseConnection.getConnection()) {
            System.out.println("Conexión exitosa a MySQL");
        } catch (SQLException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}
