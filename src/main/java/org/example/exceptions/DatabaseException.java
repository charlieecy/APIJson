package org.example.exceptions;

import org.example.dao.UserDao;
import org.example.repository.UserRepositoryImpl;

/**
 * Clase que representa las excepciones que puede lanzar la base de datos.
 * Es una extensión de UserException.
 * @see UserException
 * @see UserRepositoryImpl
 * @see UserDao
 */
public class DatabaseException extends UserException{

    public DatabaseException(String message) {
        super(message);
    }
}
