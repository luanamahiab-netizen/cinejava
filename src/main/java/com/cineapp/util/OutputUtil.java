package com.cineapp.util;

import java.time.format.DateTimeFormatter;
import java.util.List;

import com.cineapp.model.Asiento;

/**
 * Utilidades de formato de salida (RF-48, RF-71) usadas para presentar
 * montos, fechas y listas de asientos de forma legible en la interfaz.
 */
public final class OutputUtil {

    private static final DateTimeFormatter FORMATO_FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private OutputUtil() {
    }

    public static String formatMoneda(double valor) {
        return String.format("Gs. %,.0f", valor);
    }

    public static String formatFechaHora(java.time.LocalDateTime fechaHora) {
        return fechaHora.format(FORMATO_FECHA);
    }

    public static String formatAsientos(List<Asiento> asientos) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < asientos.size(); i++) {
            if (i > 0) sb.append("; ");
            sb.append(asientos.get(i).toDisplay());
        }
        return sb.toString();
    }

    public static String formatPorcentaje(double valor) {
        return String.format("%.1f%%", valor);
    }
}
