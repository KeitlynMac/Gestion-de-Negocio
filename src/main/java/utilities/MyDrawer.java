package utilities;

import gui.*;
import raven.drawer.Drawer;
import raven.drawer.component.SimpleDrawerBuilder;
import raven.drawer.component.footer.SimpleFooterData;
import raven.drawer.component.header.SimpleHeaderData;
import raven.drawer.component.menu.MenuAction;
import raven.drawer.component.menu.MenuEvent;
import raven.drawer.component.menu.SimpleMenuOption;
import raven.drawer.component.menu.data.Item;
import raven.swing.AvatarIcon;



import java.awt.*;

public class MyDrawer extends SimpleDrawerBuilder {

    CambiarTema themesChange;

    public MyDrawer() {
        themesChange = new CambiarTema();
    }


    @Override
    public Component getFooter() {
        return themesChange;
    }

    @Override
    public SimpleHeaderData getSimpleHeaderData() {
        return new SimpleHeaderData()
                .setIcon(new AvatarIcon(getClass().getResource("/icons/admin.png"), 60, 60, 999))
                .setTitle("Administrador")
                .setDescription("Administrador del negocio");
    }

    @Override
    public SimpleMenuOption getSimpleMenuOption() {
        Item[] items = new Item[]{
                new Item("Dashboard", "layout-dashboard.svg"),
                new Item("Ventas", "sell.svg"),
                new Item("Clientes", "users-plus.svg"),
                new Item("Productos", "shopping-cart.svg"),
                new Item("Cerrar Sesion", "logout.svg")

        };


        return new SimpleMenuOption()
                .setMenus(items)
                .setBaseIconPath("icons")
                .setIconScale(0.45f)
                .addMenuEvent(new MenuEvent() {
                    @Override
                    public void selected(MenuAction action, int[] index) {
                        if (index.length == 1) {
                            if (index[0] == 0) {
                                WindowsTabbed.getInstance().addTab(new pDashboard());
                            } else if (index[0] == 1) {
                                WindowsTabbed.getInstance().addTab(new pVenta());
                            } else if (index[0] == 2) {
                                WindowsTabbed.getInstance().addTab(new pClientes());
                            } else if (index[0] == 3) {
                                WindowsTabbed.getInstance().addTab(new pProductos());
                            }

                            // Cierra el menú después de seleccionar una opción
                            Drawer.getInstance().closeDrawer();

                        } else if (index.length == 2) {
                            if (index[0] == 1) {
                                if (index[1] == 0) {
                                    // ...
                                } else if (index[1] == 1) {
                                    // ...
                                }
                            }

                            // Cierra el menú también para submenús
                            Drawer.getInstance().closeDrawer();
                        }
                    }
                });
    }

    @Override
    public SimpleFooterData getSimpleFooterData() {

        return new SimpleFooterData()
                .setDescription("BYKEI©");
    }
}
