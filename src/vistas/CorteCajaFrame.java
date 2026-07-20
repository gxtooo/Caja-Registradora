package vistas;

import datos.VentaDAO;
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class CorteCajaFrame extends JInternalFrame {

    private static final Color AZUL  = new Color(50, 100, 160);
    private static final Color VERDE = new Color(0, 120, 0);

    private JTextField txtMontoApertura;
    private JLabel     lblTotalVentas, lblDiferencia;
    private JTextArea  txtResumen;
    private VentaDAO   dao = new VentaDAO();
    private final String hoy = new SimpleDateFormat("yyyy-MM-dd").format(new Date());

    public CorteCajaFrame() {
        super("Corte de Caja", true, true, true, true);
        setSize(540, 460);  // un poco más grande
        setLocation(100, 100);
        initComponents();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(30, 40, 30, 40)); // más margen
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(10, 8, 10, 8); // más espacio entre filas
        g.fill   = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        // Título
        String fecha = new SimpleDateFormat("dd/MM/yyyy").format(new Date());
        JLabel titulo = new JLabel("Corte de Caja — " + fecha, SwingConstants.CENTER);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 18)); // un poco más grande
        titulo.setForeground(AZUL);
        g.gridx = 0; g.gridy = 0; g.gridwidth = 2;
        g.insets = new Insets(0, 8, 20, 8);
        panel.add(titulo, g);

        // Separador
        g.gridy = 1; g.insets = new Insets(0, 8, 16, 8);
        panel.add(new JSeparator(), g);

        g.gridwidth = 1;
        g.insets = new Insets(10, 8, 10, 8);

        // Monto de apertura
        g.gridx = 0; g.gridy = 2;
        panel.add(makeLabel("Monto de apertura:"), g);

        txtMontoApertura = new JTextField("0.00", 14);
        txtMontoApertura.setFont(new Font("Segoe UI", Font.PLAIN, 15)); // más grande
        txtMontoApertura.addFocusListener(new FocusAdapter() {
            public void focusGained(FocusEvent e) { txtMontoApertura.selectAll(); }
        });
        g.gridx = 1;
        panel.add(txtMontoApertura, g);

        // Total ventas
        g.gridx = 0; g.gridy = 3;
        panel.add(makeLabel("Total ventas del día:"), g);

        double totalVentas = dao.totalDelDia(hoy);
        lblTotalVentas = new JLabel(String.format("S/ %.2f", totalVentas));
        lblTotalVentas.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotalVentas.setForeground(VERDE);
        g.gridx = 1;
        panel.add(lblTotalVentas, g);

        // Diferencia
        g.gridx = 0; g.gridy = 4;
        panel.add(makeLabel("Diferencia (Apertura + Ventas):"), g);

        lblDiferencia = new JLabel("S/ 0.00");
        lblDiferencia.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblDiferencia.setForeground(AZUL);
        g.gridx = 1;
        panel.add(lblDiferencia, g);

        // Separador
        g.gridx = 0; g.gridy = 5; g.gridwidth = 2;
        g.insets = new Insets(16, 8, 16, 8);
        panel.add(new JSeparator(), g);

        // Área de resumen
        txtResumen = new JTextArea(7, 30); // una fila más
        txtResumen.setEditable(false);
        txtResumen.setFont(new Font("Monospaced", Font.PLAIN, 13)); // un poco más grande
        txtResumen.setBackground(new Color(250, 250, 240));
        txtResumen.setBorder(new EmptyBorder(8, 10, 8, 10));

        JScrollPane scroll = new JScrollPane(txtResumen);
        scroll.setBorder(BorderFactory.createLoweredBevelBorder());
        g.gridy = 6; g.insets = new Insets(0, 8, 8, 8);
        panel.add(scroll, g);

        // Botón
        JButton btnCorte = new JButton("Realizar Corte de Caja");
        btnCorte.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnCorte.setBackground(AZUL);
        btnCorte.setForeground(Color.WHITE);
        btnCorte.setOpaque(true);
        btnCorte.setBorderPainted(false);
        btnCorte.setFocusPainted(false);
        btnCorte.setPreferredSize(new Dimension(240, 38)); // más ancho y alto
        g.gridy = 7; g.fill = GridBagConstraints.NONE;
        g.anchor = GridBagConstraints.CENTER;
        g.insets = new Insets(8, 8, 0, 8);
        panel.add(btnCorte, g);

        add(new JScrollPane(panel));

        btnCorte.addActionListener(e -> {
            try {
                double apertura   = Double.parseDouble(txtMontoApertura.getText().trim());
                double ventas     = dao.totalDelDia(hoy);
                double diferencia = apertura + ventas;

                lblDiferencia.setText(String.format("S/ %.2f", diferencia));

                txtResumen.setText(
                    "══════════════════════════════════\n" +
                    "       RESUMEN DE CAJA\n" +
                    "══════════════════════════════════\n" +
                    String.format("Fecha         : %s%n", hoy) +
                    String.format("Monto apertura: S/ %.2f%n", apertura) +
                    String.format("Total ventas  : S/ %.2f%n", ventas) +
                    "──────────────────────────────────\n" +
                    String.format("Total en caja : S/ %.2f%n", diferencia) +
                    "══════════════════════════════════\n"
                );

                JOptionPane.showMessageDialog(this,
                    "Corte realizado.\nTotal en caja: S/ " + String.format("%.2f", diferencia),
                    "Corte de Caja", JOptionPane.INFORMATION_MESSAGE);

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                    "Ingrese un monto de apertura válido.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }

    private JLabel makeLabel(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 14)); // labels más grandes también
        return l;
    }
}