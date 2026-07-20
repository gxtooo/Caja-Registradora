package entidades;

import java.util.Date;
import java.util.List;

public class Ingreso {
    private int    id;
    private int    proveedorId;
    private String proveedorNombre;
    private int    usuarioId;
    private Date   fecha;
    private String comprobante;
    private double total;
    private List<DetalleIngreso> detalles;

    public Ingreso() {}

    public int    getId()                  { return id; }
    public void   setId(int id)            { this.id = id; }
    public int    getProveedorId()         { return proveedorId; }
    public void   setProveedorId(int p)    { this.proveedorId = p; }
    public String getProveedorNombre()     { return proveedorNombre; }
    public void   setProveedorNombre(String p) { this.proveedorNombre = p; }
    public int    getUsuarioId()           { return usuarioId; }
    public void   setUsuarioId(int u)      { this.usuarioId = u; }
    public Date   getFecha()               { return fecha; }
    public void   setFecha(Date f)         { this.fecha = f; }
    public String getComprobante()         { return comprobante; }
    public void   setComprobante(String c) { this.comprobante = c; }
    public double getTotal()               { return total; }
    public void   setTotal(double t)       { this.total = t; }
    public List<DetalleIngreso> getDetalles()             { return detalles; }
    public void   setDetalles(List<DetalleIngreso> d)     { this.detalles = d; }
}