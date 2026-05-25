package org.checkit.studysession.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;
@Data
public class AddDistractorsToStudysessionDto {

    @NotEmpty(message = "No te distraigas")
    private List<Long> distractorIds;
}
