package com.ChazaPOS.Seguridad;

/** Guarda quién está logueado y responde "¿puede hacer esto?". Todos los servicios la consultan. */
public class AutenticacionService {
    private final UsuarioRepositorio usuarios;
    private Usuario actual;

    public AutenticacionService(UsuarioRepositorio usuarios) { this.usuarios = usuarios; }

    public Usuario ingresar(String nombreUsuario, char[] clave) {
        Usuario u = usuarios.buscarPorNombreUsuario(nombreUsuario)
                .filter(Usuario::isActivo)
                .filter(x -> ClaveUtil.verificar(clave, x.getSalt(), x.getClaveHash()))
                .orElseThrow(() -> new AccesoDenegadoException("Usuario o clave incorrectos"));
        this.actual = u;
        return u;
    }

    public void cerrarSesion() { actual = null; }

    public Usuario getUsuarioActual() {
        if (actual == null) throw new AccesoDenegadoException("No hay sesión iniciada");
        return actual;
    }

    public boolean puede(Permiso p) { return actual != null && actual.tiene(p); }

    /** La interfaz oculta botones, pero la regla real vive aquí: el servicio nunca confía en la UI. */
    public void exigir(Permiso p) {
        if (!puede(p)) throw new AccesoDenegadoException("No tiene permiso para: " + p);
    }
}
