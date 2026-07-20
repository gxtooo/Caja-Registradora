package entidades;

import java.util.Date;

public class Venta {
    private int    id;
    private int    clienteId;
    private String clienteNombre;
    private int    usuarioId;
    private String usuarioNombre;
    private Date   fecha;
    private double total;
    private String formaPago;

    public Venta() {}

    public int    getId()
    { return id; }
    
    public void   setId(int id) 
    { this.id = id; }
    
    public int    getClienteId()
    { return clienteId; }
    
    public void   setClienteId(int c)
    { this.clienteId = c; }
    
    public String getClienteNombre()
    { return clienteNombre; }
    
    public void   setClienteNombre(String s)
    { this.clienteNombre = s; }
    
    public int    getUsuarioId() 
    { return usuarioId; }
    
    public void   setUsuarioId(int u)
    { this.usuarioId = u; }
    
    public String getUsuarioNombre() 
    { return usuarioNombre; }
    
    public void   setUsuarioNombre(String s)
    { this.usuarioNombre = s; }
    
    public Date   getFecha()   
    { return fecha; }
    
    public void   setFecha(Date d) 
    { this.fecha = d; }
    
    public double getTotal()  
    { return total; }
    
    public void   setTotal(double t)  
    { this.total = t; }
    
    public String getFormaPago()  
    { return formaPago; }
    
    public void   setFormaPago(String s)
    { this.formaPago = s; }
}
