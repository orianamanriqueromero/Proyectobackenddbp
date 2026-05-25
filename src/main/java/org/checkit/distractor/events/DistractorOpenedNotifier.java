package org.checkit.distractor.events;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.checkit.notif.domain.Notif;
import org.checkit.notif.domain.Type;
import org.checkit.notif.infrastructure.NotifRepository;
import org.checkit.user.domain.User;
import org.checkit.user.infrastructure.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.ZonedDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class DistractorOpenedNotifier {

    private final NotifRepository notifRepository;
    private final ApplicationEventPublisher eventPublisher;


    @Transactional
    public Notif notify(User user, String distractorUrl) {
        log.info("Distractor detectado para usuario '{}': {}", user.getUsername(), distractorUrl);

        String message = "¡Vuelve a tu sesión! Abriste un sitio distractor: " + distractorUrl;

        Notif notif = new Notif();
        notif.setUser(user);
        notif.setMessage(message);
        notif.setType(Type.SESSION);
        notif.setSentAt(ZonedDateTime.now());

        Notif saved = notifRepository.save(notif);

        // Publicar evento por si otros listeners necesitan reaccionar (ej: stats)
        eventPublisher.publishEvent(new DistractorOpenedEvent(this, user, distractorUrl));

        return saved;
    }
}
