package com.shoestore.ui.subpanels;

import com.shoestore.model.Producto;
import com.shoestore.patterns.TiendaFacade;
import com.shoestore.ui.panels.PanelAdmin;
import com.shoestore.utils.Constantes;
import com.shoestore.utils.Validaciones;
import java.awt.FileDialog;
import java.awt.Frame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.io.File;
import java.util.List;

public class SubPanelGestionProductos extends JPanel {

    private final PanelAdmin panelAdmin;
    private final TiendaFacade facade;

    private JTable tablaProductos;
    private DefaultTableModel modeloTabla;

    // Campos del formulario
    private JTextField txtId;
    private JTextField txtNombre;
    private JTextField txtPrecio;
    private JTextField txtStock;
    private JComboBox<String> cmbCategoria;
    private JTextArea txtDescripcion;
    private JTextField txtImagenRuta;

    public SubPanelGestionProductos(PanelAdmin panelAdmin, TiendaFacade facade) {
        this.panelAdmin = panelAdmin;
        this.facade     = facade;
        inicializarUI();
        cargarTabla();
    }

    private void inicializarUI() {
        setLayout(new BorderLayout(16, 0));
        setBackground(new Color(240, 242, 245));
        setBorder(new EmptyBorder(24, 32, 24, 32));

        add(crearPanelFormulario(), BorderLayout.WEST);
        add(crearPanelTabla(),     BorderLayout.CENTER);
    }

