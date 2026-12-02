package com.clinica.service;

import com.clinica.dao.UsuarioDAO;
import com.clinica.model.Usuario;
import com.clinica.util.Seguridad;
import com.clinica.util.Sesion;

public class UsuarioService {
    public static final int INTENTOS_MAXIMOS = 3;

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private int intentosFallidos;

    public boolean tablaLista() {
        return usuarioDAO.tablaExiste();
    }

    public Usuario iniciarSesion(String nombreUsuario, String clave) {
        if (nombreUsuario == null || nombreUsuario.isBlank() || clave == null || clave.isEmpty()) {
            throw new ValidacionException("Escribe tu usuario y tu contraseña.");
        }
        Usuario usuario = usuarioDAO.buscar(nombreUsuario.trim().toLowerCase()).orElse(null);
        if (usuario == null || !Seguridad.iguales(usuario.getClaveHash(), Seguridad.hash(nombreUsuario, clave))) {
            intentosFallidos++;
            int quedan = INTENTOS_MAXIMOS - intentosFallidos;
            throw new ValidacionException(quedan > 0
                    ? "Usuario o contraseña incorrectos. Te quedan " + quedan + " intento(s)."
                    : "Usuario o contraseña incorrectos.");
        }
        if (!usuario.isActivo()) {
            throw new ValidacionException("El usuario " + usuario.getNombreUsuario() + " está desactivado.");
        }
        intentosFallidos = 0;
        usuarioDAO.registrarAcceso(usuario.getId());
        Sesion.iniciar(usuario);
        return usuario;
    }

    public boolean bloqueado() {
        return intentosFallidos >= INTENTOS_MAXIMOS;
    }

    public void desbloquear() {
        intentosFallidos = 0;
    }
}
