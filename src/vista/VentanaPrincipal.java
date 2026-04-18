package vista;

import modelo.Usuario;
import modelo.Configuracion;
import dao.ConfiguracionDAO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import javax.swing.border.*;

public class VentanaPrincipal extends JFrame {
    private Usuario usuarioActual;
    private JPanel panelContent;
    private JLabel lblStatusUsuario, lblStatusHora;
    private Timer timer;
    private Configuracion config;
    
    private PanelInventario panelInventario;
    private PanelComandas panelComandas;
    private PanelCocina panelCocina;
    private PanelUsuarios panelUsuarios;
    private PanelDashboard panelDashboard;
    
    public VentanaPrincipal(Usuario usuario) {
        this.usuarioActual = usuario;
        try {
            this.config = new ConfiguracionDAO().obtener();
        } catch (Exception e) {
            this.config = null;
        }
        
        setTitle("Sistema de Restaurante" + (config != null ? " - " + config.getNombreRestaurante() : ""));
        setSize(1100, 700);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        
        initComponents();
        timer = new Timer(1000, e -> actualizarHora());
        timer.start();
        
        mostrarDashboard();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        
        JPanel menuPanel = crearMenuPanel();
        add(menuPanel, BorderLayout.WEST);
        
        JPanel topPanel = crearTopPanel();
        add(topPanel, BorderLayout.NORTH);
        
        panelContent = new JPanel(new BorderLayout());
        panelContent.setBorder(new EmptyBorder(10, 10, 10, 10));
        add(panelContent, BorderLayout.CENTER);
        
        JPanel statusPanel = crearStatusPanel();
        add(statusPanel, BorderLayout.SOUTH);
    }

    private JPanel crearMenuPanel() {
        JPanel menuPanel = new JPanel();
        menuPanel.setLayout(new BoxLayout(menuPanel, BoxLayout.Y_AXIS));
        menuPanel.setBackground(new Color(0x263238));
        menuPanel.setPreferredSize(new Dimension(200, 0));
        menuPanel.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel lblLogo = new JLabel("[R] Restaurante");
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblLogo.setBorder(new EmptyBorder(0, 0, 20, 0));
        menuPanel.add(lblLogo);
        
        if (!"cocina".equals(usuarioActual.getRol())) {
            menuPanel.add(crearBotonMenu("Dashboard", "*", e -> mostrarDashboard()));
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        if (!"cocina".equals(usuarioActual.getRol())) {
            menuPanel.add(crearBotonMenu("Inventario", "#", e -> mostrarInventario()));
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        menuPanel.add(crearBotonMenu("Comandas", "=", e -> mostrarComandas()));
        menuPanel.add(Box.createVerticalStrut(5));
        
        if ("cocina".equals(usuarioActual.getRol())) {
            menuPanel.add(crearBotonMenu("Cocina", "C", e -> mostrarCocina()));
            menuPanel.add(Box.createVerticalStrut(5));
        }
        
        if ("gerente".equals(usuarioActual.getRol())) {
            menuPanel.add(Box.createVerticalGlue());
            menuPanel.add(crearBotonMenu("Usuarios", "U", e -> mostrarUsuarios()));
        }
        
        menuPanel.add(Box.createVerticalGlue());
        
        JButton btnCerrarSesion = new JButton("Cerrar Sesión");
        btnCerrarSesion.setMaximumSize(new Dimension(180, 40));
        btnCerrarSesion.setBackground(new Color(0xD32F2F));
        btnCerrarSesion.setForeground(Color.WHITE);
        btnCerrarSesion.setFocusPainted(false);
        btnCerrarSesion.addActionListener(e -> cerrarSesion());
        menuPanel.add(btnCerrarSesion);
        
        return menuPanel;
    }

    private JButton crearBotonMenu(String texto, String icono, ActionListener action) {
        JButton btn = new JButton(icono + "  " + texto);
        btn.setMaximumSize(new Dimension(180, 40));
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setBackground(new Color(0x37474F));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.addActionListener(action);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JPanel crearTopPanel() {
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(0x2E7D32));
        topPanel.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        JLabel lblTitulo = new JLabel(config != null ? config.getNombreRestaurante() : "Sistema de Restaurante");
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 18));
        topPanel.add(lblTitulo, BorderLayout.WEST);
        
        JLabel lblRol = new JLabel(usuarioActual.getNombre() + " (" + usuarioActual.getRol().toUpperCase() + ")");
        lblRol.setForeground(Color.WHITE);
        lblRol.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        topPanel.add(lblRol, BorderLayout.EAST);
        
        return topPanel;
    }

    private JPanel crearStatusPanel() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBackground(new Color(0xECEFF1));
        statusPanel.setBorder(new EmptyBorder(5, 10, 5, 10));
        
        lblStatusUsuario = new JLabel("Usuario: " + usuarioActual.getNombre());
        lblStatusUsuario.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        
        lblStatusHora = new JLabel(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
        lblStatusHora.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblStatusHora.setHorizontalAlignment(SwingConstants.RIGHT);
        
        statusPanel.add(lblStatusUsuario, BorderLayout.WEST);
        statusPanel.add(lblStatusHora, BorderLayout.EAST);
        
        return statusPanel;
    }

    private void actualizarHora() {
        lblStatusHora.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss")));
    }

    private void mostrarContent(JPanel panel) {
        panelContent.removeAll();
        panelContent.add(panel, BorderLayout.CENTER);
        panelContent.revalidate();
        panelContent.repaint();
    }

    private void mostrarDashboard() {
        if (panelDashboard == null) {
            panelDashboard = new PanelDashboard(this);
        }
        mostrarContent(panelDashboard);
    }

    private void mostrarInventario() {
        if (panelInventario == null) {
            panelInventario = new PanelInventario(this);
        }
        mostrarContent(panelInventario);
    }

    private void mostrarComandas() {
        if (panelComandas == null) {
            panelComandas = new PanelComandas(this, usuarioActual);
        }
        panelComandas.refrescar();
        mostrarContent(panelComandas);
    }

    private void mostrarCocina() {
        if (panelCocina == null) {
            panelCocina = new PanelCocina(this);
        }
        panelCocina.refrescar();
        mostrarContent(panelCocina);
    }

    private void mostrarUsuarios() {
        if (panelUsuarios == null) {
            panelUsuarios = new PanelUsuarios(this);
        }
        panelUsuarios.refrescar();
        mostrarContent(panelUsuarios);
    }

    private void cerrarSesion() {
        int opcion = JOptionPane.showConfirmDialog(this, "¿Desea cerrar sesión?", "Cerrar Sesión", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            timer.stop();
            dispose();
            System.exit(0);
        }
    }

    public Usuario getUsuarioActual() {
        return usuarioActual;
    }

    public Configuracion getConfig() {
        return config;
    }
}
