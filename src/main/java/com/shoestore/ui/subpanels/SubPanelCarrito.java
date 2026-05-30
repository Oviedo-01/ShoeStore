package com.shoestore.ui.subpanels;

import com.shoestore.interfaces.MetodoPago;
import com.shoestore.model.ItemCarrito;
import com.shoestore.model.Pedido;
import com.shoestore.model.Usuario;
import com.shoestore.patterns.MetodoPagoEfectivo;
import com.shoestore.patterns.MetodoPagoTarjeta;
import com.shoestore.patterns.MetodoPagoTransferencia;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.panels.PanelTienda;
import com.shoestore.utils.Constantes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

public class SubPanelCarrito extends JPanel {

    private final PanelTienda panelTienda;
    private final TiendaFacade facade;
    private final Usuario usuario;

    private JPanel panelItems;
    private JLabel lblTotal;
    private JComboBox<String> cmbMetodoPago;

    public SubPanelCarrito(PanelTienda panelTienda, TiendaFacade facade, Usuario usuario) {
        this.panelTienda = panelTienda;
        this.facade      = facade;
        this.usuario     = usuario;
        inicializarUI();
        cargarCarrito();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        add(crearPanelTitulo(), BorderLayout.NORTH);

        // Panel scrolleable de items
        panelItems = new JPanel();
        panelItems.setLayout(new BoxLayout(panelItems, BoxLayout.Y_AXIS));
        panelItems.setBackground(new Color(240, 242, 245));
        panelItems.setBorder(new EmptyBorder(12, 32, 12, 32));

        JScrollPane scroll = new JScrollPane(panelItems);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(240, 242, 245));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        add(crearPanelFooter(), BorderLayout.SOUTH);
    }

    // ── Título ─────────────────────────────────────────
    private JPanel crearPanelTitulo() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 32, 16, 32));

        JLabel lblTitulo = new JLabel("🛒 Mi Carrito");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 30, 30));
        panel.add(lblTitulo, BorderLayout.WEST);

        return panel;
    }

    // ── Footer con total y acciones ────────────────────
    private JPanel crearFooter() {
        return crearPanelFooter();
    }

    private JPanel crearPanelFooter() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
                new EmptyBorder(16, 32, 16, 32)
        ));

        // Total izquierda
        lblTotal = new JLabel("Total: $0.00");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 22));
        lblTotal.setForeground(new Color(59, 91, 219));
        panel.add(lblTotal, BorderLayout.WEST);

        // Método de pago + botones derecha
        JPanel panelDerecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        panelDerecha.setBackground(Color.WHITE);

        JLabel lblMetodo = new JLabel("Método de pago:");
        lblMetodo.setFont(new Font("Arial", Font.PLAIN, 13));
        lblMetodo.setForeground(new Color(80, 80, 80));

        cmbMetodoPago = new JComboBox<>(new String[]{
                "Efectivo", "Tarjeta", "Transferencia"
        });
        cmbMetodoPago.setFont(new Font("Arial", Font.PLAIN, 13));
        cmbMetodoPago.setPreferredSize(new Dimension(150, 36));

        JButton btnVaciar    = crearBoton("Vaciar Carrito",   new Color(239, 68, 68));
        JButton btnFinalizar = crearBoton("Finalizar Compra", new Color(34, 197, 94));

        panelDerecha.add(lblMetodo);
        panelDerecha.add(cmbMetodoPago);
        panelDerecha.add(btnVaciar);
        panelDerecha.add(btnFinalizar);
        panel.add(panelDerecha, BorderLayout.EAST);

        btnVaciar.addActionListener(e    -> vaciarCarrito());
        btnFinalizar.addActionListener(e -> finalizarCompra());

        return panel;
    }

    // ── Cards de items ─────────────────────────────────
    private void cargarCarrito() {
        panelItems.removeAll();
        List<ItemCarrito> items = facade.obtenerCarrito();

        if (items.isEmpty()) {
            JPanel panelVacio = new JPanel(new GridBagLayout());
            panelVacio.setBackground(new Color(240, 242, 245));
            panelVacio.setPreferredSize(new Dimension(0, 200));

            JLabel lblVacio = new JLabel("Tu carrito está vacío");
            lblVacio.setFont(new Font("Arial", Font.PLAIN, 16));
            lblVacio.setForeground(new Color(150, 150, 150));
            panelVacio.add(lblVacio);
            panelItems.add(panelVacio);
        } else {
            for (ItemCarrito item : items) {
                panelItems.add(crearCardItem(item));
                panelItems.add(Box.createVerticalStrut(10));
            }
        }

        actualizarTotal();
        panelItems.revalidate();
        panelItems.repaint();
    }

    private JPanel crearCardItem(ItemCarrito item) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        card.setPreferredSize(new Dimension(0, 120));

        // ── Imagen ─────────────────────────────────────
        JLabel lblImagen = new JLabel();
        lblImagen.setPreferredSize(new Dimension(90, 90));
        lblImagen.setBorder(new LineBorder(new Color(230, 230, 230)));
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        cargarImagen(lblImagen, item.getProducto().getImagenRuta());
        card.add(lblImagen, BorderLayout.WEST);

        // ── Info centro ────────────────────────────────
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBackground(Color.WHITE);
        panelInfo.setBorder(new EmptyBorder(4, 16, 4, 16));

        JLabel lblNombre = new JLabel(item.getProducto().getNombre());
        lblNombre.setFont(new Font("Arial", Font.BOLD, 15));
        lblNombre.setForeground(new Color(30, 30, 30));

        JLabel lblCategoria = new JLabel("Categoría: " + item.getProducto().getCategoria());
        lblCategoria.setFont(new Font("Arial", Font.PLAIN, 12));
        lblCategoria.setForeground(new Color(120, 120, 120));

        JLabel lblPrecioUnit = new JLabel(
                "Precio unitario: $" + String.format("%.2f", item.getProducto().getPrecioFinal()));
        lblPrecioUnit.setFont(new Font("Arial", Font.PLAIN, 12));
        lblPrecioUnit.setForeground(new Color(100, 100, 100));

        JLabel lblSubtotal = new JLabel(
                "Subtotal: $" + String.format("%.2f", item.getSubtotal()));
        lblSubtotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblSubtotal.setForeground(new Color(59, 91, 219));

        panelInfo.add(lblNombre);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblCategoria);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblPrecioUnit);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblSubtotal);
        card.add(panelInfo, BorderLayout.CENTER);

        // ── Cantidad + Eliminar derecha ────────────────
        JPanel panelDerecha = new JPanel();
        panelDerecha.setLayout(new BoxLayout(panelDerecha, BoxLayout.Y_AXIS));
        panelDerecha.setBackground(Color.WHITE);
        panelDerecha.setBorder(new EmptyBorder(8, 8, 8, 8));
        panelDerecha.setPreferredSize(new Dimension(140, 0));

        JLabel lblCantidadTxt = new JLabel("Cantidad");
        lblCantidadTxt.setFont(new Font("Arial", Font.PLAIN, 12));
        lblCantidadTxt.setForeground(new Color(100, 100, 100));
        lblCantidadTxt.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Spinner para cantidad
        SpinnerNumberModel spinnerModel = new SpinnerNumberModel(
                item.getCantidad(), 1, item.getProducto().getStock(), 1);
        JSpinner spinnerCantidad = new JSpinner(spinnerModel);
        spinnerCantidad.setFont(new Font("Arial", Font.PLAIN, 13));
        spinnerCantidad.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        spinnerCantidad.setAlignmentX(Component.CENTER_ALIGNMENT);

        JButton btnEliminar = new JButton("Eliminar");
        btnEliminar.setFont(new Font("Arial", Font.BOLD, 12));
        btnEliminar.setBackground(new Color(239, 68, 68));
        btnEliminar.setForeground(Color.WHITE);
        btnEliminar.setFocusPainted(false);
        btnEliminar.setBorderPainted(false);
        btnEliminar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnEliminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnEliminar.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelDerecha.add(Box.createVerticalGlue());
        panelDerecha.add(lblCantidadTxt);
        panelDerecha.add(Box.createVerticalStrut(4));
        panelDerecha.add(spinnerCantidad);
        panelDerecha.add(Box.createVerticalStrut(8));
        panelDerecha.add(btnEliminar);
        panelDerecha.add(Box.createVerticalGlue());
        card.add(panelDerecha, BorderLayout.EAST);

        // Actualiza cantidad al cambiar spinner
        spinnerCantidad.addChangeListener(e -> {
            int nuevaCantidad = (int) spinnerCantidad.getValue();
            item.setCantidad(nuevaCantidad);
            lblSubtotal.setText("Subtotal: $" + String.format("%.2f", item.getSubtotal()));
            actualizarTotal();
        });

        // Eliminar item
        btnEliminar.addActionListener(e -> {
            facade.eliminarDelCarrito(item.getProducto().getId());
            cargarCarrito();
            panelTienda.actualizarContadorCarrito();
        });

        return card;
    }

    // ── Lógica ────────────────────────────────────────
    private void actualizarTotal() {
        lblTotal.setText("Total: $" + String.format("%.2f", facade.totalCarrito()));
    }

    private void vaciarCarrito() {
        if (facade.carritoVacio()) {
            JOptionPane.showMessageDialog(this,
                    "El carrito ya está vacío.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Vaciar todo el carrito?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            facade.vaciarCarrito();
            cargarCarrito();
            panelTienda.actualizarContadorCarrito();
        }
    }

    private void finalizarCompra() {
        if (facade.carritoVacio()) {
            JOptionPane.showMessageDialog(this,
                    "El carrito está vacío.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        MetodoPago metodoPago = switch (cmbMetodoPago.getSelectedIndex()) {
            case 1 -> {
                String numero = JOptionPane.showInputDialog(this,
                        "Ingresa el número de tarjeta (16 dígitos):");
                if (numero == null) yield null;
                yield new MetodoPagoTarjeta(numero);
            }
            case 2 -> {
                String cuenta = JOptionPane.showInputDialog(this,
                        "Ingresa el número de cuenta:");
                if (cuenta == null) yield null;
                yield new MetodoPagoTransferencia(cuenta);
            }
            default -> new MetodoPagoEfectivo();
        };

        if (metodoPago == null) return;

        if (!metodoPago.validar()) {
            JOptionPane.showMessageDialog(this,
                    "Datos de pago inválidos. Verifica e intenta de nuevo.",
                    "Error de pago", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Builder + Strategy juntos en el Facade
        Pedido pedido = facade.realizarPedido(usuario, metodoPago);

        if (pedido != null) {
            JOptionPane.showMessageDialog(this,
                    "✓ Pedido #" + pedido.getId() + " realizado exitosamente.\n"
                            + "Método de pago: " + pedido.getMetodoPago() + "\n"
                            + "Total: $" + String.format("%.2f", pedido.getTotal()),
                    "Compra Exitosa", JOptionPane.INFORMATION_MESSAGE);
            cargarCarrito();
            panelTienda.actualizarContadorCarrito();
            panelTienda.mostrarCatalogo();
        }
    }

    // ── Imagen ─────────────────────────────────────────
    private void cargarImagen(JLabel label, String ruta) {
        String rutaFinal = ruta;
        try {
            File archivo = new File(rutaFinal);
            if (archivo.exists()) {
                Image img = ImageIO.read(archivo)
                        .getScaledInstance(88, 88, Image.SCALE_SMOOTH);
                label.setIcon(new ImageIcon(img));
                label.setText("");
                return;
            }
        } catch (Exception ignored) {}
        label.setText("Sin imagen");
        label.setFont(new Font("Arial", Font.PLAIN, 10));
        label.setForeground(new Color(180, 180, 180));
        label.setOpaque(true);
        label.setBackground(new Color(245, 245, 245));
    }

    // ── Helper botón ───────────────────────────────────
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