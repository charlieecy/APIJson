package org.example.service;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.example.exceptions.StorageException;
import org.example.models.User;
import org.example.repository.UserRepository;
import org.example.repository.UserRepositoryImpl;
import org.example.rest.UserApiRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserServiceImpl implements UserService {
    private final UserRepositoryImpl localRepository;
    private final UserApiRepositoryImpl apiRepository;
    

    private final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    @Override
    public Single<List<User>> getAll() {
        return null;
    }

    @Override
    public Maybe<User> getById(Long aLong) {
        return null;
    }

    @Override
    public Single<User> save(User user) {
        return null;
    }

    @Override
    public Single<User> update(User user) {
        return null;
    }

    @Override
    public Single<User> deleteById(Long aLong) {
        return null;
    }

    @Override
    public void fileWrite(List<User> usersList, String filePath) throws StorageException {

    }
}
