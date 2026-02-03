package gui;

import java.awt.Dimension;
import java.awt.Insets;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSeparator;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import DB.NuevaVentaDAO;
import net.miginfocom.swing.MigLayout;
import raven.alerts.MessageAlerts;
import raven.modal.component.DropShadowBorder;
import raven.popup.DefaultOption;
import raven.popup.GlassPanePopup;
import raven.popup.component.PopupCallbackAction;
import raven.popup.component.PopupController;
import raven.popup.component.SimplePopupBorder;
import utilities.HeaderTabla;
import utilities.TabbedForm;

public class pVenta extends TabbedForm {
    private JLabel lbCedulaCliente = null;
    private JLabel cedulaClienteValor = null;
    private JPanel cifrasPanel; // Para guardar la referencia al panel 'cifras'

    public pVenta() {
        init();
    }

    void init() {
        NuevaVentaDAO nv = new NuevaVentaDAO();
        JPanel contenedor = new JPanel(new MigLayout("wrap 2, fill, insets 20", "[grow, fill]20[grow, fill]", "[grow, fill]"));
        JPanel contenedorHeaderTabla = new JPanel(new MigLayout("wrap, fillx", "fill, 900:900", "[]"));
        JPanel header = new JPanel(new MigLayout("insets 10", "[fill,grow]"));
        JPanel ptabla = new JPanel(new MigLayout("wrap, fillx, insets 20 10 10 10", "[fill]", "[push]"));
        JPanel factura = new JPanel(new MigLayout("wrap, fillx, insets 20", "[fill]", "[push]"));

        //Header
        JLabel titulo = new JLabel("Generar Venta", JLabel.RIGHT);
        titulo.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: bold +4;"
        );
        header.putClientProperty(FlatClientProperties.STYLE, "" + "arc: 20;" + "[light]background:darken(@background,6%);" + "[dark]background:lighten(@background,3%)");

        JTextField txtBuscar = new JTextField();
        txtBuscar.putClientProperty(FlatClientProperties.STYLE, "" + "arc: 15;" + "borderWidth: 0;" + "focusWidth: 0;" + "innerFocusWidth: 0;" + "margin:10,20,10,20;" + "[light]background:darken(@background,9%);" + "[dark]background:lighten(@background,9%)");

        txtBuscar.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar Producto por Codigo");

