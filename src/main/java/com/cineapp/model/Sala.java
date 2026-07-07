package com.cineapp.model;

import java.util.Objects;

/**
 * Espacio fisico de proyeccion definido por nombre, cantidad de filas y
 * columnas (RF-12 a RF-15). La capacidad total se calcula multiplicando
 * filas por columnas, sin modelar pasillos ni sectores especiales.
 */
public class Sala {

    private String nombre;
    private int filas;
    private int columnas;

    public Sala(String nombre, int filas, int columnas) {
        this.nombre = nombre;
        this.filas = filas;
        this.columnas = columnas;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public int getFilas() {
        return filas;
    }

    public void setFilas(int filas) {
        this.filas = filas;
    }

    public int getColumnas() {
        return columnas;
    }

    public void setColumnas(int columnas) {
        this.columnas = columnas;
    }

    public int getCapacidad() {
        return filas * columnas;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sala)) return false;
        Sala sala = (Sala) o;
        return Objects.equals(nombre, sala.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

    @Override
    public String toString() {
        return nombre + " (" + filas + "x" + columnas + ", capacidad " + getCapacidad() + ")";
    }
}
