package vista;

import dao.*;
import modelo.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class PanelComandas extends JPanel {
    private VentanaPrincipal parent;
    private Usuario usuarioActual;
    private ComandaDAO comandaDAO = new ComandaDAO();
    private DetalleComandaDAO detalleDAO = new DetalleComandaDAO();
    private MesaDAO mesaDAO = new MesaDAO();
    private ProductoDAO productoDAO = new ProductoDAO();
    private MovimientoInventarioDAO movimientoDAO = new MovimientoInventarioDAO();
    private ConfiguracionDAO configDAO = new ConfiguracionDAO();

    private JTabbedPane tabs;
    private List<Mesa> mesas;

    public PanelComandas(VentanaPrincipal parent, Usuario usuario) {
        this.parent = parent;
        this.usuarioActual = usuario;
        setLayout(new BorderLayout(10, 10));
        initComponents();
    }

    private void initComponents() {
        JLabel lblTitulo = new JLabel("Control de Comandas");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.addTab("Nueva Comanda", crearPanelNuevaComanda());
        
        if (!"cocina".equals(usuarioActual.getRol())) {
            tabs.addTab("Editar Comanda", crearPanelEditarComanda());
            tabs.addTab("Cobrar", crearPanelCobrar());
        }
        tabs.addTab("Comandas Abiertas", crearPanelComandasAbiertas());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel crearPanelNuevaComanda() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Seleccionar Mesa:"));
        JSpinner spnComensales = new JSpinner(new SpinnerNumberModel(1, 1, 20, 1));
        topPanel.add(new JLabel("  Comensales:"));
        topPanel.add(spnComensales);
        panel.add(topPanel, BorderLayout.NORTH);

        JPanel mesasPanel = new JPanel(new GridLayout(4, 3, 10, 10));
        try {
            mesaDAO.crearMesasIniciales();
            mesas = mesaDAO.listarTodos();
            for (Mesa m : mesas) {
                JButton btnMesa = new JButton("Mesa " + m.getNumero() + "\n(" + m.getCapacidad() + " pers.)");
                btnMesa.setPreferredSize(new Dimension(120, 80));
                if (m.isDisponible()) {
                    btnMesa.setBackground(new Color(0x4CAF50));
                    btnMesa.setForeground(Color.WHITE);
                } else {
                    btnMesa.setBackground(new Color(0xF44336));
                    btnMesa.setForeground(Color.WHITE);
                    btnMesa.setEnabled(false);
                }
                final Mesa mesa = m;
                btnMesa.addActionListener(e -> abrirComanda(mesa, (int) spnComensales.getValue()));
                mesasPanel.add(btnMesa);
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        panel.add(mesasPanel, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel();
        infoPanel.add(new JLabel("Verde = Disponible  |  Rojo = Ocupada"));
        panel.add(infoPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void abrirComanda(Mesa mesa, int comensales) {
        if (!mesa.isDisponible()) {
            JOptionPane.showMessageDialog(this, "La mesa está ocupada");
            return;
        }
        try {
            Comanda comanda = new Comanda(mesa.getId(), usuarioActual.getId(), comensales);
            int comandaId = comandaDAO.crear(comanda);
            mesaDAO.actualizarEstado(mesa.getId(), "ocupada");
            
            JDialog dialog = new JDialog(parent, "Comanda Mesa " + mesa.getNumero(), true);
            dialog.setSize(800, 600);
            dialog.setLocationRelativeTo(parent);
            dialog.add(new PanelDetalleComanda(parent, comandaId, this));
            dialog.setVisible(true);
            
            refrescar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private JPanel crearPanelEditarComanda() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Mesa", "Mesero", "Comensales", "Total", "Estado"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = table.getSelectedRow();
                    if (row >= 0) {
                        int comandaId = (int) model.getValueAt(row, 0);
                        abrirDetalleComanda(comandaId);
                    }
                }
            }
        });

        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> {
            model.setRowCount(0);
            try {
                List<Comanda> comandas = comandaDAO.listarAbiertas();
                for (Comanda c : comandas) {
                    model.addRow(new Object[]{c.getId(), c.getMesaNumero(), c.getMeseroNombre(), c.getNumComensales(), "$" + c.getTotal(), c.getEstado()});
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JLabel("Doble clic para editar"), BorderLayout.WEST);
        topPanel.add(btnRefrescar, BorderLayout.EAST);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnRefrescar.doClick();
        return panel;
    }

    private void abrirDetalleComanda(int comandaId) {
        JDialog dialog = new JDialog(parent, "Editar Comanda #" + comandaId, true);
        dialog.setSize(800, 600);
        dialog.setLocationRelativeTo(parent);
        dialog.add(new PanelDetalleComanda(parent, comandaId, this));
        dialog.setVisible(true);
    }

    private JPanel crearPanelCobrar() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Mesa", "Mesero", "Comensales", "Subtotal", "Total"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);

        JButton btnCobrar = new JButton("Cobrar Comanda Seleccionada");
        btnCobrar.setBackground(new Color(0x2E7D32));
        btnCobrar.setForeground(Color.WHITE);
        btnCobrar.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(panel, "Seleccione una comanda");
                return;
            }
            int comandaId = (int) model.getValueAt(row, 0);
            cobrarComanda(comandaId);
        });

        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> {
            model.setRowCount(0);
            try {
                List<Comanda> comandas = comandaDAO.listarAbiertas();
                for (Comanda c : comandas) {
                    model.addRow(new Object[]{c.getId(), c.getMesaNumero(), c.getMeseroNombre(), c.getNumComensales(), "$" + c.getSubtotal(), "$" + c.getTotal()});
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(btnRefrescar, BorderLayout.WEST);
        topPanel.add(btnCobrar, BorderLayout.EAST);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnRefrescar.doClick();
        return panel;
    }

    private void cobrarComanda(int comandaId) {
        try {
            Comanda comanda = comandaDAO.buscarPorId(comandaId);
            if (comanda == null) {
                JOptionPane.showMessageDialog(this, "Comanda no encontrada");
                return;
            }

            double totalOriginal = comanda.getTotal();
            String input = JOptionPane.showInputDialog(this, "Total a pagar: $" + String.format("%.2f", totalOriginal) + "\nIngrese monto recibido:", String.format("%.2f", totalOriginal));
            if (input == null) return;
            
            double montoRecibido;
            try {
                montoRecibido = Double.parseDouble(input);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Monto inválido");
                return;
            }

            for (DetalleComanda d : comanda.getDetalles()) {
                Producto prod = productoDAO.buscarPorId(d.getProductoId());
                double nuevoStock = prod.getStockActual() - d.getCantidad();
                productoDAO.actualizarStock(prod.getId(), nuevoStock);
                
                MovimientoInventario mov = new MovimientoInventario(
                    prod.getId(), "salida_venta", d.getCantidad(), usuarioActual.getId(),
                    "Venta comanda #" + comandaId
                );
                movimientoDAO.crear(mov);
            }

            comandaDAO.cerrarComanda(comandaId);
            mesaDAO.actualizarEstado(comanda.getMesaId(), "disponible");

            String ticket = generarTicket(comanda, montoRecibido);
            mostrarTicket(ticket);
            
            refrescar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private String generarTicket(Comanda comanda, double montoRecibido) {
        Configuracion config = null;
        try {
            config = configDAO.obtener();
        } catch (Exception e) {
        }
        StringBuilder sb = new StringBuilder();
        String linea = "================================";

        sb.append(linea).append("\n");
        sb.append("        ").append(config != null ? config.getNombreRestaurante() : "RESTAURANTE").append("\n");
        sb.append(linea).append("\n");
        sb.append("Mesa: ").append(comanda.getMesaNumero())
          .append("          Comensales: ").append(comanda.getNumComensales()).append("\n");
        sb.append("Mesero: ").append(comanda.getMeseroNombre()).append("\n");
        sb.append("Fecha: ").append(comanda.getFechaApertura().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))).append("\n");
        sb.append(linea).append("\n");
        sb.append(String.format("%-4s %-15s %10s\n", "Cant", "Producto", "Importe"));
        sb.append("----   ---------------   ----------\n");

        for (DetalleComanda d : comanda.getDetalles()) {
            sb.append(String.format("%-4d %-15s %10s\n", d.getCantidad(), d.getProductoNombre(), "$" + String.format("%.2f", d.getSubtotal())));
        }

        sb.append("----------------------------\n");
        sb.append(String.format("%25s %10s\n", "Subtotal:", "$" + String.format("%.2f", comanda.getSubtotal())));
        sb.append(String.format("%25s %10s\n", "Total:", "$" + String.format("%.2f", comanda.getTotal())));
        sb.append(String.format("%25s %10s\n", "Recibido:", "$" + String.format("%.2f", montoRecibido)));
        sb.append(String.format("%25s %10s\n", "Cambio:", "$" + String.format("%.2f", montoRecibido - comanda.getTotal())));
        sb.append(linea).append("\n");
        sb.append("       ¡Gracias por su visita!\n");
        sb.append(linea).append("\n");

        return sb.toString();
    }

    private void mostrarTicket(String ticket) {
        JTextArea textArea = new JTextArea(ticket);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane scroll = new JScrollPane(textArea);
        scroll.setPreferredSize(new Dimension(350, 400));

        String[] options = {"Imprimir Ticket", "Solo Ver", "Cerrar"};
        int result = JOptionPane.showOptionDialog(this, scroll, "Ticket de Venta", JOptionPane.YES_NO_CANCEL_OPTION, JOptionPane.INFORMATION_MESSAGE, null, options, options[0]);

        if (result == JOptionPane.YES_OPTION) {
            guardarTicket(ticket);
        }
    }

    private void guardarTicket(String ticket) {
        try {
            File ticketsDir = new File(System.getProperty("user.home"), ".restaurante/tickets");
            if (!ticketsDir.exists()) ticketsDir.mkdirs();
            
            String nombreArchivo = "ticket_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")) + ".txt";
            FileWriter writer = new FileWriter(new File(ticketsDir, nombreArchivo));
            writer.write(ticket);
            writer.close();
            
            JOptionPane.showMessageDialog(this, "Ticket guardado en:\n" + ticketsDir.getAbsolutePath() + "/" + nombreArchivo);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error al guardar ticket: " + ex.getMessage());
        }
    }

    private JPanel crearPanelComandasAbiertas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        String[] cols = {"ID", "Mesa", "Mesero", "Comensales", "Total", "Hora Apertura"};
        DefaultTableModel model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable table = new JTable(model);

        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> {
            model.setRowCount(0);
            try {
                for (Comanda c : comandaDAO.listarAbiertas()) {
                    model.addRow(new Object[]{c.getId(), c.getMesaNumero(), c.getMeseroNombre(), c.getNumComensales(), "$" + c.getTotal(), c.getFechaApertura().format(DateTimeFormatter.ofPattern("HH:mm"))});
                }
            } catch (Exception ex) { ex.printStackTrace(); }
        });

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(new JLabel("Comandas Abiertas en el Sistema"), BorderLayout.WEST);
        topPanel.add(btnRefrescar, BorderLayout.EAST);
        panel.add(topPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        btnRefrescar.doClick();
        return panel;
    }

    public void refrescar() {
        tabs.removeAll();
        tabs.addTab("Nueva Comanda", crearPanelNuevaComanda());
        if (!"cocina".equals(usuarioActual.getRol())) {
            tabs.addTab("Editar Comanda", crearPanelEditarComanda());
            tabs.addTab("Cobrar", crearPanelCobrar());
        }
        tabs.addTab("Comandas Abiertas", crearPanelComandasAbiertas());
    }
}

