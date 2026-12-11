# Golea · Acceso a Datos · RA2

**Manuel Rojo Rabadán · 2.º DAM**  
Java 21 · IntelliJ IDEA Ultimate 2026.3.1 · SQLite 3.53.4 · Xerial SQLite JDBC 3.53.4.0

Golea permite gestionar las plantillas de un club de fútbol. La aplicación de consola trabaja con SQLite. Para comparar gestores también he probado MariaDB con phpMyAdmin.

## Puesta en marcha en IntelliJ

1. Abre la carpeta que contiene este README. En *Project Structure → Project*, selecciona el JDK 21 y el nivel de lenguaje del SDK.
2. Marca `src` como *Sources Root*. En *Modules → Dependencies → + → JARs or Directories*, añade [sqlite-jdbc-3.53.4.0.jar](lib/sqlite-jdbc-3.53.4.0.jar) con alcance *Compile*.
3. Duplica [config.properties.example](config.properties.example) en la raíz y llama a la copia `config.properties`. Conserva `db.url=jdbc:sqlite:golea.db`.
4. Ejecuta [Main.java](src/app/Main.java) con la raíz del proyecto como directorio de trabajo. La opción 1 comprueba la conexión y la 2 prepara las tablas y los datos. Si ya hay equipos, se conserva la plantilla existente.

Para reproducir las pruebas sin modificar una base anterior, usa un nombre de fichero nuevo en la URL de la copia local. Docker solo interviene en la comparación del apartado b.

| Opción | Prueba |
|---|---|
| 1 y 2 | Conectar y crear tres equipos con seis jugadores. |
| 3 | Dar de alta a Manuel con el dorsal 23. Anotar el ID generado. |
| 4 | Introducir ese ID para cambiar el dorsal a 10. |
| 5 | Introducir el mismo ID y confirmar con `s`. La respuesta `n` cancela el borrado. |
| 6 y 7 | Consultar los jugadores y comprobar el cierre de recursos. |
| 8 | Registrar a Alejandro una vez y confirmar el cambio. El dorsal 18 debe estar libre en el equipo 1. |
| 9 | Simular un fallo al registrar a Sergio con el dorsal 19 y comprobar que la plantilla sigue igual. |
| 0 | Salir. |

## a) Ventajas e inconvenientes de utilizar conectores

El driver traduce las llamadas de JDBC al mecanismo de acceso de cada gestor. En Golea puedo preparar una consulta y recorrer las filas con las mismas interfaces de Java aunque cambie la forma de conectarse al motor.

| Aspecto | SQLite JDBC | MariaDB Connector/J |
|---|---|---|
| Arquitectura | El motor se ejecuta dentro del proceso Java. | El cliente se comunica con un servidor por red. |
| Instalación y configuración | JAR y ruta al fichero local. | JAR para Java, servidor, base, usuario y conexión de red. |
| Ventaja principal | Puedo probar una plantilla sin arrancar servicios. | Varios entrenadores pueden compartir los mismos datos. |
| Desventaja principal | Las escrituras simultáneas se serializan. | Hay que gestionar el servidor y sus permisos. |
| Tipo de driver | Autocontenido con biblioteca nativa integrada, próximo al tipo 2. | Tipo 4, protocolo del servidor implementado en Java. |
| Procedimientos almacenados | El motor carece de procedimientos almacenados. | Admite procedimientos y llamadas con CallableStatement. |

**Tres ventajas para Golea**

1. Con parámetros puedo guardar nombres con apóstrofos sin construir el SQL a mano.
2. Recupero el ID de cada alta y lo uso para modificar el dorsal del jugador correcto.
3. Puedo guardar el alta y el nuevo tamaño de la plantilla en una sola transacción.

**Tres inconvenientes**

1. Si falta el JAR en el módulo, la aplicación no puede abrir la ficha de los jugadores.
2. Al cambiar de motor tendría que revisar las claves autoincrementales y el tratamiento de las fechas.
3. Una URL SQLite con un nombre equivocado puede abrir un fichero vacío y hacer que la plantilla parezca perdida.

## b) Prueba de los dos gestores

Con DB Browser abrí directamente el fichero de prueba y consulté los cuatro equipos.  
En MariaDB levanté el servidor con [Docker Compose](compose.yaml) y accedí desde phpMyAdmin como `golea_app`.  
La consulta mostró SQLite 3.37.2 y MariaDB 11.4.14. El driver de Java incorpora su propia versión de SQLite, de ahí la diferencia con la opción 1.

