
package sn.unchk.gestionaccords.controller;

import org.springframework.web.bind.annotation.*;
import sn.unchk.gestionaccords.entity.Activite;
import sn.unchk.gestionaccords.service.ActiviteService;
import java.util.List;

@RestController
@RequestMapping("/api/activites")
@CrossOrigin(origins = "http://localhost:4200")
public class ActiviteController {
    private final ActiviteService service;

    public ActiviteController(ActiviteService service) {
        this.service = service;
    }

    @GetMapping
    public List<Activite> obtenirToutes() {
        return service.obtenirToutes();
    }

    @GetMapping("/accord/{accordId}")
    public List<Activite> obtenirParAccord(@PathVariable Long accordId) {
        return service.obtenirParAccord(accordId);
    }

    @GetMapping("/{id}")
    public Activite obtenir(@PathVariable Long id) {
        return service.obtenirParId(id);
    }

    @PostMapping
    public Activite creer(@RequestBody Activite activite) {
        return service.creer(activite);
    }

    @PutMapping("/{id}")
    public Activite modifier(@PathVariable Long id,
                             @RequestBody Activite activite) {
        return service.modifier(id, activite);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
