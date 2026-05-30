package com.shoestore.ui.panels;

import com.shoestore.model.Usuario;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.VentanaPrincipal;
import com.shoestore.utils.Constantes;
import com.shoestore.utils.Validaciones;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class PanelLogin extends JPanel {

    private final VentanaPrincipal ventana;
    private final TiendaFacade facade;

    // Componentes
    private JTextField txtEmail;
    private JPasswordField txtContrasena;
    private JButton btnEntrar;
    private JButton btnRegistrarse;
    private JLabel lblError;

    public PanelLogin(VentanaPrincipal ventana, TiendaFacade facade) {
        this.ventana = ventana;
        this.facade  = facade;
        inicializarUI();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(18, 18, 18));

        // ── Panel central ──────────────────────────────
        JPanel panelCentral = new JPanel(new GridBagLayout());
        panelCentral.setBackground(new Color(18, 18, 18));
        add(panelCentral, BorderLayout.CENTER);

        // ── Tarjeta de login ───────────────────────────
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(new Color(30, 30, 30));
        tarjeta.setBorder(new EmptyBorder(40, 50, 40, 50));
        tarjeta.setPreferredSize(new Dimension(420, 460));

        // Logo / título
        JLabel lblLogo = new JLabel("👟 ShoeStore");
        lblLogo.setFont(new Font("Arial", Font.BOLD, 28));
        lblLogo.setForeground(new Color(99, 102, 241));
        lblLogo.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel lblSubtitulo = new JLabel("Iniciar Sesión");
        lblSubtitulo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblSubtitulo.setForeground(new Color(150, 150, 150));
        lblSubtitulo.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Email
        JLabel lblEmail = crearLabel("Correo electrónico");
        txtEmail = crearTextField("correo@ejemplo.com");

        // Contraseña
        JLabel lblContrasena = crearLabel("Contraseña");
        txtContrasena = new JPasswordField();
        estilizarCampo(txtContrasena);

        // Error
        lblError = new JLabel(" ");
        lblError.setFont(new Font("Arial", Font.PLAIN, 12));
        lblError.setForeground(new Color(239, 68, 68));
        lblError.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Botones
        btnEntrar = crearBotonPrimario("Entrar");
        btnRegistrarse = crearBotonSecundario("¿No tienes cuenta? Regístrate");

        // Ensamblar tarjeta
        tarjeta.add(lblLogo);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(lblSubtitulo);
        tarjeta.add(Box.createVerticalStrut(30));
        tarjeta.add(lblEmail);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(txtEmail);
        tarjeta.add(Box.createVerticalStrut(16));
        tarjeta.add(lblContrasena);
        tarjeta.add(Box.createVerticalStrut(6));
        tarjeta.add(txtContrasena);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(lblError);
        tarjeta.add(Box.createVerticalStrut(20));
        tarjeta.add(btnEntrar);
        tarjeta.add(Box.createVerticalStrut(10));
        tarjeta.add(btnRegistrarse);

        panelCentral.add(tarjeta);

        // ── Acciones ───────────────────────────────────
        btnEntrar.addActionListener(e -> iniciarSesion());
        btnRegistrarse.addActionListener(e ->
                ventana.mostrarPanel(new PanelRegistro(ventana, facade)));

        // Enter en contraseña también hace login
        txtContrasena.addActionListener(e -> iniciarSesion());
    }

    private void iniciarSesion() {
        String email      = txtEmail.getText().trim();
        String contrasena = new String(txtContrasena.getPassword());

        // Validaciones — usan la clase Validaciones (múltiples clases la usan)
        if (Validaciones.campoVacio(email)) {
            lblError.setText(Constantes.MSG_CAMPO_VACIO);
            return;
        }
        if (!Validaciones.emailValido(email)) {
            lblError.setText(Constantes.MSG_EMAIL_INVALIDO);
            return;
        }
        if (Validaciones.campoVacio(contrasena)) {
            lblError.setText(Constantes.MSG_CAMPO_VACIO);
            return;
        }

        Usuario usuario = facade.iniciarSesion(email, contrasena);

        if (usuario == null) {
            lblError.setText(Constantes.MSG_LOGIN_FALLIDO);
            return;
        }

        // Navega según el rol
        if (usuario.esAdmin()) {
            ventana.mostrarPanel(new PanelAdmin(ventana, facade, usuario));
        } else {
            ventana.mostrarPanel(new PanelTienda(ventana, facade, usuario));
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

    private JTextField crearTextField(String placeholder) {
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
