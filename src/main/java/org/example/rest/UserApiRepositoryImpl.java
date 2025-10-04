package org.example.rest;


import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.example.config.Config;
import org.example.exceptions.APIException;
import org.example.mapper.Mapper;
import org.example.models.User;
import org.example.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

public class UserApiRepositoryImpl implements UserRepository {
    private final UserApiDAO userApiDAO = RetroFitClient.getClient(Config.getInstance().getApiURL()).create(UserApiDAO.class);
    private final Logger logger = LoggerFactory.getLogger(UserApiRepositoryImpl.class);


    @Override
    public Single<List<User>> getAll() {
        var call = userApiDAO.getAll();

        //OJO, metemos la ejecución del método getAll dentro de un try catch
        //porque puede lanzar una IOException (checked)
        try {

            var response = call.execute();

            if (!response.isSuccessful()){
                logger.error("APIRepository: Error al buscar todos los usuarios {}", response);
                throw new APIException("Error al buscar todos los usuarios");
            }

            return Single.just(response.body()
                    .stream()
                    .map(Mapper::jsonToUser)
                    .toList());

        } catch (Exception e) {
            logger.error("APIRepository: Error en la API al buscar todos los usuarios", e.getMessage());
            throw new RuntimeException("Error en la API al buscar todos los usuarios: {}" + e.getMessage());
        }
    }

    @Override
    public Maybe<User> getById(Long id) {
        var call = userApiDAO.getById(id);
        //OJO, metemos la ejecución del método getById dentro de un try catch
        //porque puede lanzar una IOException (checked)
        try {

            var response = call.execute();

            if (!response.isSuccessful()){

                if (response.code() == 404){
                    logger.error("APIRepository: Usuario con id {} no encontrado: {}", id, response);
                    throw new APIException("No se ha encontrado al usuario con id " + id);
                }
                logger.error("APIRepository: Error en la API al buscar el usuario con id {}: {}", id, response);
                throw new APIException("Error en la API al buscar el usuario con id: " + id);

            }

            return Maybe.just(Mapper.jsonToUser(response.body()));

        }  catch (Exception e) {
            logger.error("APIRepository: Error en la API al buscar el usuario con id {}: {}", id, e.getMessage());
            throw new RuntimeException("Error en la API al buscar el usuario con id: " + id);
        }
    }

    @Override
    public Single<User> save(User user) {
        var call = userApiDAO.save(Mapper.userToJson(user));

        try {
            var response = call.execute();

            if (!response.isSuccessful()){
                logger.error("APIRepository: Error al guardar un usuario: {}", response);
                throw new APIException("Error al guardar un usuario");
            }

            return Single.just(Mapper.jsonToUser(response.body()));
        } catch (Exception e) {
            logger.error("APIRepository: Error en la API al guardar un usuario: {}", e.getMessage());
            throw new RuntimeException("Error en la API al guardar un usuario: {}" + e.getMessage());
        }
    }

    @Override
    public Single<User> update(User user) {
        var getCall = userApiDAO.getById(user.getId());

        try {
            var getResponse = getCall.execute();

            if (getResponse.code() == 404){
                logger.error("APIRepository: El usuario a actualizar no existe: {}", getResponse);
                throw new APIException("No existe el usuario a actualizar: {}" + getResponse);

            } else {
                var updateCall = userApiDAO.update(user.getId(), Mapper.userToJson(user));
                var updateResponse = updateCall.execute();

                if (!updateResponse.isSuccessful()){
                    logger.error("APIRepository: Error al actualizar el usuario: {}", updateResponse);
                    throw new APIException("Error en la API al actualizar el usuario: " + updateResponse);
                }

                return Single.just(Mapper.jsonToUser(updateResponse.body()));
            }

        } catch (Exception e) {
            logger.error("APIRepository: Error en la API al actualizar el usuario {}", e.getMessage());
            throw new RuntimeException("Error en la API al actualizar el usuario" + e.getMessage());
        }
    }

    @Override
    public Single<User> deleteById(Long id) {
        var getCall = userApiDAO.getById(id);
        try {
            var getResponse = getCall.execute();
            if (getResponse.code() == 404){
                logger.error("APIRepository: El usuario con id {} no existe: {}", id, getResponse);
                throw new APIException("No existe el usuario con id " + id);
            } else {
                var deleteCall = userApiDAO.delete(id);
                var deleteResponse = deleteCall.execute();

                if (!deleteResponse.isSuccessful()){
                    logger.error("APIRepository: Error al eliminar el usuario: {}", deleteResponse);
                    throw new APIException("Error al eliminar el usuario: {}" + deleteResponse);
                }

                //OJO: Por el funcionamiento interno de la API JsonPlaceHolder, aunque el usuario que
                //borremos exista, nos devuelve un 200ok con el CUERPO VACÍO, así que para que nuestra
                //función deleteById del repositorio devuelva el usuario borrado, debemos rescatarlo de
                //el cuerpo de la petición GET a la API
                return Single.just(Mapper.jsonToUser(getResponse.body()));
            }
        } catch (Exception e) {
            logger.error("APIRepository: Error en la API al eliminar el usuario {}", e.getMessage());
            throw new RuntimeException("Error en la API al eliminar el usuario"  + e.getMessage());
        }
    }
}
