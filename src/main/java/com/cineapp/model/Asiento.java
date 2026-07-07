package com.cineapp.model;

import java.util.Objects;

/**
 * Posicion especifica dentro de una sala, identificada mediante fila y
 * columna. Internamente se almacena con indices desde 0 (RF-26), pero se
 * presenta al usuario y se persiste en formato fila/columna desde 1.
 */
public class Asiento {

    private final int fila;
    private final int columna;

    public Asiento(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    /** Representacion visible para el usuario, con fila y columna desde 1. */
    public String toDisplay() {
        return (fila + 1) + "-" + (columna + 1);
    }

    /** Crea un Asiento a partir de coordenadas visibles (desde 1). */
    public static Asiento desdeDisplay(String texto) {
        String[] partes = texto.trim().split("-");
        int f = Integer.parseInt(partes[0].trim()) - 1;
        int c = Integer.parseInt(partes[1].trim()) - 1;
        return new Asiento(f, c);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Asiento)) return false;
        Asiento asiento = (Asiento) o;
        return fila == asiento.fila && columna == asiento.columna;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fila, columna);
    }

    @Override
    public String toString() {
        return "Fila " + (fila + 1) + ", Columna " + (columna + 1);
    }
}
