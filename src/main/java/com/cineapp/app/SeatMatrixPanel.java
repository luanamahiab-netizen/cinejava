package com.cineapp.app;

import java.awt.Color;
import java.awt.GridLayout;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import javax.swing.JPanel;
import javax.swing.JToggleButton;

import com.cineapp.model.Asiento;
import com.cineapp.model.Funcion;

/**
 * Componente grafico que representa la matriz de asientos de una funcion
 * (RF-25, RF-26, RF-70). Los asientos ocupados se muestran deshabilitados
 * en rojo (RF-28); los libres se pueden alternar para seleccionarlos y se
 * muestran en verde, o en azul cuando estan seleccionados (RF-27, RF-29).
 */
public class SeatMatrixPanel extends JPanel {

    private static final Color LIBRE = new Color(76, 175, 80);
    private static final Color OCUPADO = new Color(198, 40, 40);
    private static final Color SELECCIONADO = new Color(33, 150, 243);

    private final Set<Asiento> seleccionados = new LinkedHashSet<>();
    private Runnable onSeleccionCambiada = () -> { };

    public SeatMatrixPanel(Funcion funcion) {
        mostrarFuncion(funcion);
    }

    /** Registra una accion a ejecutar cada vez que cambia el conjunto de asientos seleccionados. */
    public void setOnSeleccionCambiada(Runnable listener) {
        this.onSeleccionCambiada = listener;
    }

    /** Reconstruye la grilla de botones a partir del estado actual de la funcion. */
    public void mostrarFuncion(Funcion funcion) {
        removeAll();
        seleccionados.clear();
        if (funcion == null) {
            revalidate();
            repaint();
            return;
        }
        boolean[][] asientos = funcion.getAsientos();
        int filas = asientos.length;
        int columnas = asientos[0].length;
        setLayout(new GridLayout(filas, columnas, 3, 3));

        for (int f = 0; f < filas; f++) {
            for (int c = 0; c < columnas; c++) {
                Asiento asiento = new Asiento(f, c);
                JToggleButton boton = new JToggleButton((f + 1) + "-" + (c + 1));
                boton.setFocusPainted(false);
                if (asientos[f][c]) {
                    boton.setEnabled(false);
                    boton.setBackground(OCUPADO);
                    boton.setOpaque(true);
                } else {
                    boton.setBackground(LIBRE);
                    boton.setOpaque(true);
                    boton.addActionListener(e -> {
                        if (boton.isSelected()) {
                            seleccionados.add(asiento);
                            boton.setBackground(SELECCIONADO);
                        } else {
                            seleccionados.remove(asiento);
                            boton.setBackground(LIBRE);
                        }
                        onSeleccionCambiada.run();
                    });
                }
                add(boton);
            }
        }
        revalidate();
        repaint();
    }

    /** RF-29: devuelve todos los asientos libres marcados por el usuario. */
    public List<Asiento> getSeleccionados() {
        return new ArrayList<>(seleccionados);
    }
}