        JButton searchButton = new JButton(new FlatSVGIcon("icons/search.svg", 0.35f));
        searchButton.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "[light]background:darken(@background,9%);" +
                "[dark]background:lighten(@background,9%);"+
                        "margin:8,30,8,30;" +
                "hoverBackground: #4d3cac;" +
                "pressedBackground: #3a2a95;" +
                "borderWidth:0;" +
                "focusWidth:0;" +
                "innerFocusWidth:0"

        );

        JButton btnEliminar= new JButton("Eliminar");
        FlatSVGIcon deleteIcon = new FlatSVGIcon("icons/square-rounded-x.svg", 0.30f);
        btnEliminar.setIcon(deleteIcon);
        btnEliminar.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold;" +
                "foreground: #ffffff;" +
                "background:#8c8c8c ;"
        );

        JButton btnEditar = new JButton("Editar");
        FlatSVGIcon editarIcon = new FlatSVGIcon("icons/pencil.svg", 0.30f);
        btnEditar.setIcon(editarIcon);
        btnEditar.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold;" +
                "foreground: #ffffff;" +
                "background: #8c8c8c;"
        );


        JButton btnCancelarVenta = new JButton("Cancelar Venta");
        FlatSVGIcon cancelarIcon = new FlatSVGIcon("icons/square-rounded-x.svg", 0.30f);
        btnCancelarVenta.setIcon(cancelarIcon);
        btnCancelarVenta.putClientProperty(FlatClientProperties.STYLE, "" +
                "font:bold;" +
                "foreground: #ffffff;" +
                "background: #8c8c8c;"
        );



        //Tabla
        ptabla.putClientProperty(FlatClientProperties.STYLE, "" + "arc: 25;" +
                "background:$Table.background;"
        );


        ptabla.setPreferredSize(new Dimension(ptabla.getPreferredSize().width, 900));

        DefaultTableModel modelo = new DefaultTableModel() {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // Definir las columnas
        modelo.addColumn("Codigo");
        modelo.addColumn("Nombre");
        modelo.addColumn("Precio");
        modelo.addColumn("Cantidad");
        modelo.addColumn("Descuento");
        modelo.addColumn("Subtotal");
        modelo.addColumn("Total");


        // Crear la JTable y establecer el modelo
        JTable tabla = new JTable(modelo);
        tabla.setFocusable(false);


        // Agregar la tabla en un JScrollPane
        JScrollPane scrollPane = new JScrollPane(tabla);
        EmptyBorder bordeVacio = new EmptyBorder(0, 0, 0, 0);
        scrollPane.setBorder(bordeVacio);

        tabla.getTableHeader().putClientProperty(FlatClientProperties.STYLE, "" + "height:30;" + "hoverBackground:null;" + "pressedBackground:null;" + "separatorColor:$TableHeader.background;" + "font:bold +2;" + "foreground: #9f9f9f");

        tabla.putClientProperty(FlatClientProperties.STYLE, "" + "rowHeight:50;" + "showHorizontalLines:true;" + "intercellSpacing:0,1;" + "cellFocusColor:$TableHeader.hoverBackground;" + "selectionBackground:$TableHeader.hoverBackground;" + "font: +1;"


        );

        scrollPane.getVerticalScrollBar().putClientProperty(FlatClientProperties.STYLE, "" + "trackArc:999;" + "trackInsets:3,3,3,3;" + "thumbInsets:3,3,3,3;" + "background:$Table.background;");

        tabla.getTableHeader().setDefaultRenderer(new HeaderTabla(tabla));

        JPanel searchPanel = new JPanel(new MigLayout("insets 0, fillx", "[grow, fill]5[]")); // 5 is the gap

// Add the text field and button to this new panel

        JTextField txtBuscarCliente = new JTextField();
        txtBuscarCliente.putClientProperty(FlatClientProperties.STYLE, "" + "arc: 15;" + "borderWidth: 0;" + "focusWidth: 0;" + "innerFocusWidth: 0;" + "margin:10,20,10,20;" + "[light]background:darken(@background,9%);" + "[dark]background:lighten(@background,9%)");
        txtBuscarCliente.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Buscar cliente por cedula/ruc");
        JButton buscarCliente = new JButton(new FlatSVGIcon("icons/search.svg", 0.35f));
        buscarCliente.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "[light]background:darken(@background,9%);" +
                "[dark]background:lighten(@background,9%);"+
                "margin:8,30,8,30;" +
                "hoverBackground: #4d3cac;" +
                "pressedBackground: #3a2a95;" +
                "borderWidth:0;" +
                "focusWidth:0;" +
                "innerFocusWidth:0"

        );

        searchPanel.add(txtBuscarCliente, "growx, pushx");
        searchPanel.add(buscarCliente);

        //Factura
        factura.putClientProperty(FlatClientProperties.STYLE, "" + "arc: 20;" + "[light]background:darken(@background,6%);" + "[dark]background:lighten(@background,3%)");
        factura.setBorder(new DropShadowBorder(new Insets(5, 5, 10, 5), 15));
        JPanel cifras = new JPanel(new MigLayout("insets 0", "[grow, fill]", "[]"));
        cifras.putClientProperty(FlatClientProperties.STYLE, "background:null");

        cifrasPanel = cifras;

        JLabel serie  = new JLabel("");

        JLabel lbFactura = new JLabel("Nº Factura");
        cifras.add(lbFactura, "split 2, gapright 150, gapbottom 10");
        lbFactura.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: bold +1;"+
                "foreground: #ff3723;"
        );
        cifras.add(serie, "align right, wrap");
        nv.serieGenerar(serie);
        serie.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: bold +1"
        );

        JLabel lbsubtotal = new JLabel("Subtotal");
        cifras.add(lbsubtotal, "split 2, gapright 170, gapbottom 5, gaptop 12");

        JLabel subtotal = new JLabel("$0.00");
        cifras.add(subtotal, "align right, wrap");
        subtotal.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: bold +1"
        );

        cifras.add(new JSeparator(), "span, growx, wrap");

        // Descuentos
        JLabel lbDescuento = new JLabel("Descuento");
        cifras.add(lbDescuento, "split 2, gapright 150, gapbottom 5, gaptop 5 ");

        JLabel descuento = new JLabel("$0.00");
        cifras.add(descuento, "align right, gapleft 0, wrap");
        descuento.putClientProperty(FlatClientProperties.STYLE,"" +
                "font: bold +1;"
        );

        // Separador
        cifras.add(new JSeparator(), "span, growx, wrap");

        // Total
        JLabel lbtotal = new JLabel("Total".toUpperCase());
        lbtotal.putClientProperty(FlatClientProperties.STYLE,"" +
                "font: bold +3;" +
                "foreground: #5646d6;"
        );
        cifras.add(lbtotal, "split 2, gapright 180, gaptop 5");
        JLabel total= new JLabel("$0.00");
        total.putClientProperty(FlatClientProperties.STYLE,"" +
                "font: bold +3;"
        );
        cifras.add(total, "align right, wrap");


        // Agrega este panel de resumen al panel principal de la derecha
        factura.add(cifras, "growx, wrap");

        JPanel metodoPago = new JPanel(new MigLayout("insets 0", "[grow, fill]", "[]"));
        metodoPago.putClientProperty(FlatClientProperties.STYLE, "background:null");

