package app;

import conexion.ConexionBD;
import conexion.EjecutorScript;
import dao.JugadorDAO;
import dao.DemoRecursos;
import dao.GoleaTransacciones;
import modelo.Jugador;

import java.io.IOException;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        // Creamos el Scanner para leer las opciones del usuario
        try (Scanner teclado = new Scanner(System.in)) {

            String opcion;

            // Repetimos el menú hasta que el usuario decida salir
            do {
                System.out.println("\n==================================");
                System.out.println("       GOLEA - ACCESO A DATOS");
                System.out.println("       Manuel Rojo Rabadán");
                System.out.println("==================================");
                System.out.println("1. Comprobar conexión JDBC");
                System.out.println("2. Crear tablas y datos iniciales");
                System.out.println("3. Insertar jugador");
                System.out.println("4. Modificar dorsal de un jugador");
                System.out.println("5. Eliminar jugador");
                System.out.println("6. Consultar jugadores");
                System.out.println("7. Comprobar cierre de recursos");
                System.out.println("8. Transacción correcta - COMMIT");
                System.out.println("9. Transacción con error - ROLLBACK");
                System.out.println("0. Salir");
                System.out.println("==================================");
                System.out.print("Selecciona una opción: ");

                // Guardamos la opción introducida por teclado
                opcion = teclado.nextLine();

                // Ejecutamos el método correspondiente a cada opción
                switch (opcion) {

                    case "1" -> comprobarConexion();

                    case "2" -> crearBaseDatos();

                    case "3" -> insertarJugador();

                    case "4" -> modificarDorsal(teclado);

                    case "5" -> eliminarJugador(teclado);

                    case "6" -> consultarJugadores();

                    case "7" -> DemoRecursos.demostrar();

                    case "8" -> {

                        // AD-2.j - Ejecutamos una transacción correcta
                        // El valor false indica que no provocamos errores
                        GoleaTransacciones.registrarJugador(false);

                        // Consultamos los datos desde otra conexión
                        // para comprobar que se han guardado los cambios
                        GoleaTransacciones.comprobarEstado();
                    }

                    case "9" -> {

                        // AD-2.j - Ejecutamos una transacción con error
                        // El valor true provoca un fallo intencionado
                        GoleaTransacciones.registrarJugador(true);

                        // Comprobamos que el rollback ha deshecho
                        // los cambios realizados durante la transacción
                        GoleaTransacciones.comprobarEstado();
                    }

                    case "0" ->
                            System.out.println("Cerrando Golea...");

                    default ->
                            System.out.println("Opción incorrecta.");
                }

            } while (!opcion.equals("0"));
        }
    }

    // AD-2.d - Comprobar la conexión JDBC
    private static void comprobarConexion() {

        // Abrimos la conexión utilizando la clase ConexionBD.
        // Al terminar el bloque try se cierra automáticamente.
        try (Connection conexion = ConexionBD.conectar()) {

            // Obtenemos los metadatos de la conexión
            DatabaseMetaData datos = conexion.getMetaData();

            System.out.println(
                    "[OK] Conexión abierta satisfactoriamente");

            // Mostramos el nombre del gestor utilizado
            System.out.println("Gestor: "
                    + datos.getDatabaseProductName());

            // Mostramos la versión de la base de datos
            System.out.println("Versión del gestor: "
                    + datos.getDatabaseProductVersion());

            // Mostramos el nombre del driver JDBC
            System.out.println("Driver: "
                    + datos.getDriverName());

            // Mostramos la versión del driver
            System.out.println("Versión del driver: "
                    + datos.getDriverVersion());

        } catch (SQLException e) {

            // Controlamos el error sin mostrar información sensible
            System.out.println(
                    "[ERROR] No se pudo establecer la conexión.");

            System.out.println(
                    "Comprueba la configuración de la base de datos.");
        }
    }

    // AD-2.e - Crear las tablas e insertar los datos iniciales
    private static void crearBaseDatos() {

        // Establecemos la conexión con la base de datos
        try (Connection conexion = ConexionBD.conectar()) {

            // Desactivamos la confirmación automática para ejecutar
            // los dos archivos SQL dentro de la misma transacción
            conexion.setAutoCommit(false);

            try {

                // Ejecutamos el archivo que crea las tablas,
                // las claves primarias y las claves foráneas
                EjecutorScript.ejecutar(
                        conexion, "sql/esquema_sqlite.sql");

                // Evitamos repetir los INSERT si ya hay equipos.
                if (JugadorDAO.hayEquipos(conexion)) {
                    conexion.rollback();
                    System.out.println("Ya hay equipos. Se conservan los datos existentes.");
                    return;
                }

                // Insertamos los equipos y jugadores iniciales
                EjecutorScript.ejecutar(
                        conexion, "sql/datos_iniciales.sql");

                // Guardamos los cambios si todo ha funcionado
                conexion.commit();

                System.out.println(
                        "[OK] Tablas creadas correctamente.");

                System.out.println(
                        "[OK] Datos iniciales insertados.");

                System.out.println(
                        "[OK] Base de datos de Golea preparada.");

            } catch (SQLException | IOException e) {

                // Si falla alguno de los archivos, deshacemos
                // los cambios para evitar datos incompletos
                conexion.rollback();

                // Enviamos la excepción al bloque correspondiente
                throw e;
            }

        } catch (SQLException e) {

            // Error relacionado con la base de datos
            System.out.println(
                    "[ERROR] No se pudo inicializar la base de datos.");

        } catch (IOException e) {

            // Error relacionado con la lectura de los archivos SQL
            System.out.println(
                    "[ERROR] No se pudieron leer los archivos SQL.");
        }
    }

    // AD-2.f - Insertar un nuevo jugador
    private static void insertarJugador() {

        // Creamos un objeto de la clase JugadorDAO
        JugadorDAO jugadorDAO = new JugadorDAO();

        try {

            // Enviamos los datos del jugador al DAO y guardamos
            // el identificador generado automáticamente por SQLite
            int id = jugadorDAO.insertarJugador(
                    "Manuel",          // Nombre
                    "Rojo Rabadán",    // Apellidos
                    23,                // Dorsal
                    "Delantero",       // Posición
                    "2003-05-10",      // Fecha de nacimiento de prueba
                    35.00,             // Cuota
                    1                  // Identificador del equipo
            );

            // Mostramos el resultado de la inserción
            System.out.println(
                    "[OK] Jugador insertado correctamente.");

            System.out.println(
                    "Jugador: Manuel Rojo Rabadán");

            // Mostramos la clave primaria generada automáticamente
            System.out.println("ID generado: " + id);

            // El DAO comprueba que se ha insertado una única fila
            System.out.println("Filas afectadas: 1");

        } catch (SQLException e) {

            // Controlamos posibles errores durante la inserción
            System.out.println(
                    "[ERROR] No se pudo insertar el jugador.");
        }
    }

    // AD-2.f - Modificar el dorsal de un jugador
    private static void modificarDorsal(Scanner teclado) {

        // Creamos el objeto para acceder a los métodos del DAO
        JugadorDAO jugadorDAO = new JugadorDAO();

        // El ID cambia al repetir el alta después de un borrado.
        System.out.print("Introduce el ID del jugador: ");
        int idJugador;
        try {
            idJugador = Integer.parseInt(teclado.nextLine().trim());
            if (idJugador <= 0) {
                System.out.println("El ID debe ser mayor que cero.");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Introduce un ID numérico.");
            return;
        }
        int nuevoDorsal = 10;

        try {

            // Llamamos al método actualizarDorsal y guardamos
            // el número de filas afectadas por la actualización
            int filas = jugadorDAO.actualizarDorsal(
                    idJugador, nuevoDorsal);

            // Comprobamos si se ha actualizado algún registro
            if (filas > 0) {

                System.out.println(
                        "[OK] Dorsal actualizado correctamente.");

                // Mostramos los datos de la modificación
                System.out.println("ID del jugador: " + idJugador);
                System.out.println("Nuevo dorsal: " + nuevoDorsal);
                System.out.println("Filas afectadas: " + filas);

            } else {

                // Si no se modifica ninguna fila, el ID no existe
                System.out.println(
                        "No existe ningún jugador con ese ID.");
            }

        } catch (SQLException e) {

            // Controlamos posibles errores, como asignar un dorsal
            // que ya utiliza otro jugador del mismo equipo
            System.out.println(
                    "[ERROR] No se pudo modificar el dorsal.");
        }
    }

    // AD-2.f - Eliminar un jugador mediante su identificador
    private static void eliminarJugador(Scanner teclado) {

        // Creamos el objeto para acceder a los métodos del DAO
        JugadorDAO jugadorDAO = new JugadorDAO();

        try {

            // Solicitamos el identificador del jugador
            System.out.print("Introduce el ID del jugador: ");

            int idJugador = Integer.parseInt(
                    teclado.nextLine().trim());

            // Comprobamos que el identificador sea positivo
            if (idJugador <= 0) {

                System.out.println(
                        "El ID debe ser mayor que cero.");

                return;
            }

            // Pedimos confirmación para evitar borrados accidentales
            System.out.print("¿Eliminar al jugador con ID "
                    + idJugador + "? (s/n): ");

            String respuesta = teclado.nextLine().trim();

            // Cancelamos el borrado si el usuario no confirma
            if (!respuesta.equalsIgnoreCase("s")) {

                System.out.println("Operación cancelada.");
                return;
            }

            // Llamamos al método eliminarJugador del DAO
            // y guardamos el número de filas afectadas
            int filas = jugadorDAO.eliminarJugador(idJugador);

            // Comprobamos si se ha eliminado algún registro
            if (filas > 0) {

                System.out.println(
                        "[OK] Jugador eliminado correctamente.");

                System.out.println("ID del jugador: " + idJugador);
                System.out.println("Filas afectadas: " + filas);

            } else {

                // El identificador introducido no existe
                System.out.println(
                        "No existe ningún jugador con ese ID.");
            }

        } catch (NumberFormatException e) {

            // Controlamos que el usuario introduzca un número
            System.out.println(
                    "[ERROR] Debes introducir un ID numérico.");

        } catch (SQLException e) {

            // Controlamos posibles errores durante el borrado
            System.out.println(
                    "[ERROR] No se pudo eliminar el jugador.");
        }
    }

    // AD-2.h - Consultar los jugadores registrados
    private static void consultarJugadores() {

        // Creamos el objeto para acceder a las consultas del DAO
        JugadorDAO jugadorDAO = new JugadorDAO();

        try {

            System.out.println(
                    "\nGOLEA - AD-2.h - Manuel Rojo Rabadán");

            // Primera consulta: obtener todos los jugadores
            System.out.println("\n1. LISTADO DE JUGADORES");

            List<Jugador> jugadores =
                    jugadorDAO.listarJugadores();

            // Mostramos los objetos obtenidos de la base de datos
            mostrarJugadores(jugadores);

            // Segunda consulta: buscar jugadores de un equipo
            int idEquipo = 1;

            System.out.println(
                    "\n2. JUGADORES DEL EQUIPO " + idEquipo);

            mostrarJugadores(
                    jugadorDAO.buscarPorEquipo(idEquipo));

            // Tercera consulta: contar los jugadores mediante COUNT
            System.out.println("\n3. TOTAL DE JUGADORES");

            System.out.println(
                    "Jugadores registrados: "
                            + jugadorDAO.contarJugadores());

            // Cuarta prueba: buscar un equipo inexistente
            int equipoInexistente = 999;

            System.out.println(
                    "\n4. BÚSQUEDA DEL EQUIPO "
                            + equipoInexistente);

            mostrarJugadores(
                    jugadorDAO.buscarPorEquipo(equipoInexistente));

        } catch (SQLException e) {

            // Controlamos posibles errores durante las consultas
            System.out.println(
                    "[ERROR] No se pudieron consultar los jugadores.");
        }
    }

    // Mostramos los jugadores obtenidos en las consultas
    private static void mostrarJugadores(List<Jugador> jugadores) {

        // Comprobamos si la lista está vacía
        if (jugadores.isEmpty()) {

            System.out.println(
                    "No se encontraron jugadores.");

            return;
        }

        // Recorremos la lista y mostramos cada jugador
        // utilizando el método toString de la clase Jugador
        for (Jugador jugador : jugadores) {

            System.out.println(jugador);
        }
    }
}