class PanelDetalleComanda extends JPanel {
    private VentanaPrincipal parent;
    private int comandaId;
    private PanelComandas panelPadre;
    private ComandaDAO comandaDAO = new ComandaDAO();
    private DetalleComandaDAO detalleDAO = new DetalleComandaDAO();
    private ProductoDAO productoDAO = new ProductoDAO();
    private CategoriaDAO categoriaDAO = new CategoriaDAO();

    private JTable tblDetalle;
    private DefaultTableModel modelDetalle;
    private JLabel lblTotal;
    private JComboBox<Producto> cmbProducto;
    private JSpinner spnCantidad;

    public PanelDetalleComanda(VentanaPrincipal parent, int comandaId, PanelComandas panelPadre) {
        this.parent = parent;
        this.comandaId = comandaId;
        this.panelPadre = panelPadre;
        setLayout(new BorderLayout(10, 10));
        setBorder(new EmptyBorder(10, 10, 10, 10));
        initComponents();
    }

    private void initComponents() {
        try {
            Comanda comanda = comandaDAO.buscarPorId(comandaId);
            
            JPanel topPanel = new JPanel(new BorderLayout());
            topPanel.add(new JLabel("Comanda #" + comandaId + " - Mesa " + comanda.getMesaNumero()), BorderLayout.WEST);
            lblTotal = new JLabel("Total: $0.00");
            lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
            topPanel.add(lblTotal, BorderLayout.EAST);
            add(topPanel, BorderLayout.NORTH);

            String[] cols = {"Producto", "Cantidad", "P. Unit.", "Subtotal", "Estado", "Notas"};
            modelDetalle = new DefaultTableModel(cols, 0) {
                @Override public boolean isCellEditable(int r, int c) { return false; }
            };
            tblDetalle = new JTable(modelDetalle);
            add(new JScrollPane(tblDetalle), BorderLayout.CENTER);

            JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
            addPanel.add(new JLabel("Producto:"));
            
            cmbProducto = new JComboBox<>();
            try {
                List<Categoria> categorias = categoriaDAO.listarTodos();
                for (Categoria c : categorias) {
                    List<Producto> productos = productoDAO.listarPorCategoria(c.getId());
                    for (Producto p : productos) {
                        cmbProducto.addItem(p);
                    }
                }
            } catch (Exception ex) { ex.printStackTrace(); }
            addPanel.add(cmbProducto);
            
            addPanel.add(new JLabel("  Cantidad:"));
            spnCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 100, 1));
            addPanel.add(spnCantidad);
            
