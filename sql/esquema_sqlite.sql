-- Tabla de equipos
CREATE TABLE IF NOT EXISTS equipos (
                                       id_equipo INTEGER PRIMARY KEY AUTOINCREMENT,
                                       nombre TEXT NOT NULL UNIQUE,
                                       categoria TEXT NOT NULL,
                                       localidad TEXT NOT NULL,
                                       presupuesto REAL NOT NULL CHECK (presupuesto >= 0),
    total_jugadores INTEGER NOT NULL DEFAULT 0
    CHECK (total_jugadores >= 0)
    );

-- Tabla de jugadores
CREATE TABLE IF NOT EXISTS jugadores (
                                         id_jugador INTEGER PRIMARY KEY AUTOINCREMENT,
                                         nombre TEXT NOT NULL,
                                         apellidos TEXT NOT NULL,
                                         dorsal INTEGER NOT NULL CHECK (dorsal BETWEEN 1 AND 99),
    posicion TEXT NOT NULL,
    fecha_nacimiento TEXT,
    cuota REAL NOT NULL DEFAULT 0 CHECK (cuota >= 0),
    id_equipo INTEGER NOT NULL,

    FOREIGN KEY (id_equipo)
    REFERENCES equipos(id_equipo)
    ON DELETE RESTRICT,

    UNIQUE (id_equipo, dorsal)
    );