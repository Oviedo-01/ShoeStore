package com.shoestore.service;

import com.shoestore.model.Producto;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class DeseosService {

    // Deque usado como pila LIFO
    private final Deque<Producto> deseos;

    public DeseosService() {
        this.deseos = new ArrayDeque<>();
    }

    public void agregar(Producto producto) {
        if (!contiene(producto)) {
            deseos.push(producto);
        }
    }

    // pop() quita el último agregado (LIFO)
    public Producto quitar() {
        return deseos.isEmpty() ? null : deseos.pop();
    }

    public boolean contiene(Producto producto) {
        return deseos.stream()
                .anyMatch(p -> p.getId() == producto.getId());
    }

    public List<Producto> obtenerTodos() {
        return new ArrayList<>(deseos);
    }

    public boolean estaVacia() {
        return deseos.isEmpty();
    }

    public int cantidad() {
        return deseos.size();
    }
}