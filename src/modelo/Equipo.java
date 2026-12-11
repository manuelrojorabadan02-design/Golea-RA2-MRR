package modelo;

public class Equipo {

    // Atributos correspondientes a la tabla equipos
    private int idEquipo;
    private String nombre;
    private String categoria;
    private String localidad;
    private double presupuesto;
    private int totalJugadores;

    // Constructor vacío
    public Equipo() {
    }

    // Constructor con todos los atributos
    public Equipo(int idEquipo, String nombre, String categoria,
                  String localidad, double presupuesto,
                  int totalJugadores) {

        this.idEquipo = idEquipo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.localidad = localidad;
        this.presupuesto = presupuesto;
        this.totalJugadores = totalJugadores;
    }

    // Getters y setters
    public int getIdEquipo() {
        return idEquipo;
    }

    public void setIdEquipo(int idEquipo) {
        this.idEquipo = idEquipo;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getCategoria() {
        return categoria;
    }

    public void setCategoria(String categoria) {
        this.categoria = categoria;
    }

    public String getLocalidad() {
        return localidad;
    }

    public void setLocalidad(String localidad) {
        this.localidad = localidad;
    }

    public double getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(double presupuesto) {
        this.presupuesto = presupuesto;
    }

    public int getTotalJugadores() {
        return totalJugadores;
    }

    public void setTotalJugadores(int totalJugadores) {
        this.totalJugadores = totalJugadores;
    }

    // Mostramos la información del equipo
    @Override
    public String toString() {
        return "ID: " + idEquipo
                + " | Equipo: " + nombre
                + " | Categoría: " + categoria
                + " | Localidad: " + localidad
                + " | Presupuesto: " + presupuesto + " €"
                + " | Jugadores: " + totalJugadores;
    }
}