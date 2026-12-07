package com.ChazaPOS.Interfaz.Login;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Estilo;
import com.ChazaPOS.Interfaz.MainFrame;
import com.ChazaPOS.Seguridad.AccesoDenegadoException;
import javax.swing.*;
import java.awt.*;

public class LoginFrame extends JFrame {
    private final Aplicacion app;
    private final JTextField usuario = new JTextField(18);
    private final JPasswordField clave = new JPasswordField(18);

    public LoginFrame(Aplicacion app) {
        this.app = app;
        setTitle("ChazaPOS | Iniciar sesión");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setSize(430, 390);
        setResizable(false);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Estilo.FONDO);
        JPanel base = new JPanel(new GridBagLayout());
        base.setOpaque(false);
        JPanel tarjeta = new JPanel();
        tarjeta.setBackground(Estilo.BLANCO);
        tarjeta.setBorder(BorderFactory.createEmptyBorder(32, 35, 32, 35));
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        JLabel marca = new JLabel("ChazaPOS");
        marca.setFont(new Font("SansSerif", Font.BOLD, 27));
        marca.setForeground(Estilo.AZUL);
        JLabel titulo = new JLabel("Bienvenido");
        titulo.setFont(Estilo.TITULO);
        titulo.setForeground(Estilo.TEXTO);
        JLabel subtitulo = new JLabel("Ingresa tus credenciales para continuar");
        subtitulo.setFont(Estilo.NORMAL);
        subtitulo.setForeground(Estilo.SECUNDARIO);
        tarjeta.add(marca);
        tarjeta.add(Box.createVerticalStrut(22));
        tarjeta.add(titulo);
        tarjeta.add(Box.createVerticalStrut(5));
        tarjeta.add(subtitulo);
        tarjeta.add(Box.createVerticalStrut(24));
        tarjeta.add(etiqueta("Usuario"));
        tarjeta.add(Box.createVerticalStrut(6));
        usuario.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tarjeta.add(usuario);
        tarjeta.add(Box.createVerticalStrut(14));
        tarjeta.add(etiqueta("Contraseña"));
        tarjeta.add(Box.createVerticalStrut(6));
        clave.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        tarjeta.add(clave);
        tarjeta.add(Box.createVerticalStrut(20));
        JButton ingresar = new JButton("Iniciar sesión");
        ingresar.setBackground(Estilo.AZUL);
        ingresar.setForeground(Color.WHITE);
        ingresar.setFocusPainted(false);
        ingresar.setBorderPainted(false);
        ingresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        ingresar.addActionListener(e -> ingresar());
        tarjeta.add(ingresar);
        base.add(tarjeta);
        setContentPane(base);
        getRootPane().setDefaultButton(ingresar);
    }

    private JLabel etiqueta(String texto) {
        JLabel l = new JLabel(texto);
        l.setFont(Estilo.MEDIANA);
        l.setForeground(Estilo.TEXTO);
        return l;
    }

    private void ingresar() {
        try {
            app.getAutenticacion().ingresar(usuario.getText().trim(), clave.getPassword());
            dispose();
            SwingUtilities.invokeLater(() -> new MainFrame(app).setVisible(true));
        } catch (AccesoDenegadoException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo iniciar sesión", JOptionPane.ERROR_MESSAGE);
            clave.setText("");
        }
    }
}
