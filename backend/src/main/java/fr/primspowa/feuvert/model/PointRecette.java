package fr.primspowa.feuvert.model;

import fr.primspowa.feuvert.domain.Statut;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "point_recette")
public class PointRecette {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "projet_id")
    private Projet projet;
    @Column(nullable = false)
    private int ordre;
    @Column(nullable = false, length = 200)
    private String titre;
    @Column(length = 2000)
    private String description;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Statut statut = Statut.A_VALIDER;
    @Column(length = 2000)
    private String commentaire;
    @Basic(fetch = FetchType.LAZY)
    @Column(columnDefinition = "bytea")
    private byte[] capture;
    @Column(name = "capture_type", length = 30)
    private String captureType;
    @Column(name = "decide_le")
    private LocalDateTime decideLe;

    protected PointRecette() {
    }

    PointRecette(Projet projet, int ordre, String titre, String description) {
        this.projet = projet;
        this.ordre = ordre;
        this.titre = titre;
        this.description = description;
    }

    public void decider(Statut statut, String commentaire, byte[] capture, String captureType, LocalDateTime quand) {
        this.statut = statut;
        this.commentaire = commentaire == null || commentaire.isBlank() ? null : commentaire.trim();
        if (capture != null && capture.length > 0) {
            this.capture = capture;
            this.captureType = captureType;
        }
        this.decideLe = quand;
    }

    /** Après correction par le prestataire : le point repart en attente de validation. */
    public void remettreAValider() {
        this.statut = Statut.A_VALIDER;
        this.decideLe = null;
    }

    public boolean aUneCapture() { return captureType != null; }

    public Long getId() { return id; }
    public Projet getProjet() { return projet; }
    public int getOrdre() { return ordre; }
    public String getTitre() { return titre; }
    public String getDescription() { return description; }
    public Statut getStatut() { return statut; }
    public String getCommentaire() { return commentaire; }
    public byte[] getCapture() { return capture; }
    public String getCaptureType() { return captureType; }
    public LocalDateTime getDecideLe() { return decideLe; }
}
