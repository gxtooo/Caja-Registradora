package vistas;
import datos.VentaDAO;
import entidades.Venta;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
public class ReporteFrame extends JInternalFrame {
    private JTextField       txtFecha;
    private JTable           tabla;
    private DefaultTableModel modelo;
    private JLabel           lblTotalDia;
    private VentaDAO         dao = new VentaDAO();

    // --- Paginación ---
    private JComboBox<Integer> cbPagina;
    private JComboBox<Integer> cbPorPagina;
    private List<Venta>       listaCompleta = new ArrayList<>();
    private int                paginaActual = 1;
    private int                registrosPorPagina = 10;
    private boolean            actualizandoCombo = false;

    public ReporteFrame() {
        super("Reportes del día", true, true, true, true);
        initComponents();
        // Cargar hoy por defecto
        txtFecha.setText(new SimpleDateFormat("yyyy-MM-dd").format(new Date()));
        buscar();
    }
    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout(5,5));
        panel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
        JPanel pTop = new JPanel(new FlowLayout(FlowLayout.LEFT,6,4));
        txtFecha = new JTextField(12);
        JButton btnBuscar = new JButton("Consultar");
        pTop.add(new JLabel("Fecha (yyyy-MM-dd):")); pTop.add(txtFecha); pTop.add(btnBuscar);
        modelo = new DefaultTableModel(new String[]{"Id","Fecha y hora","Cliente","Cajero","Total"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        tabla = new JTable(modelo); tabla.setRowHeight(22);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(160);
        tabla.getColumnModel().getColumn(3).setPreferredWidth(120);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(80);

        lblTotalDia = new JLabel("Total del día: S/ 0.00", SwingConstants.RIGHT);
        lblTotalDia.setFont(new Font("Arial",Font.BOLD,14));
        lblTotalDia.setForeground(new Color(0,100,0));

        // ---------- Panel inferior: paginación (izquierda) + total del día (derecha) ----------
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
        pTotalContenedor.add(lblTotalDia, BorderLayout.SOUTH);

        JPanel pSur = new JPanel(new BorderLayout());
        pSur.add(pPaginacion, BorderLayout.WEST);
        pSur.add(pTotalContenedor, BorderLayout.EAST);
        // ---------------------------------------------------------------------------------------

        panel.add(pTop, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(pSur, BorderLayout.SOUTH);
        add(panel);
        btnBuscar.addActionListener(e->buscar());
        txtFecha.addActionListener(e->buscar());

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
    private void buscar(){
        String fecha = txtFecha.getText().trim();
        if(fecha.isEmpty()) return;

        listaCompleta = dao.listarPorFecha(fecha);
        paginaActual = 1;
        actualizarComboPaginas();
        mostrarPagina();

        double total = dao.totalDelDia(fecha);
        lblTotalDia.setText("Total del día: S/ "+String.format("%.2f",total)+"    ");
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
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");

        int inicio = (paginaActual - 1) * registrosPorPagina;
        int fin = Math.min(inicio + registrosPorPagina, listaCompleta.size());

        for (int i = inicio; i < fin; i++) {
            Venta v = listaCompleta.get(i);
            modelo.addRow(new Object[]{
                v.getId(),
                v.getFecha()!=null ? sdf.format(v.getFecha()) : "",
                v.getClienteNombre(),
                v.getUsuarioNombre(),
                String.format("S/ %.2f", v.getTotal())
            });
        }
    }
}