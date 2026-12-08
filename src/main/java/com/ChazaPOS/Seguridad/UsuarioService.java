package com.ChazaPOS.Seguridad;

import java.util.List;

public class UsuarioService {
    private static final int CLAVE_MINIMA = 4;

    private final UsuarioRepositorio repo;
    private final AutenticacionService sesion;

    public UsuarioService(UsuarioRepositorio repo, AutenticacionService sesion) {
        this.repo = repo;
        this.sesion = sesion;
    }

    public List<Usuario> listar() {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        return repo.listar();
    }

    public Usuario crear(String nombreUsuario, String nombreCompleto, char[] clave, Rol rol) {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        if (nombreUsuario == null || nombreUsuario.isBlank())
            throw new IllegalArgumentException("El nombre de usuario es obligatorio");
        if (nombreCompleto == null || nombreCompleto.isBlank())
            throw new IllegalArgumentException("El nombre completo es obligatorio");
        if (rol == null)
            throw new IllegalArgumentException("Debe elegir un rol");
        validarClave(clave);
        if (repo.buscarUsuario(nombreUsuario).isPresent())
            throw new IllegalArgumentException("Ese nombre de usuario ya existe");
        String salt = ClaveUtil.nuevoSalt();
        return repo.guardar(new Usuario(nombreUsuario, nombreCompleto, ClaveUtil.hash(clave, salt), salt, rol));
    }

    public void cambiarRol(Usuario u, Rol nuevo) {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        if (u.getId() == sesion.getUsuarioActual().getId())
            throw new IllegalStateException("No puede cambiar su propio rol");
        if (u.getRol() == Rol.ADMINISTRADOR && u.isActivo() && nuevo != Rol.ADMINISTRADOR)
            exigirOtroAdministrador(u);
        u.setRol(nuevo);
        repo.guardar(u);
    }

    public void cambiarEstado(Usuario u, boolean activo) {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        if (u.getId() == sesion.getUsuarioActual().getId() && !activo)
            throw new IllegalStateException("No puede desactivar su propia cuenta");
        if (!activo && u.isActivo() && u.getRol() == Rol.ADMINISTRADOR)
            exigirOtroAdministrador(u);
        u.setActivo(activo);
        repo.guardar(u);
    }

    public void restablecerClave(Usuario u, char[] nueva) {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        validarClave(nueva);
        String salt = ClaveUtil.nuevoSalt();
        u.setClave(ClaveUtil.hash(nueva, salt), salt);
        repo.guardar(u);
    }

    private void validarClave(char[] clave) {
        if (clave == null || clave.length < CLAVE_MINIMA)
            throw new IllegalArgumentException("La clave debe tener al menos " + CLAVE_MINIMA + " caracteres");
    }

    /** Evita quedarse sin administradores: tiene que haber otro administrador activo además de 'u'. */
    private void exigirOtroAdministrador(Usuario u) {
        boolean hayOtro = repo.listar().stream()
                .anyMatch(x -> x.getId() != u.getId() && x.isActivo() && x.getRol() == Rol.ADMINISTRADOR);
        if (!hayOtro)
            throw new IllegalStateException("Debe quedar al menos un administrador activo");
    }
}
