package com.ChazaPOS.Seguridad;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepositorio {
    Optional<Usuario> buscarUsuario(String nombreUsuario);
    List<Usuario> listar();
    Usuario guardar(Usuario usuario);
}
