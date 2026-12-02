package com.clinica.service;

import com.clinica.model.Buscable;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

public final class Filtros {
    private Filtros() {
    }

    public static <T> List<T> filtrar(Collection<? extends T> origen, Predicate<? super T> condicion) {
        List<T> resultado = new ArrayList<>();
        for (T elemento : origen) {
            if (condicion.test(elemento)) {
                resultado.add(elemento);
            }
        }
        return resultado;
    }

    public static <T extends Buscable> List<T> buscar(Collection<T> origen, String texto) {
        return filtrar(origen, elemento -> elemento.coincideCon(texto));
    }

    public static <T, K> Map<K, Integer> contarPor(Collection<T> origen, Function<? super T, K> clave) {
        Map<K, Integer> conteo = new LinkedHashMap<>();
        for (T elemento : origen) {
            conteo.merge(clave.apply(elemento), 1, Integer::sum);
        }
        return conteo;
    }
}
