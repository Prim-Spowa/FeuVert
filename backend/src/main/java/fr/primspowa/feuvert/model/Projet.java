package fr.primspowa.feuvert.model;

import fr.primspowa.feuvert.domain.Statut;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "projet")
public class Projet {
    public enum Etat { OUVERT, CLOS }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false, length = 160)
    private String nom;
    @Column(name = "client_nom", nullable = false, length = 160)
    private String clientNom;
    @Column(length = 2000)
    private String description;
    @Column(name = "token_client", nullable = false, unique = true, length = 64, updatable = false)
    private String tokenClient;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Etat statut = Etat.OUVERT;
    @Column(name = "cree_le", nullable = false)
    private LocalDateTime creeLe;
    @Column(name = "cloture_le")
    private LocalDateTime clotureLe;

    @OneToMany(mappedBy = "projet", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordre ASC")
    private List<PointRecette> points = new ArrayList<>();

    protected Projet() {
    }

    public Projet(String nom, String clientNom, String description, String tokenClient, LocalDateTime creeLe) {
        this.nom = nom;
        this.clientNom = clientNom;
        this.description = description;
        this.tokenClient = tokenClient;
        this.creeLe = creeLe;
    }

    public PointRecette ajouterPoint(String titre, String description) {
        PointRecette p = new PointRecette(this, points.size() + 1, titre, description);
        points.add(p);
        return p;
    }

    public List<Statut> statuts() {
        return points.stream().map(PointRecette::getStatut).toList();
    }

    public void cloturer(LocalDateTime quand) {
        this.statut = Etat.CLOS;
        this.clotureLe = quand;
    }

    public boolean estClos() { return statut == Etat.CLOS; }

    public Long getId() { return id; }
    public String getNom() { return nom; }
    public String getClientNom() { return clientNom; }
    public String getDescription() { return description; }
    public String getTokenClient() { return tokenClient; }
    public Etat getStatut() { return statut; }
    public LocalDateTime getCreeLe() { return creeLe; }
    public LocalDateTime getClotureLe() { return clotureLe; }
    public List<PointRecette> getPoints() { return points; }
}
