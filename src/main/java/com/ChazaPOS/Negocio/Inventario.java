package com.ChazaPOS.Negocio;

import com.ChazaPOS.Seguridad.AutenticacionService;
import com.ChazaPOS.Seguridad.Permiso;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

public class Inventario {

    private final Path carpeta;                 
    private final ProductoRepositorio repo;
    private final AutenticacionService sesion;

    public Inventario(Path carpeta, ProductoRepositorio repo, AutenticacionService sesion) {
        this.carpeta = Objects.requireNonNull(carpeta, "Falta la carpeta de imágenes");
        this.repo = Objects.requireNonNull(repo, "Falta el repositorio de productos");
        this.sesion = Objects.requireNonNull(sesion, "Falta el servicio de autenticación");
    }

    public List<Producto> listar() {
        sesion.exigir(Permiso.VER_INVENTARIO);
        return repo.listar(true);
    }

    public List<Producto> buscar(String texto) {
        sesion.exigir(Permiso.VER_INVENTARIO);
        return repo.buscarNombre(texto);
    }

    public List<Producto> conStockBajo() {
        return listar().stream().filter(Producto::stockBajo).toList();
    }

    
    public Optional<Producto> buscarPorCodigo(int codigo) {
        sesion.exigir(Permiso.VER_INVENTARIO);
        return repo.buscarCodigo(codigo);
    }

    
    public List<Producto> listarTodos() {
        sesion.exigir(Permiso.GESTIONAR_PRODUCTOS);
        return repo.listar(false);
    }

    public void activar(Producto p) {
        sesion.exigir(Permiso.GESTIONAR_PRODUCTOS);
        validarNoNulo(p);
        p.setActivo(true);
        repo.guardar(p);
    }

    public Producto guardar(Producto p, Path imagen) {
        sesion.exigir(Permiso.GESTIONAR_PRODUCTOS);
        validar(p);

        String rutaCopiada = null;
        if (imagen != null) {
            rutaCopiada = copiarImagen(imagen);
            p.setRutaImagen(rutaCopiada);
        }
        try {
            return repo.guardar(p);
        } catch (RuntimeException e) {
            borrarSilencioso(rutaCopiada);      
            throw e;
        }
    }

    public void desactivar(Producto p) {
        sesion.exigir(Permiso.GESTIONAR_PRODUCTOS);
        validarNoNulo(p);
        p.setActivo(false);
        repo.guardar(p);
    }

    public void reponerStock(Producto p, int cantidad) {
        sesion.exigir(Permiso.GESTIONAR_PRODUCTOS);
        validarNoNulo(p);
        p.aumentarStock(cantidad);              
        repo.guardar(p);
    }

    private void validarNoNulo(Producto p) {
        if (p == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
    }

    private void validar(Producto p) {
        validarNoNulo(p);
        if (p.getNombre() == null || p.getNombre().isBlank()) {
            throw new IllegalArgumentException("El producto necesita un nombre.");
        }
        if (p.getPrecio() <= 0) {
            throw new IllegalArgumentException("El precio debe ser mayor que cero.");
        }
        if (p.getStock() < 0 || p.getStockMinimo() < 0) {
            throw new IllegalArgumentException("El stock y el stock mínimo no pueden ser negativos.");
        }
    }

    
    private String copiarImagen(Path origen) {
        try {
            Files.createDirectories(carpeta);
            String nombre = origen.getFileName().toString();
            String extension = nombre.contains(".") ? nombre.substring(nombre.lastIndexOf('.')) : "";
            Path destino = carpeta.resolve(UUID.randomUUID() + extension);
            Files.copy(origen, destino, StandardCopyOption.REPLACE_EXISTING);
            return destino.toString();
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo copiar la imagen " + origen, e);
        }
    }

    private void borrarSilencioso(String ruta) {
        if (ruta == null) return;
        try {
            Files.deleteIfExists(Path.of(ruta));
        } catch (IOException ignorado) {
            
        }
    }

    public Path getCarpeta() {
        return carpeta;
    }

    public ProductoRepositorio getRepo() {
        return repo;
    }
}
