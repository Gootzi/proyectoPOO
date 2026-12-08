package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.Miniaturas;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Interfaz.Estilo;
import com.ChazaPOS.Negocio.Producto;
import com.ChazaPOS.Seguridad.Permiso;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Catálogo de productos: buscar, crear, editar (con imagen), desactivar y reactivar. */
public class ProductosPanel extends JPanel {
    private static final int LADO_TABLA = 40;
    private static final int LADO_VISTA_PREVIA = 120;

    private final Aplicacion app;
    private final boolean puedeAdministrar;
    // Columna 0 = miniatura; la columna 1 es el código y es la que se usa para saber qué producto se eligió
    private final DefaultTableModel modelo = Ui.modeloConIcono("Imagen", "Código", "Nombre", "Categoría", "Precio", "Stock", "Mínimo", "Estado");
    private final JTable tabla = Ui.tabla(modelo);
    private final JTextField busqueda = new JTextField(20);
    private final JCheckBox verDesactivados = new JCheckBox("Mostrar desactivados");

    public ProductosPanel(Aplicacion app) {
        this.app = app;
        this.puedeAdministrar = app.getAutenticacion().puede(Permiso.GESTIONAR_PRODUCTOS);
        setLayout(new BorderLayout());

        JPanel pagina = Ui.pagina("Productos", "Administra el catálogo, los precios, las imágenes y la disponibilidad.");
        JPanel cuerpo = new JPanel(new BorderLayout(0, 12));
        cuerpo.setOpaque(false);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones.setOpaque(false);
        busqueda.setPreferredSize(new Dimension(230, 34));
        JButton buscar = Ui.boton("Buscar");
        JButton limpiar = Ui.boton("Limpiar");
        acciones.add(new JLabel("Buscar:"));
        acciones.add(busqueda);
        acciones.add(buscar);
        acciones.add(limpiar);

        tabla.setRowHeight(LADO_TABLA + 8);
        tabla.getColumnModel().getColumn(0).setMaxWidth(70);
        tabla.getColumnModel().getColumn(1).setMaxWidth(80);

        JPanel acciones2 = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        acciones2.setOpaque(false);
        if (puedeAdministrar) {
            JButton nuevo = Ui.botonPrimario("+ Nuevo producto");
            JButton editar = Ui.boton("Editar");
            JButton desactivar = Ui.boton("Desactivar");
            JButton reactivar = Ui.boton("Reactivar");
            acciones2.add(nuevo);
            acciones2.add(editar);
            acciones2.add(desactivar);
            acciones2.add(reactivar);
            verDesactivados.setOpaque(false);
            verDesactivados.setFont(Estilo.NORMAL);
            acciones2.add(verDesactivados);
            nuevo.addActionListener(e -> dialogo(null));
            editar.addActionListener(e -> {
                Producto p = seleccionado();
                if (p != null) dialogo(p);
            });
            desactivar.addActionListener(e -> cambiarActivo(false));
            reactivar.addActionListener(e -> cambiarActivo(true));
            verDesactivados.addActionListener(e -> refrescar());
        }

        JPanel barra = new JPanel();
        barra.setOpaque(false);
        barra.setLayout(new BoxLayout(barra, BoxLayout.Y_AXIS));
        acciones.setAlignmentX(Component.LEFT_ALIGNMENT);
        acciones2.setAlignmentX(Component.LEFT_ALIGNMENT);
        barra.add(acciones);
        if (puedeAdministrar) {
            barra.add(Box.createVerticalStrut(8));
            barra.add(acciones2);
        }

        cuerpo.add(barra, BorderLayout.NORTH);
        cuerpo.add(Ui.scroll(tabla), BorderLayout.CENTER);
        pagina.add(cuerpo, BorderLayout.CENTER);
        add(pagina);

        buscar.addActionListener(e -> refrescar());
        busqueda.addActionListener(e -> refrescar());
        limpiar.addActionListener(e -> {
            busqueda.setText("");
            refrescar();
        });
        refrescar();
    }

    /** Carga la tabla con los productos (activos, o todos si se marcó la casilla) que coincidan con la búsqueda. */
    private void refrescar() {
        List<Producto> base = (puedeAdministrar && verDesactivados.isSelected())
                ? app.getInventario().listarTodos()
                : app.getInventario().listar();
        String texto = busqueda.getText().trim().toLowerCase();
        List<Producto> filtrados = new ArrayList<>();
        for (Producto p : base) {
            if (texto.isEmpty() || p.getNombre().toLowerCase().contains(texto)) {
                filtrados.add(p);
            }
        }
        cargar(filtrados);
    }

    private void cargar(List<Producto> productos) {
        modelo.setRowCount(0);
        for (Producto p : productos) {
            String estado = !p.isActivo() ? "Desactivado" : p.getStock() <= 0 ? "Agotado" : p.stockBajo() ? "Stock bajo" : "Disponible";
            modelo.addRow(new Object[]{Miniaturas.de(p.getRutaImagen(), LADO_TABLA), p.getCodigo(), p.getNombre(), p.getCategoria(),
                    Ui.MONEDA.format(p.getPrecio()), p.getStock(), p.getStockMinimo(), estado});
        }
    }

