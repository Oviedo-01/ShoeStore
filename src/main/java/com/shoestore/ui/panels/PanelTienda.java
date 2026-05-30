package com.shoestore.ui.panels;

import com.shoestore.model.Usuario;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.VentanaPrincipal;
import com.shoestore.ui.subpanels.SubPanelCatalogo;
import com.shoestore.ui.subpanels.SubPanelCarrito;
import com.shoestore.ui.subpanels.SubPanelDeseos;
import com.shoestore.ui.subpanels.SubPanelHistorial;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PanelTienda extends JPanel {

    private final VentanaPrincipal ventana;
    private final TiendaFacade facade;
    private final Usuario usuario;

    private JPanel panelContenido;
    private JLabel lblCarritoContador;

    public PanelTienda(VentanaPrincipal ventana, TiendaFacade facade, Usuario usuario) {
        this.ventana  = ventana;
        this.facade   = facade;
        this.usuario  = usuario;
        inicializarUI();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));

        add(crearNavbar(), BorderLayout.NORTH);

        // Panel de contenido — cambia según navegación
        panelContenido = new JPanel(new BorderLayout());
        panelContenido.setBackground(new Color(18, 18, 18));
        add(panelContenido, BorderLayout.CENTER);

        // Muestra el catálogo por defecto
        mostrarCatalogo();
    }

    // ── Navbar ─────────────────────────────────────────
    private JPanel crearNavbar() {
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(25, 25, 25));
        navbar.setBorder(new EmptyBorder(12, 24, 12, 24));
        navbar.setPreferredSize(new Dimension(0, 60));

        JLabel lblLogo = new JLabel("👟 ShoeStore");
        lblLogo.setFont(new Font("Arial", Font.BOLD, 20));
        lblLogo.setForeground(new Color(99, 102, 241));
        navbar.add(lblLogo, BorderLayout.WEST);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        panelBotones.setBackground(new Color(25, 25, 25));

        JButton btnCatalogo  = crearBotonNav("Catálogo");
        JButton btnCarrito   = crearBotonNav("🛒 Carrito");
        lblCarritoContador   = new JLabel("");
        lblCarritoContador.setForeground(new Color(99, 102, 241));
        lblCarritoContador.setFont(new Font("Arial", Font.BOLD, 12));
        JButton btnDeseos    = crearBotonNav("❤ Deseos");
        JButton btnHistorial = crearBotonNav("Historial");

        panelBotones.add(btnCatalogo);
        panelBotones.add(btnCarrito);
        panelBotones.add(lblCarritoContador);
        panelBotones.add(btnDeseos);
        panelBotones.add(btnHistorial);
        navbar.add(panelBotones, BorderLayout.CENTER);

        JPanel panelDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panelDerecha.setBackground(new Color(25, 25, 25));

        JLabel lblUsuario = new JLabel("👤 " + usuario.getNombre());
        lblUsuario.setFont(new Font("Arial", Font.PLAIN, 13));
        lblUsuario.setForeground(new Color(200, 200, 200));

        JButton btnCerrar = crearBotonCerrar("Cerrar Sesión");

        panelDerecha.add(lblUsuario);
        panelDerecha.add(btnCerrar);
        navbar.add(panelDerecha, BorderLayout.EAST);

        btnCatalogo.addActionListener(e  -> mostrarCatalogo());
        btnCarrito.addActionListener(e   -> mostrarCarrito());
        btnDeseos.addActionListener(e    -> mostrarDeseos());
        btnHistorial.addActionListener(e -> mostrarHistorial());
        btnCerrar.addActionListener(e    -> cerrarSesion());

        return navbar;
    }

    // ── Navegación interna ─────────────────────────────
    public void mostrarCatalogo() {
        panelContenido.removeAll();
        panelContenido.add(new SubPanelCatalogo(this, facade), BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
        actualizarContadorCarrito();
    }

    public void mostrarCarrito() {
        panelContenido.removeAll();
        panelContenido.add(new SubPanelCarrito(this, facade, usuario), BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    public void actualizarContadorCarrito() {
        int cantidad = facade.obtenerCarrito().size();
        lblCarritoContador.setText(cantidad > 0 ? "(" + cantidad + ")" : "");
    }

    public void mostrarDeseos() {
        panelContenido.removeAll();
        panelContenido.add(new SubPanelDeseos(this, facade), BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    public void mostrarHistorial() {
        panelContenido.removeAll();
        panelContenido.add(new SubPanelHistorial(facade, usuario), BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    private void cerrarSesion() {
        facade.guardarTodo();
        ventana.mostrarPanel(new PanelLogin(ventana, facade));
    }

    public Usuario getUsuario() {
        return usuario;
    }

    // ── Helpers de estilo ──────────────────────────────
    private JButton crearBotonNav(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.PLAIN, 14));
        btn.setBackground(new Color(25, 25, 25));
        btn.setForeground(new Color(200, 200, 200));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private JButton crearBotonCerrar(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setBackground(new Color(239, 68, 68));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 14, 6, 14));
        return btn;
    }
}