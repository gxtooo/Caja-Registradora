package vistas;

import datos.VentaDAO;
import entidades.Venta;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class ReporteFrame extends JInternalFrame {

    private JTextField       txtFecha;
    private JTable           tabla;
    private DefaultTableModel modelo;
    private JLabel           lblTotalDia;
    private VentaDAO         dao = new VentaDAO();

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
        JPanel pSur = new JPanel(new BorderLayout());
        pSur.add(lblTotalDia, BorderLayout.EAST);

        panel.add(pTop, BorderLayout.NORTH);
        panel.add(new JScrollPane(tabla), BorderLayout.CENTER);
        panel.add(pSur, BorderLayout.SOUTH);
        add(panel);

        btnBuscar.addActionListener(e->buscar());
        txtFecha.addActionListener(e->buscar());
    }

    private void buscar(){
        String fecha = txtFecha.getText().trim();
        if(fecha.isEmpty()) return;
        modelo.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        List<Venta> lista = dao.listarPorFecha(fecha);
        for(Venta v:lista)
            modelo.addRow(new Object[]{
                v.getId(),
                v.getFecha()!=null ? sdf.format(v.getFecha()) : "",
                v.getClienteNombre(),
                v.getUsuarioNombre(),
                String.format("S/ %.2f", v.getTotal())
            });
        double total = dao.totalDelDia(fecha);
        lblTotalDia.setText("Total del día: S/ "+String.format("%.2f",total)+"    ");
    }
}
