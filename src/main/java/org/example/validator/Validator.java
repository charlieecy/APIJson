package org.example.validator;

import org.example.exceptions.ValidationException;

/**
 * Interfaz que representa un validador de objetos.
 * @param <T> el objeto a validar.
 * @see ValidationException
 */
public interface Validator<T> {
    boolean validate(T user) throws ValidationException;
}
