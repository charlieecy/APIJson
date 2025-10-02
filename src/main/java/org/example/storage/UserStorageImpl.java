package org.example.storage;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.example.exceptions.StorageException;
import org.example.models.User;
import org.example.repository.UserRepositoryImpl;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Implementación del storage de usuarios.
 * @see UserStorage
 */
public class UserStorageImpl implements UserStorage {

    private final Logger logger = LoggerFactory.getLogger(UserRepositoryImpl.class);

    /**
     * Escribe en un fichero .json la lista de usuarios que hay almacenados en la base de datos.
     * @param usersList lista de usuarios.
     * @param filePath ruta donde queremos crear el fichero .json
     * @throws StorageException si la ruta no es válida o si se produce algún error al escribir.
     */
    @Override
    public void fileWrite(List<User> usersList, String filePath) throws StorageException {
        if (filePath == null || filePath.isEmpty()) {
            logger.error("STORAGE: La ruta del archivo no puede ser nula o estar vacía");
            throw new StorageException("La ruta del archivo no puede ser nula o estar vacía");
        }

        var ruta = Path.of(filePath);

        //OJO, debemos meterlo en un try catch porque .newBufferedWritter puede lanzar una
        //IOException (que es de tipo checked)
        try {
            //Se instancia el mapper de la librería Jackson
            ObjectMapper mapper = new ObjectMapper();
            //Se configura para que el .json escrito esté indentado
            mapper.enable(SerializationFeature.INDENT_OUTPUT);
            //Para que pueda serializar/deserializar los tipos Date de Java (LocalDate, LocalDateTime...)
            mapper.registerModule(new JavaTimeModule());
            //La escritura del archivo .json en sí
            mapper.writeValue(Files.newBufferedWriter(ruta, StandardCharsets.UTF_8), usersList);
            logger.debug("STORAGE: Datos correctamente escritos en el archivo: {} ", ruta);
        } catch (IOException ex) {
            logger.error("STORAGE: No se ha podido escribir en el archivo .json la lista de usuarios");
            throw new StorageException("No se ha podido escribir en el archivo .json la lista de usuarios");
        }
    }
}
