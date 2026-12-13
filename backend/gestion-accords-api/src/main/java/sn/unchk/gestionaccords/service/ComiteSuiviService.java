
package sn.unchk.gestionaccords.service;

import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import sn.unchk.gestionaccords.entity.ComiteSuivi;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.exception.ResourceNotFoundException;
import sn.unchk.gestionaccords.repository.ComiteSuiviRepository;

import java.util.List;

@Service
public class ComiteSuiviService {
    private final ComiteSuiviRepository repository;

    public ComiteSuiviService(ComiteSuiviRepository repository) {
        this.repository = repository;
    }

    public List<ComiteSuivi> obtenirTous() {
        return repository.findAll(Sort.by(Sort.Direction.ASC, "nom"));
    }

    public ComiteSuivi obtenirParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Comité de suivi introuvable"));
    }

    public ComiteSuivi creer(ComiteSuivi comite) {
        valider(comite);
        return repository.save(comite);
    }

    public ComiteSuivi modifier(Long id, ComiteSuivi donnees) {
        valider(donnees);
        ComiteSuivi c = obtenirParId(id);
        c.setNom(donnees.getNom());
        c.setResponsable(donnees.getResponsable());
        c.setEmailContact(donnees.getEmailContact());
        c.setTelephoneContact(donnees.getTelephoneContact());
        c.setDescription(donnees.getDescription());
        return repository.save(c);
    }

    public void supprimer(Long id) {
        repository.delete(obtenirParId(id));
    }

    private void valider(ComiteSuivi comite) {
        if (comite == null || comite.getNom() == null || comite.getNom().isBlank()) {
            throw new BadRequestException("Le nom du comité de suivi est obligatoire.");
        }
        comite.setNom(comite.getNom().trim());
    }
}
