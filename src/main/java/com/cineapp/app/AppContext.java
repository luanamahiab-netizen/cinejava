package com.cineapp.app;

import com.cineapp.service.ClienteService;
import com.cineapp.service.Estadisticas;
import com.cineapp.service.FuncionService;
import com.cineapp.service.PeliculaService;
import com.cineapp.service.ReservaService;
import com.cineapp.service.SalaService;

/**
 * Agrupa los servicios de la aplicacion y coordina la carga y el guardado
 * conjunto de todos los archivos CSV (RF-1, RF-63, RF-64, RF-72).
 */
public class AppContext {

    private final ClienteService clienteService;
    private final PeliculaService peliculaService;
    private final SalaService salaService;
    private final FuncionService funcionService;
    private final ReservaService reservaService;
    private final Estadisticas estadisticas;

    public AppContext(String carpetaDatos) {
        this.clienteService = new ClienteService(carpetaDatos + "/clientes.csv");
        this.peliculaService = new PeliculaService(carpetaDatos + "/peliculas.csv");
        this.salaService = new SalaService(carpetaDatos + "/salas.csv");
        this.funcionService = new FuncionService(carpetaDatos + "/funciones.csv", peliculaService, salaService);
        this.reservaService = new ReservaService(carpetaDatos + "/reservas.csv", clienteService, funcionService);
        this.estadisticas = new Estadisticas(reservaService, funcionService);
    }

    /** RF-1, RF-63: carga los datos iniciales en el orden correcto para reconstruir relaciones. */
    public void cargarTodo() {
        clienteService.cargar();
        peliculaService.cargar();
        salaService.cargar();
        funcionService.cargar();
        reservaService.cargar();
    }

    /** RF-55, RF-64: guarda todos los datos en sus respectivos archivos CSV. */
    public void guardarTodo() {
        clienteService.guardar();
        peliculaService.guardar();
        salaService.guardar();
        funcionService.guardar();
        reservaService.guardar();
    }

    public ClienteService getClienteService() {
        return clienteService;
    }

    public PeliculaService getPeliculaService() {
        return peliculaService;
    }

    public SalaService getSalaService() {
        return salaService;
    }

    public FuncionService getFuncionService() {
        return funcionService;
    }

    public ReservaService getReservaService() {
        return reservaService;
    }

    public Estadisticas getEstadisticas() {
        return estadisticas;
    }
}
