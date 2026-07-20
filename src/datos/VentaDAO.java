package datos;

import database.Conexion;
import entidades.DetalleVenta;
import entidades.Venta;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class VentaDAO {

    /** Guarda la venta + su detalle + descuenta stock en una sola transacción */
    public boolean registrarVenta(Venta venta, List<DetalleVenta> detalles) {
        Connection con = null;
        try {
            con = Conexion.getConexion();
            con.setAutoCommit(false);

            // 1. Insertar cabecera de venta
            String sqlVenta = "INSERT INTO ventas (cliente_id, usuario_id, total) VALUES (?,?,?)";
            PreparedStatement psVenta = con.prepareStatement(sqlVenta, Statement.RETURN_GENERATED_KEYS);
            psVenta.setInt(1, venta.getClienteId());
            psVenta.setInt(2, venta.getUsuarioId());
            psVenta.setDouble(3, venta.getTotal());
            psVenta.executeUpdate();

            ResultSet keys = psVenta.getGeneratedKeys();
            int ventaId = 0;
            if (keys.next()) ventaId = keys.getInt(1);

            // 2. Insertar detalle y descontar stock
            String sqlDetalle = "INSERT INTO detalle_venta (venta_id, producto_id, cantidad, precio_unitario, subtotal) VALUES (?,?,?,?,?)";
            String sqlStock   = "UPDATE productos SET stock = stock - ? WHERE id = ?";

            for (DetalleVenta d : detalles) {
                PreparedStatement psD = con.prepareStatement(sqlDetalle);
                psD.setInt(1, ventaId);
                psD.setInt(2, d.getProductoId());
                psD.setInt(3, d.getCantidad());
                psD.setDouble(4, d.getPrecioUnitario());
                psD.setDouble(5, d.getSubtotal());
                psD.executeUpdate();

                PreparedStatement psS = con.prepareStatement(sqlStock);
                psS.setInt(1, d.getCantidad());
                psS.setInt(2, d.getProductoId());
                psS.executeUpdate();
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            try { if (con != null) con.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            e.printStackTrace();
            return false;
        } finally {
            try { if (con != null) con.close(); } catch (SQLException e) { e.printStackTrace(); }
        }
    }

    public List<Venta> listarPorFecha(String fecha) {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.id, v.total, v.fecha, c.nombre AS cliente, u.nombre AS cajero " +
                     "FROM ventas v " +
                     "LEFT JOIN clientes c  ON v.cliente_id  = c.id " +
                     "LEFT JOIN usuarios u  ON v.usuario_id  = u.id " +
                     "WHERE DATE(v.fecha) = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fecha);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Venta v = new Venta();
                v.setId(rs.getInt("id"));
                v.setTotal(rs.getDouble("total"));
                v.setFecha(rs.getTimestamp("fecha"));
                v.setClienteNombre(rs.getString("cliente"));
                v.setUsuarioNombre(rs.getString("cajero"));
                lista.add(v);
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return lista;
    }

    public double totalDelDia(String fecha) {
        String sql = "SELECT COALESCE(SUM(total),0) FROM ventas WHERE DATE(fecha) = ?";
        try (Connection con = Conexion.getConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, fecha);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) { e.printStackTrace(); }
        return 0;
    }
}
