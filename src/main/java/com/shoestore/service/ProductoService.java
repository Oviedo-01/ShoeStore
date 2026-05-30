package com.shoestore.service;

import com.google.gson.reflect.TypeToken;
import com.shoestore.interfaces.FiltroProducto;
import com.shoestore.interfaces.Gestionable;
import com.shoestore.model.Producto;
import com.shoestore.persistence.PersistenciaManager;
import com.shoestore.utils.Constantes;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class ProductoService implements Gestionable {

    private List<Producto> productos;
    private final PersistenciaManager persistencia;
    private int contadorId = 1;

    public ProductoService() {
        this.persistencia = PersistenciaManager.getInstance();
        this.productos = new ArrayList<>();
        cargar();
    }

    // ── Gestionable ──────────────────────────────────
    @Override
    public void agregar() {}  // se usa agregar(Producto) abajo

    @Override
    public void eliminar(int id) {
        productos.removeIf(p -> p.getId() == id);
        guardar();
    }

    @Override
    public void actualizar() {
        guardar();
    }

    // ── CRUD real ─────────────────────────────────────
    public void agregar(Producto p) {
        p.setId(contadorId++);
        productos.add(p);
        guardar();
    }

    public void actualizar(Producto actualizado) {
        for (int i = 0; i < productos.size(); i++) {
            if (productos.get(i).getId() == actualizado.getId()) {
                productos.set(i, actualizado);
                break;
            }
        }
        guardar();
    }

    public Producto buscarPorId(int id) {
        return productos.stream()
                .filter(p -> p.getId() == id)
                .findFirst()
                .orElse(null);
    }

    public List<Producto> obtenerTodos() {
        return new ArrayList<>(productos);
    }

    // ── Lambdas con FiltroProducto ────────────────────
    // Método genérico que acepta cualquier filtro
    public List<Producto> filtrar(FiltroProducto filtro) {
        return productos.stream()
                .filter(filtro::aplicar)
                .collect(Collectors.toList());
    }

    // Filtros concretos usando lambdas
    public List<Producto> buscarPorNombre(String nombre) {
        return filtrar(p -> p.getNombre()
                .toLowerCase()
                .contains(nombre.toLowerCase()));
    }

    public List<Producto> buscarPorCategoria(String categoria) {
        return filtrar(p -> p.getCategoria()
                .equalsIgnoreCase(categoria));
    }

    public List<Producto> filtrarPorPrecioMaximo(double precioMax) {
        return filtrar(p -> p.getPrecioFinal() <= precioMax);
    }

    public List<Producto> soloConStock() {
        return filtrar(p -> p.getStock() > 0);
    }

    public List<Producto> ordenarPorPrecio() {
        return productos.stream()
                .sorted(Comparator.comparingDouble(Producto::getPrecioFinal))
                .collect(Collectors.toList());
    }

    // ── Persistencia ──────────────────────────────────
    public void guardar() {
        persistencia.guardar(Constantes.ARCHIVO_PRODUCTOS, productos);
    }

    private void cargar() {
        Type tipo = new TypeToken<List<Producto>>(){}.getType();
        List<Producto> cargados = persistencia.cargar(Constantes.ARCHIVO_PRODUCTOS, tipo);
        if (cargados != null && !cargados.isEmpty()) {
            productos = cargados;
            contadorId = productos.stream()
                    .mapToInt(Producto::getId)
                    .max()
                    .orElse(0) + 1;
        }
    }
}