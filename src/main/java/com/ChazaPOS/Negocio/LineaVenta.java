package com.ChazaPOS.Negocio;

public class LineaVenta {
    private final String nombreProducto;
    private final double precio;
    private int cantidad;
    private final int productoCodigo;

    public LineaVenta(Producto p, int cantidad) {
        this.productoCodigo = p.getCodigo();
        this.nombreProducto = p.getNombre();
        this.precio = p.getPrecio();
        this.cantidad = cantidad;
    }

    public LineaVenta(int productoCodigo, String nombreProducto, double precio, int cantidad) {
        this.productoCodigo = productoCodigo;
        this.nombreProducto = nombreProducto;
        this.precio = precio;
        this.cantidad = cantidad;
    }

    public double subtotal() {
        return precio * cantidad;
    }

    public void sumarCantidad(int extra) {
        this.cantidad += extra;
    }

    public String getNombreProducto() {return nombreProducto;}
    public double getPrecio() {return precio;}
    public int getCantidad() {return cantidad;}
    public void setCantidad(int cantidad) {this.cantidad = cantidad;}
    public int getProductoCodigo() {return productoCodigo;}
}
