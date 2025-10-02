package org.example.storage;

import org.example.exceptions.StorageException;
import org.example.models.User;

import java.util.List;

/**
 * Interfaz que representa la función de escribir del storage de usuarios.
 */
public interface UserStorage {
    public void fileWrite(List<User> usersList, String filePath) throws StorageException;
}
