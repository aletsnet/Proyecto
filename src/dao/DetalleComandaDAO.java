package dao;

import modelo.DetalleComanda;
import util.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DetalleComandaDAO {

    public void crear(DetalleComanda detalle) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "INSERT INTO detalle_comandas (comanda_id, producto_id, cantidad, precio_unitario, subtotal, notas, estado) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, detalle.getComandaId());
            ps.setInt(2, detalle.getProductoId());
            ps.setInt(3, detalle.getCantidad());
            ps.setDouble(4, detalle.getPrecioUnitario());
            ps.setDouble(5, detalle.getSubtotal());
            ps.setString(6, detalle.getNotas());
            ps.setString(7, detalle.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    detalle.setId(rs.getInt(1));
                }
            }
        }
    }

    public void actualizar(DetalleComanda detalle) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE detalle_comandas SET cantidad = ?, precio_unitario = ?, subtotal = ?, notas = ?, estado = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, detalle.getCantidad());
            ps.setDouble(2, detalle.getPrecioUnitario());
            ps.setDouble(3, detalle.getSubtotal());
            ps.setString(4, detalle.getNotas());
            ps.setString(5, detalle.getEstado());
            ps.setInt(6, detalle.getId());
            ps.executeUpdate();
        }
    }

    public void actualizarEstado(int id, String estado) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE detalle_comandas SET estado = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "DELETE FROM detalle_comandas WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public void eliminarPorComanda(int comandaId) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "DELETE FROM detalle_comandas WHERE comanda_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, comandaId);
            ps.executeUpdate();
        }
    }

    public List<DetalleComanda> listarPorComanda(int comandaId) throws SQLException {
        List<DetalleComanda> detalles = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT d.*, p.nombre as prod_nombre " +
                     "FROM detalle_comandas d " +
                     "JOIN productos p ON d.producto_id = p.id " +
                     "WHERE d.comanda_id = ? " +
                     "ORDER BY d.id";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, comandaId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    detalles.add(mapear(rs));
                }
            }
        }
        return detalles;
    }

    public List<DetalleComanda> listarPendientes() throws SQLException {
        List<DetalleComanda> detalles = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT d.*, p.nombre as prod_nombre, c.id as comanda_id " +
                     "FROM detalle_comandas d " +
                     "JOIN productos p ON d.producto_id = p.id " +
                     "JOIN comandas c ON d.comanda_id = c.id " +
                     "WHERE d.estado != 'entregado' AND c.estado = 'abierta' " +
                     "ORDER BY d.id";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                detalles.add(mapear(rs));
            }
        }
        return detalles;
    }

    private DetalleComanda mapear(ResultSet rs) throws SQLException {
        DetalleComanda d = new DetalleComanda();
        d.setId(rs.getInt("id"));
        d.setComandaId(rs.getInt("comanda_id"));
        d.setProductoId(rs.getInt("producto_id"));
        d.setProductoNombre(rs.getString("prod_nombre"));
        d.setCantidad(rs.getInt("cantidad"));
        d.setPrecioUnitario(rs.getDouble("precio_unitario"));
        d.setSubtotal(rs.getDouble("subtotal"));
        d.setNotas(rs.getString("notas"));
        d.setEstado(rs.getString("estado"));
        return d;
    }
}
