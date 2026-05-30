package com.shoestore.ui.panels;

import com.shoestore.model.Usuario;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.VentanaPrincipal;
import com.shoestore.utils.Constantes;
import com.shoestore.utils.Validaciones;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PanelRegistro extends JPanel {

    private final VentanaPrincipal ventana;
    private final TiendaFacade facade;

    private JTextField txtNombre;
    private JTextField txtEmail;
    private JPasswordField txtContrasena;
    private JPasswordField txtConfirmar;
    private JLabel lblError;

    public PanelRegistro(VentanaPrincipal ventana, TiendaFacade facade) {
        this.ventana = ventana;
        this.facade  = facade;
        inicializarUI();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));

        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setBackground(new Color(18, 18, 18));
        add(panelCentral, BorderLayout.CENTER);

        // ── Tarjeta ────────────────────────────────────
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(new Color(30, 30, 30));
        tarjeta.setBorder(new EmptyBorder(40, 50, 40, 50));
        tarjeta.setPreferredSize(new Dimension(420, 520));

        // Título
        JLabel lblTitulo = new JLabel("👟 ShoeStore");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 26));
        lblTitulo.setForeground(new Color(99, 102, 241));
        lblTitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Crear Nueva Cuenta");
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(150, 150, 150));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Campos
        JLabel lblNombre     = crearLabel("Nombre completo");
        txtNombre            = crearTextField();
        JLabel lblEmail      = crearLabel("Correo electrónico");
        txtEmail             = crearTextField();
        JLabel lblContrasena = crearLabel("Contraseña");
        txtContrasena        = new JPasswordField();
        estilizarCampo(txtContrasena);
        JLabel lblConfirmar  = crearLabel("Confirmar contraseña");
        txtConfirmar         = new JPasswordField();
        estilizarCampo(txtConfirmar);

        // Error
        lblError = new JLabel(" ");
        lblError.setFont(new Font("Arial", Font.PLAIN, 12));
        lblError.setForeground(new Color(239, 68, 68));
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Botones
        JButton btnRegistrar = crearBotonPrimario("Registrarse");
        JButton btnVolver    = crearBotonSecundario("¿Ya tienes cuenta? Inicia sesión");

        // Ensamblar
        tarjeta.add(lblTitulo);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(lblSubtitulo);
        tarjeta.add(Box.createVerticalStrut(24));
        tarjeta.add(lblNombre);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(txtNombre);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(lblEmail);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(txtEmail);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(lblContrasena);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(txtContrasena);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(lblConfirmar);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(txtConfirmar);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(lblError);
        tarjeta.add(Box.createVerticalStrut(16));
        tarjeta.add(btnRegistrar);
        tarjeta.add(Box.createVerticalStrut(8));
        tarjeta.add(btnVolver);

        panelCentral.add(tarjeta);

        // ── Acciones ───────────────────────────────────
        btnRegistrar.addActionListener(e -> registrar());
        btnVolver.addActionListener(e ->
                ventana.mostrarPanel(new PanelLogin(ventana, facade)));
    }

    private void registrar() {
        String nombre     = txtNombre.getText().trim();
        String email      = txtEmail.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());
        String confirmar  = new String(txtConfirmar.getPassword());

        // Validaciones
        if (Validaciones.campoVacio(nombre)) {
            lblError.setText(Constantes.MSG_CAMPO_VACIO);
            return;
        }
        if (!Validaciones.emailValido(email)) {
            lblError.setText(Constantes.MSG_EMAIL_INVALIDO);
            return;
        }
        if (!Validaciones.contrasenaSuficiente(contrasena)) {
            lblError.setText("La contraseña debe tener mínimo 6 caracteres.");
            return;
        }
        if (!contrasena.equals(confirmar)) {
            lblError.setText("Las contraseñas no coinciden.");
            return;
        }
        if (facade.existeEmail(email)) {
            lblError.setText("Este correo ya está registrado.");
            return;
        }

        // Crear usuario y registrar
        Usuario nuevo = new Usuario(0, nombre, email, contrasena, Constantes.ROL_CLIENTE);
        boolean ok = facade.registrarUsuario(nuevo);

        if (ok) {
            ventana.mostrarMensaje("¡Cuenta creada exitosamente! Ya puedes iniciar sesión.");
            ventana.mostrarPanel(new PanelLogin(ventana, facade));
        } else {
            lblError.setText("Error al registrar. Intenta de nuevo.");
        }
    }

    // ── Helpers de estilo ──────────────────────────────
    private JLabel crearLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setFont(new Font("Arial", Font.PLAIN, 13));
        label.setForeground(new Color(200, 200, 200));
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JTextField crearTextField() {
        JTextField field = new JTextField();
        estilizarCampo(field);
        return field;
    }

    private void estilizarCampo(JTextField field) {
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setBackground(new Color(45, 45, 45));
        field.setForeground(Color.WHITE);
        field.setCaretColor(Color.WHITE);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(70, 70, 70)),
                new EmptyBorder(8, 12, 8, 12)
        ));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    private JButton crearBotonPrimario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(new Color(99, 102, 241));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private JButton crearBotonSecundario(String texto) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setBackground(new Color(30, 30, 30));
        btn.setForeground(new Color(99, 102, 241));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }
}