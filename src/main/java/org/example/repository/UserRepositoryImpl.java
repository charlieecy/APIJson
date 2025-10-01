package org.example.repository;

import org.example.dao.UserDao;
import org.example.dao.UserEntity;
import org.example.database.JDBIManager;
import org.example.mapper.Mapper;
import org.example.models.User;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

/**
 * Implementación del repositorio de usuarios, encargado de realizar las operaciones CRUD con respecto
 * a la base de datos local.
 * @see CRUDRepository
 * @see UserRepository
 * @see org.example.dao.UserDao
 */
public class UserRepositoryImpl implements UserRepository {

    private final Logger logger = LoggerFactory.getLogger(UserRepositoryImpl.class);
    private final UserDao userDao = JDBIManager.getInstance().getUserDao();

    /**
     * Busca todos los usuarios en la base de datos local.
     * @return una lista de los usuarios encontrados.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     */
    @Override
    public List<User> getAll() {
        logger.debug("REPOSITORY: Obteniendo todos los usuarios.");
        return userDao.getAll().stream()
                .map(Mapper::entityToUser)
                .toList();
    }

    /**
     * Busca un usuario por id en la base de datos local.
     * @param id id del usuario a buscar.
     * @return El usuario en caso de encontrarlo, null en caso contrario
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     */
    @Override
    public Optional<User> getById(Long id) {
        logger.debug("REPOSITORY: Obteniendo usuario con id: {}", id);

        return userDao.getById(id)
                .map(Mapper::entityToUser);
    }

    /**
     * Guarda un usuario en la base de datos local.
     * @param user el usuario a guardar.
     * @return el usuario guardado o null en caso de no haber podido guardarlo.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     */
    @Override
    public Optional<User> save(User user) {
        logger.debug("REPOSITORY: Salvando usuario: {}", user);
        UserEntity userEntity = Mapper.userToEntity(user);

        if (userDao.save(userEntity) == 1) {
            return Optional.of(user);
        } else {
            return Optional.empty();
        }
    }

    /**
     * Actualiza un usuario en la base de datos local.
     * @param user el usuario a actualizar.
     * @return el usuario actualizado o null en caso de no haber podido actualizarlo.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     */
    @Override
    public Optional<User> update(User user) {

        Optional<UserEntity> userToUpdate = userDao.getById(user.getId());

        if (userToUpdate.isPresent() && userDao.update(Mapper.userToEntity(user)) == 1) {
            return Optional.of(user);
        } else  {
            return Optional.empty();
        }
    }

    /**
     * Elimina un usuario en la base de datos local.
     * @param id id del usuario a eliminar.
     * @return el usuario eliminado o null en caso de no haber podido eliminarlo.
     * @see UserDao
     * @see User
     * @see UserEntity
     * @see Mapper
     */
    @Override
    public Optional<User> deleteById(Long id) {

        Optional<UserEntity> userToDelete = userDao.getById(id);

        if (userToDelete.isPresent() && userDao.deleteById(id) == 1) {
            User deletedUser = Mapper.entityToUser(userToDelete.get());
            return Optional.of(deletedUser);
        } else {
            return Optional.empty();
        }

    }
}