    // ── Formulario izquierda ───────────────────────────
    private JPanel crearPanelFormulario() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(20, 20, 20, 20)
        ));
        panel.setPreferredSize(new Dimension(300, 0));

        JLabel lblTitulo = new JLabel("Datos del Producto");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(30, 30, 30));
        lblTitulo.setAlignmentX(Component.LEFT_ALIGNMENT);

        // ID (solo lectura)
        txtId = crearCampo();
        txtId.setEditable(false);
        txtId.setBackground(new Color(240, 240, 240));

        txtNombre      = crearCampo();
        txtPrecio      = crearCampo();
        txtStock       = crearCampo();

        cmbCategoria = new JComboBox<>(new String[]{
                Constantes.CAT_ZAPATOS,
                Constantes.CAT_ROPA
        });
        cmbCategoria.setFont(new Font("Arial", Font.PLAIN, 13));
        cmbCategoria.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        cmbCategoria.setAlignmentX(Component.LEFT_ALIGNMENT);

        txtDescripcion = new JTextArea(3, 0);
        txtDescripcion.setFont(new Font("Arial", Font.PLAIN, 13));
        txtDescripcion.setLineWrap(true);
        txtDescripcion.setWrapStyleWord(true);
        txtDescripcion.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200)),
                new EmptyBorder(6, 8, 6, 8)
        ));
        JScrollPane scrollDesc = new JScrollPane(txtDescripcion);
        scrollDesc.setMaximumSize(new Dimension(Integer.MAX_VALUE, 80));
        scrollDesc.setAlignmentX(Component.LEFT_ALIGNMENT);
        scrollDesc.setBorder(null);

        // Campo imagen con botón explorador
        txtImagenRuta = crearCampo();
        txtImagenRuta.setEditable(false);
        JButton btnExaminar = crearBoton("📁 Examinar", new Color(99, 102, 241));
        btnExaminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        btnExaminar.addActionListener(e -> seleccionarImagen());

        // Botones de acción
        JButton btnAgregar   = crearBoton("Agregar Producto",   new Color(34, 197, 94));
        JButton btnEditar    = crearBoton("Editar Producto",    new Color(99, 102, 241));
        JButton btnEliminar  = crearBoton("Eliminar Producto",  new Color(239, 68, 68));
        JButton btnLimpiar   = crearBoton("Limpiar",            new Color(150, 150, 150));
        JButton btnDescuento = crearBoton("Aplicar Descuento %", new Color(234, 179, 8));
        btnDescuento.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        btnAgregar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnEditar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnEliminar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btnLimpiar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));

        // Ensamblar
        panel.add(lblTitulo);
        panel.add(Box.createVerticalStrut(16));
        panel.add(crearLabel("ID (automático)"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtId);
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearLabel("Nombre *"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtNombre);
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearLabel("Precio *"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtPrecio);
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearLabel("Stock *"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtStock);
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearLabel("Categoría *"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(cmbCategoria);
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearLabel("Descripción"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(scrollDesc);
        panel.add(Box.createVerticalStrut(10));
        panel.add(crearLabel("Imagen"));
        panel.add(Box.createVerticalStrut(4));
        panel.add(txtImagenRuta);
        panel.add(Box.createVerticalStrut(4));
        panel.add(btnExaminar);
        panel.add(Box.createVerticalStrut(16));
        panel.add(btnAgregar);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnEditar);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnEliminar);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnLimpiar);
        panel.add(Box.createVerticalStrut(6));
        panel.add(btnDescuento);

        // Acciones
        btnAgregar.addActionListener(e  -> agregarProducto());
        btnEditar.addActionListener(e   -> editarProducto());
        btnEliminar.addActionListener(e -> eliminarProducto());
        btnLimpiar.addActionListener(e  -> limpiarFormulario());
        btnDescuento.addActionListener(e -> aplicarDescuento());

        return panel;
    }

    // ── Tabla derecha ──────────────────────────────────
    private JPanel crearPanelTabla() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(220, 220, 220), 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));

        JLabel lblTitulo = new JLabel("Productos registrados");
        lblTitulo.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitulo.setForeground(new Color(30, 30, 30));
        lblTitulo.setBorder(new EmptyBorder(0, 0, 12, 0));
        panel.add(lblTitulo, BorderLayout.NORTH);

        String[] columnas = {"ID", "Nombre", "Precio", "Stock", "Categoría", "Promoción"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            @Override
            public boolean isCellEditable(int row, int col) { return false; }
        };

        tablaProductos = new JTable(modeloTabla);
        estilizarTabla(tablaProductos);

        // Al seleccionar fila carga datos en formulario
        tablaProductos.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) cargarEnFormulario();
        });

        JScrollPane scroll = new JScrollPane(tablaProductos);
        scroll.setBorder(null);
        scroll.getViewport().setBackground(Color.WHITE);
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ── Cargar tabla ───────────────────────────────────
    private void cargarTabla() {
        modeloTabla.setRowCount(0);
        List<Producto> productos = facade.obtenerProductos();
        for (Producto p : productos) {
            modeloTabla.addRow(new Object[]{
                    p.getId(),
                    p.getNombre(),
                    String.format("$%.2f", p.getPrecio()),
                    p.getStock(),
                    p.getCategoria(),
                    !p.tienePromocion() ? "No" :
                            "2X1".equals(p.getTipoPromocion()) ? "2x1 (lleva 2, paga 1)" :
                            "PORCENTAJE".equals(p.getTipoPromocion()) ? "Sí (" + (int)p.getDescuento() + "% OFF)" :
                            "PRECIO_FIJO".equals(p.getTipoPromocion()) ? "Sí (precio especial)" : "Sí"
            });
        }
    }

    // ── Cargar producto seleccionado en formulario ─────
    private void cargarEnFormulario() {
        int fila = tablaProductos.getSelectedRow();
        if (fila == -1) return;

        int id = (int) modeloTabla.getValueAt(fila, 0);
        Producto p = facade.obtenerProductos().stream()
                .filter(prod -> prod.getId() == id)
                .findFirst().orElse(null);

        if (p == null) return;

        txtId.setText(String.valueOf(p.getId()));
        txtNombre.setText(p.getNombre());
        txtPrecio.setText(String.valueOf(p.getPrecio()));
        txtStock.setText(String.valueOf(p.getStock()));
        txtDescripcion.setText(p.getDescripcion());
        txtImagenRuta.setText(p.getImagenRuta() != null ? p.getImagenRuta() : "");
        cmbCategoria.setSelectedItem(p.getCategoria());
    }

    // ── Acciones CRUD ──────────────────────────────────
    private void agregarProducto() {
        if (!validarFormulario()) return;

        // Verifica que no exista un producto con el mismo nombre
        boolean nombreDuplicado = facade.obtenerProductos().stream()
                .anyMatch(p -> p.getNombre().equalsIgnoreCase(txtNombre.getText().trim()));

        if (nombreDuplicado) {
            JOptionPane.showMessageDialog(this,
                    "Ya existe un producto con ese nombre.\n"
                            + "Si deseas modificarlo, selecciónalo y usa 'Editar Producto'.",
                    "Nombre duplicado", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Producto p = new Producto(
                0, // ID lo asigna ProductoService automáticamente
                txtNombre.getText().trim(),
                Double.parseDouble(txtPrecio.getText().trim()),
                (String) cmbCategoria.getSelectedItem(),
                Integer.parseInt(txtStock.getText().trim()),
                txtDescripcion.getText().trim()
        );
        p.setImagenRuta(txtImagenRuta.getText().trim());

        facade.agregarProducto(p);
        cargarTabla();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this,
                "Producto agregado exitosamente.",
                "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void editarProducto() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un producto de la tabla para editar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!validarFormulario()) return;

        Producto p = new Producto(
                Integer.parseInt(txtId.getText()),
                txtNombre.getText().trim(),
                Double.parseDouble(txtPrecio.getText().trim()),
                (String) cmbCategoria.getSelectedItem(),
                Integer.parseInt(txtStock.getText().trim()),
                txtDescripcion.getText().trim()
        );
        p.setImagenRuta(txtImagenRuta.getText().trim());

        facade.actualizarProducto(p);
        cargarTabla();
        limpiarFormulario();
        JOptionPane.showMessageDialog(this,
                "Producto actualizado exitosamente.",
                "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
    }

    private void eliminarProducto() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un producto de la tabla para eliminar.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Eliminar el producto \"" + txtNombre.getText() + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            facade.eliminarProducto(Integer.parseInt(txtId.getText()));
            cargarTabla();
            limpiarFormulario();
            JOptionPane.showMessageDialog(this,
                    "Producto eliminado.",
                    "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void seleccionarImagen() {
        FileDialog fileDialog = new FileDialog((Frame) SwingUtilities.getWindowAncestor(this),
                "Seleccionar imagen del producto", FileDialog.LOAD);
        fileDialog.setFile("*.jpg;*.jpeg;*.png");
        fileDialog.setVisible(true);

        String directorio = fileDialog.getDirectory();
        String archivo    = fileDialog.getFile();

        if (directorio != null && archivo != null) {
            txtImagenRuta.setText(directorio + archivo);
        }
    }

    private boolean validarFormulario() {
        if (Validaciones.campoVacio(txtNombre.getText())) {
            JOptionPane.showMessageDialog(this,
                    "El nombre es obligatorio.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!Validaciones.precioValido(txtPrecio.getText())) {
            JOptionPane.showMessageDialog(this,
                    "El precio debe ser un número mayor a 0.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        if (!Validaciones.stockValido(txtStock.getText())) {
            JOptionPane.showMessageDialog(this,
                    "El stock debe ser un número mayor o igual a 0.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }
        return true;
    }

    private void aplicarDescuento() {
        if (txtId.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Selecciona un producto de la tabla primero.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int idProducto = Integer.parseInt(txtId.getText());
        Producto producto = facade.obtenerProductos().stream()
                .filter(p -> p.getId() == idProducto)
                .findFirst().orElse(null);

        if (producto == null) return;

        // Tipos de promoción definidos localmente — solo se usan aquí
        String[] tipos = {"Porcentaje (%)", "Precio fijo ($)", "2x1"};

        String tipoSeleccionado = (String) JOptionPane.showInputDialog(
                this,
                "Selecciona el tipo de promoción:",
                "Tipo de Promoción",
                JOptionPane.QUESTION_MESSAGE,
                null, tipos, tipos[0]
        );

        if (tipoSeleccionado == null) return;

        switch (tipoSeleccionado) {

            case "Porcentaje (%)" -> {
                String input = JOptionPane.showInputDialog(this,
                        "Ingresa el porcentaje de descuento (ej: 10 para 10%):");
                if (input == null) return;
                try {
                    double descuento = Double.parseDouble(input.trim());
                    if (descuento <= 0 || descuento > 100) throw new NumberFormatException();
                    // Usa directamente Promocionable.aplicarDescuento()
                    producto.aplicarDescuento(descuento);
                    producto.setTipoPromocion("PORCENTAJE");
                    facade.actualizarProducto(producto);
                    JOptionPane.showMessageDialog(this,
                            "Descuento de " + descuento + "% aplicado.\n"
                                    + "Precio anterior: $" + String.format("%.2f", producto.getPrecio()) + "\n"
                                    + "Precio final: $" + String.format("%.2f", producto.getPrecioFinal()),
                            "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this,
                            "Ingresa un porcentaje válido entre 1 y 100.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }


            case "Precio fijo ($)" -> {
                String input = JOptionPane.showInputDialog(this,
                        "Ingresa el valor a descontar ($):\n"
                                + "Precio actual: $" + String.format("%.2f", producto.getPrecio()));
                if (input == null) return;
                try {
                    double valorDescuento = Double.parseDouble(input.trim());
                    if (valorDescuento <= 0 || valorDescuento >= producto.getPrecio())
                        throw new NumberFormatException();
                    // Convierte el valor fijo a porcentaje
                    double descuentoEquivalente =
                            (valorDescuento / producto.getPrecio()) * 100;
                    producto.aplicarDescuento(descuentoEquivalente);
                    producto.setTipoPromocion("PRECIO_FIJO");
                    facade.actualizarProducto(producto);
                    JOptionPane.showMessageDialog(this,
                            "Descuento de $" + String.format("%.2f", valorDescuento) + " aplicado.\n"
                                    + "Precio anterior: $" + String.format("%.2f", producto.getPrecio()) + "\n"
                                    + "Precio final: $" + String.format("%.2f", producto.getPrecioFinal()),
                            "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this,
                            "El valor debe ser mayor a 0 y menor al precio actual.",
                            "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }

            case "2x1" -> {
                // NO aplicar descuento al precio
                // Solo marcamos el tipo de promoción
                producto.setTipoPromocion("2X1");
                producto.aplicarDescuento(0.0); // sin descuento
                facade.actualizarProducto(producto);
                JOptionPane.showMessageDialog(this,
                        "Promoción 2x1 aplicada.\n"
                                + "El cliente paga 1 y lleva 2 unidades.",
                        "✓ Éxito", JOptionPane.INFORMATION_MESSAGE);
            }
        }

        cargarTabla();
        limpiarFormulario();
    }

    private void limpiarFormulario() {
        txtId.setText("");
        txtNombre.setText("");
        txtPrecio.setText("");
        txtStock.setText("");
        txtDescripcion.setText("");
        txtImagenRuta.setText("");
        cmbCategoria.setSelectedIndex(0);
        tablaProductos.clearSelection();
    }

    // ── Helpers de estilo ──────────────────────────────
    private JLabel crearLabel(String texto) {
        JLabel lbl = new JLabel(texto);
        lbl.setFont(new Font("Arial", Font.PLAIN, 12));
        lbl.setForeground(new Color(80, 80, 80));
        lbl.setAlignmentX(Component.LEFT_ALIGNMENT);
        return lbl;
    }

    private JTextField crearCampo() {
        JTextField field = new JTextField();
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setBorder(BorderFactory.createCompoundBorder(
                new LineBorder(new Color(200, 200, 200)),
                new EmptyBorder(6, 10, 6, 10)
        ));
        return field;
    }

    private JButton crearBoton(String texto, Color color) {
        JButton btn = new JButton(texto);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 14, 8, 14));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        return btn;
    }

    private void estilizarTabla(JTable tabla) {
        tabla.setBackground(Color.WHITE);
        tabla.setForeground(new Color(30, 30, 30));
        tabla.setGridColor(new Color(230, 230, 230));
        tabla.setFont(new Font("Arial", Font.PLAIN, 13));
        tabla.setRowHeight(36);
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
}