// Pagado
        JLabel lbpagado = new JLabel("Pagado".toUpperCase());
        metodoPago.add(lbpagado, "split 2, gaptop 15, gapright 170");

        JLabel pagado = new JLabel("$0.00");
        metodoPago.add(pagado, "align right, wrap");
        pagado.putClientProperty(FlatClientProperties.STYLE,"" +
                "font: bold +1;"
        );

        JLabel lbCambio= new JLabel("Cambio".toUpperCase());
        metodoPago.add(lbCambio, "split 2, gaptop 15, gapright 170");

        JLabel cambio = new JLabel("$0.00");
        metodoPago.add(cambio, "align right, wrap");
        cambio.putClientProperty(FlatClientProperties.STYLE,"" +
                "font: bold +1;"
        );

        JLabel lbDeuda= new JLabel("Deuda".toUpperCase());
        metodoPago.add(lbDeuda, "split 2, gaptop 15, gapright 180");

        JLabel deuda = new JLabel("$0.00");
        metodoPago.add(deuda, "align right, wrap");
        deuda.putClientProperty(FlatClientProperties.STYLE,"" +
                "font: bold +1;" +
                "foreground: #ff3723;"
        );

        metodoPago.add(new JSeparator(), "span, growx, wrap");

// Añadir pago
        metodoPago.add(new JLabel("AÑADIR PAGO"), "wrap, gaptop 15");

        // Botones de pago (con íconos si los tienes)

        JButton btnEfectivo = new JButton("EFECTIVO");
        FlatSVGIcon efectivoIcon = new FlatSVGIcon("icons/cash.svg", 0.35f);
        btnEfectivo.setIcon(efectivoIcon);
        metodoPago.add(btnEfectivo, "split 2, growx, pushx, gaptop 8");
        btnEfectivo.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "background:#00b658;" +
                "foreground: #ffffff;" +
                "font: bold;" +
                "margin:8,30,8,30;" +
                "hoverBackground: #005432;" +
                "borderWidth:0;" +
                "focusWidth:0;" +
                "innerFocusWidth:0"

        );
        JLabel efectivo = new JLabel("$0.00");
        efectivo.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: bold +1;"
        );
        metodoPago.add(efectivo, "wrap");

        JButton btnTransferencia = new JButton("TRANSFERENCIA");
        FlatSVGIcon transferenciaIcon = new FlatSVGIcon("icons/bank.svg", 0.35f);
        btnTransferencia.setIcon(transferenciaIcon);
        metodoPago.add(btnTransferencia, "split 2, growx, pushx, gaptop 14");
        btnTransferencia.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "background:#00b658;" +
                "foreground: #ffffff;" +
                "font: bold;" +
                "margin:8,30,8,30;" +
                "hoverBackground: #005432;" +
                "borderWidth:0;" +
                "focusWidth:0;" +
                "innerFocusWidth:0"

        );
        JLabel transferencia= new JLabel("$0.00");
        transferencia.putClientProperty(FlatClientProperties.STYLE, "" +
                "font: bold +1;"
        );
        metodoPago.add(transferencia, "wrap");


        factura.add(metodoPago, "growx, wrap");

        // Botón para finalizar venta
        JButton btnGenerarVenta = new JButton("Generar Venta");
        metodoPago.add(btnGenerarVenta, "growx, wrap, gaptop 20");
        btnGenerarVenta.putClientProperty(FlatClientProperties.STYLE, "" +
                "arc: 20;" +
                "background:#5656d6;" +
                "foreground: #ffffff;" +
                "font: bold;" +
                "margin:12,30,12,30;" +
                "hoverBackground: #9f9f9f;" +
                "borderWidth:0;" +
                "focusWidth:0;" +
                "innerFocusWidth:0"
        );

        //Acciones


        searchButton.addActionListener(e ->{
            String codigo = txtBuscar.getText();
            // 1. Llama al método y guarda el panel devuelto (será null si no lo encuentra)
            pMostrarProducto pm = nv.buscarProducto(codigo);

            if (pm != null) {

                DefaultOption option = new DefaultOption() {
                    @Override
                    public boolean closeWhenClickOutside() {
                        return true;
                    }
                };

                String actions[] = new String[]{"Cancelar", "Agregar"};
                GlassPanePopup.showPopup(new SimplePopupBorder(pm, "", actions,(pc, i) -> {
                    if (i == 1) {
                        nv.agregarProducto(pm, tabla);
                        nv.agregarCifras(tabla, subtotal,descuento,total, pagado, cambio, deuda);
                        pc.closePopup();
                    } else {
                        // Lógica al cancelar
                        pc.closePopup();
                    }
                }), option);
            }
        });

        btnCancelarVenta.addActionListener(e ->{
            nv.cancelarVenta(tabla, subtotal, descuento, total, pagado, cambio, deuda, efectivo, transferencia);
            if (lbCedulaCliente != null && cifrasPanel != null) {
                cifrasPanel.remove(lbCedulaCliente);
                lbCedulaCliente = null; // Resetear la referencia
            }
            if (cedulaClienteValor != null && cifrasPanel != null) {
                cifrasPanel.remove(cedulaClienteValor);
                cedulaClienteValor = null; // Resetear la referencia
            }

            if (cifrasPanel != null) {
                cifrasPanel.revalidate();
                cifrasPanel.repaint();
            }
        });

        btnEliminar.addActionListener(e ->{
            int filaSeleccionada = tabla.getSelectedRow();


            if (filaSeleccionada >= 0) {

                MessageAlerts.getInstance().showMessage("Eliminar Fila", "Estas seguro que quiere eliminar este producto?", MessageAlerts.MessageType.ERROR, MessageAlerts.OK_OPTION, new PopupCallbackAction() {
                    @Override
                    public void action(PopupController popupController, int i) {
                        if (i == MessageAlerts.OK_OPTION) {
                            nv.eliminarProducto(tabla, subtotal,descuento,total, pagado, cambio, deuda);
                        }
                    }
                });

            } else {

                MessageAlerts.getInstance().showMessage("Fila no seleccionada", "Tiene que seleccionar la fila a eliminar");

            }
        });

        btnEditar.addActionListener(e ->{
            nv.editarProducto(tabla, subtotal, descuento, total, pagado, cambio, deuda);
        });

        btnEfectivo.addActionListener(e ->{
                metodoPago mp = new metodoPago();

                DefaultOption option = new DefaultOption() {
                    @Override
                    public boolean closeWhenClickOutside() {
                        return true;
                    }
                };

                String actions[] = new String[]{"Cancelar", "Agregar"};
                GlassPanePopup.showPopup(new SimplePopupBorder(mp, "", actions,(pc, i) -> {
                    if (i == 1) {
                        nv.agregarMontoPago(mp.getPago(), total, pagado, cambio, deuda, efectivo);
                        pc.closePopup();
                    } else {
                        pc.closePopup();
                    }
                }), option);

        });

        btnTransferencia.addActionListener(e ->{

                metodoPago mp = new metodoPago();
                mp.getTitulo().setText("Tranferencia");




                DefaultOption option = new DefaultOption() {
                    @Override
                    public boolean closeWhenClickOutside() {
                        return true;
                    }
                };

                String actions[] = new String[]{"Cancelar", "Agregar"};
                GlassPanePopup.showPopup(new SimplePopupBorder(mp, "", actions,(pc, i) -> {
                    if (i == 1) {
                        nv.agregarMontoPago(mp.getPago(), total, pagado, cambio, deuda, transferencia);
                        pc.closePopup();
                    } else {
                        pc.closePopup();
                    }
                }), option);

        });


        buscarCliente.addActionListener(e ->{
            String cedula = txtBuscarCliente.getText();
            // 1. Llama al método y guarda el panel devuelto (será null si no lo encuentra)
            pMostrarCliente pmc = nv.buscarCliente(cedula);

            if (pmc != null) {

                DefaultOption option = new DefaultOption() {
                    @Override
                    public boolean closeWhenClickOutside() {
                        return true;
                    }
                };

                String actions[] = new String[]{"Cancelar", "Agregar"};
                GlassPanePopup.showPopup(new SimplePopupBorder(pmc, "", actions,(pc, i) -> {
                    if (i == 1) {
                        JLabel[] clienteLabels = nv.agregarCliente(cifras, pmc);

                        lbCedulaCliente = clienteLabels[0];
                        cedulaClienteValor = clienteLabels[1];

                        pc.closePopup();
                    } else {
                        // Lógica al cancelar
                        pc.closePopup();
                    }
                }), option);
            }


        });

        // ... dentro del metodo init()

