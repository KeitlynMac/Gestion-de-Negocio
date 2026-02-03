package DB;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.ResultSet;
import java.sql.Statement;

public class ProductosDB {

    Conexion conexion = new Conexion();

    public void mostrarProductos(JTable tablaProductos, DefaultTableModel modelo) {

        modelo.setRowCount(0);

        String sql = "SELECT * FROM Producto";


        String datos[] = new String[4];
        Statement st;

        try {
            st = conexion.establecerConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                datos[0] = rs.getString(5);
                datos[1] = rs.getString(2);
                datos[2] = rs.getString(3);
                datos[3] = rs.getString(4);


                modelo.addRow(datos);
            }

            tablaProductos.setModel(modelo);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No se pudo mostrar la tabla" + e.toString());
        }
    }
}
