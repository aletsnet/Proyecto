package dao;

import modelo.Configuracion;
import util.ConexionDB;
import java.sql.*;

public class ConfiguracionDAO {
    
    public void guardar(Configuracion config) throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "INSERT OR REPLACE INTO configuracion (id, nombre_restaurante, direccion, telefono, rfc) VALUES (1, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, config.getNombreRestaurante());
            ps.setString(2, config.getDireccion());
            ps.setString(3, config.getTelefono());
            ps.setString(4, config.getRfc());
            ps.executeUpdate();
        }
    }

    public Configuracion obtener() throws SQLException {
        Connection conn = ConexionDB.getConexion();
        String sql = "SELECT * FROM configuracion WHERE id = 1";
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) {
                Configuracion config = new Configuracion();
                config.setId(rs.getInt("id"));
                config.setNombreRestaurante(rs.getString("nombre_restaurante"));
                config.setDireccion(rs.getString("direccion"));
                config.setTelefono(rs.getString("telefono"));
                config.setRfc(rs.getString("rfc"));
                return config;
            }
        }
        return null;
    }
}