            JButton btnAgregar = new JButton("Agregar");
            btnAgregar.setBackground(new Color(0x2E7D32));
            btnAgregar.setForeground(Color.WHITE);
            btnAgregar.addActionListener(e -> agregarProducto());
            addPanel.add(btnAgregar);
            
            JButton btnQuitar = new JButton("Quitar Seleccionado");
            btnQuitar.addActionListener(e -> quitarProducto());
            addPanel.add(btnQuitar);
            
            JButton btnCerrar = new JButton("Cerrar");
            btnCerrar.addActionListener(e -> {
                panelPadre.refrescar();
                ((JDialog) SwingUtilities.getWindowAncestor(this)).dispose();
            });
            addPanel.add(btnCerrar);

            add(addPanel, BorderLayout.SOUTH);

            cargarDetalle();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void cargarDetalle() {
        modelDetalle.setRowCount(0);
        try {
            List<DetalleComanda> detalles = detalleDAO.listarPorComanda(comandaId);
            for (DetalleComanda d : detalles) {
                modelDetalle.addRow(new Object[]{d.getProductoNombre(), d.getCantidad(), "$" + d.getPrecioUnitario(), "$" + d.getSubtotal(), d.getEstado(), d.getNotas()});
            }
            actualizarTotal();
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void agregarProducto() {
        Producto prod = (Producto) cmbProducto.getSelectedItem();
        if (prod == null) return;
        int cantidad = (int) spnCantidad.getValue();
        
        try {
            DetalleComanda detalle = new DetalleComanda(prod.getId(), prod.getNombre(), cantidad, prod.getPrecioVenta());
            detalle.setComandaId(comandaId);
            detalleDAO.crear(detalle);
            
            double nuevoSubtotal = 0;
            List<DetalleComanda> detalles = detalleDAO.listarPorComanda(comandaId);
            for (DetalleComanda d : detalles) {
                nuevoSubtotal += d.getSubtotal();
            }
            
            Comanda comanda = comandaDAO.buscarPorId(comandaId);
            comanda.setSubtotal(nuevoSubtotal);
            comanda.setTotal(nuevoSubtotal);
            comandaDAO.actualizar(comanda);
            
            cargarDetalle();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void quitarProducto() {
        int row = tblDetalle.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Seleccione un producto");
            return;
        }
        String nombre = (String) modelDetalle.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "¿Quitar " + nombre + "?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        try {
            List<DetalleComanda> detalles = detalleDAO.listarPorComanda(comandaId);
            DetalleComanda detalle = detalles.get(row);
            detalleDAO.eliminar(detalle.getId());
            
            double nuevoSubtotal = 0;
            detalles = detalleDAO.listarPorComanda(comandaId);
            for (DetalleComanda d : detalles) {
                nuevoSubtotal += d.getSubtotal();
            }
            
            Comanda comanda = comandaDAO.buscarPorId(comandaId);
            comanda.setSubtotal(nuevoSubtotal);
            comanda.setTotal(nuevoSubtotal);
            comandaDAO.actualizar(comanda);
            
            cargarDetalle();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void actualizarTotal() {
        double total = 0;
        for (int i = 0; i < modelDetalle.getRowCount(); i++) {
            String subtotal = (String) modelDetalle.getValueAt(i, 3);
            total += Double.parseDouble(subtotal.replace("$", ""));
        }
        lblTotal.setText("Total: $" + String.format("%.2f", total));
    }
}
