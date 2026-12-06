package fr.primspowa.feuvert.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import fr.primspowa.feuvert.domain.Statut;
import fr.primspowa.feuvert.model.Decision;
import fr.primspowa.feuvert.model.Projet;
import fr.primspowa.feuvert.repo.DecisionRepository;
import fr.primspowa.feuvert.repo.ProjetRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

class RecetteServiceTest {
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};

    private ProjetRepository projets;
    private DecisionRepository decisions;
    private RecetteService service;
    private Projet projet;

    @BeforeEach
    void setUp() {
        projets = mock(ProjetRepository.class);
        decisions = mock(DecisionRepository.class);
        Clock clock = Clock.fixed(Instant.parse("2026-12-06T14:30:00Z"), ZoneOffset.UTC);
        service = new RecetteService(projets, decisions, clock);
        projet = new Projet("Site vitrine", "Garage Dupont", null, "tok", LocalDateTime.of(2026, 12, 1, 9, 0));
        var p1 = projet.ajouterPoint("Formulaire de contact", null);
        var p2 = projet.ajouterPoint("Page tarifs", null);
        ReflectionTestUtils.setField(projet, "id", 7L);
        ReflectionTestUtils.setField(p1, "id", 1L);
        ReflectionTestUtils.setField(p2, "id", 2L);
        when(projets.findByTokenClient("tok")).thenReturn(java.util.Optional.of(projet));
    }

    @Test
    void lesTokensSontLongsEtDifferents() {
        String a = RecetteService.nouveauToken();
        String b = RecetteService.nouveauToken();
        assertNotEquals(a, b);
        assertTrue(a.length() >= 32);
    }

    @Test
    void accepterUnPointNeClotPasLaRecetteTantQueTousNeSontPasAcceptes() {
        service.decider("tok", 1L, Statut.ACCEPTE, null, null);
        assertFalse(projet.estClos());
        verify(decisions).save(any(Decision.class));
    }

    @Test
    void accepterLeDernierPointCloture() {
        service.decider("tok", 1L, Statut.ACCEPTE, null, null);
        service.decider("tok", 2L, Statut.ACCEPTE, "Parfait", null);
        assertTrue(projet.estClos());
        assertNotNull(projet.getClotureLe());
    }

    @Test
    void refusSansCommentaireEstRejeteEtRienNEstEnregistre() {
        assertThrows(IllegalArgumentException.class, () -> service.decider("tok", 1L, Statut.REFUSE, " ", null));
        verify(decisions, never()).save(any());
        assertEquals(Statut.A_VALIDER, projet.getPoints().get(0).getStatut());
    }

    @Test
    void captureInvalideEstRejetee() {
        assertThrows(IllegalArgumentException.class,
                () -> service.decider("tok", 1L, Statut.REFUSE, "Bug", "<html>".getBytes()));
    }

    @Test
    void refusAvecCaptureEstEnregistre() {
        service.decider("tok", 1L, Statut.REFUSE, "Le bouton ne répond pas", PNG);
        var point = projet.getPoints().get(0);
        assertEquals(Statut.REFUSE, point.getStatut());
        assertTrue(point.aUneCapture());
        assertEquals("image/png", point.getCaptureType());
    }

    @Test
    void jetonInconnuDonneIntrouvable() {
        when(projets.findByTokenClient("zzz")).thenReturn(java.util.Optional.empty());
        assertThrows(NoSuchElementException.class, () -> service.projetClient("zzz"));
    }

    @Test
    void pointDUnAutreProjetEstIntrouvable() {
        assertThrows(NoSuchElementException.class, () -> service.decider("tok", 99L, Statut.ACCEPTE, null, null));
    }

    @Test
    void pasDeDecisionApresCloture() {
        service.decider("tok", 1L, Statut.ACCEPTE, null, null);
        service.decider("tok", 2L, Statut.ACCEPTE, null, null);
        assertThrows(IllegalStateException.class, () -> service.decider("tok", 1L, Statut.REFUSE, "Finalement non", null));
    }

    @Test
    void pvIndisponibleTantQueLaRecetteNEstPasTerminee() {
        assertThrows(IllegalStateException.class, () -> service.pvClient("tok"));
    }

    @Test
    void pvGenereUnPdfQuandTousLesPointsSontAcceptes() {
        service.decider("tok", 1L, Statut.ACCEPTE, null, null);
        service.decider("tok", 2L, Statut.ACCEPTE, "Très bien", null);
        byte[] pdf = service.pvClient("tok");
        assertEquals("%PDF", new String(pdf, 0, 4, java.nio.charset.StandardCharsets.US_ASCII));
    }

    @Test
    void remettreAValiderSeulementUnPointRefuse() {
        when(projets.findById(7L)).thenReturn(java.util.Optional.of(projet));
        assertThrows(IllegalStateException.class, () -> service.remettreAValider(7L, 1L));
        service.decider("tok", 1L, Statut.REFUSE, "Bug", null);
        service.remettreAValider(7L, 1L);
        assertEquals(Statut.A_VALIDER, projet.getPoints().get(0).getStatut());
    }

    @Test
    void ajoutDePointInterditApresCloture() {
        when(projets.findById(7L)).thenReturn(java.util.Optional.of(projet));
        service.decider("tok", 1L, Statut.ACCEPTE, null, null);
        service.decider("tok", 2L, Statut.ACCEPTE, null, null);
        assertThrows(IllegalStateException.class, () -> service.ajouterPoint(7L, "Nouveau", null));
    }
}
