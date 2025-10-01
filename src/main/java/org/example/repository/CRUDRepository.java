package org.example.repository;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz que representa las operaciones típicas de un CRUD.
 * @param <T> tipo genérico (modelo de datos empleado).
 * @param <ID> tipo del id de cada objeto.
 */
public interface CRUDRepository<T, ID> {
    List<T> getAll();
    Optional<T> getById(ID id);
    Optional<T> save(T user);
    Optional<T> update(T user);
    Optional<T> deleteById(ID id);
}
