package org.example.rest;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.models.User;

/**
 * Clase que representa el modelo de usuario, para poder enlazar (bind) los datos que
 * la API nos devuelve en formato .JSON con tipos de Java.
 * @see User
 */
@Data
@AllArgsConstructor
@NoArgsConstructor //Jackson necesita un constructor vacío para poder deserializar
@JsonIgnoreProperties(ignoreUnknown = true) //Para ignorar los campos que sí están en el JSON pero no en nuestro modelo
public class UserApiEntity {

    @JsonProperty("id")
    private long id;

    @JsonProperty("name")
    private String name;

    @JsonProperty("username")
    private String username;

    @JsonProperty("email")
    private String email;
}
