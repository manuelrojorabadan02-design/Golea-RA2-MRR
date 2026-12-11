package dao;

import conexion.ConexionBD;
import modelo.Jugador;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class JugadorDAO {

    // AD-2.f - Insertar un nuevo jugador
    public int insertarJugador(String nombre, String apellidos,
                               int dorsal, String posicion,
                               String fechaNacimiento,
                               double cuota, int idEquipo)
            throws SQLException {

        // Preparamos la sentencia SQL utilizando parámetros
        String sql = """
                INSERT INTO jugadores
                (nombre, apellidos, dorsal, posicion,
                fecha_nacimiento, cuota, id_equipo)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        // El alta y el recuento deben guardarse juntos.
        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);
            try {
                int id;
                try (PreparedStatement ps = conexion.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setString(1, nombre);
                    ps.setString(2, apellidos);
                    ps.setInt(3, dorsal);
                    ps.setString(4, posicion);
                    ps.setString(5, fechaNacimiento);
                    ps.setDouble(6, cuota);
                    ps.setInt(7, idEquipo);
                    if (ps.executeUpdate() != 1) {
                        throw new SQLException("No se pudo insertar el jugador.");
                    }
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("No se pudo recuperar el ID.");
                        }
                        id = rs.getInt(1);
                    }
                }
                actualizarTotal(conexion, idEquipo);
                conexion.commit();
                return id;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // Comprobamos si la base ya contiene equipos antes de cargar el ejemplo.
    public static boolean hayEquipos(Connection conexion) throws SQLException {
        String sql = "SELECT 1 FROM equipos LIMIT 1";
        try (PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next();
        }
    }

    // Recalculamos la plantilla dentro de la misma transacción que el alta o la baja.
    private void actualizarTotal(Connection conexion, int idEquipo) throws SQLException {
        String sql = """
                UPDATE equipos
                SET total_jugadores = (SELECT COUNT(*) FROM jugadores WHERE id_equipo = ?)
                WHERE id_equipo = ?
                """;
        try (PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idEquipo);
            ps.setInt(2, idEquipo);
            if (ps.executeUpdate() != 1) {
                throw new SQLException("No se pudo actualizar el equipo.");
            }
        }
    }

    // AD-2.f - Modificar el dorsal de un jugador
    public int actualizarDorsal(int idJugador, int nuevoDorsal)
            throws SQLException {

        String sql = """
                UPDATE jugadores
                SET dorsal = ?
                WHERE id_jugador = ?
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            // Asignamos el dorsal y el identificador
            ps.setInt(1, nuevoDorsal);
            ps.setInt(2, idJugador);

            // Devolvemos las filas afectadas
            return ps.executeUpdate();
        }
    }

    // AD-2.f - Eliminar un jugador mediante su ID
    public int eliminarJugador(int idJugador) throws SQLException {

        String buscar = "SELECT id_equipo FROM jugadores WHERE id_jugador = ?";
        String sql = "DELETE FROM jugadores WHERE id_jugador = ?";

        try (Connection conexion = ConexionBD.conectar()) {
            conexion.setAutoCommit(false);
            try {
                // Guardamos el equipo antes de borrar la fila.
                int idEquipo;
                try (PreparedStatement ps = conexion.prepareStatement(buscar)) {
                    ps.setInt(1, idJugador);
                    try (ResultSet rs = ps.executeQuery()) {
                        idEquipo = rs.next() ? rs.getInt("id_equipo") : 0;
                    }
                }
                int filas;
                try (PreparedStatement ps = conexion.prepareStatement(sql)) {
                    ps.setInt(1, idJugador);
                    filas = ps.executeUpdate();
                }
                if (filas == 1) {
                    actualizarTotal(conexion, idEquipo);
                }
                conexion.commit();
                return filas;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // AD-2.g - Convertir una fila del ResultSet en un objeto Jugador
    private Jugador mapear(ResultSet rs) throws SQLException {

        // En SQLite la fecha está almacenada como texto
        String fecha = rs.getString("fecha_nacimiento");

        // Comprobamos si la fecha está vacía antes de convertirla
        LocalDate fechaNacimiento = null;

        if (fecha != null && !fecha.isBlank()) {
            fechaNacimiento = LocalDate.parse(fecha);
        }

        // Creamos un objeto utilizando los datos de la fila actual
        return new Jugador(
                rs.getInt("id_jugador"),
                rs.getString("nombre"),
                rs.getString("apellidos"),
                rs.getInt("dorsal"),
                rs.getString("posicion"),
                fechaNacimiento,
                rs.getDouble("cuota"),
                rs.getInt("id_equipo")
        );
    }

    // AD-2.h - Obtener todos los jugadores
    public List<Jugador> listarJugadores() throws SQLException {

        // Creamos una lista para guardar los jugadores
        List<Jugador> jugadores = new ArrayList<>();

        String sql = """
                SELECT *
                FROM jugadores
                ORDER BY id_jugador
                """;

        // Abrimos los recursos y ejecutamos la consulta
        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recorremos todas las filas obtenidas
            while (rs.next()) {

                // Convertimos cada fila en un objeto Jugador
                jugadores.add(mapear(rs));
            }
        }

        // Devolvemos la lista con los resultados
        return jugadores;
    }

    // AD-2.h - Buscar jugadores de un equipo concreto
    public List<Jugador> buscarPorEquipo(int idEquipo)
            throws SQLException {

        List<Jugador> jugadores = new ArrayList<>();

        // Filtramos los jugadores mediante el ID del equipo
        String sql = """
                SELECT *
                FROM jugadores
                WHERE id_equipo = ?
                ORDER BY dorsal
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql)) {

            // Asignamos el equipo recibido como parámetro
            ps.setInt(1, idEquipo);

            try (ResultSet rs = ps.executeQuery()) {

                // Reutilizamos el método de mapeo
                while (rs.next()) {
                    jugadores.add(mapear(rs));
                }
            }
        }

        // Si no encuentra jugadores devuelve una lista vacía
        return jugadores;
    }

    // AD-2.h - Contar el número total de jugadores
    public int contarJugadores() throws SQLException {

        // Utilizamos la función de agregación COUNT
        String sql = """
                SELECT COUNT(*) AS total
                FROM jugadores
                """;

        try (Connection conexion = ConexionBD.conectar();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            // Recuperamos el resultado de la consulta
            if (rs.next()) {
                return rs.getInt("total");
            }

            return 0;
        }
    }
}