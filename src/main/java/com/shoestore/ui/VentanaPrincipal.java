package com.shoestore.ui;

import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.panels.PanelLogin;

import javax.swing.*;
import java.awt.*;

public class VentanaPrincipal extends JFrame {

    private final TiendaFacade facade;
    private JPanel panelContenedor;

    public VentanaPrincipal() {
        this.facade = new TiendaFacade();
        inicializarVentana();
        mostrarPanel(new PanelLogin(this, facade));
    }

    private void inicializarVentana() {
        setTitle("ShoeStore — Sistema de Gestión");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(800, 600));
        setResizable(true);

        // Panel contenedor principal
        panelContenedor = new JPanel(new BorderLayout());
        panelContenedor.setBackground(Color.WHITE);
        setContentPane(panelContenedor);
    }

    // Cambia el panel visible — lo usan todos los paneles para navegar
    public void mostrarPanel(JPanel panel) {
        panelContenedor.removeAll();
        panelContenedor.add(panel, BorderLayout.CENTER);
        panelContenedor.revalidate();
        panelContenedor.repaint();
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }

    public void mostrarMensaje(String mensaje) {
        JOptionPane.showMessageDialog(
                this,
                mensaje,
                "Información",
                JOptionPane.INFORMATION_MESSAGE
        );
    }

    public TiendaFacade getFacade() {
        return facade;
    }
}