package fr.primspowa.feuvert.web;

import fr.primspowa.feuvert.domain.Statut;
import fr.primspowa.feuvert.service.Dtos;
import fr.primspowa.feuvert.service.RecetteService;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

/** Routes du client, accessibles par le lien secret (jeton) : pas de compte à créer. */
@RestController
@RequestMapping("/api/recette/{token}")
public class RecetteController {
    private final RecetteService service;

    public RecetteController(RecetteService service) {
        this.service = service;
    }

    @GetMapping
    public Dtos.ProjetDto get(@PathVariable String token) {
        return service.projetClient(token);
    }

    @PostMapping(value = "/points/{pointId}/decision", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public Dtos.ProjetDto decider(@PathVariable String token, @PathVariable Long pointId,
                                  @RequestParam String statut,
                                  @RequestParam(required = false) String commentaire,
                                  @RequestParam(required = false) MultipartFile capture) throws IOException {
        Statut s;
        try {
            s = Statut.valueOf(statut);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Décision inconnue");
        }
        byte[] octets = capture == null ? null : capture.getBytes();
        return service.decider(token, pointId, s, commentaire, octets);
    }

    @GetMapping("/points/{pointId}/capture")
    public ResponseEntity<byte[]> capture(@PathVariable String token, @PathVariable Long pointId) {
        Dtos.Capture c = service.captureClient(token, pointId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(c.type()))
                .header("X-Content-Type-Options", "nosniff").body(c.octets());
    }

    @GetMapping("/pv")
    public ResponseEntity<byte[]> pv(@PathVariable String token) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"proces-verbal-recette.pdf\"")
                .body(service.pvClient(token));
    }
}
