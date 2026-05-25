package org.checkit.studysession.domain;

import lombok.RequiredArgsConstructor;
import org.checkit.distractor.domain.Distractor;
import org.checkit.distractor.infrastructure.DistractorRepository;
import org.checkit.exception.BusinessException;
import org.checkit.notif.domain.Notif;
import org.checkit.notif.domain.Type;
import org.checkit.notif.infrastructure.NotifRepository;
import org.checkit.studysession.dto.ActiveSessionResponseDto;
import org.checkit.studysession.dto.AddDistractorsToStudysessionDto;
import org.checkit.studysession.dto.CreateStudysessionDto;
import org.checkit.studysession.dto.StudysessionResponseDto;
import org.checkit.studysession.infrastructure.StudysessionRepository;
import org.checkit.user.domain.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StudysessionService {

    private final StudysessionRepository studysessionRepository;
    private final NotifRepository notifRepository;
    private final DistractorRepository distractorRepository;


    @Transactional
    public StudysessionResponseDto startSession(User user, CreateStudysessionDto dto) {

        Studysession session = new Studysession();
        session.setStartTime(ZonedDateTime.now());
        session.setUser(user);

        return toDto(studysessionRepository.save(session));
    }




    public ActiveSessionResponseDto getActiveMobileSessionConfig(User user) {
        ActiveSessionResponseDto dto = new ActiveSessionResponseDto();
        dto.setBlockingActive(true);

        // obtener las apps que el usuario quiera bloquear
        List<String> rules = user.getDistractors().stream()
                .map(Distractor::getUrl)
                .collect(Collectors.toList());
        dto.setRestrictedUrls(rules);
        return dto;
    }

    public Notif triggerInSessionMicroNotification(User user) {
        String[] reminders = {
                "Tiempo de descansar!",
                "Mantente hidratado, toma agua!",
                "Momento de una pausa activa"
        };
        int randomIndex = (int) (Math.random() * reminders.length);

        Notif notification = new Notif();
        notification.setUser(user);
        notification.setMessage(reminders[randomIndex]);
        notification.setType(Type.SESSION);
        notification.setSentAt(ZonedDateTime.now());

        return notifRepository.save(notification);
    }

    public String getWidgetMotivationMessage(User user) {
        int hour = ZonedDateTime.now().getHour();
        if (hour >= 23 || hour < 4) {
            return "Es tarde, a descansar";
        }

        if (user.getTasksCompleted() > 3) {
            return "Lo haces increíble";
        }

        return "Tú puedes!";
    }

    private StudysessionResponseDto toDto(Studysession s) {
        StudysessionResponseDto dto = new StudysessionResponseDto();
        dto.setId(s.getId());
        dto.setStartTime(s.getStartTime());
        dto.setEndTime(s.getEndTime());
        dto.setMethod(s.getMethod());
        dto.setActive(s.getEndTime() == null);
        return dto;
    }

    public StudysessionResponseDto endSession(User user, Long sessionId) {
        Studysession session = getSessionOfUser(user, sessionId);

        if (session.getEndTime() != null) {
            throw new BusinessException("La sesión ya fue finalizada");
        }

        session.setEndTime(ZonedDateTime.now());
        return toDto(studysessionRepository.save(session));
    }

    //lista de distractores
    @Transactional
    public StudysessionResponseDto addDistractors(User user, Long sessionId,
                                                  AddDistractorsToStudysessionDto dto) {
        Studysession session = getSessionOfUser(user, sessionId);

        if (session.getEndTime() != null) {
            throw new BusinessException("No puedes modificar una sesión ya finalizada");
        }

        List<Distractor> distractors = distractorRepository.findAllById(dto.getDistractorIds());

        // Verificar que todos los distractores pertenecen al usuario
        distractors.forEach(d -> {
            if (!d.getUser().getId().equals(user.getId())) {
                throw new BusinessException("El distractor id=" + d.getId() + " no te pertenece");
            }
        });

        session.getDistractors().addAll(distractors);
        return toDto(studysessionRepository.save(session));
    }
    // ─── Listar sesiones del usuario ──────────────────────────────────────────

    public List<StudysessionResponseDto> getUserSessions(User user) {
        return studysessionRepository.findByUser(user)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    private Studysession getSessionOfUser(User user, Long sessionId) {
        Studysession session = studysessionRepository.findById(sessionId)
                .orElseThrow(() -> new BusinessException("Sesión no encontrada"));

        if (!session.getUser().getId().equals(user.getId())) {
            throw new BusinessException("No tienes permiso para acceder a esta sesión");
        }
        return session;
    }
}