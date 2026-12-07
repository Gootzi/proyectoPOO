package com.ChazaPOS;

import com.ChazaPOS.Negocio.Inventario;
import com.ChazaPOS.Negocio.ProductoRepositorio;
import com.ChazaPOS.Negocio.VentaRepositorio;
import com.ChazaPOS.Negocio.VentaService;
import com.ChazaPOS.Persistencia.DatosDeEjemplo;
import com.ChazaPOS.Persistencia.ProductoRepositorioMemoria;
import com.ChazaPOS.Persistencia.UsuarioRepositorioMemoria;
import com.ChazaPOS.Persistencia.VentaRepositorioMemoria;
import com.ChazaPOS.Reportes.EstadisticasService;
import com.ChazaPOS.Reportes.ExportadorCSV;
import com.ChazaPOS.Reportes.ExportadorTexto;
import com.ChazaPOS.Seguridad.AutenticacionService;
import com.ChazaPOS.Seguridad.UsuarioRepositorio;
import com.ChazaPOS.Seguridad.UsuarioService;
import java.nio.file.Path;

/**
 * Aquí se "arma" todo el sistema: se crean los repositorios y luego los servicios que los usan.
 * Es el ÚNICO lugar que decide con qué se guardan los datos.
 *
 * La interfaz gráfica solo pide los servicios que necesita:
 *     Aplicacion app = Aplicacion.enMemoria(true);
 *     new VentanaLogin(app.getAutenticacion(), ...);
 * y nunca toca un repositorio.
 *
 * Cuando exista la versión con SQLite, se agrega otro método (por ejemplo conSQLite) que cree los
 * repositorios SQLite; los servicios y la interfaz no cambian.
 */
public class Aplicacion {

    private final AutenticacionService autenticacion;
    private final UsuarioService usuarios;
    private final Inventario inventario;
    private final VentaService ventas;
    private final EstadisticasService estadisticas;
    private final ExportadorCSV exportadorCSV = new ExportadorCSV();
    private final ExportadorTexto exportadorTexto = new ExportadorTexto();

    private Aplicacion(UsuarioRepositorio usuariosRepo, ProductoRepositorio productosRepo, VentaRepositorio ventasRepo) {
        this.autenticacion = new AutenticacionService(usuariosRepo);
        this.usuarios = new UsuarioService(usuariosRepo, autenticacion);
        this.inventario = new Inventario(Path.of("datos", "imagenes"), productosRepo, autenticacion);
        this.ventas = new VentaService(ventasRepo, productosRepo, autenticacion);
        this.estadisticas = new EstadisticasService(ventasRepo, productosRepo);
    }

    /**
     * Sistema completo con los datos guardados en memoria (se pierden al cerrar).
     * @param conDatosDeEjemplo si es true, carga usuarios, productos y ventas de prueba
     *                          (ver DatosDeEjemplo para los usuarios y claves de desarrollo)
     */
    public static Aplicacion enMemoria(boolean conDatosDeEjemplo) {
        UsuarioRepositorio usuariosRepo = new UsuarioRepositorioMemoria();
        ProductoRepositorio productosRepo = new ProductoRepositorioMemoria();
        VentaRepositorio ventasRepo = new VentaRepositorioMemoria();
        if (conDatosDeEjemplo) {
            DatosDeEjemplo.cargar(usuariosRepo, productosRepo, ventasRepo);
        }
        return new Aplicacion(usuariosRepo, productosRepo, ventasRepo);
    }

    public AutenticacionService getAutenticacion() {return autenticacion;}
    public UsuarioService getUsuarios() {return usuarios;}
    public Inventario getInventario() {return inventario;}
    public VentaService getVentas() {return ventas;}
    public EstadisticasService getEstadisticas() {return estadisticas;}
    public ExportadorCSV getExportadorCSV() {return exportadorCSV;}
    public ExportadorTexto getExportadorTexto() {return exportadorTexto;}
}
