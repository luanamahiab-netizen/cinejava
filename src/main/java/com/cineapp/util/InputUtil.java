package com.cineapp.util;

/**
 * Utilidades de validacion de entrada usadas por los formularios de la
 * interfaz grafica (RF-5, RF-8, RF-65, RF-66).
 */
public final class InputUtil {

    private InputUtil() {
    }

    /** RF-8: el DNI/CI debe ser una cadena numerica de exactamente 7 digitos. */
    public static boolean esDniValido(String dni) {
        return dni != null && dni.matches("\\d{7}");
    }

    /** RF-65: valida que el texto represente un numero entero. */
    public static boolean esEntero(String texto) {
        if (texto == null || texto.isBlank()) return false;
        try {
            Integer.parseInt(texto.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    /** RF-66: valida que el texto represente un numero decimal o entero valido. */
    public static boolean esDecimal(String texto) {
        if (texto == null || texto.isBlank()) return false;
        try {
            Double.parseDouble(texto.trim());
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static int parseEntero(String texto) {
        return Integer.parseInt(texto.trim());
    }

    public static double parseDecimal(String texto) {
        return Double.parseDouble(texto.trim());
    }

    public static boolean esTextoValido(String texto) {
        return texto != null && !texto.trim().isEmpty();
    }
}
