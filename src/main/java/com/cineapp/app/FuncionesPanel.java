package com.cineapp.app;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.cineapp.model.Funcion;
import com.cineapp.model.Pelicula;
import com.cineapp.util.OutputUtil;

/** RF-17, RF-18, RF-19: lista las funciones ordenadas por fecha, con filtro opcional por pelicula. */
public class FuncionesPanel extends JPanel implements RefrescablePanel {

    private static final String TODAS = "Todas las peliculas";

    private final AppContext appContext;
    private final DefaultTableModel modelo;
    private final JComboBox<String> comboPeliculas;

    public FuncionesPanel(AppContext appContext) {
        this.appContext = appContext;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Funciones");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        add(titulo, BorderLayout.NORTH);

        JPanel filtroPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        filtroPanel.add(new JLabel("Filtrar por pelicula:"));
        comboPeliculas = new JComboBox<>();
        comboPeliculas.addActionListener(e -> actualizarTabla());
        filtroPanel.add(comboPeliculas);

        modelo = new DefaultTableModel(new Object[]{"ID", "Fecha/Hora", "Pelicula", "Sala", "Precio Base"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);

        JPanel centro = new JPanel(new BorderLayout());
        centro.add(filtroPanel, BorderLayout.NORTH);
        centro.add(new JScrollPane(tabla), BorderLayout.CENTER);
        add(centro, BorderLayout.CENTER);
    }

    @Override
    public void refrescar() {
        String seleccionPrevia = (String) comboPeliculas.getSelectedItem();
        DefaultComboBoxModel<String> modeloCombo = new DefaultComboBoxModel<>();
        modeloCombo.addElement(TODAS);
        for (Pelicula p : appContext.getPeliculaService().listar()) {
            modeloCombo.addElement(p.getTitulo());
        }
        comboPeliculas.setModel(modeloCombo);
        if (seleccionPrevia != null && indexOf(modeloCombo, seleccionPrevia) >= 0) {
            comboPeliculas.setSelectedItem(seleccionPrevia);
        } else {
            comboPeliculas.setSelectedIndex(0);
        }
        actualizarTabla();
    }

    private int indexOf(DefaultComboBoxModel<String> modeloCombo, String valor) {
        for (int i = 0; i < modeloCombo.getSize(); i++) {
            if (modeloCombo.getElementAt(i).equals(valor)) return i;
        }
        return -1;
    }

    private void actualizarTabla() {
        modelo.setRowCount(0);
        String seleccion = (String) comboPeliculas.getSelectedItem();
        List<Funcion> funciones;
        if (seleccion == null || seleccion.equals(TODAS)) {
            funciones = appContext.getFuncionService().listar();
        } else {
            Pelicula pelicula = appContext.getPeliculaService().buscarPorTitulo(seleccion).orElse(null);
            funciones = pelicula == null ? List.of() : appContext.getFuncionService().listarPorPelicula(pelicula);
        }
        for (Funcion f : funciones) {
            modelo.addRow(new Object[]{
                    f.getId(),
                    OutputUtil.formatFechaHora(f.getFechaHora()),
                    f.getPelicula().getTitulo(),
                    f.getSala().getNombre(),
                    OutputUtil.formatMoneda(f.getPrecioBase())
            });
        }
    }
}
