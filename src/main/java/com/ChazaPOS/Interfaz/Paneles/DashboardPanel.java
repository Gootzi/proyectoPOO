package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.GraficoBarras;
import com.ChazaPOS.Interfaz.Componentes.PanelRedondeado;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Interfaz.Estilo;
import com.ChazaPOS.Negocio.Producto;
import com.ChazaPOS.Reportes.EstadisticasService;
import com.ChazaPOS.Reportes.EstadisticasService.FlujoHorario;
import com.ChazaPOS.Reportes.EstadisticasService.ProductoVendido;
import com.ChazaPOS.Seguridad.Permiso;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Resumen del negocio. El administrador ve ventas, rankings y horas de más flujo; el trabajador solo
 * ve el estado del inventario. Todos los datos salen de los servicios, esta clase solo los dibuja.
 */
public class DashboardPanel extends JPanel {

    private enum Periodo {
        HOY("Hoy"), SEMANA("Esta semana"), MES("Este mes"), TODO("Todo el historial");

        private final String texto;

        Periodo(String texto) {
            this.texto = texto;
        }

        LocalDateTime desde() {
            LocalDate hoy = LocalDate.now();
            return switch (this) {
                case HOY -> hoy.atStartOfDay();
                case SEMANA -> EstadisticasService.inicioDeLaSemana();
                case MES -> hoy.withDayOfMonth(1).atStartOfDay();
                case TODO -> LocalDateTime.of(2000, 1, 1, 0, 0);
            };
        }

        @Override
        public String toString() {
            return texto;
        }
    }

    private static final int TOP = 5;

    private final Aplicacion app;
    private final boolean veEstadisticas;
    private final JComboBox<Periodo> selector = new JComboBox<>(Periodo.values());
    private final JPanel cuerpo = new JPanel(new BorderLayout());

