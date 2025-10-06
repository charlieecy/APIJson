package org.example.dao;

import org.jdbi.v3.sqlobject.config.RegisterConstructorMapper;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.customizer.BindBean;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.util.List;
import java.util.Optional;

/**
 * DAO para UserEntity, que realiza las operaciones CRUD sobre la base de datos local.
 * @see (UserEntity)
 */
@RegisterConstructorMapper(UserEntity.class)
public interface UserDao {

    /**
     * Consulta SQL para obtener todos los usuarios.
     * @see (UserEntity)
     * @return todos los usuarios encontrados.
     */
    @SqlQuery("SELECT * FROM users")
    List<UserEntity> getAll();

    /**
     * Consulta SQL para obtener el usuario con el id que entra por parámetro.
     * @param id id del usuario buscado.
     * @see (UserEntity)
     * @return el usuario buscado si existe en la base de datos, null en caso contrario.
     */
    @SqlQuery("SELECT * FROM users WHERE id = :id")
    Optional<UserEntity> getById(@Bind("id") long id);

    /**
     * Sentencia SQL para guardar el usuario en la base de datos.
     * @param entity el usuario a guardar, en forma de entidad.
     * @see (UserEntity)
     * @return 1 en caso de que se guarde correctamente, 0 en caso contrario.
     */
    @SqlUpdate("INSERT INTO users (id, name, username, email) VALUES (:id, :name, :username, :email, :created_at, :updated_at)")
    int save(@BindBean UserEntity entity);

    /**
     * Sentencia SQL para actualizar el usuario en la base de datos.
     * @param entity el usuario a actualizar, en forma de entidad.
     * @see (UserEntity)
     * @return 1 en caso de que se actualice correctamente, 0 en caso contrario.
     */
    @SqlUpdate("UPDATE users SET id = :id, name = :name, username = :username, email = :email, created_at = :createdAt, updated_at = :updatedAt WHERE id = :id")
    int update(@BindBean UserEntity entity);

    /**
     * Sentencia SQL para borrar de la base de datos el usuario con el id que entra por parámetro.
     * @param id el id del usuario borrar.
     * @see (UserEntity)
     * @return 1 en caso de que se borre correctamente, 0 en caso contrario.
     */
    @SqlUpdate("DELETE FROM users WHERE id = :id")
    int deleteById(@Bind("id") long id);

    /**
     * Sentencia SQL para borrar todos los usuarios de la base de datos.
     * @return el número de filas de la tabla users borradas.
     */
    @SqlUpdate("DELETE FROM users")
    int deleteAll();

}
