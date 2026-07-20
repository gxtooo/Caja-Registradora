package vistas;

import datos.ProveedorDAO;
import entidades.Proveedor;
import javax.swing.*;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class ProveedorFrame extends JInternalFrame {

    private final ProveedorDAO dao = new ProveedorDAO();
    private int idSeleccionado = 0;
    private String nombreAnterior = "";

    private JTextField txtBuscar;
    private JButton btnBuscar, btnNuevo, btnEditar;
    private JTable tablaListado;
    private JLabel lblMostrando;

    private JTextField txtNombre, txtTelefono, txtEmail, txtDireccion;
    private JButton btnGuardar, btnLimpiar;

    private JTabbedPane tabs;

    public ProveedorFrame() {
    setTitle("Proveedores");
    setSize(950, 620);
    setClosable(true);
    setMaximizable(true);
    setIconifiable(true);
    setResizable(true);

    initComponents();
    cargarTabla();
}

    private void initComponents() {
        tabs = new JTabbedPane();
        tabs.addTab("Listado", crearPanelListado());
        tabs.addTab("Mantenimiento", crearPanelMantenimiento());
        getContentPane().add(tabs);
    }

    // ── TAB 1: LISTADO ──────────────────────────────────────────────
    private JTextField cboNumPagina, cboTotalPorPagina;
private JButton btnDesactivar, btnActivar;

private JPanel crearPanelListado() {
    JPanel panel = new JPanel(new BorderLayout());
    panel.setBackground(Color.WHITE);

    // ── Fila superior: buscar ──
    JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 15));
    top.setBackground(Color.WHITE);

    JLabel lbl = new JLabel("Nombre:");
    lbl.setFont(new Font("Arial", Font.PLAIN, 13));

    txtBuscar = new JTextField(20);
    txtBuscar.setPreferredSize(new Dimension(220, 28));

    btnBuscar = new JButton("Buscar");
    btnNuevo = new JButton("Nuevo");
    btnEditar = new JButton("Editar");

    top.add(lbl);
    top.add(txtBuscar);
    top.add(Box.createHorizontalStrut(30));
    top.add(btnBuscar);
    top.add(btnNuevo);
    top.add(btnEditar);

    panel.add(top, BorderLayout.NORTH);

    // ── Tabla ──
    String[] columnas = {"Id", "Nombre", "Teléfono", "Email", "Dirección", "Estado"};
    DefaultTableModel modeloVacio = new DefaultTableModel(null, columnas);
    tablaListado = new JTable(modeloVacio);
    tablaListado.setRowHeight(24);
    tablaListado.setSelectionBackground(new Color(210, 225, 245));

    tablaListado.getTableHeader().setDefaultRenderer(new javax.swing.table.DefaultTableCellRenderer() {
        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            JLabel lbl = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            lbl.setOpaque(true);
            lbl.setBackground(new Color(30, 55, 95));
            lbl.setForeground(Color.WHITE);
            lbl.setFont(new Font("Arial", Font.BOLD, 12));
            lbl.setHorizontalAlignment(SwingConstants.LEFT);
            lbl.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));
            return lbl;
        }
    });
    tablaListado.getTableHeader().setPreferredSize(new Dimension(0, 30));

    JScrollPane scroll = new JScrollPane(tablaListado);
    panel.add(scroll, BorderLayout.CENTER);

    // ── Panel inferior: paginación + botones + total ──
    JPanel inferior = new JPanel();
    inferior.setLayout(new BoxLayout(inferior, BoxLayout.Y_AXIS));
    inferior.setBackground(Color.WHITE);

    // Fila de paginación
    JPanel filaPaginacion = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 12));
    filaPaginacion.setBackground(Color.WHITE);

    JLabel lblPagina = new JLabel("# Página");
    lblPagina.setFont(new Font("Arial", Font.PLAIN, 13));
    cboNumPagina = new JTextField("1", 4);

    JLabel lblTotalPagina = new JLabel("Total de registros por página");
    lblTotalPagina.setFont(new Font("Arial", Font.PLAIN, 13));
    cboTotalPorPagina = new JTextField("10", 4);

    filaPaginacion.add(lblPagina);
    filaPaginacion.add(cboNumPagina);
    filaPaginacion.add(Box.createHorizontalStrut(40));
    filaPaginacion.add(lblTotalPagina);
    filaPaginacion.add(cboTotalPorPagina);

    inferior.add(filaPaginacion);

    // Fila de botones + total mostrado
    JPanel filaBotones = new JPanel(new BorderLayout());
    filaBotones.setBackground(Color.WHITE);
    filaBotones.setBorder(BorderFactory.createEmptyBorder(5, 15, 15, 15));

    JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
    izquierda.setBackground(Color.WHITE);
    btnDesactivar = new JButton("Desactivar");
    btnActivar = new JButton("Activar");
    izquierda.add(btnDesactivar);
    izquierda.add(btnActivar);

    lblMostrando = new JLabel("Mostrando 0 registros");
    lblMostrando.setFont(new Font("Arial", Font.PLAIN, 12));

    filaBotones.add(izquierda, BorderLayout.WEST);
    filaBotones.add(lblMostrando, BorderLayout.EAST);

    inferior.add(filaBotones);
    panel.add(inferior, BorderLayout.SOUTH);

    // ── Eventos ──
    btnBuscar.addActionListener(e -> {
        cboNumPagina.setText("1");
        cargarTabla();
    });
    btnNuevo.addActionListener(e -> {
        limpiarFormulario();
        tabs.setSelectedIndex(1);
    });
    btnEditar.addActionListener(e -> {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un registro de la tabla primero.");
            return;
        }
        tabs.setSelectedIndex(1);
    });
    btnDesactivar.addActionListener(e -> {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un registro de la tabla primero.");
            return;
        }
        if (dao.desactivar(idSeleccionado)) {
            JOptionPane.showMessageDialog(this, "Proveedor desactivado.");
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo desactivar el registro.");
        }
    });
    btnActivar.addActionListener(e -> {
        if (idSeleccionado == 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un registro de la tabla primero.");
            return;
        }
        if (dao.activar(idSeleccionado)) {
            JOptionPane.showMessageDialog(this, "Proveedor activado.");
            cargarTabla();
        } else {
            JOptionPane.showMessageDialog(this, "No se pudo activar el registro.");
        }
    });
    tablaListado.addMouseListener(new java.awt.event.MouseAdapter() {
        @Override
        public void mouseClicked(java.awt.event.MouseEvent evt) {
            int fila = tablaListado.getSelectedRow();
            if (fila >= 0) {
                idSeleccionado = Integer.parseInt(tablaListado.getValueAt(fila, 0).toString());
                txtNombre.setText(tablaListado.getValueAt(fila, 1).toString());
                txtTelefono.setText(tablaListado.getValueAt(fila, 2).toString());
                txtEmail.setText(tablaListado.getValueAt(fila, 3).toString());
                txtDireccion.setText(tablaListado.getValueAt(fila, 4).toString());
                nombreAnterior = txtNombre.getText();
            }
        }
    });

    return panel;
}

    // ── TAB 2: MANTENIMIENTO ────────────────────────────────────────
    private JPanel crearPanelMantenimiento() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        JPanel sidebar = new JPanel(new GridBagLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, new Color(25, 55, 110),
                        0, getHeight(), new Color(45, 85, 150));
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        sidebar.setPreferredSize(new Dimension(220, 0));

        JPanel contenidoSidebar = new JPanel();
        contenidoSidebar.setOpaque(false);
        contenidoSidebar.setLayout(new BoxLayout(contenidoSidebar, BoxLayout.Y_AXIS));

        JLabel icono = new JLabel("\uD83D\uDE9A"); // 🚚
        icono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        icono.setForeground(Color.WHITE);
        icono.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel titulo = new JLabel("<html><center>Gestión de<br>Proveedores</center></html>");
        titulo.setFont(new Font("Arial", Font.BOLD, 16));
        titulo.setForeground(Color.WHITE);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        titulo.setBorder(BorderFactory.createEmptyBorder(15, 0, 0, 0));

        contenidoSidebar.add(Box.createVerticalGlue());
        contenidoSidebar.add(icono);
        contenidoSidebar.add(titulo);
        contenidoSidebar.add(Box.createVerticalGlue());

        sidebar.add(contenidoSidebar);
        panel.add(sidebar, BorderLayout.WEST);

        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));

        GridBagConstraints gc = new GridBagConstraints();
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.gridx = 0;

        JLabel lblTituloForm = new JLabel("Datos del proveedor");
        lblTituloForm.setFont(new Font("Arial", Font.BOLD, 16));
        lblTituloForm.setForeground(new Color(30, 55, 95));
        gc.gridy = 0;
        gc.insets = new Insets(0, 0, 20, 0);
        formPanel.add(lblTituloForm, gc);

        txtNombre = campoConLabel(formPanel, gc, "Nombre:", 1);
        txtTelefono = campoConLabel(formPanel, gc, "Teléfono:", 2);
        txtEmail = campoConLabel(formPanel, gc, "Email:", 3);
        txtDireccion = campoConLabel(formPanel, gc, "Dirección:", 4);

        JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        botones.setOpaque(false);

        btnGuardar = new JButton("Guardar") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? new Color(200, 100, 0) : new Color(230, 126, 34));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btnGuardar.setFont(new Font("Arial", Font.BOLD, 13));
        btnGuardar.setPreferredSize(new Dimension(120, 36));
        btnGuardar.setBorderPainted(false);
        btnGuardar.setFocusPainted(false);
        btnGuardar.setContentAreaFilled(false);
        btnGuardar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setFont(new Font("Arial", Font.PLAIN, 13));
        btnLimpiar.setPreferredSize(new Dimension(120, 36));
        btnLimpiar.setBackground(Color.WHITE);
        btnLimpiar.setForeground(new Color(30, 55, 95));
        btnLimpiar.setBorder(new LineBorder(new Color(30, 55, 95), 1));
        btnLimpiar.setFocusPainted(false);

        botones.add(btnGuardar);
