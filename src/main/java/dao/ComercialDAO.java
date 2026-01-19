package dao;

import db.Db;
import model.Comercial;

import java.sql.*;
// Imports necesarios para el uso del API JDBC de Java (Connection, Statement, ResultSet...).

import java.util.ArrayList;
import java.util.List;
// Usamos listas dinámicas para devolver colecciones de comerciales.

public class ComercialDAO {
    // Clase DAO que contiene la lógica de acceso a datos para la entidad Comercial.
    // Todo lo relacionado con INSERT, SELECT, UPDATE y DELETE de comerciales se pone aquí.

    // ----------------------------------------------------------
    // SENTENCIAS SQL PREPARADAS COMO CONSTANTES
    // ----------------------------------------------------------

    // Consulta SQL para insertar un comercial.
    // El ID se omite para que sea autoincremental.
    private static final String INSERT_SQL = """
        INSERT INTO comercial (nombre, tlf, zona, ventas) 
        VALUES (?, ?, ?, ?)
        """;

    // Consulta SQL para insertar un comercial.
    // El ID no se omite para permitir ponerlo manual.
    private static final String INSERT_SQL_WITH_ID = """
        INSERT INTO comercial (id, nombre, tlf, zona, ventas) 
        VALUES (?, ?, ?, ?, ?)
        """;

    // Consulta SQL para buscar un comercial por su ID.
    private static final String SELECT_BY_ID_SQL = """
        SELECT id, nombre, tlf, zona, ventas
        FROM comercial 
        WHERE id = ?
        """;

    // Consulta SQL para obtener todos los comerciales ordenados por id.
    private static final String SELECT_ALL_SQL = """
        SELECT id, nombre, tlf, zona, ventas
        FROM comercial 
        ORDER BY id
        """;

    // Consulta SQL para buscar comerciales filtrando por varios campos.
    // Se añade el casteo de ventas a TEXT para permitir búsqueda parcial con ILIKE.
    private static final String SEARCH_SQL = """
        SELECT id, nombre, tlf, zona, ventas
        FROM comercial
        WHERE CAST(id AS TEXT) ILIKE ? 
            AND nombre ILIKE ?  
            AND zona ILIKE ?
            AND CAST(ventas AS TEXT) ILIKE ?
            AND tlf ILIKE ?
        ORDER BY id                    
        """;

    // Consulta para borrar un comercial por ID.
    private static final String DELETE_SQL = """
        DELETE FROM comercial
        WHERE id = ?
        """;

    // Consulta para actualizar los datos del comercial (zona, ventas y tlf).
    private static final String UPDATE_SQL = """
        UPDATE comercial
        SET tlf = ?, zona = ?, ventas = ?
        WHERE id = ?
        """;

    // ----------------------------------------------------------
    // MÉTODO: INSERTAR UN COMERCIAL
    // ----------------------------------------------------------

    public void insert(Comercial c) throws SQLException {
        // Método público que inserta un comercial en la base de datos.
        // Recibe un objeto Comercial y lanza SQLException si algo sale mal.

        String sql;
        boolean esManual = (c.getId() != null && c.getId() > 0);

        // 1. Decidimos qué SQL usar
        if (esManual) {
            sql = INSERT_SQL_WITH_ID;
        } else {
            sql = INSERT_SQL;
        }

        // try-with-resources: la conexión y el PreparedStatement se cerrarán automáticamente.
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {

            // Usamos RETURN_GENERATED_KEYS para poder recuperar el ID si la BBDD lo genera automáticamente.

            // 2. Rellenamos los huecos (?) dependiendo de si hay ID o no
            int i = 1; // Índice para los parámetros del PreparedStatement
            if (esManual) {
                ps.setInt(i++, c.getId()); // Si es manual, el primer ? es el ID. Incrementamos i.
            }

            // Campos comunes
            ps.setString(i++, c.getNombre());
            ps.setString(i++, c.getTlf());
            ps.setString(i++, c.getZona());
            ps.setInt(i++, c.getVentas());

            ps.executeUpdate();
            // Ejecutamos la inserción.

            // 3. Solo si era AUTOMÁTICO recuperamos el ID generado
            if (!esManual) {
                // Usamos RETURN_GENERATED_KEYS para recuperar el ID autonumérico.
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        c.setId(rs.getInt(1)); // Actualizamos el objeto en Java
                    }
                }
            }
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: BUSCAR COMERCIAL POR ID
    // ----------------------------------------------------------

