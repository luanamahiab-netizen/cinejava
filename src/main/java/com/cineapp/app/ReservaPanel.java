package com.cineapp.app;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

import com.cineapp.model.Asiento;
import com.cineapp.model.Cliente;
import com.cineapp.model.Funcion;
import com.cineapp.model.Pelicula;
import com.cineapp.model.Reserva;
import com.cineapp.util.InputUtil;
import com.cineapp.util.OutputUtil;

/**
 * Flujo completo de reserva (RF-20 a RF-39): seleccionar pelicula y funcion,
 * visualizar la matriz de asientos, identificar o registrar al cliente y
 * confirmar la reserva con calculo de total.
 */
public class ReservaPanel extends JPanel implements RefrescablePanel {

    private final AppContext appContext;

    private final JComboBox<Pelicula> comboPeliculas = new JComboBox<>();
    private final JComboBox<Funcion> comboFunciones = new JComboBox<>();
    private final JLabel precioLabel = new JLabel("-");
    private final SeatMatrixPanel seatMatrixPanel = new SeatMatrixPanel(null);

    private final JTextField dniField = new JTextField(10);
    private final JTextField nombreField = new JTextField(18);
    private final JLabel clienteEstadoLabel = new JLabel(" ");
    private Cliente clienteEncontrado;

    private final JLabel totalLabel = new JLabel("Gs. 0");

