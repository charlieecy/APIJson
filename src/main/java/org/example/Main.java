package org.example;

import com.github.benmanes.caffeine.cache.Cache;
import io.reactivex.rxjava3.core.Single;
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

import java.util.List;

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

        User user = new User(1L, "Oliver", "Atom", "oliver@newteam.com");
        User user2 = new User(2L, "Benji", "Price", "benji@newteam.com");

        Single<List<User>> allUsers = service.getAll();
        Single<User> userById = service.getById(1L).toSingle();
        Single<User> deleteUserById = service.deleteById(2L);
        Single<User> saveUser = service.save(user);

        // Usamos zip para esperar a que todas las llamadas se completen
        Single.zip(
                        allUsers,
                        userById,
                        deleteUserById,
                        saveUser,
                        (getall, getById, deleteById, save) -> {
                            System.out.println("\n-> Resultados de las llamadas RxJava combinadas:");
                            System.out.println("-> getAll():");
                            getall.forEach(System.out::println);
                            System.out.println("\n-> getById(1L):");
                            System.out.println(getById);
                            System.out.println("\n-> deleteById(2L):");
                            System.out.println(deleteById);
                            System.out.println("\n-> save(user):");
                            System.out.println(save);
                            return "Todas las llamadas reactivas completadas.";
                        }
                )
                .blockingSubscribe(
                        result -> System.out.println("\n" + result),
                        error -> System.err.println("\nError en alguna llamada reactiva: " + error.getMessage())
                );




    }
}