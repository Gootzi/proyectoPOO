package com.ChazaPOS.Memoria;

import com.ChazaPOS.Seguridad.Usuario;
import com.ChazaPOS.Seguridad.UsuarioRepositorio;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


public class UsuarioRepositorioMemoria implements UsuarioRepositorio {

    private final Map<Integer, Usuario> guardados = new LinkedHashMap<>();
    private int siguienteId = 1;

    @Override
    public Optional<Usuario> buscarUsuario(String nombreUsuario) {
        for (Usuario u : guardados.values()) {
            if (u.getNombreUsuario().equals(nombreUsuario)) {   
                return Optional.of(copiar(u));
            }
        }
        return Optional.empty();
    }

    @Override
    public List<Usuario> listar() {
        List<Usuario> resultado = new ArrayList<>();
        for (Usuario u : guardados.values()) {
            resultado.add(copiar(u));
        }
        return resultado;
    }

    @Override
    public Usuario guardar(Usuario usuario) {
        if (usuario == null) {
            throw new IllegalArgumentException("El usuario no puede ser nulo");
        }
        for (Usuario existente : guardados.values()) {
            if (existente.getNombreUsuario().equals(usuario.getNombreUsuario())
                    && existente.getId() != usuario.getId()) {
                throw new IllegalStateException("Ya existe el usuario " + usuario.getNombreUsuario());
            }
        }
        if (usuario.getId() == 0) {
            usuario.setId(siguienteId);
        }
        siguienteId = Math.max(siguienteId, usuario.getId() + 1);
        guardados.put(usuario.getId(), copiar(usuario));
        return usuario;
    }

    private Usuario copiar(Usuario u) {
        Usuario copia = new Usuario(u.getNombreUsuario(), u.getNombreCompleto(), u.getClaveHash(), u.getSalt(), u.getRol());
        copia.setId(u.getId());
        copia.setActivo(u.isActivo());
        return copia;
    }
}
