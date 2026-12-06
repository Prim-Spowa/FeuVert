package fr.primspowa.feuvert.model;

import fr.primspowa.feuvert.domain.Statut;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "decision")
public class Decision {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "point_id", nullable = false)
    private Long pointId;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut;
    @Column(length = 2000)
    private String commentaire;
    @Column(name = "avec_capture", nullable = false)
    private boolean avecCapture;
    @Column(name = "prise_le", nullable = false)
    private LocalDateTime priseLe;

    protected Decision() {
    }

    public Decision(Long pointId, Statut statut, String commentaire, boolean avecCapture, LocalDateTime priseLe) {
        this.pointId = pointId;
        this.statut = statut;
        this.commentaire = commentaire;
        this.avecCapture = avecCapture;
        this.priseLe = priseLe;
    }

    public Long getId() { return id; }
    public Long getPointId() { return pointId; }
    public Statut getStatut() { return statut; }
    public String getCommentaire() { return commentaire; }
    public boolean isAvecCapture() { return avecCapture; }
    public LocalDateTime getPriseLe() { return priseLe; }
}
