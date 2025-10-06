package org.example.service;

import com.github.benmanes.caffeine.cache.Cache;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.example.exceptions.APIException;
import org.example.exceptions.StorageException;
import org.example.exceptions.UserException;
import org.example.exceptions.ValidationException;
import org.example.models.User;
import org.example.repository.UserRepositoryImpl;
import org.example.rest.UserApiRepositoryImpl;
import org.example.storage.UserStorageImpl;
import org.example.validator.UserValidatorImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserServiceImplTest {
    private UserRepositoryImpl localRepository;
    private UserApiRepositoryImpl remoteRepository;
    private Cache<Long, User> cache;
    private UserValidatorImpl validator;
    private UserStorageImpl storage;
    private UserServiceImpl service;

    private User testUser = new User(1L, "Oliver", "Atom", "oliver@newteam.com");
    private User testUser2 = new User(2L, "Benji", "Price", "benji@newteam.com");
    private List<User> usersList = List.of(testUser, testUser2);
    private List<User> emptyList = new ArrayList<>();



    @BeforeEach
    void setUp() {
        localRepository = mock(UserRepositoryImpl.class);
        remoteRepository = mock(UserApiRepositoryImpl.class);
        cache = mock(Cache.class);
        validator = mock(UserValidatorImpl.class);
        storage = mock(UserStorageImpl.class);

        service = new UserServiceImpl(localRepository, remoteRepository, cache, validator, storage);
    }

    @Nested
    @DisplayName("Tests correctos")
    class CorrectTests {

        @Test
        @DisplayName("getAll() devuelve la lista desde local")
        void getAllLocal() {
            //Arrange
            when(localRepository.getAll()).thenReturn(Single.just(usersList));

            //Act
            Single<List<User>> result = service.getAll();

            //Assert
            assertEquals(2, result.blockingGet().size());
            assertEquals(testUser, result.blockingGet().getFirst());
            assertEquals(testUser2, result.blockingGet().getLast());


            verify(localRepository, times(1)).getAll();
            verify(localRepository, times(0)).save(any(User.class));
            verifyNoInteractions(remoteRepository);
        }

        @Test
        @DisplayName("getAll() devuelve la lista desde remoto")
        void getAllRemote() {
            //Arrange
            when(localRepository.getAll()).thenReturn(Single.just(emptyList));
            when(remoteRepository.getAll()).thenReturn(Single.just(usersList));


            //Act
            List<User> result = service.getAll().blockingGet();

            //Assert
            assertEquals(2, result.size());
            assertEquals(testUser, result.getFirst());
            assertEquals(testUser2, result.getLast());


            verify(localRepository, times(1)).getAll();
            verify(remoteRepository, times(1)).getAll();
            verify(localRepository, times(1)).save(testUser);
            verify(localRepository, times(1)).save(testUser2);

        }

        @Test
        @DisplayName("getAll() devuelve una lista vacía")
        void getAllEmptyList() {
            //Arrange
            when(localRepository.getAll()).thenReturn(Single.just(emptyList));
            when(remoteRepository.getAll()).thenReturn(Single.just(emptyList));


            //Act
            List<User> result = service.getAll().blockingGet();

            //Assert
            assertEquals(0, result.size());
            assertEquals(emptyList, result);

            verify(localRepository, times(1)).getAll();
            verify(remoteRepository, times(1)).getAll();
            verify(localRepository, times(0)).save(any(User.class));

        }

        @Test
        @DisplayName("getById() encuentra en caché")
        void getByIdCache() {
            // Arrange
            when(cache.getIfPresent(testUser.getId())).thenReturn(testUser);

            // Act
            User result = service.getById(testUser.getId()).blockingGet();

            // Assert
            assertNotNull(result);
            assertEquals(testUser.getId(), result.getId());
            assertEquals(testUser.getName(), result.getName());
            assertEquals(testUser.getUsername(), result.getUsername());
            assertEquals(testUser.getEmail(), result.getEmail());

            verify(cache, times(1)).getIfPresent(testUser.getId());
            verify(localRepository, times(0)).getById(testUser.getId());
            verify(cache, times(0)).put(testUser.getId(), testUser);
            verify(remoteRepository, times(0)).getById(testUser.getId());
        }

        @Test
        @DisplayName("getById() no encuentra en caché y sí en local")
        void getByIdLocalRepository() {
            // Arrange
            when(cache.getIfPresent(testUser.getId())).thenReturn(null);
            when(localRepository.getById(testUser.getId())).thenReturn(Maybe.just(testUser));

            // Act
            User result = service.getById(testUser.getId()).blockingGet();

            // Assert
            assertNotNull(result);
            assertEquals(testUser.getId(), result.getId());
            assertEquals(testUser.getName(), result.getName());
            assertEquals(testUser.getUsername(), result.getUsername());
            assertEquals(testUser.getEmail(), result.getEmail());

            verify(cache, times(1)).getIfPresent(testUser.getId());
            verify(localRepository, times(1)).getById(testUser.getId());
            verify(cache, times(1)).put(testUser.getId(), testUser);
            verify(remoteRepository, times(0)).getById(testUser.getId());
        }

        @Test
        @DisplayName("getById() no encuentra en caché ni en local, sí en la API")
        void getByIdRemoteRepository() {
            // Arrange
            when(cache.getIfPresent(testUser.getId())).thenReturn(null);
            when(localRepository.getById(testUser.getId())).thenReturn(Maybe.empty());
            when(remoteRepository.getById(testUser.getId())).thenReturn(Maybe.just(testUser));

            // Act
            User result = service.getById(testUser.getId()).blockingGet();

            // Assert
            assertNotNull(result);
            assertEquals(testUser.getId(), result.getId());
            assertEquals(testUser.getUsername(), result.getUsername());
            assertEquals(testUser.getName(), result.getName());
            assertEquals(testUser.getEmail(), result.getEmail());

            verify(cache, times(1)).getIfPresent(testUser.getId());
            verify(localRepository, times(1)).getById(testUser.getId());
            verify(remoteRepository, times(1)).getById(testUser.getId());
            verify(cache, times(1)).put(testUser.getId(), testUser);
        }

        @Test
        @DisplayName("Guardar usuario ok")
        void saveUser() throws ValidationException {
            //Arrange
            when(validator.validate(testUser)).thenReturn(true);
            when(remoteRepository.save(testUser)).thenReturn(Single.just(testUser));
            when(localRepository.save(testUser)).thenReturn(Single.just(testUser));

            //OJO, hay que hacerlo así porque, al ser Single<User> un flujo reactivo, si intentamos
            //hacer un assertEquals(Single.just(testUser), result), nunca van a equivaler. Así que
            //para acceder al valor en sí del flujo y comparar si coincide con el esperado, necesitamos
            //assertValue(testUser)
            // Act
            var testObserver = service.save(testUser).test();

            // Assert
            testObserver.assertValue(testUser)
                    .assertComplete()
                    .assertNoErrors();

            verify(validator, times(1)).validate(testUser);
            verify(remoteRepository, times(1)).save(testUser);
            verify(localRepository, times(1)).save(testUser);
            verify(cache, times(1)).put(testUser.getId(), testUser);
        }

        @Test
        @DisplayName("Actualizar usuario ok")
        void updateUser() throws ValidationException {
            //Arrange
            when(validator.validate(testUser)).thenReturn(true);
            when(remoteRepository.update(testUser)).thenReturn(Single.just(testUser));
            when(localRepository.update(testUser)).thenReturn(Single.just(testUser));

            //OJO, hay que hacerlo así porque, al ser Single<User> un flujo reactivo, si intentamos
            //hacer un assertEquals(Single.just(testUser), result), nunca van a equivaler. Así que
            //para acceder al valor en sí del flujo y comparar si coincide con el esperado, necesitamos
            //assertValue(testUser)
            // Act
            var testObserver = service.update(testUser).test();

            // Assert
            testObserver.assertValue(testUser)
                    .assertComplete()
                    .assertNoErrors();

            verify(validator, times(1)).validate(testUser);
            verify(remoteRepository, times(1)).update(testUser);
            verify(localRepository, times(1)).update(testUser);
            verify(cache, times(1)).put(testUser.getId(), testUser);
        }

        @Test
        @DisplayName("Borrar usuario ok")
        void deleteUserOk() {
            //Arrange
            when(remoteRepository.deleteById(testUser.getId())).thenReturn(Single.just(testUser));
            when(localRepository.deleteById(testUser.getId())).thenReturn(Single.just(testUser));

            //Act
            var testObserver = service.deleteById(testUser.getId()).test();

            //Assert
            testObserver.assertValue(testUser)
                    .assertComplete()
                    .assertNoErrors();

            verify(remoteRepository, times(1)).deleteById(testUser.getId());
            verify(localRepository, times(1)).deleteById(testUser.getId());
            verify(cache, times(1)).invalidate(testUser.getId());
        }

        @Test
        @DisplayName("Escribir en fichero ok")
        void fileWriteOk() throws StorageException {
            //Arrange
            when(storage.fileWrite(usersList, "/ruta/ficticia/de/fichero.json")).thenReturn(Single.just(2));

            //Act
            Single<Integer> result = service.fileWrite(usersList, "/ruta/ficticia/de/fichero.json");

            //Assert
            assertEquals(2, result.blockingGet());

            verify(storage, times(1)).fileWrite(usersList, "/ruta/ficticia/de/fichero.json");
        }

        @Test
        @DisplayName("Sincronizar base de datos local ok")
        void syncOk() throws ValidationException {
            // Arrange
            when(remoteRepository.getAll()).thenReturn(Single.just(usersList));

            // Act
            Single<Boolean> result = service.syncLocalDataBase();

            // Assert
            assertTrue(result.blockingGet());
            verify(localRepository, times(1)).deleteAll();
            verify(remoteRepository, times(1)).getAll();
            verify(validator, times(usersList.size())).validate(any(User.class));
            verify(localRepository, times(usersList.size())).save(any(User.class));
        }

        @Test
        @DisplayName("Sincronizar la base de datos local ignora errores de validación en un usuario")
        void syncValidationError() throws ValidationException {
            // Arrange
            when(remoteRepository.getAll()).thenReturn(Single.just(usersList));
            when(validator.validate(testUser)).thenThrow(new ValidationException("Usuario no válido"));

            // Act
            Single<Boolean> result = service.syncLocalDataBase();

            // Assert
            //Devuelve true aunque falle validación de un usuario
            assertTrue(result.blockingGet());
            verify(localRepository, times(1)).deleteAll();
            verify(validator, times(usersList.size())).validate(any(User.class));
            //Sólo guardamos el que sí pasa la validación
            verify(localRepository, times(0)).save(testUser);
            verify(localRepository, times(1)).save(testUser2);
        }

    }

    @Nested
    @DisplayName("Tests incorrectos")
    class FailTests {

        @Test
        @DisplayName("getAll() devuelve un error")
        void getAllError() {
            //Arrange
            when(localRepository.getAll()).thenReturn(Single.error(new UserException("Error al obtener los usuarios")));

            //Act
            var testObserver = service.getAll().test();

            //Assert
            testObserver.assertError(UserException.class);

            verify(localRepository, times(1)).getAll();
            verify(remoteRepository, times(0)).getAll();
            verify(localRepository, times(0)).save(any(User.class));

        }

        @Test
        @DisplayName("getById() no existe")
        void getByIdNotFound() {
            //Arrange
            when(cache.getIfPresent(testUser.getId())).thenReturn(null);
            when(localRepository.getById(testUser.getId())).thenReturn(Maybe.empty());
            when(remoteRepository.getById(testUser.getId())).thenReturn(Maybe.empty());

            // Act
            var testObserver = service.getById(testUser.getId()).test();

            // Assert
            testObserver.assertError(UserException.class);

            verify(cache, times(1)).getIfPresent(testUser.getId());
            verify(localRepository, times(1)).getById(testUser.getId());
            verify(remoteRepository, times(1)).getById(testUser.getId());
        }

        @Test
        @DisplayName("Save da error de validación")
        void saveValidationError() throws ValidationException {
            when(validator.validate(testUser)).thenThrow(new ValidationException("Error al validar el usuario"));

            //Act
            var testObserver = service.save(testUser).test();

            //Assert
            testObserver.assertError(ValidationException.class);

            verify(validator, times(1)).validate(testUser);
            verify(remoteRepository,times(0)).save(testUser);
            verify(localRepository,times(0)).save(testUser);
            verify(cache, times(0)).put(testUser.getId(), testUser);
        }

        @Test
        @DisplayName("Update da error de validación")
        void updateValidationError() throws ValidationException {
            when(validator.validate(testUser)).thenThrow(new ValidationException("Error al validar el usuario"));

            //Act
            var testObserver = service.update(testUser).test();

            //Assert
            testObserver.assertError(ValidationException.class);

            verify(validator, times(1)).validate(testUser);
            verify(remoteRepository,times(0)).update(testUser);
            verify(localRepository,times(0)).update(testUser);
            verify(cache, times(0)).put(testUser.getId(), testUser);
        }

        @Test
        @DisplayName("Sincronizar la base de datos local falla si getAll() del repositorio remoto lanza error")
        void syncRemoteError() {
            // Arrange
            when(remoteRepository.getAll()).thenReturn(Single.error(new APIException("Fallo en la API")));

            // Act
            Single<Boolean> result = service.syncLocalDataBase();

            // Assert
            // Devuelve false
            assertFalse(result.blockingGet());
            verify(localRepository, times(1)).deleteAll();
            verify(remoteRepository, times(1)).getAll();
            verifyNoInteractions(validator);  // No se valida nada
            verify(localRepository, times(0)).save(any(User.class));
        }
    }
}

