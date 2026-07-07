package com.cineapp.service;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.cineapp.model.Asiento;
import com.cineapp.model.Funcion;
import com.cineapp.model.Pelicula;
import com.cineapp.model.Reserva;

/**
 * Calcula indicadores de ocupacion, recaudacion y demanda de peliculas a
 * partir de las listas cargadas en memoria (RF-41 a RF-48).
 */
public class Estadisticas {

    private final ReservaService reservaService;
    private final FuncionService funcionService;

    public Estadisticas(ReservaService reservaService, FuncionService funcionService) {
        this.reservaService = reservaService;
        this.funcionService = funcionService;
    }

    /** Cantidad de asientos reservados agrupada por pelicula. */
    public record ItemRanking(Pelicula pelicula, int asientosReservados) {
    }

    /** RF-42: ranking de peliculas segun la cantidad de asientos reservados. */
    public List<ItemRanking> rankingPeliculas() {
        Map<Pelicula, Integer> conteo = new HashMap<>();
        for (Reserva r : reservaService.listar()) {
            Pelicula pelicula = r.getFuncion().getPelicula();
            conteo.merge(pelicula, r.getAsientos().size(), Integer::sum);
        }
        return conteo.entrySet().stream()
                .map(e -> new ItemRanking(e.getKey(), e.getValue()))
                .sorted(Comparator.comparingInt(ItemRanking::asientosReservados).reversed())
                .toList();
    }

    /** RF-43: identifica las tres peliculas mas reservadas. */
    public List<ItemRanking> top3() {
        List<ItemRanking> ranking = rankingPeliculas();
        return ranking.subList(0, Math.min(3, ranking.size()));
    }

    /** RF-44: porcentaje total de ocupacion considerando reservas y capacidad de salas. */
    public double ocupacionTotal() {
        int capacidadTotal = 0;
        int ocupadosTotal = 0;
        for (Funcion f : funcionService.listar()) {
            capacidadTotal += f.getCapacidadTotal();
            ocupadosTotal += f.contarOcupados();
        }
        if (capacidadTotal == 0) return 0.0;
        return (ocupadosTotal * 100.0) / capacidadTotal;
    }

    /** RF-45: recaudacion estimada sumando el precio base por cada asiento reservado. */
    public double recaudacionEstimada() {
        double total = 0;
        for (Reserva r : reservaService.listar()) {
            total += r.getTotal();
        }
        return total;
    }

    /** RF-46: fila (desde 1) con mayor cantidad de reservas registradas. */
    public Integer filaMasOcupada() {
        return posicionMasOcupada(Asiento::getFila);
    }

    /** RF-47: columna (desde 1) con mayor cantidad de reservas registradas. */
    public Integer columnaMasOcupada() {
        return posicionMasOcupada(Asiento::getColumna);
    }

    private Integer posicionMasOcupada(java.util.function.ToIntFunction<Asiento> extractor) {
        Map<Integer, Integer> conteo = new HashMap<>();
        for (Reserva r : reservaService.listar()) {
            for (Asiento a : r.getAsientos()) {
                conteo.merge(extractor.applyAsInt(a), 1, Integer::sum);
            }
        }
        return conteo.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(e -> e.getKey() + 1)
                .orElse(null);
    }
}