    private Producto seleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) {
            JOptionPane.showMessageDialog(this, "Selecciona un producto.");
            return null;
        }
        int codigo = (int) modelo.getValueAt(tabla.convertRowIndexToModel(fila), 1);
        return app.getInventario().buscarPorCodigo(codigo).orElse(null);
    }

    private void cambiarActivo(boolean activar) {
        Producto p = seleccionado();
        if (p == null) return;
        if (activar && p.isActivo()) {
            JOptionPane.showMessageDialog(this, "«" + p.getNombre() + "» ya está activo.");
            return;
        }
        if (!activar && !p.isActivo()) {
            JOptionPane.showMessageDialog(this, "«" + p.getNombre() + "» ya está desactivado.");
            return;
        }
        String pregunta = activar ? "¿Reactivar «" + p.getNombre() + "»?" : "¿Desactivar «" + p.getNombre() + "»?\nDejará de aparecer en el inventario y en las ventas.";
        if (JOptionPane.showConfirmDialog(this, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            if (activar) app.getInventario().activar(p);
            else app.getInventario().desactivar(p);
            refrescar();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }

    /** Formulario para crear (existente == null) o editar un producto, con vista previa de la imagen. */
    private void dialogo(Producto existente) {
        JTextField nombre = new JTextField(existente == null ? "" : existente.getNombre(), 20);
        JTextField categoria = new JTextField(existente == null ? "" : existente.getCategoria(), 20);
        JSpinner precio = new JSpinner(new SpinnerNumberModel(existente == null ? 1000.0 : existente.getPrecio(), 0.0, 100000000.0, 100.0));
        precio.setEditor(new JSpinner.NumberEditor(precio, "#,##0"));
        JSpinner stock = new JSpinner(new SpinnerNumberModel(existente == null ? 0 : existente.getStock(), 0, 1000000, 1));
        JSpinner minimo = new JSpinner(new SpinnerNumberModel(existente == null ? 0 : existente.getStockMinimo(), 0, 1000000, 1));

        // Estado de la imagen dentro del formulario
        final Path[] nueva = {null};                 // imagen recién elegida (todavía no copiada a la carpeta de la app)
        final boolean[] quitar = {false};            // true si se pidió quitar la imagen actual
        final String[] mostrada = {existente == null ? null : existente.getRutaImagen()};
        JLabel vistaPrevia = new JLabel(Miniaturas.de(mostrada[0], LADO_VISTA_PREVIA));
        vistaPrevia.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        JButton elegir = Ui.boton("Elegir imagen…");
        JButton sinImagen = Ui.boton("Quitar imagen");
        elegir.addActionListener(e -> {
            JFileChooser fc = new JFileChooser();
            fc.setFileFilter(new FileNameExtensionFilter("Imágenes (png, jpg, gif, bmp)", "png", "jpg", "jpeg", "gif", "bmp"));
            if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
                nueva[0] = fc.getSelectedFile().toPath();
                quitar[0] = false;
                mostrada[0] = nueva[0].toString();
                vistaPrevia.setIcon(Miniaturas.de(mostrada[0], LADO_VISTA_PREVIA));
            }
        });
        sinImagen.addActionListener(e -> {
            nueva[0] = null;
            quitar[0] = true;
            mostrada[0] = null;
            vistaPrevia.setIcon(Miniaturas.de(null, LADO_VISTA_PREVIA));
        });

        JPanel campos = new JPanel(new GridLayout(0, 2, 8, 9));
        campos.add(new JLabel("Nombre"));
        campos.add(nombre);
        campos.add(new JLabel("Categoría"));
        campos.add(categoria);
        campos.add(new JLabel("Precio (COP)"));
        campos.add(precio);
        campos.add(new JLabel("Stock"));
        campos.add(stock);
        campos.add(new JLabel("Stock mínimo"));
        campos.add(minimo);

        JPanel imagen = new JPanel();
        imagen.setLayout(new BoxLayout(imagen, BoxLayout.Y_AXIS));
        imagen.setBorder(BorderFactory.createEmptyBorder(0, 18, 0, 0));
        vistaPrevia.setAlignmentX(Component.CENTER_ALIGNMENT);
        elegir.setAlignmentX(Component.CENTER_ALIGNMENT);
        sinImagen.setAlignmentX(Component.CENTER_ALIGNMENT);
        imagen.add(vistaPrevia);
        imagen.add(Box.createVerticalStrut(8));
        imagen.add(elegir);
        imagen.add(Box.createVerticalStrut(5));
        imagen.add(sinImagen);

        JPanel form = new JPanel(new BorderLayout());
        form.add(campos, BorderLayout.CENTER);
        form.add(imagen, BorderLayout.EAST);

        int op = JOptionPane.showConfirmDialog(this, form, existente == null ? "Nuevo producto" : "Editar producto",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (op != JOptionPane.OK_OPTION) return;
        try {
            String categoriaFinal = categoria.getText().trim().isEmpty() ? "General" : categoria.getText().trim();
            String rutaConservada = quitar[0] || existente == null ? null : existente.getRutaImagen();
            Producto p = new Producto(existente == null ? 0 : existente.getCodigo(), (int) stock.getValue(), (int) minimo.getValue(),
                    nombre.getText().trim(), categoriaFinal, rutaConservada,
                    existente == null || existente.isActivo(), ((Number) precio.getValue()).doubleValue());
            app.getInventario().guardar(p, nueva[0]);
            refrescar();
        } catch (Exception ex) {
            Ui.error(this, ex);
        }
    }
}
