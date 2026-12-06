package fr.primspowa.feuvert.repo;

import fr.primspowa.feuvert.model.Decision;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DecisionRepository extends JpaRepository<Decision, Long> {
}
