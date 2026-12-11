-- Ejecutar solo en una base de prueba vacía, separada de golea.db.
CREATE TABLE equipos (
    id_equipo INTEGER PRIMARY KEY,
    nombre VARCHAR(80) NOT NULL,
    categoria VARCHAR(30) NOT NULL,
    localidad VARCHAR(60) NOT NULL,
    presupuesto DECIMAL(12,2) NOT NULL
);
INSERT INTO equipos VALUES
(1, 'Écija Balompié', 'Senior', 'Écija', 15000),
(2, 'Golea FC', 'Juvenil', 'Écija', 8500),
(3, 'Palma del Río CF', 'Cadete', 'Palma del Río', 6200),
(4, 'Fuente Palmera CF', 'Infantil', 'Fuente Palmera', 4500);
-- Ejecutar solo la consulta que corresponda.
-- SQLite
-- SELECT *, sqlite_version() AS version_sqlite FROM equipos;
-- MariaDB
-- SELECT *, VERSION() AS version_mariadb, CURRENT_USER() AS usuario_actual FROM equipos;
