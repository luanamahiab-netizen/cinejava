package com.cineapp.model;

import java.util.List;

/**
 * Registro que vincula un cliente con una funcion y una lista de asientos
 * seleccionados (RF-31, RF-32). Incluye codigo y total a pagar, calculado
 * multiplicando el precio base de la funcion por la cantidad de asientos
 * (RF-33).
 */
public class Reserva {

    private String codigo;
    private Cliente cliente;
    private Funcion funcion;
    private List<Asiento> asientos;
    private double total;

    public Reserva(String codigo, Cliente cliente, Funcion funcion, List<Asiento> asientos, double total) {
        this.codigo = codigo;
        this.cliente = cliente;
        this.funcion = funcion;
        this.asientos = asientos;
        this.total = total;
    }

    public String getCodigo() {
        return codigo;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public List<Asiento> getAsientos() {
        return asientos;
    }

    public double getTotal() {
        return total;
    }

    @Override
    public String toString() {
        return codigo + " - " + cliente.getNombre() + " - " + funcion.getId() + " - " + asientos.size() + " asiento(s)";
    }
}
