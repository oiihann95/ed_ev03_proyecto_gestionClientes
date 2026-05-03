package org.cuatrovientos.ed;

import org.cuatrovientos.ed.*;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class GestorDatosBD extends GestorDatos implements IBD {

    private static final String URL_BD = "jdbc:sqlite:bdCliente.db";

    private static final String TABLA = "Clientes";

    private Connection conexion;

    public GestorDatosBD() {
        if (conectar()) {
            crearTablasSiNoExisten();
        }
    }

    @Override
    public boolean conectar() {
        try {
            Class.forName("org.sqlite.JDBC");
            conexion = DriverManager.getConnection(URL_BD);
            conexion.setAutoCommit(true);
            System.out.println("[BD] Conexión a SQLite establecida correctamente.");
            return true;
        } catch (ClassNotFoundException e) {
            System.err.println("[BD] Driver SQLite no encontrado. Añade sqlite-jdbc al classpath.");
            return false;
        } catch (SQLException e) {
            System.err.println("[BD] Error al conectar con la base de datos: " + e.getMessage());
            return false;
        }
    }

    @Override
    public void cerrarConexion() {
        if (conexion != null) {
            try {
                conexion.close();
                System.out.println("[BD] Conexión cerrada correctamente.");
            } catch (SQLException e) {
                System.err.println("[BD] Error al cerrar la conexión: " + e.getMessage());
            }
        }
    }

    @Override
    public Connection getConexion() {
        return conexion;
    }

    private void crearTablasSiNoExisten() {
        String sql = "CREATE TABLE IF NOT EXISTS " + TABLA + " ("
                + "id       INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "nombre   TEXT    NOT NULL, "
                + "direccion TEXT   NOT NULL"
                + ");";
        try (Statement stmt = conexion.createStatement()) {
            stmt.execute(sql);
            System.out.println("[BD] Tabla '" + TABLA + "' verificada/creada.");
        } catch (SQLException e) {
            System.err.println("[BD] Error al crear la tabla: " + e.getMessage());
        }
    }
    @Override
    public boolean insertar(Cliente cliente) {
        String sql = "INSERT INTO " + TABLA + " (nombre, direccion) VALUES (?, ?)";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, cliente.getNombre());
            pstmt.setString(2, cliente.getDireccion());
            int filasAfectadas = pstmt.executeUpdate();

            if (filasAfectadas > 0) {
                try (ResultSet rs = pstmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        cliente.setId(rs.getInt(1));
                    }
                }
                System.out.println("[BD] Cliente insertado: " + cliente);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al insertar cliente: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean borrar(int id) {
        String sql = "DELETE FROM " + TABLA + " WHERE id = ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("[BD] Cliente con id=" + id + " eliminado.");
                return true;
            } else {
                System.out.println("[BD] No se encontró cliente con id=" + id + " para eliminar.");
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al borrar cliente: " + e.getMessage());
        }
        return false;
    }

    @Override
    public boolean actualizar(Cliente cliente) {
        String sql = "UPDATE " + TABLA + " SET nombre = ?, direccion = ? WHERE id = ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, cliente.getNombre());
            pstmt.setString(2, cliente.getDireccion());
            pstmt.setInt(3, cliente.getId());
            int filasAfectadas = pstmt.executeUpdate();
            if (filasAfectadas > 0) {
                System.out.println("[BD] Cliente actualizado: " + cliente);
                return true;
            } else {
                System.out.println("[BD] No se encontró cliente con id=" + cliente.getId() + " para actualizar.");
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al actualizar cliente: " + e.getMessage());
        }
        return false;
    }

    @Override
    public Cliente buscar(int id) {
        String sql = "SELECT id, nombre, direccion FROM " + TABLA + " WHERE id = ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return mapearCliente(rs);
                }
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al buscar cliente con id=" + id + ": " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Cliente> listarTodos() {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, direccion FROM " + TABLA + " ORDER BY id";
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            while (rs.next()) {
                lista.add(mapearCliente(rs));
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al listar clientes: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public List<Cliente> buscarPorNombre(String nombre) {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT id, nombre, direccion FROM " + TABLA + " WHERE nombre LIKE ?";
        try (PreparedStatement pstmt = conexion.prepareStatement(sql)) {
            pstmt.setString(1, "%" + nombre + "%");
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    lista.add(mapearCliente(rs));
                }
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al buscar por nombre: " + e.getMessage());
        }
        return lista;
    }

    @Override
    public int contarClientes() {
        String sql = "SELECT COUNT(*) FROM " + TABLA;
        try (Statement stmt = conexion.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("[BD] Error al contar clientes: " + e.getMessage());
        }
        return 0;
    }

    private Cliente mapearCliente(ResultSet rs) throws SQLException {
        return new Cliente(
                rs.getInt("id"),
                rs.getString("nombre"),
                rs.getString("direccion")
        );
    }
}
