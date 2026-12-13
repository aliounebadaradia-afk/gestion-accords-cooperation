
package sn.unchk.gestionaccords.controller;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import sn.unchk.gestionaccords.entity.Accord;
import sn.unchk.gestionaccords.service.AccordService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/accords")
@CrossOrigin(origins = "http://localhost:4200")
public class AccordController {
    private final AccordService service;

    public AccordController(AccordService service) {
        this.service = service;
    }

    @GetMapping
    public List<Accord> obtenirTous() {
        return service.obtenirTous();
    }

    @GetMapping("/{id}")
    public Accord obtenir(@PathVariable Long id) {
        return service.obtenirParId(id);
    }

    @GetMapping("/recherche")
    public List<Accord> rechercher(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String partenaire,
            @RequestParam(required = false) Long partenaireId,
            @RequestParam(required = false) String pays,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String typeAccord,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignatureDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignatureFin,
            @RequestParam(required = false) Boolean publie) {
        return service.rechercherMulticritere(
                reference, titre, partenaire, partenaireId, pays,
                statut, typeAccord, dateSignature, dateSignatureDebut, dateSignatureFin, publie
        );
    }

    @GetMapping("/publics")
    public List<Accord> obtenirPublics(
            @RequestParam(required = false) String reference,
            @RequestParam(required = false) String titre,
            @RequestParam(required = false) String partenaire,
            @RequestParam(required = false) Long partenaireId,
            @RequestParam(required = false) String pays,
            @RequestParam(required = false) String statut,
            @RequestParam(required = false) String typeAccord,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignature,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignatureDebut,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate dateSignatureFin) {
        return service.rechercherMulticritere(
                reference, titre, partenaire, partenaireId, pays,
                statut, typeAccord, dateSignature, dateSignatureDebut, dateSignatureFin, Boolean.TRUE
        );
    }

    @GetMapping("/publics/{id}")
    public Accord obtenirPublicParId(@PathVariable Long id) {
        return service.obtenirAccordPublicParId(id);
    }

    @PostMapping
    public Accord creer(@RequestBody Accord accord) {
        return service.creer(accord);
    }

    @PutMapping("/{id}")
    public Accord modifier(@PathVariable Long id,
                           @RequestBody Accord accord) {
        return service.modifier(id, accord);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
