package vistas;

import entidades.Usuario;
import javax.swing.*;
import java.awt.*;
import java.awt.event.KeyEvent;
import javax.swing.ImageIcon;

public class MainFrame extends JFrame {

    private JDesktopPane desktop;
    private Usuario      usuarioActual;

    public MainFrame(Usuario u) {
        this.usuarioActual = u;
        initComponents();
    }

    private void initComponents() {
        setTitle("Sistema de Compras y Ventas  —  Usuario: " + usuarioActual.getNombre());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 550));

        desktop = new JDesktopPane();
        desktop.setBackground(new Color(210, 220, 235));
        add(desktop, BorderLayout.CENTER);

        // ── Barra de menú ─────────────────────────────────────────────
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(245, 247, 252));
        menuBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(190, 200, 220)));

        JMenu mnAlmacen = crearMenu("Almacén");
        ImageIcon iconAlmacen = new ImageIcon(getClass().getResource("/img/almacen.png"));
        mnAlmacen.setIcon(new ImageIcon(iconAlmacen.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

        JMenu mnCompras = crearMenu("Compras");
        ImageIcon iconCompras = new ImageIcon(getClass().getResource("/img/compras.png"));
        mnCompras.setIcon(new ImageIcon(iconCompras.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

        JMenu mnVentas = crearMenu("Ventas");
        ImageIcon iconVentas = new ImageIcon(getClass().getResource("/img/ventas.png"));
        mnVentas.setIcon(new ImageIcon(iconVentas.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

        JMenu mnAcceso = crearMenu("Acceso");
        ImageIcon iconAcceso = new ImageIcon(getClass().getResource("/img/acceso.png"));
        mnAcceso.setIcon(new ImageIcon(iconAcceso.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

        JMenu mnConsultas = crearMenu("Consultas");
        ImageIcon iconConsultas = new ImageIcon(getClass().getResource("/img/consultas.png"));
        mnConsultas.setIcon(new ImageIcon(iconConsultas.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

        JMenu mnSalir = crearMenu("Salir");
        ImageIcon iconSalir = new ImageIcon(getClass().getResource("/img/salir.png"));
        mnSalir.setIcon(new ImageIcon(iconSalir.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH)));

        // ── Almacén ───────────────────────────────────────────────────
        JMenuItem miCategorias = crearItem("Categorías", KeyEvent.VK_G);
        JMenuItem miArticulos  = crearItem("Artículos",  KeyEvent.VK_A);
        mnAlmacen.add(miCategorias);
        mnAlmacen.add(miArticulos);

        // ── Compras ───────────────────────────────────────────────────
        JMenuItem miProveedores = crearItem("Proveedores", KeyEvent.VK_P);
        JMenuItem miIngresos    = crearItem("Ingresos",    KeyEvent.VK_I);
        mnCompras.add(miProveedores);
        mnCompras.add(miIngresos);

        // ── Ventas ────────────────────────────────────────────────────
        JMenuItem miClientes   = crearItem("Clientes",    KeyEvent.VK_L);
        JMenuItem miNuevaVenta = crearItem("Nueva Venta", KeyEvent.VK_V);
        mnVentas.add(miClientes);
        mnVentas.add(miNuevaVenta);

        // ── Acceso ────────────────────────────────────────────────────
        JMenuItem miUsuarios = crearItem("Usuarios", KeyEvent.VK_U);
        mnAcceso.add(miUsuarios);

        // ── Consultas ─────────────────────────────────────────────────
        JMenuItem miReportes  = crearItem("Reportes del día", KeyEvent.VK_R);
        JMenuItem miCorte     = crearItem("Corte de Caja",    KeyEvent.VK_C);
        mnConsultas.add(miReportes);
        mnConsultas.add(miCorte);

        // ── Salir ─────────────────────────────────────────────────────
        JMenuItem miSalir = crearItem("Cerrar sesión", KeyEvent.VK_S);
        miSalir.addActionListener(e -> {
            int r = JOptionPane.showConfirmDialog(this, "¿Cerrar sesión?", "Salir", JOptionPane.YES_NO_OPTION);
            if (r == JOptionPane.YES_OPTION) { dispose(); new LoginFrame().setVisible(true); }
        });
        mnSalir.add(miSalir);

        menuBar.add(mnAlmacen);
        menuBar.add(mnCompras);
        menuBar.add(mnVentas);
        menuBar.add(mnAcceso);
        menuBar.add(mnConsultas);
        menuBar.add(mnSalir);
        setJMenuBar(menuBar);

        // ── Acciones ──────────────────────────────────────────────────
        miCategorias.addActionListener(e -> abrirInterno(new CategoriaFrame()));
        miArticulos .addActionListener(e -> abrirInterno(new ProductoFrame()));
        miProveedores.addActionListener(e -> abrirInterno(new ProveedorFrame()));
        miIngresos  .addActionListener(e -> abrirInterno(new IngresosFrame(usuarioActual)));
        miClientes  .addActionListener(e -> abrirInterno(new ClienteFrame()));
        miNuevaVenta.addActionListener(e -> abrirInterno(new VentaFrame(usuarioActual)));

        miUsuarios.addActionListener(e -> {
            if ("Administrador".equalsIgnoreCase(usuarioActual.getRol()) ||
                "ADMIN".equalsIgnoreCase(usuarioActual.getRol())) {
                abrirInterno(new UsuarioFrame());
            } else {
                JOptionPane.showMessageDialog(this,
                    "Acceso restringido al Administrador.", "Sin permiso", JOptionPane.WARNING_MESSAGE);
            }
        });

        miReportes.addActionListener(e -> abrirInterno(new ReporteFrame()));
        miCorte   .addActionListener(e -> abrirInterno(new CorteCajaFrame()));
    }

    private JMenu crearMenu(String texto) {
        JMenu m = new JMenu(texto);
        m.setFont(new Font("Arial", Font.PLAIN, 13));
        return m;
    }

    // Crea el item con el atajo Alt+tecla que SÍ funciona
    private JMenuItem crearItem(String texto, int keyCode) {
        JMenuItem item = new JMenuItem(texto);
        item.setFont(new Font("Arial", Font.PLAIN, 13));
        item.setAccelerator(KeyStroke.getKeyStroke(keyCode, KeyEvent.ALT_DOWN_MASK));
        return item;
    }

    private void abrirInterno(JInternalFrame frame) {
        for (JInternalFrame f : desktop.getAllFrames()) {
            if (f.getClass() == frame.getClass()) {
                try { f.setSelected(true); f.setIcon(false); } catch (Exception ex) { ex.printStackTrace(); }
                return;
            }
        }

        Dimension d = desktop.getSize();
        int w = (int)(d.width  * 0.88);
        int h = (int)(d.height * 0.90);
        frame.setSize(Math.max(w, 700), Math.max(h, 480));

        int x = (d.width  - frame.getWidth())  / 2;
        int y = (d.height - frame.getHeight()) / 2;
        frame.setLocation(Math.max(x, 0), Math.max(y, 0));

        desktop.add(frame);
        frame.setVisible(true);
        try { frame.setSelected(true); } catch (Exception ex) { ex.printStackTrace(); }
    }
}