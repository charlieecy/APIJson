package org.example.exceptions;

/**
 * Clase que representa las excepciones que puede devolver el storage de usuarios.
 * Es una extensión de UserException.
 * @see UserException
 */
public class StorageException extends UserException{

    public StorageException(String message) {
        super(message);
    }
}
