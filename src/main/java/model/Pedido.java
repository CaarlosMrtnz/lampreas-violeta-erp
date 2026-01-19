package model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Pedido realizado por un cliente (FK cliente_id).
 * Relación N:M con Producto -> lista de DetallePedido.
 */
public class Pedido {
    private Integer id;                // PK
    private Integer clienteId;         // FK a Cliente (lado N de 1:N)
    @JsonFormat(shape = JsonFormat.Shape.STRING, pattern = "yyyy-MM-dd")
    private LocalDate fecha;

    // N:M mediante filas en la tabla detalle_pedido
    private List<DetallePedido> lineas = new ArrayList<>();

    public Pedido() {}
    public Pedido(Integer id, Integer clienteId, LocalDate fecha) {
        this.id = id; this.clienteId = clienteId; this.fecha = fecha;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Integer getClienteId() { return clienteId; }
    public void setClienteId(Integer clienteId) { this.clienteId = clienteId; }

    public LocalDate getFecha() { return fecha; }
    public void setFecha(LocalDate fecha) { this.fecha = fecha; }

    public List<DetallePedido> getLineas() { return lineas; }
    public void setLineas(List<DetallePedido> lineas) { this.lineas = lineas; }

    // Get y Set para poder exportar a JSON
    @JsonProperty("fecha")
    public String getFechaJSON() {
        return (fecha != null) ? fecha.toString() : null;
    }

    @JsonProperty("fecha")
    public void setFechaJSON(String fechaTexto) {
        if (fechaTexto != null) {
            this.fecha = LocalDate.parse(fechaTexto);
        }
    }

    /* public double getTotal() {
        return lineas.stream().mapToDouble(DetallePedido::getImporte).sum();
    } */

    @Override public String toString() {
        return "Pedido{id=%d, clienteId=%d, fecha=%s}"
                .formatted(id, clienteId, fecha);
    }
}
