package com.shoestore.model;

import com.shoestore.interfaces.Gestionable;
import com.shoestore.interfaces.Promocionable;

public class Producto implements Gestionable, Promocionable {

    private int id;
    private String nombre;
    private double precio;
    private String categoria;
    private int stock;
    private String descripcion;
    private String imagenRuta;
    private double descuento;
    private String tipoPromocion; // "PORCENTAJE", "PRECIO_FIJO", "2X1"

    public Producto() {}

    public Producto(int id, String nombre, double precio,
                    String categoria, int stock, String descripcion) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
        this.categoria = categoria;
        this.stock = stock;
        this.descripcion = descripcion;
        this.imagenRuta = "";
        this.descuento = 0.0;
    }

    // ── Getters ──────────────────────────────────────
    public int getId()              { return id; }
    public String getNombre()       { return nombre; }
    public double getPrecio()       { return precio; }
    public String getCategoria()    { return categoria; }
    public int getStock()           { return stock; }
    public String getDescripcion()  { return descripcion; }
    public String getImagenRuta()   { return imagenRuta; }
    public double getDescuento()    { return descuento; }
    public String getTipoPromocion()                    { return tipoPromocion; }

    // ── Setters ──────────────────────────────────────
    public void setId(int id)                       { this.id = id; }
    public void setNombre(String nombre)            { this.nombre = nombre; }
    public void setPrecio(double precio)            { this.precio = precio; }
    public void setCategoria(String categoria)      { this.categoria = categoria; }
    public void setStock(int stock)                 { this.stock = stock; }
    public void setDescripcion(String descripcion)  { this.descripcion = descripcion; }
    public void setImagenRuta(String imagenRuta)    { this.imagenRuta = imagenRuta; }
    public void setTipoPromocion(String tipoPromocion)  { this.tipoPromocion = tipoPromocion; }

    // ── Gestionable ──────────────────────────────────
    @Override
    public void agregar() {
        System.out.println("Producto agregado: " + nombre);
    }

    @Override
    public void eliminar(int id) {
        System.out.println("Producto eliminado con id: " + id);
    }

    @Override
    public void actualizar() {
        System.out.println("Producto actualizado: " + nombre);
    }

    // ── Promocionable ─────────────────────────────────
    @Override
    public void aplicarDescuento(double porcentaje) {
        this.descuento = porcentaje;
    }

    @Override
    public double getPrecioFinal() {
        return precio - (precio * descuento / 100.0);
    }

    @Override
    public boolean tienePromocion() {
        return descuento > 0 || "2X1".equals(tipoPromocion);
    }

    @Override
    public String toString() {
        return "Producto{id=" + id + ", nombre='" + nombre + "', precio=" + precio
                + ", categoria='" + categoria + "', stock=" + stock + "}";
    }
}