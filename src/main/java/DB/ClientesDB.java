package DB;

import gui.pEditarCliente;
import raven.alerts.MessageAlerts;
import raven.toast.Notifications;


import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;

public class ClientesDB {

    Conexion conexion = new Conexion();
    pEditarCliente pe;


    public void mostrarClientes(JTable tablaClientes, DefaultTableModel modelo) {

        modelo.setRowCount(0);

        String sql = "SELECT * FROM Clientes";
        String datos[] = new String[6];
        Statement st;

        try {
            st = conexion.establecerConexion().createStatement();
            ResultSet rs = st.executeQuery(sql);

            while (rs.next()) {
                datos[0] = rs.getString(1);
                datos[1] = rs.getString(2);
                datos[2] = rs.getString(3);
                datos[3] = rs.getString(4);
                datos[4] = rs.getString(5);
                datos[5] = rs.getString(6);

                modelo.addRow(datos);
            }

            tablaClientes.setModel(modelo);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No se pudo mostrar la tabla" + e.toString());
        }
    }

    public void registrarClientes(JTextField cedula_ruc, JTextField nombre_apellido, JTextField correo, JTextField telefono, JTextField direccion) {

        String consulta = "INSERT INTO Clientes(Cedula_Ruc, Nombre_Apellido, Correo, Telefono, Direccion) VALUES(?,?,?,?,?)";

        try {
            if (cedula_ruc.getText().isEmpty() || nombre_apellido.getText().isEmpty() || correo.getText().isEmpty() || telefono.getText().isEmpty() || direccion.getText().isEmpty()) {
                MessageAlerts.getInstance().showMessage("Campos incompletos", "Todos los campos tienen que ser llenados");
            }else {
                PreparedStatement ps = conexion.establecerConexion().prepareStatement(consulta);
                ps.setString(1, cedula_ruc.getText());
                ps.setString(2, nombre_apellido.getText());
                ps.setString(3, correo.getText());
                ps.setString(4, telefono.getText());
                ps.setString(5, direccion.getText());

                ps.execute();

                Notifications.getInstance().show(Notifications.Type.SUCCESS, Notifications.Location.BOTTOM_CENTER, "Se guardo correctamente");

                cedula_ruc.setText("");
                nombre_apellido.setText("");
                correo.setText("");
                telefono.setText("");
                direccion.setText("");


            }


        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No se guardo correctamente" + e.toString());
        } finally {
            conexion.cerrarConexion();
        }


    }

    public void buscarCliente(JTable tablaCliente, String cedula, DefaultTableModel modelo2) {

        try {
            String sql = "SELECT * FROM Clientes WHERE Cedula_Ruc LIKE ? OR Nombre_Apellido LIKE ?";
            PreparedStatement ps = conexion.establecerConexion().prepareStatement(sql);
            ResultSet rs;

            // Aquí es donde se establece el valor de la cédula al marcador de posición (?)
            ps.setString(1, "%" + cedula + "%");
            ps.setString(2, "%" + cedula + "%");

            rs = ps.executeQuery();

            // Limpia el modelo de la tabla antes de agregar nuevos resultados
            modelo2.setRowCount(0);

            String datos[] = new String[6];
            boolean clienteEncontrado = false;

            while (rs.next()) {
                datos[0] = rs.getString("IdCliente");
                datos[1] = rs.getString("Cedula_Ruc");
                datos[2] = rs.getString("Nombre_Apellido");
                datos[3] = rs.getString("Correo");
                datos[4] = rs.getString("Telefono");
                datos[5] = rs.getString("Direccion");

                modelo2.addRow(datos);
                clienteEncontrado = true;
            }

            // Asigna el modelo actualizado a la tabla
            tablaCliente.setModel(modelo2);

            if (!clienteEncontrado) {
                mostrarClientes(tablaCliente, modelo2);
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al buscar cliente: " + e.toString());
        } finally {
            conexion.cerrarConexion();
        }

    }

    public void seleccionarCliente(pEditarCliente pe, JTable tablacliente) {
        try {
            int fila = tablacliente.getSelectedRow();
            if (fila >= 0) {
                String id = tablacliente.getValueAt(fila, 0).toString();
                String cedula_ruc = tablacliente.getValueAt(fila, 1).toString();
                String nombre_apellido = tablacliente.getValueAt(fila, 2).toString();
                String correo = tablacliente.getValueAt(fila, 3).toString();
                String telefono = tablacliente.getValueAt(fila, 4).toString();
                String direccion = tablacliente.getValueAt(fila, 5).toString();

                pe.cargarDatos(id, cedula_ruc,nombre_apellido,correo,telefono,direccion);

            } else {
                JOptionPane.showMessageDialog(null, "No se selecciono");

            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error de seleccion" + e.toString());
        }

    }

    public void editarCliente(String id, String cedula_ruc, String nombre_apellido, String correo, String telefono, String direccion) {
        String consulta = "Update Clientes SET Cedula_Ruc=?, Nombre_Apellido=?, Correo=?, Telefono=?, Direccion=?  WHERE IdCliente=?";
        try {

            PreparedStatement ps = conexion.establecerConexion().prepareStatement(consulta);
            ps.setString(1, cedula_ruc);
            ps.setString(2, nombre_apellido);
            ps.setString(3, correo);
            ps.setString(4, telefono);
            ps.setString(5, direccion);
            ps.setString(6, id);

            ps.execute();
            Notifications.getInstance().show(Notifications.Type.SUCCESS, Notifications.Location.BOTTOM_CENTER, "Se modifico correctamente");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "No se modifico correctamente" + e.toString());
        } finally {
            conexion.cerrarConexion();
        }
    }


    public void eliminarCliente(JTable tablaCliente){
        String consulta = "DELETE FROM Clientes WHERE IdCliente=?;";
        try {
            int fila = tablaCliente.getSelectedRow();
            if (fila >= 0) {
                String id;
                id = tablaCliente.getValueAt(fila, 0).toString();
                PreparedStatement ps = conexion.establecerConexion().prepareStatement(consulta);
                ps.setString(1, id);

                ps.execute();

                Notifications.getInstance().show(Notifications.Type.SUCCESS, Notifications.Location.BOTTOM_CENTER, "Se elimino correctamente");

            } else {
                JOptionPane.showMessageDialog(null, "No se selecciono");

            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error de seleccion" + e.toString());
        }
    }
}

