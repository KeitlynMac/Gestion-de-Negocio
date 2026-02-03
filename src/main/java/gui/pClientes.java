package gui;

import DB.ClientesDB;
import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;
import net.miginfocom.swing.MigLayout;
import raven.alerts.MessageAlerts;
import raven.modal.component.DropShadowBorder;
import raven.popup.DefaultOption;
import raven.popup.GlassPanePopup;
import raven.popup.component.PopupCallbackAction;
import raven.popup.component.PopupController;
import raven.popup.component.SimplePopupBorder;
import raven.toast.Notifications;
import utilities.HeaderTabla;
import utilities.TabbedForm;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;

public class pClientes extends TabbedForm {
    ClientesDB cdb = new ClientesDB();

    public pClientes() {
        init();
    }

    public void instalarGlassPane() {
        Component root = SwingUtilities.getRoot(this);

        if (root instanceof JFrame) {
            JFrame frame = (JFrame) root;
            GlassPanePopup.install(frame);
            Notifications.getInstance().setJFrame(frame);
        }
    }

    public void init() {
        instalarGlassPane();
        JPanel panel = new JPanel(new MigLayout("wrap, fillx, insets 20 10 10 10", "[fill]", "[push]"));
        JPanel headerPanel = new JPanel(new MigLayout("insets 0", "[fill, grow]", ""));

        setLayout(new MigLayout("fill, insets 20", "[center]", "[center]"));


        panel.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 25;" +
                "background:$Table.background;"
        );

        panel.setBorder(new DropShadowBorder(new Insets(5, 5, 10, 5), 15));

