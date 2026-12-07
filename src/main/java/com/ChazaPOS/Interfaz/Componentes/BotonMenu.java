package com.ChazaPOS.Interfaz.Componentes;

import com.ChazaPOS.Interfaz.Estilo;
import javax.swing.JButton;
import java.awt.Cursor;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public class BotonMenu extends JButton {
    private boolean seleccionado;

    public BotonMenu(String texto) {
        super(texto);
        setFont(Estilo.NORMAL);
        setHorizontalAlignment(LEFT);
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setMargin(new Insets(12, 16, 12, 12));
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        actualizar();
        addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { if (!seleccionado) setForeground(Estilo.TEXTO); }
            @Override public void mouseExited(MouseEvent e) { actualizar(); }
        });
    }

    public void setSeleccionado(boolean seleccionado) {
        this.seleccionado = seleccionado;
        actualizar();
    }

    private void actualizar() {
        setForeground(seleccionado ? Estilo.AZUL : Estilo.SECUNDARIO);
        setFont(seleccionado ? Estilo.MEDIANA : Estilo.NORMAL);
        setBackground(seleccionado ? Estilo.AZUL_SUAVE : Estilo.BLANCO);
        setOpaque(seleccionado);
    }
}
