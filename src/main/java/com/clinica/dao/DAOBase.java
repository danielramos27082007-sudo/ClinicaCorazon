package com.clinica.dao;

import com.clinica.model.Entidad;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public abstract class DAOBase<T extends Entidad> implements DAO<T, Integer> {
    protected abstract T mapear(ResultSet rs) throws SQLException;

    protected abstract String consultaBase();

    protected abstract String columnaId();

    protected List<T> consultarLista(String sql, Object... parametros) {
        return SQL.lista(sql, this::mapear, parametros);
    }

    protected Optional<T> consultarUno(String sql, Object... parametros) {
        return SQL.uno(sql, this::mapear, parametros);
    }

    protected int contar(String sql, Object... parametros) {
        return SQL.entero(sql, parametros);
    }

    @Override
    public Optional<T> buscarPorId(Integer id) {
        return consultarUno(consultaBase() + " WHERE " + columnaId() + " = ?", id);
    }
}
