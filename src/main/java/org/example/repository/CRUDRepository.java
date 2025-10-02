package org.example.repository;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz que representa las operaciones típicas de un CRUD.
 * @param <T> tipo genérico (modelo de datos empleado).
 * @param <ID> tipo del id de cada objeto.
 */
public interface CRUDRepository<T, ID> {
    Single<List<T>> getAll();
    Maybe<T> getById(ID id);
    Single<T> save(T user);
    Single<T> update(T user);
    Single<T> deleteById(ID id);
}
