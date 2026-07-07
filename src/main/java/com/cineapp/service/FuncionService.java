package com.cineapp.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

import com.cineapp.model.Funcion;
import com.cineapp.model.Pelicula;
import com.cineapp.model.Sala;
import com.cineapp.util.CSVUtil;

/**
 * Administra las funciones de cine: creacion vinculada a pelicula y sala,
 * listado ordenado por fecha y persistencia en funciones.csv
 * (RF-16 a RF-24, RF-51, RF-61, RF-72).
 */
public class FuncionService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm");

    private final String rutaArchivo;
    private final PeliculaService peliculaService;
    private final SalaService salaService;
    private final List<Funcion> funciones = new ArrayList<>();
    private int siguienteId = 1;

    public FuncionService(String rutaArchivo, PeliculaService peliculaService, SalaService salaService) {
        this.rutaArchivo = rutaArchivo;
        this.peliculaService = peliculaService;
        this.salaService = salaService;
    }

    /**
     * RF-1, RF-63, RF-72: carga las funciones desde funciones.csv,
     * reconstruyendo las relaciones con pelicula y sala. Las filas cuya
     * pelicula o sala ya no existan se omiten silenciosamente.
     */
    public void cargar() {
        funciones.clear();
        int maxId = 0;
        for (String[] fila : CSVUtil.leer(rutaArchivo)) {
            if (fila.length < 5) continue;
            String id = fila[0];
            LocalDateTime fechaHora = LocalDateTime.parse(fila[1], FORMATO);
            Optional<Pelicula> pelicula = peliculaService.buscarPorId(fila[2]);
            double precioBase = Double.parseDouble(fila[3]);
            Optional<Sala> sala = salaService.buscarPorNombre(fila[4]);
            if (pelicula.isEmpty() || sala.isEmpty()) continue;
            Funcion funcion = new Funcion(id, fechaHora, pelicula.get(), sala.get(), precioBase);
            funciones.add(funcion);
            maxId = Math.max(maxId, extraerNumero(id));
        }
        siguienteId = maxId + 1;
        ordenarPorFecha();
    }

    private int extraerNumero(String id) {
        try {
            return Integer.parseInt(id.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** RF-61: guarda las funciones en funciones.csv. */
    public void guardar() {
        List<String[]> filas = new ArrayList<>();
        for (Funcion f : funciones) {
            filas.add(new String[]{
                    f.getId(),
                    f.getFechaHora().format(FORMATO),
                    f.getPelicula().getId(),
                    String.valueOf(f.getPrecioBase()),
                    f.getSala().getNombre()
            });
        }
        CSVUtil.escribir(rutaArchivo, filas);
    }

    /** RF-16, RF-23, RF-24, RF-51: crea una funcion vinculada a pelicula y sala existentes. */
    public Funcion agregar(LocalDateTime fechaHora, Pelicula pelicula, Sala sala, double precioBase) {
        Funcion funcion = new Funcion("F" + siguienteId++, fechaHora, pelicula, sala, precioBase);
        funciones.add(funcion);
        ordenarPorFecha();
        return funcion;
    }

    /** RF-19: ordena las funciones por fecha antes de presentarlas. */
    public void ordenarPorFecha() {
        funciones.sort(Comparator.comparing(Funcion::getFechaHora));
    }

    /** RF-17: lista la totalidad de funciones disponibles, ordenadas por fecha. */
    public List<Funcion> listar() {
        return List.copyOf(funciones);
    }

    /** RF-18: lista unicamente las funciones asociadas a una pelicula. */
    public List<Funcion> listarPorPelicula(Pelicula pelicula) {
        return funciones.stream()
                .filter(f -> f.getPelicula().equals(pelicula))
                .sorted(Comparator.comparing(Funcion::getFechaHora))
                .toList();
    }

    public Optional<Funcion> buscarPorId(String id) {
        return funciones.stream().filter(f -> f.getId().equals(id)).findFirst();
    }
}
