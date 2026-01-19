package model;

/**
 * Entidad "Comercial".
 */
public class Comercial {

    private Integer id;
    private String nombre;
    private String zona;
    private Integer ventas;
    private String tlf;

    public Comercial() {}
    public Comercial (String nombre, String tlf, String zona, Integer ventas) {
        this.nombre = nombre; this.tlf = tlf; this.zona = zona; this.ventas = ventas;
    }
    public Comercial (Integer id, String nombre, String tlf, String zona, Integer ventas) {
        this.id = id; this.nombre = nombre; this.tlf = tlf; this.zona = zona; this.ventas = ventas;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getTlf() { return tlf; }
    public void setTlf(String tlf) { this.tlf = tlf; }

    public String getZona() { return zona; }
    public void setZona(String zona) { this.zona = zona; }

    public Integer getVentas() { return ventas; }
    public void setVentas(Integer ventas) { this.ventas = ventas; }

    @Override public String toString () {
        return "Comercial{id=%d, nombre='%s', tlf='%s', zona='%s', ventas='%d'}".formatted(id, nombre, tlf, zona, ventas);
    }
}
