package fr.primspowa.feuvert.service;

import fr.primspowa.feuvert.domain.Statut;
import fr.primspowa.feuvert.model.PointRecette;
import fr.primspowa.feuvert.model.Projet;
import java.time.LocalDateTime;
import java.util.List;

/** Vues renvoyées par l'API. Construites dans la transaction du service (open-in-view est désactivé). */
public final class Dtos {
    private Dtos() {
    }

    public record PointDto(Long id, int ordre, String titre, String description, Statut statut,
                           String commentaire, boolean aCapture, LocalDateTime decideLe) {
        static PointDto of(PointRecette p) {
            return new PointDto(p.getId(), p.getOrdre(), p.getTitre(), p.getDescription(), p.getStatut(),
                    p.getCommentaire(), p.aUneCapture(), p.getDecideLe());
        }
    }

    /** {@code tokenClient} n'est renseigné que pour le prestataire. */
    public record ProjetDto(Long id, String nom, String clientNom, String description, String statut,
                            String tokenClient, LocalDateTime clotureLe, List<PointDto> points) {
        static ProjetDto of(Projet p, boolean avecToken) {
            return new ProjetDto(p.getId(), p.getNom(), p.getClientNom(), p.getDescription(), p.getStatut().name(),
                    avecToken ? p.getTokenClient() : null, p.getClotureLe(),
                    p.getPoints().stream().map(PointDto::of).toList());
        }
    }

    public record ProjetResume(Long id, String nom, String clientNom, String statut, int nbPoints, int nbAcceptes) {
        static ProjetResume of(Projet p) {
            int ok = (int) p.getPoints().stream().filter(x -> x.getStatut() == Statut.ACCEPTE).count();
            return new ProjetResume(p.getId(), p.getNom(), p.getClientNom(), p.getStatut().name(), p.getPoints().size(), ok);
        }
    }

    public record Capture(String type, byte[] octets) {
    }
}
