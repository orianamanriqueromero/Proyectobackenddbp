package org.checkit.distractor.infrastructure;

import org.checkit.distractor.domain.Distractor;
import org.checkit.user.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DistractorRepository extends JpaRepository<Distractor, Long> {
    List<Distractor> findByUser(User user);

}
