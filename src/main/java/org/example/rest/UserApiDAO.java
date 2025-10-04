package org.example.rest;

import org.example.models.User;
import retrofit2.Call;
import retrofit2.http.*;

import java.util.List;


/**
 * Interfaz que representa los verbos HTTP mediante los que vamos a realizar
 * las operaciones CRUD en nuestra API.
 */
public interface UserApiDAO {
    @GET("users")
    Call<List<UserApiEntity>> getAll();

    @GET("users/{id}")
    Call<UserApiEntity> getById(@Path("id") long id);

    @POST("users")
    Call<UserApiEntity> save(@Body UserApiEntity user);

    @PUT("users/{id}")
    Call<UserApiEntity> update(@Path("id") long id, @Body UserApiEntity user);

    @DELETE("users/{id}")
    Call<UserApiEntity> delete(@Path("id") long id);

}
