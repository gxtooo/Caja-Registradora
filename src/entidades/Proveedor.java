package entidades;

public class Proveedor {
    private int    id;
    private String nombre;
    private String telefono;
    private String email;
    private String direccion;
    private String estado;

    public Proveedor() {}

    public int    getId()               { return id; }
    public void   setId(int id)         { this.id = id; }
    public String getNombre()           { return nombre; }
    public void   setNombre(String s)   { this.nombre = s; }
    public String getTelefono()         { return telefono; }
    public void   setTelefono(String s) { this.telefono = s; }
    public String getEmail()            { return email; }
    public void   setEmail(String s)    { this.email = s; }
    public String getDireccion()        { return direccion; }
    public void   setDireccion(String s){ this.direccion = s; }
    public String getEstado()           { return estado; }
    public void   setEstado(String s)   { this.estado = s; }

    @Override
    public String toString() { return nombre; }
}