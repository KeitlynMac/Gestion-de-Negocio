package gui;

import DB.ClientesDB;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;

public class pEditarCliente extends JPanel {

    ClientesDB cdb = new ClientesDB();
    private JTextField txtId;
    private JTextField txtCedulaRuc;
    private JTextField txtNombre;
    private JTextField txtCorreo;
    private JTextField txtTelefono;
    private JTextField txtDireccion;

    public pEditarCliente() {
        init();
    }

    public void init() {
        this.setLayout(new MigLayout("wrap, fillx, insets 20", "[fill, grow]", "[center]"));


        JLabel lbId = new JLabel("#", JLabel.LEFT);
        txtId = new JTextField();
        txtId.setFocusable(false);
        lbId.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: +1;"
        );

        txtId.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 15;" +
                "borderWidth: 0;" +
                "margin:10,10,10,10;"
        );


        JLabel lbCedulaRuc = new JLabel("CI o RUC", JLabel.LEFT);
        txtCedulaRuc = new JTextField();
        lbCedulaRuc.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: +1;"
        );

        txtCedulaRuc.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 15;" +
                "borderWidth: 0;" +
                "margin:10,10,10,10;"
        );

        JLabel lbNombre = new JLabel("Nombres y Apellidos", JLabel.LEFT);
        txtNombre = new JTextField();
        lbNombre.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:+1;"
        );

        txtNombre.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 15;" +
                "borderWidth: 0;" +
                "margin:10,10,10,10;"
        );

        JLabel lbCorreo = new JLabel("Correo", JLabel.LEFT);
        txtCorreo = new JTextField();
        lbCorreo.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: +1;"
        );

        txtCorreo.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 15;" +
                "borderWidth: 0;" +
                "margin:10,10,10,10;"
        );

        JLabel lbTelefono = new JLabel("Telefono", JLabel.LEFT);
        txtTelefono = new JTextField();
        lbTelefono.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: +1;"
        );

        txtTelefono.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 15;" +
                "borderWidth: 0;" +
                "margin:10,10,10,10;"
        );

        JLabel lbDireccion = new JLabel("Direccion", JLabel.LEFT);
        txtDireccion = new JTextField();
        lbDireccion.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: +1;"
        );

        txtDireccion.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 15;" +
                "borderWidth: 0;" +
                "margin:10,10,10,10;"
        );

        add(lbId);
        add(txtId, "growx");
        add(lbCedulaRuc);
        add(txtCedulaRuc, "growx");
        add(lbNombre);
        add(txtNombre, "growx");
        add(lbCorreo);
        add(txtCorreo, "growx");
        add(lbTelefono);
        add(txtTelefono, "growx");
        add(lbDireccion);
        add(txtDireccion, "growx");


    }

    public void cargarDatos(String id, String cedula, String nombre, String correo, String telefono, String direccion) {
        txtId.setText(id);
        txtCedulaRuc.setText(cedula);
        txtNombre.setText(nombre);
        txtCorreo.setText(correo);
        txtTelefono.setText(telefono);
        txtDireccion.setText(direccion);
    }

    public void guardarDatos() {

        String id = txtId.getText();
        String cedula = txtCedulaRuc.getText();
        String nombre = txtNombre.getText();
        String correo = txtCorreo.getText();
        String telefono  = txtTelefono.getText();
        String direccion  = txtDireccion.getText();


        cdb.editarCliente(id, cedula, nombre, correo, telefono, direccion);
    }



}
