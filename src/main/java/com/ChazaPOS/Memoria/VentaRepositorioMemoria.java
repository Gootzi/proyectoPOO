package com.ChazaPOS.Memoria;

import com.ChazaPOS.Negocio.Venta;
import com.ChazaPOS.Negocio.VentaRepositorio;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ventas en memoria. Una venta confirmada es un registro histórico que no se edita,
 * por eso aquí se guarda la misma venta y no una copia.
 */
public class VentaRepositorioMemoria implements VentaRepositorio {

    private final Map<Integer, Venta> guardadas = new LinkedHashMap<>();
    private int siguienteCodigo = 1;

    @Override
    public Venta guardar(Venta v) {
        if (v == null) {
            throw new IllegalArgumentException("La venta no puede ser nula");
        }
        if (v.getCodigo() == 0) {
            v.setCodigo(siguienteCodigo);
        }
        siguienteCodigo = Math.max(siguienteCodigo, v.getCodigo() + 1);
        guardadas.put(v.getCodigo(), v);     // mismo código = reemplaza, no duplica
        return v;
    }

    /** Ventas con desde <= fecha <= hasta. */
    @Override
    public List<Venta> buscarFecha(LocalDateTime desde, LocalDateTime hasta) {
        List<Venta> resultado = new ArrayList<>();
        for (Venta v : guardadas.values()) {
            LocalDateTime f = v.getFechaHora();
            if (!f.isBefore(desde) && !f.isAfter(hasta)) {
                resultado.add(v);
            }
        }
        return resultado;
    }
}
