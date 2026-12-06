package fr.primspowa.feuvert.repo;

import fr.primspowa.feuvert.model.Projet;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProjetRepository extends JpaRepository<Projet, Long> {
    Optional<Projet> findByTokenClient(String tokenClient);
    List<Projet> findAllByOrderByCreeLeDesc();
}
