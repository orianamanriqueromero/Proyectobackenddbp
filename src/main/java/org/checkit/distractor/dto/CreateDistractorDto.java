package org.checkit.distractor.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CreateDistractorDto {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;

    // URL puede ser null si el distractor es sólo una app móvil sin URL
    private String url;}
