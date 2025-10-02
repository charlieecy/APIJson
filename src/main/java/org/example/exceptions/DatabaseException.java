package org.example.exceptions;

/**
 * Clase que representa las excepciones que puede lanzar la base de datos.
 * Es una extensión de UserException.
 * @see UserException
 */
public class DatabaseException extends UserException{

    public DatabaseException(String message) {
        super(message);
    }
}
