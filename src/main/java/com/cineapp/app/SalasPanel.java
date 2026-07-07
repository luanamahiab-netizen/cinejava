package com.cineapp.app;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.cineapp.model.Sala;

/** RF-12: muestra las salas con nombre, filas, columnas y capacidad total. */
public class SalasPanel extends JPanel implements RefrescablePanel {

    private final AppContext appContext;
    private final DefaultTableModel modelo;

    public SalasPanel(AppContext appContext) {
        this.appContext = appContext;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Salas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[]{"Nombre", "Filas", "Columnas", "Capacidad"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        modelo.setRowCount(0);
        for (Sala s : appContext.getSalaService().listar()) {
            modelo.addRow(new Object[]{s.getNombre(), s.getFilas(), s.getColumnas(), s.getCapacidad()});
        }
    }
}
