package com.cineapp.model;

import java.time.LocalDateTime;

/**
 * Proyeccion de una pelicula en una sala determinada, con fecha, hora y
 * precio base (RF-16 a RF-24). Mantiene una matriz booleana de asientos
 * donde {@code true} equivale a ocupado y {@code false} a libre (RF-25).
 */
public class Funcion {

    private String id;
    private LocalDateTime fechaHora;
    private Pelicula pelicula;
    private Sala sala;
    private double precioBase;
    private boolean[][] asientos;

    public Funcion(String id, LocalDateTime fechaHora, Pelicula pelicula, Sala sala, double precioBase) {
        this.id = id;
        this.fechaHora = fechaHora;
        this.pelicula = pelicula;
        this.sala = sala;
        this.precioBase = precioBase;
        this.asientos = new boolean[sala.getFilas()][sala.getColumnas()];
    }

    public String getId() {
        return id;
    }

    public LocalDateTime getFechaHora() {
        return fechaHora;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }

    public Sala getSala() {
        return sala;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public boolean[][] getAsientos() {
        return asientos;
    }

    /** RF-15: valida que la fila y columna existan dentro de la sala. */
    public boolean esPosicionValida(int fila, int columna) {
        return fila >= 0 && fila < asientos.length && columna >= 0 && columna < asientos[0].length;
    }

    /** RF-27, RF-28: un asiento solo puede reservarse si esta libre. */
    public boolean isAsientoLibre(Asiento asiento) {
        return esPosicionValida(asiento.getFila(), asiento.getColumna())
                && !asientos[asiento.getFila()][asiento.getColumna()];
    }

    /** RF-30: marca un asiento como ocupado tras confirmar la reserva. */
    public void ocuparAsiento(Asiento asiento) {
        asientos[asiento.getFila()][asiento.getColumna()] = true;
    }

    public int getCapacidadTotal() {
        return sala.getCapacidad();
    }

    public int contarOcupados() {
        int total = 0;
        for (boolean[] fila : asientos) {
            for (boolean ocupado : fila) {
                if (ocupado) total++;
            }
        }
        return total;
    }

    @Override
    public String toString() {
        return id + " - " + pelicula.getTitulo() + " - " + sala.getNombre() + " - " + fechaHora;
    }
}
