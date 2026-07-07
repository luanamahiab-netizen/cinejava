package com.cineapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.cineapp.model.Sala;
import com.cineapp.util.CSVUtil;

/**
 * Administra las salas del cine: listado, alta y calculo de capacidad,
 * ademas de la persistencia en salas.csv (RF-12 a RF-15, RF-52, RF-60).
 */
public class SalaService {

    private final String rutaArchivo;
    private final List<Sala> salas = new ArrayList<>();

    public SalaService(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    /** RF-1, RF-63: carga las salas desde salas.csv. */
    public void cargar() {
        salas.clear();
        for (String[] fila : CSVUtil.leer(rutaArchivo)) {
            if (fila.length < 3) continue;
            salas.add(new Sala(fila[0], Integer.parseInt(fila[1]), Integer.parseInt(fila[2])));
        }
    }

    /** RF-60: guarda las salas en salas.csv con nombre, filas y columnas. */
    public void guardar() {
        List<String[]> filas = new ArrayList<>();
        for (Sala s : salas) {
            filas.add(new String[]{s.getNombre(), String.valueOf(s.getFilas()), String.valueOf(s.getColumnas())});
        }
        CSVUtil.escribir(rutaArchivo, filas);
    }

    /** RF-13, RF-52: agrega una nueva sala ingresando nombre, filas y columnas. */
    public Sala agregar(String nombre, int filas, int columnas) {
        Sala sala = new Sala(nombre, filas, columnas);
        salas.add(sala);
        return sala;
    }

    public Optional<Sala> buscarPorNombre(String nombre) {
        return salas.stream().filter(s -> s.getNombre().equalsIgnoreCase(nombre)).findFirst();
    }

    /** RF-12: lista las salas con nombre, filas, columnas y capacidad total. */
    public List<Sala> listar() {
        return List.copyOf(salas);
    }
}
