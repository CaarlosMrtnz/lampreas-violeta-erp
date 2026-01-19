package dao;

import db.Db;
// Clase de utilidad para conectar con la base de datos.

import model.Pedido;
// Entidad que representa la cabecera de un pedido.

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
// Imports estándar de JDBC y colecciones Java.

public class PedidoDAO {
    // Clase DAO que gestiona la persistencia de los Pedidos.
    // Encapsula todas las operaciones SQL contra la tabla 'pedido'.

    // ===============================
    // SQL
    // ===============================

    // Insertar Manual (ID, Cliente, Fecha)
    private static final String INSERT_MANUAL =
            "INSERT INTO pedido (id, cliente_id, fecha) VALUES (?, ?, ?)";

    // Insertar Auto (Cliente, Fecha)
    private static final String INSERT_AUTO =
            "INSERT INTO pedido (cliente_id, fecha) VALUES (?, ?)";

    // Actualizar (Cliente, Fecha, ID para el WHERE)
    private static final String UPDATE_SQL =
            "UPDATE pedido SET cliente_id = ?, fecha = ? WHERE id = ?";

    private static final String SELECT_BY_ID =
            "SELECT * FROM pedido WHERE id = ?";
    // Consulta para recuperar un pedido único por su PK.

    private static final String SELECT_ALL = "SELECT * FROM pedido ORDER BY id";
    // Consulta para listar todos los pedidos ordenados.

    private static final String DELETE_SQL = "DELETE FROM pedido WHERE id = ?";
    // Consulta para eliminar un pedido. Cuidado: puede fallar si tiene líneas en detalle_pedido (FK).

    // Búsqueda
    private static final String SEARCH_SQL =
            "SELECT * FROM pedido WHERE CAST(id AS TEXT) ILIKE ? OR CAST(cliente_id AS TEXT) ILIKE ?";
    // Búsqueda flexible. Casteamos los IDs numéricos a TEXT para poder usar ILIKE (patrones de texto).

    // ===============================
    // CRUD
    // ===============================

    public void insert(Pedido p) throws SQLException {
        // Inserta un pedido. Maneja la lógica dual: con ID manual o autoincremental.

        // Detectar si metiste ID manual o no
        boolean esManual = (p.getId() != null && p.getId() > 0);
        String sql = esManual ? INSERT_MANUAL : INSERT_AUTO;

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Usamos RETURN_GENERATED_KEYS por si es inserción automática.

            int i = 1; // Índice dinámico para los parámetros
            if (esManual) ps.setInt(i++, p.getId());

            ps.setInt(i++, p.getClienteId());

            // Conversión importante: LocalDate (Java) -> java.sql.Date (JDBC)
            ps.setDate(i++, Date.valueOf(p.getFecha()));

            ps.executeUpdate();

            // Si fue automático, recuperamos la clave generada
            if (!esManual) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) p.setId(rs.getInt(1));
                }
            }
        }
    }

    public void update(Pedido p) throws SQLException {
        // Modifica los datos de un pedido existente.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            // Orden exacto de los interrogantes:
            ps.setInt(1, p.getClienteId());
            ps.setDate(2, Date.valueOf(p.getFecha())); // Conversión LocalDate -> SQL Date
            ps.setInt(3, p.getId());

            ps.executeUpdate();
        }
    }

    public void deleteById(int id) throws SQLException {
        // Elimina el pedido por su ID.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Pedido> findAll() throws SQLException {
        // Recupera la lista completa de pedidos.

        List<Pedido> lista = new ArrayList<>();
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) lista.add(mapRow(rs));
        }
        return lista;
    }

    public Pedido findById(int id) throws SQLException {
        // Busca un pedido específico. Retorna null si no existe.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public List<Pedido> search(String texto) throws SQLException {
        // Busca pedidos donde el ID del pedido o el ID del cliente coincidan parcialmente con el texto.

        List<Pedido> lista = new ArrayList<>();
        String patron = "%" + texto + "%"; // Comodines para búsqueda parcial

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_SQL)) {

            ps.setString(1, patron);
            ps.setString(2, patron);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapRow(rs));
            }
        }
        return lista;
    }

    private Pedido mapRow(ResultSet rs) throws SQLException {
        // Mapea la fila SQL a objeto Java.

        return new Pedido(
                rs.getInt("id"),
                rs.getInt("cliente_id"),
                // Conversión importante: java.sql.Date (JDBC) -> LocalDate (Java 8+)
                rs.getDate("fecha").toLocalDate()
        );
    }
}