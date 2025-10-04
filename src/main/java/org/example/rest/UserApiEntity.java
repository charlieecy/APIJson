package org.example.rest;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * Clase que representa el modelo de usuario, para poder enlazar (bind) los datos que
 * la API nos devuelve en formato .JSON con tipos de Java.
 */
@Data
@AllArgsConstructor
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