    public DashboardPanel(Aplicacion app) {
        this.app = app;
        this.veEstadisticas = app.getAutenticacion().puede(Permiso.VER_ESTADISTICAS);
        setLayout(new BorderLayout(0, 18));
        setBackground(Estilo.FONDO);
        setBorder(new EmptyBorder(28, 30, 20, 30));
        add(encabezado(), BorderLayout.NORTH);

        cuerpo.setOpaque(false);
        JScrollPane scroll = new JScrollPane(cuerpo, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        add(scroll, BorderLayout.CENTER);
        refrescar();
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
        JLabel subtitulo = new JLabel(veEstadisticas
                ? "Resumen general de tu negocio"
                : "Estado del inventario. Las estadísticas de ventas son solo para administradores.");
        subtitulo.setFont(Estilo.NORMAL);
        subtitulo.setForeground(Estilo.SECUNDARIO);
        textos.add(titulo);
        textos.add(Box.createVerticalStrut(5));
        textos.add(subtitulo);

        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        acciones.setOpaque(false);
        if (veEstadisticas) {
            acciones.add(new JLabel("Período:"));
            selector.addActionListener(e -> refrescar());
            acciones.add(selector);
        }
        JButton actualizar = Ui.boton("Actualizar datos");
        actualizar.addActionListener(e -> refrescar());
        acciones.add(actualizar);

        p.add(textos, BorderLayout.WEST);
        p.add(acciones, BorderLayout.EAST);
        return p;
    }

    private void refrescar() {
        cuerpo.removeAll();
        try {
            cuerpo.add(contenido(), BorderLayout.NORTH);
        } catch (RuntimeException ex) {
            JLabel error = new JLabel("No se pudo cargar el dashboard: " + ex.getMessage());
            error.setForeground(Estilo.ROJO);
            cuerpo.add(error, BorderLayout.NORTH);
        }
        cuerpo.revalidate();
        cuerpo.repaint();
    }

    private JComponent contenido() {
        List<Producto> productos = app.getInventario().listar();
        List<Producto> atencion = new ArrayList<>();
        long agotados = 0, bajo = 0;
        for (Producto p : productos) {
            if (p.getStock() <= 0) {
                agotados++;
                atencion.add(p);
            } else if (p.stockBajo()) {
                bajo++;
                atencion.add(p);
            }
        }

        JPanel col = new JPanel(new GridBagLayout());
        col.setOpaque(false);
        int fila = 0;

        if (veEstadisticas) {
            Periodo periodo = (Periodo) selector.getSelectedItem();
            LocalDateTime desde = periodo.desde(), hasta = LocalDateTime.now();
            EstadisticasService est = app.getEstadisticas();

            List<ProductoVendido> mas = est.masVendidos(desde, hasta, TOP);
            List<ProductoVendido> menos = est.menosVendidos(desde, hasta, TOP);

            JPanel tarjetas = new JPanel(new GridLayout(1, 4, 15, 0));
            tarjetas.setOpaque(false);
            tarjetas.add(tarjeta("VENTAS DE HOY", Ui.MONEDA.format(est.calcularVentasDelDia()),
                    plural(est.contarVentasDelDia(), "venta", "ventas") + " hoy", Estilo.AZUL));
            tarjetas.add(tarjeta("VENTAS DE LA SEMANA", Ui.MONEDA.format(est.calcularVentasDeLaSemana()),
                    plural(est.contarVentasDeLaSemana(), "venta", "ventas") + " desde el lunes", Estilo.AZUL));
            tarjetas.add(tarjeta("STOCK BAJO", String.valueOf(bajo),
                    plural(agotados, "producto agotado", "productos agotados"), Estilo.NARANJA));
            tarjetas.add(tarjeta("MÁS VENDIDO · " + periodo.toString().toUpperCase(),
                    mas.isEmpty() ? "—" : mas.get(0).producto().getNombre(),
                    mas.isEmpty() ? "Sin ventas en el período" : plural(mas.get(0).unidades(), "unidad", "unidades"),
                    Estilo.VERDE));
            fila = agregar(col, tarjetas, fila);

            JPanel rankings = new JPanel(new GridLayout(1, 2, 15, 0));
            rankings.setOpaque(false);
            rankings.add(tarjetaRanking("Productos más vendidos", mas, "Sin ventas en el período"));
            rankings.add(tarjetaRanking("Productos menos vendidos", menos, "Sin productos"));
            fila = agregar(col, rankings, fila);

            JPanel abajo = new JPanel(new GridBagLayout());
            abajo.setOpaque(false);
            GridBagConstraints g = new GridBagConstraints();
            g.fill = GridBagConstraints.BOTH;
            g.weighty = 1;
            g.gridy = 0;
            g.gridx = 0;
            g.weightx = 0.6;
            g.insets = new Insets(0, 0, 0, 15);
            abajo.add(tarjetaFlujo(est, desde, hasta), g);
            g.gridx = 1;
            g.weightx = 0.4;
            g.insets = new Insets(0, 0, 0, 0);
            abajo.add(tarjetaAtencion(atencion), g);
            abajo.setPreferredSize(new Dimension(10, 280));
            fila = agregar(col, abajo, fila);
        } else {
            JPanel tarjetas = new JPanel(new GridLayout(1, 3, 15, 0));
            tarjetas.setOpaque(false);
            tarjetas.add(tarjeta("PRODUCTOS ACTIVOS", String.valueOf(productos.size()), "En el catálogo", Estilo.VERDE));
            tarjetas.add(tarjeta("STOCK BAJO", String.valueOf(bajo), "Requieren reposición", Estilo.NARANJA));
            tarjetas.add(tarjeta("AGOTADOS", String.valueOf(agotados), "Sin existencias", Estilo.ROJO));
            fila = agregar(col, tarjetas, fila);
            JPanel unico = new JPanel(new BorderLayout());
            unico.setOpaque(false);
            unico.add(tarjetaAtencion(atencion), BorderLayout.CENTER);
            unico.setPreferredSize(new Dimension(10, 300));
            fila = agregar(col, unico, fila);
        }
        return col;
    }

    private int agregar(JPanel col, JComponent c, int fila) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = fila;
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 18, 0);
        col.add(c, g);
        return fila + 1;
    }

    private static String plural(long n, String singular, String plural) {
        return n + " " + (n == 1 ? singular : plural);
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

    /** Tarjeta blanca redondeada con un título arriba y el contenido debajo. */
    private PanelRedondeado cuadro(String titulo, JComponent contenido) {
        PanelRedondeado panel = new PanelRedondeado(Estilo.BLANCO, 18);
        panel.setLayout(new BorderLayout(0, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 20, 16, 20));
        JLabel t = new JLabel(titulo);
        t.setFont(Estilo.MEDIANA);
        t.setForeground(Estilo.TEXTO);
        panel.add(t, BorderLayout.NORTH);
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    private JComponent tarjetaRanking(String titulo, List<ProductoVendido> datos, String vacio) {
        DefaultTableModel modelo = Ui.modelo("Producto", "Unidades", "Ingresos");
        for (ProductoVendido pv : datos) {
            modelo.addRow(new Object[]{pv.producto().getNombre(), pv.unidades(), Ui.MONEDA.format(pv.ingresos())});
        }
        if (datos.isEmpty()) {
            modelo.addRow(new Object[]{vacio, "", ""});
        }
        PanelRedondeado c = cuadro(titulo, tablaSimple(modelo));
        c.setPreferredSize(new Dimension(10, 235));
        return c;
    }

    private JComponent tarjetaFlujo(EstadisticasService est, LocalDateTime desde, LocalDateTime hasta) {
        int[] todas = est.ventasPorHora(desde, hasta);
        // Se muestra el horario habitual de la tienda (6 a 21) y se amplía si hubo ventas fuera de él
        int primera = 6, ultima = 21;
        for (int h = 0; h < 24; h++) {
            if (todas[h] > 0) {
                primera = Math.min(primera, h);
                ultima = Math.max(ultima, h);
            }
        }
        int n = ultima - primera + 1;
        int[] valores = new int[n];
        String[] etiquetas = new String[n];
        for (int i = 0; i < n; i++) {
            valores[i] = todas[primera + i];
            etiquetas[i] = String.valueOf(primera + i);
        }
        GraficoBarras grafico = new GraficoBarras();
        grafico.setDatos(valores, etiquetas);

        List<FlujoHorario> pico = est.horasConMasFlujo(desde, hasta, 1);
        JLabel resumen = new JLabel(pico.isEmpty()
                ? "Sin ventas en el período"
                : "Hora pico: " + String.format("%02d:00", pico.get(0).hora()) + " ("
                  + plural(pico.get(0).cantidadVentas(), "venta", "ventas") + ")");
        resumen.setFont(Estilo.NORMAL);
        resumen.setForeground(Estilo.AZUL);

        JPanel contenido = new JPanel(new BorderLayout(0, 6));
        contenido.setOpaque(false);
        contenido.add(resumen, BorderLayout.NORTH);
        contenido.add(grafico, BorderLayout.CENTER);
        return cuadro("Horas con más flujo (ventas por hora)", contenido);
    }

    private JComponent tarjetaAtencion(List<Producto> atencion) {
        DefaultTableModel modelo = Ui.modelo("Producto", "Stock", "Estado");
        for (Producto p : atencion) {
            modelo.addRow(new Object[]{p.getNombre(), p.getStock(), p.getStock() <= 0 ? "Agotado" : "Stock bajo"});
        }
        if (atencion.isEmpty()) {
            modelo.addRow(new Object[]{"Todo el inventario está al día", "", ""});
        }
        return cuadro("Requieren atención", tablaSimple(modelo));
    }

    private JScrollPane tablaSimple(DefaultTableModel modelo) {
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(30);
        tabla.setFont(Estilo.NORMAL);
        tabla.setForeground(Estilo.TEXTO);
        tabla.setGridColor(Estilo.BORDE);
        tabla.setShowVerticalLines(false);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setFont(Estilo.MEDIANA);
        tabla.getTableHeader().setForeground(Estilo.SECUNDARIO);
        tabla.getTableHeader().setBackground(Estilo.BLANCO);
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Estilo.BLANCO);
        return scroll;
    }
}
