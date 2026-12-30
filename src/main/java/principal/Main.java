package principal;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 *
 * @author alexcampos
 */
public class Main {

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si no se puede aplicar el aspecto del sistema, se mantiene el defecto de Swing
        }

        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
