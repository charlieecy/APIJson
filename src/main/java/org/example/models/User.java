package org.example.models;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Modelo de usuario.
 * Cada usuario tiene un id (id), un nombre (name), un nombre de usuario (username) y una dirección de correo electrónico (email).
 */
@Data
@AllArgsConstructor
public final class User {
    private Long id;
    private String name;
    private String username;
    private String email;
}