botones.add(btnLimpiar);
gc.gridy = 9;
gc.insets = new Insets(15, 0, 0, 0);
formPanel.add(botones, gc);

        JPanel derecha = new JPanel(new BorderLayout());
        derecha.setBackground(Color.WHITE);
        JPanel lineaVertical = new JPanel();
        lineaVertical.setBackground(new Color(230, 126, 34));
        lineaVertical.setPreferredSize(new Dimension(3, 0));
        JPanel lineaWrap = new JPanel(new BorderLayout());
        lineaWrap.setBackground(Color.WHITE);
        lineaWrap.setBorder(BorderFactory.createEmptyBorder(40, 0, 40, 0));
        lineaWrap.add(lineaVertical, BorderLayout.CENTER);
        derecha.add(lineaWrap, BorderLayout.WEST);
        derecha.add(formPanel, BorderLayout.CENTER);

        panel.add(derecha, BorderLayout.CENTER);

        btnGuardar.addActionListener(e -> guardar());
        btnLimpiar.addActionListener(e -> limpiarFormulario());

        return panel;
    }

    private JTextField campoConLabel(JPanel formPanel, GridBagConstraints gc, String texto, int fila) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.BOLD, 13));
        lbl.setForeground(new Color(60, 70, 90));
        gc.gridy = fila * 2 - 1;
        gc.insets = new Insets(0, 0, 4, 0);
        formPanel.add(lbl, gc);

        JTextField txt = new JTextField();
        txt.setPreferredSize(new Dimension(350, 34));
        txt.setFont(new Font("Arial", Font.PLAIN, 13));
        txt.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(190, 200, 220), 1, true),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
        gc.gridy = fila * 2;
        gc.insets = new Insets(0, 0, 14, 0);
        formPanel.add(txt, gc);

        return txt;
    }

    // ── LÓGICA (llama directo al DAO, sin capa de negocio) ────────────
    private void cargarTabla() {
    String texto = txtBuscar.getText();
    int totalPorPagina;
    int numPagina;
    try {
        totalPorPagina = Integer.parseInt(cboTotalPorPagina.getText().trim());
        numPagina = Integer.parseInt(cboNumPagina.getText().trim());
    } catch (NumberFormatException e) {
        totalPorPagina = 10;
        numPagina = 1;
        cboTotalPorPagina.setText("10");
        cboNumPagina.setText("1");
    }

    java.util.List<Proveedor> lista = dao.listar(texto, totalPorPagina, numPagina);
    int totalRegistros = dao.total(texto);

    String[] columnas = {"Id", "Nombre", "Teléfono", "Email", "Dirección", "Estado"};
    DefaultTableModel modelo = new DefaultTableModel(null, columnas);
    for (Proveedor p : lista) {
        modelo.addRow(new Object[]{p.getId(), p.getNombre(), p.getTelefono(), p.getEmail(), p.getDireccion(), p.getEstado()});
    }
    tablaListado.setModel(modelo);
    lblMostrando.setText("Mostrando " + lista.size() + " de un total de " + totalRegistros + " registros");
    limpiarFormulario();
}

    private void limpiarFormulario() {
        idSeleccionado = 0;
        nombreAnterior = "";
        txtNombre.setText("");
        txtTelefono.setText("");
        txtEmail.setText("");
        txtDireccion.setText("");
    }

    private void guardar() {
        String nombre = txtNombre.getText().trim();
        String telefono = txtTelefono.getText().trim();
        String email = txtEmail.getText().trim();
        String direccion = txtDireccion.getText().trim();

        if (nombre.isEmpty()) {
            JOptionPane.showMessageDialog(this, "El nombre es obligatorio.");
            return;
        }

        boolean exito;
        if (idSeleccionado == 0) {
            if (dao.existe(nombre)) {
                JOptionPane.showMessageDialog(this, "El proveedor ya existe.");
                return;
            }
            Proveedor p = new Proveedor();
            p.setNombre(nombre);
            p.setTelefono(telefono);
            p.setEmail(email);
            p.setDireccion(direccion);
            exito = dao.insertar(p);
        } else {
            if (!nombre.equals(nombreAnterior) && dao.existe(nombre)) {
                JOptionPane.showMessageDialog(this, "El proveedor ya existe.");
                return;
            }
            Proveedor p = new Proveedor();
            p.setId(idSeleccionado);
            p.setNombre(nombre);
            p.setTelefono(telefono);
            p.setEmail(email);
            p.setDireccion(direccion);
            exito = dao.actualizar(p);
        }

        if (exito) {
            JOptionPane.showMessageDialog(this, "Proveedor guardado correctamente.");
            cargarTabla();
            tabs.setSelectedIndex(0);
        } else {
            JOptionPane.showMessageDialog(this, "Error al guardar el proveedor.");
        }
    }
}