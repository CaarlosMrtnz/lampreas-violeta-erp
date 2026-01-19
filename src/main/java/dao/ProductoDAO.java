package dao;

import db.Db;
import model.Producto;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO de la entidad Producto.
 * Encapsula todo el acceso JDBC a la tabla producto.
 */
public class ProductoDAO {

    // ===============================
    // SQL
    // ===============================

    // Insertar SIN ID (para que la BD genere el serial/autoincrement)
    private static final String INSERT_SQL =
            "INSERT INTO producto (nombre, precio) VALUES (?, ?)";

    // Insertar CON ID (para forzar un ID manual)
    private static final String INSERT_SQL_WITH_ID =
            "INSERT INTO producto (id, nombre, precio) VALUES (?, ?, ?)";

    private static final String SELECT_BY_ID_SQL =
            "SELECT id, nombre, precio FROM producto WHERE id = ?";

    private static final String SELECT_ALL_SQL =
            "SELECT id, nombre, precio, activo FROM producto ORDER BY id";

    // Modificar datos
    private static final String UPDATE_SQL =
            "UPDATE producto SET nombre = ?, precio = ? WHERE id = ?";

    // Borrar
    private static final String DELETE_SQL =
            "UPDATE producto SET activo = false WHERE id = ?";

    // Consulta para el Combo (Solo activos)
    private static final String SELECT_ACTIVOS_SQL =
            "SELECT id, nombre, precio, activo FROM producto WHERE activo = true ORDER BY nombre";

    // Buscar por texto (ID o Nombre)
    private static final String SEARCH_SQL = """
            SELECT id, nombre, precio
            FROM producto
            WHERE CAST(id AS TEXT) ILIKE ? 
               OR nombre ILIKE ?
            ORDER BY id
            """;

    // ===============================
    // CRUD
    // ===============================

    public void insert(Producto p) throws SQLException {
        // Lógica para soportar ID manual o automático
        boolean esManual = (p.getId() != null && p.getId() > 0);
        String sql = esManual ? INSERT_SQL_WITH_ID : INSERT_SQL;

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            int i = 1;
            if (esManual) {
                pst.setInt(i++, p.getId());
            }
            pst.setString(i++, p.getNombre());
            pst.setDouble(i++, p.getPrecio());

            pst.executeUpdate();

            // Si fue automático, recuperamos el ID generado
            if (!esManual) {
                try (ResultSet rs = pst.getGeneratedKeys()) {
                    if (rs.next()) {
                        p.setId(rs.getInt(1));
                    }
                }
            }
        }
    }

    public void update(Producto p) throws SQLException {
        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(UPDATE_SQL)) {

            pst.setString(1, p.getNombre());
            pst.setDouble(2, p.getPrecio());
            pst.setInt(3, p.getId()); // ID para el WHERE

            pst.executeUpdate();
        }
    }

    // Este método devuelve SOLO los productos que se pueden vender
    public List<Producto> findActivos() throws SQLException {

        List<Producto> out = new ArrayList<>();
        String sql = "SELECT id, nombre, precio, activo FROM producto WHERE activo = true ORDER BY nombre";

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                // Asegúrate de usar el constructor correcto o el mapeador
                Producto p = new Producto(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getDouble("precio"),
                        rs.getBoolean("activo")
                );
                out.add(p);
            }
        }
        return out;
    }

    public void delete(int id) throws SQLException {
        // Elimina el producto por su ID.
        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(DELETE_SQL)) {

            pst.setInt(1, id);
            pst.executeUpdate();
        }
    }

    // ===============================
    // CONSULTAS
    // ===============================

    public Producto findById(int id) throws SQLException {
        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(SELECT_BY_ID_SQL)) {

            pst.setInt(1, id);

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    public List<Producto> findAll() throws SQLException {
        List<Producto> out = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = pst.executeQuery()) {

            while (rs.next()) {
                out.add(mapRow(rs));
            }
        }
        return out;
    }

    public List<Producto> search(String filtro) throws SQLException {
        // Busca pedidos donde el ID del pedido o el ID del cliente coincidan parcialmente con el texto.
        List<Producto> out = new ArrayList<>();
        String patron = "%" + filtro + "%";

        try (Connection con = Db.getConnection();
             PreparedStatement pst = con.prepareStatement(SEARCH_SQL)) {

            pst.setString(1, patron);
            pst.setString(2, patron);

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

    private Producto mapRow(ResultSet rs) throws SQLException {
        return new Producto(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getDouble("precio"),
                rs.getBoolean("activo")
        );
    }
}