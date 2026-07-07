package com.cineapp.app;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Ventana principal de CineApp (RF-2): ofrece navegacion entre los modulos
 * de reserva, cartelera, funciones, salas, estadisticas y administracion.
 */
public class MainFrame extends JFrame {

    private static final String RESERVA = "reserva";
    private static final String PELICULAS = "peliculas";
    private static final String FUNCIONES = "funciones";
    private static final String SALAS = "salas";
    private static final String ESTADISTICAS = "estadisticas";
    private static final String ADMIN = "admin";

    private final AppContext appContext;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel panelCentral = new JPanel(cardLayout);

    private ReservaPanel reservaPanel;
    private PeliculasPanel peliculasPanel;
    private FuncionesPanel funcionesPanel;
    private SalasPanel salasPanel;
    private EstadisticasPanel estadisticasPanel;
    private AdministracionPanel administracionPanel;

    public MainFrame(AppContext appContext) {
        super("CineApp - Sistema de Reservas de Cine");
        this.appContext = appContext;

        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(1100, 700);
        setMinimumSize(new Dimension(900, 600));
        setLocationRelativeTo(null);

        add(construirMenuLateral(), BorderLayout.WEST);
        add(panelCentral, BorderLayout.CENTER);

        construirPaneles();

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                salir();
            }
        });

        mostrarPanel(RESERVA);
    }

    private JPanel construirMenuLateral() {
        JPanel menu = new JPanel(new GridLayout(7, 1, 8, 8));
        menu.setBorder(BorderFactory.createEmptyBorder(15, 10, 15, 10));

        menu.add(botonMenu("Hacer Reserva", () -> mostrarPanel(RESERVA)));
        menu.add(botonMenu("Listar Peliculas", () -> mostrarPanel(PELICULAS)));
        menu.add(botonMenu("Listar Funciones", () -> mostrarPanel(FUNCIONES)));
        menu.add(botonMenu("Listar Salas", () -> mostrarPanel(SALAS)));
        menu.add(botonMenu("Estadisticas", () -> mostrarPanel(ESTADISTICAS)));
        menu.add(botonMenu("Menu Avanzado", () -> mostrarPanel(ADMIN)));
        menu.add(botonMenu("Guardar y Salir", this::salir));

        return menu;
    }

    private JButton botonMenu(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.addActionListener(e -> accion.run());
        return boton;
    }

    private void construirPaneles() {
        reservaPanel = new ReservaPanel(appContext);
        peliculasPanel = new PeliculasPanel(appContext);
        funcionesPanel = new FuncionesPanel(appContext);
        salasPanel = new SalasPanel(appContext);
        estadisticasPanel = new EstadisticasPanel(appContext);
        administracionPanel = new AdministracionPanel(appContext, () -> mostrarPanel(RESERVA));

        panelCentral.add(reservaPanel, RESERVA);
        panelCentral.add(peliculasPanel, PELICULAS);
        panelCentral.add(funcionesPanel, FUNCIONES);
        panelCentral.add(salasPanel, SALAS);
        panelCentral.add(estadisticasPanel, ESTADISTICAS);
        panelCentral.add(administracionPanel, ADMIN);
    }

    private void mostrarPanel(String nombre) {
        cardLayout.show(panelCentral, nombre);
        RefrescablePanel panel = switch (nombre) {
            case RESERVA -> reservaPanel;
            case PELICULAS -> peliculasPanel;
            case FUNCIONES -> funcionesPanel;
            case SALAS -> salasPanel;
            case ESTADISTICAS -> estadisticasPanel;
            case ADMIN -> administracionPanel;
            default -> null;
        };
        if (panel != null) {
            panel.refrescar();
        }
    }

    /** RF-64: guarda los datos antes de cerrar la aplicacion. */
    private void salir() {
        int opcion = JOptionPane.showConfirmDialog(this,
                "Se guardaran los datos antes de salir. Desea continuar?",
                "Guardar y salir", JOptionPane.YES_NO_OPTION);
        if (opcion == JOptionPane.YES_OPTION) {
            appContext.guardarTodo();
            dispose();
            System.exit(0);
        }
    }
}
