package org.example.database;

import org.example.config.Config;
import org.example.dao.UserDao;
import org.example.models.User;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.stream.Collectors;

/**
 * Clase que representa un JDBIManager que crea la base de datos, e inicia (o no) sus tablas y datos de prueba según las
 * propiedades de la configuración.
 * @see Config
 */
public class JDBIManager {
    private static final Logger logger = LoggerFactory.getLogger(JDBIManager.class);

    private static JDBIManager instance;
    private final Jdbi jdbi;

    private JDBIManager() {
        logger.debug("JDBI: Creando instancia única de JDBI");

        String databaseUrl = Config.getInstance().getDatabaseUrl();
        this.jdbi = Jdbi.create(databaseUrl);
        jdbi.installPlugin(new SqlObjectPlugin());

        boolean initTables = Config.getInstance().initTables();
        if (initTables) {
            logger.debug("JDBI: Creando tablas en la base de datos local");
            executeSqlScriptFromResources("tables.sql");
        }
    }

    /**
     * Devuelve una instancia única del JDBIManager, para hacerlo Singleton.
     * @return la instancia.
     */
    public static synchronized JDBIManager getInstance() {
        logger.debug("JDBI: Proporcionando instancia única del JDBIManager");

        if (instance == null) {
            instance = new JDBIManager();
        }
        return instance;
    }

    /**
     * Obtiene un DAO de usuarios a demanda usando JDBI.
     * @see UserDao
     * @return Una implementación dinámica de UserDao
     */
    public UserDao getUserDao() {
        logger.debug("JDBI: Obteniendo DAO de usuarios.");
        return jdbi.onDemand(UserDao.class);
    }

    /**
     * Ejecuta un script SQL desde resources.
     *
     * @param resourcePath Ruta del recurso a ejecutar
     */
    private void executeSqlScriptFromResources(String resourcePath) {
        logger.debug("JDBI: Cargando script SQL desde recursos: " + resourcePath);
        try (InputStream is = getClass().getClassLoader().getResourceAsStream(resourcePath);
             BufferedReader reader = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8))) {

            String script = reader.lines().collect(Collectors.joining("\n"));
            jdbi.useHandle(handle -> handle.createScript(script).execute());
        } catch (Exception e) {
            logger.error("JDBI: Error al ejecutar el script SQL desde recursos");
            logger.error("JDBI: Error: {}", e.getMessage());
        }
    }
}
