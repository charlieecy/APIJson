package org.example;

import com.github.benmanes.caffeine.cache.Cache;
import org.example.cache.UserCache;
import org.example.config.Config;
import org.example.database.JDBIManager;
import org.example.models.User;
import org.example.repository.UserRepositoryImpl;
import org.example.rest.RetroFitClient;
import org.example.rest.UserApiDAO;
import org.example.rest.UserApiRepositoryImpl;
import org.example.service.UserServiceImpl;
import org.example.storage.UserStorageImpl;
import org.example.validator.UserValidatorImpl;

//TIP To <b>Run</b> code, press <shortcut actionId="Run"/> or
// click the <icon src="AllIcons.Actions.Execute"/> icon in the gutter.
public class Main {
    public static void main(String[] args) throws InterruptedException {

        //Dependencias
        //Storage
        UserStorageImpl storage = new UserStorageImpl();
        //Validador
        UserValidatorImpl validator = new UserValidatorImpl();
        //Cache
        Cache<Long, User> cache = UserCache.provideCache();
        //Repositorio local
        UserRepositoryImpl localRepository = new UserRepositoryImpl(JDBIManager.getInstance().getUserDao());
        //Repositorio remoto
        UserApiDAO userApiDAO = RetroFitClient.getClient(Config.getInstance().getApiURL()).create(UserApiDAO.class);
        UserApiRepositoryImpl remoteRepository = new UserApiRepositoryImpl(userApiDAO);
        //Instanciamos el servicio
        UserServiceImpl service = new UserServiceImpl(localRepository, remoteRepository, cache, validator, storage);

        service.syncLocalDataBase();


    }
}