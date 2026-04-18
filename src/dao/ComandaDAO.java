package dao;

import modelo.Comanda;
import modelo.DetalleComanda;
import util.ConexionDB;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class ComandaDAO {

    private DetalleComandaDAO detalleDAO = new DetalleComandaDAO();

    public int crear(Comanda comanda) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "INSERT INTO comandas (mesa_id, mesero_id, num_comensales, estado, subtotal, total) VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, comanda.getMesaId());
            ps.setInt(2, comanda.getMeseroId());
            ps.setInt(3, comanda.getNumComensales());
            ps.setString(4, comanda.getEstado());
            ps.setDouble(5, comanda.getSubtotal());
            ps.setDouble(6, comanda.getTotal());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return -1;
    }

    public void actualizar(Comanda comanda) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE comandas SET mesa_id = ?, mesero_id = ?, num_comensales = ?, estado = ?, subtotal = ?, total = ?, fecha_cierre = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, comanda.getMesaId());
            ps.setInt(2, comanda.getMeseroId());
            ps.setInt(3, comanda.getNumComensales());
            ps.setString(4, comanda.getEstado());
            ps.setDouble(5, comanda.getSubtotal());
            ps.setDouble(6, comanda.getTotal());
            ps.setString(7, comanda.getFechaCierre() != null ? comanda.getFechaCierre().toString() : null);
            ps.setInt(8, comanda.getId());
            ps.executeUpdate();
        }
    }

    public void cerrarComanda(int comandaId) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE comandas SET estado = 'cerrada', fecha_cierre = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, LocalDateTime.now().toString());
            ps.setInt(2, comandaId);
            ps.executeUpdate();
        }
    }

    public List<Comanda> listarAbiertas() throws SQLException {
        List<Comanda> comandas = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT c.*, m.numero as mesa_numero, u.nombre as mesero_nombre " +
                     "FROM comandas c " +
                     "JOIN mesas m ON c.mesa_id = m.id " +
                     "JOIN usuarios u ON c.mesero_id = u.id " +
                     "WHERE c.estado = 'abierta' " +
                     "ORDER BY c.fecha_apertura DESC";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                comandas.add(mapear(rs));
            }
        }
        return comandas;
    }

    public List<Comanda> listarCerradas() throws SQLException {
        List<Comanda> comandas = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT c.*, m.numero as mesa_numero, u.nombre as mesero_nombre " +
                     "FROM comandas c " +
                     "JOIN mesas m ON c.mesa_id = m.id " +
                     "JOIN usuarios u ON c.mesero_id = u.id " +
                     "WHERE c.estado = 'cerrada' " +
                     "ORDER BY c.fecha_cierre DESC LIMIT 50";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                comandas.add(mapear(rs));
            }
        }
        return comandas;
    }

    public List<Comanda> listarPorMesero(int meseroId) throws SQLException {
        List<Comanda> comandas = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT c.*, m.numero as mesa_numero, u.nombre as mesero_nombre " +
                     "FROM comandas c " +
                     "JOIN mesas m ON c.mesa_id = m.id " +
                     "JOIN usuarios u ON c.mesero_id = u.id " +
                     "WHERE c.mesero_id = ? " +
                     "ORDER BY c.fecha_apertura DESC";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, meseroId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    comandas.add(mapear(rs));
                }
            }
        }
        return comandas;
    }

    public Comanda buscarPorId(int id) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT c.*, m.numero as mesa_numero, u.nombre as mesero_nombre " +
                     "FROM comandas c " +
                     "JOIN mesas m ON c.mesa_id = m.id " +
                     "JOIN usuarios u ON c.mesero_id = u.id " +
                     "WHERE c.id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Comanda comanda = mapear(rs);
                    comanda.setDetalles(detalleDAO.listarPorComanda(id));
                    return comanda;
                }
            }
        }
        return null;
    }

    private Comanda mapear(ResultSet rs) throws SQLException {
        Comanda c = new Comanda();
        c.setId(rs.getInt("id"));
        c.setMesaId(rs.getInt("mesa_id"));
        c.setMesaNumero(rs.getInt("mesa_numero"));
        c.setMeseroId(rs.getInt("mesero_id"));
        c.setMeseroNombre(rs.getString("mesero_nombre"));
        c.setNumComensales(rs.getInt("num_comensales"));
        c.setEstado(rs.getString("estado"));
        c.setSubtotal(rs.getDouble("subtotal"));
        c.setTotal(rs.getDouble("total"));
        String fechaApertura = rs.getString("fecha_apertura");
        if (fechaApertura != null) {
            c.setFechaApertura(LocalDateTime.parse(fechaApertura.replace(" ", "T")));
        }
        String fechaCierre = rs.getString("fecha_cierre");
        if (fechaCierre != null) {
            c.setFechaCierre(LocalDateTime.parse(fechaCierre.replace(" ", "T")));
        }
        return c;
    }
}
