package com.shoestore.patterns;

import com.shoestore.interfaces.MetodoPago;

public class MetodoPagoTransferencia implements MetodoPago {

    private String numeroCuenta;

    public MetodoPagoTransferencia(String numeroCuenta) {
        this.numeroCuenta = numeroCuenta;
    }

    @Override
    public boolean procesar(double total) {
        return validar() && total > 0;
    }

    @Override
    public String getNombre() {
        return "Transferencia";
    }

    @Override
    public boolean validar() {
        return numeroCuenta != null && !numeroCuenta.trim().isEmpty();
    }
}