package com.clinica.util;

import com.clinica.model.Usuario;

public final class Sesion {
    private static Usuario actual;

    private Sesion() {
    }

    public static void iniciar(Usuario usuario) {
        actual = usuario;
    }

    public static void cerrar() {
        actual = null;
    }

    public static Usuario actual() {
        return actual;
    }

    public static boolean puedeVer(String modulo) {
        return actual != null && actual.puedeVer(modulo);
    }
}
