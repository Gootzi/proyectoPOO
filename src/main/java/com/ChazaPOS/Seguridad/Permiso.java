package com.ChazaPOS.Seguridad;

/** Acciones concretas que el sistema puede restringir. */
public enum Permiso {
    VER_INVENTARIO,
    REGISTRAR_VENTA,
    GENERAR_RECIBO,
    GESTIONAR_PRODUCTOS,   // crear, editar, desactivar, ajustar stock
    VER_ESTADISTICAS,
    EXPORTAR_EXCEL,
    GESTIONAR_USUARIOS
}
