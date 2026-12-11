package conexion;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class EjecutorScript {

    public static void ejecutar(Connection conexion, String ruta)
            throws IOException, SQLException {

        // Leemos el contenido del archivo SQL
        String contenido = Files.readString(Path.of(ruta));

        // Separamos las sentencias por el punto y coma
        String[] sentencias = contenido.split(";");

        try (Statement sentencia = conexion.createStatement()) {

            for (String sql : sentencias) {

                sql = sql.trim();

                // Evitamos ejecutar sentencias vacías
                if (!sql.isEmpty()) {
                    sentencia.execute(sql);
                }
            }
        }
    }
}