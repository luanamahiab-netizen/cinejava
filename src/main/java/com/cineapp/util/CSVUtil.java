package com.cineapp.util;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Utilidad de lectura y escritura de archivos CSV (RF-57). Provee un
 * mecanismo de persistencia simple y portable, soportando campos entre
 * comillas dobles para valores que contengan comas.
 */
public final class CSVUtil {

    private CSVUtil() {
    }

    /**
     * Lee un archivo CSV y devuelve sus filas como arreglos de campos.
     * Si el archivo no existe, devuelve una lista vacia en lugar de fallar,
     * para permitir que la aplicacion inicie con datos vacios.
     */
    public static List<String[]> leer(String ruta) {
        List<String[]> filas = new ArrayList<>();
        Path path = Path.of(ruta);
        if (!Files.exists(path)) {
            return filas;
        }
        try {
            List<String> lineas = Files.readAllLines(path, StandardCharsets.UTF_8);
            for (String linea : lineas) {
                if (linea.isBlank()) continue;
                filas.add(parsearLinea(linea));
            }
        } catch (IOException e) {
            throw new RuntimeException("No se pudo leer el archivo: " + ruta, e);
        }
        return filas;
    }

    /** Escribe todas las filas en el archivo indicado, sobrescribiendo su contenido. */
    public static void escribir(String ruta, List<String[]> filas) {
        StringBuilder sb = new StringBuilder();
        for (String[] fila : filas) {
            for (int i = 0; i < fila.length; i++) {
                if (i > 0) sb.append(',');
                sb.append(escaparCampo(fila[i]));
            }
            sb.append(System.lineSeparator());
        }
        try {
            Path path = Path.of(ruta);
            if (path.getParent() != null) {
                Files.createDirectories(path.getParent());
            }
            Files.writeString(path, sb.toString(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("No se pudo escribir el archivo: " + ruta, e);
        }
    }

    private static String escaparCampo(String campo) {
        if (campo == null) campo = "";
        if (campo.contains(",") || campo.contains("\"") || campo.contains("\n")) {
            return "\"" + campo.replace("\"", "\"\"") + "\"";
        }
        return campo;
    }

    private static String[] parsearLinea(String linea) {
        List<String> campos = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        boolean entreComillas = false;
        for (int i = 0; i < linea.length(); i++) {
            char c = linea.charAt(i);
            if (entreComillas) {
                if (c == '"') {
                    if (i + 1 < linea.length() && linea.charAt(i + 1) == '"') {
                        actual.append('"');
                        i++;
                    } else {
                        entreComillas = false;
                    }
                } else {
                    actual.append(c);
                }
            } else {
                if (c == '"') {
                    entreComillas = true;
                } else if (c == ',') {
                    campos.add(actual.toString());
                    actual.setLength(0);
                } else {
                    actual.append(c);
                }
            }
        }
        campos.add(actual.toString());
        return campos.toArray(new String[0]);
    }
}
