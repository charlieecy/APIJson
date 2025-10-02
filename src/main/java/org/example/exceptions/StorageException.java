package org.example.exceptions;
import org.example.storage.UserStorageImpl;

/**
 * Clase que representa las excepciones que puede devolver el storage de usuarios.
 * Es una extensión de UserException.
 * @see UserException
 * @see UserStorageImpl
 */
public class StorageException extends UserException{

    public StorageException(String message) {
        super(message);
    }
}
