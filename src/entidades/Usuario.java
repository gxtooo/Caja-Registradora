package entidades;

public class Usuario {
    private int    id;
    private String nombre;
    private String usuario;
    private String password;
    private String rol;

    public Usuario() {}

    public int    getId()              { return id; }
    public void   setId(int id)        { this.id = id; }
    public String getNombre()          { return nombre; }
    public void   setNombre(String s)  { this.nombre = s; }
    public String getUsuario()         { return usuario; }
    public void   setUsuario(String s) { this.usuario = s; }
    public String getPassword()        { return password; }
    public void   setPassword(String s){ this.password = s; }
    public String getRol()             { return rol; }
    public void   setRol(String s)     { this.rol = s; }
}
