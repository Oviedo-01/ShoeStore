package com.shoestore.model;

public class ItemCarrito {

    private Producto producto;
    private int cantidad;
    private double subtotal;

    public ItemCarrito() {}

    public ItemCarrito(Producto producto, int cantidad) {
        this.producto = producto;
        this.cantidad = cantidad;
        calcularSubtotal();
    }

    public void calcularSubtotal() {
        if ("2X1".equals(producto.getTipoPromocion())) {
            int paresCompletos  = cantidad / 2;   // estos los paga a mitad
            int sobrantes       = cantidad % 2;   // este lo paga completo
            this.subtotal = (producto.getPrecio() * paresCompletos)
                    + (producto.getPrecio() * sobrantes);
        } else {
            this.subtotal = producto.getPrecioFinal() * cantidad;
        }
    }

    public Producto getProducto()   { return producto; }
    public int getCantidad()        { return cantidad; }
    public double getSubtotal()     { return subtotal; }

    public void setProducto(Producto producto)  { this.producto = producto; }

    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        calcularSubtotal();
    }

    @Override
    public String toString() {
        return "ItemCarrito{producto='" + producto.getNombre()
                + "', cantidad=" + cantidad + ", subtotal=" + subtotal + "}";
    }
}