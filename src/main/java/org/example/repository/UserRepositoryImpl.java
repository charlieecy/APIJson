package org.example.repository;

import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.AllArgsConstructor;
import org.example.dao.UserDao;
import org.example.dao.UserEntity;
import org.example.database.JDBIManager;
import org.example.exceptions.DatabaseException;
import org.example.mapper.Mapper;
import org.example.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import java.util.List;
import java.util.Optional;

import static io.reactivex.rxjava3.core.Single.just;


/**
 * Implementación del repositorio de usuarios, encargado de realizar las operaciones CRUD con respecto
 * a la base de datos local.
 * @see CRUDRepository
 * @see UserRepository
 * @see org.example.dao.UserDao
 */
public class UserRepositoryImpl implements UserRepository {
    private final Logger logger = LoggerFactory.getLogger(UserRepositoryImpl.class);
    private final UserDao userDao;

    public UserRepositoryImpl(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * Busca todos los usuarios en la base de datos local.
     * @return una lista de los usuarios encontrados.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     */
    @Override
    public Single<List<User>> getAll() {
        logger.debug("REPOSITORY: Obteniendo todos los usuarios.");

        try {

            List<User> userList = userDao.getAll()
                    .stream()
                    .map(Mapper::entityToUser)
                    .toList();
            logger.info("SERVICE: base de datos local sincronizada");
            return just(userList);
        } catch (Exception ex) {
            return Single.error(ex);
        }

    }

    /**
     * Busca un usuario por id en la base de datos local.
     * @param id id del usuario a buscar.
     * @return El usuario en caso de encontrarlo, un Maybe vacío en caso contrario
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     */
    @Override
    public Maybe<User> getById(Long id) {
        logger.debug("REPOSITORY: Obteniendo usuario con id: {}", id);

        try {

            Optional<UserEntity> userEntity = userDao.getById(id);

            if (userEntity.isPresent()) {
                return Maybe.just(Mapper.entityToUser(userEntity.get()));
            }

            return Maybe.empty();
        } catch (Exception ex) {
            return Maybe.error(ex);
        }

    }

    /**
     * Guarda un usuario en la base de datos local.
     * @param user el usuario a guardar.
     * @return el usuario guardado o un Single de DatabaseException en caso de no haber podido guardarlo.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     * @see DatabaseException
     */
    @Override
    public Single<User> save(User user) {
        logger.debug("REPOSITORY: Salvando usuario: {}", user);

        try {
            UserEntity userEntity = Mapper.userToEntity(user);

            if (userDao.save(userEntity) == 1) {
                return Single.just(Mapper.entityToUser(userEntity));
            }

            return Single.error(() -> new DatabaseException("Error en la base de datos, no se ha podido guardar el usuario."));
        } catch (Exception e) {
            return Single.error(e);
        }

    }

    /**
     * Actualiza un usuario en la base de datos local.
     * @param user el usuario a actualizar.
     * @return el usuario actualizado o un Single de DatabaseException en caso de no haber podido actualizarlo.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     * @see DatabaseException
     */
    @Override
    public Single<User> update(User user) {
        logger.debug("REPOSITORY: Actualizando usuario: {}", user);

        try {

            Optional<UserEntity> userToUpdate = userDao.getById(user.getId());

            if (userToUpdate.isPresent() && userDao.update(Mapper.userToEntity(user)) == 1) {
                return Single.just(Mapper.entityToUser(userToUpdate.get()));
            } else {
                return Single.error(() -> new DatabaseException("Error en la base de datos, no se ha podido actualizar el usuario."));
            }
        } catch (Exception e) {
            return Single.error(e);
        }
    }

    /**
     * Elimina un usuario en la base de datos local.
     * @param id id del usuario a eliminar.
     * @return el usuario eliminado o un Single de DatabaseException en caso de no haber podido eliminarlo.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     * @see DatabaseException
     */
    @Override
    public Single<User> deleteById(Long id) {
        logger.debug("REPOSITORY: Borrando usuario con id: {}", id);

        try {
            Optional<UserEntity> userToDelete = userDao.getById(id);

            if (userToDelete.isPresent() && userDao.deleteById(id) == 1) {
                return Single.just(Mapper.entityToUser(userToDelete.get()));
            } else {
                return Single.error(() -> new DatabaseException("Error en la base de datos, no se ha podido borrar el usuario."));
            }
        } catch (Exception e) {
            return Single.error(e);
        }

    }

    public Single<Integer> deleteAll() {
        logger.debug("REPOSITORY: Eliminando todos los usuarios");

        try {
            return Single.just(userDao.deleteAll());
        } catch (Exception e) {
            return Single.error(e);
        }
    }
}
