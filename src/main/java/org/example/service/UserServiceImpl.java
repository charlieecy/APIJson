package org.example.service;

import com.github.benmanes.caffeine.cache.Cache;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.example.exceptions.StorageException;
import org.example.exceptions.UserException;
import org.example.models.User;
import org.example.repository.UserRepositoryImpl;
import org.example.rest.UserApiRepositoryImpl;
import org.example.storage.UserStorageImpl;
import org.example.validator.UserValidatorImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserServiceImpl implements UserService {
    private final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);

    private final UserRepositoryImpl localRepository;
    private final UserApiRepositoryImpl remoteRepository;
    private final Cache<Long, User> cache;
    private final UserValidatorImpl validator;
    private final UserStorageImpl storage;

    public UserServiceImpl(UserRepositoryImpl localRepository, UserApiRepositoryImpl remoteRepository, Cache<Long, User> cache, UserValidatorImpl validator, UserStorageImpl storage) {
        this.localRepository = localRepository;
        this.remoteRepository = remoteRepository;
        this.cache = cache;
        this.validator = validator;
        this.storage = storage;
    }

    @Override
    public Single<List<User>> getAll() {
        logger.debug("SERVICE: Obteniendo todos los usuarios");

        // Obtenemos los usuarios desde la base de datos local
        return localRepository.getAll()
                .flatMap(localUsers -> {
                    if (!localUsers.isEmpty()) {
                        // Si la base de datos local ya tiene usuarios, los devolvemos directamente
                        return Single.just(localUsers);
                    } else {
                        // Si la base de datos local está vacía, consultamos la API
                        return remoteRepository.getAll()
                                .flatMap(remoteUsers -> {
                                    if (!remoteUsers.isEmpty()) {
                                        // Guardamos los usuarios obtenidos en la base de datos local
                                        remoteUsers.forEach(localRepository::save);
                                        logger.info("Usuarios cargados desde la API y guardados en la base de datos local");
                                    }
                                    // Devolvemos la lista obtenida desde la API (aunque esté vacía)
                                    return Single.just(remoteUsers);
                                });
                    }
                })
                .onErrorResumeNext(error -> {
                    // Capturamos cualquier error de la base de datos o de la API y lo transformamos en UserException
                    logger.error("Error al obtener los usuarios", error);
                    return Single.error(new UserException("Error al obtener los usuarios"));
                });
    }


    @Override
    public Maybe<User> getById(Long id) {
        var cacheUser = cache.getIfPresent(id);
        if (cacheUser != null) {
            return Maybe.just(cacheUser);   //Si está en la caché, lo devolvemos
        }

        var repoUser =  localRepository.getById(id) //Si no está en caché, buscamos en repositorio local
                .doOnSuccess(user -> cache.put(id, user)) //En caso de estar, lo ponemos en la caché y repoUser toma el valor del usuario encontrado
                .switchIfEmpty(Maybe.defer(() ->    //En caso de no estar (localRepository.getById(id) nos devuelve un Maybe.empty()),
                        remoteRepository.getById(id)    //Buscamos en la API
                                .doOnSuccess(user -> {  //En caso de estar,
                                    localRepository.save(user); //Guardamos en local
                                    cache.put(id, user);    //Y ponemos en la caché
                                })
                ))  //Y, por último, en caso de tampoco estar en la API, devolvemos el error lanzando una excepción
                .switchIfEmpty(Maybe.error(new UserException("El usuario no se ha encontrado en caché, local ni remoto")));

        return repoUser;
    }

    @Override
    public Single<User> save(User user) {
        logger.debug("SERVICE: Guardando usuario");

        try {
            validator.validate(user);
            var savedUser = remoteRepository.save(user)    //Intentamos guardar el usuario en remoto
                    .doOnSuccess(apiUser -> {//En caso de éxito,
                        localRepository.save(apiUser);  //Lo guardamos en local (ya con el id que nos ha generado la API)
                        cache.put(apiUser.getId(), apiUser);    //Y lo guardamos en la caché
                    }).doOnError(error -> { //En caso de que falle,
                        logger.error("No se ha podido guardar el usuario", error);  //Lanzamos un error
                    });

            return savedUser;
        }catch (UserException ex) {
            return Single.error(ex);
        }
    }

    @Override
    public Single<User> update(User user) {
        logger.debug("SERVICE: Actualizando usuario");

        try {
            validator.validate(user);
            var updatedUser = remoteRepository.update(user) //Intentamos guardar el usuario en remoto
                    .doOnSuccess(apiUser -> {   //En caso de éxito,
                        localRepository.update(apiUser);    //Lo actualizamos en local
                        cache.put(apiUser.getId(), apiUser);    // Y lo actualizamos en la caché
                    }).doOnError(error -> { //En caso de que falle,
                        logger.error("No se ha podido actualizar el usuario", error);   //Lanzamos un error
                    });

            return updatedUser;
        }catch (UserException ex ) {
            return Single.error(ex);
        }
    }

    @Override
    public Single<User> deleteById(Long id) {
        logger.debug("SERVICE: Eliminando usuario");

        var deletedUser = remoteRepository.deleteById(id)
                .doOnSuccess(apiUser -> {
                    localRepository.deleteById(apiUser.getId());
                    cache.invalidate(apiUser.getId());
                    logger.info("Usuario eliminado correctamente");
                }).doOnError(error -> {
                    logger.error("No se ha podido eliminar el usuario", error);
                });

        return deletedUser;
    }

    @Override
    public Single<Integer> fileWrite(List<User> usersList, String filePath) throws StorageException {
        return storage.fileWrite(usersList, filePath);
    }

    public Single<Boolean> syncLocalDataBase() {
        logger.debug("SERVICE: Refrescando la base de datos local");

        localRepository.deleteAll();
        logger.debug("SERVICE: Descargando usuarios desde la API");
        return remoteRepository.getAll()
                .map(users -> {
                    for(User user : users) {    //De esta forma, si salta una excepción de validación en alguno de los
                        try {                   //usuarios, el bucle for que recorre la lista no se para.
                            validator.validate(user);
                            localRepository.save(user);
                        }
                        catch (Exception e){
                            logger.error(e.getMessage());
                        }
                    }
                    logger.debug("Base de datos local sincronizada");
                    return true;
                })
                .onErrorReturn(error ->{
                    logger.error(error.getMessage());
                    return false;
                });

    }

}

