package com.ChazaPOS.Interfaz.Componentes;

import com.ChazaPOS.Interfaz.Estilo;
import javax.swing.JComponent;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

/** Gráfico de barras sencillo dibujado con Java2D (Swing no trae gráficos). La barra más alta se resalta. */
public class GraficoBarras extends JComponent {
    private int[] valores = new int[0];
    private String[] etiquetas = new String[0];

    public GraficoBarras() {
        setOpaque(false);
        setPreferredSize(new Dimension(380, 190));
    }

    public void setDatos(int[] valores, String[] etiquetas) {
        this.valores = valores;
        this.etiquetas = etiquetas;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        int n = valores.length;
        int ancho = getWidth(), alto = getHeight();
        int margenAbajo = 22, margenArriba = 18;
        if (n == 0) {
            g2.dispose();
            return;
        }
        int max = 0, indiceMax = -1;
        for (int i = 0; i < n; i++) {
            if (valores[i] > max) {
                max = valores[i];
                indiceMax = i;
            }
        }
        int zona = alto - margenAbajo - margenArriba;
        double paso = (double) ancho / n;
        int anchoBarra = (int) Math.max(4, paso * 0.62);
        FontMetrics fm = g2.getFontMetrics(Estilo.NORMAL.deriveFont(11f));
        g2.setFont(Estilo.NORMAL.deriveFont(11f));

        g2.setColor(Estilo.BORDE);
        g2.drawLine(0, alto - margenAbajo, ancho, alto - margenAbajo);
        for (int i = 0; i < n; i++) {
            int x = (int) (i * paso + (paso - anchoBarra) / 2);
            int altura = max == 0 ? 2 : Math.max(valores[i] == 0 ? 2 : 4, (int) ((double) valores[i] / max * zona));
            int y = alto - margenAbajo - altura;
            g2.setColor(i == indiceMax ? Estilo.AZUL : (valores[i] == 0 ? Estilo.BORDE : new java.awt.Color(165, 190, 240)));
            g2.fillRoundRect(x, y, anchoBarra, altura, 6, 6);
            if (valores[i] > 0) {
                String v = String.valueOf(valores[i]);
                g2.setColor(i == indiceMax ? Estilo.AZUL : Estilo.SECUNDARIO);
                g2.drawString(v, x + (anchoBarra - fm.stringWidth(v)) / 2, y - 4);
            }
            if (i < etiquetas.length && (n <= 12 || i % 2 == 0)) {
                g2.setColor(Estilo.SECUNDARIO);
                g2.drawString(etiquetas[i], x + (anchoBarra - fm.stringWidth(etiquetas[i])) / 2, alto - 6);
            }
        }
        g2.dispose();
    }
}
