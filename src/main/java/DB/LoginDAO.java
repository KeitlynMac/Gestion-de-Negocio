package DB;

import gui.frPrincipal;

import javax.swing.*;
import java.sql.ResultSet;
import java.sql.Statement;

public class LoginDAO {
    Conexion conexion = new Conexion();

    public void verificacionAcceso(JFrame frame, JTextField usuario, JTextField clave, JLabel mensaje) {

        String sql = "SELECT * FROM Vendedor";

        String user = usuario.getText();
        String password = clave.getText();
        Statement st;

        try {
            st = conexion.establecerConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {

                if (rs.getString(2).equals(user) && rs.getString(3).equals(password)) {
                    mensaje.setVisible(false);
                    frPrincipal frp = new frPrincipal();
                    frp.setVisible(true);
                    frame.dispose();

                }else {
                    mensaje.setVisible(true);
                }

            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error, no se ha podido iniciar sesion" + e.toString());
        } finally {
            conexion.cerrarConexion();
        }

    }

}
