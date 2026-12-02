package com.clinica.dao;

import com.clinica.model.Entidad;
import java.util.List;
import java.util.Optional;

public interface DAO<T extends Entidad, ID> {
    List<T> listar();

    Optional<T> buscarPorId(ID id);

    T insertar(T entidad);

    boolean actualizar(T entidad);

    boolean eliminar(ID id);

    default T guardar(T entidad) {
        if (entidad.esNueva()) {
            return insertar(entidad);
        }
        actualizar(entidad);
        return entidad;
    }
}
