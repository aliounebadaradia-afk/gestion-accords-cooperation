
package sn.unchk.gestionaccords.controller;

import org.springframework.web.bind.annotation.*;
import sn.unchk.gestionaccords.entity.Utilisateur;
import sn.unchk.gestionaccords.service.UtilisateurService;
import java.util.List;

@RestController
@RequestMapping("/api/utilisateurs")
@CrossOrigin(origins = "http://localhost:4200")
public class UtilisateurController {
    private final UtilisateurService service;

    public UtilisateurController(UtilisateurService service) {
        this.service = service;
    }

    public record CreationUtilisateur(
            String nomComplet,
            String email,
            String motDePasse,
            String role
    ) {}

    @GetMapping
    public List<Utilisateur> obtenirTous() {
        return service.obtenirTous();
    }

    @GetMapping("/{id}")
    public Utilisateur obtenir(@PathVariable Long id) {
        return service.obtenirParId(id);
    }

    @PostMapping
    public Utilisateur creer(@RequestBody CreationUtilisateur donnees) {
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setNomComplet(donnees.nomComplet());
        utilisateur.setEmail(donnees.email());
        utilisateur.setRole(donnees.role());
        utilisateur.setActif(true);

        return service.creer(utilisateur, donnees.motDePasse());
    }

    @PutMapping("/{id}")
    public Utilisateur modifier(@PathVariable Long id,
                                @RequestBody Utilisateur utilisateur) {
        return service.modifier(id, utilisateur);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
