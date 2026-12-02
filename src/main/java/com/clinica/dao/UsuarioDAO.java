package com.clinica.dao;

import com.clinica.model.RolUsuario;
import com.clinica.model.Usuario;
import java.util.Optional;

public class UsuarioDAO {
    public boolean tablaExiste() {
        return SQL.entero("SELECT COUNT(*) FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_NAME = ?", "Usuario") > 0;
    }

    public Optional<Usuario> buscar(String nombreUsuario) {
        return SQL.uno("SELECT IdUsuario, NombreUsuario, NombreCompleto, Rol, Activo, ClaveHash FROM Usuario "
                + "WHERE NombreUsuario = ?",
                rs -> new Usuario(rs.getInt("IdUsuario"), SQL.texto(rs, "NombreUsuario"),
                        SQL.texto(rs, "NombreCompleto"), RolUsuario.desdeBD(SQL.texto(rs, "Rol")),
                        rs.getBoolean("Activo"), SQL.texto(rs, "ClaveHash")),
                nombreUsuario);
    }

    public void registrarAcceso(int idUsuario) {
        SQL.ejecutar("UPDATE Usuario SET UltimoAcceso = GETDATE() WHERE IdUsuario = ?", idUsuario);
    }
}