// Nuevo: Accionador para el boton Generar Venta
        // ... (Despues de donde declaras btnGenerarVenta)

        btnGenerarVenta.addActionListener(e -> {
            // 1. Validaciones básicas
            if (tabla.getRowCount() == 0) {
                MessageAlerts.getInstance().showMessage("Error de Venta", "Debe agregar al menos un producto a la tabla.", MessageAlerts.MessageType.ERROR);
                return;
            }

            // 2. Recopilar y Parsear datos de la UI

            // Función auxiliar para limpiar y parsear JLabel
            java.util.function.Function<JLabel, Double> parseLabel = (label) -> {
                try {
                    // Limpia '$', ',' y convierte a Double
                    return Double.parseDouble(label.getText().replace("$", "").replace(",", ""));
                } catch (NumberFormatException ex) {
                    return 0.0;
                }
            };

            double subtotalVenta = parseLabel.apply(subtotal);
            double descuentoVenta = parseLabel.apply(descuento);
            double montoTotal = parseLabel.apply(total);
            double pagadoVenta = parseLabel.apply(pagado);
            double cambioVenta = parseLabel.apply(cambio);
            double deudaVenta = parseLabel.apply(deuda);

            // ✅ CAMPOS CLAVE: Montos detallados individuales
            final double efectivoPagado = parseLabel.apply(efectivo);
            final double transferenciaPagada = parseLabel.apply(transferencia);

            // * Datos de Cabecera y Cliente
            String noSerie = serie.getText();
            String cedulaRucCliente = txtBuscarCliente.getText();

            // * Lógica de determinación del Método de Pago (para guardar en la BD)
            String metodoPagoSt;

            if (efectivoPagado > 0.0 && transferenciaPagada > 0.0) {
                metodoPagoSt = "Mixto";
            } else if (transferenciaPagada > 0.0) {
                metodoPagoSt = "Transferencia";
            } else if (efectivoPagado > 0.0) {
                metodoPagoSt = "Efectivo";
            } else {
                metodoPagoSt = "Crédito"; // Si no hay pagos registrados
            }

            // 3. Validación de Pago/Deuda
            // Se valida que si hay un total, el pago debe ser suficiente o debe haber una deuda registrada.
            if (montoTotal > 0.0 && pagadoVenta < montoTotal && deudaVenta == 0.0) {
                MessageAlerts.getInstance().showMessage("Error de Pago", "El monto pagado es insuficiente y no se registró una deuda.", MessageAlerts.MessageType.ERROR);
                return;
            }

            // Asignar cliente final si no se ingresó cédula
            if (cedulaRucCliente.isEmpty()) {
                cedulaRucCliente = "9999999999";
            }


            // 4. Llamada al método generarVenta de NuevaVentaDAO
            try {
                // Asegúrate de que esta llamada coincide con la nueva firma del método en NuevaVentaDAO
                nv.generarVenta(
                        cedulaRucCliente,
                        noSerie,
                        subtotalVenta,
                        descuentoVenta,
                        montoTotal,
                        pagadoVenta,
                        cambioVenta,
                        deudaVenta,
                        metodoPagoSt,
                        tabla,
                        efectivoPagado,      // ✅ NUEVO: Monto de Efectivo
                        transferenciaPagada  // ✅ NUEVO: Monto de Transferencia
                );

                // 5. Limpiar la interfaz después de una venta exitosa
                btnCancelarVenta.doClick(); // Simular clic en Cancelar Venta
                nv.serieGenerar(serie); // Generar el nuevo número de factura

            } catch (Exception ex) {
                MessageAlerts.getInstance().showMessage("Error Crítico", "Ocurrió un error al procesar la venta: " + ex.getMessage(), MessageAlerts.MessageType.ERROR);
                ex.printStackTrace();
            }
        });



        txtBuscarCliente.setText("0959097544");


        header.add(txtBuscar, "split 5, growx,  pushx, width 20:20");
        header.add(searchButton, "align right, gapleft 5");
        header.add(btnEliminar, "align right, gapleft 15, sizegroup btn,width 90:150:150 ");
        header.add(btnEditar, "align right, gapleft 15, sizegroup btn,width 90:150:150 ");
        header.add(btnCancelarVenta, "align right, gapleft 15, sizegroup btn,width 90:150:150 ");
        ptabla.add(scrollPane, "grow, push");
        contenedorHeaderTabla.add(header);
        contenedorHeaderTabla.add(ptabla);
        contenedorHeaderTabla.add(searchPanel, "growx, pushx, gaptop 20, width 100:300:300");
        contenedor.add(contenedorHeaderTabla, "growx, pushx");
        contenedor.add(factura, "growx, push");
        add(contenedor);
    }




}
