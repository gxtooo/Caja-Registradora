package vistas;

import datos.CategoriaDAO;
import datos.ProductoDAO;
import entidades.Categoria;
import entidades.Producto;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.util.List;

public class ProductoFrame extends JInternalFrame {

    private JTabbedPane      tabs;
    private JTable           tabla;
    private DefaultTableModel modelo;
    private JTextField txtBuscar, txtNombre, txtPrecio, txtStock;
    private JComboBox<String> cmbEstado;
    private JComboBox<Categoria> cmbCategoria;
    private JComboBox<Integer>   cmbPagina, cmbPorPagina;
    private JLabel           lblTotal;
    private int              idSeleccionado = -1;
    private ProductoDAO      dao  = new ProductoDAO();
    private CategoriaDAO     daoC = new CategoriaDAO();

    private static final Color AZUL_OSCURO = new Color(35, 65, 120);
    private static final Color AZUL_MEDIO  = new Color(60, 110, 190);
    private static final Color AZUL_CLARO  = new Color(225, 235, 250);
    private static final Color NARANJA     = new Color(230, 126, 34);

    public ProductoFrame() {
        super("Productos", true, true, true, true);
        setSize(800, 600);
        initComponents();
        cargarCategorias();
        actualizarPaginacion();
        cargarTabla();
        tabs.setSelectedIndex(0);
    }

