package com.shoestore.patterns;

import com.shoestore.interfaces.MetodoPago;
import com.shoestore.model.ItemCarrito;
import com.shoestore.model.Pedido;
import com.shoestore.model.Usuario;

import java.time.LocalDate;
import java.util.List;

public class PedidoBuilder {

    private Usuario usuario;
    private List<ItemCarrito> items;
    private MetodoPago metodoPago;
    private String fecha;
    private String estado;

    public PedidoBuilder() {
        this.fecha  = LocalDate.now().toString();
        this.estado = "PENDIENTE";
    }

    public PedidoBuilder setUsuario(Usuario usuario) {
        this.usuario = usuario;
        return this;
    }

    public PedidoBuilder setItems(List<ItemCarrito> items) {
        this.items = items;
        return this;
    }

    public PedidoBuilder setMetodoPago(MetodoPago metodoPago) {
        this.metodoPago = metodoPago;
        return this;
    }

    public PedidoBuilder setEstado(String estado) {
        this.estado = estado;
        return this;
    }

    public Pedido build() {
        if (usuario == null || items == null || items.isEmpty() || metodoPago == null) {
            throw new IllegalStateException(
                    "No se puede construir el pedido: faltan datos obligatorios."
            );
        }

        double total = items.stream()
                .mapToDouble(ItemCarrito::getSubtotal)
                .sum();

        return new Pedido(0, usuario, items, total, metodoPago.getNombre(), fecha, estado);
    }
}