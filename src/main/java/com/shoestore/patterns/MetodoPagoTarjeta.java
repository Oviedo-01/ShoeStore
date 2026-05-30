package com.shoestore.patterns;

import com.shoestore.interfaces.MetodoPago;

public class MetodoPagoTarjeta implements MetodoPago {

    private String numeroTarjeta;

    public MetodoPagoTarjeta(String numeroTarjeta) {
        this.numeroTarjeta = numeroTarjeta;
    }

    @Override
    public boolean procesar(double total) {
        return validar() && total > 0;
    }

    @Override
    public String getNombre() {
        return "Tarjeta";
    }

    @Override
    public boolean validar() {
        return numeroTarjeta != null
                && numeroTarjeta.replaceAll("\\s", "").length() == 16;
    }
}