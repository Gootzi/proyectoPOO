package com.ChazaPOS.Interfaz;

import com.ChazaPOS.Aplicacion;
import com.ChazaPOS.Interfaz.Componentes.BotonMenu;
import com.ChazaPOS.Interfaz.Componentes.Ui;
import com.ChazaPOS.Interfaz.Login.LoginFrame;
import com.ChazaPOS.Interfaz.Paneles.DashboardPanel;
import com.ChazaPOS.Interfaz.Paneles.ProductosPanel;
import com.ChazaPOS.Interfaz.Paneles.VentasPanel;
import com.ChazaPOS.Interfaz.Paneles.InventarioPanel;
import com.ChazaPOS.Interfaz.Paneles.ReportesPanel;
import com.ChazaPOS.Interfaz.Paneles.UsuariosPanel;
import com.ChazaPOS.Seguridad.Permiso;
import com.ChazaPOS.Seguridad.Usuario;
import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainFrame extends JFrame {
    private final Aplicacion app;
    private final JPanel vistas = new JPanel(new CardLayout());
    private final Map<String, BotonMenu> botones = new LinkedHashMap<>();
    private JLabel tituloVista;

    public MainFrame(Aplicacion app) {
        this.app = app;
        Usuario usuario = app.getAutenticacion().getUsuarioActual();
        setTitle("ChazaPOS | Punto de venta");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 680));
        setSize(1280, 800);
        setLocationRelativeTo(null);
        getContentPane().setBackground(Estilo.FONDO);
        setLayout(new BorderLayout());
        add(crearMenu(usuario), BorderLayout.WEST);
        add(crearAreaPrincipal(usuario), BorderLayout.CENTER);
        mostrar("Dashboard");
    }

    private JPanel crearMenu(Usuario usuario) {
        JPanel menu = new JPanel();
        menu.setBackground(Estilo.BLANCO);
        menu.setPreferredSize(new Dimension(235, 0));
        menu.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, Estilo.BORDE));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        JLabel marca = new JLabel("  ChazaPOS");
        marca.setFont(new Font("SansSerif", Font.BOLD, 23));
        marca.setForeground(Estilo.AZUL);
        marca.setBorder(BorderFactory.createEmptyBorder(28, 14, 30, 10));
        menu.add(marca);
        JLabel seccion = new JLabel("  MENÚ PRINCIPAL");
        seccion.setFont(new Font("SansSerif", Font.BOLD, 10));
        seccion.setForeground(Estilo.SECUNDARIO);
        seccion.setBorder(BorderFactory.createEmptyBorder(0, 18, 12, 10));
        menu.add(seccion);
        agregarBoton(menu, "Dashboard", "Dashboard");
        if (app.getAutenticacion().puede(Permiso.VER_INVENTARIO)) agregarBoton(menu, "Productos", "Productos");
        if (app.getAutenticacion().puede(Permiso.REGISTRAR_VENTA)) agregarBoton(menu, "Ventas", "Ventas");
        if (app.getAutenticacion().puede(Permiso.VER_INVENTARIO)) agregarBoton(menu, "Inventario", "Inventario");
        if (app.getAutenticacion().puede(Permiso.VER_ESTADISTICAS)) agregarBoton(menu, "Reportes", "Reportes");
        if (app.getAutenticacion().puede(Permiso.GESTIONAR_USUARIOS)) agregarBoton(menu, "Usuarios", "Usuarios");
        menu.add(Box.createVerticalGlue());
        JLabel sesion = new JLabel("  " + usuario.getNombreCompleto());
        sesion.setFont(Estilo.MEDIANA);
        sesion.setForeground(Estilo.TEXTO);
        sesion.setBorder(BorderFactory.createEmptyBorder(14, 14, 5, 8));
        menu.add(sesion);
        JLabel rol = new JLabel("  " + usuario.getRol().name().replace('_', ' '));
        rol.setFont(Estilo.NORMAL);
        rol.setForeground(Estilo.SECUNDARIO);
        rol.setBorder(BorderFactory.createEmptyBorder(0, 14, 20, 8));
        menu.add(rol);
        JButton cerrar = Ui.boton("Cerrar sesión");
        cerrar.addActionListener(e -> cerrarSesion());
        JPanel pie = new JPanel(new FlowLayout(FlowLayout.LEFT, 16, 0));
        pie.setOpaque(false);
        pie.setAlignmentX(Component.LEFT_ALIGNMENT);
        pie.setMaximumSize(new Dimension(Integer.MAX_VALUE, 50));
        pie.add(cerrar);
        menu.add(pie);
        menu.add(Box.createVerticalStrut(22));
        return menu;
    }

    private void agregarBoton(JPanel menu, String texto, String clave) {
        BotonMenu boton = new BotonMenu("   " + texto);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.addActionListener(e -> mostrar(clave));
        botones.put(clave, boton);
        menu.add(boton);
        menu.add(Box.createVerticalStrut(4));
    }

    private JPanel crearAreaPrincipal(Usuario usuario) {
        JPanel area = new JPanel(new BorderLayout());
        area.setBackground(Estilo.FONDO);
        JPanel barra = new JPanel(new BorderLayout());
        barra.setBackground(Estilo.BLANCO);
        barra.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE));
        barra.setPreferredSize(new Dimension(0, 65));
        tituloVista = new JLabel("  Dashboard");
        tituloVista.setFont(Estilo.MEDIANA);
        tituloVista.setForeground(Estilo.TEXTO);
        JLabel usuarioLabel = new JLabel(usuario.getNombreCompleto() + "   ");
        usuarioLabel.setForeground(Estilo.SECUNDARIO);
        usuarioLabel.setFont(Estilo.NORMAL);
        barra.add(tituloVista, BorderLayout.WEST);
        barra.add(usuarioLabel, BorderLayout.EAST);
        vistas.setBackground(Estilo.FONDO);
        vistas.add(new DashboardPanel(app), "Dashboard");
        if (app.getAutenticacion().puede(Permiso.VER_INVENTARIO)) {
            vistas.add(new ProductosPanel(app), "Productos");
            vistas.add(new InventarioPanel(app), "Inventario");
        }
        if (app.getAutenticacion().puede(Permiso.REGISTRAR_VENTA)) vistas.add(new VentasPanel(app), "Ventas");
        if (app.getAutenticacion().puede(Permiso.VER_ESTADISTICAS)) vistas.add(new ReportesPanel(app), "Reportes");
        if (app.getAutenticacion().puede(Permiso.GESTIONAR_USUARIOS)) vistas.add(new UsuariosPanel(app), "Usuarios");
        area.add(barra, BorderLayout.NORTH);
        area.add(vistas, BorderLayout.CENTER);
        return area;
    }

    /** Cierra la sesión y vuelve a la pantalla de ingreso, para que otra persona pueda entrar sin cerrar el programa. */
    private void cerrarSesion() {
        app.getAutenticacion().cerrarSesion();
        dispose();
        new LoginFrame(app).setVisible(true);
    }

    private void mostrar(String vista) {
        ((CardLayout) vistas.getLayout()).show(vistas, vista);
        tituloVista.setText("  " + vista);
        botones.forEach((nombre, boton) -> boton.setSeleccionado(nombre.equals(vista)));
    }
}
