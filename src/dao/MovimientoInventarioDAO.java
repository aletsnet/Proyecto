package dao;

import modelo.MovimientoInventario;
import util.ConexionDB;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MovimientoInventarioDAO {

    public void crear(MovimientoInventario movimiento) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "INSERT INTO movimientos_inventario (producto_id, tipo, cantidad, usuario_id, notas) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, movimiento.getProductoId());
            ps.setString(2, movimiento.getTipo());
            ps.setDouble(3, movimiento.getCantidad());
            ps.setInt(4, movimiento.getUsuarioId());
            ps.setString(5, movimiento.getNotas());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    movimiento.setId(rs.getInt(1));
                }
            }
        }
    }

    public List<MovimientoInventario> listarTodos() throws SQLException {
        List<MovimientoInventario> movimientos = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT m.*, p.nombre as prod_nombre FROM movimientos_inventario m " +
                     "JOIN productos p ON m.producto_id = p.id " +
                     "ORDER BY m.fecha DESC LIMIT 100";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                movimientos.add(mapear(rs));
            }
        }
        return movimientos;
    }

    public List<MovimientoInventario> listarPorProducto(int productoId) throws SQLException {
        List<MovimientoInventario> movimientos = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT m.*, p.nombre as prod_nombre FROM movimientos_inventario m " +
                     "JOIN productos p ON m.producto_id = p.id " +
                     "WHERE m.producto_id = ? ORDER BY m.fecha DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, productoId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(mapear(rs));
                }
            }
        }
        return movimientos;
    }

    public List<MovimientoInventario> listarPorFecha(LocalDateTime desde, LocalDateTime hasta) throws SQLException {
        List<MovimientoInventario> movimientos = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT m.*, p.nombre as prod_nombre FROM movimientos_inventario m " +
                     "JOIN productos p ON m.producto_id = p.id " +
                     "WHERE m.fecha BETWEEN ? AND ? ORDER BY m.fecha DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, desde.toString());
            ps.setString(2, hasta.toString());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    movimientos.add(mapear(rs));
                }
            }
        }
        return movimientos;
    }

    private MovimientoInventario mapear(ResultSet rs) throws SQLException {
        MovimientoInventario m = new MovimientoInventario();
        m.setId(rs.getInt("id"));
        m.setProductoId(rs.getInt("producto_id"));
        m.setProductoNombre(rs.getString("prod_nombre"));
        m.setTipo(rs.getString("tipo"));
        m.setCantidad(rs.getDouble("cantidad"));
        m.setUsuarioId(rs.getInt("usuario_id"));
        m.setNotas(rs.getString("notas"));
        String fechaStr = rs.getString("fecha");
        if (fechaStr != null) {
            m.setFecha(LocalDateTime.parse(fechaStr.replace(" ", "T")));
        }
        return m;
    }
}
