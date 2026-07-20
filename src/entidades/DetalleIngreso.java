package entidades;

public class DetalleIngreso {
    private int    id;
    private int    compraId;
    private int    productoId;
    private String productoNombre;
    private int    cantidad;
    private double precioCompra;
    private double subtotal;

    public DetalleIngreso() {}

    public int    getId()                  { return id; }
    public void   setId(int id)            { this.id = id; }
    public int    getCompraId()            { return compraId; }
    public void   setCompraId(int c)       { this.compraId = c; }
    public int    getProductoId()          { return productoId; }
    public void   setProductoId(int p)     { this.productoId = p; }
    public String getProductoNombre()      { return productoNombre; }
    public void   setProductoNombre(String p) { this.productoNombre = p; }
    public int    getCantidad()            { return cantidad; }
    public void   setCantidad(int c)       { this.cantidad = c; }
    public double getPrecioCompra()        { return precioCompra; }
    public void   setPrecioCompra(double p){ this.precioCompra = p; }
    public double getSubtotal()            { return subtotal; }
    public void   setSubtotal(double s)    { this.subtotal = s; }
}