
package sn.unchk.gestionaccords.service;

import org.springframework.stereotype.Service;
import sn.unchk.gestionaccords.entity.Partenaire;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.exception.ResourceNotFoundException;
import sn.unchk.gestionaccords.repository.PartenaireRepository;
import java.util.List;

@Service
public class PartenaireService {
    private final PartenaireRepository repository;

    public PartenaireService(PartenaireRepository repository) {
        this.repository = repository;
    }

    public List<Partenaire> obtenirTous() {
        return repository.findAll();
    }

    public Partenaire obtenirParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Partenaire introuvable"));
    }

    public Partenaire creer(Partenaire partenaire) {
        valider(partenaire);
        return repository.save(partenaire);
    }

    public Partenaire modifier(Long id, Partenaire donnees) {
        valider(donnees);
        Partenaire p = obtenirParId(id);
        p.setNom(donnees.getNom().trim());
        p.setTypePartenaire(donnees.getTypePartenaire().trim());
        p.setPays(donnees.getPays().trim());
        p.setVille(donnees.getVille());
        p.setAdresse(donnees.getAdresse());
        p.setEmail(donnees.getEmail());
        p.setTelephone(donnees.getTelephone());
        p.setSiteWeb(donnees.getSiteWeb());
        p.setDescription(donnees.getDescription());
        return repository.save(p);
    }

    public void supprimer(Long id) {
        repository.delete(obtenirParId(id));
    }

    private void valider(Partenaire p) {
        if (p == null) {
            throw new BadRequestException("Les informations du partenaire sont obligatoires.");
        }
        if (p.getNom() == null || p.getNom().isBlank()) {
            throw new BadRequestException("Le nom du partenaire est obligatoire.");
        }
        if (p.getTypePartenaire() == null || p.getTypePartenaire().isBlank()) {
            throw new BadRequestException("Le type de partenaire est obligatoire.");
        }
        if (p.getPays() == null || p.getPays().isBlank()) {
            throw new BadRequestException("Le pays du partenaire est obligatoire.");
        }
    }
}
