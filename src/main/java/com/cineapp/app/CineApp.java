package com.cineapp.app;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

/**
 * Punto de entrada de CineApp. Carga los datos iniciales desde CSV
 * (RF-1) y lanza la interfaz grafica Swing (MainFrame).
 */
public final class CineApp {

    private CineApp() {
    }

    public static void main(String[] args) {
        String carpetaDatos = args.length > 0 ? args[0] : "data";

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
            // Si el look and feel del sistema no esta disponible, se usa el predeterminado.
        }

        AppContext appContext = new AppContext(carpetaDatos);
        appContext.cargarTodo();

        SwingUtilities.invokeLater(() -> {
            MainFrame frame = new MainFrame(appContext);
            frame.setVisible(true);
        });
    }
}
