package com.shoestore.service;

import com.shoestore.model.ItemCarrito;
import com.shoestore.model.Producto;

import java.util.ArrayList;
import java.util.List;

public class CarritoService {

    private List<ItemCarrito> items;

    public CarritoService() {
        this.items = new ArrayList<>();
    }

    public void agregar(Producto producto, int cantidad) {
        // Si es 2x1, la cantidad mínima es 2
        int cantidadFinal = cantidad;
        if ("2X1".equals(producto.getTipoPromocion()) && cantidad < 2) {
            cantidadFinal = 2;
        }

        for (ItemCarrito item : items) {
            if (item.getProducto().getId() == producto.getId()) {
                int nuevaCantidad = item.getCantidad() + cantidadFinal;
                // Redondea a par si es 2x1
                if ("2X1".equals(producto.getTipoPromocion()) && nuevaCantidad % 2 != 0) {
                    nuevaCantidad++;
                }
                item.setCantidad(nuevaCantidad);
                return;
            }
        }
        items.add(new ItemCarrito(producto, cantidadFinal));
    }

    public void eliminar(int productoId) {
        items.removeIf(i -> i.getProducto().getId() == productoId);
    }

    public void vaciar() {
        items.clear();
    }

    public double calcularTotal() {
        return items.stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();
    }

    public List<ItemCarrito> getItems() {
        return new ArrayList<>(items);
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public int cantidadProductos() {
        return items.stream()
                .mapToInt(ItemCarrito::getCantidad)
                .sum();
    }
}