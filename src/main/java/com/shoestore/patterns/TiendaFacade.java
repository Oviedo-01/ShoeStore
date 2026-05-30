package com.shoestore.patterns;

import com.shoestore.interfaces.FiltroProducto;
import com.shoestore.interfaces.MetodoPago;
import com.shoestore.model.Pedido;
import com.shoestore.model.Producto;
import com.shoestore.model.Usuario;
import com.shoestore.persistence.PersistenciaManager;
import com.shoestore.service.*;
import com.shoestore.model.ItemCarrito;
import java.util.List;

public class TiendaFacade {

    private final ProductoService  productoService;
    private final UsuarioService   usuarioService;
    private final CarritoService   carritoService;
    private final PedidoService    pedidoService;
    private final DeseosService    deseosService;
    private final PersistenciaManager persistencia;

    public TiendaFacade() {
        this.persistencia     = PersistenciaManager.getInstance(); // Singleton
        this.productoService  = new ProductoService();
        this.usuarioService   = new UsuarioService();
        this.carritoService   = new CarritoService();
        this.pedidoService    = new PedidoService();
        this.deseosService    = new DeseosService();
    }

    // ── Usuarios ─────────────────────────────────────────
    public Usuario iniciarSesion(String email, String contrasena) {
        return usuarioService.login(email, contrasena);
    }

    public boolean registrarUsuario(Usuario usuario) {
        return usuarioService.registrar(usuario);
    }

    public boolean existeEmail(String email) {
        return usuarioService.existeEmail(email);
    }

    public List<Usuario> obtenerUsuarios() {
        return usuarioService.obtenerTodos();
    }

    // ── Productos ─────────────────────────────────────────
    public List<Producto> obtenerProductos() {
        return productoService.obtenerTodos();
    }

    public List<Producto> obtenerTodosProductos() { return productoService.obtenerTodos();}

    public List<Producto> buscarPorNombre(String nombre) {
        return productoService.buscarPorNombre(nombre);
    }

    public List<Producto> buscarPorCategoria(String categoria) {
        return productoService.buscarPorCategoria(categoria);
    }

    public List<Producto> filtrarProductos(FiltroProducto filtro) {
        return productoService.filtrar(filtro);
    }

    public List<Producto> productosConStock() {
        return productoService.soloConStock();
    }

    public void agregarProducto(Producto producto) {
        productoService.agregar(producto);
    }

    public void eliminarProducto(int id) {
        productoService.eliminar(id);
    }

    public void actualizarProducto(Producto producto) {
        productoService.actualizar(producto);
    }

    public void aplicarDescuento(int productoId, double descuento) {
        Producto p = productoService.buscarPorId(productoId);
        if (p != null) {
            p.aplicarDescuento(descuento);
            productoService.actualizar(p);
        }
    }

    // ── Carrito ───────────────────────────────────────────
    public void agregarAlCarrito(Producto producto, int cantidad) {
        carritoService.agregar(producto, cantidad);
    }

    public void eliminarDelCarrito(int productoId) {
        carritoService.eliminar(productoId);
    }

    public void vaciarCarrito() {
        carritoService.vaciar();
    }

    public double totalCarrito() {
        return carritoService.calcularTotal();
    }

    public boolean carritoVacio() {
        return carritoService.estaVacio();
    }

    public List<ItemCarrito> obtenerCarrito() {
        return carritoService.getItems();
    }

    // ── Pedidos (Builder + Strategy) ──────────────────────
    public Pedido realizarPedido(Usuario usuario, MetodoPago metodoPago) {
        if (carritoService.estaVacio()) return null;

        Pedido pedido = new PedidoBuilder()
                .setUsuario(usuario)
                .setItems(carritoService.getItems())
                .setMetodoPago(metodoPago)
                .build();

        // Descontar stock de cada producto comprado
        for (ItemCarrito item : carritoService.getItems()) {
            Producto producto = productoService.buscarPorId(item.getProducto().getId());
            if (producto != null) {
                int nuevoStock = producto.getStock() - item.getCantidad();
                producto.setStock(Math.max(0, nuevoStock)); // nunca menor a 0
                productoService.actualizar(producto);
            }
        }

        pedidoService.registrar(pedido);
        carritoService.vaciar();
        return pedido;
    }

    public List<Pedido> obtenerHistorial(int usuarioId) {
        return pedidoService.porUsuario(usuarioId);
    }

    public List<Pedido> obtenerTodosPedidos() {
        return pedidoService.obtenerTodos();
    }

    public double totalVentas() {
        return pedidoService.totalVentas();
    }

    // ── Lista de deseos ───────────────────────────────────
    public void agregarDeseo(Producto producto) {
        deseosService.agregar(producto);
    }

    public Producto quitarDeseo() {
        return deseosService.quitar();
    }

    public List<Producto> obtenerDeseos() {
        return deseosService.obtenerTodos();
    }

    public boolean estaEnDeseos(Producto producto) {
        return deseosService.contiene(producto);
    }

    public void eliminarUsuario(int id) {
        usuarioService.eliminar(id);
    }

    public void cambiarRolUsuario(int id, String nuevoRol) {
        usuarioService.cambiarRol(id, nuevoRol);
    }

    // ── Persistencia general ──────────────────────────────
    public void guardarTodo() {
        productoService.guardar();
        usuarioService.guardar();
        pedidoService.guardar();
    }
}