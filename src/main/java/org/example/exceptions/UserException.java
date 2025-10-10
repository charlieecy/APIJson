package org.example.exceptions;

/**
 * Clase que representa las excepciones de dominio creadas para el modelo de usuario.
 * @see Exception
 * @see DatabaseException
 * @see StorageException
 * @see APIException
 * @see ValidationException
 */
public class UserException extends Exception {
    public UserException(String message){
        super(message);
    }
}
