package com.shoestore.patterns;

import com.shoestore.interfaces.MetodoPago;

public class MetodoPagoEfectivo implements MetodoPago {

    @Override
    public boolean procesar(double total) {
        return validar() && total > 0;
    }

    @Override
    public String getNombre() {
        return "Efectivo";
    }

    @Override
    public boolean validar() {
        return true; // Efectivo siempre es válido
    }
}