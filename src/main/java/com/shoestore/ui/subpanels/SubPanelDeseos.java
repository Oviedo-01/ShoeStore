package com.shoestore.ui.subpanels;

import com.shoestore.model.Producto;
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

public class SubPanelDeseos extends JPanel {

    private final PanelTienda panelTienda;
    private final TiendaFacade facade;
    private JPanel panelCards;

    public SubPanelDeseos(PanelTienda panelTienda, TiendaFacade facade) {
        this.panelTienda = panelTienda;
        this.facade      = facade;
        inicializarUI();
        cargarDeseos();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // Título
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(Color.WHITE);
        panelTitulo.setBorder(new EmptyBorder(16, 32, 16, 32));
        JLabel lblTitulo = new JLabel("❤ Lista de Deseos");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 30, 30));
        panelTitulo.add(lblTitulo, BorderLayout.WEST);
        add(panelTitulo, BorderLayout.NORTH);

        // Cards
        panelCards = new JPanel();
        panelCards.setLayout(new BoxLayout(panelCards, BoxLayout.Y_AXIS));
        panelCards.setBackground(new Color(240, 242, 245));
        panelCards.setBorder(new EmptyBorder(16, 32, 16, 32));

        JScrollPane scroll = new JScrollPane(panelCards);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(240, 242, 245));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);

        // Footer
        JPanel panelFooter = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelFooter.setBackground(Color.WHITE);
        panelFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 220, 220)),
                new EmptyBorder(12, 0, 12, 0)
        ));
        JButton btnVaciar = crearBoton("Vaciar Lista de Deseos", new Color(120, 120, 120));
        btnVaciar.addActionListener(e -> vaciarDeseos());
        panelFooter.add(btnVaciar);
        add(panelFooter, BorderLayout.SOUTH);
    }

    private void cargarDeseos() {
        panelCards.removeAll();

        // obtenerDeseos() ya retorna en orden LIFO (el último agregado primero)
        List<Producto> deseos = facade.obtenerDeseos();

        if (deseos.isEmpty()) {
            JPanel panelVacio = new JPanel(new GridBagLayout());
            panelVacio.setBackground(new Color(240, 242, 245));
            panelVacio.setPreferredSize(new Dimension(0, 200));
            JLabel lbl = new JLabel("Tu lista de deseos está vacía");
            lbl.setFont(new Font("Arial", Font.PLAIN, 16));
            lbl.setForeground(new Color(150, 150, 150));
            panelVacio.add(lbl);
            panelCards.add(panelVacio);
        } else {
            for (Producto p : deseos) {
                panelCards.add(crearCard(p));
                panelCards.add(Box.createVerticalStrut(10));
            }
        }

        panelCards.revalidate();
        panelCards.repaint();
    }

    private JPanel crearCard(Producto producto) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(14, 16, 14, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 120));
        card.setPreferredSize(new Dimension(0, 120));

        // Imagen
        JLabel lblImagen = new JLabel();
        lblImagen.setPreferredSize(new Dimension(90, 90));
        lblImagen.setBorder(new LineBorder(new Color(230, 230, 230)));
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        cargarImagen(lblImagen, producto.getImagenRuta());
        card.add(lblImagen, BorderLayout.WEST);

        // Info
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBackground(Color.WHITE);
        panelInfo.setBorder(new EmptyBorder(4, 16, 4, 16));

        JLabel lblNombre = new JLabel(producto.getNombre());
        lblNombre.setFont(new Font("Arial", Font.BOLD, 15));
        lblNombre.setForeground(new Color(30, 30, 30));

        JLabel lblPrecio = new JLabel("Precio: $" + String.format("%.2f", producto.getPrecioFinal()));
        lblPrecio.setFont(new Font("Arial", Font.BOLD, 14));
        lblPrecio.setForeground(new Color(59, 91, 219));

        JLabel lblCategoria = new JLabel("Categoría: " + producto.getCategoria());
        lblCategoria.setFont(new Font("Arial", Font.PLAIN, 12));
        lblCategoria.setForeground(new Color(120, 120, 120));

        JLabel lblStock = new JLabel("Stock: " + producto.getStock() + " Unidades Disponibles");
        lblStock.setFont(new Font("Arial", Font.PLAIN, 12));
        lblStock.setForeground(new Color(34, 197, 94));

        panelInfo.add(lblNombre);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblPrecio);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblCategoria);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblStock);
        card.add(panelInfo, BorderLayout.CENTER);

        // Botones
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new BoxLayout(panelBotones, BoxLayout.Y_AXIS));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setBorder(new EmptyBorder(8, 8, 8, 8));
        panelBotones.setPreferredSize(new Dimension(140, 0));

        JButton btnCarrito = crearBoton("Al Carrito", new Color(59, 91, 219));
        JButton btnQuitar  = crearBoton("Quitar",     new Color(239, 68, 68));

        btnCarrito.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnQuitar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnCarrito.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnQuitar.setAlignmentX(Component.CENTER_ALIGNMENT);

        panelBotones.add(Box.createVerticalGlue());
        panelBotones.add(btnCarrito);
        panelBotones.add(Box.createVerticalStrut(8));
        panelBotones.add(btnQuitar);
        panelBotones.add(Box.createVerticalGlue());
        card.add(panelBotones, BorderLayout.EAST);

        // Acciones
        btnCarrito.addActionListener(e -> {
            facade.agregarAlCarrito(producto, 1);
            panelTienda.actualizarContadorCarrito();
            JOptionPane.showMessageDialog(this,
                    "\"" + producto.getNombre() + "\" agregado al carrito ✓",
                    "Carrito", JOptionPane.INFORMATION_MESSAGE);
        });

        btnQuitar.addActionListener(e -> {
            // Quita el último de la pila si coincide, o busca y elimina
            facade.obtenerDeseos().stream()
                    .filter(p -> p.getId() == producto.getId())
                    .findFirst()
                    .ifPresent(p -> facade.quitarDeseo());
            cargarDeseos();
        });

        return card;
    }

    private void vaciarDeseos() {
        if (facade.obtenerDeseos().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "La lista de deseos ya está vacía.",
                    "Aviso", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Vaciar toda la lista de deseos?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            while (!facade.obtenerDeseos().isEmpty()) {
                facade.quitarDeseo();
            }
            cargarDeseos();
        }
    }

    private void cargarImagen(JLabel label, String ruta) {
        if (ruta != null && !ruta.isEmpty()) {
            try {
                File archivo = new File(ruta);
                if (archivo.exists()) {
                    Image img = ImageIO.read(archivo)
                            .getScaledInstance(88, 88, Image.SCALE_SMOOTH);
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

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 12, 6, 12));
        return btn;
    }
}