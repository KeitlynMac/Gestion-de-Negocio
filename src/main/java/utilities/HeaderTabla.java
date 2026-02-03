package utilities;

import javax.swing.*;

import javax.swing.table.TableCellRenderer;
import java.awt.*;

public class HeaderTabla implements TableCellRenderer {

    private final TableCellRenderer oldHeader;

    private final TableCellRenderer oldCell;


    public HeaderTabla(JTable tabla) {

        this.oldHeader = tabla.getTableHeader().getDefaultRenderer();

        this.oldCell = tabla.getDefaultRenderer(Object.class);

        tabla.setDefaultRenderer(Object.class, new TableCellRenderer() {

            @Override

            public Component getTableCellRendererComponent(JTable jTable, Object o, boolean b, boolean b1, int row, int column) {

                JLabel label = (JLabel) oldCell.getTableCellRendererComponent(jTable, o, b, b1, row, column);

                label.setHorizontalAlignment(alineacion(column));

                return label;

            }

        });

    }


    @Override

    public Component getTableCellRendererComponent(JTable jTable, Object o, boolean b, boolean b1, int i, int column) {

        JLabel label = (JLabel) oldHeader.getTableCellRendererComponent(jTable, o, b, b1, i, column);

        label.setHorizontalAlignment(alineacion(column));

        return label;

    }


    protected int alineacion(int column) {

        if (column == 1) {

            return SwingConstants.CENTER;

        }


        return SwingConstants.LEADING;

    }

}
