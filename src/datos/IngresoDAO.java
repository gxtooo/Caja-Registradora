package datos;

import database.Conexion;
import entidades.DetalleIngreso;
import entidades.Ingreso;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class IngresoDAO {

    public List<Ingreso> listar(String filtro) {
        List<Ingreso> lista = new ArrayList<>();
        String sql = "SELECT c.id, p.nombre AS proveedor, c.fecha, c.comprobante, c.total " +
                     "FROM compras c LEFT JOIN proveedores p ON c.proveedor_id = p.id " +
                     "WHERE p.nombre LIKE ? ORDER BY c.fecha DESC";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + filtro + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Ingreso i = new Ingreso();
                i.setId(rs.getInt("id"));
                i.setProveedorNombre(rs.getString("proveedor"));
                i.setFecha(rs.getTimestamp("fecha"));
                i.setComprobante(rs.getString("comprobante"));
                i.setTotal(rs.getDouble("total"));
                lista.add(i);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public boolean registrar(Ingreso ingreso, int usuarioId) {
        String sqlCompra = "INSERT INTO compras (proveedor_id, usuario_id, fecha, comprobante, total) " +
                           "VALUES (?, ?, NOW(), ?, ?)";
        String sqlDetalle = "INSERT INTO detalle_compra (compra_id, producto_id, cantidad, precio_compra, subtotal) " +
                            "VALUES (?, ?, ?, ?, ?)";
        String sqlStock = "UPDATE productos SET stock = stock + ? WHERE id = ?";

        Connection con = null;
        try {
            con = Conexion.getConexion();
            con.setAutoCommit(false);

            // Insertar cabecera
            PreparedStatement psCompra = con.prepareStatement(sqlCompra, Statement.RETURN_GENERATED_KEYS);
            psCompra.setInt(1, ingreso.getProveedorId());
            psCompra.setInt(2, usuarioId);
            psCompra.setString(3, ingreso.getComprobante());
            psCompra.setDouble(4, ingreso.getTotal());
            psCompra.executeUpdate();

            ResultSet keys = psCompra.getGeneratedKeys();
            if (!keys.next()) { con.rollback(); return false; }
            int compraId = keys.getInt(1);

            // Insertar detalles y actualizar stock
            PreparedStatement psDetalle = con.prepareStatement(sqlDetalle);
            PreparedStatement psStock   = con.prepareStatement(sqlStock);

            for (DetalleIngreso d : ingreso.getDetalles()) {
                psDetalle.setInt(1, compraId);
                psDetalle.setInt(2, d.getProductoId());
                psDetalle.setInt(3, d.getCantidad());
                psDetalle.setDouble(4, d.getPrecioCompra());
                psDetalle.setDouble(5, d.getSubtotal());
                psDetalle.executeUpdate();

                psStock.setInt(1, d.getCantidad());
                psStock.setInt(2, d.getProductoId());
                psStock.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            try { if (con != null) con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            try { if (con != null) con.setAutoCommit(true); con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }
}