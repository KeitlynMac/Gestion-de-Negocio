package DB;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;
import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import gui.pMostrarCliente;
import gui.pMostrarProducto;
import gui.pRegistrarCliente;
import raven.popup.DefaultOption;
import raven.popup.GlassPanePopup;
import raven.popup.component.SimplePopupBorder;

public class NuevaVentaDAO {
    Conexion conexion = new Conexion();
    pMostrarProducto pmp;
    double subtotal = 0.0;

    public void serieGenerar(JLabel serie) {
        int serieNumerica = 0;
        String consulta = "SELECT max(CAST(No_Serie AS INTEGER)) FROM Facturas";

        // ✅ Uso de try-with-resources para garantizar el cierre de todos los recursos
        try (Connection conn = conexion.establecerConexion();
                PreparedStatement ps = conn.prepareStatement(consulta);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                serieNumerica = rs.getInt(1);
            }

            serieNumerica++;
            String nuevaSerie = String.format("%05d", serieNumerica);
            serie.setText(nuevaSerie);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo obtener el número de serie: " + e.toString());
        }

    }

    public pMostrarProducto buscarProducto(String codigo) {
        pMostrarProducto pmp = null;
        String consulta = "SELECT Codigo, Nombre, Precio, Stock FROM Producto WHERE Codigo = ?";

        // ✅ Uso de try-with-resources para Connection, PreparedStatement y ResultSet
        try (Connection conn = conexion.establecerConexion();
                PreparedStatement ps = conn.prepareStatement(consulta)) {

            ps.setString(1, codigo);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    // ... (Lógica para obtener datos y crear pmp)
                    String codigoProducto = rs.getString("Codigo");
                    String nombreProducto = rs.getString("Nombre");
                    String precioProducto = rs.getString("Precio");
                    String stockProducto = rs.getString("Stock");

                    pmp = new pMostrarProducto();
                    pmp.setDatosProducto(codigoProducto, nombreProducto, precioProducto,
                            stockProducto);
                } else {
                    JOptionPane.showMessageDialog(null, "No se encontro el Producto");
                }
            } // El ResultSet se cierra aquí

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al buscar producto: " + e.toString());
        }
        // La conexión se cierra automáticamente aquí.
        return pmp;
    }


    public void agregarProducto(pMostrarProducto pmp, JTable tablaVenta) {
        // 1. Obtener los datos de los campos de texto
        String codigoProducto = pmp.getCodigo().getText();
        String nombreProducto = pmp.getNombre().getText();
        // Elimina el signo de dolar y cualquier caracter no numerico
        String precioProducto = pmp.getPrecio().getText().replace("$", "").replace(",", "");
        String cantidadProducto = pmp.getCantidad().getText();
        String stockProducto = pmp.getStock().getText();
        String descuentoProducto = pmp.getDescuento().getText();
        Double total = 0.0;

        // 2. Validar que los campos no estén vacíos y sean números válidos
        if (nombreProducto.isEmpty() || codigoProducto.isEmpty() || precioProducto.isEmpty()
                || cantidadProducto.isEmpty()) {
            JOptionPane.showMessageDialog(null,
                    "Por favor, complete todos los campos de producto.");
            return; // Salir del método
        }

        try {
            double precioPr = Double.parseDouble(precioProducto);
            int cantidadPr = Integer.parseInt(cantidadProducto);
            int stockPr = Integer.parseInt(stockProducto);
            double descuentoPorcentaje = 0.0;
            if (!descuentoProducto.isEmpty()) {
                descuentoPorcentaje = Double.parseDouble(descuentoProducto.replace("%", ""));
            }

            // 3. Calcular el subtotal de la línea y el total con descuento
            double subtotalLinea = precioPr * cantidadPr;
            double totalLinea = subtotalLinea * (1 - descuentoPorcentaje / 100);

            DefaultTableModel modeloTabla = (DefaultTableModel) tablaVenta.getModel();

            // Crear un array de objetos con los datos de la nueva fila
            Object[] fila = new Object[7];
            fila[0] = codigoProducto;
            fila[1] = nombreProducto;
            fila[2] = precioPr;
            fila[3] = cantidadPr;
            fila[4] = descuentoProducto;
            fila[5] = String.format("%.2f", subtotalLinea);
            fila[6] = String.format("%.2f", totalLinea);
            // 4. Agregar la nueva fila al modelo de la tabla
            if (stockPr < 1 || cantidadPr > stockPr) {
                JOptionPane.showMessageDialog(null, "Ya no hay ese producto en stock");
            } else {
                modeloTabla.addRow(fila);
                int stockT = stockPr - cantidadPr;

            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null,
                    "El precio o la cantidad deben ser números válidos.");
        }
    }

    public void agregarCifras(JTable tabla, JLabel subtotalP, JLabel descuentoP, JLabel totalP,
            JLabel pagadoP, JLabel cambioP, JLabel deudaP) {
        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();

        if (modelo.getRowCount() == 0) {
            subtotalP.setText("$0.00");
            descuentoP.setText("-$0.00");
            totalP.setText("$0.00");

            // También debes resetear las cifras de pago
            pagadoP.setText("$0.00");
            cambioP.setText("$0.00");
            deudaP.setText("$0.00");

            return; // Termina el método aquí
        }

        double subtotal = 0.00;
        double totalDescuento = 0.00;
        double montoTotal = 0.00;

        // Obtener el modelo de la tabla para acceder a las filas

        // Iterar sobre cada fila de la tabla
        for (int i = 0; i < modelo.getRowCount(); i++) {

            // Obtener el precio y la cantidad de la fila
            double precioFila = Double.parseDouble(modelo.getValueAt(i, 2).toString());
            double cantidadFila = Double.parseDouble(modelo.getValueAt(i, 3).toString());

            // Obtener el descuento (índice 4)
            String descuentoStr = modelo.getValueAt(i, 4).toString();

            double descuentoPorcentaje = 0.0;
            // Si el campo de descuento no está vacío, lo limpiamos y parseamos
            if (!descuentoStr.isEmpty()) {
                // Eliminar el '%' antes de parsear
                descuentoStr = descuentoStr.replace("%", "");
                descuentoPorcentaje = Double.parseDouble(descuentoStr);
            }

            // Calcular el subtotal de la fila antes del descuento
            double subtotalFila = precioFila * cantidadFila;

            // Calcular el descuento de la fila en monto
            double descuentoMonto = subtotalFila * (descuentoPorcentaje / 100);

            // Sumar al total de descuentos y al subtotal general
            totalDescuento += descuentoMonto;
            subtotal += subtotalFila;
        }

        // Calcular el monto total de la venta
        montoTotal = subtotal - totalDescuento;

        subtotalP.setText(String.format("$%.2f", subtotal));
        descuentoP.setText(String.format("-$%.2f", totalDescuento));
        totalP.setText(String.format("$%.2f", montoTotal));

        // AÑADE ESTO: Recalcular las cifras de pago
        double pagadoActual = Double.parseDouble(pagadoP.getText().replace("$", ""));
        double nuevoCambio = 0.0;
        double nuevaDeuda = 0.0;

        if (pagadoActual >= montoTotal) {
            nuevoCambio = pagadoActual - montoTotal;
        } else {
            nuevaDeuda = montoTotal - pagadoActual;
        }

        cambioP.setText(String.format("$%.2f", nuevoCambio));
        deudaP.setText(String.format("$%.2f", nuevaDeuda));
    }

    public void cancelarVenta(JTable tablaVenta, JLabel subtotal, JLabel descuento, JLabel total,
            JLabel pagadoP, JLabel cambioP, JLabel deudaP, JLabel efectivo, JLabel transferencia) {
        DefaultTableModel modeloTabla = (DefaultTableModel) tablaVenta.getModel();
        modeloTabla.setRowCount(0);
        subtotal.setText("$0.00");
        descuento.setText("$0.00");
        total.setText("$0.00");
        pagadoP.setText("$0.00");
        cambioP.setText("$0.00");
        deudaP.setText("$0.00");
        efectivo.setText("$0.00");
        transferencia.setText("$0.00");
    }

    public void eliminarProducto(JTable tablaVenta, JLabel subtotalP, JLabel descuentoP,
            JLabel totalP, JLabel pagadoP, JLabel cambioP, JLabel deudaP) {
        DefaultTableModel modelo = (DefaultTableModel) tablaVenta.getModel();

        // 1. Obtener el índice de la fila seleccionada
        int filaSeleccionada = tablaVenta.getSelectedRow();

        // 2. Validar que una fila esté seleccionada
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(null, "Por favor, seleccione una fila para eliminar.");
            return;
        }

        // 3. Eliminar la fila del modelo
        modelo.removeRow(filaSeleccionada);

        // 4. Volver a calcular todos los totales
        agregarCifras(tablaVenta, subtotalP, descuentoP, totalP, pagadoP, cambioP, deudaP);
    }


    public void editarProducto(JTable tabla, JLabel subtotalP, JLabel descuentoP, JLabel totalP,
            JLabel pagadoP, JLabel cambioP, JLabel deudaP) {
        // 1. Obtener el índice de la fila seleccionada
        int filaSeleccionada = tabla.getSelectedRow();
        if (filaSeleccionada == -1) {
            JOptionPane.showMessageDialog(null, "Por favor, seleccione una fila para editar.");
            return;
        }

        DefaultTableModel modelo = (DefaultTableModel) tabla.getModel();

        try {
            // 2. Obtener los datos de la fila seleccionada
            String codigo = modelo.getValueAt(filaSeleccionada, 0).toString();
            String nombre = modelo.getValueAt(filaSeleccionada, 1).toString();
            String precio = modelo.getValueAt(filaSeleccionada, 2).toString();
            String cantidad = modelo.getValueAt(filaSeleccionada, 3).toString();
            String descuento = modelo.getValueAt(filaSeleccionada, 4).toString();

            // 3. Crear y configurar el panel de edición
            pMostrarProducto pm = new pMostrarProducto(); // pMostrarProducto es tu panel de agregar
                                                          // producto
            pm.setDatosProducto(codigo, nombre, precio, "0"); // Asumo que stock es 0 en edición
            pm.getCantidad().setText(cantidad);
            pm.getDescuento().setText(descuento); // Asumo que tienes un JTextField para el
                                                  // descuento en pMostrarProducto

            // 4. Mostrar el popup de edición
            DefaultOption option = new DefaultOption() {
                @Override
                public boolean closeWhenClickOutside() {
                    return true;
                }
            };

            String actions[] = new String[] {"Cancelar", "Guardar Cambios"};
            GlassPanePopup
                    .showPopup(new SimplePopupBorder(pm, "Editar Producto", actions, (pc, i) -> {
                        if (i == 1) { // Lógica para el botón "Guardar Cambios"
                            // 5. Obtener los nuevos datos del panel
                            String nuevaCantidad = pm.getCantidad().getText();
                            String nuevoDescuento = pm.getDescuento().getText();

                            // 6. Validar y actualizar la fila en la tabla
                            try {
                                double precioD = Double.parseDouble(precio);
                                int nuevaCantidadD = Integer.parseInt(nuevaCantidad);
                                double nuevoDescuentoD = 0.0;
                                if (!nuevoDescuento.isEmpty()) {
                                    nuevoDescuentoD =
                                            Double.parseDouble(nuevoDescuento.replace("%", ""));
                                }

                                // 7. Recalcular el subtotal de la línea
                                double subtotalLinea =
                                        precioD * nuevaCantidadD * (1 - nuevoDescuentoD / 100);

                                // 8. Actualizar los valores en la tabla
                                modelo.setValueAt(nuevaCantidad, filaSeleccionada, 3);
                                modelo.setValueAt(nuevoDescuento, filaSeleccionada, 4);
                                modelo.setValueAt(subtotalLinea, filaSeleccionada, 5);

                                // 9. Recalcular los totales del panel de la derecha
                                agregarCifras(tabla, subtotalP, descuentoP, totalP, pagadoP,
                                        cambioP, deudaP);

                                pc.closePopup();
                            } catch (NumberFormatException ex) {
                                JOptionPane.showMessageDialog(null,
                                        "La cantidad o el descuento deben ser números válidos.");
                            }
                        } else {
                            pc.closePopup();
                        }
                    }), option);

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al obtener los datos de la fila.");
        }
    }

    // En pVenta.java

    public void agregarMontoPago(JTextField pagoTextField, JLabel total, JLabel pagado,
            JLabel cambio, JLabel deuda, JLabel metodoPagoLabel) {
        try {
            // Obtener el valor total de la factura
            double totalFactura = Double.parseDouble(total.getText().replace("$", ""));

            // Obtener el monto ingresado en el popup
            double pagoMonto = Double.parseDouble(pagoTextField.getText().replace("$", ""));

            // Obtener los valores actuales de las etiquetas de pago
            double pagadoActual = Double.parseDouble(pagado.getText().replace("$", ""));
            double metodoPagoActual =
                    Double.parseDouble(metodoPagoLabel.getText().replace("$", ""));

            // Sumar el nuevo monto a los valores actuales
            double nuevoPagado = pagadoActual + pagoMonto;
            double nuevoMetodoPago = metodoPagoActual + pagoMonto;

            // Recalcular el cambio y la deuda
            double nuevoCambio = 0.0;
            double nuevaDeuda = 0.0;

            if (nuevoPagado >= totalFactura) {
                nuevoCambio = nuevoPagado - totalFactura;
                nuevaDeuda = 0.0;
            } else {
                nuevaDeuda = totalFactura - nuevoPagado;
                nuevoCambio = 0.0;
            }

            // Actualizar las etiquetas con los nuevos valores
            pagado.setText(String.format("$%.2f", nuevoPagado));
            cambio.setText(String.format("$%.2f", nuevoCambio));
            deuda.setText(String.format("$%.2f", nuevaDeuda));
            metodoPagoLabel.setText(String.format("$%.2f", nuevoMetodoPago));

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Por favor, ingrese un monto válido.");
        }
    }

    public pMostrarCliente buscarCliente(String cedula) {
        pMostrarCliente pmc = null;
        String consulta =
                "SELECT Cedula_Ruc, Nombre_Apellido, Correo, Telefono, Direccion FROM Clientes WHERE Cedula_Ruc = ?";

        // ✅ Uso de try-with-resources para Connection y PreparedStatement
        try (Connection conn = conexion.establecerConexion();
                PreparedStatement ps = conn.prepareStatement(consulta)) {

            ps.setString(1, cedula);

            try (ResultSet rs = ps.executeQuery()) { // Cierre automático del ResultSet
                if (rs.next()) {
                    // 1. Obtén los datos del ResultSet
                    String cedulaCliente = rs.getString("Cedula_Ruc");
                    String nombreCliente = rs.getString("Nombre_Apellido");
                    String correoCliente = rs.getString("Correo");
                    String telefonoCliente = rs.getString("Telefono");
                    String direccionCliente = rs.getString("Direccion");

                    // 2. Crea una instancia del nuevo panel
                    pmc = new pMostrarCliente();

                    // 3. Pasa los datos al panel a través de un método setter
                    pmc.setCliente(cedulaCliente, nombreCliente, correoCliente, telefonoCliente,
                            direccionCliente);
                } else {
                    JOptionPane.showMessageDialog(null, "No se encontro el Cliente");
                    pRegistrarCliente prc = new pRegistrarCliente();
                    prc.setVisible(true);
                }
            } // El ResultSet se cierra aquí

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al buscar cliente: " + e.toString());
        }
        // La conexión y el PreparedStatement se cierran automáticamente aquí.
        return pmc;
    }

    // Modifica la firma del método para recibir el panel de cliente encontrado (pmc)
    // Asumo que 'factura' en el método es el JPanel 'cifras' del ActionListener.
    public JLabel[] agregarCliente(JPanel cifrasPanel, pMostrarCliente pmc) {
        // 1. Obtener la cédula del cliente encontrado
        String cedulaCliente = pmc.getCedula_ruc().getText();

        // 2. Crear los JLabels para mostrar la información
        JLabel lbCedula = new JLabel("Cedula/Ruc"); // Etiqueta del campo
        JLabel cedula = new JLabel(cedulaCliente); // Valor del campo

        lbCedula.putClientProperty(FlatClientProperties.STYLE, "font: +1;");
        cedula.putClientProperty(FlatClientProperties.STYLE, "font: bold +1;");


        int insertionIndex = 2;

        cifrasPanel.add(lbCedula, "split 2, gapright 150, gapbottom 5, gaptop 12", insertionIndex);
        cifrasPanel.add(cedula, "align right, wrap", insertionIndex + 1);

        cifrasPanel.revalidate();
        cifrasPanel.repaint();

        // DEVOLVER los JLabels creados
        return new JLabel[] {lbCedula, cedula};
    }


    // Generar la venta

    public void generarVenta(String cedulaRucCliente, String noSerie, double subtotalVenta,
            double descuentoVenta, double montoTotal, double pagado, double cambio, double deuda,
            String metodoPago, JTable tablaDetalle, double montoEfectivo, // Nuevo: Monto pagado en
                                                                          // efectivo
            double montoTransferencia) {
        // La conexión se maneja dentro del try-catch/finally principal.
        Connection conn = null;
        File facturaPdfFile = null;

        try {
            // 1. Establecer la conexión y preparar la transacción
            conn = conexion.establecerConexion();
            conn.setAutoCommit(false); // Inicia la transacción

            // 2. Determinar el Estado de la Factura
            String estado = (deuda > 0.0) ? "Pendiente" : "Pagada";

            // 3. Obtener el ID del cliente (USANDO TRY-WITH-RESOURCES)
            int idCliente = 0;
            String cedulaCliente = "";
            String nombreCliente = "";
            String correoCliente = "";
            String telefonoCliente = "";
            String direccionCliente = "";

            String sqlCliente = "SELECT * FROM Clientes WHERE Cedula_Ruc = ?";
            try (PreparedStatement psCliente = conn.prepareStatement(sqlCliente)) {
                psCliente.setString(1, cedulaRucCliente);

                try (ResultSet rsCliente = psCliente.executeQuery()) {
                    if (rsCliente.next()) {
                        idCliente = rsCliente.getInt("IdCliente");
                        cedulaCliente = rsCliente.getString("Cedula_Ruc");
                        nombreCliente = rsCliente.getString("Nombre_Apellido");
                        correoCliente = rsCliente.getString("Correo");
                        telefonoCliente = rsCliente.getString("Telefono");
                        direccionCliente = rsCliente.getString("Direccion");
                    } else {
                        JOptionPane.showMessageDialog(null,
                                "Error: Cliente no encontrado para la cédula/RUC: "
                                        + cedulaRucCliente);
                        // Si el cliente no existe y no es un "consumidor final", hacemos rollback y
                        // salimos.
                        conn.rollback();
                        return;
                    }
                }
            }

            // 4. Guardar la Factura (USANDO TRY-WITH-RESOURCES)
            SimpleDateFormat dateFormat = new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");
            SimpleDateFormat vencimiento = new SimpleDateFormat("dd-MM-yyyy");
            String fechaActual = dateFormat.format(new java.util.Date());
            String fechaVencimientoCalculada = null;
            String noFechaVencimiento = "N/A";

            if (deuda > 0.0) {
                Calendar cal = Calendar.getInstance(); // Obtiene la fecha y hora actual
                cal.add(Calendar.DAY_OF_MONTH, 10); // Suma 10 días

                // Formatea la fecha futura al formato deseado (ej: 09-10-2025)
                fechaVencimientoCalculada = vencimiento.format(cal.getTime());
            }

            String sqlFactura =
                    "INSERT INTO Facturas (No_Serie, Cliente_IdCliente, FechaVenta, Monto, Estado, Pago, Deuda, Fecha_Vencimiento) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            int idFactura = 0;

            try (PreparedStatement psFactura =
                    conn.prepareStatement(sqlFactura, Statement.RETURN_GENERATED_KEYS)) {
                psFactura.setString(1, noSerie);
                psFactura.setInt(2, idCliente);
                psFactura.setString(3, fechaActual);
                psFactura.setDouble(4, montoTotal);
                psFactura.setString(5, estado);
                psFactura.setString(6, metodoPago);
                psFactura.setDouble(7, deuda);

                if (deuda > 0.0) {
                    psFactura.setString(8, fechaVencimientoCalculada);
                } else {
                    psFactura.setString(8, noFechaVencimiento);
                }

                psFactura.executeUpdate();

                // Obtener el ID de la factura generada
                try (ResultSet rsFactura = psFactura.getGeneratedKeys()) {
                    if (rsFactura.next()) {
                        idFactura = rsFactura.getInt(1);
                    }
                }
            }

            ArrayList<String[]> productosFactura = new ArrayList<>();

            // 5. Guardar el Detalle de Factura y actualizar Stock (USANDO TRY-WITH-RESOURCES)
            String sqlDetalle =
                    "INSERT INTO Detalle_Factura (CantidadProductos, PrecioVenta, Factura_IdFactura, Producto_IdProducto) VALUES (?, ?, ?, ?)";
            String sqlStockActualizar =
                    "UPDATE Producto SET Stock = Stock - ? WHERE IdProducto = ?";
            String sqlProducto = "SELECT IdProducto, Nombre FROM Producto WHERE Codigo = ?";

            // Preparamos los statements fuera del bucle, pero los statements internos (ResultSet)
            // se manejan con try-with-resources dentro del bucle para garantizar el cierre.
            try (PreparedStatement psDetalle = conn.prepareStatement(sqlDetalle);
                    PreparedStatement psStockUpdate = conn.prepareStatement(sqlStockActualizar);
                    PreparedStatement psProducto = conn.prepareStatement(sqlProducto)) {

                for (int i = 0; i < tablaDetalle.getRowCount(); i++) {
                    String codigoProducto = tablaDetalle.getValueAt(i, 0).toString();
                    double precioVenta =
                            Double.parseDouble(tablaDetalle.getValueAt(i, 2).toString());
                    int cantidad = Integer.parseInt(tablaDetalle.getValueAt(i, 3).toString());

                    // ✅ CORRECCIÓN DE DATOS: Obtenemos el descuento y subtotal específicos de la
                    // línea
                    // Asumo: Columna 4 es Descuento (%) y Columna 5 es el Subtotal de línea.
                    String descuentoLineaStr = tablaDetalle.getValueAt(i, 4).toString(); // Descuento
                                                                                         // de línea
                                                                                         // (ej:
                                                                                         // "30" o
                                                                                         // "19")
                    String subtotalLineaStr = tablaDetalle.getValueAt(i, 5).toString(); // Subtotal
                                                                                        // de línea
                                                                                        // (ej:
                                                                                        // "48.6" o
                                                                                        // "60.00")
                    double totalLinea =
                            Double.parseDouble(tablaDetalle.getValueAt(i, 6).toString()); // Columna
                                                                                          // 6:
                                                                                          // Total
                                                                                          // de
                                                                                          // Línea
                                                                                          // (aplicando
                                                                                          // descuento)


                    int idProducto = 0;
                    String nombreProducto = "";

                    // ... (Búsqueda del ID y Nombre del Producto - sin cambios) ...
                    psProducto.setString(1, codigoProducto);
                    try (ResultSet rsProducto = psProducto.executeQuery()) {
                        if (rsProducto.next()) {
                            idProducto = rsProducto.getInt("IdProducto");
                            nombreProducto = rsProducto.getString("Nombre");
                        }
                    }


                    productosFactura.add(
                            new String[] {codigoProducto, nombreProducto, String.valueOf(cantidad),
                                    String.valueOf(precioVenta), descuentoLineaStr, // Se usa el
                                                                                    // descuento por
                                                                                    // LÍNEA (ej:
                                                                                    // "30")
                                    subtotalLineaStr, // Se usa el subtotal por LÍNEA (ej: "48.6")
                                    String.format("%.2f", totalLinea)});
                }
            }

            // 6. Confirma la transacción
            conn.commit();
            JOptionPane.showMessageDialog(null, "Venta generada con éxito. Estado: " + estado);

            // 7. Generar y enviar el PDF (incluyendo los montos detallados de pago)
            facturaPdfFile = generarFacturaPdf(noSerie, cedulaCliente, nombreCliente, correoCliente,
                    telefonoCliente, direccionCliente, productosFactura, subtotalVenta,
                    descuentoVenta, montoTotal, pagado, cambio, deuda, metodoPago, estado,
                    montoEfectivo, // NUEVO
                    montoTransferencia, fechaVencimientoCalculada);

            // ... (Tu lógica de envío de correo, sin cambios) ...

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al generar la venta: " + e.getMessage());
            try {
                if (conn != null) {
                    conn.rollback(); // Deshace los cambios si algo falló
                }
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        } finally {
            // 8. Cierra la conexión SIEMPRE
            if (conn != null) {
                conexion.cerrarConexion();
            }
        }
    }

    // Importaciones necesarias: Asegúrate de tener estas en tu archivo
    // import com.itextpdf.text.*;
    // import com.itextpdf.text.pdf.*;

    public File generarFacturaPdf(String numFac, String rucCi, String nombreCliente,
            String correoCliente, String telefonoCliente, String direccionCliente,
            ArrayList<String[]> productosFactura, double subtotalVenta, double descuentoVenta,
            double totalVenta, double pagado, double cambio, double deuda, String metodoPago,
            String estado, double montoEfectivo, double montoTransferencia,
            String fechaVencimiento) {
        Document document = new Document(PageSize.A4, 50, 50, 50, 50);
        File pdfFile = null;
        try {
            String ruta = System.getProperty("user.home") + File.separator + "Sistema Facturacion"
                    + File.separator + "Facturas";
            String nombreArchivo = "Factura_" + numFac + ".pdf";
            String rutaCompleta = ruta + File.separator + nombreArchivo;

            File directorio = new File(ruta);
            if (!directorio.exists()) {
                directorio.mkdirs();
            }

            pdfFile = new File(rutaCompleta);

            PdfWriter writer = PdfWriter.getInstance(document, new FileOutputStream(rutaCompleta));
            writer.setPageEvent(new HeaderFooter());
            document.open();

            // Definición de la paleta minimalista
            BaseColor COLOR_NEGRO_TITULO = new BaseColor(50, 50, 50); // Negro Oscuro para
                                                                      // encabezados
            BaseColor COLOR_AZUL_RESALTE = new BaseColor(0, 86, 163); // Azul para totales y Resalte
            BaseColor COLOR_NEGRO = new BaseColor(0, 0, 0);
            BaseColor COLOR_GRIS_OSCURO = new BaseColor(80, 80, 80); // Texto secundario
            BaseColor COLOR_GRIS_LINEA = new BaseColor(200, 200, 200); // Líneas sutiles
            BaseColor COLOR_ROJO = new BaseColor(200, 0, 0); // Líneas sutiles

            // Fuentes minimalistas
            Font fontCompany =
                    new Font(Font.FontFamily.HELVETICA, 20, Font.BOLD, COLOR_NEGRO_TITULO);
            Font fontInvoiceTitle = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD, COLOR_ROJO);
            Font fontSubHeader =
                    new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COLOR_GRIS_OSCURO);
            Font fontTexto = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL, COLOR_NEGRO);
            Font fontTableTitle = new Font(Font.FontFamily.HELVETICA, 10, Font.BOLD, COLOR_NEGRO);
            Font fontTotal = new Font(Font.FontFamily.HELVETICA, 12, Font.BOLD, COLOR_NEGRO_TITULO);

            // --- 1. SECCIÓN SUPERIOR: Empresa y Título ---
            PdfPTable topSection = new PdfPTable(2);
            topSection.setWidthPercentage(100);
            topSection.setWidths(new float[] {3f, 2f});
            topSection.getDefaultCell().setBorder(Rectangle.NO_BORDER);

            // Información de la empresa (Izquierda)
            PdfPTable companyTitle = new PdfPTable(1);
            companyTitle.getDefaultCell().setBorder(Rectangle.NO_BORDER);
            companyTitle.addCell(createCell("Tu Negocio", fontCompany, Element.ALIGN_LEFT));
            companyTitle.addCell(createCell(" ", fontCompany, Element.ALIGN_LEFT));

            PdfPTable datosEmpresa = new PdfPTable(1);
            datosEmpresa.setWidthPercentage(100);
            datosEmpresa.setSpacingBefore(10);
            datosEmpresa.getDefaultCell().setBorder(Rectangle.NO_BORDER);

            datosEmpresa.addCell(createCell("Info Negocio", fontTotal, Element.ALIGN_LEFT));
            datosEmpresa.addCell(createCell("RUC: 0910291029001", fontTexto, Element.ALIGN_LEFT));
            datosEmpresa.addCell(createCell("Dirección: Av.IDK", fontTexto, Element.ALIGN_LEFT));
            datosEmpresa.addCell(createCell("Tel: 09012092012 | Email: correo@correo.gmail",
                    fontTexto, Element.ALIGN_LEFT));


            PdfPTable invoiceInfo = new PdfPTable(1);
            invoiceInfo.getDefaultCell().setBorder(Rectangle.NO_BORDER);
            invoiceInfo.addCell(createCell("Factura", fontInvoiceTitle, Element.ALIGN_RIGHT));

            topSection.addCell(companyTitle);
            topSection.addCell(invoiceInfo);
            document.add(topSection);
            document.add(datosEmpresa);

            // Línea separadora
            document.add(new Paragraph(" ", new Font(Font.FontFamily.HELVETICA, 1)));
            document.add(createLine(1.0f, COLOR_NEGRO));


            // Seccion Info de la factura
            PdfPTable infoFactura = new PdfPTable(4);
            infoFactura.setWidthPercentage(100);
            infoFactura.setWidths(new float[] {1.0f, 1.0f, 1.0f, 1.0f}); // Ancho equitativo para
                                                                         // los 3 bloques
            infoFactura.setSpacingBefore(10);
            infoFactura.setSpacingAfter(10);
            infoFactura.getDefaultCell().setBorder(Rectangle.NO_BORDER);

            infoFactura.addCell(createStackedCell("Total", // Título
                    fontSubHeader, // Fuente para el Título
                    "$" + String.format("%.2f", totalVenta), // Valor
                    fontTexto, // Fuente para el Valor (usamos fontTotal para que resalte)
                    Element.ALIGN_CENTER // Alineamos a la derecha
            ));

            infoFactura.addCell(createStackedCell("N° Factura", // Título
                    fontSubHeader, // Fuente para el Título
                    numFac, // Valor
                    fontTexto, // Fuente para el Valor (usamos fontTotal para que resalte)
                    Element.ALIGN_CENTER));

            infoFactura.addCell(createStackedCell("Fecha", // Título
                    fontSubHeader, // Fuente para el Título
                    new SimpleDateFormat("dd-MM-yyyy HH:mm").format(new Date()), // Valor
                    fontTexto, // Fuente para el Valor
                    Element.ALIGN_CENTER));

            infoFactura.addCell(createStackedCell("Fecha Vencimiento", // Título
                    fontSubHeader, // Fuente para el Título
                    fechaVencimiento, fontTexto, // Fuente para el Valor
                    Element.ALIGN_CENTER));



            document.add(infoFactura);


            document.add(createLine(0.5f, COLOR_NEGRO));


            // --- 2. SECCIÓN DE DATOS DEL CLIENTE ---
            PdfPTable clientTable = new PdfPTable(2);
            clientTable.setWidthPercentage(100);
            clientTable.setWidths(new float[] {1.0f, 1.0f});
            clientTable.setSpacingBefore(10);
            clientTable.getDefaultCell().setBorder(Rectangle.NO_BORDER);

            clientTable.addCell(createCell("Info Cliente", fontTexto, Element.ALIGN_CENTER));
            clientTable.addCell(
                    createCell("Cliente: " + nombreCliente, fontTexto, Element.ALIGN_CENTER));
            clientTable.addCell(createCell("RUC/CI: " + rucCi, fontTexto, Element.ALIGN_CENTER));
            clientTable.addCell(
                    createCell("Dirección: " + direccionCliente, fontTexto, Element.ALIGN_CENTER));
            clientTable.addCell(
                    createCell("Teléfono: " + telefonoCliente, fontTexto, Element.ALIGN_CENTER));
            clientTable.addCell(
                    createCell("Correo: " + correoCliente, fontTexto, Element.ALIGN_CENTER));

            document.add(clientTable);

            document.add(createLine(1.0f, COLOR_NEGRO));

            // --- 3. TABLA DE PRODUCTOS (Minimalista y 7 columnas) ---
            PdfPTable tablaProductos = new PdfPTable(7); // 7 COLUMNAS
            tablaProductos.setWidthPercentage(100);
            tablaProductos.setSpacingBefore(15);
            // Anchos: Cant, Cod, Nombre, PrecioUnit, Desc(%), SubtotalLinea, TotalLinea
            tablaProductos.setWidths(new float[] {0.8f, 1.2f, 3.0f, 1.5f, 1.0f, 1.5f, 1.5f});

            String[] headers =
                    {"CANT.", "#", "NOMBRE", "PRECIO UNIT.", "DESC. (%)", "SUBTOTAL", "TOTAL"};
            for (String header : headers) {
                PdfPCell cellHeader = new PdfPCell(new Phrase(header, fontTableTitle));
                cellHeader.setHorizontalAlignment(Element.ALIGN_CENTER);
                cellHeader.setPadding(8);
                cellHeader.setBorder(Rectangle.BOTTOM); // Solo borde inferior
                cellHeader.setBorderColor(COLOR_NEGRO_TITULO);
                cellHeader.setBorderWidth(1.0f);
                tablaProductos.addCell(cellHeader);
            }


            // Mapeo de datos
            for (String[] productoData : productosFactura) {
                // Fila de datos con borde inferior sutil
                BaseColor borderColor = COLOR_GRIS_LINEA;
                float borderWidth = 0.5f;

                // Cantidad (index 2)
                tablaProductos.addCell(createDataCell(productoData[2], fontTexto,
                        Element.ALIGN_CENTER, borderColor, borderWidth));

                // Código (index 0)
                tablaProductos.addCell(createDataCell(productoData[0], fontTexto,
                        Element.ALIGN_CENTER, borderColor, borderWidth));

                // Nombre (index 1)
                tablaProductos.addCell(createDataCell(productoData[1], fontTexto,
                        Element.ALIGN_LEFT, borderColor, borderWidth));

                // Precio Unitario (index 3)
                tablaProductos.addCell(createDataCell("$" + productoData[3], fontTexto,
                        Element.ALIGN_RIGHT, borderColor, borderWidth));

                // Descuento (%) (index 4) - Se muestra el valor de la columna 4 de la tabla con el
                // símbolo %
                tablaProductos.addCell(createDataCell(productoData[4] + "", fontTexto,
                        Element.ALIGN_RIGHT, borderColor, borderWidth));

                // Subtotal Línea (index 5) - Subtotal de la línea (antes de descuento general)
                tablaProductos.addCell(createDataCell("$" + productoData[5], fontTexto,
                        Element.ALIGN_RIGHT, borderColor, borderWidth));

                // Total Línea (index 6) - Total de la línea (después del descuento de línea)
                tablaProductos.addCell(createDataCell("$" + productoData[6], fontTexto,
                        Element.ALIGN_RIGHT, borderColor, borderWidth));
            }
            document.add(tablaProductos);


            // --- 4. SECCIÓN DE TOTALES ---
            PdfPTable tablaTotales = new PdfPTable(2);
            tablaTotales.setWidthPercentage(40);
            tablaTotales.setHorizontalAlignment(Element.ALIGN_RIGHT);
            tablaTotales.setSpacingBefore(15);
            tablaTotales.getDefaultCell().setBorder(Rectangle.NO_BORDER);

            // Subtotal General
            tablaTotales.addCell(createCell("SUBTOTAL:", fontSubHeader, Element.ALIGN_LEFT));
            tablaTotales.addCell(createCell("$" + String.format("%.2f", subtotalVenta), fontTexto,
                    Element.ALIGN_RIGHT));

            // Descuento General
            tablaTotales
                    .addCell(createCell("DESCUENTO GENERAL:", fontSubHeader, Element.ALIGN_LEFT));
            tablaTotales.addCell(createCell("$ " + String.format("%.2f", descuentoVenta), fontTexto,
                    Element.ALIGN_RIGHT));

            // TOTAL FINAL (Línea de Resalte)
            PdfPCell totalLabelCell = createCell("TOTAL:", fontTotal, Element.ALIGN_LEFT);
            totalLabelCell.setBorder(Rectangle.TOP);
            totalLabelCell.setBorderWidth(1f);
            totalLabelCell.setBorderColor(COLOR_NEGRO_TITULO);
            tablaTotales.addCell(totalLabelCell);

            PdfPCell totalValueCell = createCell("$" + String.format("%.2f", totalVenta), fontTotal,
                    Element.ALIGN_RIGHT);
            totalValueCell.setBorder(Rectangle.TOP);
            totalValueCell.setBorderWidth(1f);
            totalValueCell.setBorderColor(COLOR_NEGRO_TITULO);
            tablaTotales.addCell(totalValueCell);

            // PAGOS Y CAMBIO
            tablaTotales.addCell(createCell("PAGADO:", fontSubHeader, Element.ALIGN_LEFT));
            tablaTotales.addCell(createCell("$" + String.format("%.2f", pagado), fontTexto,
                    Element.ALIGN_RIGHT));

            if (montoEfectivo > 0.0) {
                tablaTotales.addCell(createCell("Efectivo", fontTexto, Element.ALIGN_LEFT));
                tablaTotales.addCell(createCell("$" + String.format("%.2f", montoEfectivo),
                        fontTexto, Element.ALIGN_RIGHT));
            }
            if (montoTransferencia > 0.0) {
                tablaTotales.addCell(createCell("Transferencia", fontTexto, Element.ALIGN_LEFT));
                tablaTotales.addCell(createCell("$" + String.format("%.2f", montoTransferencia),
                        fontTexto, Element.ALIGN_RIGHT));
            }

            tablaTotales.addCell(createCell("CAMBIO:", fontSubHeader, Element.ALIGN_LEFT));
            tablaTotales.addCell(createCell("$" + String.format("%.2f", cambio), fontTexto,
                    Element.ALIGN_RIGHT));

            // DEUDA (Línea de separación)
            PdfPCell deudaLabelCell = createCell("DEUDA (" + estado.toUpperCase() + "):",
                    fontSubHeader, Element.ALIGN_LEFT);
            deudaLabelCell.setBorder(Rectangle.TOP);
            deudaLabelCell.setBorderWidth(0.5f);
            deudaLabelCell.setBorderColor(COLOR_GRIS_LINEA);
            tablaTotales.addCell(deudaLabelCell);

            PdfPCell deudaValueCell =
                    createCell("$" + String.format("%.2f", deuda), fontTexto, Element.ALIGN_RIGHT);
            deudaValueCell.setBorder(Rectangle.TOP);
            deudaValueCell.setBorderWidth(0.5f);
            deudaValueCell.setBorderColor(COLOR_GRIS_LINEA);
            tablaTotales.addCell(deudaValueCell);

            document.add(tablaTotales);

            JOptionPane.showMessageDialog(null, "PDF generado correctamente:\n" + nombreArchivo);
            return pdfFile;

        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Error al generar PDF: " + e.getMessage());
            e.printStackTrace();
            return null;
        } finally {
            if (document.isOpen()) {
                document.close();
            }
        }
    }

    /**
     * Helper method for standard cells (no border by default)
     */
    private PdfPCell createCell(String text, Font font, int alignment) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        return cell;
    }

    /**
     * Helper method for data cells with a specific bottom border
     */
    private PdfPCell createDataCell(String text, Font font, int alignment, BaseColor borderColor,
            float borderWidth) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setPadding(5);
        cell.setHorizontalAlignment(alignment);
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setBorderWidthBottom(borderWidth); // Aplica solo borde inferior
        cell.setBorderColor(borderColor);
        return cell;
    }

    // Mantenemos createLine y HeaderFooter
    private PdfPTable createLine(float thickness, BaseColor color) {
        PdfPTable lineTable = new PdfPTable(1);
        lineTable.setWidthPercentage(100);
        lineTable.setSpacingBefore(10); // Espacio superior
        lineTable.setSpacingAfter(10); // Espacio inferior

        PdfPCell cell = new PdfPCell(new Phrase(""));
        cell.setFixedHeight(thickness); // Define el grosor de la línea
        cell.setBorder(Rectangle.NO_BORDER);
        cell.setBackgroundColor(color);
        lineTable.addCell(cell);
        return lineTable;
    }

    /**
     * Helper method para crear una celda con texto apilado (Título sobre Valor).
     */
    private PdfPCell createStackedCell(String title, Font titleFont, String value, Font valueFont,
            int alignment) {
        // Tabla anidada para apilar Título y Valor
        PdfPTable nestedTable = new PdfPTable(1);
        nestedTable.setWidthPercentage(100);
        nestedTable.getDefaultCell().setBorder(Rectangle.NO_BORDER);

        // 1. Título (Label)
        PdfPCell titleCell = createCell(title, titleFont, alignment);
        titleCell.setPadding(0);
        nestedTable.addCell(titleCell);

        // 2. Valor
        PdfPCell valueCell = createCell(value, valueFont, alignment);
        valueCell.setPaddingTop(2); // Pequeño espacio entre título y valor
        valueCell.setPaddingBottom(5);
        nestedTable.addCell(valueCell);

        // Celda contenedora que alberga la tabla apilada
        PdfPCell containerCell = new PdfPCell(nestedTable);
        containerCell.setBorder(Rectangle.NO_BORDER);
        containerCell.setPadding(0);
        return containerCell;
    }

    public class HeaderFooter extends PdfPageEventHelper {

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte canvas = writer.getDirectContent();
            Font fontFooter = new Font(Font.FontFamily.HELVETICA, 10, Font.NORMAL,
                    new BaseColor(150, 150, 150));

            ColumnText.showTextAligned(canvas, Element.ALIGN_CENTER,
                    new Phrase("Gracias por su compra.", fontFooter),
                    document.getPageSize().getWidth() / 2, document.bottomMargin() - 15, 0);

            ColumnText.showTextAligned(canvas, Element.ALIGN_RIGHT,
                    new Phrase("Página " + writer.getPageNumber(), fontFooter),
                    document.getPageSize().getWidth() - document.rightMargin(),
                    document.bottomMargin() - 15, 0);
        }
    }
}