        JLabel lbCliente = new JLabel("CLIENTES", JLabel.LEFT);
        lbCliente.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold +6;"
        );

        lbCliente.setBorder(new EmptyBorder(0, 10, 4, 0));

        JTextField txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 15;" +
                "borderWidth: 0;" +
                "focusWidth: 0;" +
                "innerFocusWidth: 0;" +
                "margin:10,20,10,20;"
        );

        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "CI/RUC o Nombre");
        txtBuscar.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, new FlatSVGIcon("icons/user-search.svg", 0.35f));


        JButton btnNew = new JButton("Nuevo");
        btnNew.setBackground(Color.decode("#3b64ff"));
        FlatSVGIcon newIcon = new FlatSVGIcon("icons/plus.svg", 0.30f);
        btnNew.setIcon(newIcon);
        btnNew.setForeground(Color.decode("#ffffff"));
        JButton btnEdit = new JButton("Editar");
        FlatSVGIcon editIcon = new FlatSVGIcon("icons/pencil.svg", 0.30f);
        btnEdit.setIcon(editIcon);
        //btnEdit.setBackground(Color.decode("#eaf747"));
        JButton btnDelete = new JButton("Eliminar");
        FlatSVGIcon deleteIcon = new FlatSVGIcon("icons/square-rounded-x.svg", 0.30f);
        btnDelete.setIcon(deleteIcon);
        //btnDelete.setBackground(Color.decode("#ff6961"));

        btnNew.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold;"
        );
        btnEdit.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold;"

        );
        btnDelete.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold;"

        );


        // Crear el modelo de la tabla
        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Definir las columnas
        modelo.addColumn("#");
        modelo.addColumn("Cedula/Ruc");
        modelo.addColumn("Nombres y Apellidos");
        modelo.addColumn("Correo");
        modelo.addColumn("Telefono");
        modelo.addColumn("Direccion");

        // Crear la JTable y establecer el modelo
        JTable tabla = new JTable(modelo);
        tabla.setFocusable(false);


        // Agregar la tabla en un JScrollPane
        JScrollPane scrollPane = new JScrollPane(tabla);
        EmptyBorder bordeVacio = new EmptyBorder(0, 0, 0, 0);
        scrollPane.setBorder(bordeVacio);

        tabla.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "" +
                "height:30;" +
                "hoverBackground:null;" +
                "pressedBackground:null;" +
                "separatorColor:$TableHeader.background;" +
                "font:bold +2;" +
                "foreground: #9f9f9f"
        );

        tabla.putClientProperty(FlatClientProperties.STYLE, "" +
                "rowHeight:50;" +
                "showHorizontalLines:true;" +
                "intercellSpacing:0,1;" +
                "cellFocusColor:$TableHeader.hoverBackground;" +
                "selectionBackground:$TableHeader.hoverBackground;" +
                "font: +1;"


        );

        scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" +
                "trackArc:999;" +
                "trackInsets:3,3,3,3;" +
                "thumbInsets:3,3,3,3;" +
                "background:$Table.background;"
        );

        tabla.getTableHeader().setDefaultRenderer(new HeaderTabla(tabla));


        headerPanel.add(lbCliente, "wrap, gapbottom 10");
        headerPanel.add(txtBuscar, "split 4, growx, pushx");

        // ✅ Agrega los botones con las restricciones de tamaño y alineación
        headerPanel.add(btnNew, "align right, gapleft 15, sizegroup btn, width 80:100:120");
        headerPanel.add(btnEdit, "sizegroup btn, width 80:100:120");
        headerPanel.add(btnDelete, "wrap, sizegroup btn, width 80:100:120");

        panel.add(scrollPane, "grow, push");

        cdb.mostrarClientes(tabla, modelo);

        txtBuscar.addKeyListener(new KeyListener() {
            @Override
            public void keyTyped(KeyEvent e) {
                String cedula = txtBuscar.getText();
                cdb.buscarCliente(tabla, cedula, modelo);
            }

            @Override
            public void keyPressed(KeyEvent keyEvent) {

            }

            @Override
            public void keyReleased(KeyEvent keyEvent) {

            }
        });

        btnNew.addActionListener(e -> {
            pRegistrarCliente pr = new pRegistrarCliente();
            ClientesDB cdb = new ClientesDB();
            DefaultOption option = new DefaultOption() {
                @Override
                public boolean closeWhenClickOutside() {
                    return true;
                }
            };

            String actions[] = new String[]{"Cancelar", "Guardar"};
            GlassPanePopup.showPopup(new SimplePopupBorder(pr, "Nuevo Cliente", actions, (pc, i) -> {
                if (i == 1) {
                    pr.guardarDatos();
                    pc.closePopup();
                    cdb.mostrarClientes(tabla, modelo);
                } else {
                    pc.closePopup();
                }
            }), option);
        });

        btnEdit.addActionListener(e -> {
            int filaSeleccionada = tabla.getSelectedRow();


            if (filaSeleccionada >= 0) {

                pEditarCliente pe = new pEditarCliente();
                ClientesDB cdb = new ClientesDB();


                cdb.seleccionarCliente(pe, tabla);

                DefaultOption option = new DefaultOption() {
                    @Override
                    public boolean closeWhenClickOutside() {
                        return true;
                    }
                };

                String actions[] = new String[]{"Cancelar", "Guardar"};

                GlassPanePopup.showPopup(new SimplePopupBorder(pe, "Editar Cliente", actions, (pc, i) -> {
                    if (i == 1) {
                        MessageAlerts.getInstance().showMessage("Editar Cliente", "Estas seguro que quieres editar este cliente?", MessageAlerts.MessageType.WARNING, MessageAlerts.OK_OPTION, new PopupCallbackAction() {
                            @Override
                            public void action(PopupController popupController, int i) {
                                if (i == MessageAlerts.OK_OPTION) {
                                    pe.guardarDatos();
                                    pc.closePopup();
                                    cdb.mostrarClientes(tabla, modelo);
                                }
                            }
                        });
                    } else {
                        pc.closePopup();
                    }
                }), option);

            } else {

                MessageAlerts.getInstance().showMessage("Cliente no seleccionado", "Tiene que seleccionar el cliente a editar");

            }
        });


        btnDelete.addActionListener(e -> {
            int filaSeleccionada = tabla.getSelectedRow();


            if (filaSeleccionada >= 0) {

                MessageAlerts.getInstance().showMessage("Eliminar Cliente", "Estas seguro que quiere eliminar este cliente?", MessageAlerts.MessageType.ERROR, MessageAlerts.OK_OPTION, new PopupCallbackAction() {
                    @Override
                    public void action(PopupController popupController, int i) {
                        if (i == MessageAlerts.OK_OPTION) {
                            cdb.eliminarCliente(tabla);
                            cdb.mostrarClientes(tabla, modelo);
                        }
                    }
                });

            } else {

                MessageAlerts.getInstance().showMessage("Cliente no seleccionado", "Tiene que seleccionar el cliente a eliminar");

            }
        });


        // Agregar el panel al contenedor principal
        add(headerPanel, "wrap, growx");
        add(panel, "grow, push");

    }
}
