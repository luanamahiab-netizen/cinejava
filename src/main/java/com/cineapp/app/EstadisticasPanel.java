package com.cineapp.app;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

import com.cineapp.service.Estadisticas;
import com.cineapp.util.OutputUtil;

/** RF-41 a RF-48: menu de estadisticas con ranking, ocupacion, recaudacion y posiciones mas ocupadas. */
public class EstadisticasPanel extends JPanel implements RefrescablePanel {

    private final AppContext appContext;
    private final DefaultTableModel modeloRanking;
    private final JLabel top3Label = new JLabel();
    private final JLabel ocupacionLabel = new JLabel();
    private final JLabel recaudacionLabel = new JLabel();
    private final JLabel filaLabel = new JLabel();
    private final JLabel columnaLabel = new JLabel();

    public EstadisticasPanel(AppContext appContext) {
        this.appContext = appContext;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Estadisticas y Reportes");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));

        JButton actualizarBtn = new JButton("Actualizar");
        actualizarBtn.addActionListener(e -> refrescar());

        JPanel norte = new JPanel(new BorderLayout());
        norte.add(titulo, BorderLayout.WEST);
        norte.add(actualizarBtn, BorderLayout.EAST);
        add(norte, BorderLayout.NORTH);

        modeloRanking = new DefaultTableModel(new Object[]{"Pelicula", "Asientos reservados"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablaRanking = new JTable(modeloRanking);
        JPanel rankingPanel = new JPanel(new BorderLayout());
        rankingPanel.setBorder(BorderFactory.createTitledBorder("Ranking de peliculas (por asientos reservados)"));
        rankingPanel.add(new JScrollPane(tablaRanking), BorderLayout.CENTER);
        add(rankingPanel, BorderLayout.CENTER);

        JPanel indicadores = new JPanel(new GridLayout(5, 1, 5, 10));
        indicadores.setBorder(BorderFactory.createTitledBorder("Indicadores generales"));
        indicadores.add(etiquetaConTitulo("Top 3 peliculas mas reservadas:", top3Label));
        indicadores.add(etiquetaConTitulo("Ocupacion total:", ocupacionLabel));
        indicadores.add(etiquetaConTitulo("Recaudacion estimada:", recaudacionLabel));
        indicadores.add(etiquetaConTitulo("Fila mas ocupada:", filaLabel));
        indicadores.add(etiquetaConTitulo("Columna mas ocupada:", columnaLabel));
        add(indicadores, BorderLayout.SOUTH);
    }

    private JPanel etiquetaConTitulo(String titulo, JLabel valor) {
        JPanel panel = new JPanel(new BorderLayout(8, 0));
        JLabel tituloLabel = new JLabel(titulo);
        tituloLabel.setFont(tituloLabel.getFont().deriveFont(Font.BOLD));
        panel.add(tituloLabel, BorderLayout.WEST);
        panel.add(valor, BorderLayout.CENTER);
        return panel;
    }

    @Override
    public void refrescar() {
        Estadisticas estadisticas = appContext.getEstadisticas();

        modeloRanking.setRowCount(0);
        for (Estadisticas.ItemRanking item : estadisticas.rankingPeliculas()) {
            modeloRanking.addRow(new Object[]{item.pelicula().getTitulo(), item.asientosReservados()});
        }

        StringBuilder top3Texto = new StringBuilder();
        var top3 = estadisticas.top3();
        if (top3.isEmpty()) {
            top3Texto.append("Sin datos de reservas todavia.");
        } else {
            for (int i = 0; i < top3.size(); i++) {
                if (i > 0) top3Texto.append("  |  ");
                top3Texto.append((i + 1)).append(". ").append(top3.get(i).pelicula().getTitulo())
                        .append(" (").append(top3.get(i).asientosReservados()).append(")");
            }
        }
        top3Label.setText(top3Texto.toString());

        ocupacionLabel.setText(OutputUtil.formatPorcentaje(estadisticas.ocupacionTotal()));
        recaudacionLabel.setText(OutputUtil.formatMoneda(estadisticas.recaudacionEstimada()));

        Integer fila = estadisticas.filaMasOcupada();
        filaLabel.setText(fila == null ? "Sin datos" : String.valueOf(fila));

        Integer columna = estadisticas.columnaMasOcupada();
        columnaLabel.setText(columna == null ? "Sin datos" : String.valueOf(columna));
    }
}
