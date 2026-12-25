package com.palancawilson.geskitinfo_backend.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Pedido de verificação de chegada ao ISPTEC. */
public record ChegadaRequest(
        @Size(max = 120, message = "Local deve ter no máximo 120 caracteres") String local,
        @Pattern(regexp = "^$|^-?\\d{1,2}(\\.\\d+)?$", message = "Latitude inválida") String latitude,
        @Pattern(regexp = "^$|^-?\\d{1,3}(\\.\\d+)?$", message = "Longitude inválida") String longitude) {}