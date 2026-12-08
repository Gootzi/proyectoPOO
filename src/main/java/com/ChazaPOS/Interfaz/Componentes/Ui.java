package com.ChazaPOS.Interfaz.Componentes;

import com.ChazaPOS.Interfaz.Estilo;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.text.NumberFormat;
import java.util.Locale;

/** Utilidades visuales compartidas por los módulos Swing. */
public final class Ui {
    /** Pesos colombianos sin decimales (los centavos no se usan en la tienda). */
    public static final NumberFormat MONEDA = crearMoneda();
    private Ui() {}

    private static NumberFormat crearMoneda() {
        NumberFormat f = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("es-CO"));
        f.setMinimumFractionDigits(0);
        f.setMaximumFractionDigits(0);
        return f;
    }

    public static JPanel pagina(String titulo, String subtitulo) {
        JPanel p = new JPanel(new BorderLayout(0, 18));
        p.setBackground(Estilo.FONDO);
        p.setBorder(new EmptyBorder(26, 30, 28, 30));
        JPanel encabezado = new JPanel();
        encabezado.setOpaque(false);
        encabezado.setLayout(new BoxLayout(encabezado, BoxLayout.Y_AXIS));
        JLabel t = new JLabel(titulo); t.setFont(Estilo.TITULO); t.setForeground(Estilo.TEXTO);
        JLabel s = new JLabel(subtitulo); s.setFont(Estilo.NORMAL); s.setForeground(Estilo.SECUNDARIO);
        encabezado.add(t); encabezado.add(Box.createVerticalStrut(5)); encabezado.add(s);
        p.add(encabezado, BorderLayout.NORTH);
        return p;
    }
    public static JPanel tarjeta() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE), new EmptyBorder(16, 16, 16, 16)));
        return p;
    }
    public static JButton boton(String texto) {
        JButton b = new JButton(texto); b.setFont(Estilo.MEDIANA); b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); return b;
    }
    public static JButton botonPrimario(String texto) {
        JButton b = boton(texto); b.setBackground(Estilo.AZUL); b.setForeground(Color.WHITE); b.setBorderPainted(false); return b;
    }
    public static JLabel etiqueta(String texto) { JLabel l = new JLabel(texto); l.setFont(Estilo.MEDIANA); l.setForeground(Estilo.TEXTO); return l; }
    public static DefaultTableModel modelo(String... columnas) {
        return new DefaultTableModel(columnas, 0) { @Override public boolean isCellEditable(int r, int c) { return false; } };
    }
    /** Igual que modelo(), pero la PRIMERA columna muestra íconos (las miniaturas de los productos). */
    public static DefaultTableModel modeloConIcono(String... columnas) {
        return new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int c) { return c == 0 ? Icon.class : Object.class; }
        };
    }
    public static JTable tabla(DefaultTableModel modelo) {
        JTable t = new JTable(modelo); t.setRowHeight(30); t.setFont(Estilo.NORMAL); t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.getTableHeader().setFont(Estilo.MEDIANA); t.getTableHeader().setBackground(new Color(247,248,251));
        t.setGridColor(Estilo.BORDE); t.setFillsViewportHeight(true); return t;
    }
    public static JScrollPane scroll(JTable t) { JScrollPane s = new JScrollPane(t); s.setBorder(BorderFactory.createLineBorder(Estilo.BORDE)); return s; }
    public static void error(Component parent, Exception ex) {
        String mensaje = ex.getMessage() != null ? ex.getMessage() : "Ocurrió un error inesperado (" + ex.getClass().getSimpleName() + ").";
        JOptionPane.showMessageDialog(parent, mensaje, "No se pudo completar la operación", JOptionPane.ERROR_MESSAGE);
    }
}
