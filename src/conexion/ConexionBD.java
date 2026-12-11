package conexion;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class ConexionBD {

    private ConexionBD() {
    }

    public static Connection conectar() throws SQLException {

        Properties config = new Properties();

        // Cargamos la configuración de la base de datos
        try (InputStream archivo = Files.newInputStream(
                Path.of("config.properties"))) {

            config.load(archivo);

        } catch (IOException e) {
            throw new SQLException(
                    "No se pudo leer la configuración.", e);
        }

        String url = config.getProperty("db.url");

        if (url == null || url.isBlank()) {
            throw new SQLException(
                    "La configuración no es válida.");
        }

        // Activamos la integridad referencial en SQLite
        Properties opciones = new Properties();
        opciones.setProperty("foreign_keys", "true");

        return DriverManager.getConnection(url, opciones);
    }
}
