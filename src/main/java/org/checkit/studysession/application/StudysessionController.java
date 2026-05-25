package org.checkit.studysession.application;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.checkit.notif.domain.Notif;
import org.checkit.studysession.domain.StudysessionService;
import org.checkit.studysession.dto.ActiveSessionResponseDto;
import org.checkit.studysession.dto.AddDistractorsToStudysessionDto;
import org.checkit.studysession.dto.CreateStudysessionDto;
import org.checkit.studysession.dto.StudysessionResponseDto;
import org.checkit.user.domain.User;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/study-sessions")
@RequiredArgsConstructor

public class StudysessionController {
    private final StudysessionService studysessionService;
    @PostMapping
    public ResponseEntity<StudysessionResponseDto> startSession(
            @AuthenticationPrincipal User user,
            @Valid @RequestBody CreateStudysessionDto dto) {

        StudysessionResponseDto response = studysessionService.startSession(user, dto);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Finaliza una sesión activa marcando su endTime.

    @PatchMapping("/{sessionId}/end")
    public ResponseEntity<StudysessionResponseDto> endSession(
            @AuthenticationPrincipal User user,
            @PathVariable Long sessionId) {

        return ResponseEntity.ok(studysessionService.endSession(user, sessionId));
    }

    //Devuelve historial de las sesiones del usuario

    @GetMapping
    public ResponseEntity<List<StudysessionResponseDto>> getUserSessions(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(studysessionService.getUserSessions(user));
    }

    /**
     * GET /api/study-sessions/active
     * Devuelve la configuración de la sesión activa (URLs bloqueadas).
     * Usada por la extensión de Chrome y la app móvil.
     */
    @GetMapping("/active")
    public ResponseEntity<ActiveSessionResponseDto> getActiveSession(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(studysessionService.getActiveMobileSessionConfig(user));
    }

    /**
     * POST /api/study-sessions/{sessionId}/distractors
     * Agrega distractores (URLs bloqueadas) a una sesión activa.
     */
    @PostMapping("/{sessionId}/distractors")
    public ResponseEntity<StudysessionResponseDto> addDistractors(
            @AuthenticationPrincipal User user,
            @PathVariable Long sessionId,
            @Valid @RequestBody AddDistractorsToStudysessionDto dto) {

        return ResponseEntity.ok(studysessionService.addDistractors(user, sessionId, dto));
    }

    /**
     * POST /api/study-sessions/micro-notification
     * Dispara una micro-notificación motivacional dentro de la sesión activa.
     */
    @PostMapping("/micro-notification")
    public ResponseEntity<Notif> triggerMicroNotification(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(studysessionService.triggerInSessionMicroNotification(user));
    }

    /**
     * GET /api/study-sessions/widget-message
     * Devuelve el mensaje motivacional para el widget de la app.
     */
    @GetMapping("/widget-message")
    public ResponseEntity<String> getWidgetMessage(
            @AuthenticationPrincipal User user) {

        return ResponseEntity.ok(studysessionService.getWidgetMotivationMessage(user));
    }
}
