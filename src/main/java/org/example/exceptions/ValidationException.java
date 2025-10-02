package org.example.exceptions;

import org.example.validator.UserValidatorImpl;

/**
 * Clase que representa las excepciones que puede devolver el validador de usuarios.
 * Es una extensión de UserException.
 * @see UserException
 * @see UserValidatorImpl
 */
public class ValidationException extends UserException{

    public ValidationException(String message) {
        super(message);
    }
}
