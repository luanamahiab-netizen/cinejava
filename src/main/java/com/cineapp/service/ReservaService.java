package com.cineapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.cineapp.model.Asiento;
import com.cineapp.model.Cliente;
import com.cineapp.model.Funcion;
import com.cineapp.model.Reserva;
import com.cineapp.util.CSVUtil;

/**
 * Administra las reservas de asientos: validacion de disponibilidad,
 * calculo de total, generacion de codigo y persistencia en reservas.csv
 * (RF-25 a RF-40, RF-54, RF-62, RF-72).
 */
public class ReservaService {

    private final String rutaArchivo;
    private final ClienteService clienteService;
    private final FuncionService funcionService;
    private final List<Reserva> reservas = new ArrayList<>();
    private int siguienteCodigo = 1;

    public ReservaService(String rutaArchivo, ClienteService clienteService, FuncionService funcionService) {
        this.rutaArchivo = rutaArchivo;
        this.clienteService = clienteService;
        this.funcionService = funcionService;
    }

    /**
     * RF-1, RF-63, RF-72, RF-37: carga las reservas desde reservas.csv,
     * reconstruye las relaciones con cliente y funcion, y actualiza la
     * matriz de ocupacion de cada funcion correspondiente. Las filas cuyo
     * cliente o funcion ya no existan se omiten silenciosamente.
     */
    public void cargar() {
        reservas.clear();
        int maxCodigo = 0;
        for (String[] fila : CSVUtil.leer(rutaArchivo)) {
            if (fila.length < 5) continue;
            String codigo = fila[0];
            Optional<Cliente> cliente = clienteService.buscarPorDni(fila[1]);
            Optional<Funcion> funcion = funcionService.buscarPorId(fila[2]);
            if (cliente.isEmpty() || funcion.isEmpty()) continue;

            List<Asiento> asientos = new ArrayList<>();
            if (!fila[3].isBlank()) {
                for (String parte : fila[3].split(";")) {
                    Asiento asiento = Asiento.desdeDisplay(parte);
                    asientos.add(asiento);
                    funcion.get().ocuparAsiento(asiento);
                }
            }
            double total = Double.parseDouble(fila[4]);
            reservas.add(new Reserva(codigo, cliente.get(), funcion.get(), asientos, total));
            maxCodigo = Math.max(maxCodigo, extraerNumero(codigo));
        }
        siguienteCodigo = maxCodigo + 1;
    }

    private int extraerNumero(String codigo) {
        try {
            return Integer.parseInt(codigo.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** RF-62: guarda las reservas en reservas.csv con asientos separados por punto y coma. */
    public void guardar() {
        List<String[]> filas = new ArrayList<>();
        for (Reserva r : reservas) {
            StringBuilder asientosTexto = new StringBuilder();
            for (int i = 0; i < r.getAsientos().size(); i++) {
                if (i > 0) asientosTexto.append(';');
                asientosTexto.append(r.getAsientos().get(i).toDisplay());
            }
            filas.add(new String[]{
                    r.getCodigo(),
                    r.getCliente().getDni(),
                    r.getFuncion().getId(),
                    asientosTexto.toString(),
                    String.valueOf(r.getTotal())
            });
        }
        CSVUtil.escribir(rutaArchivo, filas);
    }

    /**
     * RF-27 a RF-39: crea una reserva validando que todos los asientos
     * esten libres antes de confirmar. Si alguno ya esta ocupado, no se
     * modifica la matriz y se lanza una excepcion con un mensaje claro
     * (RF-36).
     */
    public Reserva reservar(Cliente cliente, Funcion funcion, List<Asiento> asientos) {
        if (asientos.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar al menos un asiento.");
        }
        for (Asiento asiento : asientos) {
            if (!funcion.isAsientoLibre(asiento)) {
                throw new IllegalStateException("El asiento " + asiento.toDisplay() + " ya esta ocupado.");
            }
        }
        for (Asiento asiento : asientos) {
            funcion.ocuparAsiento(asiento);
        }
        double total = funcion.getPrecioBase() * asientos.size();
        Reserva reserva = new Reserva("R" + siguienteCodigo++, cliente, funcion, asientos, total);
        reservas.add(reserva);
        return reserva;
    }

    /** RF-40, RF-54: lista las reservas registradas. */
    public List<Reserva> listar() {
        return List.copyOf(reservas);
    }
}
