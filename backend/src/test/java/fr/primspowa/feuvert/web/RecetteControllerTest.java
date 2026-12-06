package fr.primspowa.feuvert.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import fr.primspowa.feuvert.domain.Statut;
import fr.primspowa.feuvert.service.RecetteService;
import java.util.NoSuchElementException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

class RecetteControllerTest {
    private RecetteService service;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        service = mock(RecetteService.class);
        mvc = MockMvcBuilders.standaloneSetup(new RecetteController(service))
                .setControllerAdvice(new ApiExceptionHandler()).build();
    }

    @Test
    void lienInconnuDonne404() throws Exception {
        when(service.projetClient("zzz")).thenThrow(new NoSuchElementException("Lien de recette invalide"));
        mvc.perform(get("/api/recette/zzz")).andExpect(status().isNotFound());
    }

    @Test
    void decisionAvecCaptureEstTransmise() throws Exception {
        mvc.perform(multipart("/api/recette/tok/points/3/decision")
                        .file(new MockMultipartFile("capture", "c.png", "image/png", new byte[]{1, 2, 3}))
                        .param("statut", "REFUSE").param("commentaire", "Bug"))
                .andExpect(status().isOk());
        verify(service).decider(eq("tok"), eq(3L), eq(Statut.REFUSE), eq("Bug"), any());
    }

    @Test
    void decisionInconnueDonne400() throws Exception {
        mvc.perform(multipart("/api/recette/tok/points/3/decision").param("statut", "PEUT_ETRE"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void pvTropTotDonne409() throws Exception {
        when(service.pvClient("tok")).thenThrow(new IllegalStateException("pas prêt"));
        mvc.perform(get("/api/recette/tok/pv")).andExpect(status().isConflict());
    }
}
