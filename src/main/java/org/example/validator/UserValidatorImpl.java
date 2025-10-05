package org.example.validator;

import org.example.exceptions.ValidationException;
import org.example.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Implementación de un validador que comprueba si los datos de un usuario son correctos.
 * @see UserValidator
 */
public class UserValidatorImpl implements UserValidator {
    private final Logger logger = LoggerFactory.getLogger(UserValidatorImpl.class);

    /**
     * Función que comprueba si los datos de un usuario son correctos.
     * @param user el usuario a validar.
     * @throws ValidationException en caso de no cumplir con alguna de las normas de validación.
     */
    @Override
    public boolean validate(User user) throws ValidationException {
        if (user.getId() < 1){
            logger.error("VALIDATOR: El id no puede ser menor a 1");
            throw new ValidationException("El id no puede ser menor a 1");
        }

        if (user.getName().isEmpty() || user.getName().isBlank() || user.getName().length() > 50){
            logger.error("VALIDATOR: El nombre no puede estar vacío ni tener más de 50 caracteres");
            throw new ValidationException("El nombre no puede estar vacío ni tener más de 50 caracteres");
        }

        if (user.getUsername().isEmpty() || user.getUsername().isBlank() || user.getUsername().length() > 50){
            logger.error("VALIDATOR: El nick no puede estar vacío ni tener más de 50 caracteres");
            throw new ValidationException("El nick no puede estar vacío ni tener más de 50 caracteres");
        }

        if (user.getEmail().isEmpty() || user.getEmail().isBlank() || user.getEmail().length() > 100){
            logger.error("VALIDATOR: El correo electrónico no puede estar vacío ni tener más de 100 caracteres");
            throw new ValidationException("El correo electrónico no puede estar vacío ni tener más de 100 caracteres");
        }

        return true;
    }
}
