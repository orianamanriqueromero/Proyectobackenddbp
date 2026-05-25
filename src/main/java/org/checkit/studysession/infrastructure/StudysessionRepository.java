package org.checkit.studysession.infrastructure;

import org.checkit.studysession.domain.Studysession;
import org.checkit.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StudysessionRepository extends JpaRepository<Studysession, Long> {
    List<Studysession> findByUser(User user);

    // Sesión activa = sin endTime
    Optional<Studysession> findByUserAndEndTimeIsNull(User user);
}
