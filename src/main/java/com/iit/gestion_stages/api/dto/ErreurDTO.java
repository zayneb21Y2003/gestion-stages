package com.iit.gestion_stages.api.dto;

import java.time.LocalDateTime;
import java.util.Map;

/** Format unique des erreurs renvoyées par l'API. */
public record ErreurDTO(int status, String message, LocalDateTime date,
                        Map<String, String> champs) {

    public static ErreurDTO of(int status, String message) {
        return new ErreurDTO(status, message, LocalDateTime.now(), Map.of());
    }
}
