package org.example.repository;

import org.example.models.User;

/**
 * Interfaz que implementa CRUDRepository y la concreta para las necesidades de nuestro programa.
 * @see CRUDRepository
 * @see User
 */
public interface UserRepository extends CRUDRepository<User, Long> {
}
