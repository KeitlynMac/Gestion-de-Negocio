import java.awt.Font;

import javax.swing.UIManager;

import com.formdev.flatlaf.FlatLaf;
import com.formdev.flatlaf.fonts.roboto.FlatRobotoFont;
import com.formdev.flatlaf.themes.FlatMacDarkLaf;

import gui.frLogin;

/**
 *
 * @author nyltiek
 */
public class GestorNegocio {

    public static void main(String[] args) {

        try {

            FlatRobotoFont.install();
            FlatLaf.registerCustomDefaultsSource("flatlaf");
            FlatLaf.registerCustomDefaultsSource("flatlaf.themes");
            // ajustarEscalaSegunResolucion();
            UIManager.put("defaultFont", new Font("Roboto", Font.PLAIN, 18));
            FlatMacDarkLaf.setup();
        } catch (Exception ex) {
            java.util.logging.Logger.getLogger(GestorNegocio.class.getName())
                    .log(java.util.logging.Level.SEVERE, null, ex);
        }

        frLogin login = new frLogin();
        login.setVisible(true);

    }

    /**
     * private static void ajustarEscalaSegunResolucion() { Dimension screenSize =
     * getDefaultToolkit().getScreenSize(); int screenWidth = screenSize.width;
     * 
     * int fontSize;
     * 
     * if (screenWidth >= 1920) { fontSize = 16; // o más, según prefieras } else if (screenWidth >=
     * 1366) { fontSize = 16; } else { fontSize = 14; }
     * 
     * UIManager.put("defaultFont", new Font("Roboto", Font.PLAIN, fontSize)); }
     **/

}
