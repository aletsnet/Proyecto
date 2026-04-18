package vista;

import dao.*;
import modelo.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelCocina extends JPanel {
    private VentanaPrincipal parent;
    private DetalleComandaDAO detalleDAO = new DetalleComandaDAO();
    private ComandaDAO comandaDAO = new ComandaDAO();
    private MesaDAO mesaDAO = new MesaDAO();
    private Timer timer;

    private JTable tblPedidos;
    private DefaultTableModel model;
    private JLabel lblInfo;

    public PanelCocina(VentanaPrincipal parent) {
        this.parent = parent;
        setLayout(new BorderLayout(10, 10));
        initComponents();
        iniciarTimer();
    }

    private void initComponents() {
        JLabel lblTitulo = new JLabel("Vista de Cocina - Pedidos Pendientes");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        lblInfo = new JLabel("Actualizando...");
        lblInfo.setForeground(Color.GRAY);
        add(lblInfo, BorderLayout.SOUTH);

        String[] cols = {"Comanda", "Mesa", "Producto", "Cant.", "Notas", "Estado", "Acciones"};
        model = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblPedidos = new JTable(model);
        tblPedidos.setRowHeight(30);

        tblPedidos.getColumn("Acciones").setCellRenderer(new ButtonRenderer());
        tblPedidos.getColumn("Acciones").setCellEditor(new ButtonEditor(new JCheckBox(), this));

        add(new JScrollPane(tblPedidos), BorderLayout.CENTER);
    }

    private void iniciarTimer() {
        timer = new Timer(5000, e -> refrescar());
        timer.start();
    }

    public void detenerTimer() {
        if (timer != null) timer.stop();
    }

    public void refrescar() {
        model.setRowCount(0);
        try {
            List<Comanda> comandas = comandaDAO.listarAbiertas();
            for (Comanda c : comandas) {
                List<DetalleComanda> detalles = detalleDAO.listarPorComanda(c.getId());
                for (DetalleComanda d : detalles) {
                    if (!"entregado".equals(d.getEstado())) {
                        model.addRow(new Object[]{
                            c.getId(),
                            c.getMesaNumero(),
                            d.getProductoNombre(),
                            d.getCantidad(),
                            d.getNotas(),
                            d.getEstado(),
                            d.getId()
                        });
                    }
                }
            }
            lblInfo.setText("Última actualización: " + java.time.LocalTime.now().format(java.time.format.DateTimeFormatter.ofPattern("HH:mm:ss")) + " | " + model.getRowCount() + " pedidos pendientes");
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }

    public void cambiarEstado(int detalleId, String nuevoEstado) {
        try {
            detalleDAO.actualizarEstado(detalleId, nuevoEstado);
            refrescar();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }
}

class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
    public ButtonRenderer() {
        setOpaque(true);
    }

    @Override
    public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
        String estado = (String) table.getValueAt(row, 5);
        setText(obtenerBotonEstado(estado));
        setBackground(obtenerColorEstado(estado));
        setForeground(Color.WHITE);
        return this;
    }

    private String obtenerBotonEstado(String estado) {
        switch (estado) {
            case "pendiente": return "Preparando →";
            case "preparando": return "¡Listo! →";
            case "listo": return "Entregado ✓";
            default: return estado;
        }
    }

    private Color obtenerColorEstado(String estado) {
        switch (estado) {
            case "pendiente": return new Color(0xFF6F00);
            case "preparando": return new Color(0x2E7D32);
            case "listo": return new Color(0x1565C0);
            default: return Color.GRAY;
        }
    }
}

class ButtonEditor extends DefaultCellEditor {
    private JButton button;
    private String estado;
    private PanelCocina panel;

    public ButtonEditor(JCheckBox checkBox, PanelCocina panel) {
        super(checkBox);
        this.panel = panel;
        button = new JButton();
        button.setOpaque(true);
        button.addActionListener(e -> {
            fireEditingStopped();
            int row = ((javax.swing.JTable) button.getParent().getParent()).getSelectedRow();
            if (row >= 0) {
                int detalleId = (int) ((javax.swing.JTable) button.getParent().getParent()).getValueAt(row, 6);
                String nuevoEstado = obtenerSiguienteEstado(estado);
                panel.cambiarEstado(detalleId, nuevoEstado);
            }
        });
    }

    @Override
    public Component getTableCellEditorComponent(JTable table, Object value, boolean isSelected, int row, int column) {
        estado = (String) table.getValueAt(row, 5);
        button.setText(obtenerBotonTexto(estado));
        button.setBackground(obtenerColorBoton(estado));
        button.setForeground(Color.WHITE);
        return button;
    }

    @Override
    public Object getCellEditorValue() {
        return estado;
    }

    private String obtenerBotonTexto(String estado) {
        switch (estado) {
            case "pendiente": return "Preparando →";
            case "preparando": return "¡Listo! →";
            case "listo": return "Entregado ✓";
            default: return estado;
        }
    }

    private Color obtenerColorBoton(String estado) {
        switch (estado) {
            case "pendiente": return new Color(0xFF6F00);
            case "preparando": return new Color(0x2E7D32);
            case "listo": return new Color(0x1565C0);
            default: return Color.GRAY;
        }
    }

    private String obtenerSiguienteEstado(String estado) {
        switch (estado) {
            case "pendiente": return "preparando";
            case "preparando": return "listo";
            case "listo": return "entregado";
            default: return estado;
        }
    }
}
