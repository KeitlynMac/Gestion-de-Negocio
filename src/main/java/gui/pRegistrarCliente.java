package gui;

import DB.ClientesDB;
import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;

import javax.swing.*;
import java.awt.*;

public class pRegistrarCliente extends JPanel {

    ClientesDB cdb = new ClientesDB();
    private JTextField txtCedulaRuc;
    private JTextField txtNombre;
    private JTextField txtCorreo;
    private JTextField txtTelefono;
    private JTextField txtDireccion;

    public pRegistrarCliente() {
        init();
    }

    public void init() {
        this.setLayout(new MigLayout("wrap, fillx, insets 20", "[fill, grow]", "[center]"));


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

    public void guardarDatos() {
        cdb.registrarClientes(txtCedulaRuc, txtNombre, txtCorreo, txtTelefono, txtDireccion);
    }
}
