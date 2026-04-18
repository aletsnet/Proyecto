package dao;

import modelo.Producto;
import util.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    public void crear(Producto producto) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "INSERT INTO productos (nombre, categoria_id, unidad_medida, precio_compra, precio_venta, stock_actual, stock_minimo) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getNombre());
            ps.setInt(2, producto.getCategoriaId());
            ps.setString(3, producto.getUnidadMedida());
            ps.setDouble(4, producto.getPrecioCompra());
            ps.setDouble(5, producto.getPrecioVenta());
            ps.setDouble(6, producto.getStockActual());
            ps.setDouble(7, producto.getStockMinimo());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    producto.setId(rs.getInt(1));
                }
            }
        }
    }

    public void actualizar(Producto producto) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE productos SET nombre = ?, categoria_id = ?, unidad_medida = ?, precio_compra = ?, precio_venta = ?, stock_actual = ?, stock_minimo = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, producto.getNombre());
            ps.setInt(2, producto.getCategoriaId());
            ps.setString(3, producto.getUnidadMedida());
            ps.setDouble(4, producto.getPrecioCompra());
            ps.setDouble(5, producto.getPrecioVenta());
            ps.setDouble(6, producto.getStockActual());
            ps.setDouble(7, producto.getStockMinimo());
            ps.setInt(8, producto.getId());
            ps.executeUpdate();
        }
    }

    public void actualizarStock(int productoId, double nuevoStock) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE productos SET stock_actual = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, nuevoStock);
            ps.setInt(2, productoId);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "DELETE FROM productos WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Producto> listarTodos() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT p.*, c.nombre as cat_nombre FROM productos p LEFT JOIN categorias c ON p.categoria_id = c.id ORDER BY p.nombre";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                productos.add(mapear(rs));
            }
        }
        return productos;
    }

    public List<Producto> listarPorCategoria(int categoriaId) throws SQLException {
        List<Producto> productos = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT p.*, c.nombre as cat_nombre FROM productos p LEFT JOIN categorias c ON p.categoria_id = c.id WHERE p.categoria_id = ? ORDER BY p.nombre";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, categoriaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    productos.add(mapear(rs));
                }
            }
        }
        return productos;
    }

    public List<Producto> listarBajoStock() throws SQLException {
        List<Producto> productos = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT p.*, c.nombre as cat_nombre FROM productos p LEFT JOIN categorias c ON p.categoria_id = c.id WHERE p.stock_actual <= p.stock_minimo ORDER BY p.stock_actual";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                productos.add(mapear(rs));
            }
        }
        return productos;
    }

    public Producto buscarPorId(int id) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT p.*, c.nombre as cat_nombre FROM productos p LEFT JOIN categorias c ON p.categoria_id = c.id WHERE p.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setNombre(rs.getString("nombre"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setCategoriaNombre(rs.getString("cat_nombre"));
        p.setUnidadMedida(rs.getString("unidad_medida"));
        p.setPrecioCompra(rs.getDouble("precio_compra"));
        p.setPrecioVenta(rs.getDouble("precio_venta"));
        p.setStockActual(rs.getDouble("stock_actual"));
        p.setStockMinimo(rs.getDouble("stock_minimo"));
        return p;
    }
}
