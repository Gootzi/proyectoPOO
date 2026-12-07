package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Estilo;
import com.ChazaPOS.Interfaz.Componentes.PanelRedondeado;
import com.ChazaPOS.Negocio.Producto;
import com.ChazaPOS.Reportes.TablaDatos;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

public class DashboardPanel extends JPanel {
    private final Aplicacion app;
    private final NumberFormat moneda = NumberFormat.getCurrencyInstance(new Locale("es", "CO"));

    public DashboardPanel(Aplicacion app) {
        this.app = app;
        setLayout(new BorderLayout(0, 22));
        setBackground(Estilo.FONDO);
        setBorder(BorderFactory.createEmptyBorder(28, 30, 28, 30));
        add(encabezado(), BorderLayout.NORTH);
        add(contenido(), BorderLayout.CENTER);
    }

    private JComponent encabezado() {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        JPanel textos = new JPanel();
        textos.setOpaque(false);
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel("Dashboard");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Estilo.TEXTO);
        JLabel subtitulo = new JLabel("Resumen general de tu negocio");
        subtitulo.setFont(Estilo.NORMAL);
        subtitulo.setForeground(Estilo.SECUNDARIO);
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);
        JButton actualizar = new JButton("Actualizar datos");
        actualizar.setFocusPainted(false);
        actualizar.addActionListener(e -> refrescar());
        p.add(textos, BorderLayout.WEST);
        p.add(actualizar, BorderLayout.EAST);
        return p;
    }

    private JPanel contenido() {
        JPanel p = new JPanel(new BorderLayout(0, 20));
        p.setOpaque(false);
        JPanel tarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
        tarjetas.setOpaque(false);
        List<Producto> productos = app.getInventario().listar();
        long bajo = productos.stream().filter(Producto::stockBajo).count();
        long agotados = productos.stream().filter(x -> x.getStock() <= 0).count();
        boolean puedeVerEstadisticas = app.getAutenticacion().puede(com.ChazaPOS.Seguridad.Permiso.VER_ESTADISTICAS);
        double ventas = puedeVerEstadisticas ? app.getEstadisticas().calcularVentasDelDia() : 0.0;
        Producto masVendido = puedeVerEstadisticas ? app.getEstadisticas().obtenerProductoMasVendido() : null;
        tarjetas.add(tarjeta("VENTAS DE HOY", puedeVerEstadisticas ? moneda.format(ventas) : "Restringido", "Total registrado", Estilo.AZUL));
        tarjetas.add(tarjeta("PRODUCTOS ACTIVOS", String.valueOf(productos.size()), "En el catálogo", Estilo.VERDE));
        tarjetas.add(tarjeta("STOCK BAJO", String.valueOf(bajo), "Requieren atención", Estilo.NARANJA));
        tarjetas.add(tarjeta("MÁS VENDIDO", !puedeVerEstadisticas ? "Restringido" : masVendido == null ? "—" : masVendido.getNombre(), "Histórico de ventas", Estilo.AZUL));
        p.add(tarjetas, BorderLayout.NORTH);
        p.add(tablaInventario(productos, agotados), BorderLayout.CENTER);
        return p;
    }

    private JComponent tarjeta(String titulo, String valor, String detalle, Color acento) {
        PanelRedondeado card = new PanelRedondeado(Estilo.BLANCO, 18);
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(BorderFactory.createEmptyBorder(19, 19, 18, 16));
        JLabel t = new JLabel(titulo);
        t.setFont(new Font("SansSerif", Font.BOLD, 10));
        t.setForeground(Estilo.SECUNDARIO);
        JLabel v = new JLabel(valor);
        v.setFont(new Font("SansSerif", Font.BOLD, valor.length() > 14 ? 17 : 23));
        v.setForeground(Estilo.TEXTO);
        JLabel d = new JLabel(detalle);
        d.setFont(new Font("SansSerif", Font.PLAIN, 11));
        d.setForeground(acento);
        card.add(t);
        card.add(Box.createVerticalStrut(15));
        card.add(v);
        card.add(Box.createVerticalStrut(7));
        card.add(d);
        return card;
    }

    private JComponent tablaInventario(List<Producto> productos, long agotados) {
        PanelRedondeado panel = new PanelRedondeado(Estilo.BLANCO, 18);
        panel.setLayout(new BorderLayout(0, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 18, 20));
        JPanel arriba = new JPanel(new BorderLayout());
        arriba.setOpaque(false);
        JLabel titulo = new JLabel("Estado del inventario");
        titulo.setFont(Estilo.MEDIANA);
        titulo.setForeground(Estilo.TEXTO);
        JLabel alerta = new JLabel(agotados + " productos agotados");
        alerta.setForeground(agotados > 0 ? Estilo.ROJO : Estilo.VERDE);
        alerta.setFont(Estilo.NORMAL);
        arriba.add(titulo, BorderLayout.WEST);
        arriba.add(alerta, BorderLayout.EAST);
        String[] columnas = {"Código", "Producto", "Categoría", "Stock", "Stock mínimo", "Estado"};
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        productos.stream().limit(8).forEach(prod -> {
            String estado = prod.getStock() <= 0 ? "Agotado" : prod.stockBajo() ? "Stock bajo" : "Disponible";
            modelo.addRow(new Object[]{prod.getCodigo(), prod.getNombre(), prod.getCategoria(), prod.getStock(), prod.getStockMinimo(), estado});
        });
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(35);
        tabla.setFont(Estilo.NORMAL);
        tabla.setForeground(Estilo.TEXTO);
        tabla.setGridColor(Estilo.BORDE);
        tabla.setShowVerticalLines(false);
        tabla.getTableHeader().setFont(Estilo.MEDIANA);
        tabla.getTableHeader().setForeground(Estilo.SECUNDARIO);
        tabla.getTableHeader().setBackground(Estilo.BLANCO);
        tabla.setFillsViewportHeight(true);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Estilo.BLANCO);
        panel.add(arriba, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private void refrescar() {
        removeAll();
        add(encabezado(), BorderLayout.NORTH);
        add(contenido(), BorderLayout.CENTER);
        revalidate();
        repaint();
    }
}
