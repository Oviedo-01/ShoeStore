package com.shoestore.model;

import java.util.List;

public class Pedido {

    private int id;
    private Usuario usuario;
    private List<ItemCarrito> items;
    private double total;
    private String metodoPago;
    private String fecha;
    private String estado;

    public Pedido() {}

    public Pedido(int id, Usuario usuario, List<ItemCarrito> items,
                  double total, String metodoPago, String fecha, String estado) {
        this.id = id;
        this.usuario = usuario;
        this.items = items;
        this.total = total;
        this.metodoPago = metodoPago;
        this.fecha = fecha;
        this.estado = estado;
    }

    public int getId()                      { return id; }
    public Usuario getUsuario()             { return usuario; }
    public List<ItemCarrito> getItems()     { return items; }
    public double getTotal()                { return total; }
    public String getMetodoPago()           { return metodoPago; }
    public String getFecha()                { return fecha; }
    public String getEstado()               { return estado; }

    public void setId(int id)                           { this.id = id; }
    public void setUsuario(Usuario usuario)             { this.usuario = usuario; }
    public void setItems(List<ItemCarrito> items)       { this.items = items; }
    public void setTotal(double total)                  { this.total = total; }
    public void setMetodoPago(String metodoPago)        { this.metodoPago = metodoPago; }
    public void setFecha(String fecha)                  { this.fecha = fecha; }
    public void setEstado(String estado)                { this.estado = estado; }

    @Override
    public String toString() {
        return "Pedido{id=" + id + ", usuario='" + usuario.getNombre()
                + "', total=" + total + ", estado='" + estado + "'}";
    }
}