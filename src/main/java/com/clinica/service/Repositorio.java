package com.clinica.service;

import com.clinica.model.Entidad;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

public class Repositorio<T extends Entidad> {
    private final Map<Integer, T> elementos = new LinkedHashMap<>();

    public void reemplazarTodo(Collection<? extends T> nuevos) {
        elementos.clear();
        for (T elemento : nuevos) {
            agregar(elemento);
        }
    }

    public void agregar(T elemento) {
        elementos.put(elemento.getId(), elemento);
    }

    public boolean quitar(int id) {
        return elementos.remove(id) != null;
    }

    public Optional<T> obtener(int id) {
        return Optional.ofNullable(elementos.get(id));
    }

    public boolean contiene(int id) {
        return elementos.containsKey(id);
    }

    public List<T> todos() {
        return new ArrayList<>(elementos.values());
    }

    public List<T> filtrar(Predicate<? super T> condicion) {
        return Filtros.filtrar(elementos.values(), condicion);
    }

    public int tamano() {
        return elementos.size();
    }

    public boolean estaVacio() {
        return elementos.isEmpty();
    }

    public void limpiar() {
        elementos.clear();
    }
}
