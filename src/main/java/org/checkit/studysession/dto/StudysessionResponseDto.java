package org.checkit.studysession.dto;

import lombok.Data;
import org.checkit.studysession.domain.Method;

import java.time.ZonedDateTime;


    @Data
    public class StudysessionResponseDto {
        private Long id;
        private ZonedDateTime startTime;
        private ZonedDateTime endTime;
        private Method method;
        private boolean active; // true si endTime es null
    }

