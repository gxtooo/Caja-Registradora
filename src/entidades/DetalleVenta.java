package entidades;

public class DetalleVenta {
    private int    id;
    private int    ventaId;
    private int    productoId;
    private String productoNombre;
    private int    cantidad;
    private double precioUnitario;
    private double subtotal;

    public DetalleVenta() {}

    public int    getId()                    { return id; }
    public void   setId(int id)              { this.id = id; }
    public int    getVentaId()               { return ventaId; }
    public void   setVentaId(int v)          { this.ventaId = v; }
    public int    getProductoId()            { return productoId; }
    public void   setProductoId(int p)       { this.productoId = p; }
    public String getProductoNombre()        { return productoNombre; }
    public void   setProductoNombre(String s){ this.productoNombre = s; }
    public int    getCantidad()              { return cantidad; }
    public void   setCantidad(int c)         { this.cantidad = c; }
    public double getPrecioUnitario()        { return precioUnitario; }
    public void   setPrecioUnitario(double p){ this.precioUnitario = p; }
    public double getSubtotal()              { return subtotal; }
    public void   setSubtotal(double s)      { this.subtotal = s; }
}
