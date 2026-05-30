package com.shoestore.ui.subpanels;

import com.shoestore.model.Producto;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.panels.PanelTienda;
import com.shoestore.utils.Constantes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;
import javax.imageio.ImageIO;

public class SubPanelCatalogo extends JPanel {

    private final PanelTienda panelTienda;
    private final TiendaFacade facade;

    private JPanel panelCards;
    private JTextField txtBuscar;
    private JComboBox<String> cmbCategoria;
    private List<Producto> productosActuales;

    public SubPanelCatalogo(PanelTienda panelTienda, TiendaFacade facade) {
        this.panelTienda = panelTienda;
        this.facade      = facade;
        inicializarUI();
        cargarProductos(facade.obtenerTodosProductos());
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        add(crearPanelFiltros(), BorderLayout.NORTH);

        // Panel de cards con scroll
        panelCards = new JPanel();
        panelCards.setLayout(new BoxLayout(panelCards, BoxLayout.Y_AXIS));
        panelCards.setBackground(new Color(240, 242, 245));
        panelCards.setBorder(new EmptyBorder(16, 32, 16, 32));

        JScrollPane scroll = new JScrollPane(panelCards);
        scroll.setBackground(new Color(240, 242, 245));
        scroll.getViewport().setBackground(new Color(240, 242, 245));
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    // ── Panel de filtros ───────────────────────────────
    private JPanel crearPanelFiltros() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(new EmptyBorder(16, 32, 16, 32));

        JLabel lblTitulo = new JLabel("Catálogo de Productos");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 30, 30));
        panel.add(lblTitulo, BorderLayout.NORTH);

        JPanel panelFiltros = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 8));
        panelFiltros.setBackground(Color.WHITE);

        JLabel lblBuscar = new JLabel("Buscar:");
        lblBuscar.setFont(new Font("Arial", Font.PLAIN, 13));
        lblBuscar.setForeground(new Color(80, 80, 80));

        txtBuscar = new JTextField(22);
        estilizarCampo(txtBuscar);

        JLabel lblCategoria = new JLabel("Categoría:");
        lblCategoria.setFont(new Font("Arial", Font.PLAIN, 13));
        lblCategoria.setForeground(new Color(80, 80, 80));

        cmbCategoria = new JComboBox<>(new String[]{
                "Todas",
                Constantes.CAT_ZAPATOS,
                Constantes.CAT_ROPA
        });
        estilizarCombo(cmbCategoria);

        JButton btnBuscar  = crearBoton("Buscar", new Color(59, 91, 219));
        JButton btnLimpiar = crearBoton("Limpiar", new Color(120, 120, 120));

        panelFiltros.add(lblBuscar);
        panelFiltros.add(txtBuscar);
        panelFiltros.add(lblCategoria);
        panelFiltros.add(cmbCategoria);
        panelFiltros.add(btnBuscar);
        panelFiltros.add(btnLimpiar);
        panel.add(panelFiltros, BorderLayout.SOUTH);

        btnBuscar.addActionListener(e -> filtrar());
        btnLimpiar.addActionListener(e -> limpiarFiltros());
        txtBuscar.addActionListener(e -> filtrar());

        return panel;
    }

    // ── Cards de productos ─────────────────────────────
    private void cargarProductos(List<Producto> productos) {
        this.productosActuales = productos;
        panelCards.removeAll();

        if (productos.isEmpty()) {
            JLabel lblVacio = new JLabel("No se encontraron productos.");
            lblVacio.setFont(new Font("Arial", Font.PLAIN, 15));
            lblVacio.setForeground(new Color(150, 150, 150));
            lblVacio.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelCards.add(Box.createVerticalStrut(40));
            panelCards.add(lblVacio);
        } else {
            for (int i = 0; i < productos.size(); i++) {
                panelCards.add(crearCard(productos.get(i), i));
                panelCards.add(Box.createVerticalStrut(12));
            }
        }

        panelCards.revalidate();
        panelCards.repaint();
    }

    private JPanel crearCard(Producto producto, int indice) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, 160));
        card.setPreferredSize(new Dimension(0, 160));

        // ── Imagen izquierda ───────────────────────────
        JLabel lblImagen = new JLabel();
        lblImagen.setPreferredSize(new Dimension(130, 128));
        lblImagen.setBorder(new LineBorder(new Color(230, 230, 230), 1));
        lblImagen.setHorizontalAlignment(JLabel.CENTER);
        cargarImagen(lblImagen, producto.getImagenRuta());
        card.add(lblImagen, BorderLayout.WEST);

        // ── Info centro ────────────────────────────────
        JPanel panelInfo = new JPanel();
        panelInfo.setLayout(new BoxLayout(panelInfo, BoxLayout.Y_AXIS));
        panelInfo.setBackground(Color.WHITE);
        panelInfo.setBorder(new EmptyBorder(4, 20, 4, 20));

        JLabel lblNombre = new JLabel(producto.getNombre());
        lblNombre.setFont(new Font("Arial", Font.BOLD, 17));
        lblNombre.setForeground(new Color(30, 30, 30));

        JPanel panelPrecio = new JPanel();
        panelPrecio.setLayout(new BoxLayout(panelPrecio, BoxLayout.Y_AXIS));
        panelPrecio.setBackground(Color.WHITE);

        if (producto.tienePromocion()) {
            String tipo = producto.getTipoPromocion() != null
                    ? producto.getTipoPromocion() : "";

            if ("2X1".equals(tipo)) {
                JLabel lblPrecio = new JLabel(
                        "$" + String.format("%.2f", producto.getPrecio()));
                lblPrecio.setFont(new Font("Arial", Font.BOLD, 16));
                lblPrecio.setForeground(new Color(59, 91, 219));

                JLabel lblEtiqueta = new JLabel("🛍 Lleva 2, paga 1");
                lblEtiqueta.setFont(new Font("Arial", Font.BOLD, 12));
                lblEtiqueta.setForeground(new Color(34, 197, 94));

                panelPrecio.add(lblPrecio);
                panelPrecio.add(lblEtiqueta);

            } else {
                JLabel lblPrecioAnterior = new JLabel(
                        "Antes: $" + String.format("%.2f", producto.getPrecio()));
                lblPrecioAnterior.setFont(new Font("Arial", Font.PLAIN, 12));
                lblPrecioAnterior.setForeground(new Color(180, 180, 180));

                JLabel lblPrecioActual = new JLabel(
                        "Ahora: $" + String.format("%.2f", producto.getPrecioFinal()));
                lblPrecioActual.setFont(new Font("Arial", Font.BOLD, 16));
                lblPrecioActual.setForeground(new Color(239, 68, 68));

                String etiqueta = switch (tipo) {
                    case "PORCENTAJE" -> "🏷 " + (int) producto.getDescuento() + "% OFF";
                    case "PRECIO_FIJO" -> "🏷 Descuento especial";
                    default -> "";
                };

                JLabel lblEtiqueta = new JLabel(etiqueta);
                lblEtiqueta.setFont(new Font("Arial", Font.BOLD, 12));
                lblEtiqueta.setForeground(new Color(34, 197, 94));

                panelPrecio.add(lblPrecioAnterior);
                panelPrecio.add(lblPrecioActual);
                panelPrecio.add(lblEtiqueta);
            }
        } else {
            JLabel lblPrecio = new JLabel(
                    "$" + String.format("%.2f", producto.getPrecio()));
            lblPrecio.setFont(new Font("Arial", Font.BOLD, 16));
            lblPrecio.setForeground(new Color(59, 91, 219));
            panelPrecio.add(lblPrecio);
        }

        JLabel lblCategoria = new JLabel("Categoría: " + producto.getCategoria());
        lblCategoria.setFont(new Font("Arial", Font.PLAIN, 12));
        lblCategoria.setForeground(new Color(120, 120, 120));

        JLabel lblDesc = new JLabel(producto.getDescripcion());
        lblDesc.setFont(new Font("Arial", Font.PLAIN, 12));
        lblDesc.setForeground(new Color(100, 100, 100));

        JLabel lblStock;
        if (producto.getStock() > 0) {
            lblStock = new JLabel("Stock: " + producto.getStock() + " Unidades");
            lblStock.setForeground(new Color(34, 197, 94));
        } else {
            lblStock = new JLabel("⚠ Producto agotado");
            lblStock.setForeground(new Color(239, 68, 68));
        }
        lblStock.setFont(new Font("Arial", Font.PLAIN, 12));

        panelInfo.add(lblNombre);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(panelPrecio);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblCategoria);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblDesc);
        panelInfo.add(Box.createVerticalStrut(4));
        panelInfo.add(lblStock);
        card.add(panelInfo, BorderLayout.CENTER);

        // Botones derecha
        JPanel panelBotones = new JPanel();
        panelBotones.setLayout(new BoxLayout(panelBotones, BoxLayout.Y_AXIS));
        panelBotones.setBackground(Color.WHITE);
        panelBotones.setBorder(new EmptyBorder(8, 8, 8, 8));
        panelBotones.setPreferredSize(new Dimension(160, 0));

        JButton btnDeseos   = crearBotonCard("❤ Agregar a Deseos", new Color(234, 179, 8));
        JButton btnDetalles = crearBotonCard("Ver Detalles",        new Color(200, 200, 200));
        btnDetalles.setForeground(new Color(80, 80, 80));

        btnDeseos.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnDetalles.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));

        panelBotones.add(Box.createVerticalGlue());

        if (producto.getStock() > 0) {
            JButton btnCarrito = crearBotonCard("🛒 Agregar al Carrito", new Color(59, 91, 219));
            btnCarrito.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
            btnCarrito.addActionListener(e -> agregarAlCarrito(producto)); // aquí dentro
            panelBotones.add(btnCarrito);
            panelBotones.add(Box.createVerticalStrut(8));
        } else {
            JLabel lblAgotado = new JLabel("⚠ Agotado");
            lblAgotado.setFont(new Font("Arial", Font.BOLD, 12));
            lblAgotado.setForeground(new Color(239, 68, 68));
            lblAgotado.setAlignmentX(Component.CENTER_ALIGNMENT);
            panelBotones.add(lblAgotado);
            panelBotones.add(Box.createVerticalStrut(8));
        }

        panelBotones.add(btnDeseos);
        panelBotones.add(Box.createVerticalStrut(8));
        panelBotones.add(btnDetalles);
        panelBotones.add(Box.createVerticalGlue());

        card.add(panelBotones, BorderLayout.EAST);

        btnDeseos.addActionListener(e   -> agregarADeseos(producto));
        btnDetalles.addActionListener(e -> verDetalles(indice));

        return card;
    }

    // ── Filtros con lambdas ────────────────────────────
    private void filtrar() {
        String texto     = txtBuscar.getText().trim();
        String categoria = (String) cmbCategoria.getSelectedItem();

        List<Producto> resultado = facade.filtrarProductos(p -> {
            boolean coincideNombre = texto.isEmpty() ||
                    p.getNombre().toLowerCase().contains(texto.toLowerCase());
            boolean coincideCategoria = "Todas".equals(categoria) ||
                    p.getCategoria().equalsIgnoreCase(categoria);
            return coincideNombre && coincideCategoria; // quitamos el && p.getStock() > 0
        });

        cargarProductos(resultado);
    }

    private void limpiarFiltros() {
        txtBuscar.setText("");
        cmbCategoria.setSelectedIndex(0);
        cargarProductos(facade.obtenerTodosProductos());
    }

    // ── Acciones ───────────────────────────────────────
    private void agregarAlCarrito(Producto producto) {
        String input = JOptionPane.showInputDialog(this,
                "¿Cuántas unidades de \"" + producto.getNombre() + "\"?", "1");
        if (input == null) return;
        try {
            int cantidad = Integer.parseInt(input.trim());
            if (cantidad <= 0) throw new NumberFormatException();
            if (cantidad > producto.getStock()) {
                JOptionPane.showMessageDialog(this,
                        "Stock insuficiente. Disponible: " + producto.getStock(),
                        "Error", JOptionPane.WARNING_MESSAGE);
                return;
            }
            facade.agregarAlCarrito(producto, cantidad);
            panelTienda.actualizarContadorCarrito();
            JOptionPane.showMessageDialog(this,
                    "\"" + producto.getNombre() + "\" agregado al carrito ✓",
                    "Carrito", JOptionPane.INFORMATION_MESSAGE);
            // Refresca el catálogo para reflejar cambios de stock
            cargarProductos(facade.productosConStock());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Cantidad inválida.",
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void agregarADeseos(Producto producto) {
        facade.agregarDeseo(producto);
        JOptionPane.showMessageDialog(this,
                "\"" + producto.getNombre() + "\" agregado a deseos ❤",
                "Deseos", JOptionPane.INFORMATION_MESSAGE);
    }

    private void verDetalles(int indice) {
        if (productosActuales == null || productosActuales.isEmpty()) return;

        // Modal de detalles con navegación anterior/siguiente
        JDialog dialogo = new JDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Detalles del Producto", true);
        dialogo.setSize(680, 440);
        dialogo.setLocationRelativeTo(this);
        dialogo.setResizable(false);

        final int[] idx = {indice};

        JPanel contenido = new JPanel(new BorderLayout());
        contenido.setBackground(Color.WHITE);
        contenido.setBorder(new EmptyBorder(20, 24, 20, 24));

        // Imagen
        JLabel lblImg = new JLabel();
        lblImg.setPreferredSize(new Dimension(200, 200));
        lblImg.setBorder(new LineBorder(new Color(220, 220, 220)));
        lblImg.setHorizontalAlignment(JLabel.CENTER);

        // Info
        JLabel lblNombre = new JLabel();
        lblNombre.setFont(new Font("Arial", Font.BOLD, 20));

        JLabel lblPrecio = new JLabel();
        lblPrecio.setFont(new Font("Arial", Font.BOLD, 16));
        lblPrecio.setForeground(new Color(59, 91, 219));

        JLabel lblCat = new JLabel();
        lblCat.setFont(new Font("Arial", Font.PLAIN, 13));
        lblCat.setForeground(new Color(100, 100, 100));

        JLabel lblDisp = new JLabel();
        lblDisp.setFont(new Font("Arial", Font.PLAIN, 13));

        JTextArea txtDesc = new JTextArea();
        txtDesc.setFont(new Font("Arial", Font.PLAIN, 13));
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setEditable(false);
        txtDesc.setBackground(new Color(245, 245, 245));
        txtDesc.setBorder(new EmptyBorder(8, 8, 8, 8));

        JScrollPane scrollDesc = new JScrollPane(txtDesc);
        scrollDesc.setPreferredSize(new Dimension(320, 120));
        scrollDesc.setBorder(new LineBorder(new Color(220, 220, 220)));

        // Actualiza el modal con el producto actual
        Runnable actualizarModal = () -> {
            Producto p = productosActuales.get(idx[0]);
            cargarImagen(lblImg, p.getImagenRuta());
            lblNombre.setText(p.getNombre());
            lblPrecio.setText(String.format("Precio: $%.2f", p.getPrecioFinal()));
            lblCat.setText("Categoría: " + p.getCategoria());
            lblDisp.setText("Disponibles: " + p.getStock() + " unidades");
            txtDesc.setText(p.getDescripcion());
        };
        actualizarModal.run();

        // Panel izquierdo — imagen + navegación
        JPanel panelIzq = new JPanel(new BorderLayout());
        panelIzq.setBackground(Color.WHITE);
        panelIzq.add(lblImg, BorderLayout.CENTER);

        JPanel panelNav = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 4));
        panelNav.setBackground(Color.WHITE);
        JButton btnAnterior = crearBoton("Anterior", new Color(180, 180, 180));
        JButton btnSiguiente = crearBoton("Siguiente", new Color(180, 180, 180));
        btnAnterior.setForeground(new Color(60, 60, 60));
        btnSiguiente.setForeground(new Color(60, 60, 60));
        panelNav.add(btnAnterior);
        panelNav.add(btnSiguiente);
        panelIzq.add(panelNav, BorderLayout.SOUTH);

        // Panel derecho — info
        JPanel panelDer = new JPanel();
        panelDer.setLayout(new BoxLayout(panelDer, BoxLayout.Y_AXIS));
        panelDer.setBackground(Color.WHITE);
        panelDer.setBorder(new EmptyBorder(0, 24, 0, 0));
        panelDer.add(lblNombre);
        panelDer.add(Box.createVerticalStrut(8));
        panelDer.add(lblPrecio);
        panelDer.add(Box.createVerticalStrut(6));
        panelDer.add(lblCat);
        panelDer.add(Box.createVerticalStrut(6));
        panelDer.add(lblDisp);
        panelDer.add(Box.createVerticalStrut(10));
        JLabel lblDescLabel = new JLabel("Descripción:");
        lblDescLabel.setFont(new Font("Arial", Font.BOLD, 13));
        panelDer.add(lblDescLabel);
        panelDer.add(Box.createVerticalStrut(4));
        panelDer.add(scrollDesc);

        contenido.add(panelIzq, BorderLayout.WEST);
        contenido.add(panelDer, BorderLayout.CENTER);

        // Botón cerrar
        JPanel panelCerrar = new JPanel(new FlowLayout(FlowLayout.CENTER));
        panelCerrar.setBackground(Color.WHITE);
        JButton btnCerrar = crearBoton("Cerrar", new Color(200, 200, 200));
        btnCerrar.setForeground(new Color(60, 60, 60));
        panelCerrar.add(btnCerrar);
        contenido.add(panelCerrar, BorderLayout.SOUTH);

        // Navegación
        btnAnterior.addActionListener(e -> {
            if (idx[0] > 0) { idx[0]--; actualizarModal.run(); }
        });
        btnSiguiente.addActionListener(e -> {
            if (idx[0] < productosActuales.size() - 1) { idx[0]++; actualizarModal.run(); }
        });
        btnCerrar.addActionListener(e -> dialogo.dispose());

        dialogo.setContentPane(contenido);
        dialogo.setVisible(true);
    }

    // ── Carga imagen desde ruta o muestra placeholder ──
    private void cargarImagen(JLabel label, String ruta) {
        if (ruta != null && !ruta.isEmpty()) {
            try {
                // Normaliza las barras para Windows
                String rutaNormalizada = ruta.replace("\\", "/");
                File archivo = new File(rutaNormalizada);
                System.out.println("Intentando cargar: " + archivo.getAbsolutePath());
                System.out.println("Existe: " + archivo.exists());
                if (archivo.exists()) {
                    Image img = ImageIO.read(archivo)
                            .getScaledInstance(128, 128, Image.SCALE_SMOOTH);
                    label.setIcon(new ImageIcon(img));
                    label.setText("");
                    return;
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        label.setText("Sin imagen");
        label.setFont(new Font("Arial", Font.PLAIN, 11));
        label.setForeground(new Color(180, 180, 180));
        label.setOpaque(true);
        label.setBackground(new Color(245, 245, 245));
    }

    // ── Helpers de estilo ──────────────────────────────
    private void estilizarCampo(JTextField field) {
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 32));
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setBackground(Color.WHITE);
        field.setForeground(new Color(30, 30, 30));
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200)),
                new EmptyBorder(4, 10, 4, 10)
        ));
    }

    private void estilizarCombo(JComboBox<String> combo) {
        combo.setFont(new Font("Arial", Font.PLAIN, 13));
        combo.setBackground(Color.WHITE);
        combo.setPreferredSize(new Dimension(130, 32));
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(6, 14, 6, 14));
        return btn;
    }

    private JButton crearBotonCard(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.PLAIN, 12));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(Component.CENTER_ALIGNMENT);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        return btn;
    }
}