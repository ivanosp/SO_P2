import vista.VentanaPrincipal;

import javax.swing.*;

/**
 * Punto de entrada de la aplicacion.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}
