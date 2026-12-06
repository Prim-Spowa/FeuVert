package fr.primspowa.feuvert.service;

import fr.primspowa.feuvert.domain.CaptureValidator;
import fr.primspowa.feuvert.domain.PvContenu;
import fr.primspowa.feuvert.domain.PvLigne;
import fr.primspowa.feuvert.domain.RecetteRules;
import fr.primspowa.feuvert.domain.Statut;
import fr.primspowa.feuvert.model.Decision;
import fr.primspowa.feuvert.model.PointRecette;
import fr.primspowa.feuvert.model.Projet;
import fr.primspowa.feuvert.repo.DecisionRepository;
import fr.primspowa.feuvert.repo.ProjetRepository;
import java.security.SecureRandom;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecetteService {
    private static final SecureRandom RANDOM = new SecureRandom();

    private final ProjetRepository projets;
    private final DecisionRepository decisions;
    private final Clock clock;

    public RecetteService(ProjetRepository projets, DecisionRepository decisions, Clock clock) {
        this.projets = projets;
        this.decisions = decisions;
        this.clock = clock;
    }

    /** Jeton imprévisible (192 bits) placé dans le lien envoyé au client. */
    static String nouveauToken() {
        byte[] b = new byte[24];
        RANDOM.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    // ---------- côté prestataire ----------

    @Transactional
    public Dtos.ProjetDto creerProjet(String nom, String clientNom, String description, List<String> points) {
        Projet p = new Projet(nom.trim(), clientNom.trim(), description, nouveauToken(), LocalDateTime.now(clock));
        if (points != null) {
            points.stream().map(String::trim).filter(s -> !s.isEmpty()).forEach(t -> p.ajouterPoint(t, null));
        }
        return Dtos.ProjetDto.of(projets.save(p), true);
    }

    @Transactional(readOnly = true)
    public List<Dtos.ProjetResume> lister() {
        return projets.findAllByOrderByCreeLeDesc().stream().map(Dtos.ProjetResume::of).toList();
    }

    @Transactional(readOnly = true)
    public Dtos.ProjetDto projet(Long id) {
        return Dtos.ProjetDto.of(charger(id), true);
    }

    @Transactional
    public Dtos.ProjetDto ajouterPoint(Long projetId, String titre, String description) {
        Projet p = charger(projetId);
        if (p.estClos()) {
            throw new IllegalStateException("La recette est terminée : on ne peut plus ajouter de point");
        }
        p.ajouterPoint(titre.trim(), description);
        return Dtos.ProjetDto.of(p, true);
    }

    /** Le prestataire a corrigé un point refusé : il repart en attente de validation. */
    @Transactional
    public Dtos.ProjetDto remettreAValider(Long projetId, Long pointId) {
        Projet p = charger(projetId);
        if (p.estClos()) {
            throw new IllegalStateException("La recette est terminée");
        }
        PointRecette point = point(p, pointId);
        if (point.getStatut() != Statut.REFUSE) {
            throw new IllegalStateException("Seul un point refusé peut être remis en validation");
        }
        point.remettreAValider();
        return Dtos.ProjetDto.of(p, true);
    }

    // ---------- côté client (par jeton) ----------

    @Transactional(readOnly = true)
    public Dtos.ProjetDto projetClient(String token) {
        return Dtos.ProjetDto.of(parToken(token), false);
    }

    /**
     * Enregistre la décision du client sur un point. Quand le dernier point est accepté,
     * la recette est close et le procès-verbal devient disponible.
     */
    @Transactional
    public Dtos.ProjetDto decider(String token, Long pointId, Statut statut, String commentaire, byte[] capture) {
        Projet p = parToken(token);
        if (p.estClos()) {
            throw new IllegalStateException("La recette est terminée : le procès-verbal a été émis");
        }
        String erreur = RecetteRules.verifierDecision(statut, commentaire);
        if (erreur == null) {
            erreur = CaptureValidator.verifier(capture);
        }
        if (erreur != null) {
            throw new IllegalArgumentException(erreur);
        }
        PointRecette point = point(p, pointId);
        LocalDateTime maintenant = LocalDateTime.now(clock);
        boolean avecCapture = capture != null && capture.length > 0;
        point.decider(statut, commentaire, capture, avecCapture ? CaptureValidator.typeDetecte(capture) : null, maintenant);
        decisions.save(new Decision(point.getId(), statut, point.getCommentaire(), avecCapture, maintenant));
        if (RecetteRules.toutAccepte(p.statuts())) {
            p.cloturer(maintenant);
        }
        return Dtos.ProjetDto.of(p, false);
    }

    @Transactional(readOnly = true)
    public Dtos.Capture captureClient(String token, Long pointId) {
        return capture(parToken(token), pointId);
    }

    @Transactional(readOnly = true)
    public Dtos.Capture capturePrestataire(Long projetId, Long pointId) {
        return capture(charger(projetId), pointId);
    }

    // ---------- procès-verbal ----------

    @Transactional(readOnly = true)
    public byte[] pvClient(String token) {
        return pv(parToken(token));
    }

    @Transactional(readOnly = true)
    public byte[] pvPrestataire(Long projetId) {
        return pv(charger(projetId));
    }

    private byte[] pv(Projet p) {
        if (!p.estClos()) {
            throw new IllegalStateException("Le procès-verbal n'est disponible que lorsque tous les points sont acceptés");
        }
        List<PvLigne> lignes = p.getPoints().stream()
                .map(x -> new PvLigne(x.getOrdre(), x.getTitre(), x.getStatut(), x.getCommentaire(), x.getDecideLe()))
                .toList();
        return PvPdf.generer(new PvContenu(p.getId(), p.getNom(), p.getClientNom(), p.getClotureLe(), lignes));
    }

    // ---------- outils ----------

    private Dtos.Capture capture(Projet p, Long pointId) {
        PointRecette point = point(p, pointId);
        if (!point.aUneCapture()) {
            throw new NoSuchElementException("Pas de capture pour ce point");
        }
        return new Dtos.Capture(point.getCaptureType(), point.getCapture());
    }

    private Projet charger(Long id) {
        return projets.findById(id).orElseThrow(() -> new NoSuchElementException("Projet introuvable"));
    }

    private Projet parToken(String token) {
        return projets.findByTokenClient(token).orElseThrow(() -> new NoSuchElementException("Lien de recette invalide"));
    }

    private PointRecette point(Projet p, Long pointId) {
        return p.getPoints().stream().filter(x -> x.getId().equals(pointId)).findFirst()
                .orElseThrow(() -> new NoSuchElementException("Point introuvable"));
    }
}
