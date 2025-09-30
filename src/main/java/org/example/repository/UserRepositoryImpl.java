package org.example.repository;

import org.example.models.User;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de usuarios, encargado de realizar las operaciones CRUD con respecto
 * a la base de datos local.
 * @see CRUDRepository
 * @see UserRepository
 * @see org.example.dao.UserDao
 */
public class UserRepositoryImpl implements UserRepository {
    @Override
    public List<User> getAll() {
        return List.of();
    }

    @Override
    public Optional<User> getById(Long aLong) {
        return Optional.empty();
    }

    @Override
    public int save(User entity) {
        return 0;
    }

    @Override
    public int update(User entity) {
        return 0;
    }

    @Override
    public int delete(Long aLong) {
        return 0;
    }
}
