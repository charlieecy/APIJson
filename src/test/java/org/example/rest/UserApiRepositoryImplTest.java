package org.example.rest;

import org.example.exceptions.APIException;
import org.example.mapper.Mapper;
import org.example.models.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import retrofit2.Call;
import retrofit2.Response;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserApiRepositoryImplTest {

    private UserApiDAO userApiDAO;
    private UserApiRepositoryImpl repository;

    private User testUser = new User(1L, "Oliver", "Atom", "oliver@newteam.com");
    private User testUser2 = new User(2L, "Benji", "Price", "benji@newteam.com");

    @BeforeEach
    void setUp() {
        userApiDAO = mock(UserApiDAO.class);
        repository = new UserApiRepositoryImpl(userApiDAO);
    }

    @Nested
    @DisplayName("Tests correctos")
    class CorrectTests {

        @Test
        @DisplayName("getAll ok")
        void getAllOk() throws Exception {
            //Arrange
            //Tenemos que mockear tanto la petición a la API
            var call = mock(Call.class);
            //Como la respuestq que recibimos
            var response = mock(Response.class);

            when(userApiDAO.getAll()).thenReturn(call);
            when(response.isSuccessful()).thenReturn(true);
            when(response.body()).thenReturn(List.of(Mapper.userToJson(testUser), Mapper.userToJson(testUser2)));
            when(call.execute()).thenReturn(response);

            //Act
            var testObserver = repository.getAll().test();

            //Assert
            testObserver.assertValue(users ->
                            users.size() == 2 && users.contains(testUser) && users.contains(testUser2))
                    .assertComplete()
                    .assertNoErrors();
        }

        @Test
        @DisplayName("getById ok")
        void getByIdOk() throws Exception {
            //Arrange
            var call = mock(Call.class);
            var response = mock(Response.class);

            when(userApiDAO.getById(testUser.getId())).thenReturn(call);
            when(response.isSuccessful()).thenReturn(true);
            when(response.body()).thenReturn(Mapper.userToJson(testUser));
            when(call.execute()).thenReturn(response);

            //Act
            var testObserver = repository.getById(testUser.getId()).test();

            //Assert
            testObserver.assertValue(testUser)
                    .assertComplete()
                    .assertNoErrors();
        }

        @Test
        @DisplayName("save ok")
        void saveOk() throws Exception {
            //Arrange
            var call = mock(Call.class);
            var response = mock(Response.class);

            when(userApiDAO.save(Mapper.userToJson(testUser))).thenReturn(call);
            when(response.isSuccessful()).thenReturn(true);
            when(response.body()).thenReturn(Mapper.userToJson(testUser));
            when(call.execute()).thenReturn(response);

            //Act
            var testObserver = repository.save(testUser).test();

            //Assert
            testObserver.assertValue(testUser)
                    .assertComplete()
                    .assertNoErrors();
        }

        @Test
        @DisplayName("update ok")
        void updateOk() throws Exception {
            // Arrange
            var user = testUser;
            var getCall = mock(Call.class);
            var getResponse = mock(Response.class);
            var updateCall = mock(Call.class);
            var updateResponse = mock(Response.class);

            when(userApiDAO.getById(user.getId())).thenReturn(getCall);
            when(getCall.execute()).thenReturn(getResponse);
            when(getResponse.code()).thenReturn(200);

            when(userApiDAO.update(user.getId(), Mapper.userToJson(user))).thenReturn(updateCall);
            when(updateCall.execute()).thenReturn(updateResponse);
            when(updateResponse.isSuccessful()).thenReturn(true);
            when(updateResponse.body()).thenReturn(Mapper.userToJson(user));

            // Act
            var testObserver = repository.update(user).test();

            // Assert
            testObserver.assertValue(user)
                    .assertComplete()
                    .assertNoErrors();
        }

        @Test
        @DisplayName("deleteById ok")
        void deleteOk() throws Exception {
            // Arrange
            var id = testUser.getId();
            var getCall = mock(Call.class);
            var getResponse = mock(Response.class);
            var deleteCall = mock(Call.class);
            var deleteResponse = mock(Response.class);

            when(userApiDAO.getById(id)).thenReturn(getCall);
            when(getCall.execute()).thenReturn(getResponse);
            when(getResponse.code()).thenReturn(200);
            when(getResponse.body()).thenReturn(Mapper.userToJson(testUser));

            when(userApiDAO.delete(id)).thenReturn(deleteCall);
            when(deleteCall.execute()).thenReturn(deleteResponse);
            when(deleteResponse.isSuccessful()).thenReturn(true);

            // Act
            var testObserver = repository.deleteById(id).test();

            // Assert
            testObserver.assertValue(testUser)
                    .assertComplete()
                    .assertNoErrors();
        }
    }

    @Nested
    @DisplayName("Tests incorrectos")
    class FailTests {

        @Test
        @DisplayName("getAll() lanza error si la API falla")
        void getAllApiError() throws Exception {
            //Arrange
            var call = mock(Call.class);
            var response = mock(Response.class);

            when(userApiDAO.getAll()).thenReturn(call);
            when(response.isSuccessful()).thenReturn(false);
            when(call.execute()).thenReturn(response);

            //Act
            var testObserver = repository.getAll().test();

            //Assert
            testObserver.assertError(APIException.class);
        }

        @Test
        @DisplayName("getById() no encuentra al usuario (404)")
        void getByIdNotFound404() throws Exception {
            // Arrange
            var call = mock(Call.class);
            var response = mock(Response.class);

            when(userApiDAO.getById(testUser.getId())).thenReturn(call);
            when(call.execute()).thenReturn(response);
            when(response.isSuccessful()).thenReturn(false);
            when(response.code()).thenReturn(404);

            // Act
            var testObserver = repository.getById(testUser.getId()).test();

            // Assert
            testObserver.assertComplete()
                    .assertNoValues()
                    .assertNoErrors();
        }

        @Test
        @DisplayName("getById() no encuentra al usuario por error distinto de 404")
        void getByIdOtherError() throws Exception {
            // Arrange
            var call = mock(Call.class);
            var response = mock(Response.class);

            when(userApiDAO.getById(testUser.getId())).thenReturn(call);
            when(call.execute()).thenReturn(response);
            when(response.isSuccessful()).thenReturn(false);
            when(response.code()).thenReturn(500);  // Código distinto de 404

            // Act
            var testObserver = repository.getById(testUser.getId()).test();

            // Assert
            testObserver.assertComplete()
                    .assertNoValues()
                    .assertNoErrors();
        }



        @Test
        @DisplayName("save() lanza error si la API falla")
        void saveApiError() throws Exception {

            //Arrange
            var call = mock(Call.class);
            var response = mock(Response.class);
            when(userApiDAO.save(Mapper.userToJson(testUser))).thenReturn(call);
            when(response.isSuccessful()).thenReturn(false);
            when(call.execute()).thenReturn(response);

            //Act
            var testObserver = repository.save(testUser).test();

            //Assert
            testObserver.assertError(APIException.class);
        }

        @Test
        @DisplayName("update() lanza error si el usuario no existe (404)")
        void updateUserNotFound() throws Exception {
            // Arrange
            var user = testUser;
            var getCall = mock(Call.class);
            var getResponse = mock(Response.class);

            when(userApiDAO.getById(user.getId())).thenReturn(getCall);
            when(getCall.execute()).thenReturn(getResponse);
            when(getResponse.code()).thenReturn(404);

            // Act
            var testObserver = repository.update(user).test();

            // Assert
            testObserver.assertError(APIException.class)
                    .assertNotComplete();
        }

        @Test
        @DisplayName("update() lanza error si la API falla")
        void updateApiError() throws Exception {
            // Arrange
            var user = testUser;
            var getCall = mock(Call.class);
            var getResponse = mock(Response.class);
            var updateCall = mock(Call.class);
            var updateResponse = mock(Response.class);

            when(userApiDAO.getById(user.getId())).thenReturn(getCall);
            when(getCall.execute()).thenReturn(getResponse);
            when(getResponse.code()).thenReturn(200);

            when(userApiDAO.update(user.getId(), Mapper.userToJson(user))).thenReturn(updateCall);
            when(updateCall.execute()).thenReturn(updateResponse);
            when(updateResponse.isSuccessful()).thenReturn(false);

            // Act
            var testObserver = repository.update(user).test();

            // Assert
            testObserver.assertError(APIException.class)
                    .assertNotComplete();
        }

        @Test
        @DisplayName("deleteById() lanza error si el usuario no existe (404)")
        void deleteUserNotFound() throws Exception {
            // Arrange
            var id = testUser.getId();
            var getCall = mock(Call.class);
            var getResponse = mock(Response.class);

            when(userApiDAO.getById(id)).thenReturn(getCall);
            when(getCall.execute()).thenReturn(getResponse);
            when(getResponse.code()).thenReturn(404);

            // Act
            var testObserver = repository.deleteById(id).test();

            // Assert
            testObserver.assertError(APIException.class)
                    .assertNotComplete();
        }

        @Test
        @DisplayName("deleteById() lanza error si la API falla")
        void deleteUserDeleteFails() throws Exception {
            // Arrange
            var id = testUser.getId();
            var getCall = mock(Call.class);
            var getResponse = mock(Response.class);
            var deleteCall = mock(Call.class);
            var deleteResponse = mock(Response.class);

            when(userApiDAO.getById(id)).thenReturn(getCall);
            when(getCall.execute()).thenReturn(getResponse);
            when(getResponse.code()).thenReturn(200);

            when(userApiDAO.delete(id)).thenReturn(deleteCall);
            when(deleteCall.execute()).thenReturn(deleteResponse);
            when(deleteResponse.isSuccessful()).thenReturn(false);

            // Act
            var testObserver = repository.deleteById(id).test();

            // Assert
            testObserver.assertError(APIException.class)
                    .assertNotComplete();
        }


    }
}
