package fr.primspowa.feuvert.domain;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class PvContenuTest {
    private static PvContenu pv(String commentaire) {
        var quand = LocalDateTime.of(2026, 12, 6, 14, 30);
        return new PvContenu(12, "Site vitrine", "Garage Dupont", quand,
                List.of(new PvLigne(1, "Formulaire de contact", Statut.ACCEPTE, commentaire, quand)));
    }

    @Test
    void numeroContientLaDateEtLIdentifiant() {
        assertEquals("PV-20261206-000012", pv(null).numero());
    }

    @Test
    void empreinteEstStablePourUnMemeContenu() {
        assertEquals(pv("ok").empreinte(), pv("ok").empreinte());
        assertEquals(64, pv("ok").empreinte().length());
    }

    @Test
    void empreinteChangeSiUneDecisionChange() {
        assertNotEquals(pv("ok").empreinte(), pv("ok modifié").empreinte());
    }
}
