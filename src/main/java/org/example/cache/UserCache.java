package org.example.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.example.config.Config;
import org.example.models.User;

import java.util.concurrent.TimeUnit;

/**
 * Clase que representa la caché LRU de usuarios.
 */
public class UserCache {

    /**
     * Devuelve una caché de usuarios. Tanto su tiempo de expiración como el tamaño máximo se determinan
     * en el archivo config.properties de resources y se rescatan desde la configuración del programa.
     * @return la caché LRU ya configurada.
     * @see User
     * @see Config
     */
    public static synchronized Cache<Long, User> provideCache() {
        return Caffeine.newBuilder()
                .expireAfterWrite(Config.getInstance().getCacheExpirationTime(), TimeUnit.MINUTES)
                .maximumSize(Config.getInstance().getCacheSize())
                .build();
    }
}