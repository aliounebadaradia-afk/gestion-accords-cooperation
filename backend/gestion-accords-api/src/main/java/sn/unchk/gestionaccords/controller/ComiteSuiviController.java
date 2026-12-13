
package sn.unchk.gestionaccords.controller;

import org.springframework.web.bind.annotation.*;
import sn.unchk.gestionaccords.entity.ComiteSuivi;
import sn.unchk.gestionaccords.service.ComiteSuiviService;
import java.util.List;

@RestController
@RequestMapping("/api/comites")
@CrossOrigin(origins = "http://localhost:4200")
public class ComiteSuiviController {
    private final ComiteSuiviService service;

    public ComiteSuiviController(ComiteSuiviService service) {
        this.service = service;
    }

    @GetMapping
    public List<ComiteSuivi> obtenirTous() {
        return service.obtenirTous();
    }

    @GetMapping("/{id}")
    public ComiteSuivi obtenir(@PathVariable Long id) {
        return service.obtenirParId(id);
    }

    @PostMapping
    public ComiteSuivi creer(@RequestBody ComiteSuivi comite) {
        return service.creer(comite);
    }

    @PutMapping("/{id}")
    public ComiteSuivi modifier(@PathVariable Long id,
                                @RequestBody ComiteSuivi comite) {
        return service.modifier(id, comite);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
