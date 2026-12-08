package com.ChazaPOS.Interfaz.Componentes;

import com.ChazaPOS.Interfaz.Estilo;
import javax.imageio.ImageIO;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import java.awt.BasicStroke;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

/**
 * Crea las miniaturas de los productos. Si el producto no tiene imagen (o el archivo ya no existe)
 * devuelve un recuadro de relleno, así la tabla nunca se rompe por una imagen que falta.
 * Guarda las miniaturas ya creadas para no leer el mismo archivo una y otra vez.
 */
public final class Miniaturas {
    private static final Map<String, Icon> CACHE = new HashMap<>();

    private Miniaturas() {}

    /** Ícono cuadrado de 'lado' píxeles con la imagen de esa ruta (o el recuadro de relleno). */
    public static Icon de(String ruta, int lado) {
        String clave = ruta + "|" + lado;
        Icon icono = CACHE.get(clave);
        if (icono == null) {
            icono = new ImageIcon(crear(ruta, lado));
            CACHE.put(clave, icono);
        }
        return icono;
    }

    private static BufferedImage crear(String ruta, int lado) {
        BufferedImage salida = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = salida.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setColor(Estilo.AZUL_SUAVE);
        g.fillRoundRect(0, 0, lado, lado, 10, 10);

        BufferedImage foto = leer(ruta);
        if (foto != null) {
            double escala = Math.min((lado - 4.0) / foto.getWidth(), (lado - 4.0) / foto.getHeight());
            int ancho = Math.max(1, (int) Math.round(foto.getWidth() * escala));
            int alto = Math.max(1, (int) Math.round(foto.getHeight() * escala));
            Image reducida = foto.getScaledInstance(ancho, alto, Image.SCALE_SMOOTH);
            g.drawImage(reducida, (lado - ancho) / 2, (lado - alto) / 2, null);
        } else {
            g.setColor(Estilo.SECUNDARIO);
            g.setStroke(new BasicStroke(1.5f));
            g.drawRoundRect(lado / 4, lado / 4, lado / 2, lado / 2, 6, 6);
        }
        g.dispose();
        return salida;
    }

    private static BufferedImage leer(String ruta) {
        if (ruta == null || ruta.isBlank()) {
            return null;
        }
        try {
            File archivo = new File(ruta);
            return archivo.isFile() ? ImageIO.read(archivo) : null;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }
}
