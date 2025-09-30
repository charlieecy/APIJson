package org.example.dao;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * Entidad de usuario, para guardarlos en la base de datos local.
 * Cada entidad de usuario tiene un id (id), un nombre (name), un nombre de usuario (username) y una dirección de correo electrónico (email), una fecha de creación (createdAt) y una fecha de acatualización (updatedAt).
 */
@Data
@AllArgsConstructor
public class UserEntity {
    private Long id;
    private String name;
    private String username;
    private String email;
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt = LocalDateTime.now();
}
