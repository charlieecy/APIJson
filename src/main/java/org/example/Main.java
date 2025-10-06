package org.example;

import com.github.benmanes.caffeine.cache.Cache;
import io.reactivex.rxjava3.core.Observable;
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
import java.util.concurrent.TimeUnit;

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

        /*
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
                */

        // Sincronizar el repositorio remoto con el local.
        //Initial Delay: cuándo emite el primer long (0..1..2..3)
        //Period: tiempo entre una emisión y otra
        //Unit: unidad en la que medimos dicho tiempo
        Observable.interval(0, 30, TimeUnit.SECONDS)
                //Lambda a la que le entra el Long emitido desde Observable.interval y ejecuta el
                //service.syncLocalDatabase()........
                .flatMapSingle(iteration ->
                        service.syncLocalDataBase()
                                .doOnSuccess(ok -> {
                                    if (ok)
                                        System.out.println("Sincronización de la base de datos completada");
                                    else
                                        System.out.println("Sincronización de la base de datos fallida");
                                })
                                .doOnError(err -> System.err.println("Error al sincronizar: " + err.getMessage()))
                                .onErrorReturnItem(false)
                )
                //Hasta que no nos suscribimos, no empieza a pasar, es de inicialización perezosa
                .subscribe();

        // Para que la aprlicación se mantenga corriendo (podríamos forzar la detención con System.exit(0))
        Thread.currentThread().join();

    }
}