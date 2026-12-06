package universidad.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class ConexionSingleton {

    private static final ConexionSingleton instancia = new ConexionSingleton();

    private static final String URL =
            "jdbc:postgresql://localhost:5432/sistema_academico";

    private ConexionSingleton() {
    }

    public static ConexionSingleton getInstancia() {
        return instancia;
    }

    public Connection getConnection() throws SQLException {
        String usuario = CredencialesDB.USUARIO;
        String password = CredencialesDB.PASSWORD;

        if (usuario == null || usuario.isBlank() || password == null || password.isBlank()) {
            throw new IllegalStateException(
                    "Configura USUARIO y PASSWORD en CredencialesDB."
            );
        }

        return DriverManager.getConnection(URL, usuario, password);
    }
}