    public Comercial findById(int id) throws SQLException {
        // Devuelve el Comercial cuyo id coincida con el parámetro.
        // Si no existe, devuelve null.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_BY_ID_SQL)) {

            ps.setInt(1, id); // Asignamos el ID al primer parámetro ?

            try (ResultSet rs = ps.executeQuery()) {
                // Ejecutamos la consulta y obtenemos el puntero de resultados.
                if (rs.next()) {
                    return mapRow(rs); // Si hay fila, la convertimos a objeto y retornamos.
                }
                return null; // Si no hay resultados.
            }
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: LISTAR TODOS LOS COMERCIALES
    // ----------------------------------------------------------

    public List<Comercial> findAll() throws SQLException {
        // Devuelve una lista con todos los comerciales de la tabla.
        // Nunca devuelve null; si no hay datos, devuelve lista vacía.

        List<Comercial> out = new ArrayList<>();

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SELECT_ALL_SQL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                // Recorremos todas las filas resultantes y las añadimos a la lista.
                out.add(mapRow(rs));
            }
        }
        return out;
    }

    // ----------------------------------------------------------
    // MÉTODO: BUSCAR COMERCIALES CON FILTRO
    // ----------------------------------------------------------

    public List<Comercial> search(Comercial comercial) throws SQLException {
        // Preparamos los patrones de búsqueda. Si el campo es null, usamos "%%" para traer todo.
        String id = (comercial.getId() == null) ? "%%" : "%" + comercial.getId() + "%";
        String nombre = (comercial.getNombre() == null) ? "%%" : "%" + comercial.getNombre() + "%";
        String zona = (comercial.getZona() == null) ? "%%" : "%" + comercial.getZona() + "%";
        String ventas = (comercial.getVentas() == null) ? "%%" : "%" + comercial.getVentas() + "%";
        String tlf = (comercial.getTlf() == null) ? "%%" : "%" + comercial.getTlf() + "%";

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(SEARCH_SQL)) {

            // Asignamos los patrones a cada interrogante de la query SEARCH_SQL
            ps.setString(1, id);
            ps.setString(2, nombre);
            ps.setString(3, zona);
            ps.setString(4, ventas);
            ps.setString(5, tlf);

            List<Comercial> out = new ArrayList<>();

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Convertimos cada fila encontrada en un objeto y lo sumamos a la lista.
                    out.add(mapRow(rs));
                }
            }
            return out;
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: ELIMINAR COMERCIAL POR ID
    // ----------------------------------------------------------

    public int deleteById(int id) throws SQLException {
        // Elimina el comercial con el ID indicado.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(DELETE_SQL)) {

            ps.setInt(1, id);

            return ps.executeUpdate();
            // Devuelve el número de filas afectadas (1 si se borró, 0 si no existía).
        }
    }

    // ----------------------------------------------------------
    // MÉTODO: ACTUALIZAR COMERCIAL
    // ----------------------------------------------------------

    public int update(Comercial comercial) throws SQLException {
        // Actualiza la zona, ventas y teléfono del comercial indicado por su ID.

        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(UPDATE_SQL)) {

            // Asignamos los nuevos valores a los parámetros.
            ps.setString(1, comercial.getTlf());
            ps.setString(2, comercial.getZona());
            ps.setInt(3, comercial.getVentas());
            ps.setInt(4, comercial.getId()); // El ID va en el WHERE

            return ps.executeUpdate();
            // Ejecutamos y retornamos cuántas filas se han modificado.
        }
    }

    // ===============================
    // MAPEADOR
    // ===============================

    // Método privado que convierte una fila de ResultSet en un objeto Comercial.
    private Comercial mapRow(ResultSet rs) throws SQLException {
        // Extraemos los datos de las columnas y creamos la instancia.
        return new Comercial(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("tlf"),
                rs.getString("zona"),
                rs.getInt("ventas")

        );
    }
}