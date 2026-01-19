package dao;

import db.Db;
import model.Comercial;
import model.Repartidor;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class RepartidorDAO {
    // Clase DAO que contiene la lógica de acceso a datos para la entidad Repartidor.
    // Todo lo relacionado con INSERT, SELECT, UPDATE y DELETE de repartidores se pone aquí.

    // ----------------------------------------------------------
    // SENTENCIAS SQL PREPARADAS COMO CONSTANTES
    // ----------------------------------------------------------

    // Consulta SQL para insertar un repartidor.
    // El ID se omite para que sea autoincremental.
    private static final String INSERT_SQL = """
        INSERT INTO repartidor (nombre, tlf, vehiculo) 
        VALUES (?, ?, ?)
        """;

    // Consulta SQL para insertar un comercial.
    // El ID no se omite para permitir ponerlo manual.
    private static final String INSERT_SQL_WITH_ID = """
        INSERT INTO repartidor (id, nombre, tlf, vehiculo) 
        VALUES (?, ?, ?, ?)
        """;

    // Consulta SQL para buscar un repartidor por su ID.
    private static final String SELECT_BY_ID_SQL = """
        SELECT id, nombre, tlf, vehiculo 
        FROM repartidor 
        WHERE id = ?
        """;

    // Consulta SQL para obtener todos los repartidores ordenados por id.
    private static final String SELECT_ALL_SQL = """
        SELECT id, nombre, tlf, vehiculo 
        FROM repartidor 
        ORDER BY id
        """;

    // Consulta SQL para buscar repartidores filtrando por varios campos.
    private static final String SEARCH_SQL = """
        SELECT id, nombre, tlf, vehiculo
        FROM repartidor
        WHERE CAST(id AS TEXT) ILIKE ? 
            AND nombre ILIKE ?  
            AND tlf ILIKE ?
            AND vehiculo ILIKE ?
        ORDER BY id                    
        """;

    // Consulta para borrar un repartidor por ID.
    private static final String DELETE_SQL = """
        DELETE FROM repartidor
        WHERE id = ?
        """;

    // Consulta para actualizar los datos del repartidor (tlf y vehiculo).
    private static final String UPDATE_SQL = """
        UPDATE repartidor
        SET tlf = ?, vehiculo = ?
        WHERE id = ?
        """;

    // ----------------------------------------------------------
    // MÉTODO: INSERTAR UN REPARTIDOR
    // ----------------------------------------------------------

    public void insert(Repartidor r) throws SQLException {
        // Método público que inserta un repartidor en la base de datos.
        // Recibe un objeto Repartidor y lanza SQLException si algo sale mal.

        String sql;
        boolean esManual = (r.getId() != null && r.getId() > 0);

        // 1. Decidimos qué SQL usar
        if (esManual) {
            sql = INSERT_SQL_WITH_ID;
        } else {
            sql = INSERT_SQL;
        }

        // try-with-resources: la conexión y el PreparedStatement se cerrarán automáticamente.
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            // 2. Rellenamos los huecos (?) dependiendo de si hay ID o no
            int i = 1;
            if (esManual) {
                ps.setInt(i++, r.getId());
            }

            // Campos comunes
            ps.setString(i++, r.getNombre());
            ps.setString(i++, r.getTlf());
            ps.setString(i++, r.getVehiculo());

            ps.executeUpdate();

            // 3. Solo si era AUTOMÁTICO recuperamos el ID generado
            if (!esManual) {
                // Usamos RETURN_GENERATED_KEYS para recuperar el ID autonumérico.
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        r.setId(rs.getInt(1)); // Actualizamos el objeto en Java
                    }
                }
            }
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: BUSCAR REPARTIDOR POR ID
    // ----------------------------------------------------------

    public Repartidor findById(int id) throws SQLException {
        // Devuelve el Repartidor cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
                return null;
            }
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: LISTAR TODOS LOS REPARTIDORES
    // ----------------------------------------------------------

    public List<Repartidor> findAll() throws SQLException {
        // Devuelve una lista con todos los repartidores de la tabla.
        // Nunca devuelve null; si no hay datos, devuelve lista vacía.

        List<Repartidor> out = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                out.add(mapRow(rs));
            }
        }
        return out;
    }

    // ----------------------------------------------------------
    // MÉTODO: BUSCAR REPARTIDORES CON FILTRO
    // ----------------------------------------------------------

    public List<Repartidor> search(Repartidor repartidor) throws SQLException {
        // Preparamos los patrones de búsqueda. Si el campo es null, usamos "%%" para traer todo.
        String id = (repartidor.getId() == null) ? "%%" : "%" + repartidor.getId() + "%";
        String nombre = (repartidor.getNombre() == null) ? "%%" : "%" + repartidor.getNombre() + "%";
        String tlf = (repartidor.getTlf() == null) ? "%%" : "%" + repartidor.getTlf() + "%";
        String vehiculo = (repartidor.getVehiculo() == null) ? "%%" : "%" + repartidor.getVehiculo() + "%";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_SQL)) {

            ps.setString(1, id);
            ps.setString(2, nombre);
            ps.setString(3, tlf);
            ps.setString(4, vehiculo);

            List<Repartidor> out = new ArrayList<>();

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    out.add(mapRow(rs));
                }
            }
            return out;
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: ELIMINAR REPARTIDOR POR ID
    // ----------------------------------------------------------

    public int deleteById(int id) throws SQLException {
        // Elimina el repartidor con el ID indicado.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, id);
            return ps.executeUpdate();
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: ACTUALIZAR REPARTIDOR
    // ----------------------------------------------------------

    public int update(Repartidor repartidor) throws SQLException {
        // Actualiza el teléfono y el vehículo del repartidor indicado por su ID.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            ps.setString(1, repartidor.getTlf());
            ps.setString(2, repartidor.getVehiculo());
            ps.setInt(3, repartidor.getId());

            return ps.executeUpdate();
        }
    }

    // ===============================
    // MAPEADOR
    // ===============================

    // Método privado que convierte una fila de ResultSet en un objeto Repartidor.
    private Repartidor mapRow(ResultSet rs) throws SQLException {
        return new Repartidor(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("tlf"),
                rs.getString("vehiculo")
        );
    }
}