package com.cineapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.cineapp.model.Pelicula;
import com.cineapp.util.CSVUtil;

/**
 * Administra el listado de peliculas de la cartelera: consulta, alta y
 * persistencia en peliculas.csv (RF-9 a RF-11, RF-50, RF-59).
 */
public class PeliculaService {

    private final String rutaArchivo;
    private final List<Pelicula> peliculas = new ArrayList<>();
    private int siguienteId = 1;

    public PeliculaService(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    /** RF-1, RF-63: carga las peliculas desde peliculas.csv. */
    public void cargar() {
        peliculas.clear();
        int maxId = 0;
        for (String[] fila : CSVUtil.leer(rutaArchivo)) {
            if (fila.length < 4) continue;
            String id = fila[0];
            peliculas.add(new Pelicula(id, fila[1], Integer.parseInt(fila[2]), fila[3]));
            maxId = Math.max(maxId, extraerNumero(id));
        }
        siguienteId = maxId + 1;
    }

    private int extraerNumero(String id) {
        try {
            return Integer.parseInt(id.replaceAll("\\D", ""));
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** RF-59: guarda las peliculas en peliculas.csv con titulo, duracion y clasificacion. */
    public void guardar() {
        List<String[]> filas = new ArrayList<>();
        for (Pelicula p : peliculas) {
            filas.add(new String[]{p.getId(), p.getTitulo(), String.valueOf(p.getDuracionMinutos()), p.getClasificacion()});
        }
        CSVUtil.escribir(rutaArchivo, filas);
    }

    /** RF-10, RF-50: agrega una nueva pelicula con titulo, duracion y clasificacion. */
    public Pelicula agregar(String titulo, int duracionMinutos, String clasificacion) {
        Pelicula pelicula = new Pelicula("P" + siguienteId++, titulo, duracionMinutos, clasificacion);
        peliculas.add(pelicula);
        return pelicula;
    }

    /** RF-11: busca una pelicula por su titulo para vincularla a una funcion. */
    public Optional<Pelicula> buscarPorTitulo(String titulo) {
        return peliculas.stream().filter(p -> p.getTitulo().equalsIgnoreCase(titulo)).findFirst();
    }

    public Optional<Pelicula> buscarPorId(String id) {
        return peliculas.stream().filter(p -> p.getId().equals(id)).findFirst();
    }

    /** RF-9: lista todas las peliculas disponibles. */
    public List<Pelicula> listar() {
        return List.copyOf(peliculas);
    }
}
