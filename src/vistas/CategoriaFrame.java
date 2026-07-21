package vistas;

import datos.CategoriaDAO;
import entidades.Categoria;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaFrame extends JInternalFrame {

    private JTabbedPane  tabs;
    private JTable       tabla;
    private DefaultTableModel modelo;
    private JTextField   txtBuscar, txtNombre, txtDescripcion;
    private JLabel       lblTotal;
    private int          idSeleccionado = -1;
    private CategoriaDAO dao            = new CategoriaDAO();

    // --- Paginación ---
    private JComboBox<Integer> cbPagina;
    private JComboBox<Integer> cbPorPagina;
    private List<Categoria>   listaCompleta = new ArrayList<>();
    private int                paginaActual = 1;
    private int                registrosPorPagina = 10;
    private boolean            actualizandoCombo = false;

    private static final Color AZUL_OSCURO = new Color(35, 65, 120);
    private static final Color AZUL_MEDIO  = new Color(60, 110, 190);
    private static final Color AZUL_CLARO  = new Color(225, 235, 250);
    private static final Color NARANJA     = new Color(230, 126, 34);

    public CategoriaFrame() {
        super("Categorías", true, true, true, true);
        initComponents();
        cargarTabla("");
    }

    private void initComponents() {
        tabs = new JTabbedPane();

        // ── Listado ──────────────────────────────────────────────────
        JPanel pListado = new JPanel(new BorderLayout(5, 5));
        pListado.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        JPanel pBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 4));
        txtBuscar = new JTextField(20);
        JButton btnBuscar = new JButton("Buscar");
        JButton btnNuevo  = new JButton("Nuevo");
        JButton btnEditar = new JButton("Editar");
        pBuscar.add(new JLabel("Nombre:"));
        pBuscar.add(txtBuscar);
        pBuscar.add(btnBuscar);
        pBuscar.add(btnNuevo);
        pBuscar.add(btnEditar);

        modelo = new DefaultTableModel(new String[]{"Id", "Nombre", "Descripción", "Estado"}, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(280);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(80);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(24);
        tabla.setSelectionBackground(AZUL_CLARO);
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setGridColor(new Color(225, 225, 225));
        aplicarHeaderEstilo(tabla);

        // ---------- Panel inferior: botones + paginación (izquierda) / total (derecha) ----------
        JButton btnDesactivar = new JButton("Desactivar");
        JButton btnActivar    = new JButton("Activar");
        JPanel pBotones = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        pBotones.add(btnDesactivar);
        pBotones.add(btnActivar);

        cbPagina = new JComboBox<>();
        cbPorPagina = new JComboBox<>(new Integer[]{10, 20, 50, 100});
        cbPorPagina.setSelectedItem(registrosPorPagina);

        JPanel filaCombos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filaCombos.add(new JLabel("# Página"));
        filaCombos.add(cbPagina);
        filaCombos.add(new JLabel("Total de registros por página"));
        filaCombos.add(cbPorPagina);

        JPanel pIzquierda = new JPanel();
        pIzquierda.setLayout(new BoxLayout(pIzquierda, BoxLayout.Y_AXIS));
        pIzquierda.add(filaCombos);
        pIzquierda.add(pBotones);

        lblTotal = new JLabel("", SwingConstants.RIGHT);
        JPanel pTotalContenedor = new JPanel(new BorderLayout());
        pTotalContenedor.add(lblTotal, BorderLayout.SOUTH);

        JPanel pPie = new JPanel(new BorderLayout());
        pPie.add(pIzquierda, BorderLayout.WEST);
        pPie.add(pTotalContenedor, BorderLayout.EAST);
        // ------------------------------------------------------------------------------------------

        pListado.add(pBuscar, BorderLayout.NORTH);
        pListado.add(new JScrollPane(tabla), BorderLayout.CENTER);
        pListado.add(pPie, BorderLayout.SOUTH);

        // ── Mantenimiento ─────────────────────────────────────────────
        JPanel pMantRoot = new JPanel(new BorderLayout());
        pMantRoot.setBackground(Color.WHITE);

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

        JLabel lblIcono = new JLabel("\uD83D\uDCC1", SwingConstants.CENTER);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        lblIcono.setForeground(Color.WHITE);

        JLabel lblTituloFranja = new JLabel("<html><center>Gestión de<br>Categorías</center></html>", SwingConstants.CENTER);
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
        pFranja.add(pTextoFranja);

        JPanel pFormularioContenedor = new JPanel(new GridBagLayout());
        pFormularioContenedor.setBackground(Color.WHITE);

        JPanel pMant = new JPanel(new GridBagLayout());
        pMant.setBackground(Color.WHITE);
        pMant.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, NARANJA),
            BorderFactory.createEmptyBorder(24, 28, 24, 36)
        ));

        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(8, 8, 8, 8);
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel lblEncabezado = new JLabel("Datos de la categoría");
        lblEncabezado.setFont(new Font("Arial", Font.BOLD, 18));
        lblEncabezado.setForeground(AZUL_OSCURO);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.insets = new Insets(0, 8, 18, 8);
        pMant.add(lblEncabezado, g);

        g.gridwidth = 1; g.insets = new Insets(8, 8, 8, 8);

        txtNombre      = new JTextField(28);
        txtDescripcion = new JTextField(28);
        estilizarCampo(txtNombre);
        estilizarCampo(txtDescripcion);

        int row = 1;
        row = addRowTarjeta(pMant, g, row, "Nombre:",      txtNombre);
        row = addRowTarjeta(pMant, g, row, "Descripción:", txtDescripcion);

        JPanel pBotMant = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pBotMant.setOpaque(false);
        JButton btnGuardar = new JButton("Guardar");
        JButton btnLimpiar = new JButton("Limpiar");
        estilizarBotonPrimario(btnGuardar, NARANJA);
        estilizarBotonSecundario(btnLimpiar);
        pBotMant.add(btnGuardar);
        pBotMant.add(btnLimpiar);
        g.gridx = 1; g.gridy = row; g.insets = new Insets(20, 8, 8, 8);
        pMant.add(pBotMant, g);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 1; gc.weighty = 1; gc.anchor = GridBagConstraints.CENTER;
        pFormularioContenedor.add(pMant, gc);

        pMantRoot.add(pFranja, BorderLayout.WEST);
        pMantRoot.add(pFormularioContenedor, BorderLayout.CENTER);

        tabs.addTab("Listado",       pListado);
        tabs.addTab("Mantenimiento", pMantRoot);
        add(tabs);

        // ── Eventos ──────────────────────────────────────────────────
        btnBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText().trim()));
        txtBuscar.addActionListener(e -> cargarTabla(txtBuscar.getText().trim()));

        btnNuevo.addActionListener(e -> {
            idSeleccionado = -1;
            txtNombre.setText("");
            txtDescripcion.setText("");
            tabs.setSelectedIndex(1);
        });

        btnEditar.addActionListener(e -> {
            int fila = tabla.getSelectedRow();
            if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione una categoría."); return; }
            idSeleccionado = (int) modelo.getValueAt(fila, 0);
            txtNombre.setText((String) modelo.getValueAt(fila, 1));
            txtDescripcion.setText((String) modelo.getValueAt(fila, 2));
            tabs.setSelectedIndex(1);
        });

        btnDesactivar.addActionListener(e -> cambiarEstado("Inactivo"));
        btnActivar.addActionListener(e    -> cambiarEstado("Activo"));
        btnGuardar.addActionListener(e    -> guardar());
        btnLimpiar.addActionListener(e -> {
            idSeleccionado = -1;
            txtNombre.setText("");
            txtDescripcion.setText("");
        });

        // ---------- Listeners de paginación ----------
        cbPagina.addActionListener(e -> {
            if (actualizandoCombo || cbPagina.getSelectedItem() == null) return;
            paginaActual = (Integer) cbPagina.getSelectedItem();
            mostrarPagina();
        });

        cbPorPagina.addActionListener(e -> {
            if (cbPorPagina.getSelectedItem() == null) return;
            registrosPorPagina = (Integer) cbPorPagina.getSelectedItem();
            paginaActual = 1;
            actualizarComboPaginas();
            mostrarPagina();
        });
        // -----------------------------------------------
    }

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
    b.setFont(new Font("Arial", Font.BOLD, 13));
    b.setBackground(color);
    b.setForeground(Color.WHITE);
    b.setOpaque(true);
    b.setBorderPainted(false);
    b.setFocusPainted(false);

    b.setPreferredSize(new Dimension(150, 36));
    b.setMinimumSize(new Dimension(150, 36));
    b.setMaximumSize(new Dimension(150, 36));
}

    private void estilizarBotonSecundario(JButton b) {
    b.setFont(new Font("Arial", Font.PLAIN, 13));
    b.setBackground(Color.WHITE);
    b.setForeground(AZUL_OSCURO);
    b.setBorder(BorderFactory.createLineBorder(AZUL_MEDIO));
    b.setFocusPainted(false);

    b.setPreferredSize(new Dimension(150, 36));
    b.setMinimumSize(new Dimension(150, 36));
    b.setMaximumSize(new Dimension(150, 36));
}

    private void aplicarHeaderEstilo(JTable t) {
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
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
                return lbl;
            }
        });
    }

    private void cargarTabla(String filtro) {
        listaCompleta = dao.listar(filtro);
        paginaActual = 1;
        actualizarComboPaginas();
        mostrarPagina();
    }

    private void actualizarComboPaginas(){
        int totalPaginas = (int) Math.ceil(listaCompleta.size() / (double) registrosPorPagina);
        if (totalPaginas < 1) totalPaginas = 1;

        actualizandoCombo = true;
        cbPagina.removeAllItems();
        for (int i = 1; i <= totalPaginas; i++) {
            cbPagina.addItem(i);
        }
        cbPagina.setSelectedItem(paginaActual);
        actualizandoCombo = false;
    }

    private void mostrarPagina(){
        modelo.setRowCount(0);

        int inicio = (paginaActual - 1) * registrosPorPagina;
        int fin = Math.min(inicio + registrosPorPagina, listaCompleta.size());

        for (int i = inicio; i < fin; i++) {
            Categoria c = listaCompleta.get(i);
            modelo.addRow(new Object[]{
                c.getId(), c.getNombre(), c.getDescripcion(),
                c.getEstado() != null ? c.getEstado() : "Activo"
            });
        }

        int mostrados = Math.max(0, fin - inicio);
        lblTotal.setText("Mostrando " + mostrados + " de un total de " + listaCompleta.size() + " registros   ");
    }

    private void cambiarEstado(String estado) {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { JOptionPane.showMessageDialog(this, "Seleccione una categoría."); return; }
        int id = (int) modelo.getValueAt(fila, 0);
        if (dao.cambiarEstado(id, estado)) {
            cargarTabla(txtBuscar.getText().trim());
            JOptionPane.showMessageDialog(this, "Estado actualizado.");
        }
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        if (nombre.isEmpty()) { JOptionPane.showMessageDialog(this, "El nombre es obligatorio."); return; }
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(txtDescripcion.getText().trim());
        boolean ok;
        if (idSeleccionado < 0) ok = dao.insertar(c);
        else { c.setId(idSeleccionado); ok = dao.actualizar(c); }
        if (ok) {
            JOptionPane.showMessageDialog(this, "Guardado correctamente.");
            idSeleccionado = -1;
            txtNombre.setText(""); txtDescripcion.setText("");
            cargarTabla("");
            tabs.setSelectedIndex(0);
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}