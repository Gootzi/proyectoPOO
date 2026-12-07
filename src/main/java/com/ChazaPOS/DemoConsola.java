package com.ChazaPOS;

import com.ChazaPOS.Negocio.Producto;
import com.ChazaPOS.Negocio.Venta;
import com.ChazaPOS.Memoria.DatosDeEjemplo;
import com.ChazaPOS.Reportes.FormatoRecibo;
import com.ChazaPOS.Reportes.TablaDatos;
import com.ChazaPOS.Seguridad.AccesoDenegadoException;
import com.ChazaPOS.Seguridad.Rol;

/**
 * Recorre en consola lo mismo que hará la interfaz: ingresar, ver inventario, vender, ver el recibo
 * y consultar estadísticas. Si esto funciona, conectar las pantallas es solo "llamar a estos mismos métodos".
 */
public class DemoConsola {

    public static void main(String[] args) {
        Aplicacion app = Aplicacion.enMemoria(true);

        titulo("1. Ingreso");
        try {
            app.getAutenticacion().ingresar("admin", "clave-mala".toCharArray());
        } catch (AccesoDenegadoException e) {
            System.out.println("Clave incorrecta -> " + e.getMessage());
        }
        app.getAutenticacion().ingresar(DatosDeEjemplo.ADMIN_USUARIO, DatosDeEjemplo.ADMIN_CLAVE.toCharArray());
        System.out.println("Entró: " + app.getAutenticacion().getUsuarioActual().getNombreCompleto());

        titulo("2. Inventario (administrador)");
        for (Producto p : app.getInventario().listar()) {
            System.out.printf("  #%d %-20s stock %3d  mínimo %2d  $%.0f%n",
                    p.getCodigo(), p.getNombre(), p.getStock(), p.getStockMinimo(), p.getPrecio());
        }
        System.out.println("Con stock bajo:");
        for (Producto p : app.getInventario().conStockBajo()) {
            System.out.println("  ! " + p.getNombre() + " (" + p.getStock() + ")");
        }

        titulo("3. El administrador agrega un producto y un usuario");
        Producto torta = app.getInventario().guardar(
                new Producto(0, 6, 2, "Torta de chocolate", "Panadería", null, true, 6500), null);
        System.out.println("Producto creado con código " + torta.getCodigo());
        app.getUsuarios().crear("luis", "Luis Pérez", "luis123".toCharArray(), Rol.TRABAJADOR);
        System.out.println("Usuarios: " + app.getUsuarios().listar().size());

        titulo("4. Ingresa un trabajador");
        app.getAutenticacion().cerrarSesion();
        app.getAutenticacion().ingresar(DatosDeEjemplo.TRABAJADOR_USUARIO, DatosDeEjemplo.TRABAJADOR_CLAVE.toCharArray());
        try {
            app.getInventario().guardar(new Producto(0, 1, 1, "Prohibido", "x", null, true, 100), null);
        } catch (AccesoDenegadoException e) {
            System.out.println("Intenta crear un producto -> " + e.getMessage());
        }

        titulo("5. El trabajador vende");
        Venta carrito = app.getVentas().nuevaVenta();
        Producto empanada = app.getInventario().buscar("empanada").get(0);
        Producto jugo = app.getInventario().buscar("jugo").get(0);
        Producto leche = app.getInventario().buscar("leche").get(0);
        app.getVentas().agregarCarrito(carrito, empanada, 3);
        app.getVentas().agregarCarrito(carrito, jugo, 1);
        try {
            app.getVentas().agregarCarrito(carrito, leche, 10);
        } catch (IllegalStateException e) {
            System.out.println("Pide 10 leches -> " + e.getMessage());
        }
        Venta venta = app.getVentas().confirmar(carrito);
        System.out.println(new FormatoRecibo(venta).generarTextoRecibo());
        System.out.println("Stock de empanadas ahora: " + app.getInventario().buscar("empanada").get(0).getStock());

        titulo("6. Estadísticas");
        System.out.printf("Ventas de hoy: $%.0f%n", app.getEstadisticas().calcularVentasDelDia());
        System.out.println("Producto más vendido: " + app.getEstadisticas().obtenerProductoMasVendido().getNombre());
        System.out.println("Top 3:");
        for (Producto p : app.getEstadisticas().obtenerTopProductos(3)) {
            System.out.println("  - " + p.getNombre());
        }
        TablaDatos tabla = app.getEstadisticas().generarTablaConsolidada();
        System.out.println(tabla.formatearTextoPlano());
        boolean ok = app.getEstadisticas().exportarTabla(tabla, app.getExportadorCSV(), "salida_demo/consolidado.csv");
        System.out.println("Exportado a CSV: " + (ok ? "sí" : "no"));
    }

    private static void titulo(String texto) {
        System.out.println("\n=== " + texto + " ===");
    }
}
