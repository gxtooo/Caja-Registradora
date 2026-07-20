package datos;

import database.Conexion;
import entidades.Producto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductoDAO {

    private static final String SELECT_BASE =
        "SELECT p.id, p.categoria_id, c.nombre AS cat_nombre, " +
        "p.nombre, p.precio, p.stock, p.estado " +
        "FROM productos p LEFT JOIN categorias c ON p.categoria_id = c.id ";

public List<Producto> listar(String filtro, int pagina, int porPagina) {
    List<Producto> lista = new ArrayList<>();

    String sql = SELECT_BASE + "WHERE p.nombre LIKE ? LIMIT ? OFFSET ?";

    System.out.println("SQL EJECUTADO:");
    System.out.println(sql);

    try (Connection con = Conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setString(1, "%" + filtro + "%");
        ps.setInt(2, porPagina);
        ps.setInt(3, (pagina - 1) * porPagina);

        ResultSet rs = ps.executeQuery();

        while (rs.next()) {
            Producto p = mapear(rs);
            lista.add(p);
        }

    } catch (SQLException e) {
        e.printStackTrace();
    }

    return lista;
}
    
    public boolean insertar(Producto p) {
    String sql = "INSERT INTO productos (categoria_id, nombre, precio, stock, estado) VALUES (?,?,?,?,?)";

    try (Connection con = Conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, p.getCategoriaId());
        ps.setString(2, p.getNombre());
        ps.setDouble(3, p.getPrecioVenta());
        ps.setInt(4, p.getStock());
        ps.setString(5, p.getEstado());

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

    public boolean actualizar(Producto p) {
    String sql = "UPDATE productos SET categoria_id=?, nombre=?, precio=?, stock=?, estado=? WHERE id=?";

    try (Connection con = Conexion.getConexion();
         PreparedStatement ps = con.prepareStatement(sql)) {

        ps.setInt(1, p.getCategoriaId());
        ps.setString(2, p.getNombre());
        ps.setDouble(3, p.getPrecioVenta());
        ps.setInt(4, p.getStock());
        ps.setString(5, p.getEstado());
        ps.setInt(6, p.getId());

        return ps.executeUpdate() > 0;

    } catch (SQLException e) {
        e.printStackTrace();
        return false;
    }
}

    public boolean cambiarEstado(int id, String estado) {
        String sql = "UPDATE productos SET estado=? WHERE id=?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { e.printStackTrace(); return false; }
    }

    public int contarTotal(String filtro) {
        String sql = "SELECT COUNT(*) FROM productos WHERE nombre LIKE ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + filtro + "%");
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }

    public List<Producto> buscarParaVenta(String texto) {
        List<Producto> lista = new ArrayList<>();
        String sql = SELECT_BASE + "WHERE (p.nombre LIKE ? ) AND (p.estado='Activo' OR p.estado IS NULL) AND p.stock > 0";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + texto + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setId(rs.getInt("id"));
        p.setCategoriaId(rs.getInt("categoria_id"));
        p.setCategoriaNombre(rs.getString("cat_nombre"));
        p.setNombre(rs.getString("nombre"));
        p.setPrecioVenta(rs.getDouble("precio"));
        p.setStock(rs.getInt("stock"));
        p.setEstado(rs.getString("estado") != null ? rs.getString("estado") : "Activo");
        return p;
    }
}
