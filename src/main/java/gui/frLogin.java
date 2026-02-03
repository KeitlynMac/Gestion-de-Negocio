package gui;

import DB.Conexion;
import DB.LoginDAO;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import raven.modal.component.DropShadowBorder;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class frLogin extends JFrame {

    public frLogin() {
        init();
    }

    private void init() {
        Conexion conexion = new Conexion();
        conexion.establecerConexion();
        //Contenedor(frame)
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        escalarFuente();
        setLocationRelativeTo(null);


        //Panel inicio de sesion
        JPanel panel = new JPanel(new MigLayout("wrap, fillx,insets 35 45 30 45", "fill,350:350"));
        setLayout(new MigLayout("fill,insets 20", "[center]", "[center]"));

        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "[light]background:darken(@background,6%);" +
                "[dark]background:lighten(@background,3%)"
        );

        panel.setBorder(new DropShadowBorder(new Insets(5, 5, 10, 5), 15));

        JLabel lbtitulo = new JLabel("Bienvenido!", JLabel.CENTER);
        lbtitulo.setBorder(new EmptyBorder(4, 6, 4, 6));
        JLabel descripcion = new JLabel("Inicia sesion para acceder a tu dashboard", JLabel.CENTER);
        descripcion.setBorder(new EmptyBorder(4, 6, 4, 6));

        lbtitulo.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +10"
        );

        descripcion.putClientProperty(FlatClientProperties.STYLE, "" +
                "[light]foreground:lighten(@foreground,50%);" +
                "[dark]foreground:darken(@foreground,50%)"
        );

        txtUsuario = new JTextField();
        txtClave = new JPasswordField();
        lbUsuario = new JLabel("Usuario");
        lbClave = new JLabel("Clave");

        txtUsuario.setText("Admin");
        txtClave.setText("12345678");

        Font fuenteActual = lbUsuario.getFont();
        lbUsuario.setFont(new Font(fuenteActual.getName(), Font.BOLD, fuenteActual.getSize()));

        Font fuenteActual2 = lbClave.getFont();
        lbClave.setFont(new Font(fuenteActual2.getName(), Font.BOLD, fuenteActual2.getSize()));
        FlatSVGIcon iconUser = new FlatSVGIcon("icons/user-circle.svg", 50, 50);
        JLabel iconUs = new JLabel(iconUser);
        FlatSVGIcon user = new FlatSVGIcon("icons/user.svg", 0.30f);
        JLabel us = new JLabel(user);
        btnLogin = new JButton("Iniciar Sesión");
        btnLogin.setBackground(Color.decode("#4e4aff"));
        btnLogin.setForeground(Color.decode("#ffffff"));
        btnLogin.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));


        txtClave.putClientProperty(FlatClientProperties.STYLE, "" +
                "showRevealButton:true"
        );

        lbUsuario.setBorder(new EmptyBorder(4, 0, 4, 0));
        lbClave.setBorder(new EmptyBorder(4, 0, 4, 0));

        txtUsuario.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu usuario");
        txtUsuario.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new FlatSVGIcon("icons/user.svg", 0.30f));
        txtClave.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ingresa tu clave");
        txtClave.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new FlatSVGIcon("icons/lock-password.svg", 0.30f));

        panel.add(lbtitulo);
        panel.add(descripcion);
        panel.add(lbUsuario, "gapy 8");
        panel.add(txtUsuario);
        panel.add(lbClave, "gapy 8");
        panel.add(txtClave);
        lbmensaje = new JLabel("Usuario o Clave incorrecta");
        lbmensaje.setForeground(Color.decode("#cc2b00"));
        lbmensaje.setVisible(false);
        panel.add(lbmensaje);
        panel.add(btnLogin, "gapy 10");
        add(panel);
        eventos();


    }

    private void eventos() {
        btnLogin.addActionListener(e -> {
            LoginDAO login = new LoginDAO();
            login.verificacionAcceso(this, txtUsuario, txtClave, lbmensaje);
        });
    }

    public void escalarFuente() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;

        int width, height;
        if (screenWidth >= 1920) {
            width = 2000;
            height = 1200;
        } else if (screenWidth >= 1366) {
            width = 2000;
            height = 1200;
        } else {
            width = 1100;
            height = 700;
        }

        this.setSize(new Dimension(width, height));
    }

    private JLabel lbUsuario;
    private JLabel lbClave;
    private JTextField txtUsuario;
    private JPasswordField txtClave;
    private JButton btnLogin;
    private JLabel lbmensaje;


}

