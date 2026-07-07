package com.cineapp.app;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SpinnerDateModel;
import javax.swing.table.DefaultTableModel;

import com.cineapp.model.Cliente;
import com.cineapp.model.Funcion;
import com.cineapp.model.Pelicula;
import com.cineapp.model.Reserva;
import com.cineapp.model.Sala;
import com.cineapp.util.InputUtil;
import com.cineapp.util.OutputUtil;

/**
 * Menu avanzado (RF-49 a RF-56): alta de peliculas, salas y funciones,
 * listado de clientes y reservas, y guardado manual de los datos.
 */
public class AdministracionPanel extends JPanel implements RefrescablePanel {

    private final AppContext appContext;
    private final Runnable onVolver;

    private final DefaultTableModel modeloClientes;
    private final DefaultTableModel modeloReservas;
    private final JComboBox<Pelicula> comboPeliculaFuncion = new JComboBox<>();
    private final JComboBox<Sala> comboSalaFuncion = new JComboBox<>();

    public AdministracionPanel(AppContext appContext, Runnable onVolver) {
        this.appContext = appContext;
        this.onVolver = onVolver;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Menu Avanzado (Administracion)");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        add(titulo, BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Agregar Pelicula", construirTabPelicula());
        tabs.addTab("Agregar Sala", construirTabSala());
        tabs.addTab("Agregar Funcion", construirTabFuncion());