    public ReservaPanel(AppContext appContext) {
        this.appContext = appContext;
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel titulo = new JLabel("Hacer Reserva");
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 18f));
        add(titulo, BorderLayout.NORTH);

        JPanel formulario = construirFormulario();
        add(formulario, BorderLayout.WEST);

        JPanel matrizContenedor = new JPanel(new BorderLayout());
        matrizContenedor.setBorder(BorderFactory.createTitledBorder("Seleccion de asientos (verde = libre, rojo = ocupado, azul = seleccionado)"));
        matrizContenedor.add(new JScrollPane(seatMatrixPanel), BorderLayout.CENTER);
        add(matrizContenedor, BorderLayout.CENTER);

        comboPeliculas.addActionListener(e -> onPeliculaSeleccionada());
        comboFunciones.addActionListener(e -> onFuncionSeleccionada());
        seatMatrixPanel.setOnSeleccionCambiada(this::actualizarTotalEstimado);
    }

    private JPanel construirFormulario() {
        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(4, 4, 4, 4);
        gc.anchor = GridBagConstraints.WEST;
        gc.gridx = 0;
        gc.gridy = 0;
        panel.add(new JLabel("Pelicula:"), gc);
        gc.gridy++;
        panel.add(comboPeliculas, gc);

        gc.gridy++;
        panel.add(new JLabel("Funcion:"), gc);
        gc.gridy++;
        panel.add(comboFunciones, gc);

        gc.gridy++;
        panel.add(new JLabel("Precio base:"), gc);
        gc.gridy++;
        panel.add(precioLabel, gc);

        gc.gridy++;
        panel.add(new JLabel("DNI/CI del cliente (7 digitos):"), gc);
        gc.gridy++;
        JPanel dniPanel = new JPanel(new BorderLayout(5, 0));
        dniPanel.add(dniField, BorderLayout.CENTER);
        JButton buscarBtn = new JButton("Buscar cliente");
        buscarBtn.addActionListener(e -> buscarCliente());
        dniPanel.add(buscarBtn, BorderLayout.EAST);
        panel.add(dniPanel, gc);

        gc.gridy++;
        panel.add(clienteEstadoLabel, gc);

        gc.gridy++;
        panel.add(new JLabel("Nombre completo (si es cliente nuevo):"), gc);
        gc.gridy++;
        panel.add(nombreField, gc);

        gc.gridy++;
        panel.add(new JLabel("Total a pagar:"), gc);
        gc.gridy++;
        totalLabel.setFont(totalLabel.getFont().deriveFont(Font.BOLD, 16f));
        panel.add(totalLabel, gc);

        gc.gridy++;
        JButton confirmarBtn = new JButton("Confirmar Reserva");
        confirmarBtn.addActionListener(e -> confirmarReserva());
        panel.add(confirmarBtn, gc);

        return panel;
    }

    @Override
    public void refrescar() {
        Pelicula peliculaPrevia = (Pelicula) comboPeliculas.getSelectedItem();
        DefaultComboBoxModel<Pelicula> modeloPeliculas = new DefaultComboBoxModel<>();
        for (Pelicula p : appContext.getPeliculaService().listar()) {
            modeloPeliculas.addElement(p);
        }
        comboPeliculas.setModel(modeloPeliculas);
        if (peliculaPrevia != null && appContext.getPeliculaService().buscarPorId(peliculaPrevia.getId()).isPresent()) {
            comboPeliculas.setSelectedItem(peliculaPrevia);
        } else if (modeloPeliculas.getSize() > 0) {
            comboPeliculas.setSelectedIndex(0);
        }
        onPeliculaSeleccionada();
    }

    private void onPeliculaSeleccionada() {
        Pelicula pelicula = (Pelicula) comboPeliculas.getSelectedItem();
        DefaultComboBoxModel<Funcion> modeloFunciones = new DefaultComboBoxModel<>();
        if (pelicula != null) {
            for (Funcion f : appContext.getFuncionService().listarPorPelicula(pelicula)) {
                modeloFunciones.addElement(f);
            }
        }
        comboFunciones.setModel(modeloFunciones);
        if (modeloFunciones.getSize() > 0) {
            comboFunciones.setSelectedIndex(0);
        }
        onFuncionSeleccionada();
    }

    private void onFuncionSeleccionada() {
        Funcion funcion = (Funcion) comboFunciones.getSelectedItem();
        seatMatrixPanel.mostrarFuncion(funcion);
        precioLabel.setText(funcion == null ? "-" : OutputUtil.formatMoneda(funcion.getPrecioBase()));
        actualizarTotalEstimado();
    }

    private void actualizarTotalEstimado() {
        Funcion funcion = (Funcion) comboFunciones.getSelectedItem();
        int cantidad = seatMatrixPanel.getSeleccionados().size();
        double total = funcion == null ? 0 : funcion.getPrecioBase() * cantidad;
        totalLabel.setText(OutputUtil.formatMoneda(total));
    }

    private void buscarCliente() {
        String dni = dniField.getText().trim();
        if (!InputUtil.esDniValido(dni)) {
            JOptionPane.showMessageDialog(this, "El DNI/CI debe ser una cadena numerica de 7 digitos.",
                    "DNI invalido", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Optional<Cliente> encontrado = appContext.getClienteService().buscarPorDni(dni);
        if (encontrado.isPresent()) {
            clienteEncontrado = encontrado.get();
            clienteEstadoLabel.setText("Cliente encontrado: " + clienteEncontrado.getNombre());
            nombreField.setText(clienteEncontrado.getNombre());
            nombreField.setEnabled(false);
        } else {
            clienteEncontrado = null;
            clienteEstadoLabel.setText("Cliente no encontrado. Ingrese el nombre para registrarlo.");
            nombreField.setText("");
            nombreField.setEnabled(true);
        }
    }

    private void confirmarReserva() {
        Funcion funcion = (Funcion) comboFunciones.getSelectedItem();
        if (funcion == null) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar una pelicula y una funcion.",
                    "Datos incompletos", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String dni = dniField.getText().trim();
        if (!InputUtil.esDniValido(dni)) {
            JOptionPane.showMessageDialog(this, "El DNI/CI debe ser una cadena numerica de 7 digitos.",
                    "DNI invalido", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Cliente cliente = appContext.getClienteService().buscarPorDni(dni).orElse(null);
        if (cliente == null) {
            String nombre = nombreField.getText().trim();
            if (!InputUtil.esTextoValido(nombre)) {
                JOptionPane.showMessageDialog(this, "Ingrese el nombre completo para registrar al cliente nuevo.",
                        "Datos incompletos", JOptionPane.WARNING_MESSAGE);
                return;
            }
            cliente = appContext.getClienteService().registrar(dni, nombre);
        }

        List<Asiento> seleccionados = seatMatrixPanel.getSeleccionados();
        if (seleccionados.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Debe seleccionar al menos un asiento.",
                    "Sin asientos seleccionados", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Reserva reserva = appContext.getReservaService().reservar(cliente, funcion, seleccionados);
            JOptionPane.showMessageDialog(this,
                    "Reserva confirmada.\nCodigo: " + reserva.getCodigo()
                            + "\nAsientos: " + OutputUtil.formatAsientos(reserva.getAsientos())
                            + "\nTotal: " + OutputUtil.formatMoneda(reserva.getTotal()),
                    "Reserva realizada", JOptionPane.INFORMATION_MESSAGE);
            limpiarFormulario();
            onFuncionSeleccionada();
        } catch (IllegalStateException | IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo confirmar la reserva",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void limpiarFormulario() {
        dniField.setText("");
        nombreField.setText("");
        nombreField.setEnabled(true);
        clienteEstadoLabel.setText(" ");
        clienteEncontrado = null;
    }
}
