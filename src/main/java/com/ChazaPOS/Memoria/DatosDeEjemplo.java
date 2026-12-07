package com.ChazaPOS.Memoria;

import com.ChazaPOS.Negocio.Producto;
import com.ChazaPOS.Negocio.ProductoRepositorio;
import com.ChazaPOS.Negocio.Venta;
import com.ChazaPOS.Negocio.VentaRepositorio;
import com.ChazaPOS.Seguridad.ClaveUtil;
import com.ChazaPOS.Seguridad.Rol;
import com.ChazaPOS.Seguridad.Usuario;
import com.ChazaPOS.Seguridad.UsuarioRepositorio;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Datos de prueba para desarrollar y probar la interfaz sin base de datos.
 * Se escriben directo en los repositorios porque al arrancar todavía no hay nadie con sesión iniciada.
 *
 * ATENCIÓN: estas claves son SOLO para desarrollo. Con la versión real habrá que pedir la clave
 * del administrador la primera vez que se abra la aplicación.
 */
public final class DatosDeEjemplo {

    public static final String ADMIN_USUARIO = "admin";
    public static final String ADMIN_CLAVE = "admin123";
    public static final String TRABAJADOR_USUARIO = "trabajador";
    public static final String TRABAJADOR_CLAVE = "trabajador123";

    private DatosDeEjemplo() {}

    public static void cargar(UsuarioRepositorio usuarios, ProductoRepositorio productos, VentaRepositorio ventas) {
        crearUsuario(usuarios, ADMIN_USUARIO, "Administrador", ADMIN_CLAVE, Rol.ADMINISTRADOR);
        Usuario trabajador = crearUsuario(usuarios, TRABAJADOR_USUARIO, "Ana Trabajadora", TRABAJADOR_CLAVE, Rol.TRABAJADOR);
        cargarProductos(productos);
        cargarVentas(ventas, productos, trabajador);
    }

    private static Usuario crearUsuario(UsuarioRepositorio repo, String usuario, String nombre, String clave, Rol rol) {
        String salt = ClaveUtil.nuevoSalt();
        String hash = ClaveUtil.hash(clave.toCharArray(), salt);
        return repo.guardar(new Usuario(usuario, nombre, hash, salt, rol));
    }

    private static void cargarProductos(ProductoRepositorio repo) {
        //                          código stock mínimo nombre                 categoría       imagen  activo precio
        repo.guardar(new Producto(0, 30, 8,  "Empanada de carne",  "Alimentos",    null, true, 3000));
        repo.guardar(new Producto(0, 12, 5,  "Jugo natural 300ml", "Bebidas",      null, true, 3500));
        repo.guardar(new Producto(0, 40, 10, "Café americano",     "Bebidas",      null, true, 2000));
        repo.guardar(new Producto(0, 25, 6,  "Arroz 500g",         "Granos",       null, true, 3200));
        repo.guardar(new Producto(0, 4,  6,  "Leche entera 1L",    "Lácteos",      null, true, 4500));   // stock bajo
        repo.guardar(new Producto(0, 0,  3,  "Pan tajado",         "Panadería",    null, true, 5200));   // agotado
        repo.guardar(new Producto(0, 18, 6,  "Gaseosa 400ml",      "Bebidas",      null, true, 2500));
        repo.guardar(new Producto(0, 9,  3,  "Huevos AA x12",      "Lácteos",      null, true, 11000));
    }

    private static void cargarVentas(VentaRepositorio ventas, ProductoRepositorio productos, Usuario vendedor) {
        Map<String, Producto> catalogo = new HashMap<>();
        for (Producto p : productos.listar(false)) {
            catalogo.put(p.getNombre(), p);
        }

        // Hoy: repartidas entre el inicio del día y este momento, así SIEMPRE cuentan como "hoy"
        LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
        Duration transcurrido = Duration.between(inicioHoy, LocalDateTime.now());
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.dividedBy(4)), catalogo, "Café americano", 2, "Empanada de carne", 2);
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.dividedBy(2)), catalogo, "Empanada de carne", 3, "Jugo natural 300ml", 1);
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.multipliedBy(3).dividedBy(4)), catalogo, "Gaseosa 400ml", 2);

        // Ayer y antes de ayer, con horas distintas para que haya "horas de más flujo"
        LocalDate ayer = LocalDate.now().minusDays(1);
        LocalDate antes = LocalDate.now().minusDays(2);
        registrar(ventas, vendedor, ayer.atTime(8, 15), catalogo, "Café americano", 3);
        registrar(ventas, vendedor, ayer.atTime(12, 20), catalogo, "Empanada de carne", 4, "Gaseosa 400ml", 2);
        registrar(ventas, vendedor, ayer.atTime(12, 45), catalogo, "Empanada de carne", 2, "Jugo natural 300ml", 2);
        registrar(ventas, vendedor, ayer.atTime(18, 5), catalogo, "Arroz 500g", 1, "Leche entera 1L", 1);
        registrar(ventas, vendedor, antes.atTime(9, 30), catalogo, "Café americano", 2, "Pan tajado", 1);
        registrar(ventas, vendedor, antes.atTime(13, 10), catalogo, "Empanada de carne", 5, "Gaseosa 400ml", 3);
    }

    /** pares = nombre del producto, cantidad, nombre, cantidad... */
    private static void registrar(VentaRepositorio ventas, Usuario vendedor, LocalDateTime fecha,
                                  Map<String, Producto> catalogo, Object... pares) {
        Venta v = new Venta(0, fecha, vendedor);
        for (int i = 0; i < pares.length; i += 2) {
            v.agregarLinea(catalogo.get((String) pares[i]), (Integer) pares[i + 1]);
        }
        ventas.guardar(v);
    }
}
