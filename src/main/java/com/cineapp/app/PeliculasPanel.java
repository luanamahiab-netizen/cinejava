package com.cineapp.app;

import java.awt.BorderLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.cineapp.model.Pelicula;

/** RF-9: muestra todas las peliculas disponibles con numero, titulo, clasificacion y duracion. */
public class PeliculasPanel extends JPanel implements RefrescablePanel {

    private final AppContext appContext;
    private final DefaultTableModel modelo;

    public PeliculasPanel(AppContext appContext) {
        this.appContext = appContext;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Cartelera de Peliculas");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        add(titulo, BorderLayout.NORTH);

        modelo = new DefaultTableModel(new Object[]{"#", "Titulo", "Clasificacion/Genero", "Duracion (min)"}, 0) {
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
        int i = 1;
        for (Pelicula p : appContext.getPeliculaService().listar()) {
            modelo.addRow(new Object[]{i++, p.getTitulo(), p.getClasificacion(), p.getDuracionMinutos()});
        }
    }
}