    private void initComponents() {
        tabs = new JTabbedPane();

        // ── Listado ──────────────────────────────────────────────────
        JPanel pL = new JPanel(new BorderLayout(5, 5));
        pL.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel pBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtBuscar = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnNuevo  = new JButton("Nuevo");
        JButton btnEditar = new JButton("Editar");
        pBuscar.add(new JLabel("Nombre:")); pBuscar.add(txtBuscar);
        pBuscar.add(btnBuscar); pBuscar.add(btnNuevo); pBuscar.add(btnEditar);

        modelo = new DefaultTableModel(
            new String[]{"Id","Categoría","Nombre","Precio Venta","Stock","Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(70);
        tabla.setSelectionBackground(AZUL_CLARO);
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setGridColor(new Color(225, 225, 225));
        aplicarHeaderEstilo(tabla);

        JPanel pPag = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        cmbPagina    = new JComboBox<>(new Integer[]{1});
        cmbPorPagina = new JComboBox<>(new Integer[]{5, 10, 20, 50});
        cmbPorPagina.setSelectedItem(10);
        pPag.add(new JLabel("# Página")); pPag.add(cmbPagina);
        pPag.add(new JLabel("Total de registros por página")); pPag.add(cmbPorPagina);

        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        JButton btnDesactivar = new JButton("Desactivar");
        JButton btnActivar    = new JButton("Activar");
        pBotones.add(btnDesactivar); pBotones.add(btnActivar);
        lblTotal = new JLabel("", SwingConstants.RIGHT);

        JPanel pSur = new JPanel(new BorderLayout());
        pSur.add(pPag,     BorderLayout.NORTH);
        pSur.add(pBotones, BorderLayout.WEST);
        pSur.add(lblTotal, BorderLayout.EAST);

        pL.add(pBuscar, BorderLayout.NORTH);
        pL.add(new JScrollPane(tabla), BorderLayout.CENTER);
        pL.add(pSur, BorderLayout.SOUTH);

        // ── Mantenimiento ────────────────────────────────────────────
        JPanel pMantRoot = new JPanel(new BorderLayout());
        pMantRoot.setBackground(Color.WHITE);

        // Franja lateral
        JPanel pFranja = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, AZUL_OSCURO, 0, getHeight(), AZUL_MEDIO);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        pFranja.setPreferredSize(new Dimension(220, 0));
        pFranja.setOpaque(false);

        JLabel lblIcono = new JLabel("\uD83D\uDCE6", SwingConstants.CENTER); // caja/paquete
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        lblIcono.setForeground(Color.WHITE);

        JLabel lblTituloFranja = new JLabel("<html><center>Gestión de<br>Artículos</center></html>", SwingConstants.CENTER);
        lblTituloFranja.setFont(new Font("Arial", Font.BOLD, 17));
        lblTituloFranja.setForeground(Color.WHITE);

        JPanel pTextoFranja = new JPanel();
        pTextoFranja.setOpaque(false);
        pTextoFranja.setLayout(new BoxLayout(pTextoFranja, BoxLayout.Y_AXIS));
        lblIcono.setAlignmentX(Component.CENTER_ALIGNMENT);
        lblTituloFranja.setAlignmentX(Component.CENTER_ALIGNMENT);
        pTextoFranja.add(lblIcono);
        pTextoFranja.add(Box.createVerticalStrut(12));
        pTextoFranja.add(lblTituloFranja);

        GridBagConstraints gcF = new GridBagConstraints();
        pFranja.add(pTextoFranja, gcF);

        // Panel derecho formulario
        JPanel pFormularioContenedor = new JPanel(new GridBagLayout());
        pFormularioContenedor.setBackground(Color.WHITE);

        JPanel pM = new JPanel(new GridBagLayout());
        pM.setBackground(Color.WHITE);
        pM.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, NARANJA),
            BorderFactory.createEmptyBorder(24, 28, 24, 36)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel lblEncabezado = new JLabel("Datos del artículo");
        lblEncabezado.setFont(new Font("Arial", Font.BOLD, 18));
        lblEncabezado.setForeground(AZUL_OSCURO);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.insets = new Insets(0, 8, 18, 8);
        pM.add(lblEncabezado, g);

        g.gridwidth = 1;
        g.insets = new Insets(8, 8, 8, 8);

        cmbCategoria  = new JComboBox<>();
        txtNombre     = new JTextField(28);
        txtPrecio     = new JTextField(28);
        txtStock      = new JTextField(28);
        cmbEstado     = new JComboBox<>(new String[]{"Activo", "Inactivo"});
        cmbCategoria.setFont(new Font("Arial", Font.PLAIN, 14));
        cmbEstado.setFont(new Font("Arial", Font.PLAIN, 14));
        estilizarCampo(txtNombre);
        estilizarCampo(txtPrecio);
        estilizarCampo(txtStock);

        int row = 1;
        row = addRowTarjeta(pM, g, row, "Categoría:",    cmbCategoria);
        row = addRowTarjeta(pM, g, row, "Nombre:",       txtNombre);
        row = addRowTarjeta(pM, g, row, "Precio venta:", txtPrecio);
        row = addRowTarjeta(pM, g, row, "Stock:",        txtStock);
        row = addRowTarjeta(pM, g, row, "Estado:",       cmbEstado);

        JPanel pBotMant = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pBotMant.setOpaque(false);
        JButton btnGuardar = new JButton("Guardar");
        JButton btnLimpiar = new JButton("Limpiar");
        estilizarBotonPrimario(btnGuardar, NARANJA);
        estilizarBotonSecundario(btnLimpiar, AZUL_OSCURO, AZUL_MEDIO);
        pBotMant.add(btnGuardar); pBotMant.add(btnLimpiar);
        g.gridx = 1; g.gridy = row; g.insets = new Insets(20, 8, 8, 8);
        pM.add(pBotMant, g);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 1; gc.weighty = 1; gc.anchor = GridBagConstraints.CENTER;
        pFormularioContenedor.add(pM, gc);

        pMantRoot.add(pFranja, BorderLayout.WEST);
        pMantRoot.add(pFormularioContenedor, BorderLayout.CENTER);

        tabs.addTab("Listado",       pL);
        tabs.addTab("Mantenimiento", pMantRoot);
        add(tabs);

        // ── Eventos ──────────────────────────────────────────────────
        btnBuscar.addActionListener(e -> { actualizarPaginacion(); cargarTabla(); });
        txtBuscar.addActionListener(e -> { actualizarPaginacion(); cargarTabla(); });
        cmbPagina.addActionListener(e    -> cargarTabla());
        cmbPorPagina.addActionListener(e -> { actualizarPaginacion(); cargarTabla(); });

        btnNuevo.addActionListener(e -> {
            idSeleccionado = -1;
            limpiarMant();
            cargarCategorias();
            tabs.setSelectedIndex(1);
        });
        btnEditar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this,"Seleccione un artículo."); return; }
            idSeleccionado = (int) modelo.getValueAt(fila, 0);
            cargarCategorias();
            txtNombre.setText((String) modelo.getValueAt(fila, 2));
            txtPrecio.setText(String.valueOf(modelo.getValueAt(fila, 3)));
            txtStock.setText(String.valueOf(modelo.getValueAt(fila, 4)));
            tabs.setSelectedIndex(1);
        });
        btnDesactivar.addActionListener(e -> cambiarEstado("Inactivo"));
        btnActivar.addActionListener(e    -> cambiarEstado("Activo"));
        btnGuardar.addActionListener(e    -> guardar());
        btnLimpiar.addActionListener(e    -> limpiarMant());
    }

    // ── Helpers de diseño ────────────────────────────────────────────
    private int addRowTarjeta(JPanel p, GridBagConstraints g, int row, String lbl, Component c) {
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("Arial", Font.BOLD, 14));
        l.setForeground(AZUL_OSCURO);
        g.gridx = 0; g.gridy = row; p.add(l, g);
        g.gridx = 1; p.add(c, g);
        return row + 1;
    }

    private void estilizarCampo(JTextField t) {
        t.setFont(new Font("Arial", Font.PLAIN, 14));
        t.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190, 200, 220)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)));
    }

    private void estilizarBotonPrimario(JButton b, Color color) {
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(120, 36));
    }

    private void estilizarBotonSecundario(JButton b, Color texto, Color borde) {
        b.setFont(new Font("Arial", Font.PLAIN, 13));
        b.setBackground(Color.WHITE);
        b.setForeground(texto);
        b.setBorder(BorderFactory.createLineBorder(borde));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(120, 36));
    }

    // Solución para cabeceras en Windows (Look & Feel ignora setBackground)
    private void aplicarHeaderEstilo(JTable t) {
        JTableHeader header = t.getTableHeader();
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(AZUL_OSCURO);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 13));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, AZUL_MEDIO));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setPreferredSize(new Dimension(lbl.getPreferredSize().width, 28));
                return lbl;
            }
        });
    }

    // ── Lógica ───────────────────────────────────────────────────────
    private void cargarTabla() {
        modelo.setRowCount(0);
        String filtro     = txtBuscar.getText().trim();
        Integer paginaObj = (Integer) cmbPagina.getSelectedItem();
        int pagina        = (paginaObj == null) ? 1 : paginaObj;
        int porPagina     = (Integer) cmbPorPagina.getSelectedItem();
        List<Producto> lista = dao.listar(filtro, pagina, porPagina);
        for (Producto p : lista)
            modelo.addRow(new Object[]{p.getId(), p.getCategoriaNombre(), p.getNombre(),
                    p.getPrecioVenta(), p.getStock(), p.getEstado()});
        int total = dao.contarTotal(filtro);
        lblTotal.setText("Mostrando " + lista.size() + " de un total de " + total + " registros   ");
    }

    private void actualizarPaginacion() {
        String filtro   = txtBuscar.getText().trim();
        int total       = dao.contarTotal(filtro);
        int porPagina   = (Integer) cmbPorPagina.getSelectedItem();
        int paginas     = Math.max(1, (int) Math.ceil((double) total / porPagina));
        cmbPagina.removeAllItems();
        for (int i = 1; i <= paginas; i++) cmbPagina.addItem(i);
        if (cmbPagina.getItemCount() > 0) cmbPagina.setSelectedIndex(0);
    }

    private void cargarCategorias() {
        cmbCategoria.removeAllItems();
        List<Categoria> lista = daoC.listarActivas();
        for (Categoria c : lista) cmbCategoria.addItem(c);
    }

    private void cambiarEstado(String estado) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this,"Seleccione un artículo."); return; }
        int id = (int) modelo.getValueAt(fila, 0);
        if (dao.cambiarEstado(id, estado)) {
            cargarTabla();
            JOptionPane.showMessageDialog(this,"Estado actualizado.");
        }
    }

    private void guardar() {
        if (txtNombre.getText().trim().isEmpty() || txtPrecio.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,"Nombre y precio son obligatorios."); return;
        }
        try {
            Producto p = new Producto();
            p.setNombre(txtNombre.getText().trim());
            p.setPrecioVenta(Double.parseDouble(txtPrecio.getText().trim()));
            p.setStock(txtStock.getText().trim().isEmpty() ? 0 : Integer.parseInt(txtStock.getText().trim()));
            p.setEstado((String) cmbEstado.getSelectedItem());
            Categoria cat = (Categoria) cmbCategoria.getSelectedItem();
            if (cat == null) {
                JOptionPane.showMessageDialog(this, "Debe seleccionar una categoría.");
                return;
            }
            p.setCategoriaId(cat.getId());
            boolean ok;
            if (idSeleccionado >= 0) { p.setId(idSeleccionado); ok = dao.actualizar(p); }
            else                     { ok = dao.insertar(p); }
            if (ok) {
                JOptionPane.showMessageDialog(this,"Guardado correctamente.");
                limpiarMant(); cargarTabla(); tabs.setSelectedIndex(0);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this,"Precio y stock deben ser numéricos.","Error",JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarMant() {
        idSeleccionado = -1;
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        cmbEstado.setSelectedIndex(0);
    }
}