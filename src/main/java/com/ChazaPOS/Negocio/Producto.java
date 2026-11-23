package com.ChazaPOS.Negocio;

public abstract class Producto {
    private int codigo,stock,stockMinimo;
    private String nombre,categoria,rutaImagen;
    private boolean activo = true;
    private double precio;

    public Producto(int codigo, int stock, int stockMinimo, String nombre, String categoria, String rutaImagen,
            boolean activo, double precio) {
        this.codigo = codigo;
        this.stock = stock;
        this.stockMinimo = stockMinimo;
        this.nombre = nombre;
        this.categoria = categoria;
        this.rutaImagen = rutaImagen;
        this.activo = activo;
        this.precio = precio;
    }

    public boolean stock(int cantidad){
        if (cantidad <= cantidad && activo){return true;}
        else{return false;}
    };

    public boolean stockBajo(){
        if (stock < 3){return true;}
        else{return false;}
    };

    public void descontarStock(int cantidad){
        if (cantidad <=0){
            throw new IllegalArgumentException("Cantidad debe ser positiva");
        }
        else if (stock < cantidad){
            throw new IllegalArgumentException("Stock insuficiente");
        }
        else{stock -= cantidad;};
    };

    public void aumentarStock(int cantidad){
        if (cantidad <=0){
            throw new IllegalArgumentException("Cantidad debe ser positiva");
        }
        else{stock += cantidad;}
    }


    public int getCodigo() {return codigo;}
    public void setCodigo(int codigo) {this.codigo = codigo;}
    public int getStock() {return stock;}
    public void setStock(int stock) {this.stock = stock;}
    public int getStockMinimo() {return stockMinimo;}
    public void setStockMinimo(int stockMinimo) {this.stockMinimo = stockMinimo;}
    public String getNombre() {return nombre;}
    public void setNombre(String nombre) {this.nombre = nombre;}
    public String getCategoria() {return categoria;}
    public void setCategoria(String categoria) {this.categoria = categoria;}
    public String getRutaImagen() {return rutaImagen;}
    public void setRutaImagen(String rutaImagen) {this.rutaImagen = rutaImagen;}
    public boolean isActivo() {return activo;}
    public void setActivo(boolean activo) {this.activo = activo;};
    public void setPrecio(double precio) {this.precio = precio;}
    public double getPrecio() {return precio;}
    
}
