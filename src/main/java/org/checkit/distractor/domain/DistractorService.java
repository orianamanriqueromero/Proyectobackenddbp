package org.checkit.distractor.domain;

import lombok.RequiredArgsConstructor;
import org.checkit.distractor.dto.CreateDistractorDto;
import org.checkit.distractor.dto.DistractorResponseDto;
import org.checkit.distractor.infrastructure.DistractorRepository;
import org.checkit.user.domain.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor
@Service

public class DistractorService {
    private final DistractorRepository distractorRepository;

    @Transactional
    public DistractorResponseDto createDistractor(User user, CreateDistractorDto dto) {
        Distractor distractor = new Distractor();
        distractor.setName(dto.getName());
        distractor.setUrl(dto.getUrl());
        distractor.setUser(user);

        return toDto(distractorRepository.save(distractor));
    }
    public List<DistractorResponseDto> getUserDistractors(User user) {
        return distractorRepository.findByUser(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }
    private DistractorResponseDto toDto(Distractor d) {
        DistractorResponseDto dto = new DistractorResponseDto();
        dto.setId(d.getId());
        dto.setName(d.getName());
        dto.setUrl(d.getUrl());
        return dto;
    }
}

