package org.checkit.distractor.application;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.checkit.distractor.domain.DistractorService;
import org.checkit.distractor.dto.CreateDistractorDto;
import org.checkit.distractor.dto.DistractorResponseDto;
import org.checkit.distractor.events.DistractorOpenedNotifier;
import org.checkit.user.domain.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/distractors")
@RequiredArgsConstructor
public class DistractorController {

    private final DistractorService distractorService;
    private final DistractorOpenedNotifier distractorOpenedNotifier;

    /**
     * POST /api/distractors
     * Crea un nuevo distractor (app/URL a bloquear) para el usuario autenticado.
     */
    @PostMapping
    public ResponseEntity<DistractorResponseDto> createDistractor(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateDistractorDto dto) {

        DistractorResponseDto response = distractorService.createDistractor(user, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * GET /api/distractors
     * Lista todos los distractores del usuario.
     */
    @GetMapping
    public ResponseEntity<List<DistractorResponseDto>> getUserDistractors(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(distractorService.getUserDistractors(user));
    }


    /**
     * POST /api/distractors/opened
     * La extensión de Chrome notifica que el usuario abrió un distractor durante
     * una sesión activa. Se genera una notificación de alerta.
     */
    @PostMapping("/opened")
    public ResponseEntity<Void> distractorOpened(
            @AuthenticationPrincipal User user,
            @RequestParam String url) {

        distractorOpenedNotifier.notify(user, url);
        return ResponseEntity.ok().build();
    }

}
