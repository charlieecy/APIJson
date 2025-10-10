package org.example.mapper;

import org.example.dao.UserEntity;
import org.example.models.User;
import org.example.rest.UserApiEntity;

import java.time.LocalDateTime;

/**
 * Clase que transforma los objetos entre los distintos modelos de datos usados en el programa.
 */
public class Mapper {

    /**
     * Transforma un UserEntity en User.
     * @param entity la entidad a transformar.
     * @return la entidad transformada a modelo.
     * @see User
     * @see UserEntity
     */
    public static User entityToUser(UserEntity entity) {
        User user = new User(
                entity.getId(),
                entity.getName(),
                entity.getUsername(),
                entity.getEmail()
        );
        return user;
    }

    /**
     * Transforma un User en UserEntity.
     * @param user el modelo a transformar.
     * @return el modelo transformado a entidad.
     * @see User
     * @see UserEntity
     */
    public static UserEntity userToEntity(User user) {
        UserEntity entity = new UserEntity(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                LocalDateTime.now(),
                LocalDateTime.now()
        );
        return entity;
    }

    /**
     * Transforma un UserApiEntity (DTO) en un User (modelo).
     * @param userApiEntity la entidad a transformar.
     * @return el DTO transformado a modelo.
     * @see UserApiEntity
     * @see User
     */
    public static User jsonToUser (UserApiEntity userApiEntity){
        User user = new User(
                userApiEntity.getId(),
                userApiEntity.getName(),
                userApiEntity.getUsername(),
                userApiEntity.getEmail()
        );
        return user;
    }

    /**
     * Transforma un User (modelo) en un UserApiEntity (DTO).
     * @param user el modelo a transformar.
     * @return el modelo transformado a DTO.
     * @see User
     * @see UserApiEntity
     */
    public static UserApiEntity userToJson (User user){
        UserApiEntity userApiEntity = new UserApiEntity(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail()
        );
        return userApiEntity;
    }
}
