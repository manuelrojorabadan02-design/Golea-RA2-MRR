-- Equipos iniciales
INSERT INTO equipos
(id_equipo, nombre, categoria, localidad, presupuesto, total_jugadores)
VALUES
    (1, 'Écija Balompié', 'Senior', 'Écija', 15000, 2),
    (2, 'Golea FC', 'Juvenil', 'Écija', 8500, 2),
    (3, 'Palma del Río CF', 'Cadete', 'Palma del Río', 6200, 2);

-- Jugadores iniciales
INSERT INTO jugadores
(nombre, apellidos, dorsal, posicion, fecha_nacimiento, cuota, id_equipo)
VALUES
    ('Antonio', 'García López', 1, 'Portero', '2001-03-15', 35, 1),
    ('Pablo', 'Martín Ruiz', 9, 'Delantero', '2002-06-20', 35, 1),
    ('Adrián', 'Sánchez Díaz', 10, 'Centrocampista', '2008-09-12', 25, 2),
    ('Daniel', 'Romero Pérez', 4, 'Defensa', '2009-01-18', 25, 2),
    ('Álvaro', 'Fernández Gil', 7, 'Extremo', '2011-04-22', 20, 3),
    ('Carlos', 'Moreno Jiménez', 5, 'Defensa', NULL, 20, 3);