Para repetir la prueba de MariaDB, define `GOLEA_PASSWORD` en un fichero local `.env`, ejecuta `docker compose up -d` y abre [phpMyAdmin](http://127.0.0.1:8085). El servicio crea la base `golea_prueba`. La tabla de prueba se crea aparte. En ambos gestores se puede usar [este script](sql/prueba_gestores.sql) sobre una base de prueba vacía. La base de la aplicación es `golea.db`.

![Consulta de equipos y versión en SQLite](evidencias/AD-2.b_sqlite.png)
![Versión y usuario en MariaDB](evidencias/AD-2.b_mariadb.png)

## c) Elección del conector

Para la práctica gestiono las plantillas desde un único ordenador.  
SQLite permite llevarme los datos en un fichero y ejecutar la aplicación sin configurar un servidor.  
Las operaciones se hacen desde Java y no necesito procedimientos almacenados.  
El proyecto incluye [Xerial SQLite JDBC 3.53.4.0 de Maven Central](https://repo.maven.apache.org/maven2/org/xerial/sqlite-jdbc/3.53.4.0/).

![Driver vinculado al módulo de IntelliJ](evidencias/AD-2.c_ide_jar.png)

## d) Conexión y errores

[ConexionBD](src/conexion/ConexionBD.java) lee la URL local y activa las claves foráneas en cada conexión. La opción 1 consulta los metadatos del motor y del driver. Si falta la configuración, muestra un aviso sin imprimir credenciales. [Las reglas de Git](.gitignore) excluyen la configuración local, las bases de datos y el fichero de variables de Docker.

![Metadatos JDBC](evidencias/AD-2.d_conexion.png)
![Fallo controlado de conexión](evidencias/AD-2.d_error.png)

## e) Equipos y jugadores

Un equipo tiene varios jugadores y cada jugador pertenece a un solo equipo. La clave foránea de jugadores apunta a la clave primaria de equipos. Las dos tablas generan sus identificadores automáticamente. El dorsal debe estar entre 1 y 99 y solo puede repetirse en equipos distintos. El presupuesto y la cuota no admiten valores negativos.

La opción 2 usa [EjecutorScript](src/conexion/EjecutorScript.java) para aplicar el [esquema](sql/esquema_sqlite.sql) y los [datos iniciales](sql/datos_iniciales.sql) dentro de una transacción. Al intentar registrar un jugador en el equipo 9999, SQLite rechazó la fila porque ese equipo no existía.

![Columnas de equipos y jugadores](evidencias/AD-2.e_estructura.png)
![Rechazo por clave foránea](evidencias/AD-2.e_integridad.png)

## f) Alta, modificación y baja

[JugadorDAO](src/dao/JugadorDAO.java) recibe los valores por parámetros. En la prueba partí de seis jugadores. SQLite asignó el ID 7 a Manuel, cambié su dorsal del 23 al 10 y borré su ficha. Al terminar volvieron a quedar seis jugadores.

Las capturas corresponden a la primera ejecución. En la versión revisada, la opción 4 pide el ID porque SQLite puede asignar otro al repetir el alta. Las opciones 3 y 5 también recalculan el total del equipo dentro de la misma transacción.

### Alta

```java
String sql = """
        INSERT INTO jugadores
        (nombre, apellidos, dorsal, posicion, fecha_nacimiento, cuota, id_equipo)
        VALUES (?, ?, ?, ?, ?, ?, ?)
        """;
try (PreparedStatement ps = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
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
        if (!rs.next()) throw new SQLException("No se pudo recuperar el ID.");
        id = rs.getInt(1);
    }
}
```

[Antes](evidencias/AD-2.f_insert_antes.png) · [Consola](evidencias/AD-2.f_insert_consola.png) · [Después](evidencias/AD-2.f_insert_despues.png)

### Cambio de dorsal

```java
String sql = "UPDATE jugadores SET dorsal = ? WHERE id_jugador = ?";
try (Connection conexion = ConexionBD.conectar();
     PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setInt(1, nuevoDorsal);
    ps.setInt(2, idJugador);
    return ps.executeUpdate();
}
```

[Antes](evidencias/AD-2.f_update_antes.png) · [Consola](evidencias/AD-2.f_update_consola.png) · [Después](evidencias/AD-2.f_update_despues.png)

### Baja con confirmación

```java
String sql = "DELETE FROM jugadores WHERE id_jugador = ?";
try (PreparedStatement ps = conexion.prepareStatement(sql)) {
    ps.setInt(1, idJugador);
    filas = ps.executeUpdate();
}
```

[Antes](evidencias/AD-2.f_delete_antes.png) · [Consola](evidencias/AD-2.f_delete_consola.png) · [Después](evidencias/AD-2.f_delete_despues.png)

## g) De una fila a un objeto

[Equipo](src/modelo/Equipo.java) y [Jugador](src/modelo/Jugador.java) tienen constructor vacío y completo, getters, setters y `toString()`. Las dos consultas que devuelven jugadores reutilizan `mapear(ResultSet)`. Convierto la fecha de texto a `LocalDate` solo si tiene contenido. En la ficha de Carlos se ve «Sin registrar» porque la fecha es nula.

| Tabla | Columna | Clase y atributo | Tipo Java |
|---|---|---|---|
| equipos | id_equipo | Equipo.idEquipo | int |
| equipos | nombre | Equipo.nombre | String |
| equipos | categoria | Equipo.categoria | String |
| equipos | localidad | Equipo.localidad | String |
| equipos | presupuesto | Equipo.presupuesto | double |
| equipos | total_jugadores | Equipo.totalJugadores | int |
| jugadores | id_jugador | Jugador.idJugador | int |
| jugadores | nombre | Jugador.nombre | String |
| jugadores | apellidos | Jugador.apellidos | String |
| jugadores | dorsal | Jugador.dorsal | int |
| jugadores | posicion | Jugador.posicion | String |
| jugadores | fecha_nacimiento | Jugador.fechaNacimiento | LocalDate |
| jugadores | cuota | Jugador.cuota | double |
| jugadores | id_equipo | Jugador.idEquipo | int |

## h) Consultas

La opción 6 ejecuta las consultas de [JugadorDAO](src/dao/JugadorDAO.java). Los resultados de esta prueba se obtuvieron antes de registrar a Alejandro.

| Método | Resultado |
|---|---|
| `listarJugadores()` | Seis objetos Jugador ordenados por ID. |
| `buscarPorEquipo(1)` | Antonio y Pablo ordenados por dorsal. |
| `contarJugadores()` | Devuelve un entero porque COUNT calcula una cantidad, no una ficha. El resultado fue 6. |
| `buscarPorEquipo(999)` | Lista vacía y mensaje «No se encontraron jugadores». |

![Consultas y caso sin resultados](evidencias/AD-2.h_consultas.png)

## i) Cierre de recursos

Fragmento de `listarJugadores()` en [JugadorDAO](src/dao/JugadorDAO.java).

```java
try (Connection conexion = ConexionBD.conectar();
     PreparedStatement ps = conexion.prepareStatement(sql);
     ResultSet rs = ps.executeQuery()) {
    // Cada fila se convierte en un objeto antes de cerrar los recursos.
    while (rs.next()) {
        jugadores.add(mapear(rs));
    }
}
```

Los tres recursos implementan `AutoCloseable`, lo que permite declararlos en el bloque `try`.  
Java cierra primero el resultado, después la sentencia y finalmente la conexión, también si hay una excepción.  
En [DemoRecursos](src/dao/DemoRecursos.java) comprobé que los tres valores de `isClosed()` pasaban de `false` a `true`.  
Con 2.000 usuarios concurrentes, las conexiones olvidadas podrían agotar las disponibles.  
Las siguientes peticiones tendrían que esperar y algunas terminarían por superar el tiempo de espera.

![Estado dentro y fuera del bloque](evidencias/AD-2.i_cierre.png)

## j) Transacciones

[GoleaTransacciones](src/dao/GoleaTransacciones.java) guarda el estado de autocommit y lo desactiva. Inserta al jugador y actualiza el contador del equipo en la misma conexión. Al terminar restaura el estado anterior y comprueba el resultado desde otra conexión.

**Opción 8 · COMMIT**  
Alejandro recibió el ID 8 y el dorsal 18. La plantilla del Écija Balompié pasó de dos a tres jugadores.

![Alta confirmada y contador actualizado](evidencias/AD-2.j_commit.png)

**Opción 9 · ROLLBACK**  
El programa asignó provisionalmente el ID 9 a Sergio y provocó un error antes de actualizar el contador.

![El equipo conserva sus tres jugadores tras el fallo](evidencias/AD-2.j_rollback.png)

Ver un ID generado durante el alta no garantiza que el jugador esté guardado.  
Si hubiera confirmado la primera operación por separado, Sergio aparecería en la plantilla con el contador todavía en tres.  
El rollback deshizo la inserción provisional y respetó el alta anterior de Alejandro.  
Al consultar de nuevo el equipo, seguían figurando Antonio, Pablo y Alejandro, exactamente los tres que indicaba el contador.
