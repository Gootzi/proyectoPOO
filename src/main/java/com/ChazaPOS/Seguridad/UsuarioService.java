package com.ChazaPOS.Seguridad;

import java.util.List;

/** Gestión de quién puede entrar a la app (solo administrador). */
public class UsuarioService {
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
        if (repo.buscarPorNombreUsuario(nombreUsuario).isPresent())
            throw new IllegalArgumentException("Ese nombre de usuario ya existe");
        String salt = ClaveUtil.nuevoSalt();
        return repo.guardar(new Usuario(nombreUsuario, nombreCompleto, ClaveUtil.hash(clave, salt), salt, rol));
    }

    public void cambiarRol(Usuario u, Rol nuevo) {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        u.setRol(nuevo);
        repo.guardar(u);
    }

    public void cambiarEstado(Usuario u, boolean activo) {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        if (u.getId() == sesion.getUsuarioActual().getId() && !activo)
            throw new IllegalStateException("No puede desactivar su propia cuenta");
        u.setActivo(activo);
        repo.guardar(u);
    }

    public void restablecerClave(Usuario u, char[] nueva) {
        sesion.exigir(Permiso.GESTIONAR_USUARIOS);
        String salt = ClaveUtil.nuevoSalt();
        u.setClave(ClaveUtil.hash(nueva, salt), salt);
        repo.guardar(u);
    }
}
