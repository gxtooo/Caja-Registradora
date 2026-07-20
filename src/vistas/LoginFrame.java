package vistas;

import datos.UsuarioDAO;
import entidades.Usuario;
import javax.swing.*;
import javax.swing.border.LineBorder;
import java.awt.*;

public class LoginFrame extends JFrame {

    private JTextField     txtUsuario;
    private JPasswordField txtPassword;
    private JButton        btnIngresar;
    private JButton        btnCancelar;

    public LoginFrame() {
        initComponents();
    }

    private void initComponents() {
        setTitle("Acceso al Sistema");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);

        // ── Fondo blanco ────────────────────────────────────────────
        JPanel fondo = new JPanel(new GridBagLayout());
        fondo.setBackground(Color.WHITE);

        // ── Tarjeta central (sin borde, sin fondo propio) ────────────
        JPanel tarjeta = new JPanel(new GridBagLayout());
        tarjeta.setOpaque(false);
        tarjeta.setPreferredSize(new Dimension(920, 500));

        // ── Columna izquierda: formulario ──────────────────────────────
        JPanel formulario = new JPanel(new GridBagLayout());
        formulario.setOpaque(false);
        GridBagConstraints fc = new GridBagConstraints();
        fc.fill = GridBagConstraints.HORIZONTAL;
        fc.gridx = 0;

        JLabel lblTitulo = new JLabel("Acceso al Sistema");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitulo.setForeground(Color.BLACK);
        fc.gridy = 0; fc.insets = new Insets(0,0,6,0);
        formulario.add(lblTitulo, fc);

        JLabel lblSub = new JLabel("Ingrese sus credenciales para continuar");
        lblSub.setFont(new Font("Arial", Font.PLAIN, 13));
        lblSub.setForeground(new Color(110, 120, 140));
        fc.gridy = 1; fc.insets = new Insets(0,0,22,0);
        formulario.add(lblSub, fc);


        JLabel lU = new JLabel("Usuario");
        lU.setFont(new Font("Arial", Font.BOLD, 13));
        lU.setForeground(new Color(60,70,90));
        fc.gridy = 3; fc.insets = new Insets(4,0,4,0);
        formulario.add(lU, fc);

        txtUsuario = new JTextField();
        txtUsuario.setFont(new Font("Arial", Font.PLAIN, 14));
        txtUsuario.setPreferredSize(new Dimension(400, 40));
        txtUsuario.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(190,200,220), 1, true),
            BorderFactory.createEmptyBorder(4,12,4,12)));
        fc.gridy = 4; fc.insets = new Insets(0,0,16,0);
        formulario.add(txtUsuario, fc);

        JLabel lP = new JLabel("Contraseña");
        lP.setFont(new Font("Arial", Font.BOLD, 13));
        lP.setForeground(new Color(60,70,90));
        fc.gridy = 5; fc.insets = new Insets(4,0,4,0);
        formulario.add(lP, fc);

        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Arial", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(400, 40));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(190,200,220), 1, true),
            BorderFactory.createEmptyBorder(4,12,4,12)));
        fc.gridy = 6; fc.insets = new Insets(0,0,30,0);
        formulario.add(txtPassword, fc);

        // Botones
        JPanel pBotones = new JPanel(new GridLayout(1, 2, 14, 0));
        pBotones.setOpaque(false);

        btnIngresar = new JButton("Ingresar") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())
    g2.setColor(new Color(200,200,200));
else if (getModel().isRollover())
    g2.setColor(new Color(230,230,230));
else
    g2.setColor(new Color(240,240,240));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.setColor(Color.BLACK);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
                g2.setColor(new Color(170,170,170));
g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 10, 10);
            }
        };
        btnIngresar.setFont(new Font("Arial", Font.BOLD, 14));
        btnIngresar.setPreferredSize(new Dimension(160, 42));
        btnIngresar.setBorderPainted(false);
        btnIngresar.setFocusPainted(false);
        btnIngresar.setContentAreaFilled(false);
        btnIngresar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnCancelar = new JButton("Cancelar") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())
    g2.setColor(new Color(170,70,70));
else if (getModel().isRollover())
    g2.setColor(new Color(205,95,95));
else
    g2.setColor(new Color(220,110,110));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
               g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btnCancelar.setFont(new Font("Arial", Font.BOLD, 14));
        btnCancelar.setPreferredSize(new Dimension(160, 42));
        btnCancelar.setBorderPainted(false);
        btnCancelar.setFocusPainted(false);
        btnCancelar.setContentAreaFilled(false);
        btnCancelar.setCursor(new Cursor(Cursor.HAND_CURSOR));

        pBotones.add(btnIngresar);
        pBotones.add(btnCancelar);
        fc.gridy = 7; fc.insets = new Insets(0,0,20,0);
        formulario.add(pBotones, fc);

        // Pie de página
        JLabel lblPie = new JLabel("© 2026 Sistema Caja Registradora — Todos los derechos reservados");
        lblPie.setFont(new Font("Arial", Font.PLAIN, 11));
        lblPie.setForeground(new Color(170, 178, 195));
        fc.gridy = 8; fc.insets = new Insets(0,0,0,0);
        formulario.add(lblPie, fc);

        // ── Columna derecha: ícono grande ──────────────────────────────
        JLabel lblIcono = new JLabel();
        java.net.URL urlIcono = getClass().getResource("/img/acceso.png");
        if (urlIcono != null) {
            ImageIcon icono = new ImageIcon(urlIcono);
            Image img = icono.getImage().getScaledInstance(220, 220, Image.SCALE_SMOOTH);
            lblIcono.setIcon(new ImageIcon(img));
        }
        lblIcono.setHorizontalAlignment(SwingConstants.CENTER);

        // ── Ensamblado tarjeta: formulario izquierda, ícono derecha ──────
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.CENTER;

        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 0, 70);
        tarjeta.add(formulario, gc);

        gc.gridx = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        tarjeta.add(lblIcono, gc);

        fondo.add(tarjeta);

        getContentPane().setLayout(new BorderLayout());
        getContentPane().add(fondo, BorderLayout.CENTER);

        // ── Eventos ──────────────────────────────────────────────────
        btnIngresar.addActionListener(e -> login());
        btnCancelar.addActionListener(e -> System.exit(0));
        txtPassword.addActionListener(e -> login());
        txtUsuario.addActionListener(e -> txtPassword.requestFocus());
    }

    private void login() {
        String user = txtUsuario.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Complete usuario y contraseña.", "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        UsuarioDAO dao = new UsuarioDAO();
        Usuario u = dao.autenticar(user, pass);
        if (u != null) {
            dispose();
            new MainFrame(u).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Usuario o contraseña incorrectos.", "Acceso denegado", JOptionPane.ERROR_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocus();
        }
    }
}