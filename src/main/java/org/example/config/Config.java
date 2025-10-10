package org.example.config;

import com.github.benmanes.caffeine.cache.Cache;
import org.example.database.JDBIManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Clase que representa la configuración de la aplicación. Se instancia de forma única (siguiendo el patrón Singleton),
 * carga las propiedades necesarias desde el correspondiente archivo en resources y las guarda en properties.
 */
public class Config {
    private static final Logger logger = LoggerFactory.getLogger(Config.class);

    private static Config instance;
    private static String resourceName = "config.properties";
    private final Properties properties;


    /**
     * Constructor privado que carga el archivo de propiedades o, en caso de fallo, aplica propiedades por defecto {@link #setDefaults()}.
     */
    private Config() {
        logger.debug("CONFIG: Intentando leer el archivo de propiedades");
        this.properties = new Properties();

        try (InputStream input = getClass().getClassLoader().getResourceAsStream(resourceName)) {
            if (input == null) {
                logger.info("Archivo de configuración no encontrado, se aplican valores por defecto");
                setDefaults();
            } else {
                logger.info("Archivo de configuración cargado.");
                properties.load(input);
            }
        } catch (IOException ex) {
            logger.error("Error al cargar el archivo de propiedades. Se usarán valores por defecto.", ex);
            System.err.println("Error al cargar el archivo de propiedades. Se usarán valores por defecto.");
            setDefaults();
        }
    }

    /**
     * Devuelve una instancia única de la configuración, para hacerla Singleton.
     * @return la instancia
     */
    public static synchronized Config getInstance() {
        logger.debug("CONFIG: Proporcionando instancia única de la configuración del programa");

        if (instance == null) {
            instance = new Config();
        }
        return instance;
    }

    /**
     * Establece valores por defecto cuando no se puede leer el archivo de propiedades.
     */
    private void setDefaults() {
        logger.debug("CONFIG: Estableciendo valores por defecto");

        properties.setProperty("database.url", "jdbc:h2:mem:usuarios;DB_CLOSE_DELAY=-1");
        properties.setProperty("database.init.tables", "true");
        properties.setProperty("api.url", "https://jsonplaceholder.typicode.com/");
        properties.setProperty("cache.size", "5");
        properties.setProperty("cache.expiration.time", "5");

    }

    /**
     * Obtiene la URL de la base de datos del archivo de propiedades.
     * @return la URL.
     * @see JDBIManager
     */
    public String getDatabaseUrl() {
        logger.debug("CONFIG: Obteniendo URL de la base de datos del archivo de propiedades");

        return properties.getProperty("database.url");
    }

    /**
     * Obtiene el valor de la propiedad database.init.tables del archivo de propiedades.
     * @return true si se deben crear tablas, false en caso contrario.
     * @see JDBIManager
     */
    public boolean initTables() {
        logger.debug("CONFIG: Obteniendo init.tables del archivo de propiedades");

        return Boolean.parseBoolean(properties.getProperty("database.init.tables"));
    }

    /**
     * Obtiene la URL de la API del archivo de propiedades.
     *
     * @return la URL.
     */
    public String getApiURL(){
        logger.debug("CONFIG: Obteniendo URL de la API del archivo de propiedades");

        return properties.getProperty("api.url");
    }

    /**
     * Obtiene el tamaño máximo de la caché del archivo de propiedades.
     * @return el tamaño máximo.
     * @see Cache
     */
    public long getCacheSize() {
        logger.debug("CONFIG: Obteniendo tamaño de la caché del archivo de propiedades");

        return Long.parseLong(properties.getProperty("cache.size"));
    }

    /**
     * Obtiene el tiempo de expiración de la caché del archivo de propiedades.
     * @return el tiempo de expiración.
     * @see Cache
     */
    public long getCacheExpirationTime() {
        logger.debug("CONFIG: Obteniendo tiempo de expiración de la caché del archivo de propiedades");

        return Long.parseLong(properties.getProperty("cache.expiration.time"));
    }
}
