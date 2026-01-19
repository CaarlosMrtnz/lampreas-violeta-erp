package model;

/**
 * Entidad "Repartidor".
 */
public class Repartidor {

    private Integer id;
    private String nombre;
    private String tlf;
    private String vehiculo;

    public Repartidor () {}
    // Constructor necesario para crear un Repartidor con id generado por la BD
    public Repartidor (String nombre, String tlf, String vehiculo) {
        this.nombre = nombre; this.tlf = tlf; this.vehiculo = vehiculo;
    }
    // Constructor necesario para actualizar un Repartidor
    public Repartidor (Integer id, String tlf, String vehiculo) {
        this.id = id; this.tlf = tlf; this.vehiculo = vehiculo;
    }
    public Repartidor (Integer id, String nombre, String tlf, String vehiculo) {
        this.id = id; this.nombre = nombre; this.tlf = tlf; this.vehiculo = vehiculo;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getTlf() { return tlf; }
    public void setTlf(String tlf) { this.tlf = tlf; }

    public String getVehiculo() { return vehiculo; }
    public void setVehiculo(String vehiculo) { this.vehiculo = vehiculo; }

    @Override
    public String toString() {
        return "Repartidor{id='%d', nombre='%s', tlf='%s', vehiculo='%s'}".formatted(id, nombre, tlf, vehiculo);
    }
}
