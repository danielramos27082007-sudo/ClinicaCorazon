package com.clinica.util;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public final class Seguridad {
    private Seguridad() {
    }

    public static String hash(String usuario, String clave) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] bytes = sha.digest((usuario.trim().toLowerCase() + ":" + clave).getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(bytes);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 no disponible", e);
        }
    }

    public static boolean iguales(String a, String b) {
        return a != null && b != null && MessageDigest.isEqual(a.trim().toLowerCase().getBytes(StandardCharsets.UTF_8),
                b.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
    }
}
