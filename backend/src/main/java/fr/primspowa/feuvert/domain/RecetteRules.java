package fr.primspowa.feuvert.domain;

import java.util.Collection;

/** Règles de la recette, sans dépendance à Spring ni à la base. */
public final class RecetteRules {
    public static final int COMMENTAIRE_MAX = 2000;

    private RecetteRules() {
    }

    /**
     * Vérifie une décision du client.
     * @return un message d'erreur, ou {@code null} si la décision est valide.
     */
    public static String verifierDecision(Statut nouveau, String commentaire) {
        if (nouveau == null || nouveau == Statut.A_VALIDER) {
            return "La décision doit être « accepté » ou « refusé »";
        }
        String c = commentaire == null ? "" : commentaire.trim();
        if (c.length() > COMMENTAIRE_MAX) {
            return "Commentaire trop long (" + COMMENTAIRE_MAX + " caractères maximum)";
        }
        if (nouveau == Statut.REFUSE && c.isEmpty()) {
            return "Un refus doit être expliqué par un commentaire";
        }
        return null;
    }

    /** Vrai s'il y a au moins un point et que tous sont acceptés : le procès-verbal peut être émis. */
    public static boolean toutAccepte(Collection<Statut> statuts) {
        return !statuts.isEmpty() && statuts.stream().allMatch(s -> s == Statut.ACCEPTE);
    }
}
