package com.ChazaPOS.Memoria;

import com.ChazaPOS.Negocio.Producto;
import com.ChazaPOS.Negocio.ProductoRepositorio;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Guarda los productos en memoria: al cerrar el programa, se pierden.
 *
 * Imita a una base de datos en un punto importante: lo que guarda son COPIAS.
 * Si lees un producto, lo modificas y NO llamas a guardar(), el cambio no se conserva.
 * Así, un error de "olvidé guardar" se nota ahora y no recién cuando llegue SQLite.
 */
public class ProductoRepositorioMemoria implements ProductoRepositorio {

    private final Map<Integer, Producto> guardados = new LinkedHashMap<>();
    private int siguienteCodigo = 1;

    @Override
    public Optional<Producto> buscarCodigo(int codigo) {
        Producto p = guardados.get(codigo);
        return p == null ? Optional.empty() : Optional.of(copiar(p));
    }

    @Override
    public List<Producto> buscarNombre(String nombre) {
        String buscado = nombre == null ? "" : nombre.trim().toLowerCase();
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : guardados.values()) {
            if (p.isActivo() && p.getNombre().toLowerCase().contains(buscado)) {
                resultado.add(copiar(p));
            }
        }
        return resultado;
    }

    @Override
    public List<Producto> listar(boolean activos) {
        List<Producto> resultado = new ArrayList<>();
        for (Producto p : guardados.values()) {
            if (!activos || p.isActivo()) {
                resultado.add(copiar(p));
            }
        }
        return resultado;
    }

    @Override
    public Producto guardar(Producto p) {
        if (p == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo");
        }
        if (p.getCodigo() == 0) {
            p.setCodigo(siguienteCodigo);    // código nuevo; también se lo dejamos al objeto de quien llama
        }
        siguienteCodigo = Math.max(siguienteCodigo, p.getCodigo() + 1);
        guardados.put(p.getCodigo(), copiar(p));
        return p;
    }

    private Producto copiar(Producto p) {
        return new Producto(p.getCodigo(), p.getStock(), p.getStockMinimo(), p.getNombre(),
                p.getCategoria(), p.getRutaImagen(), p.isActivo(), p.getPrecio());
    }
}
