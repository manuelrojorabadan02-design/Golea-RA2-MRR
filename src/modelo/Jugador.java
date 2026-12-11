package modelo;

import java.time.LocalDate;

public class Jugador {

    // Atributos correspondientes a la tabla jugadores
    private int idJugador;
    private String nombre;
    private String apellidos;
    private int dorsal;
    private String posicion;
    private LocalDate fechaNacimiento;
    private double cuota;
    private int idEquipo;

    // Constructor vacío
    public Jugador() {
    }

    // Constructor con todos los atributos
    public Jugador(int idJugador, String nombre, String apellidos,
                   int dorsal, String posicion,
                   LocalDate fechaNacimiento, double cuota,
                   int idEquipo) {

        this.idJugador = idJugador;
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.dorsal = dorsal;
        this.posicion = posicion;
        this.fechaNacimiento = fechaNacimiento;
        this.cuota = cuota;
        this.idEquipo = idEquipo;
    }

    // Getters y setters
    public int getIdJugador() {
        return idJugador;
    }

    public void setIdJugador(int idJugador) {
        this.idJugador = idJugador;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public int getDorsal() {
        return dorsal;
    }

    public void setDorsal(int dorsal) {
        this.dorsal = dorsal;
    }

    public String getPosicion() {
        return posicion;
    }

    public void setPosicion(String posicion) {
        this.posicion = posicion;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public double getCuota() {
        return cuota;
    }

    public void setCuota(double cuota) {
        this.cuota = cuota;
    }

    public int getIdEquipo() {
        return idEquipo;
    }

    public void setIdEquipo(int idEquipo) {
        this.idEquipo = idEquipo;
    }

    // Mostramos los datos del jugador y controlamos
    // que la fecha de nacimiento pueda estar vacía
    @Override
    public String toString() {

        String fecha = fechaNacimiento == null
                ? "Sin registrar"
                : fechaNacimiento.toString();

        return "ID: " + idJugador
                + " | Jugador: " + nombre + " " + apellidos
                + " | Dorsal: " + dorsal
                + " | Posición: " + posicion
                + " | Nacimiento: " + fecha
                + " | Cuota: " + cuota + " €"
                + " | Equipo: " + idEquipo;
    }
}