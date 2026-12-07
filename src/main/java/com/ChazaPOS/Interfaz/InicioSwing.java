package com.ChazaPOS.Interfaz;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Login.LoginFrame;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/** Punto de entrada de la versión gráfica Swing. */
public final class InicioSwing {
    private InicioSwing() {}

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Se conserva el Look & Feel predeterminado de Swing.
            }
            Aplicacion app = Aplicacion.enMemoria(true);
            new LoginFrame(app).setVisible(true);
        });
    }
}
