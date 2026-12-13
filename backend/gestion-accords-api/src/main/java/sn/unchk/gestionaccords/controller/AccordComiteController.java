
package sn.unchk.gestionaccords.controller;

import org.springframework.web.bind.annotation.*;
import sn.unchk.gestionaccords.entity.AccordComite;
import sn.unchk.gestionaccords.service.AccordComiteService;
import java.util.List;

@RestController
@RequestMapping("/api/accord-comites")
@CrossOrigin(origins = "http://localhost:4200")
public class AccordComiteController {
    private final AccordComiteService service;

    public AccordComiteController(AccordComiteService service) {
        this.service = service;
    }

    @GetMapping
    public List<AccordComite> obtenirTous() {
        return service.obtenirTous();
    }

    @GetMapping("/accord/{id}")
    public List<AccordComite> obtenirParAccord(@PathVariable Long id) {
        return service.obtenirParAccord(id);
    }

    @GetMapping("/comite/{id}")
    public List<AccordComite> obtenirParComite(@PathVariable Long id) {
        return service.obtenirParComite(id);
    }

    @PostMapping
    public AccordComite associer(@RequestBody AccordComite association) {
        return service.associer(association);
    }

    @DeleteMapping("/{accordId}/{comiteId}")
    public void supprimer(@PathVariable Long accordId,
                          @PathVariable Long comiteId) {
        service.supprimer(accordId, comiteId);
    }
}
