package com.clinica.service;

import java.util.List;

public class ValidacionException extends IllegalArgumentException {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }

    public ValidacionException(List<String> errores) {
        super("• " + String.join("\n• ", errores));
    }
}
