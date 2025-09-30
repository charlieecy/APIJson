package org.example.repository;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Optional;

public interface CRUDRepository<T, ID> {
    List<T> getAll();
    Optional<T> getById(ID id);
    int save(T entity);
    int update(T entity);
    int delete(ID id);
}
