package com.shoestore.interfaces;

public interface MetodoPago {
    boolean procesar(double total);
    String getNombre();
    boolean validar();
}