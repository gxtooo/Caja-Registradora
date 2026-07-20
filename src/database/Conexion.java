package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Conexion {
    private static final String URL      = "jdbc:mysql://localhost:3306/caja_registradora";
    private static final String USUARIO  = "root";
    private static final String PASSWORD = "gustavoo";

    public static Connection getConexion() {
        Connection con = null;
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(URL, USUARIO, PASSWORD);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "No se encontró el driver MySQL.\nAgrega mysql-connector-j.jar al proyecto.",
                "Error de driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "No se pudo conectar a la base de datos.\n" + e.getMessage(),
                "Error de conexión", JOptionPane.ERROR_MESSAGE);
        }
        return con;
    }
}
