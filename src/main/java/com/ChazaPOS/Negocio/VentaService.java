package com.ChazaPOS.Negocio;

import com.ChazaPOS.Seguridad.AutenticacionService;
import com.ChazaPOS.Seguridad.Permiso;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class VentaService {
    private final VentaRepositorio ventas;
    private final ProductoRepositorio productos;
    private final AutenticacionService sesion;

    public VentaService(VentaRepositorio ventas, ProductoRepositorio productos, AutenticacionService sesion) {
        this.ventas = ventas;
        this.productos = productos;
        this.sesion = sesion;
    }

    public Venta nuevaVenta() {
        sesion.exigir(Permiso.REGISTRAR_VENTA);
        return new Venta(0, LocalDateTime.now(), sesion.getUsuarioActual());
    }

    public void agregarCarrito(Venta carrito, Producto p, int cantidad) {
        sesion.exigir(Permiso.REGISTRAR_VENTA);
        if (carrito == null || p == null) {
            throw new IllegalArgumentException("Faltan datos: el carrito y el producto son obligatorios");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        int totalPedido = carrito.cantidadDe(p.getCodigo()) + cantidad;
        if (!p.stock(totalPedido)) {
            throw new IllegalStateException("Stock insuficiente de " + p.getNombre());
        }
        carrito.agregarLinea(p, cantidad);
    }


    public Venta confirmar(Venta carrito) {
        sesion.exigir(Permiso.REGISTRAR_VENTA);
        if (carrito == null || carrito.getLineas().isEmpty()) {
            throw new IllegalStateException("El carrito está vacío");
        }

        List<Producto> afectados = new ArrayList<>();
        for (LineaVenta linea : carrito.getLineas()) {
            Producto p = productos.buscarCodigo(linea.getProductoCodigo())
                    .orElseThrow(() -> new IllegalStateException(
                            "El producto " + linea.getNombreProducto() + " ya no existe"));
            if (!p.stock(linea.getCantidad())) {
                throw new IllegalStateException("Stock insuficiente de " + p.getNombre());
            }
            afectados.add(p);
        }

        List<LineaVenta> lineas = carrito.getLineas();
        for (int i = 0; i < lineas.size(); i++) {
            Producto p = afectados.get(i);
            p.descontarStock(lineas.get(i).getCantidad());
            productos.guardar(p);
        }
        carrito.setFechaHora(LocalDateTime.now());
        return ventas.guardar(carrito);
    }

    public List<Venta> ventasEntre(LocalDateTime desde, LocalDateTime hasta) {
        sesion.exigir(Permiso.VER_ESTADISTICAS);
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new IllegalArgumentException("El rango de fechas no es válido");
        }
        return ventas.buscarFecha(desde, hasta);
    }

    public VentaRepositorio getVentas() {return ventas;}
    public ProductoRepositorio getProductos() {return productos;}
}
