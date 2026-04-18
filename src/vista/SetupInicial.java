package vista;

import modelo.Configuracion;
import modelo.Usuario;
import dao.ConfiguracionDAO;
import dao.UsuarioDAO;
import util.ConexionDB;
import javax.swing.*;
import java.awt.*;

public class SetupInicial extends JDialog {
    private JTextField txtNombreRestaurante, txtDireccion, txtTelefono, txtRfc;
    private JTextField txtNombreAdmin, txtUsuarioAdmin, txtPasswordAdmin, txtConfirmarPassword;
    private boolean completado = false;
    private ConfiguracionDAO configDAO = new ConfiguracionDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public SetupInicial(Frame parent) {
        super(parent, "Setup Inicial - Datos del Restaurante", true);
        setSize(500, 650);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(DO_NOTHING_ON_CLOSE);
        setResizable(false);
        
        initComponents();
    }

    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitulo = new JLabel("Configuración Inicial del Sistema", JLabel.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitulo.setForeground(new Color(0x2E7D32));
        mainPanel.add(lblTitulo, BorderLayout.NORTH);

        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new BoxLayout(centerPanel, BoxLayout.Y_AXIS));
        
        JPanel datosRestaurante = new JPanel(new GridBagLayout());
        datosRestaurante.setBorder(BorderFactory.createTitledBorder("Datos del Restaurante"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        datosRestaurante.add(new JLabel("Nombre del Restaurante:"), gbc);
        gbc.gridx = 1;
        txtNombreRestaurante = new JTextField(25);
        datosRestaurante.add(txtNombreRestaurante, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        datosRestaurante.add(new JLabel("Dirección:"), gbc);
        gbc.gridx = 1;
        txtDireccion = new JTextField(25);
        datosRestaurante.add(txtDireccion, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        datosRestaurante.add(new JLabel("Teléfono:"), gbc);
        gbc.gridx = 1;
        txtTelefono = new JTextField(25);
        datosRestaurante.add(txtTelefono, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        datosRestaurante.add(new JLabel("RFC:"), gbc);
        gbc.gridx = 1;
        txtRfc = new JTextField(25);
        datosRestaurante.add(txtRfc, gbc);

        centerPanel.add(datosRestaurante);
        centerPanel.add(Box.createVerticalStrut(15));
        
        JPanel datosAdmin = new JPanel(new GridBagLayout());
        datosAdmin.setBorder(BorderFactory.createTitledBorder("Datos del Administrador"));
        gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        datosAdmin.add(new JLabel("Nombre completo:"), gbc);
        gbc.gridx = 1;
        txtNombreAdmin = new JTextField(25);
        datosAdmin.add(txtNombreAdmin, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        datosAdmin.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1;
        txtUsuarioAdmin = new JTextField(25);
        datosAdmin.add(txtUsuarioAdmin, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        datosAdmin.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1;
        txtPasswordAdmin = new JPasswordField(25);
        datosAdmin.add(txtPasswordAdmin, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        datosAdmin.add(new JLabel("Confirmar Contraseña:"), gbc);
        gbc.gridx = 1;
        txtConfirmarPassword = new JPasswordField(25);
        datosAdmin.add(txtConfirmarPassword, gbc);

        centerPanel.add(datosAdmin);
        
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        JButton btnGuardar = new JButton("Guardar e Iniciar");
        btnGuardar.setPreferredSize(new Dimension(150, 35));
        btnGuardar.setBackground(new Color(0x2E7D32));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.addActionListener(e -> guardar());
        btnPanel.add(btnGuardar);
        
        mainPanel.add(centerPanel, BorderLayout.CENTER);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }

    private void guardar() {
        if (txtNombreRestaurante.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el nombre del restaurante", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (txtNombreAdmin.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el nombre del administrador", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (txtUsuarioAdmin.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el usuario", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String password = new String(((JPasswordField)txtPasswordAdmin).getPassword());
        String confirmar = new String(((JPasswordField)txtConfirmarPassword).getPassword());
        if (password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese la contraseña", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!password.equals(confirmar)) {
            JOptionPane.showMessageDialog(this, "Las contraseñas no coinciden", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        try {
            Configuracion config = new Configuracion(
                txtNombreRestaurante.getText().trim(),
                txtDireccion.getText().trim(),
                txtTelefono.getText().trim(),
                txtRfc.getText().trim()
            );
            configDAO.guardar(config);
            
            Usuario admin = new Usuario(
                txtNombreAdmin.getText().trim(),
                txtUsuarioAdmin.getText().trim(),
                password,
                "gerente"
            );
            usuarioDAO.crear(admin);
            
            completado = true;
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isCompletado() {
        return completado;
    }
}
