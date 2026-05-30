package com.shoestore.ui.panels;

import com.shoestore.model.Usuario;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.VentanaPrincipal;
import com.shoestore.ui.subpanels.*;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PanelAdmin extends JPanel {

    private final VentanaPrincipal ventana;
    private final TiendaFacade facade;
    private final Usuario usuario;
    private JPanel panelContenido;

    public PanelAdmin(VentanaPrincipal ventana, TiendaFacade facade, Usuario usuario) {
        this.ventana  = ventana;
        this.facade   = facade;
        this.usuario  = usuario;
        inicializarUI();
        mostrarGestionProductos();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));

        add(crearNavbar(), BorderLayout.NORTH);

        panelContenido = new JPanel(new BorderLayout());
        panelContenido.setBackground(new Color(240, 242, 245));
        add(panelContenido, BorderLayout.CENTER);
    }

    private JPanel crearNavbar() {
        JPanel navbar = new JPanel(new BorderLayout());
        navbar.setBackground(new Color(25, 25, 25));
        navbar.setBorder(new EmptyBorder(12, 24, 12, 24));
        navbar.setPreferredSize(new Dimension(0, 60));

        JLabel lblLogo = new JLabel("👟 ShoeStore — Admin");
        lblLogo.setFont(new Font("Arial", Font.BOLD, 18));
        lblLogo.setForeground(new Color(99, 102, 241));
        navbar.add(lblLogo, BorderLayout.WEST);

        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 0));
        panelBotones.setBackground(new Color(25, 25, 25));

        JButton btnProductos    = crearBotonNav("Gestionar Productos");
        JButton btnUsuarios     = crearBotonNav("Ver Usuarios");
        JButton btnHistorial    = crearBotonNav("Historial Global");
        JButton btnEstadisticas = crearBotonNav("Estadísticas");

        panelBotones.add(btnProductos);
        panelBotones.add(btnUsuarios);
        panelBotones.add(btnHistorial);
        panelBotones.add(btnEstadisticas);
        navbar.add(panelBotones, BorderLayout.CENTER);

        JPanel panelDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panelDerecha.setBackground(new Color(25, 25, 25));

        JLabel lblUsuario = new JLabel("👤 " + usuario.getNombre());
        lblUsuario.setFont(new Font("Arial", Font.PLAIN, 13));
        lblUsuario.setForeground(new Color(200, 200, 200));

        JButton btnCerrar = new JButton("Cerrar Sesión");
        btnCerrar.setFont(new Font("Arial", Font.PLAIN, 13));
        btnCerrar.setBackground(new Color(239, 68, 68));
        btnCerrar.setForeground(Color.WHITE);
        btnCerrar.setFocusPainted(false);
        btnCerrar.setBorderPainted(false);
        btnCerrar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnCerrar.setBorder(new EmptyBorder(6, 14, 6, 14));

        panelDerecha.add(lblUsuario);
        panelDerecha.add(btnCerrar);
        navbar.add(panelDerecha, BorderLayout.EAST);

        btnProductos.addActionListener(e    -> mostrarGestionProductos());
        btnUsuarios.addActionListener(e     -> mostrarUsuarios());
        btnHistorial.addActionListener(e    -> mostrarHistorial());
        btnEstadisticas.addActionListener(e -> mostrarEstadisticas());
        btnCerrar.addActionListener(e       -> cerrarSesion());

        return navbar;
    }

    public void mostrarGestionProductos() {
        cambiarPanel(new SubPanelGestionProductos(this, facade));
    }

    public void mostrarUsuarios() {
        cambiarPanel(new SubPanelUsuarios(facade, usuario));
    }


    public void mostrarHistorial() {
        cambiarPanel(new SubPanelHistorialGlobal(facade));
    }

    public void mostrarEstadisticas() {
        cambiarPanel(new SubPanelEstadisticas(facade));
    }

    private void cambiarPanel(JPanel panel) {
        panelContenido.removeAll();
        panelContenido.add(panel, BorderLayout.CENTER);
        panelContenido.revalidate();
        panelContenido.repaint();
    }

    private void cerrarSesion() {
        facade.guardarTodo();
        ventana.mostrarPanel(new PanelLogin(ventana, facade));
    }

    private JButton crearBotonNav(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.PLAIN, 13));
        btn.setBackground(new Color(25, 25, 25));
        btn.setForeground(new Color(200, 200, 200));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public TiendaFacade getFacade() {
        return facade;
    }
}