package vista;

import dao.*;
import modelo.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelDashboard extends JPanel {
    private VentanaPrincipal parent;
    private ProductoDAO productoDAO = new ProductoDAO();
    private ComandaDAO comandaDAO = new ComandaDAO();
    private UsuarioDAO usuarioDAO = new UsuarioDAO();

    public PanelDashboard(VentanaPrincipal parent) {
        this.parent = parent;
        setLayout(new BorderLayout(10, 10));
        initComponents();
    }

    private void initComponents() {
        JLabel lblTitulo = new JLabel("Dashboard", JLabel.CENTER);
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 20, 0));
        add(lblTitulo, BorderLayout.NORTH);

        JPanel metricsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        metricsPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        try {
            List<Producto> productos = productoDAO.listarTodos();
            List<Producto> bajoStock = productoDAO.listarBajoStock();
            List<Comanda> comandasAbiertas = comandaDAO.listarAbiertas();
            List<Usuario> meseros = usuarioDAO.listarPorRol("mesero");

            metricsPanel.add(crearMetricCard("Productos", String.valueOf(productos.size()), new Color(0x1565C0)));
            metricsPanel.add(crearMetricCard("Alerta Stock", String.valueOf(bajoStock.size()), new Color(0xD32F2F)));
            metricsPanel.add(crearMetricCard("Comandas Abiertas", String.valueOf(comandasAbiertas.size()), new Color(0x2E7D32)));
            metricsPanel.add(crearMetricCard("Meseros Activos", String.valueOf(meseros.size()), new Color(0xFF6F00)));
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        add(metricsPanel, BorderLayout.CENTER);

        JPanel infoPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        infoPanel.setBorder(new EmptyBorder(0, 20, 20, 20));

        infoPanel.add(crearPanelProductosBajoStock());
        infoPanel.add(crearPanelComandasAbiertas());

        add(infoPanel, BorderLayout.SOUTH);
    }

    private JPanel crearMetricCard(String titulo, String valor, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(new EmptyBorder(20, 15, 20, 15));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setForeground(Color.WHITE);
        lblTitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblTitulo.setHorizontalAlignment(SwingConstants.CENTER);

        JLabel lblValor = new JLabel(valor);
        lblValor.setForeground(Color.WHITE);
        lblValor.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblValor.setHorizontalAlignment(SwingConstants.CENTER);

        card.add(lblTitulo, BorderLayout.NORTH);
        card.add(lblValor, BorderLayout.CENTER);

        return card;
    }

    private JPanel crearPanelProductosBajoStock() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Productos con Stock Bajo"));

        String[] columnas = {"Producto", "Stock", "Mínimo"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        try {
            for (Producto p : productoDAO.listarBajoStock()) {
                model.addRow(new Object[]{p.getNombre(), p.getStockActual(), p.getStockMinimo()});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JTable table = new JTable(model);
        table.setPreferredScrollableViewportSize(new Dimension(300, 150));
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelComandasAbiertas() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Comandas Abiertas"));

        String[] columnas = {"Mesa", "Mesero", "Total"};
        DefaultTableModel model = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };

        try {
            for (Comanda c : comandaDAO.listarAbiertas()) {
                model.addRow(new Object[]{c.getMesaNumero(), c.getMeseroNombre(), "$" + String.format("%.2f", c.getTotal())});
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }

        JTable table = new JTable(model);
        table.setPreferredScrollableViewportSize(new Dimension(300, 150));
        JScrollPane scroll = new JScrollPane(table);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }
}
