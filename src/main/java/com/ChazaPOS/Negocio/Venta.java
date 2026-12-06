package com.ChazaPOS.Negocio;

import com.ChazaPOS.Seguridad.Usuario;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Venta {
    private int codigo;
    private LocalDateTime fechaHora;
    private Usuario vendedor;
    private List<LineaVenta> lineas;

    public Venta(int codigo, LocalDateTime fechaHora, Usuario vendedor) {
        this.codigo = codigo;
        this.fechaHora = fechaHora != null ? fechaHora : LocalDateTime.now();
        this.vendedor = vendedor;
        this.lineas = new ArrayList<>();
    }

    public void agregarLinea(Producto p, int cantidad) {
        if (p == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser positiva");
        }
        for (LineaVenta l : lineas) {
            if (l.getProductoCodigo() == p.getCodigo()) {
                l.sumarCantidad(cantidad);
                return;
            }
        }
        lineas.add(new LineaVenta(p, cantidad));
    }

    public int cantidadDe(int codigoProducto) {
        for (LineaVenta l : lineas) {
            if (l.getProductoCodigo() == codigoProducto) {
                return l.getCantidad();
            }
        }
        return 0;
    }

    public void cargarLineas(LineaVenta l) {
        if (lineas == null) {
            lineas = new ArrayList<>();
        }
        if (l != null) {
            lineas.add(l);
        }
    }

    public double total() {
        double total = 0.0;
        if (lineas != null) {
            for (LineaVenta l : lineas) {
                if (l != null) {
                    total += l.subtotal();
                }
            }
        }
        return total;
    }

    public List<LineaVenta> getLineas() {
        return Collections.unmodifiableList(lineas);  
    }

    public void setLineas(List<LineaVenta> lineas) {this.lineas = lineas != null ? lineas : new ArrayList<>();}
    public int getCodigo() {return codigo;}
    public void setCodigo(int codigo) {this.codigo = codigo;}
    public LocalDateTime getFechaHora() {return fechaHora;}
    public void setFechaHora(LocalDateTime fechaHora) {this.fechaHora = fechaHora;}
    public Usuario getVendedor() {return vendedor;}
    public void setVendedor(Usuario vendedor) {this.vendedor = vendedor;}
}
