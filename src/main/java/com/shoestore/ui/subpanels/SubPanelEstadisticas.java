package com.shoestore.ui.subpanels;

import com.shoestore.model.Pedido;
import com.shoestore.model.Producto;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.utils.Constantes;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class SubPanelEstadisticas extends JPanel {

    private final TiendaFacade facade;

    public SubPanelEstadisticas(TiendaFacade facade) {
        this.facade = facade;
        inicializarUI();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout());
        setBackground(new Color(240, 242, 245));

        // Título
        JPanel panelTitulo = new JPanel(new BorderLayout());
        panelTitulo.setBackground(Color.WHITE);
        panelTitulo.setBorder(new EmptyBorder(16, 32, 16, 32));
        JLabel lblTitulo = new JLabel("📊 Estadísticas del Negocio");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitulo.setForeground(new Color(30, 30, 30));
        panelTitulo.add(lblTitulo, BorderLayout.WEST);
        add(panelTitulo, BorderLayout.NORTH);

        // Contenido con scroll
        JPanel panelContenido = new JPanel();
        panelContenido.setLayout(new BoxLayout(panelContenido, BoxLayout.Y_AXIS));
        panelContenido.setBackground(new Color(240, 242, 245));
        panelContenido.setBorder(new EmptyBorder(24, 32, 24, 32));

        // Calcular datos con lambdas y streams
        List<Pedido>   pedidos   = facade.obtenerTodosPedidos();
        List<Producto> productos = facade.obtenerTodosProductos();

        double totalVentas    = pedidos.stream()
                .mapToDouble(Pedido::getTotal).sum();
        int totalCompras      = pedidos.size();
        double promedioPedido = totalCompras > 0 ? totalVentas / totalCompras : 0;
        long totalUsuarios    = facade.obtenerUsuarios().size();

        // Producto más vendido
        Map<String, Long> ventasPorProducto = pedidos.stream()
                .flatMap(p -> p.getItems().stream())
                .collect(Collectors.groupingBy(
                        i -> i.getProducto().getNombre(),
                        Collectors.summingLong(i -> i.getCantidad())
                ));

        String productoTopNombre = ventasPorProducto.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Sin datos");

        long productoTopCantidad = ventasPorProducto.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getValue)
                .orElse(0L);

        // Ventas por categoría
        Map<String, Double> ventasPorCategoria = pedidos.stream()
                .flatMap(p -> p.getItems().stream())
                .collect(Collectors.groupingBy(
                        i -> i.getProducto().getCategoria(),
                        Collectors.summingDouble(i -> i.getSubtotal())
                ));

        // Productos con stock bajo (menos de 5)
        List<Producto> stockBajo = productos.stream()
                .filter(p -> p.getStock() < 5)
                .collect(Collectors.toList());

        // ── Tarjetas de resumen ────────────────────────
        panelContenido.add(crearSeccion("Estadísticas Generales"));
        panelContenido.add(Box.createVerticalStrut(12));

        JPanel panelTarjetas = new JPanel(new GridLayout(1, 4, 16, 0));
        panelTarjetas.setBackground(new Color(240, 242, 245));
        panelTarjetas.setMaximumSize(new Dimension(Integer.MAX_VALUE, 100));
        panelTarjetas.setAlignmentX(Component.LEFT_ALIGNMENT);

        panelTarjetas.add(crearTarjeta(
                "Total Ventas",
                "$" + String.format("%.2f", totalVentas),
                new Color(34, 197, 94)));
        panelTarjetas.add(crearTarjeta(
                "Total Compras",
                String.valueOf(totalCompras),
                new Color(59, 91, 219)));
        panelTarjetas.add(crearTarjeta(
                "Promedio por Compra",
                "$" + String.format("%.2f", promedioPedido),
                new Color(234, 179, 8)));
        panelTarjetas.add(crearTarjeta(
                "Total Usuarios",
                String.valueOf(totalUsuarios),
                new Color(99, 102, 241)));

        panelContenido.add(panelTarjetas);
        panelContenido.add(Box.createVerticalStrut(24));

        // ── Producto más vendido ───────────────────────
        panelContenido.add(crearSeccion("Producto Más Vendido"));
        panelContenido.add(Box.createVerticalStrut(12));

        JPanel panelTop = new JPanel(new BorderLayout());
        panelTop.setBackground(Color.WHITE);
        panelTop.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(16, 20, 16, 20)
        ));
        panelTop.setMaximumSize(new Dimension(Integer.MAX_VALUE, 70));
        panelTop.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblTop = new JLabel("#1  " + productoTopNombre);
        lblTop.setFont(new Font("Arial", Font.BOLD, 15));
        lblTop.setForeground(new Color(30, 30, 30));

        JLabel lblTopCantidad = new JLabel(
                productoTopCantidad + " unidades vendidas");
        lblTopCantidad.setFont(new Font("Arial", Font.PLAIN, 13));
        lblTopCantidad.setForeground(new Color(34, 197, 94));

        panelTop.add(lblTop,         BorderLayout.WEST);
        panelTop.add(lblTopCantidad, BorderLayout.EAST);
        panelContenido.add(panelTop);
        panelContenido.add(Box.createVerticalStrut(24));

        // ── Ventas por categoría ───────────────────────
        panelContenido.add(crearSeccion("Ventas por Categoría"));
        panelContenido.add(Box.createVerticalStrut(12));

        String[] categorias = {Constantes.CAT_ZAPATOS, Constantes.CAT_ROPA};
        for (String cat : categorias) {
            double ventasCat = ventasPorCategoria.getOrDefault(cat, 0.0);

            // Unidades vendidas por categoría con lambda
            long unidadesCat = pedidos.stream()
                    .flatMap(p -> p.getItems().stream())
                    .filter(i -> i.getProducto().getCategoria().equalsIgnoreCase(cat))
                    .mapToLong(i -> i.getCantidad())
                    .sum();

            JPanel panelCat = new JPanel(new BorderLayout());
            panelCat.setBackground(Color.WHITE);
            panelCat.setBorder(BorderFactory.createCompoundBorder(
                    new LineBorder(new Color(220, 220, 220), 1, true),
                    new EmptyBorder(14, 20, 14, 20)
            ));
            panelCat.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
            panelCat.setAlignmentX(Component.LEFT_ALIGNMENT);

            JLabel lblCat = new JLabel(cat);
            lblCat.setFont(new Font("Arial", Font.BOLD, 14));
            lblCat.setForeground(new Color(30, 30, 30));

            JLabel lblVentasCat = new JLabel(
                    unidadesCat + " unidades  —  $"
                            + String.format("%.2f", ventasCat));
            lblVentasCat.setFont(new Font("Arial", Font.PLAIN, 13));
            lblVentasCat.setForeground(new Color(100, 100, 100));

            panelCat.add(lblCat,       BorderLayout.WEST);
            panelCat.add(lblVentasCat, BorderLayout.EAST);
            panelContenido.add(panelCat);
            panelContenido.add(Box.createVerticalStrut(8));
        }

        panelContenido.add(Box.createVerticalStrut(16));

        // ── Alerta stock bajo ──────────────────────────
        panelContenido.add(crearSeccion("⚠ Alerta de Inventario (Stock < 5)"));
        panelContenido.add(Box.createVerticalStrut(12));

        if (stockBajo.isEmpty()) {
            JLabel lblSinAlerta = new JLabel("Todos los productos tienen stock suficiente ✓");
            lblSinAlerta.setFont(new Font("Arial", Font.PLAIN, 13));
            lblSinAlerta.setForeground(new Color(34, 197, 94));
            lblSinAlerta.setAlignmentX(Component.LEFT_ALIGNMENT);
            panelContenido.add(lblSinAlerta);
        } else {
            for (Producto p : stockBajo) {
                JPanel panelAlerta = new JPanel(new BorderLayout());
                panelAlerta.setBackground(new Color(255, 245, 245));
                panelAlerta.setBorder(BorderFactory.createCompoundBorder(
                        new LineBorder(new Color(239, 68, 68), 1, true),
                        new EmptyBorder(12, 20, 12, 20)
                ));
                panelAlerta.setMaximumSize(new Dimension(Integer.MAX_VALUE, 54));
                panelAlerta.setAlignmentX(Component.LEFT_ALIGNMENT);

                JLabel lblNombre = new JLabel(p.getNombre()
                        + " — " + p.getCategoria());
                lblNombre.setFont(new Font("Arial", Font.BOLD, 13));
                lblNombre.setForeground(new Color(30, 30, 30));

                JLabel lblStock = new JLabel(
                        p.getStock() == 0
                                ? "⚠ Agotado"
                                : "Stock: " + p.getStock() + " unidades");
                lblStock.setFont(new Font("Arial", Font.BOLD, 13));
                lblStock.setForeground(new Color(239, 68, 68));

                panelAlerta.add(lblNombre, BorderLayout.WEST);
                panelAlerta.add(lblStock,  BorderLayout.EAST);
                panelContenido.add(panelAlerta);
                panelContenido.add(Box.createVerticalStrut(8));
            }
        }

        JScrollPane scroll = new JScrollPane(panelContenido);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(new Color(240, 242, 245));
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
    }

    // ── Helpers ────────────────────────────────────────
    private JLabel crearSeccion(String titulo) {
        JLabel lbl = new JLabel(titulo);
        lbl.setFont(new Font("Arial", Font.BOLD, 16));
        lbl.setForeground(new Color(30, 30, 30));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JPanel crearTarjeta(String titulo, String valor, Color color) {
        JPanel tarjeta = new JPanel(new BorderLayout());
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(color, 2, true),
                new EmptyBorder(16, 20, 16, 20)
        ));

        JLabel lblTitulo = new JLabel(titulo);
        lblTitulo.setFont(new Font("Arial", Font.PLAIN, 12));
        lblTitulo.setForeground(new Color(120, 120, 120));
        lblTitulo.setHorizontalAlignment(JLabel.CENTER);

        JLabel lblValor = new JLabel(valor);
        lblValor.setFont(new Font("Arial", Font.BOLD, 22));
        lblValor.setForeground(color);
        lblValor.setHorizontalAlignment(JLabel.CENTER);

        tarjeta.add(lblTitulo, BorderLayout.NORTH);
        tarjeta.add(lblValor,  BorderLayout.CENTER);

        return tarjeta;
    }
}