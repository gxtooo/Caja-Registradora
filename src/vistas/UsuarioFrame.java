package vistas;

import datos.UsuarioDAO;
import entidades.Usuario;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class UsuarioFrame extends JInternalFrame {

    private JTabbedPane      tabs;
    private JTable           tabla;
    private DefaultTableModel modelo;
    private JTextField       txtBuscar, txtNombre, txtUsuario;
    private JPasswordField   txtPassword;
    private JComboBox<String> cmbRol;
    private JLabel           lblTotal;
    private int              idSeleccionado = -1;
    private UsuarioDAO       dao = new UsuarioDAO();

    // --- Paginación ---
    private JComboBox<Integer> cbPagina;
    private JComboBox<Integer> cbPorPagina;
    private List<Usuario>     listaCompleta = new ArrayList<>();
    private int                paginaActual = 1;
    private int                registrosPorPagina = 10;
    private boolean            actualizandoCombo = false;

    private static final Color AZUL_OSCURO = new Color(35, 65, 120);
    private static final Color AZUL_MEDIO  = new Color(60, 110, 190);
    private static final Color AZUL_CLARO  = new Color(225, 235, 250);
    private static final Color NARANJA     = new Color(230, 126, 34);

    public UsuarioFrame() {
        super("Usuarios", true, true, true, true);
        initComponents();
        cargarTabla("");
    }

    private void initComponents() {
        tabs = new JTabbedPane();

        JPanel pL = new JPanel(new BorderLayout(5,5));
        pL.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));

        JPanel pB = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        txtBuscar = new JTextField(20);
        JButton btnBuscar=new JButton("Buscar"),btnNuevo=new JButton("Nuevo"),btnEditar=new JButton("Editar");
        pB.add(new JLabel("Nombre:")); pB.add(txtBuscar); pB.add(btnBuscar); pB.add(btnNuevo); pB.add(btnEditar);

        modelo = new DefaultTableModel(new String[]{"Id","Nombre","Usuario","Rol"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        tabla = new JTable(modelo);
        tabla.setRowHeight(24);
        tabla.setSelectionBackground(AZUL_CLARO);
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setGridColor(new Color(225,225,225));
        aplicarHeaderEstilo(tabla);

        // ---------- Panel inferior: paginación (izquierda) + total (derecha) ----------
        lblTotal = new JLabel("", SwingConstants.RIGHT);

        cbPagina = new JComboBox<>();
        cbPorPagina = new JComboBox<>(new Integer[]{10, 20, 50, 100});
        cbPorPagina.setSelectedItem(registrosPorPagina);

        JPanel filaCombos = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        filaCombos.add(new JLabel("# Página"));
        filaCombos.add(cbPagina);
        filaCombos.add(new JLabel("Total de registros por página"));
        filaCombos.add(cbPorPagina);

        JPanel pPaginacion = new JPanel();
        pPaginacion.setLayout(new BoxLayout(pPaginacion, BoxLayout.Y_AXIS));
        pPaginacion.add(filaCombos);

        JPanel pTotalContenedor = new JPanel(new BorderLayout());
        pTotalContenedor.add(lblTotal, BorderLayout.SOUTH);

        JPanel pPie = new JPanel(new BorderLayout());
        pPie.add(pPaginacion, BorderLayout.WEST);
        pPie.add(pTotalContenedor, BorderLayout.EAST);
        // ---------------------------------------------------------------------------

        pL.add(pB,BorderLayout.NORTH);
        pL.add(new JScrollPane(tabla),BorderLayout.CENTER);
        pL.add(pPie,BorderLayout.SOUTH);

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

        JLabel lblIcono = new JLabel("\uD83D\uDD12", SwingConstants.CENTER);
        lblIcono.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 64));
        lblIcono.setForeground(Color.WHITE);

        JLabel lblTituloFranja = new JLabel("<html><center>Gestión de<br>Usuarios</center></html>", SwingConstants.CENTER);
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

        JPanel pM = new JPanel(new GridBagLayout());
        pM.setBackground(Color.WHITE);
        pM.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 4, 0, 0, NARANJA),
            BorderFactory.createEmptyBorder(24, 28, 24, 36)
        ));

        GridBagConstraints g=new GridBagConstraints();
        g.insets=new Insets(8,8,8,8); g.fill=GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel lblEncabezado = new JLabel("Datos del usuario");
        lblEncabezado.setFont(new Font("Arial", Font.BOLD, 18));
        lblEncabezado.setForeground(AZUL_OSCURO);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2; g.insets = new Insets(0, 8, 18, 8);
        pM.add(lblEncabezado, g);

        g.gridwidth = 1; g.insets = new Insets(8, 8, 8, 8);

        txtNombre   = new JTextField(28);
        txtUsuario  = new JTextField(28);
        txtPassword = new JPasswordField(28);
        cmbRol      = new JComboBox<>(new String[]{"Cajero","Administrador"});
        estilizarCampo(txtNombre); estilizarCampo(txtUsuario); estilizarCampo(txtPassword);
        cmbRol.setFont(new Font("Arial", Font.PLAIN, 14));

        int row = 1;
        row = addRowTarjeta(pM, g, row, "Nombre:",     txtNombre);
        row = addRowTarjeta(pM, g, row, "Usuario:",    txtUsuario);
        row = addRowTarjeta(pM, g, row, "Contraseña:", txtPassword);
        row = addRowTarjeta(pM, g, row, "Rol:",        cmbRol);

        JPanel pBot=new JPanel(new FlowLayout(FlowLayout.LEFT,10,0));
        pBot.setOpaque(false);
        JButton btnGuardar=new JButton("Guardar"),btnLimpiar=new JButton("Limpiar");
        estilizarBotonPrimario(btnGuardar, NARANJA);
        estilizarBotonSecundario(btnLimpiar, AZUL_OSCURO, AZUL_MEDIO);
        pBot.add(btnGuardar); pBot.add(btnLimpiar);
        g.gridx=1; g.gridy=row; g.insets = new Insets(20, 8, 8, 8);
        pM.add(pBot,g);

        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0; gc.gridy = 0; gc.weightx = 1; gc.weighty = 1; gc.anchor = GridBagConstraints.CENTER;
        pFormularioContenedor.add(pM, gc);

        pMantRoot.add(pFranja, BorderLayout.WEST);
        pMantRoot.add(pFormularioContenedor, BorderLayout.CENTER);

        tabs.addTab("Listado", pL);
        tabs.addTab("Mantenimiento", pMantRoot);
        add(tabs);

        btnBuscar.addActionListener(e->cargarTabla(txtBuscar.getText().trim()));
        txtBuscar.addActionListener(e->cargarTabla(txtBuscar.getText().trim()));
        btnNuevo.addActionListener(e->{ idSeleccionado=-1; limpiar(); tabs.setSelectedIndex(1); });
        btnEditar.addActionListener(e->{
            int f=tabla.getSelectedRow();
            if(f<0){JOptionPane.showMessageDialog(this,"Seleccione un usuario.");return;}
            idSeleccionado=(int)modelo.getValueAt(f,0);
            txtNombre.setText((String)modelo.getValueAt(f,1));
            txtUsuario.setText((String)modelo.getValueAt(f,2));
            cmbRol.setSelectedItem(modelo.getValueAt(f,3));
            tabs.setSelectedIndex(1);
        });
        btnGuardar.addActionListener(e->guardar());
        btnLimpiar.addActionListener(e->limpiar());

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

    private int addRowTarjeta(JPanel p, GridBagConstraints g, int row, String lbl, Component c){
        JLabel l = new JLabel(lbl);
        l.setFont(new Font("Arial", Font.BOLD, 14));
        l.setForeground(AZUL_OSCURO);
        g.gridx=0; g.gridy=row; p.add(l,g);
        g.gridx=1; p.add(c,g);
        return row+1;
    }

    private void estilizarCampo(JTextField t){
        t.setFont(new Font("Arial", Font.PLAIN, 14));
        t.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(190,200,220)),
            BorderFactory.createEmptyBorder(5,8,5,8)));
    }

    private void estilizarBotonPrimario(JButton b, Color color){
        b.setFont(new Font("Arial", Font.BOLD, 14));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(120, 36));
    }

    private void estilizarBotonSecundario(JButton b, Color texto, Color borde){
        b.setFont(new Font("Arial", Font.PLAIN, 13));
        b.setBackground(Color.WHITE);
        b.setForeground(texto);
        b.setBorder(BorderFactory.createLineBorder(borde));
        b.setFocusPainted(false);
        b.setPreferredSize(new Dimension(120, 36));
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

    private void cargarTabla(String f){
        listaCompleta = dao.listar(f);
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
            Usuario u = listaCompleta.get(i);
            modelo.addRow(new Object[]{u.getId(), u.getNombre(), u.getUsuario(), u.getRol()});
        }

        int mostrados = Math.max(0, fin - inicio);
        lblTotal.setText("Mostrando " + mostrados + " de un total de " + listaCompleta.size() + " registros   ");
    }

    private void guardar(){
        String nom=txtNombre.getText().trim(), user=txtUsuario.getText().trim();
        String pass=new String(txtPassword.getPassword());
        if(nom.isEmpty()||user.isEmpty()){JOptionPane.showMessageDialog(this,"Nombre y usuario obligatorios.");return;}
        if(idSeleccionado<0 && pass.isEmpty()){JOptionPane.showMessageDialog(this,"Contraseña obligatoria para nuevo usuario.");return;}
        Usuario u=new Usuario();
        u.setNombre(nom); u.setUsuario(user);
        u.setPassword(pass.isEmpty()?"***":pass);
        u.setRol((String)cmbRol.getSelectedItem());
        boolean ok;
        if(idSeleccionado<0) ok=dao.insertar(u);
        else { u.setId(idSeleccionado); ok=dao.actualizar(u); }
        if(ok){ JOptionPane.showMessageDialog(this,"Guardado."); limpiar(); cargarTabla(""); tabs.setSelectedIndex(0); }
        else  JOptionPane.showMessageDialog(this,"Error al guardar.","Error",JOptionPane.ERROR_MESSAGE);
    }

    private void limpiar(){
        idSeleccionado=-1;
        txtNombre.setText(""); txtUsuario.setText(""); txtPassword.setText(""); cmbRol.setSelectedIndex(0);
    }
}