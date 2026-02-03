package gui;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import raven.drawer.Drawer;
import raven.popup.GlassPanePopup;
import utilities.*;

import javax.swing.*;
import java.awt.*;


public class frPrincipal extends JFrame {
    JPanel panel = new JPanel(new MigLayout("wrap, fillx,insets 35 45 30 45", "fill,350:350"));


    public frPrincipal(){
        GlassPanePopup.install(this);
        MyDrawer drawer = new MyDrawer();
        Drawer.getInstance().setDrawerBuilder(drawer);
        init();

    }

    private void init(){
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        escalarFuente();

        // Usa un BorderLayout para el panel principal para controlar las regiones
        panel = new JPanel(new BorderLayout());
        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "[light]background:darken(@background,6%);" +
                "[dark]background:lighten(@background,3%)"
        );

        // Crea y añade el header en la posición NORTE
        header = BarraMenu();
        panel.add(header, BorderLayout.NORTH);

        // Agrega el panel principal (panel) al JFrame
        add(panel);

        // Instala WindowsTabbed con el panel que contiene el contenido de la pestaña
        // Este panel será el que ocupe la región del centro
        JPanel contentPanel = new JPanel(new BorderLayout());
        panel.add(contentPanel, BorderLayout.CENTER);
        WindowsTabbed.getInstance().install(this, contentPanel);

    }


    private JPanel BarraMenu() {
        JPanel panel = new JPanel(new MigLayout("insets 3"));


        cmdMenu = crearBoton(new FlatSVGIcon("icons/category.svg", 0.5f));
        cmdUndo = crearBoton(new FlatSVGIcon("icons/back.svg", 0.4f));
        cmdRedo = crearBoton(new FlatSVGIcon("icons/chevron-right.svg", 0.4f));
        cmdRefresh = crearBoton(new FlatSVGIcon("icons/refresh.svg", 0.4f));
        cmdMenu.addActionListener(e -> {
            Drawer.getInstance().showDrawer();
        });
        cmdUndo.addActionListener(e -> {

        });
        cmdRedo.addActionListener(e -> {

        });
        cmdRefresh.addActionListener(e -> {

        });

        cmdMenu.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cmdUndo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cmdRedo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        cmdRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        panel.add(cmdMenu);
        panel.add(cmdUndo);
        panel.add(cmdRedo);
        panel.add(cmdRefresh);
        return panel;
    }

    private JButton crearBoton(Icon icon) {
        JButton button = new JButton(icon);
        button.putClientProperty(FlatClientProperties.STYLE, ""
                + "background:$Button.toolbar.background;"
                + "arc:10;"
                + "margin:3,3,3,3;"
                + "borderWidth:0;"
                + "focusWidth:0;"
                + "innerFocusWidth:0");
        return button;
    }

    private void escalarFuente() {
        Dimension screenSize = Toolkit.getDefaultToolkit().getScreenSize();
        int screenWidth = screenSize.width;

        int width, height;
        if (screenWidth >= 1920) {
            width = 3000;
            height = 2200;
        } else if (screenWidth >= 1366) {
            width = 3000;
            height = 2200;
        } else {
            width = 2100;
            height = 1700;
        }

        this.setSize(new Dimension(width, height));
    }

    JButton menu;
    private JPanel header;
    private JButton cmdMenu;
    private JButton cmdUndo;
    private JButton cmdRedo;
    private JButton cmdRefresh;
}
