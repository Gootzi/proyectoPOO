package com.ChazaPOS.Seguridad;

import java.util.EnumSet;
import java.util.Set;

/** Cada rol es un conjunto de permisos: para dar o quitar capacidades solo se edita aquí. */
public enum Rol {
    ADMINISTRADOR(EnumSet.allOf(Permiso.class)),
    TRABAJADOR(EnumSet.of(Permiso.VER_INVENTARIO, Permiso.REGISTRAR_VENTA, Permiso.GENERAR_RECIBO));

    private final Set<Permiso> permisos;

    Rol(Set<Permiso> permisos) { this.permisos = permisos; }

    public boolean tiene(Permiso p) { return permisos.contains(p); }
}
