package com.cineapp.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.cineapp.model.Cliente;
import com.cineapp.util.CSVUtil;

/**
 * Gestiona la lista de clientes: busqueda por DNI, registro de nuevos
 * clientes y persistencia en clientes.csv (RF-1, RF-6, RF-7, RF-53, RF-58).
 */
public class ClienteService {

    private final String rutaArchivo;
    private final List<Cliente> clientes = new ArrayList<>();

    public ClienteService(String rutaArchivo) {
        this.rutaArchivo = rutaArchivo;
    }

    /** RF-1, RF-63: carga los clientes desde clientes.csv. */
    public void cargar() {
        clientes.clear();
        for (String[] fila : CSVUtil.leer(rutaArchivo)) {
            if (fila.length < 2) continue;
            clientes.add(new Cliente(fila[0], fila[1]));
        }
    }

    /** RF-58: guarda los clientes en clientes.csv con DNI/CI y nombre. */
    public void guardar() {
        List<String[]> filas = new ArrayList<>();
        for (Cliente c : clientes) {
            filas.add(new String[]{c.getDni(), c.getNombre()});
        }
        CSVUtil.escribir(rutaArchivo, filas);
    }

    /** RF-6: busca un cliente existente mediante su DNI/CI. */
    public Optional<Cliente> buscarPorDni(String dni) {
        return clientes.stream().filter(c -> c.getDni().equals(dni)).findFirst();
    }

    /** RF-7: registra un nuevo cliente cuando no existe previamente. */
    public Cliente registrar(String dni, String nombre) {
        Cliente cliente = new Cliente(dni, nombre);
        clientes.add(cliente);
        return cliente;
    }

    /** RF-53: lista todos los clientes cargados. */
    public List<Cliente> listar() {
        return List.copyOf(clientes);
    }
}
