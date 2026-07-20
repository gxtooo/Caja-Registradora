package vistas;

import datos.ClienteDAO;
import datos.ProductoDAO;
import datos.VentaDAO;
import entidades.Cliente;
import entidades.DetalleVenta;
import entidades.Producto;
import entidades.Usuario;
import entidades.Venta;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class VentaFrame extends JInternalFrame {

    private Usuario          usuarioActual;
    private JTextField       txtBuscarProducto, txtCantidad;
    private JTable           tblProductos, tblCarrito;
    private DefaultTableModel mdlProductos, mdlCarrito;
    private JLabel           lblTotal;
    private JComboBox<Cliente> cmbCliente;
    private JComboBox<String>  cmbFormaPago;
    private List<DetalleVenta> carrito = new ArrayList<>();

    private ProductoDAO pDAO = new ProductoDAO();
    private ClienteDAO  cDAO = new ClienteDAO();
    private VentaDAO    vDAO = new VentaDAO();

    private static final Color VERDE_OSCURO = new Color(20, 110, 70);
    private static final Color VERDE_MEDIO  = new Color(40, 160, 100);
    private static final Color VERDE_CLARO  = new Color(225, 245, 235);

    public VentaFrame(Usuario u) {
        super("Nueva Venta", true, true, true, true);
        this.usuarioActual = u;
        initComponents();
        cargarClientes();
    }

    private void initComponents() {
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        panel.setBackground(Color.WHITE);

        // ── PARTE SUPERIOR: búsqueda de producto ──────────────────────
        JPanel pBuscar = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 6));
        pBuscar.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(VERDE_MEDIO),
            "Buscar producto", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 13), VERDE_OSCURO));
        pBuscar.setBackground(Color.WHITE);

        txtBuscarProducto = new JTextField(20);
        txtBuscarProducto.setFont(new Font("Arial", Font.PLAIN, 14));
        JButton btnBuscar = new JButton("Buscar");
        txtCantidad       = new JTextField("1", 5);
        txtCantidad.setFont(new Font("Arial", Font.PLAIN, 14));
        JButton btnAgregar = new JButton("Agregar al carrito");
        estilizarBotonSecundario(btnBuscar);
        estilizarBotonPrimario(btnAgregar, VERDE_MEDIO);

        pBuscar.add(new JLabel("Producto:")); pBuscar.add(txtBuscarProducto); pBuscar.add(btnBuscar);
        pBuscar.add(new JLabel("Cant.:")); pBuscar.add(txtCantidad); pBuscar.add(btnAgregar);

        mdlProductos = new DefaultTableModel(new String[]{"Id","Nombre","Precio","Stock"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        tblProductos = new JTable(mdlProductos);
        tblProductos.setRowHeight(22);
        tblProductos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblProductos.setSelectionBackground(VERDE_CLARO);
        tblProductos.setSelectionForeground(Color.BLACK);
        tblProductos.setGridColor(new Color(225, 225, 225));
        aplicarHeaderEstilo(tblProductos);
        JScrollPane spProd = new JScrollPane(tblProductos);
        spProd.setPreferredSize(new Dimension(500, 130));

        JPanel pNorte = new JPanel(new BorderLayout(4,4));
        pNorte.setBackground(Color.WHITE);
        pNorte.add(pBuscar, BorderLayout.NORTH);
        pNorte.add(spProd,  BorderLayout.CENTER);

        // ── PARTE CENTRO: carrito ─────────────────────────────────────
        mdlCarrito = new DefaultTableModel(new String[]{"#","Producto","Precio Unit.","Cantidad","Subtotal"},0){
            public boolean isCellEditable(int r,int c){return false;}
        };
        tblCarrito = new JTable(mdlCarrito);
        tblCarrito.setRowHeight(24);
        tblCarrito.setSelectionBackground(VERDE_CLARO);
        tblCarrito.setSelectionForeground(Color.BLACK);
        tblCarrito.setGridColor(new Color(225, 225, 225));
        aplicarHeaderEstilo(tblCarrito);
        JScrollPane spCarrito = new JScrollPane(tblCarrito);
        spCarrito.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(VERDE_MEDIO),
            "Carrito de venta", TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 13), VERDE_OSCURO));

        // ── PARTE INFERIOR: totales y cobro ──────────────────────────
        JPanel pSur = new JPanel(new GridBagLayout());
        pSur.setBackground(Color.WHITE);
        pSur.setBorder(BorderFactory.createEmptyBorder(10,4,4,4));
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(6,6,6,6); g.fill = GridBagConstraints.HORIZONTAL;

        cmbCliente  = new JComboBox<>();
        cmbCliente.setFont(new Font("Arial", Font.PLAIN, 13));
        cmbFormaPago = new JComboBox<>(new String[]{"Efectivo","Tarjeta","Transferencia"});
        cmbFormaPago.setFont(new Font("Arial", Font.PLAIN, 13));
        lblTotal    = new JLabel("S/ 0.00", SwingConstants.RIGHT);
        lblTotal.setFont(new Font("Arial", Font.BOLD, 22));
        lblTotal.setForeground(VERDE_OSCURO);

        g.gridx=0;g.gridy=0;pSur.add(new JLabel("Cliente:"),g);
        g.gridx=1;          pSur.add(cmbCliente,g);
        g.gridx=2;          pSur.add(new JLabel("Forma de pago:"),g);
        g.gridx=3;          pSur.add(cmbFormaPago,g);

        JButton btnQuitar  = new JButton("Quitar ítem");
        JButton btnLimpiar = new JButton("Limpiar todo");
        JButton btnCobrar  = new JButton("COBRAR");
        estilizarBotonSecundario(btnQuitar);
        estilizarBotonSecundario(btnLimpiar);
        btnCobrar.setFont(new Font("Arial",Font.BOLD,16));
        btnCobrar.setBackground(VERDE_OSCURO);
        btnCobrar.setForeground(Color.WHITE);
        btnCobrar.setOpaque(true);
        btnCobrar.setBorderPainted(false);
        btnCobrar.setFocusPainted(false);
        btnCobrar.setPreferredSize(new Dimension(160, 42));

        g.gridx=0;g.gridy=1;pSur.add(new JLabel("TOTAL:",SwingConstants.RIGHT),g);
        g.gridx=1;          pSur.add(lblTotal,g);
        g.gridx=2;          pSur.add(btnQuitar,g);
        g.gridx=3;          pSur.add(btnLimpiar,g);

        g.gridx=0;g.gridy=2;g.gridwidth=4;g.fill=GridBagConstraints.NONE;g.anchor=GridBagConstraints.EAST;
        g.insets = new Insets(16,6,6,6);
        pSur.add(btnCobrar,g);

        panel.add(pNorte,   BorderLayout.NORTH);
        panel.add(spCarrito,BorderLayout.CENTER);
        panel.add(pSur,     BorderLayout.SOUTH);
        add(panel);

        // ── Eventos ──────────────────────────────────────────────────
        btnBuscar.addActionListener(e->buscarProducto());
        txtBuscarProducto.addActionListener(e->buscarProducto());
        btnAgregar.addActionListener(e->agregarAlCarrito());
        tblProductos.addMouseListener(new java.awt.event.MouseAdapter(){
            public void mouseClicked(java.awt.event.MouseEvent e){
                if(e.getClickCount()==2) agregarAlCarrito();
            }
        });
        btnQuitar.addActionListener(e->quitarItem());
        btnLimpiar.addActionListener(e->limpiarCarrito());
        btnCobrar.addActionListener(e->cobrar());
    }

    private void estilizarBotonPrimario(JButton b, Color color){
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setBackground(color);
        b.setForeground(Color.WHITE);
        b.setOpaque(true);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
    }

    private void estilizarBotonSecundario(JButton b){
        b.setFont(new Font("Arial", Font.PLAIN, 13));
        b.setBackground(Color.WHITE);
        b.setForeground(VERDE_OSCURO);
        b.setBorder(BorderFactory.createLineBorder(VERDE_MEDIO));
        b.setFocusPainted(false);
    }

    private void aplicarHeaderEstilo(JTable t) {
        t.getTableHeader().setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                lbl.setBackground(VERDE_OSCURO);
                lbl.setForeground(Color.WHITE);
                lbl.setFont(new Font("Arial", Font.BOLD, 13));
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, VERDE_MEDIO));
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                return lbl;
            }
        });
    }

    private void cargarClientes() {
        cmbCliente.removeAllItems();
        Cliente general = new Cliente();
        general.setId(1); general.setNombre("— Cliente general —");
        cmbCliente.addItem(general);
        for(Cliente c : cDAO.listar("")) cmbCliente.addItem(c);
    }

    private void buscarProducto(){
        mdlProductos.setRowCount(0);
        String t=txtBuscarProducto.getText().trim();
        if(t.isEmpty()) return;
        for(Producto p : pDAO.buscarParaVenta(t))
            mdlProductos.addRow(new Object[]{p.getId(),p.getNombre(),p.getPrecioVenta(),p.getStock()});
    }

    private void agregarAlCarrito(){
        int fila=tblProductos.getSelectedRow();
        if(fila<0){JOptionPane.showMessageDialog(this,"Seleccione un producto de la lista.");return;}
        int cant;
        try{ cant=Integer.parseInt(txtCantidad.getText().trim()); if(cant<=0) throw new NumberFormatException(); }
        catch(NumberFormatException ex){ JOptionPane.showMessageDialog(this,"Cantidad inválida."); return; }

        int prodId=(int)mdlProductos.getValueAt(fila,0);
        String nom=(String)mdlProductos.getValueAt(fila,1);
        double precio=(double)mdlProductos.getValueAt(fila,2);
        int stock=(int)mdlProductos.getValueAt(fila,3);

        if(cant>stock){ JOptionPane.showMessageDialog(this,"Stock insuficiente ("+stock+")."); return; }

        for(DetalleVenta d:carrito){
            if(d.getProductoId()==prodId){
                d.setCantidad(d.getCantidad()+cant);
                d.setSubtotal(d.getCantidad()*d.getPrecioUnitario());
                actualizarTablaCarrito(); return;
            }
        }
        DetalleVenta d=new DetalleVenta();
        d.setProductoId(prodId); d.setProductoNombre(nom);
        d.setCantidad(cant); d.setPrecioUnitario(precio);
        d.setSubtotal(cant*precio);
        carrito.add(d);
        actualizarTablaCarrito();
    }

    private void actualizarTablaCarrito(){
        mdlCarrito.setRowCount(0);
        double total=0;
        int i=1;
        for(DetalleVenta d:carrito){
            mdlCarrito.addRow(new Object[]{i++,d.getProductoNombre(),d.getPrecioUnitario(),d.getCantidad(),d.getSubtotal()});
            total+=d.getSubtotal();
        }
        lblTotal.setText(String.format("S/ %.2f",total));
    }

    private void quitarItem(){
        int f=tblCarrito.getSelectedRow();
        if(f<0){JOptionPane.showMessageDialog(this,"Seleccione un ítem del carrito."); return;}
        carrito.remove(f); actualizarTablaCarrito();
    }

    private void limpiarCarrito(){ carrito.clear(); actualizarTablaCarrito(); }

    private void cobrar(){
        if(carrito.isEmpty()){JOptionPane.showMessageDialog(this,"El carrito está vacío.");return;}
        Cliente cli=(Cliente)cmbCliente.getSelectedItem();
        if(cli==null){JOptionPane.showMessageDialog(this,"Seleccione un cliente.");return;}

        double total=0;
        for(DetalleVenta d:carrito) total+=d.getSubtotal();

        int conf=JOptionPane.showConfirmDialog(this,
            "Total a cobrar: S/ "+String.format("%.2f",total)+"\nForma de pago: "+cmbFormaPago.getSelectedItem()+"\n¿Confirmar venta?",
            "Confirmar", JOptionPane.YES_NO_OPTION);
        if(conf!=JOptionPane.YES_OPTION) return;

        Venta v=new Venta();
        v.setClienteId(cli.getId());
        v.setUsuarioId(usuarioActual.getId());
        v.setTotal(total);
        v.setFormaPago((String)cmbFormaPago.getSelectedItem());

        if(vDAO.registrarVenta(v, carrito)){
            JOptionPane.showMessageDialog(this,
                "¡Venta registrada correctamente!\nTotal: S/ "+String.format("%.2f",total),
                "Éxito", JOptionPane.INFORMATION_MESSAGE);
            limpiarCarrito();
            mdlProductos.setRowCount(0);
            txtBuscarProducto.setText("");
        } else {
            JOptionPane.showMessageDialog(this,"Error al registrar la venta.","Error",JOptionPane.ERROR_MESSAGE);
        }
    }
}