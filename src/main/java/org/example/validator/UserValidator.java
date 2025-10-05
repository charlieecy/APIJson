package org.example.validator;

import org.example.exceptions.ValidationException;
import org.example.models.User;

/**
 * Interfaz que representa un validador de usuarios.
 * @see User
 * @see Validator
 * @see ValidationException
 */
public interface UserValidator extends Validator<User> {
    boolean validate(User user) throws ValidationException;
}
