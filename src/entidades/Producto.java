package entidades;

public class Producto {
    
    private int      id;
    private int      categoriaId;
    private String   categoriaNombre;
    private String   codigo;
    private String   nombre;
    private double   precioVenta;
    private int      stock;
    private String   descripcion;
    private String   estado;
    
    public Producto() {}
    
    
    public int    getId()
    { return id; }
    
    public void   setId(int id)
    { this.id = id; }
    
    public int    getCategoriaId() 
    { return categoriaId; }
    
    public void   setCategoriaId(int c)
    { this.categoriaId = c; }
    
    public String getCategoriaNombre()
    { return categoriaNombre; }
    
    public void   setCategoriaNombre(String c)
    { this.categoriaNombre = c; }
    
    public String getCodigo() 
    { return codigo; }
    
    public void   setCodigo(String s) 
    { this.codigo = s; }
    
    public String getNombre() 
    { return nombre; }
    
    public void   setNombre(String s) 
    { this.nombre = s; }
    
    public double getPrecioVenta()
    { return precioVenta; }
    
    public void   setPrecioVenta(double p)
    { this.precioVenta = p; }
    
    public int    getStock()   
    { return stock; }
    
    public void   setStock(int s)  
    { this.stock = s; }
    
    public String getDescripcion()
    { return descripcion; }
    
    public void   setDescripcion(String s)
    { this.descripcion = s; }
    
    public String getEstado()      
    { return estado; }
    
    public void   setEstado(String s) 
    { this.estado = s; }

    @Override
    public String toString() { return nombre; }
}