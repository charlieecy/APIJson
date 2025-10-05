package org.example.storage;

import io.reactivex.rxjava3.core.Single;
import org.example.exceptions.StorageException;
import org.example.models.User;

import java.util.List;

/**
 * Interfaz que representa la función de escribir del storage de usuarios.
 */
public interface UserStorage {
    public Single<Integer> fileWrite(List<User> usersList, String filePath) throws StorageException;
}