        modeloClientes = new DefaultTableModel(new Object[]{"DNI/CI", "Nombre"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablaClientes = new JTable(modeloClientes);
        tabs.addTab("Clientes", new JScrollPane(tablaClientes));

        modeloReservas = new DefaultTableModel(new Object[]{"Codigo", "Cliente", "Funcion", "Asientos", "Total"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable tablaReservas = new JTable(modeloReservas);
        tabs.addTab("Reservas", new JScrollPane(tablaReservas));

        add(tabs, BorderLayout.CENTER);

        JPanel sur = new JPanel();
        JButton guardarBtn = new JButton("Guardar Datos");
        guardarBtn.addActionListener(e -> guardarDatos());
        JButton volverBtn = new JButton("Volver al Menu Principal");
        volverBtn.addActionListener(e -> onVolver.run());
        sur.add(guardarBtn);
        sur.add(volverBtn);
        add(sur, BorderLayout.SOUTH);
    }

    private JPanel construirTabPelicula() {
        JTextField tituloField = new JTextField(20);
        JTextField duracionField = new JTextField(6);
        JTextField clasificacionField = new JTextField(10);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = nuevaRestriccion();
        agregarFila(panel, gc, "Titulo:", tituloField);
        agregarFila(panel, gc, "Duracion (minutos):", duracionField);
        agregarFila(panel, gc, "Clasificacion/Genero:", clasificacionField);

        JButton agregarBtn = new JButton("Agregar Pelicula");
        agregarBtn.addActionListener(e -> {
            String titulo = tituloField.getText().trim();
            String duracionTexto = duracionField.getText().trim();
            String clasificacion = clasificacionField.getText().trim();

            if (!InputUtil.esTextoValido(titulo) || !InputUtil.esTextoValido(clasificacion)) {
                mostrarError("Complete el titulo y la clasificacion/genero.");
                return;
            }
            if (!InputUtil.esEntero(duracionTexto)) {
                mostrarError("La duracion debe ser un numero entero de minutos.");
                return;
            }
            appContext.getPeliculaService().agregar(titulo, InputUtil.parseEntero(duracionTexto), clasificacion);
            mostrarExito("Pelicula agregada correctamente.");
            tituloField.setText("");
            duracionField.setText("");
            clasificacionField.setText("");
            actualizarCombosFuncion();
        });
        gc.gridx = 0;
        gc.gridy++;
        gc.gridwidth = 2;
        panel.add(agregarBtn, gc);
        return panel;
    }

    private JPanel construirTabSala() {
        JTextField nombreField = new JTextField(15);
        JTextField filasField = new JTextField(6);
        JTextField columnasField = new JTextField(6);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = nuevaRestriccion();
        agregarFila(panel, gc, "Nombre:", nombreField);
        agregarFila(panel, gc, "Filas:", filasField);
        agregarFila(panel, gc, "Columnas:", columnasField);

        JButton agregarBtn = new JButton("Agregar Sala");
        agregarBtn.addActionListener(e -> {
            String nombre = nombreField.getText().trim();
            String filasTexto = filasField.getText().trim();
            String columnasTexto = columnasField.getText().trim();

            if (!InputUtil.esTextoValido(nombre)) {
                mostrarError("Ingrese el nombre de la sala.");
                return;
            }
            if (!InputUtil.esEntero(filasTexto) || !InputUtil.esEntero(columnasTexto)) {
                mostrarError("Filas y columnas deben ser numeros enteros.");
                return;
            }
            appContext.getSalaService().agregar(nombre, InputUtil.parseEntero(filasTexto), InputUtil.parseEntero(columnasTexto));
            mostrarExito("Sala agregada correctamente.");
            nombreField.setText("");
            filasField.setText("");
            columnasField.setText("");
            actualizarCombosFuncion();
        });
        gc.gridx = 0;
        gc.gridy++;
        gc.gridwidth = 2;
        panel.add(agregarBtn, gc);
        return panel;
    }

    private JPanel construirTabFuncion() {
        JSpinner fechaHoraSpinner = new JSpinner(new SpinnerDateModel());
        fechaHoraSpinner.setEditor(new JSpinner.DateEditor(fechaHoraSpinner, "dd/MM/yyyy HH:mm"));
        fechaHoraSpinner.setValue(fechaHoraSugeridaPorDefecto());
        JTextField precioField = new JTextField(10);

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = nuevaRestriccion();
        agregarFila(panel, gc, "Pelicula:", comboPeliculaFuncion);
        agregarFila(panel, gc, "Sala:", comboSalaFuncion);
        agregarFila(panel, gc, "Fecha/Hora:", fechaHoraSpinner);
        agregarFila(panel, gc, "Precio base:", precioField);

        JButton agregarBtn = new JButton("Agregar Funcion");
        agregarBtn.addActionListener(e -> {
            Pelicula pelicula = (Pelicula) comboPeliculaFuncion.getSelectedItem();
            Sala sala = (Sala) comboSalaFuncion.getSelectedItem();
            if (pelicula == null || sala == null) {
                mostrarError("Debe existir al menos una pelicula y una sala registradas.");
                return;
            }
            String precioTexto = precioField.getText().trim();
            if (!InputUtil.esDecimal(precioTexto)) {
                mostrarError("El precio base debe ser un numero valido.");
                return;
            }
            Date fechaSeleccionada = (Date) fechaHoraSpinner.getValue();
            LocalDateTime fechaHora = LocalDateTime.ofInstant(fechaSeleccionada.toInstant(), ZoneId.systemDefault());
            appContext.getFuncionService().agregar(fechaHora, pelicula, sala, InputUtil.parseDecimal(precioTexto));
            mostrarExito("Funcion agregada correctamente.");
            fechaHoraSpinner.setValue(fechaHoraSugeridaPorDefecto());
            precioField.setText("");
        });
        gc.gridx = 0;
        gc.gridy++;
        gc.gridwidth = 2;
        panel.add(agregarBtn, gc);

        JButton generarBtn = new JButton("Generar Funciones Automaticamente");
        generarBtn.setToolTipText("Crea automaticamente una funcion para cada pelicula que todavia no tenga ninguna");
        generarBtn.addActionListener(e -> generarFuncionesAutomaticamente());
        gc.gridy++;
        panel.add(generarBtn, gc);

        return panel;
    }

    private Date fechaHoraSugeridaPorDefecto() {
        Calendar calendar = Calendar.getInstance();
        calendar.add(Calendar.DAY_OF_MONTH, 1);
        calendar.set(Calendar.HOUR_OF_DAY, 14);
        calendar.set(Calendar.MINUTE, 0);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);
        return calendar.getTime();
    }

    /** Genera automaticamente funciones para las peliculas que aun no tengan ninguna. */
    private void generarFuncionesAutomaticamente() {
        if (appContext.getSalaService().listar().isEmpty()) {
            mostrarError("Debe existir al menos una sala registrada para generar funciones.");
            return;
        }
        List<Funcion> generadas = appContext.getFuncionService().generarAutomaticamente();
        if (generadas.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "No hay peliculas pendientes: todas ya tienen al menos una funcion.",
                    "Nada que generar", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        mostrarExito(generadas.size() + " funcion(es) generada(s) automaticamente.");
    }

    private GridBagConstraints nuevaRestriccion() {
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(5, 5, 5, 5);
        gc.anchor = GridBagConstraints.WEST;
        gc.gridx = 0;
        gc.gridy = 0;
        return gc;
    }

    private void agregarFila(JPanel panel, GridBagConstraints gc, String etiqueta, java.awt.Component campo) {
        gc.gridx = 0;
        gc.gridwidth = 1;
        panel.add(new JLabel(etiqueta), gc);
        gc.gridx = 1;
        panel.add(campo, gc);
        gc.gridy++;
    }

    private void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Datos invalidos", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarExito(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Operacion exitosa", JOptionPane.INFORMATION_MESSAGE);
    }

    private void guardarDatos() {
        appContext.guardarTodo();
        mostrarExito("Datos guardados en los archivos CSV.");
    }

    private void actualizarCombosFuncion() {
        comboPeliculaFuncion.removeAllItems();
        for (Pelicula p : appContext.getPeliculaService().listar()) {
            comboPeliculaFuncion.addItem(p);
        }
        comboSalaFuncion.removeAllItems();
        for (Sala s : appContext.getSalaService().listar()) {
            comboSalaFuncion.addItem(s);
        }
    }

    @Override
    public void refrescar() {
        actualizarCombosFuncion();

        modeloClientes.setRowCount(0);
        for (Cliente c : appContext.getClienteService().listar()) {
            modeloClientes.addRow(new Object[]{c.getDni(), c.getNombre()});
        }

        modeloReservas.setRowCount(0);
        for (Reserva r : appContext.getReservaService().listar()) {
            modeloReservas.addRow(new Object[]{
                    r.getCodigo(),
                    r.getCliente().getNombre(),
                    r.getFuncion().getId(),
                    OutputUtil.formatAsientos(r.getAsientos()),
                    OutputUtil.formatMoneda(r.getTotal())
            });
        }
    }
}
