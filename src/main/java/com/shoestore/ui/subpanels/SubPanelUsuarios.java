package com.shoestore.ui.subpanels;

import com.shoestore.model.Usuario;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.utils.Constantes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class SubPanelUsuarios extends JPanel {

    private final TiendaFacade facade;
    private final Usuario usuarioActual;
    private JTable tablaUsuarios;
    private DefaultTableModel modeloTabla;

    public SubPanelUsuarios(TiendaFacade facade, Usuario usuarioActual) {
        this.facade        = facade;
        this.usuarioActual = usuarioActual;
        inicializarUI();
        cargarTabla();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(24, 32, 24, 32));

        // Título
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(new Color(240, 242, 245));
        panelTitulo.setBorder(new EmptyBorder(0, 0, 16, 0));

        JLabel lblTitulo = new JLabel("👥 Gestión de Usuarios");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 30, 30));
        panelTitulo.add(lblTitulo, BorderLayout.WEST);

        add(panelTitulo, BorderLayout.NORTH);
        add(crearPanelTabla(), BorderLayout.CENTER);
        add(crearPanelFooter(), BorderLayout.SOUTH);
    }

    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));

        String[] columnas = {"ID", "Nombre", "Email", "Rol"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaUsuarios = new JTable(modeloTabla);
        estilizarTabla(tablaUsuarios);

        JScrollPane scroll = new JScrollPane(tablaUsuarios);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel crearPanelFooter() {
        JPanel panelFooter = new JPanel(new BorderLayout());
        panelFooter.setBackground(new Color(240, 242, 245));

        // Stats izquierda
        JPanel panelStats = new JPanel(new FlowLayout(FlowLayout.LEFT, 24, 12));
        panelStats.setBackground(new Color(240, 242, 245));

        List<Usuario> usuarios = facade.obtenerUsuarios();
        long admins   = usuarios.stream()
                .filter(u -> "ADMIN".equalsIgnoreCase(u.getRol())).count();
        long clientes = usuarios.stream()
                .filter(u -> "CLIENTE".equalsIgnoreCase(u.getRol())).count();

        JLabel lblTotal    = new JLabel("Total usuarios: " + usuarios.size());
        JLabel lblAdmins   = new JLabel("Administradores: " + admins);
        JLabel lblClientes = new JLabel("Clientes: " + clientes);

        estilizarStat(lblTotal,    new Color(59, 91, 219));
        estilizarStat(lblAdmins,   new Color(239, 68, 68));
        estilizarStat(lblClientes, new Color(34, 197, 94));

        panelStats.add(lblTotal);
        panelStats.add(lblAdmins);
        panelStats.add(lblClientes);
        panelFooter.add(panelStats, BorderLayout.WEST);

        // Botones derecha — solo visibles para superadmin
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        panelBotones.setBackground(new Color(240, 242, 245));

        JButton btnCambiarRol = crearBoton("Cambiar Rol",      new Color(99, 102, 241));
        JButton btnEliminar   = crearBoton("Eliminar Usuario", new Color(239, 68, 68));

        // Solo el superadmin puede ver estos botones
        boolean esSuperAdmin = Constantes.SUPER_ADMIN_EMAIL
                .equalsIgnoreCase(usuarioActual.getEmail());

        btnCambiarRol.setVisible(esSuperAdmin);
        btnEliminar.setVisible(esSuperAdmin);

        btnCambiarRol.addActionListener(e -> cambiarRol());
        btnEliminar.addActionListener(e   -> eliminarUsuario());

        panelBotones.add(btnCambiarRol);
        panelBotones.add(btnEliminar);
        panelFooter.add(panelBotones, BorderLayout.EAST);

        return panelFooter;
    }

    private void cambiarRol() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un usuario para cambiar su rol.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String emailSeleccionado = (String) modeloTabla.getValueAt(fila, 2);

        // No puede cambiar el rol del superadmin
        if (Constantes.SUPER_ADMIN_EMAIL.equalsIgnoreCase(emailSeleccionado)) {
            JOptionPane.showMessageDialog(this,
                    "No puedes cambiar el rol del superadministrador.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String rolActual = (String) modeloTabla.getValueAt(fila, 3);
        String nuevoRol  = "ADMIN".equalsIgnoreCase(rolActual)
                ? Constantes.ROL_CLIENTE
                : Constantes.ROL_ADMIN;

        String nombre = (String) modeloTabla.getValueAt(fila, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Cambiar el rol de \"" + nombre + "\" a " + nuevoRol + "?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            facade.cambiarRolUsuario(id, nuevoRol);
            cargarTabla();
            JOptionPane.showMessageDialog(this,
                    "Rol actualizado correctamente.",
                    "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Usuario> usuarios = facade.obtenerUsuarios();

        // Lambda — filtra y muestra todos los usuarios
        usuarios.stream()
                .sorted((a, b) -> a.getRol().compareToIgnoreCase(b.getRol()))
                .forEach(u -> modeloTabla.addRow(new Object[]{
                        u.getId(),
                        u.getNombre(),
                        u.getEmail(),
                        u.getRol()
                }));
    }

    private void eliminarUsuario() {
        int fila = tablaUsuarios.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un usuario para eliminar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String emailSeleccionado = (String) modeloTabla.getValueAt(fila, 2);
        if (Constantes.SUPER_ADMIN_EMAIL.equalsIgnoreCase(emailSeleccionado)) {
            JOptionPane.showMessageDialog(this,
                    "No puedes eliminar al superadministrador.",
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String nombre = (String) modeloTabla.getValueAt(fila, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar al usuario \"" + nombre + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modeloTabla.getValueAt(fila, 0);
            facade.eliminarUsuario(id);
            cargarTabla();
            JOptionPane.showMessageDialog(this,
                    "Usuario eliminado correctamente.",
                    "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setBackground(Color.WHITE);
        tabla.setForeground(new Color(30, 30, 30));
        tabla.setGridColor(new Color(230, 230, 230));
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));
        tabla.setRowHeight(38);
        tabla.setSelectionBackground(new Color(99, 102, 241, 60));
        tabla.setSelectionForeground(new Color(30, 30, 30));
        tabla.setShowVerticalLines(false);
        tabla.getTableHeader().setBackground(new Color(245, 245, 245));
        tabla.getTableHeader().setForeground(new Color(100, 100, 100));
        tabla.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        DefaultTableCellRenderer centrado = new DefaultTableCellRenderer();
        centrado.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < tabla.getColumnCount(); i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(centrado);
        }
    }

    private void estilizarStat(JLabel label, Color color) {
        label.setFont(new Font("Arial", Font.BOLD, 13));
        label.setForeground(color);
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }
}