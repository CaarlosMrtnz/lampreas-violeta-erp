package dao;

import db.Db;
// Clase de acceso a la conexión de base de datos.

import model.DetallePedido;
// Clase modelo que representa una fila de la tabla intermedia (línea de pedido).

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
// Herramientas JDBC y colecciones.

/**
 * DAO de DetallePedido.
 * Tabla intermedia N:M entre Pedido y Producto.
 * Clave Primaria Compuesta: (pedido_id, producto_id).
 */
public class DetallePedidoDAO {

    // ===============================
    // SQL
    // ===============================

    private static final String INSERT_SQL = """
            INSERT INTO detalle_pedido (pedido_id, producto_id, cantidad, precio_unit)
            VALUES (?, ?, ?, ?)
            """;

    private static final String SELECT_ALL_SQL = """
            SELECT pedido_id, producto_id, cantidad, precio_unit
            FROM detalle_pedido
            ORDER BY pedido_id, producto_id
            """;

    private static final String SELECT_BY_PEDIDO_SQL = """
            SELECT pedido_id, producto_id, cantidad, precio_unit
            FROM detalle_pedido
            WHERE pedido_id = ?
            ORDER BY producto_id
            """;

    // Actualiza cantidad y precio de un producto específico en un pedido
    private static final String UPDATE_SQL = """
            UPDATE detalle_pedido
            SET cantidad = ?, precio_unit = ?
            WHERE pedido_id = ? AND producto_id = ?
            """;

    // Borra una línea específica (un producto de un pedido)
    private static final String DELETE_ONE_SQL = """
            DELETE FROM detalle_pedido
            WHERE pedido_id = ? AND producto_id = ?
            """;

    // Borra TODAS las líneas de un pedido (Útil para borrar pedido completo en cascada manual)
    private static final String DELETE_ALL_BY_PEDIDO_SQL = """
            DELETE FROM detalle_pedido
            WHERE pedido_id = ?
            """;

    // ===============================
    // CRUD
    // ===============================

    public void insert(DetallePedido dp) throws SQLException {
        // Inserta una nueva línea de pedido. Requiere que existan previamente el Pedido y el Producto.

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(INSERT_SQL)) {

            // Asignamos los valores de la clave compuesta y los datos
            pst.setInt(1, dp.getPedidoId());
            pst.setInt(2, dp.getProductoId());
            pst.setInt(3, dp.getCantidad());
            pst.setDouble(4, dp.getPrecioUnit());

            pst.executeUpdate();
            // Ejecutamos la inserción. No recuperamos claves generadas porque es clave compuesta manual.
        }
    }

    public void update(DetallePedido dp) throws SQLException {
        // Actualiza los datos (cantidad/precio) de una línea existente identificada por pedido_id + producto_id.

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(UPDATE_SQL)) {

            // IMPORTANTE: El orden de los interrogantes (?) en el SQL es vital.
            // Primero los campos del SET:
            pst.setInt(1, dp.getCantidad());
            pst.setDouble(2, dp.getPrecioUnit());

            // Después los campos del WHERE (Clave primaria compuesta):
            pst.setInt(3, dp.getPedidoId());
            pst.setInt(4, dp.getProductoId());

            pst.executeUpdate();
        }
    }

    /**
     * Borra una línea concreta (un producto dentro de un pedido).
     */
    public void delete(int pedidoId, int productoId) throws SQLException {
        // Elimina una relación específica N:M.

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(DELETE_ONE_SQL)) {

            // Necesitamos ambas IDs para identificar la fila única a borrar.
            pst.setInt(1, pedidoId);
            pst.setInt(2, productoId);

            pst.executeUpdate();
        }
    }

    /**
     * Borra todas las líneas asociadas a un pedido.
     * Úsalo antes de borrar un Pedido si no tienes ON DELETE CASCADE en la BD.
     */
    public void deleteByPedidoId(int pedidoId) throws SQLException {
        // Borrado masivo de líneas para un mismo pedido.

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(DELETE_ALL_BY_PEDIDO_SQL)) {

            pst.setInt(1, pedidoId);
            pst.executeUpdate();
            // Borra todas las filas que coincidan con ese pedido_id.
        }
    }

    // ===============================
    // CONSULTAS
    // ===============================

    public List<DetallePedido> findAll() throws SQLException {
        // Obtiene todas las líneas de pedido existentes en la base de datos.

        List<DetallePedido> out = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                out.add(mapRow(rs));
            }
        }
        return out;
    }

    public List<DetallePedido> findByPedidoId(int pedidoId) throws SQLException {
        // Obtiene todas las líneas (productos) asociadas a un pedido concreto.
        // Es la consulta más habitual para mostrar el "carrito" o factura.

        List<DetallePedido> out = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(SELECT_BY_PEDIDO_SQL)) {

            pst.setInt(1, pedidoId); // Filtramos por el ID del pedido cabecera.

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    out.add(mapRow(rs));
                }
            }
        }
        return out;
    }

    // ===============================
    // MAPEADOR
    // ===============================

    private DetallePedido mapRow(ResultSet rs) throws SQLException {
        // Convierte la fila actual del ResultSet en un objeto Java.
        return new DetallePedido(
                rs.getInt("pedido_id"),
                rs.getInt("producto_id"),
                rs.getInt("cantidad"),
                rs.getDouble("precio_unit")
        );
    }
}