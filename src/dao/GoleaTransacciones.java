package dao;

import conexion.ConexionBD;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class GoleaTransacciones {

    // AD-2.j - Registrar un jugador y actualizar
    // el contador de jugadores de su equipo
    public static void registrarJugador(boolean forzarError) {

        // Utilizamos jugadores diferentes para cada prueba
        String nombre = forzarError ? "Sergio" : "Alejandro";
        String apellidos = forzarError ? "López Díaz" : "García Pérez";
        int dorsal = forzarError ? 19 : 18;
        int idEquipo = 1;

        // Primera operación: insertar el jugador
        String insertar = """
                INSERT INTO jugadores
                (nombre, apellidos, dorsal, posicion,
                fecha_nacimiento, cuota, id_equipo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        // Segunda operación: actualizar el contador del equipo
        String actualizar = """
                UPDATE equipos
                SET total_jugadores = (
                    SELECT COUNT(*)
                    FROM jugadores
                    WHERE id_equipo = ?
                )
                WHERE id_equipo = ?
                """;

        System.out.println("\n==================================");
        System.out.println("       GOLEA - AD-2.j");
        System.out.println("       Manuel Rojo Rabadán");
        System.out.println("       TRANSACCIONES JDBC");
        System.out.println("==================================");

        // Abrimos una única conexión para las dos operaciones
        try (Connection conexion = ConexionBD.conectar()) {

            // Guardamos el estado original del autocommit
            boolean estadoOriginal = conexion.getAutoCommit();

            // Desactivamos la confirmación automática
            conexion.setAutoCommit(false);

            try {

                System.out.println("Transacción iniciada.");
                System.out.println("Jugador: "
                        + nombre + " " + apellidos);

                // Preparamos la inserción y solicitamos el ID generado
                try (PreparedStatement ps = conexion.prepareStatement(
                        insertar, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setString(1, nombre);
                    ps.setString(2, apellidos);
                    ps.setInt(3, dorsal);
                    ps.setString(4, "Centrocampista");
                    ps.setString(5, "2002-04-15");
                    ps.setDouble(6, 35.00);
                    ps.setInt(7, idEquipo);

                    int filas = ps.executeUpdate();

                    // Comprobamos que se ha insertado el jugador
                    if (filas != 1) {
                        throw new SQLException(
                                "Error al insertar el jugador.");
                    }

                    // Recuperamos la clave primaria generada
                    try (ResultSet rs = ps.getGeneratedKeys()) {

                        if (rs.next()) {

                            System.out.println(
                                    "ID generado: " + rs.getInt(1));

                        } else {

                            throw new SQLException(
                                    "No se pudo recuperar el ID.");
                        }
                    }

                    System.out.println(
                            "[OK] Jugador insertado provisionalmente.");
                }

                // Provocamos un error entre las dos operaciones
                // para comprobar el funcionamiento del rollback
                if (forzarError) {

                    System.out.println(
                            "[AVISO] Error provocado intencionadamente.");

                    throw new SQLException("Error de prueba.");
                }

                // Actualizamos el número de jugadores del equipo
                try (PreparedStatement ps =
                             conexion.prepareStatement(actualizar)) {

                    ps.setInt(1, idEquipo);
                    ps.setInt(2, idEquipo);

                    int filas = ps.executeUpdate();

                    if (filas != 1) {
                        throw new SQLException(
                                "No se pudo actualizar el equipo.");
                    }

                    System.out.println(
                            "[OK] Contador del equipo actualizado.");
                }

                // Confirmamos las dos operaciones
                conexion.commit();

                System.out.println(
                        "[COMMIT] Transacción completada correctamente.");

            } catch (SQLException e) {

                // Si ocurre algún error, deshacemos los cambios
                conexion.rollback();

                System.out.println(
                        "[ROLLBACK] Transacción cancelada.");

                System.out.println(
                        "Se han deshecho los cambios realizados.");

            } finally {

                // Recuperamos el estado original del autocommit
                conexion.setAutoCommit(estadoOriginal);

                System.out.println(
                        "Autocommit restaurado: "
                                + conexion.getAutoCommit());
            }

        } catch (SQLException e) {

            System.out.println(
                    "[ERROR] No se pudo completar la transacción.");
        }
    }

    // Comprobamos el estado real de la base de datos
    // utilizando una nueva conexión
    public static void comprobarEstado() {

        String sql = """
                SELECT e.nombre AS equipo,
                       e.total_jugadores,
                       j.id_jugador,
                       j.nombre,
                       j.apellidos,
                       j.dorsal
                FROM equipos e
                JOIN jugadores j
                ON e.id_equipo = j.id_equipo
                WHERE e.id_equipo = ?
                ORDER BY j.id_jugador
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            ps.setInt(1, 1);

            try (ResultSet rs = ps.executeQuery()) {

                System.out.println(
                        "\n===== ESTADO DE LA BASE DE DATOS =====");

                // Recorremos los jugadores del equipo
                while (rs.next()) {

                    System.out.println(
                            "Equipo: " + rs.getString("equipo")
                                    + " | Total: " + rs.getInt("total_jugadores")
                                    + " | ID: " + rs.getInt("id_jugador")
                                    + " | Jugador: " + rs.getString("nombre")
                                    + " " + rs.getString("apellidos")
                                    + " | Dorsal: " + rs.getInt("dorsal"));
                }
            }

        } catch (SQLException e) {

            System.out.println(
                    "[ERROR] No se pudo comprobar la base de datos.");
        }
    }
}