package org.checkit.distractor.events;

import org.checkit.user.domain.User;
import org.springframework.context.ApplicationEvent;

public class DistractorOpenedEvent extends ApplicationEvent {
    private final User user;
    private final String distractorUrl;

    public DistractorOpenedEvent(Object source, User user, String distractorUrl) {
        super(source);
        this.user = user;
        this.distractorUrl = distractorUrl;
    }
}
