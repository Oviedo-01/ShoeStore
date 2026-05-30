package com.shoestore.utils;

public class Validaciones {

    private Validaciones() {}

    public static boolean campoVacio(String texto) {
        return texto == null || texto.trim().isEmpty();
    }

    public static boolean emailValido(String email) {
        if (campoVacio(email)) return false;
        return email.matches("^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$");
    }

    public static boolean contrasenaSuficiente(String contrasena) {
        return contrasena != null && contrasena.length() >= 6;
    }

    public static boolean precioValido(String texto) {
        try {
            double valor = Double.parseDouble(texto.trim());
            return valor > 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public static boolean stockValido(String texto) {
        try {
            int valor = Integer.parseInt(texto.trim());
            return valor >= 0;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}