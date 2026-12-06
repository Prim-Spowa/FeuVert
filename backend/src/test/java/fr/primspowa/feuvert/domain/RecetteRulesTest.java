package fr.primspowa.feuvert.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import org.junit.jupiter.api.Test;

class RecetteRulesTest {
    @Test
    void refusSansCommentaireEstRejete() {
        assertNotNull(RecetteRules.verifierDecision(Statut.REFUSE, null));
        assertNotNull(RecetteRules.verifierDecision(Statut.REFUSE, "   "));
    }

    @Test
    void refusAvecCommentaireEstAccepte() {
        assertNull(RecetteRules.verifierDecision(Statut.REFUSE, "Le bouton ne fait rien"));
    }

    @Test
    void acceptationSansCommentaireEstAcceptee() {
        assertNull(RecetteRules.verifierDecision(Statut.ACCEPTE, null));
    }

    @Test
    void laDecisionAValiderEstInterdite() {
        assertNotNull(RecetteRules.verifierDecision(Statut.A_VALIDER, "x"));
        assertNotNull(RecetteRules.verifierDecision(null, "x"));
    }

    @Test
    void commentaireTropLongEstRejete() {
        assertNotNull(RecetteRules.verifierDecision(Statut.ACCEPTE, "a".repeat(RecetteRules.COMMENTAIRE_MAX + 1)));
    }

    @Test
    void pvSeulementSiTousLesPointsSontAcceptes() {
        assertFalse(RecetteRules.toutAccepte(List.of()));
        assertFalse(RecetteRules.toutAccepte(List.of(Statut.ACCEPTE, Statut.A_VALIDER)));
        assertFalse(RecetteRules.toutAccepte(List.of(Statut.ACCEPTE, Statut.REFUSE)));
        assertTrue(RecetteRules.toutAccepte(List.of(Statut.ACCEPTE, Statut.ACCEPTE)));
    }
}
