package org.example.exceptions;

import org.example.rest.UserApiDAO;
import org.example.rest.UserApiRepositoryImpl;

/**
 * Clase que representa las excepciones que puede lanzar API.
 * Es una extensión de UserException.
 * @see UserException
 * @see UserApiRepositoryImpl
 * @see UserApiDAO
 */
public class APIException extends UserException {

    public APIException(String message) {
        super(message);
    }
}
