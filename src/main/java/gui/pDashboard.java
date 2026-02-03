package gui;

import com.formdev.flatlaf.FlatClientProperties;
import net.miginfocom.swing.MigLayout;
import utilities.TabbedForm;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class pDashboard extends TabbedForm {

    public pDashboard(){
        init();
    }

    public void init(){
        JPanel panel = new JPanel(new MigLayout("wrap, fillx,insets 35 45 30 45", "fill,350:350"));

        setLayout(new MigLayout("fill,insets 20", "[center]", "[center]"));

        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "[light]background:darken(@background,9%);" +
                "[dark]background:lighten(@background,9%)"
        );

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

        panel.add(lbtitulo);
        panel.add(descripcion);

        add(panel);
    }

}
