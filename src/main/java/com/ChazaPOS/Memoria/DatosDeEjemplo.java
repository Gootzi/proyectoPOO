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
        // 5 productos por cada categoría del formato de precios de Chaza Medicina
        //                          código stock mínimo nombre                      categoría      imagen activo precio

        // 1. Ponqués
        repo.guardar(new Producto(0, 24, 6,  "Chocorramo",               "Ponqués",     null, true, 3000));
        repo.guardar(new Producto(0, 18, 5,  "Gansito",                  "Ponqués",     null, true, 2100));
        repo.guardar(new Producto(0, 2,  5,  "Brownies caseros",         "Ponqués",     null, true, 4700)); // stock bajo
        repo.guardar(new Producto(0, 15, 4,  "Gala",                     "Ponqués",     null, true, 2500));
        repo.guardar(new Producto(0, 20, 5,  "Submarinos",               "Ponqués",     null, true, 1800));

        // 2. Caja Maní
        repo.guardar(new Producto(0, 12, 4,  "Mani Especial Arandanos",       "Caja Maní",   null, true, 3500));
        repo.guardar(new Producto(0, 14, 4,  "Mani Especial Azul",            "Caja Maní",   null, true, 3000));
        repo.guardar(new Producto(0, 25, 6,  "Maní moto",                "Caja Maní",   null, true, 2000));
        repo.guardar(new Producto(0, 22, 6,  "Maní Sal",                 "Caja Maní",   null, true, 1600));
        repo.guardar(new Producto(0, 16, 5,  "Patacón Sal (Platanitos)", "Caja Maní",   null, true, 1600));

        // 3. Galletas
        repo.guardar(new Producto(0, 10, 4,  "Alfajor",                  "Galletas",    null, true, 4500));
        repo.guardar(new Producto(0, 20, 5,  "Cocosette",                "Galletas",    null, true, 2500));
        repo.guardar(new Producto(0, 28, 8,  "Festival",                 "Galletas",    null, true, 1600));
        repo.guardar(new Producto(0, 30, 8,  "Oreo x6",                  "Galletas",    null, true, 1800));
        repo.guardar(new Producto(0, 35, 10, "Club Social Original",     "Galletas",    null, true, 1000));

        // 4. Chocolates
        repo.guardar(new Producto(0, 32, 8,  "Jet normal",               "Chocolates",  null, true, 1500));
        repo.guardar(new Producto(0, 12, 4,  "Jumbo Grande",             "Chocolates",  null, true, 4300));
        repo.guardar(new Producto(0, 22, 6,  "Gol",                      "Chocolates",  null, true, 2000));
        repo.guardar(new Producto(0, 0,  3,  "Kinder Bueno",             "Chocolates",  null, true, 8000)); // agotado
        repo.guardar(new Producto(0, 26, 8,  "Nucita",                   "Chocolates",  null, true, 800));

        // 5. Dulces
        repo.guardar(new Producto(0, 60, 15, "Bom Bom Bum",              "Dulces",      null, true, 600));
        repo.guardar(new Producto(0, 50, 15, "Barrilete",                "Dulces",      null, true, 300));
        repo.guardar(new Producto(0, 70, 20, "Bubbaloo",                 "Dulces",      null, true, 300));
        repo.guardar(new Producto(0, 25, 8,  "Halls Barra",              "Dulces",      null, true, 2000));
        repo.guardar(new Producto(0, 20, 6,  "Trident Grande",           "Dulces",      null, true, 1800));

        // 6. Pelanga
        repo.guardar(new Producto(0, 24, 6,  "Choclitos",                "Pelanga",     null, true, 2000));
        repo.guardar(new Producto(0, 18, 5,  "Maizitos Limón",           "Pelanga",     null, true, 2500));
        repo.guardar(new Producto(0, 16, 5,  "Maizitos Natural",         "Pelanga",     null, true, 2500));
        repo.guardar(new Producto(0, 14, 5,  "Tostaco Picante",          "Pelanga",     null, true, 2500));
        repo.guardar(new Producto(0, 20, 6,  "Trocipollo",               "Pelanga",     null, true, 1600));

        // 7. Cigarrillos
        repo.guardar(new Producto(0, 15, 5,  "Bricket",                  "Cigarrillos", null, true, 2000));
        repo.guardar(new Producto(0, 30, 8,  "Lucky alaska",             "Cigarrillos", null, true, 1100));
        repo.guardar(new Producto(0, 25, 8,  "Lucky azul",               "Cigarrillos", null, true, 1100));
        repo.guardar(new Producto(0, 28, 8,  "Malboro Rojo",             "Cigarrillos", null, true, 1000));
        repo.guardar(new Producto(0, 0,  5,  "Piel Roja",                "Cigarrillos", null, true, 800));  // agotado

        // 8. Paquetes
        repo.guardar(new Producto(0, 20, 6,  "De Todito BBQ",            "Paquetes",    null, true, 3400));
        repo.guardar(new Producto(0, 18, 6,  "De Todito Mix",            "Paquetes",    null, true, 3400));
        repo.guardar(new Producto(0, 26, 8,  "Doritos",                  "Paquetes",    null, true, 2500));
        repo.guardar(new Producto(0, 24, 6,  "Margarita Pollo",          "Paquetes",    null, true, 2300));
        repo.guardar(new Producto(0, 15, 5,  "Golpe ranchero",           "Paquetes",    null, true, 3200));

        // 9. Líquidos
        repo.guardar(new Producto(0, 36, 10, "Agua normal",              "Líquidos",    null, true, 1600));
        repo.guardar(new Producto(0, 22, 6,  "Coca grande",              "Líquidos",    null, true, 3500));
        repo.guardar(new Producto(0, 3,  6,  "Gatorade",                 "Líquidos",    null, true, 4300)); // stock bajo
        repo.guardar(new Producto(0, 20, 6,  "Hit Botella",              "Líquidos",    null, true, 3200));
        repo.guardar(new Producto(0, 24, 6,  "Pony Malta",               "Líquidos",    null, true, 3200));

        // 10. Pampanini
        repo.guardar(new Producto(0, 14, 4,  "Queso pera",               "Pampanini",   null, true, 4000));
        repo.guardar(new Producto(0, 10, 4,  "Sanduche (pernil-pavo)",   "Pampanini",   null, true, 6000));
        repo.guardar(new Producto(0, 40, 10, "Tinto",                    "Pampanini",   null, true, 1100));
        repo.guardar(new Producto(0, 4,  6,  "Leche",                    "Pampanini",   null, true, 3500)); // stock bajo
        repo.guardar(new Producto(0, 20, 6,  "Tostiempanadas",           "Pampanini",   null, true, 1700));
    }

    private static void cargarVentas(VentaRepositorio ventas, ProductoRepositorio productos, Usuario vendedor) {
        Map<String, Producto> catalogo = new HashMap<>();
        for (Producto p : productos.listar(false)) {
            catalogo.put(p.getNombre(), p);
        }

        // Hoy: repartidas entre el inicio del día y este momento, así SIEMPRE cuentan como "hoy"
        LocalDateTime inicioHoy = LocalDate.now().atStartOfDay();
        Duration transcurrido = Duration.between(inicioHoy, LocalDateTime.now());
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.dividedBy(6)), catalogo,
                "Tinto", 3, "Chocorramo", 2, "Tostiempanadas", 2);
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.dividedBy(3)), catalogo,
                "Sanduche (pernil-pavo)", 1, "Hit Botella", 1, "Bom Bom Bum", 4);
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.dividedBy(2)), catalogo,
                "De Todito BBQ", 2, "Coca grande", 2, "Jet normal", 3);
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.multipliedBy(2).dividedBy(3)), catalogo,
                "Mani Especial Arandanos", 1, "Agua normal", 2, "Oreo x6", 2);
        registrar(ventas, vendedor, inicioHoy.plus(transcurrido.multipliedBy(5).dividedBy(6)), catalogo,
                "Choclitos", 2, "Lucky alaska", 2, "Bricket", 1);

        // Días anteriores, con horas distintas para que haya "horas de más flujo"
        LocalDate ayer = LocalDate.now().minusDays(1);
        LocalDate hace2Dias = LocalDate.now().minusDays(2);
        LocalDate hace3Dias = LocalDate.now().minusDays(3);
        LocalDate hace5Dias = LocalDate.now().minusDays(5);

        // Ayer
        registrar(ventas, vendedor, ayer.atTime(8, 15), catalogo,
                "Tinto", 4, "Queso pera", 2, "Gansito", 2);
        registrar(ventas, vendedor, ayer.atTime(10, 30), catalogo,
                "Club Social Original", 3, "Pony Malta", 2, "Maní moto", 2);
        registrar(ventas, vendedor, ayer.atTime(12, 20), catalogo,
                "De Todito Mix", 2, "Coca grande", 3, "Chocorramo", 2);
        registrar(ventas, vendedor, ayer.atTime(12, 45), catalogo,
                "Sanduche (pernil-pavo)", 2, "Gatorade", 2, "Trident Grande", 1);
        registrar(ventas, vendedor, ayer.atTime(15, 40), catalogo,
                "Maizitos Limón", 2, "Hit Botella", 2, "Cocosette", 2);
        registrar(ventas, vendedor, ayer.atTime(18, 5), catalogo,
                "Malboro Rojo", 3, "Halls Barra", 1, "Gol", 2);

        // Hace 2 días
        registrar(ventas, vendedor, hace2Dias.atTime(9, 10), catalogo,
                "Tinto", 3, "Brownies caseros", 2, "Leche", 1);
        registrar(ventas, vendedor, hace2Dias.atTime(12, 15), catalogo,
                "Doritos", 3, "Pony Malta", 2, "Festival", 3);
        registrar(ventas, vendedor, hace2Dias.atTime(13, 25), catalogo,
                "Margarita Pollo", 2, "Agua normal", 3, "Tostaco Picante", 2);
        registrar(ventas, vendedor, hace2Dias.atTime(16, 50), catalogo,
                "Jumbo Grande", 2, "Alfajor", 1, "Mani Especial Azul", 2);

        // Hace 3 días
        registrar(ventas, vendedor, hace3Dias.atTime(10, 5), catalogo,
                "Submarinos", 3, "Nucita", 4, "Bubbaloo", 6);
        registrar(ventas, vendedor, hace3Dias.atTime(13, 0), catalogo,
                "Golpe ranchero", 2, "Coca grande", 2, "Trocipollo", 2);
        registrar(ventas, vendedor, hace3Dias.atTime(17, 20), catalogo,
                "Lucky azul", 2, "Piel Roja", 3, "Maní Sal", 2);

        // Hace 5 días
        registrar(ventas, vendedor, hace5Dias.atTime(11, 15), catalogo,
                "Gala", 2, "Patacón Sal (Platanitos)", 2, "Maizitos Natural", 1);
        registrar(ventas, vendedor, hace5Dias.atTime(14, 30), catalogo,
                "Kinder Bueno", 2, "Barrilete", 5, "Tostiempanadas", 3);
    }

    /** pares = nombre del producto, cantidad, nombre, cantidad... */
    private static void registrar(VentaRepositorio ventas, Usuario vendedor, LocalDateTime fecha,
                                  Map<String, Producto> catalogo, Object... pares) {
        Venta v = new Venta(0, fecha, vendedor);
        for (int i = 0; i < pares.length; i += 2) {
            String nombre = (String) pares[i];
            Producto producto = catalogo.get(nombre);
            if (producto == null) {
                throw new IllegalStateException("Producto no encontrado en DatosDeEjemplo: " + nombre);
            }
            v.agregarLinea(producto, (Integer) pares[i + 1]);
        }
        ventas.guardar(v);
    }
}
