package com.cineapp.model;

import java.util.Objects;

/**
 * Representa a un cliente del cine, identificado por su DNI/CI.
 * Solo se almacena la informacion minima necesaria para gestionar reservas
 * (RF-6, RF-7, RF-8): documento de identidad y nombre completo.
 */
public class Cliente {

    private String dni;
    private String nombre;

    public Cliente(String dni, String nombre) {
        this.dni = dni;
        this.nombre = nombre;
    }

    public String getDni() {
        return dni;
    }

    public void setDni(String dni) {
        this.dni = dni;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente)) return false;
        Cliente cliente = (Cliente) o;
        return Objects.equals(dni, cliente.dni);
    }

    @Override
    public int hashCode() {
        return Objects.hash(dni);
    }

    @Override
    public String toString() {
        return nombre + " (DNI: " + dni + ")";
    }
}
