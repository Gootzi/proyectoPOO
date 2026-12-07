package com.ChazaPOS.Interfaz.Paneles;

import com.ChazaPOS.Interfaz.Estilo;
import javax.swing.*;
import java.awt.*;

/** Panel temporal para las secciones cuya interfaz se implementará en una siguiente etapa. */
public class PanelEnConstruccion extends JPanel {
    public PanelEnConstruccion(String modulo, String descripcion) {
        setLayout(new GridBagLayout());
        setBackground(Estilo.FONDO);
        JPanel contenido = new JPanel();
        contenido.setOpaque(false);
        contenido.setLayout(new BoxLayout(contenido, BoxLayout.Y_AXIS));
        JLabel titulo = new JLabel(modulo);
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Estilo.TEXTO);
        JLabel texto = new JLabel(descripcion);
        texto.setFont(Estilo.NORMAL);
        texto.setForeground(Estilo.SECUNDARIO);
        titulo.setAlignmentX(Component.CENTER_ALIGNMENT);
        texto.setAlignmentX(Component.CENTER_ALIGNMENT);
        contenido.add(titulo);
        contenido.add(Box.createVerticalStrut(10));
        contenido.add(texto);
        add(contenido);
    }
}
