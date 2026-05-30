package com.shoestore.interfaces;

public interface Promocionable {
    void aplicarDescuento(double porcentaje);
    double getPrecioFinal();
    boolean tienePromocion();
    double getDescuento();
}