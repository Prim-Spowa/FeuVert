package fr.primspowa.feuvert.web;

import fr.primspowa.feuvert.service.Dtos;
import fr.primspowa.feuvert.service.RecetteService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/** Routes du prestataire. Protégées par l'en-tête X-Admin-Token quand ADMIN_TOKEN est défini. */
@RestController
@RequestMapping("/api/projets")
public class ProjetController {
    public record CreerProjet(@NotBlank @Size(max = 160) String nom, @NotBlank @Size(max = 160) String clientNom,
                              @Size(max = 2000) String description, List<@Size(max = 200) String> points) {
    }

    public record AjouterPoint(@NotBlank @Size(max = 200) String titre, @Size(max = 2000) String description) {
    }

    private final RecetteService service;

    public ProjetController(RecetteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Dtos.ProjetResume> lister() {
        return service.lister();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.ProjetDto creer(@Valid @RequestBody CreerProjet r) {
        return service.creerProjet(r.nom(), r.clientNom(), r.description(), r.points());
    }

    @GetMapping("/{id}")
    public Dtos.ProjetDto get(@PathVariable Long id) {
        return service.projet(id);
    }

    @PostMapping("/{id}/points")
    @ResponseStatus(HttpStatus.CREATED)
    public Dtos.ProjetDto ajouterPoint(@PathVariable Long id, @Valid @RequestBody AjouterPoint r) {
        return service.ajouterPoint(id, r.titre(), r.description());
    }

    @PostMapping("/{id}/points/{pointId}/remettre")
    public Dtos.ProjetDto remettre(@PathVariable Long id, @PathVariable Long pointId) {
        return service.remettreAValider(id, pointId);
    }

    @GetMapping("/{id}/points/{pointId}/capture")
    public ResponseEntity<byte[]> capture(@PathVariable Long id, @PathVariable Long pointId) {
        Dtos.Capture c = service.capturePrestataire(id, pointId);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(c.type()))
                .header("X-Content-Type-Options", "nosniff").body(c.octets());
    }

    @GetMapping("/{id}/pv")
    public ResponseEntity<byte[]> pv(@PathVariable Long id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"proces-verbal-recette.pdf\"")
                .body(service.pvPrestataire(id));
    }
}
