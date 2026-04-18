package vista;

import dao.UsuarioDAO;
import modelo.Usuario;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelUsuarios extends JPanel {
    private VentanaPrincipal parent;
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    private JTable tblUsuarios;
    private DefaultTableModel model;

    public PanelUsuarios(VentanaPrincipal parent) {
        this.parent = parent;
        setLayout(new BorderLayout(10, 10));
        initComponents();
    }

    private void initComponents() {
        JLabel lblTitulo = new JLabel("Gestión de Usuarios");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton btnAgregar = new JButton("+ Agregar Usuario");
        btnAgregar.setBackground(new Color(0x2E7D32));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.addActionListener(e -> agregarUsuario());
        
        JButton btnEditar = new JButton("Editar Usuario");
        btnEditar.addActionListener(e -> editarUsuario());
        
        JButton btnActivar = new JButton("Activar/Desactivar");
        btnActivar.addActionListener(e -> toggleActivo());
        
        JButton btnPassword = new JButton("Cambiar Contraseña");
        btnPassword.addActionListener(e -> cambiarPassword());
        
        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargarUsuarios());
        
        btnPanel.add(btnAgregar);
        btnPanel.add(btnEditar);
        btnPanel.add(btnActivar);
        btnPanel.add(btnPassword);
        btnPanel.add(btnRefrescar);
        add(btnPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Nombre", "Usuario", "Rol", "Activo", "Fecha Creación"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override
            public Class<?> getColumnClass(int column) {
                if (column == 4) return Boolean.class;
                return String.class;
            }
        };
        tblUsuarios = new JTable(model);
        add(new JScrollPane(tblUsuarios), BorderLayout.CENTER);

        cargarUsuarios();
    }

    private void cargarUsuarios() {
        model.setRowCount(0);
        try {
            List<Usuario> usuarios = usuarioDAO.listarTodos();
            for (Usuario u : usuarios) {
                model.addRow(new Object[]{
                    u.getId(), u.getNombre(), u.getUsuario(), u.getRol().toUpperCase(), u.isActivo(), u.getFechaCreacion()
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void agregarUsuario() {
        JDialog dialog = new JDialog(parent, "Agregar Usuario", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(parent);
        
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNombre = new JTextField(20);
        JTextField txtUsuario = new JTextField(20);
        JPasswordField txtPassword = new JPasswordField(20);
        JPasswordField txtConfirmar = new JPasswordField(20);
        JComboBox<String> cmbRol = new JComboBox<>(new String[]{"gerente", "cocina", "mesero"});

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nombre Completo:"), gbc);
        gbc.gridx = 1; form.add(txtNombre, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Usuario:"), gbc);
        gbc.gridx = 1; form.add(txtUsuario, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Contraseña:"), gbc);
        gbc.gridx = 1; form.add(txtPassword, gbc);
        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Confirmar Contraseña:"), gbc);
        gbc.gridx = 1; form.add(txtConfirmar, gbc);
        gbc.gridx = 0; gbc.gridy = 4; form.add(new JLabel("Rol:"), gbc);
        gbc.gridx = 1; form.add(cmbRol, gbc);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(new Color(0x2E7D32));
        btnGuardar.setForeground(Color.WHITE);
        btnGuardar.setPreferredSize(new Dimension(150, 35));
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        btnGuardar.addActionListener(e -> {
            if (txtNombre.getText().trim().isEmpty() || txtUsuario.getText().trim().isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Complete todos los campos");
                return;
            }
            String password = new String(txtPassword.getPassword());
            String confirmar = new String(txtConfirmar.getPassword());
            if (password.isEmpty() || !password.equals(confirmar)) {
                JOptionPane.showMessageDialog(dialog, "Las contraseñas no coinciden");
                return;
            }
            try {
                if (usuarioDAO.existeUsuario(txtUsuario.getText().trim())) {
                    JOptionPane.showMessageDialog(dialog, "El usuario ya existe");
                    return;
                }
                Usuario u = new Usuario(
                    txtNombre.getText().trim(),
                    txtUsuario.getText().trim(),
                    password,
                    (String) cmbRol.getSelectedItem()
                );
                usuarioDAO.crear(u);
                cargarUsuarios();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        form.add(btnGuardar, gbc);

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void editarUsuario() {
        int row = tblUsuarios.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        
        try {
            Usuario u = usuarioDAO.buscarPorId(id);
            JDialog dialog = new JDialog(parent, "Editar Usuario", true);
            dialog.setSize(400, 280);
            dialog.setLocationRelativeTo(parent);
            
            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JTextField txtNombre = new JTextField(u.getNombre(), 20);
            JTextField txtUsuario = new JTextField(u.getUsuario(), 20);
            JComboBox<String> cmbRol = new JComboBox<>(new String[]{"gerente", "cocina", "mesero"});
            cmbRol.setSelectedItem(u.getRol());
            JCheckBox chkActivo = new JCheckBox("Usuario Activo", u.isActivo());

            gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nombre Completo:"), gbc);
            gbc.gridx = 1; form.add(txtNombre, gbc);
            gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Usuario:"), gbc);
            gbc.gridx = 1; form.add(txtUsuario, gbc);
            gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Rol:"), gbc);
            gbc.gridx = 1; form.add(cmbRol, gbc);
            gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel(""), gbc);
            gbc.gridx = 1; form.add(chkActivo, gbc);

            JButton btnGuardar = new JButton("Guardar Cambios");
            btnGuardar.setBackground(new Color(0x2E7D32));
            btnGuardar.setForeground(Color.WHITE);
            gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
            btnGuardar.addActionListener(ev -> {
                try {
                    u.setNombre(txtNombre.getText().trim());
                    u.setUsuario(txtUsuario.getText().trim());
                    u.setRol((String) cmbRol.getSelectedItem());
                    u.setActivo(chkActivo.isSelected());
                    usuarioDAO.actualizar(u);
                    cargarUsuarios();
                    dialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                }
            });
            form.add(btnGuardar, gbc);

            dialog.add(form);
            dialog.setVisible(true);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void toggleActivo() {
        int row = tblUsuarios.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        
        try {
            Usuario u = usuarioDAO.buscarPorId(id);
            u.setActivo(!u.isActivo());
            usuarioDAO.actualizar(u);
            cargarUsuarios();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void cambiarPassword() {
        int row = tblUsuarios.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un usuario");
            return;
        }
        int id = (int) model.getValueAt(row, 0);
        
        JDialog dialog = new JDialog(parent, "Cambiar Contraseña", true);
        dialog.setSize(350, 200);
        dialog.setLocationRelativeTo(parent);
        
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JPasswordField txtNueva = new JPasswordField(15);
        JPasswordField txtConfirmar = new JPasswordField(15);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nueva Contraseña:"), gbc);
        gbc.gridx = 1; form.add(txtNueva, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Confirmar:"), gbc);
        gbc.gridx = 1; form.add(txtConfirmar, gbc);

        JButton btnCambiar = new JButton("Cambiar");
        btnCambiar.setBackground(new Color(0x2E7D32));
        btnCambiar.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        btnCambiar.addActionListener(e -> {
            String nueva = new String(txtNueva.getPassword());
            String confirmar = new String(txtConfirmar.getPassword());
            if (!nueva.equals(confirmar)) {
                JOptionPane.showMessageDialog(dialog, "Las contraseñas no coinciden");
                return;
            }
            try {
                usuarioDAO.actualizarPassword(id, nueva);
                JOptionPane.showMessageDialog(dialog, "Contraseña actualizada");
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        form.add(btnCambiar, gbc);

        dialog.add(form);
        dialog.setVisible(true);
    }

    public void refrescar() {
        cargarUsuarios();
    }
}
