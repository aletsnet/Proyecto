package dao;

import modelo.Mesa;
import util.ConexionDB;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MesaDAO {

    public void crear(Mesa mesa) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "INSERT INTO mesas (numero, capacidad, estado) VALUES (?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, mesa.getNumero());
            ps.setInt(2, mesa.getCapacidad());
            ps.setString(3, mesa.getEstado());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    mesa.setId(rs.getInt(1));
                }
            }
        }
    }

    public void crearMesasIniciales() throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT COUNT(*) FROM mesas";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next() && rs.getInt(1) == 0) {
                for (int i = 1; i <= 12; i++) {
                    crear(new Mesa(i, 4));
                }
            }
        }
    }

    public void actualizar(Mesa mesa) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE mesas SET numero = ?, capacidad = ?, estado = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, mesa.getNumero());
            ps.setInt(2, mesa.getCapacidad());
            ps.setString(3, mesa.getEstado());
            ps.setInt(4, mesa.getId());
            ps.executeUpdate();
        }
    }

    public void actualizarEstado(int id, String estado) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "UPDATE mesas SET estado = ? WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            ps.executeUpdate();
        }
    }

    public void eliminar(int id) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "DELETE FROM mesas WHERE id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    public List<Mesa> listarTodos() throws SQLException {
        List<Mesa> mesas = new ArrayList<>();
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT * FROM mesas ORDER BY numero";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                mesas.add(mapear(rs));
            }
        }
        return mesas;
    }

    public Mesa buscarPorId(int id) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT * FROM mesas WHERE id = ?";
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

    public Mesa buscarPorNumero(int numero) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT * FROM mesas WHERE numero = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, numero);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapear(rs);
                }
            }
        }
        return null;
    }

    private Mesa mapear(ResultSet rs) throws SQLException {
        Mesa m = new Mesa();
        m.setId(rs.getInt("id"));
        m.setNumero(rs.getInt("numero"));
        m.setCapacidad(rs.getInt("capacidad"));
        m.setEstado(rs.getString("estado"));
        return m;
    }
}
