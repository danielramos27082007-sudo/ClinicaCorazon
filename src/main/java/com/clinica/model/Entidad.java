package com.clinica.model;

public interface Entidad {
    Integer getId();

    void setId(Integer id);

    default boolean esNueva() {
        return getId() == null || getId() <= 0;
    }
}
