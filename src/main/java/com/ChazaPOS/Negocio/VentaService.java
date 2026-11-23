package com.ChazaPOS.Negocio;

public class VentaService {
    private final VentaRepositorio ventas;
    private final ProductoRepositorio productos;
    private final AutenticacionService sesion;

    public VentaService(VentaRepositorio ventas, ProductoRepositorio productos, AutenticacionService sesion){
        this.ventas = ventas;
        this.sesion = sesion;
        this.productos = productos;
    }

    public Venta nuevaVenta() {
        sesion.exigir(Permiso.REGISTRAR_VENTA);
        return new Venta(sesion.getUsuarioActual);
    }

    public void agregarCarrito(Venta carrito, Producto p, int cantidad) {
        if (carrito != null && p != null) {
            carrito.agregarLinea(p, cantidad);
        }
        else{
            throw new IllegalStateException("Stock Insuficiente");
        }
    }

    public Venta confirmar(Venta carrito) {
        if (carrito != null && ventas != null) {
            return ventas.guardar(carrito);
        }
        return carrito;
    }

    public VentaRepositorio getVentas() {return ventas;}
    public void setVentas(VentaRepositorio ventas) {this.ventas = ventas;}
    public ProductoRepositorio getProductos() {return productos;}
    public void setProductos(ProductoRepositorio productos) {this.productos = productos;}
}
