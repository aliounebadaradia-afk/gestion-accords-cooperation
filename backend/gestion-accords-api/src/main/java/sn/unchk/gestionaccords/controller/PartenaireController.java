
package sn.unchk.gestionaccords.controller;

import org.springframework.web.bind.annotation.*;
import sn.unchk.gestionaccords.entity.Partenaire;
import sn.unchk.gestionaccords.service.PartenaireService;
import java.util.List;

@RestController
@RequestMapping("/api/partenaires")
@CrossOrigin(origins = "http://localhost:4200")
public class PartenaireController {
    private final PartenaireService service;

    public PartenaireController(PartenaireService service) {
        this.service = service;
    }

    @GetMapping
    public List<Partenaire> obtenirTous() {
        return service.obtenirTous();
    }

    @GetMapping("/{id}")
    public Partenaire obtenir(@PathVariable Long id) {
        return service.obtenirParId(id);
    }

    @PostMapping
    public Partenaire creer(@RequestBody Partenaire partenaire) {
        return service.creer(partenaire);
    }

    @PutMapping("/{id}")
    public Partenaire modifier(@PathVariable Long id,
                               @RequestBody Partenaire partenaire) {
        return service.modifier(id, partenaire);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
