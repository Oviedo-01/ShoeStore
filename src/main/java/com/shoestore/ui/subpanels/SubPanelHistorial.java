package com.shoestore.ui.subpanels;

import com.shoestore.model.ItemCarrito;
import com.shoestore.model.Pedido;
import com.shoestore.model.Usuario;
import com.shoestore.patterns.TiendaFacade;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

public class SubPanelHistorial extends JPanel {

    private final TiendaFacade facade;
    private final Usuario usuario;
    private JPanel panelPedidos;

    public SubPanelHistorial(TiendaFacade facade, Usuario usuario) {
        this.facade   = facade;
        this.usuario  = usuario;
        inicializarUI();
        cargarHistorial();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // Título
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(Color.WHITE);
        panelTitulo.setBorder(new EmptyBorder(16, 32, 16, 32));
        JLabel lblTitulo = new JLabel("📋 Historial de Compras");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 30, 30));
        panelTitulo.add(lblTitulo, BorderLayout.WEST);
        add(panelTitulo, BorderLayout.NORTH);

        // Panel scrolleable
        panelPedidos = new JPanel();
        panelPedidos.setLayout(new BoxLayout(panelPedidos, BoxLayout.Y_AXIS));
        panelPedidos.setBackground(new Color(240, 242, 245));
        panelPedidos.setBorder(new EmptyBorder(16, 32, 16, 32));

        JScrollPane scroll = new JScrollPane(panelPedidos);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(240, 242, 245));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    private void cargarHistorial() {
        panelPedidos.removeAll();

        // Pedidos del usuario — el último primero (LIFO)
        List<Pedido> pedidos = facade.obtenerHistorial(usuario.getId());

        if (pedidos.isEmpty()) {
            JPanel panelVacio = new JPanel(new GridBagLayout());
            panelVacio.setBackground(new Color(240, 242, 245));
            panelVacio.setPreferredSize(new Dimension(0, 200));
            JLabel lbl = new JLabel("No tienes compras realizadas aún");
            lbl.setFont(new Font("Arial", Font.PLAIN, 16));
            lbl.setForeground(new Color(150, 150, 150));
            panelVacio.add(lbl);
            panelPedidos.add(panelVacio);
        } else {
            // Invertimos la lista para mostrar el último primero
            for (int i = pedidos.size() - 1; i >= 0; i--) {
                panelPedidos.add(crearCardPedido(pedidos.get(i)));
                panelPedidos.add(Box.createVerticalStrut(12));
            }
        }

        panelPedidos.revalidate();
        panelPedidos.repaint();
    }

    private JPanel crearCardPedido(Pedido pedido) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        // ── Encabezado del pedido ──────────────────────
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(Color.WHITE);
        panelHeader.setBorder(new EmptyBorder(0, 0, 12, 0));

        JLabel lblTitulo = new JLabel("Compra #" + pedido.getId() + "  —  " + pedido.getFecha());
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 15));
        lblTitulo.setForeground(new Color(30, 30, 30));

        JLabel lblMetodo = new JLabel("Pago: " + pedido.getMetodoPago());
        lblMetodo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblMetodo.setForeground(new Color(120, 120, 120));

        panelHeader.add(lblTitulo, BorderLayout.WEST);
        panelHeader.add(lblMetodo, BorderLayout.EAST);

        // Línea separadora
        JSeparator separador = new JSeparator();
        separador.setForeground(new Color(220, 220, 220));

        card.add(panelHeader, BorderLayout.NORTH);

        // ── Items del pedido ───────────────────────────
        JPanel panelItems = new JPanel();
        panelItems.setLayout(new BoxLayout(panelItems, BoxLayout.Y_AXIS));
        panelItems.setBackground(Color.WHITE);
        panelItems.setBorder(new EmptyBorder(8, 0, 8, 0));
        panelItems.add(separador);
        panelItems.add(Box.createVerticalStrut(8));

        for (ItemCarrito item : pedido.getItems()) {
            panelItems.add(crearFilaItem(item));
            panelItems.add(Box.createVerticalStrut(6));
        }

        card.add(panelItems, BorderLayout.CENTER);

        // ── Total ──────────────────────────────────────
        JPanel panelTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelTotal.setBackground(Color.WHITE);
        panelTotal.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
                new EmptyBorder(10, 0, 0, 0)
        ));

        JLabel lblTotal = new JLabel(
                "TOTAL PAGADO: $" + String.format("%.2f", pedido.getTotal()));
        lblTotal.setFont(new Font("Arial", Font.BOLD, 16));
        lblTotal.setForeground(new Color(34, 197, 94));
        panelTotal.add(lblTotal);
        card.add(panelTotal, BorderLayout.SOUTH);

        return card;
    }

    private JPanel crearFilaItem(ItemCarrito item) {
        JPanel fila = new JPanel(new BorderLayout());
        fila.setBackground(Color.WHITE);
        fila.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(235, 235, 235), 1, true),
                new EmptyBorder(10, 12, 10, 12)
        ));
        fila.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));

        // Imagen
        JLabel lblImagen = new JLabel();
        lblImagen.setPreferredSize(new Dimension(60, 60));
        lblImagen.setBorder(new LineBorder(new Color(230, 230, 230)));
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        cargarImagen(lblImagen, item.getProducto().getImagenRuta());
        fila.add(lblImagen, BorderLayout.WEST);

        // Info
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBackground(Color.WHITE);
        panelInfo.setBorder(new EmptyBorder(4, 14, 4, 14));

        JLabel lblNombre = new JLabel(item.getProducto().getNombre());
        lblNombre.setFont(new Font("Arial", Font.BOLD, 13));
        lblNombre.setForeground(new Color(30, 30, 30));

        JLabel lblCantidad = new JLabel(
                "Cantidad: " + item.getCantidad()
                        + " x $" + String.format("%.2f", item.getProducto().getPrecioFinal()));
        lblCantidad.setFont(new Font("Arial", Font.PLAIN, 12));
        lblCantidad.setForeground(new Color(100, 100, 100));

        panelInfo.add(lblNombre);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblCantidad);
        fila.add(panelInfo, BorderLayout.CENTER);

        // Subtotal
        JLabel lblSubtotal = new JLabel("$" + String.format("%.2f", item.getSubtotal()));
        lblSubtotal.setFont(new Font("Arial", Font.BOLD, 14));
        lblSubtotal.setForeground(new Color(59, 91, 219));
        lblSubtotal.setBorder(new EmptyBorder(0, 0, 0, 8));
        fila.add(lblSubtotal, BorderLayout.EAST);

        return fila;
    }

    private void cargarImagen(JLabel label, String ruta) {
        if (ruta != null && !ruta.isEmpty()) {
            try {
                File archivo = new File(ruta);
                if (archivo.exists()) {
                    Image img = ImageIO.read(archivo)
                            .getScaledInstance(58, 58, Image.SCALE_SMOOTH);
                    label.setIcon(new ImageIcon(img));
                    label.setText("");
                    return;
                }
            } catch (Exception ignored) {}
        }
        label.setText("Sin imagen");
        label.setFont(new Font("Arial", Font.PLAIN, 10));
        label.setForeground(new Color(180, 180, 180));
        label.setOpaque(true);
        label.setBackground(new Color(245, 245, 245));
    }
}