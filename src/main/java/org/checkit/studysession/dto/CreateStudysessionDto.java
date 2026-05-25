package org.checkit.studysession.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.ZonedDateTime;

@Data
public class CreateStudysessionDto {

    @NotNull(message = "El método de estudio es obligatorio")
    private String method; // "POMODORO"

    // Opcional: si el usuario quiere programar la sesión con anticipación
    private ZonedDateTime scheduledStart;
    private ZonedDateTime scheduledEnd;
}
