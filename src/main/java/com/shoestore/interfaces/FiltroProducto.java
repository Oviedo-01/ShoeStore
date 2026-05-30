package com.shoestore.interfaces;

import com.shoestore.model.Producto;

@FunctionalInterface
public interface FiltroProducto {
    boolean aplicar(Producto p);
}