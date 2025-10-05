package org.example.rest;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.adapter.rxjava3.RxJava3CallAdapterFactory;
import retrofit2.converter.jackson.JacksonConverterFactory;

/**
 * Clase que representa la API Retrofit.
 */
public class RetroFitClient {

    private static Retrofit retrofit = null;

    //Synchronized para que, si varios hilos intentan acceder a este método al mismo tiempo,
    //sólo uno pueda hacerlo
    //Static para poder llamar al método sin tener que instanciar una clase RetroFitClient
    /**
     * Crea una instancia única de la API, con JackSon y JavaRx inyectadas.
     * @param baseUrl url de la API.
     * @return la instancia.
     */
    public synchronized static Retrofit getClient(String baseUrl) {
            if (retrofit == null) { //Patrón Singleton
                retrofit = new Retrofit.Builder()
                        .baseUrl(baseUrl) //Establecemos la URL base de la API, todas las peticiones que se hagan empiezan así
                        .addConverterFactory(JacksonConverterFactory.create()) //Le agregamos el mapeador de JSON a entidad
                        .addCallAdapterFactory(RxJava3CallAdapterFactory.create()) // Le agregamos RxJava
                        .build();
            }
            return retrofit; //Devolvemos la instancia única de la API
        }
}
