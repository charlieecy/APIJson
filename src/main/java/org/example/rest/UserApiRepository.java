package org.example.rest;


import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.example.models.User;
import org.example.repository.UserRepository;

import java.util.List;

public class UserApiRepository implements UserRepository {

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
}
