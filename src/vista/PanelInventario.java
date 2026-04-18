package vista;

import dao.*;
import modelo.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.*;
import java.awt.*;
import java.util.List;

public class PanelInventario extends JPanel {
    private VentanaPrincipal parent;
    private ProductoDAO productoDAO = new ProductoDAO();
    private CategoriaDAO categoriaDAO = new CategoriaDAO();
    private MovimientoInventarioDAO movimientoDAO = new MovimientoInventarioDAO();

    private JTabbedPane tabs;
    private JTable tblProductos, tblMovimientos;
    private DefaultTableModel modelProductos, modelMovimientos;
    private JComboBox<Categoria> cmbCategoria;
    private JTextField txtBuscarProducto;

    public PanelInventario(VentanaPrincipal parent) {
        this.parent = parent;
        setLayout(new BorderLayout(10, 10));
        initComponents();
    }

    private void initComponents() {
        JLabel lblTitulo = new JLabel("Control de Inventario");
        lblTitulo.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 10, 0));
        add(lblTitulo, BorderLayout.NORTH);

        tabs = new JTabbedPane();
        tabs.addTab("Productos", crearPanelProductos());
        tabs.addTab("Abasto (Entrada)", crearPanelAbasto());
        tabs.addTab("Merma (Salida)", crearPanelMerma());
        tabs.addTab("Movimientos", crearPanelMovimientos());

        add(tabs, BorderLayout.CENTER);
    }

    private JPanel crearPanelProductos() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        topPanel.add(new JLabel("Categoría:"));
        cmbCategoria = new JComboBox<>();
        cmbCategoria.addItem(null);
        try {
            for (Categoria c : categoriaDAO.listarTodos()) {
                cmbCategoria.addItem(c);
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        cmbCategoria.addActionListener(e -> filtrarProductos());
        topPanel.add(cmbCategoria);
        
        topPanel.add(new JLabel("  Buscar:"));
        txtBuscarProducto = new JTextField(20);
        txtBuscarProducto.addActionListener(e -> filtrarProductos());
        topPanel.add(txtBuscarProducto);
        
        JButton btnAgregar = new JButton("+ Agregar Producto");
        btnAgregar.setBackground(new Color(0x2E7D32));
        btnAgregar.setForeground(Color.WHITE);
        btnAgregar.addActionListener(e -> agregarProducto());
        topPanel.add(btnAgregar);
        
        panel.add(topPanel, BorderLayout.NORTH);

        String[] cols = {"ID", "Producto", "Categoría", "Stock", "U.M.", "P. Compra", "P. Venta", "Stock Mín."};
        modelProductos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblProductos = new JTable(modelProductos);
        tblProductos.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) editarProducto();
            }
        });

        JScrollPane scroll = new JScrollPane(tblProductos);
        panel.add(scroll, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton btnEditar = new JButton("Editar");
        btnEditar.addActionListener(e -> editarProducto());
        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.addActionListener(e -> eliminarProducto());
        JButton btnCategorias = new JButton("Categorías");
        btnCategorias.addActionListener(e -> gestionarCategorias());
        btnPanel.add(btnCategorias);
        btnPanel.add(btnEditar);
        btnPanel.add(btnEliminar);
        panel.add(btnPanel, BorderLayout.SOUTH);

        cargarProductos();
        return panel;
    }

    private JPanel crearPanelAbasto() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Registrar Entrada de Mercancía"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Producto:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<Producto> cmbProducto = new JComboBox<>();
        try {
            for (Producto p : productoDAO.listarTodos()) {
                cmbProducto.addItem(p);
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        formPanel.add(cmbProducto, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Cantidad:"), gbc);
        gbc.gridx = 1;
        JTextField txtCantidad = new JTextField(15);
        formPanel.add(txtCantidad, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Precio Unitario:"), gbc);
        gbc.gridx = 1;
        JTextField txtPrecio = new JTextField(15);
        formPanel.add(txtPrecio, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Notas:"), gbc);
        gbc.gridx = 1;
        JTextField txtNotas = new JTextField(15);
        formPanel.add(txtNotas, gbc);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        JButton btnRegistrar = new JButton("Registrar Entrada");
        btnRegistrar.setBackground(new Color(0x2E7D32));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setPreferredSize(new Dimension(200, 35));
        btnRegistrar.addActionListener(e -> {
            Producto prod = (Producto) cmbProducto.getSelectedItem();
            if (prod == null) {
                JOptionPane.showMessageDialog(panel, "Seleccione un producto");
                return;
            }
            try {
                double cantidad = Double.parseDouble(txtCantidad.getText());
                double nuevoStock = prod.getStockActual() + cantidad;
                productoDAO.actualizarStock(prod.getId(), nuevoStock);
                
                MovimientoInventario mov = new MovimientoInventario(
                    prod.getId(), "entrada", cantidad, parent.getUsuarioActual().getId(), txtNotas.getText()
                );
                movimientoDAO.crear(mov);
                
                JOptionPane.showMessageDialog(panel, "Entrada registrada correctamente");
                txtCantidad.setText("");
                txtNotas.setText("");
                cmbProducto.removeAllItems();
                for (Producto p : productoDAO.listarTodos()) cmbProducto.addItem(p);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage());
            }
        });
        formPanel.add(btnRegistrar, gbc);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTextArea("Guía Rápida:\n1. Seleccione el producto\n2. Ingrese la cantidad recibida\n3. Opcionalmente ingrese el precio y notas\n4. Click en Registrar")), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelMerma() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Registrar Merma"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Producto:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<Producto> cmbProducto = new JComboBox<>();
        try {
            for (Producto p : productoDAO.listarTodos()) {
                cmbProducto.addItem(p);
            }
        } catch (Exception ex) { ex.printStackTrace(); }
        formPanel.add(cmbProducto, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Cantidad:"), gbc);
        gbc.gridx = 1;
        JTextField txtCantidad = new JTextField(15);
        formPanel.add(txtCantidad, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Motivo:"), gbc);
        gbc.gridx = 1;
        JTextField txtMotivo = new JTextField(15);
        formPanel.add(txtMotivo, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JButton btnRegistrar = new JButton("Registrar Merma");
        btnRegistrar.setBackground(new Color(0xD32F2F));
        btnRegistrar.setForeground(Color.WHITE);
        btnRegistrar.setPreferredSize(new Dimension(200, 35));
        btnRegistrar.addActionListener(e -> {
            Producto prod = (Producto) cmbProducto.getSelectedItem();
            if (prod == null) {
                JOptionPane.showMessageDialog(panel, "Seleccione un producto");
                return;
            }
            try {
                double cantidad = Double.parseDouble(txtCantidad.getText());
                if (cantidad > prod.getStockActual()) {
                    JOptionPane.showMessageDialog(panel, "No hay stock suficiente");
                    return;
                }
                double nuevoStock = prod.getStockActual() - cantidad;
                productoDAO.actualizarStock(prod.getId(), nuevoStock);
                
                MovimientoInventario mov = new MovimientoInventario(
                    prod.getId(), "salida_merma", cantidad, parent.getUsuarioActual().getId(), txtMotivo.getText()
                );
                movimientoDAO.crear(mov);
                
                JOptionPane.showMessageDialog(panel, "Merma registrada correctamente");
                txtCantidad.setText("");
                txtMotivo.setText("");
                cmbProducto.removeAllItems();
                for (Producto p : productoDAO.listarTodos()) cmbProducto.addItem(p);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(panel, "Error: " + ex.getMessage());
            }
        });
        formPanel.add(btnRegistrar, gbc);

        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(new JTextArea("Guía Rápida:\n1. Seleccione el producto\n2. Ingrese la cantidad desperdiciada\n3. Describa el motivo de la merma\n4. Click en Registrar")), BorderLayout.CENTER);
        return panel;
    }

    private JPanel crearPanelMovimientos() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(new EmptyBorder(10, 10, 10, 10));

        JButton btnRefrescar = new JButton("Refrescar");
        btnRefrescar.addActionListener(e -> cargarMovimientos());
        panel.add(btnRefrescar, BorderLayout.NORTH);

        String[] cols = {"ID", "Fecha", "Producto", "Tipo", "Cantidad", "Notas"};
        modelMovimientos = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tblMovimientos = new JTable(modelMovimientos);
        JScrollPane scroll = new JScrollPane(tblMovimientos);
        panel.add(scroll, BorderLayout.CENTER);

        cargarMovimientos();
        return panel;
    }

    private void cargarProductos() {
        modelProductos.setRowCount(0);
        try {
            List<Producto> productos = productoDAO.listarTodos();
            for (Producto p : productos) {
                modelProductos.addRow(new Object[]{
                    p.getId(), p.getNombre(), p.getCategoriaNombre(), p.getStockActual(),
                    p.getUnidadMedida(), p.getPrecioCompra(), p.getPrecioVenta(), p.getStockMinimo()
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void filtrarProductos() {
        modelProductos.setRowCount(0);
        try {
            List<Producto> productos;
            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            String buscar = txtBuscarProducto.getText().toLowerCase();
            
            if (cat != null) {
                productos = productoDAO.listarPorCategoria(cat.getId());
            } else {
                productos = productoDAO.listarTodos();
            }
            
            for (Producto p : productos) {
                if (buscar.isEmpty() || p.getNombre().toLowerCase().contains(buscar)) {
                    modelProductos.addRow(new Object[]{
                        p.getId(), p.getNombre(), p.getCategoriaNombre(), p.getStockActual(),
                        p.getUnidadMedida(), p.getPrecioCompra(), p.getPrecioVenta(), p.getStockMinimo()
                    });
                }
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void cargarMovimientos() {
        modelMovimientos.setRowCount(0);
        try {
            for (MovimientoInventario m : movimientoDAO.listarTodos()) {
                modelMovimientos.addRow(new Object[]{
                    m.getId(), m.getFecha(), m.getProductoNombre(), m.getTipoDisplay(), m.getCantidad(), m.getNotas()
                });
            }
        } catch (Exception ex) { ex.printStackTrace(); }
    }

    private void agregarProducto() {
        JDialog dialog = new JDialog(parent, "Agregar Producto", true);
        dialog.setSize(400, 350);
        dialog.setLocationRelativeTo(parent);
        
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtNombre = new JTextField(20);
        JComboBox<Categoria> cmbCat = new JComboBox<>();
        try {
            for (Categoria c : categoriaDAO.listarTodos()) cmbCat.addItem(c);
        } catch (Exception ex) { ex.printStackTrace(); }
        JTextField txtUnidad = new JTextField("pz", 20);
        JTextField txtPCompra = new JTextField("0", 20);
        JTextField txtPVenta = new JTextField("0", 20);
        JTextField txtStockMin = new JTextField("10", 20);

        gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nombre:"), gbc);
        gbc.gridx = 1; form.add(txtNombre, gbc);
        gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Categoría:"), gbc);
        gbc.gridx = 1; form.add(cmbCat, gbc);
        gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Unidad Medida:"), gbc);
        gbc.gridx = 1; form.add(txtUnidad, gbc);
        gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Precio Compra:"), gbc);
        gbc.gridx = 1; form.add(txtPCompra, gbc);
        gbc.gridx = 0; gbc.gridy = 4; form.add(new JLabel("Precio Venta:"), gbc);
        gbc.gridx = 1; form.add(txtPVenta, gbc);
        gbc.gridx = 0; gbc.gridy = 5; form.add(new JLabel("Stock Mínimo:"), gbc);
        gbc.gridx = 1; form.add(txtStockMin, gbc);

        JButton btnGuardar = new JButton("Guardar");
        btnGuardar.setBackground(new Color(0x2E7D32));
        btnGuardar.setForeground(Color.WHITE);
        gbc.gridx = 0; gbc.gridy = 6; gbc.gridwidth = 2;
        btnGuardar.addActionListener(ev -> {
            try {
                Producto p = new Producto(
                    txtNombre.getText(),
                    ((Categoria)cmbCat.getSelectedItem()).getId(),
                    txtUnidad.getText(),
                    Double.parseDouble(txtPCompra.getText()),
                    Double.parseDouble(txtPVenta.getText()),
                    Double.parseDouble(txtStockMin.getText())
                );
                productoDAO.crear(p);
                cargarProductos();
                dialog.dispose();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
            }
        });
        form.add(btnGuardar, gbc);

        dialog.add(form);
        dialog.setVisible(true);
    }

    private void editarProducto() {
        int row = tblProductos.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto"); return; }
        int id = (int) modelProductos.getValueAt(row, 0);
        try {
            Producto p = productoDAO.buscarPorId(id);
            JDialog dialog = new JDialog(parent, "Editar Producto", true);
            dialog.setSize(400, 350);
            dialog.setLocationRelativeTo(parent);
            
            JPanel form = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 5, 5, 5);
            gbc.fill = GridBagConstraints.HORIZONTAL;

            JTextField txtNombre = new JTextField(p.getNombre(), 20);
            JComboBox<Categoria> cmbCat = new JComboBox<>();
            try {
                for (Categoria c : categoriaDAO.listarTodos()) {
                    cmbCat.addItem(c);
                    if (c.getId() == p.getCategoriaId()) cmbCat.setSelectedItem(c);
                }
            } catch (Exception ex) { ex.printStackTrace(); }
            JTextField txtUnidad = new JTextField(p.getUnidadMedida(), 20);
            JTextField txtPCompra = new JTextField(String.valueOf(p.getPrecioCompra()), 20);
            JTextField txtPVenta = new JTextField(String.valueOf(p.getPrecioVenta()), 20);
            JTextField txtStock = new JTextField(String.valueOf(p.getStockActual()), 20);
            JTextField txtStockMin = new JTextField(String.valueOf(p.getStockMinimo()), 20);

            gbc.gridx = 0; gbc.gridy = 0; form.add(new JLabel("Nombre:"), gbc);
            gbc.gridx = 1; form.add(txtNombre, gbc);
            gbc.gridx = 0; gbc.gridy = 1; form.add(new JLabel("Categoría:"), gbc);
            gbc.gridx = 1; form.add(cmbCat, gbc);
            gbc.gridx = 0; gbc.gridy = 2; form.add(new JLabel("Unidad Medida:"), gbc);
            gbc.gridx = 1; form.add(txtUnidad, gbc);
            gbc.gridx = 0; gbc.gridy = 3; form.add(new JLabel("Precio Compra:"), gbc);
            gbc.gridx = 1; form.add(txtPCompra, gbc);
            gbc.gridx = 0; gbc.gridy = 4; form.add(new JLabel("Precio Venta:"), gbc);
            gbc.gridx = 1; form.add(txtPVenta, gbc);
            gbc.gridx = 0; gbc.gridy = 5; form.add(new JLabel("Stock Actual:"), gbc);
            gbc.gridx = 1; form.add(txtStock, gbc);
            gbc.gridx = 0; gbc.gridy = 6; form.add(new JLabel("Stock Mínimo:"), gbc);
            gbc.gridx = 1; form.add(txtStockMin, gbc);

            JButton btnGuardar = new JButton("Guardar Cambios");
            btnGuardar.setBackground(new Color(0x2E7D32));
            btnGuardar.setForeground(Color.WHITE);
            gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
            btnGuardar.addActionListener(ev -> {
                try {
                    p.setNombre(txtNombre.getText());
                    p.setCategoriaId(((Categoria)cmbCat.getSelectedItem()).getId());
                    p.setUnidadMedida(txtUnidad.getText());
                    p.setPrecioCompra(Double.parseDouble(txtPCompra.getText()));
                    p.setPrecioVenta(Double.parseDouble(txtPVenta.getText()));
                    p.setStockActual(Double.parseDouble(txtStock.getText()));
                    p.setStockMinimo(Double.parseDouble(txtStockMin.getText()));
                    productoDAO.actualizar(p);
                    cargarProductos();
                    dialog.dispose();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage());
                }
            });
            form.add(btnGuardar, gbc);

            dialog.add(form);
            dialog.setVisible(true);
        } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
    }

    private void eliminarProducto() {
        int row = tblProductos.getSelectedRow();
        if (row < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto"); return; }
        int id = (int) modelProductos.getValueAt(row, 0);
        int opcion = JOptionPane.showConfirmDialog(this, "¿Eliminar este producto?", "Confirmar", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            try {
                productoDAO.eliminar(id);
                cargarProductos();
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage()); }
        }
    }

    private void gestionarCategorias() {
        JDialog dialog = new JDialog(parent, "Gestionar Categorías", true);
        dialog.setSize(350, 300);
        dialog.setLocationRelativeTo(parent);
        
        JPanel panel = new JPanel(new BorderLayout());
        DefaultListModel<Categoria> model = new DefaultListModel<>();
        try {
            for (Categoria c : categoriaDAO.listarTodos()) model.addElement(c);
        } catch (Exception ex) { ex.printStackTrace(); }
        JList<Categoria> list = new JList<>(model);
        panel.add(new JScrollPane(list), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout());
        JButton btnAgregar = new JButton("Agregar");
        JButton btnEliminar = new JButton("Eliminar");
        btnAgregar.addActionListener(e -> {
            String nombre = JOptionPane.showInputDialog(dialog, "Nombre de categoría:");
            if (nombre != null && !nombre.trim().isEmpty()) {
                try {
                    categoriaDAO.crear(new Categoria(nombre.trim(), ""));
                    model.clear();
                    for (Categoria c : categoriaDAO.listarTodos()) model.addElement(c);
                    cmbCategoria.removeAllItems();
                    cmbCategoria.addItem(null);
                    for (Categoria c : categoriaDAO.listarTodos()) cmbCategoria.addItem(c);
                } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage()); }
            }
        });
        btnEliminar.addActionListener(e -> {
            Categoria sel = list.getSelectedValue();
            if (sel != null) {
                try {
                    categoriaDAO.eliminar(sel.getId());
                    model.removeElement(sel);
                } catch (Exception ex) { JOptionPane.showMessageDialog(dialog, "Error: " + ex.getMessage()); }
            }
        });
        btnPanel.add(btnAgregar);
        btnPanel.add(btnEliminar);
        panel.add(btnPanel, BorderLayout.SOUTH);

        dialog.add(panel);
        dialog.setVisible(true);
    }
}
