package vistas;

import datos.IngresoDAO;
import datos.ProductoDAO;
import datos.ProveedorDAO;
import entidades.DetalleIngreso;
import entidades.Ingreso;
import entidades.Producto;
import entidades.Proveedor;
import entidades.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class IngresosFrame extends JInternalFrame {

    private JTabbedPane   tabs;
    private JTable        tablaListado, tablaDetalle;
    private DefaultTableModel modeloListado, modeloDetalle;
    private JTextField    txtBuscar, txtComprobante, txtBuscarProducto, txtCantidad, txtPrecio;
    private JComboBox<Proveedor> cmbProveedor;
    private JLabel lblTotal;
    private JLabel lblMostrando;
    private double        total = 0;
    private List<DetalleIngreso> detalles = new ArrayList<>();

    private IngresoDAO   dao     = new IngresoDAO();
    private ProveedorDAO daoP    = new ProveedorDAO();
    private ProductoDAO  daoArt  = new ProductoDAO();
    private Usuario      usuario;

    private static final Color AZUL_OSCURO = new Color(44, 71, 122);
    private static final Color AZUL_MEDIO  = new Color(70, 100, 160);
    private static final Color AZUL_CLARO  = new Color(220, 230, 245);

    public IngresosFrame(Usuario u) {
        super("Ingresos", true, true, true, true);
        this.usuario = u;
        setSize(900, 600);
        initComponents();
        cargarProveedores();
        cargarListado();
    }

    private void initComponents() {
        tabs = new JTabbedPane();

        // ── Pestaña Listado ──────────────────────────────────────────
        JPanel pL = new JPanel(new BorderLayout(5, 5));
        pL.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel pBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtBuscar = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnNuevo  = new JButton("Nuevo Ingreso");
        pBuscar.add(new JLabel("Proveedor:")); pBuscar.add(txtBuscar);
        pBuscar.add(btnBuscar); pBuscar.add(btnNuevo);

        modeloListado = new DefaultTableModel(
            new String[]{"Id", "Proveedor", "Fecha", "Comprobante", "Total"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaListado = new JTable(modeloListado);
        tablaListado.setRowHeight(24);
        tablaListado.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaListado.getColumnModel().getColumn(0).setPreferredWidth(40);
        tablaListado.getColumnModel().getColumn(1).setPreferredWidth(180);
        tablaListado.getColumnModel().getColumn(2).setPreferredWidth(130);
        tablaListado.getColumnModel().getColumn(3).setPreferredWidth(120);
        tablaListado.getColumnModel().getColumn(4).setPreferredWidth(90);
        tablaListado.setSelectionBackground(AZUL_CLARO);
        tablaListado.setSelectionForeground(Color.BLACK);
        tablaListado.setGridColor(new Color(225, 225, 225));
        aplicarHeaderEstilo(tablaListado);

        // ── Pie del listado (paginación + mostrando) ──────────────────
        JPanel pPieListado = new JPanel(new BorderLayout());
        pPieListado.setBackground(Color.WHITE);

        JPanel pIzquierdaListado = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        pIzquierdaListado.setBackground(Color.WHITE);

        JLabel lblPagina = new JLabel("# Página");
        JComboBox<Integer> cmbPagina = new JComboBox<>();
        cmbPagina.addItem(1);

        JLabel lblRegistros = new JLabel("Total de registros por página");
        JComboBox<Integer> cmbRegistros = new JComboBox<>(new Integer[]{10});

        pIzquierdaListado.add(lblPagina);
        pIzquierdaListado.add(cmbPagina);
        pIzquierdaListado.add(lblRegistros);
        pIzquierdaListado.add(cmbRegistros);

        lblMostrando = new JLabel("");

        pPieListado.add(pIzquierdaListado, BorderLayout.WEST);
        pPieListado.add(lblMostrando, BorderLayout.EAST);

        pL.add(pBuscar, BorderLayout.NORTH);
        pL.add(new JScrollPane(tablaListado), BorderLayout.CENTER);
        pL.add(pPieListado, BorderLayout.SOUTH);

        // ── Pestaña Nuevo Ingreso ────────────────────────────────────
        JPanel pN = new JPanel(new BorderLayout(5, 5));
        pN.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        pN.setBackground(Color.WHITE);

        JPanel pCab = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pCab.setBackground(Color.WHITE);
        pCab.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AZUL_OSCURO),
            "Datos del ingreso",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 13), AZUL_OSCURO));
        cmbProveedor   = new JComboBox<>();
        cmbProveedor.setFont(new Font("Arial", Font.PLAIN, 13));
        txtComprobante = new JTextField(12);
        txtComprobante.setFont(new Font("Arial", Font.PLAIN, 13));
        pCab.add(new JLabel("Proveedor:"));   pCab.add(cmbProveedor);
        pCab.add(new JLabel("Comprobante:")); pCab.add(txtComprobante);

        JPanel pAgregar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        pAgregar.setBackground(Color.WHITE);
        pAgregar.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(AZUL_MEDIO),
            "Agregar producto",
            javax.swing.border.TitledBorder.LEFT,
            javax.swing.border.TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 13), AZUL_OSCURO));
        txtBuscarProducto = new JTextField(18);
        txtCantidad       = new JTextField(5);
        txtPrecio         = new JTextField(8);
        txtBuscarProducto.setFont(new Font("Arial", Font.PLAIN, 13));
        txtCantidad.setFont(new Font("Arial", Font.PLAIN, 13));
        txtPrecio.setFont(new Font("Arial", Font.PLAIN, 13));
        JButton btnAgregar  = new JButton("Agregar");
        JButton btnEliminar = new JButton("Eliminar");
        estilizarBotonPrimario(btnAgregar, AZUL_MEDIO);
        estilizarBotonSecundario(btnEliminar);
        pAgregar.add(new JLabel("Producto:"));  pAgregar.add(txtBuscarProducto);
        pAgregar.add(new JLabel("Cantidad:"));  pAgregar.add(txtCantidad);
        pAgregar.add(new JLabel("Precio:"));    pAgregar.add(txtPrecio);
        pAgregar.add(btnAgregar); pAgregar.add(btnEliminar);

        JPanel pTop = new JPanel(new BorderLayout(0, 4));
        pTop.setBackground(Color.WHITE);
        pTop.add(pCab,     BorderLayout.NORTH);
        pTop.add(pAgregar, BorderLayout.SOUTH);

        modeloDetalle = new DefaultTableModel(
            new String[]{"Id Producto", "Producto", "Cantidad", "Precio Compra", "Subtotal"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tablaDetalle = new JTable(modeloDetalle);
        tablaDetalle.setRowHeight(24);
        tablaDetalle.getColumnModel().getColumn(0).setPreferredWidth(80);
        tablaDetalle.getColumnModel().getColumn(1).setPreferredWidth(200);
        tablaDetalle.getColumnModel().getColumn(2).setPreferredWidth(70);
        tablaDetalle.getColumnModel().getColumn(3).setPreferredWidth(100);
        tablaDetalle.getColumnModel().getColumn(4).setPreferredWidth(90);
        tablaDetalle.setSelectionBackground(AZUL_CLARO);
        tablaDetalle.setSelectionForeground(Color.BLACK);
        tablaDetalle.setGridColor(new Color(225, 225, 225));
        aplicarHeaderEstilo(tablaDetalle);

        JPanel pPie = new JPanel(new BorderLayout());
        pPie.setBackground(Color.WHITE);

        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        pBotones.setBackground(Color.WHITE);

        JButton btnGuardar = new JButton("Guardar Ingreso");
        JButton btnLimpiar = new JButton("Limpiar");

        estilizarBotonPrimario(btnGuardar, AZUL_OSCURO);
        estilizarBotonSecundario(btnLimpiar);

        pBotones.add(btnGuardar);
        pBotones.add(btnLimpiar);

        lblTotal = new JLabel("Total: S/ 0.00", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setForeground(AZUL_OSCURO);

        pPie.add(pBotones, BorderLayout.WEST);
        pPie.add(lblTotal, BorderLayout.EAST);

        pN.add(pTop, BorderLayout.NORTH);
        pN.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);
        pN.add(pPie, BorderLayout.SOUTH);

        tabs.addTab("Listado", pL);
        tabs.addTab("Nuevo Ingreso", pN);
        setLayout(new BorderLayout());
        add(tabs, BorderLayout.CENTER);

        // ── Eventos ──────────────────────────────────────────────────
        btnBuscar.addActionListener(e -> cargarListado());
        btnNuevo.addActionListener(e -> { limpiar(); tabs.setSelectedIndex(1); });
        btnAgregar.addActionListener(e -> agregarProducto());
        txtBuscarProducto.addActionListener(e -> agregarProducto());
        btnEliminar.addActionListener(e -> {
            int fila = tablaDetalle.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione un producto."); return; }
            detalles.remove(fila);
            modeloDetalle.removeRow(fila);
            recalcularTotal();
        });
        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiar());
    }

    private void estilizarBotonPrimario(JButton b, Color color) {
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setContentAreaFilled(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        b.setMargin(new Insets(4, 12, 4, 12));
    }

    private void estilizarBotonSecundario(JButton b) {
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBackground(Color.WHITE);
        b.setForeground(AZUL_OSCURO);
        b.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(AZUL_OSCURO),
            BorderFactory.createEmptyBorder(6, 16, 6, 16)));
        b.setFocusPainted(false);
        b.setMargin(new Insets(4, 12, 4, 12));
    }

    private void aplicarHeaderEstilo(JTable t) {
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value,
                    boolean isSelected, boolean hasFocus,
                    int row, int column) {

                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                lbl.setBackground(AZUL_OSCURO);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 13));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AZUL_OSCURO));

                return lbl;
            }
        });
    }

    private void cargarProveedores() {
        cmbProveedor.removeAllItems();
        for (Proveedor p : daoP.listar("")) cmbProveedor.addItem(p);
    }

    private void cargarListado() {
        modeloListado.setRowCount(0);

        String filtro = txtBuscar.getText().trim();

        List<Ingreso> lista = dao.listar(filtro);

        for (Ingreso i : lista) {
            modeloListado.addRow(new Object[]{
                i.getId(),
                i.getProveedorNombre(),
                i.getFecha(),
                i.getComprobante(),
                String.format("S/ %.2f", i.getTotal())
            });
        }

        lblMostrando.setText(
            "Mostrando " + lista.size() +
            " de un total de " + lista.size() +
            " registros   "
        );
    }

    private void agregarProducto() {
        String texto = txtBuscarProducto.getText().trim();
        if (texto.isEmpty()) { JOptionPane.showMessageDialog(this, "Ingrese el nombre del producto."); return; }
        List<Producto> encontrados = daoArt.buscarParaVenta(texto);
        if (encontrados.isEmpty()) { JOptionPane.showMessageDialog(this, "Producto no encontrado."); return; }
        Producto prod;
        if (encontrados.size() == 1) {
            prod = encontrados.get(0);
        } else {
            Producto[] opciones = encontrados.toArray(new Producto[0]);
            prod = (Producto) JOptionPane.showInputDialog(this,
                "Seleccione el producto:", "Productos encontrados",
                JOptionPane.PLAIN_MESSAGE, null, opciones, opciones[0]);
            if (prod == null) return;
        }
        int cantidad;
        double precio;
        try {
            cantidad = Integer.parseInt(txtCantidad.getText().trim());
            precio   = Double.parseDouble(txtPrecio.getText().trim());
            if (cantidad <= 0 || precio <= 0) throw new NumberFormatException();
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Ingrese cantidad y precio válidos (mayores a 0).");
            return;
        }
        double subtotal = cantidad * precio;
        DetalleIngreso d = new DetalleIngreso();
        d.setProductoId(prod.getId());
        d.setProductoNombre(prod.getNombre());
        d.setCantidad(cantidad);
        d.setPrecioCompra(precio);
        d.setSubtotal(subtotal);
        detalles.add(d);
        modeloDetalle.addRow(new Object[]{
            prod.getId(), prod.getNombre(), cantidad,
            String.format("%.2f", precio), String.format("%.2f", subtotal)
        });
        txtBuscarProducto.setText("");
        txtCantidad.setText("");
        txtPrecio.setText("");
        recalcularTotal();
    }

    private void recalcularTotal() {
        total = detalles.stream().mapToDouble(DetalleIngreso::getSubtotal).sum();
        lblTotal.setText(String.format("Total: S/ %.2f", total));
    }

    private void guardar() {
        if (cmbProveedor.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Seleccione un proveedor."); return;
        }
        if (detalles.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Agregue al menos un producto."); return;
        }
        if (txtComprobante.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ingrese el número de comprobante."); return;
        }
        Proveedor prov = (Proveedor) cmbProveedor.getSelectedItem();
        Ingreso ingreso = new Ingreso();
        ingreso.setProveedorId(prov.getId());
        ingreso.setComprobante(txtComprobante.getText().trim());
        ingreso.setTotal(total);
        ingreso.setDetalles(detalles);
        if (dao.registrar(ingreso, usuario.getId())) {
            JOptionPane.showMessageDialog(this, "Ingreso registrado correctamente.");
            limpiar();
            cargarListado();
            tabs.setSelectedIndex(0);
        } else {
            JOptionPane.showMessageDialog(this, "Error al registrar el ingreso.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiar() {
        txtComprobante.setText("");
        txtBuscarProducto.setText("");
        txtCantidad.setText("");
        txtPrecio.setText("");
        detalles.clear();
        modeloDetalle.setRowCount(0);
        total = 0;
        lblTotal.setText("Total: S/ 0.00");
        if (cmbProveedor.getItemCount() > 0) cmbProveedor.setSelectedIndex(0);
    }
}
