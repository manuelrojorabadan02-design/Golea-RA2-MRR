package dao;

import conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DemoRecursos {

    // AD-2.i - Comprobar el cierre automático de los recursos
    public static void demostrar() {

        // Guardamos las referencias para poder comprobar
        // su estado una vez finalizado el bloque try
        Connection conexionRef;
        PreparedStatement sentenciaRef;
        ResultSet resultadoRef;

        String sql = """
                SELECT id_jugador, nombre
                FROM jugadores
                ORDER BY id_jugador
                """;

        System.out.println("\n==================================");
        System.out.println("       GOLEA - AD-2.i");
        System.out.println("       Manuel Rojo Rabadán");
        System.out.println("       CIERRE DE RECURSOS");
        System.out.println("==================================");

        try {

            // Abrimos los tres recursos mediante try-with-resources
            try (Connection conexion = ConexionBD.conectar();
                 PreparedStatement ps = conexion.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {

                // Guardamos las referencias de los recursos
                conexionRef = conexion;
                sentenciaRef = ps;
                resultadoRef = rs;

                // Comprobamos que la consulta devuelve datos
                if (rs.next()) {

                    System.out.println(
                            "\nPrimer jugador encontrado: "
                                    + rs.getString("nombre"));
                }

                // Comprobamos el estado de los recursos abiertos
                System.out.println("\nDENTRO DEL TRY");

                System.out.println(
                        "Connection cerrada: "
                                + conexion.isClosed());

                System.out.println(
                        "PreparedStatement cerrado: "
                                + ps.isClosed());

                System.out.println(
                        "ResultSet cerrado: "
                                + rs.isClosed());
            }

            // Al salir del try, Java cierra automáticamente
            // los recursos en orden inverso al de apertura
            System.out.println("\nFUERA DEL TRY");

            System.out.println(
                    "Connection cerrada: "
                            + conexionRef.isClosed());

            System.out.println(
                    "PreparedStatement cerrado: "
                            + sentenciaRef.isClosed());

            System.out.println(
                    "ResultSet cerrado: "
                            + resultadoRef.isClosed());

            // Comprobamos que los tres recursos estén cerrados
            if (conexionRef.isClosed()
                    && sentenciaRef.isClosed()
                    && resultadoRef.isClosed()) {

                System.out.println(
                        "\n[OK] Todos los recursos se han cerrado correctamente.");

            } else {

                System.out.println(
                        "\n[ERROR] Hay recursos que siguen abiertos.");
            }

        } catch (SQLException e) {

            // Controlamos posibles errores durante la comprobación
            System.out.println(
                    "[ERROR] No se pudo comprobar el cierre de recursos.");
        }
    }
}
