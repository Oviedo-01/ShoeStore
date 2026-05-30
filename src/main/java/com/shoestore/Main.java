package com.shoestore;

import com.shoestore.ui.VentanaPrincipal;

import javax.swing.*;

public class Main {

    public static void main(String[] args) {
        // Ejecuta la UI en el hilo de Swing
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }
}