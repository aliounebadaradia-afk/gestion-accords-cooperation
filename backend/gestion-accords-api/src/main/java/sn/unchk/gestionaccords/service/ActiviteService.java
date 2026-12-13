
package sn.unchk.gestionaccords.service;

import org.springframework.stereotype.Service;
import sn.unchk.gestionaccords.entity.Accord;
import sn.unchk.gestionaccords.entity.Activite;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.exception.ResourceNotFoundException;
import sn.unchk.gestionaccords.repository.AccordRepository;
import sn.unchk.gestionaccords.repository.ActiviteRepository;

import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ActiviteService {

    private static final Set<String> STATUTS_VALIDES = Set.of(
            "PROGRAMMEE", "EN_COURS", "REALISEE", "ANNULEE"
    );

    private final ActiviteRepository repository;
    private final AccordRepository accordRepository;

    public ActiviteService(ActiviteRepository repository, AccordRepository accordRepository) {
        this.repository = repository;
        this.accordRepository = accordRepository;
    }

    public List<Activite> obtenirToutes() {
        return repository.findAll();
    }

    public List<Activite> obtenirParAccord(Long accordId) {
        if (!accordRepository.existsById(accordId)) {
            throw new ResourceNotFoundException("Accord introuvable");
        }
        return repository.findByAccordIdAccordOrderByDatePrevueAscIdActiviteAsc(accordId);
    }

    public Activite obtenirParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Activité introuvable"));
    }

    public Activite creer(Activite activite) {
        validerEtPreparer(activite, null);
        return repository.save(activite);
    }

    public Activite modifier(Long id, Activite donnees) {
        Activite existante = obtenirParId(id);
        validerEtPreparer(donnees, existante);

        existante.setIntitule(donnees.getIntitule());
        existante.setDescription(donnees.getDescription());
        existante.setDatePrevue(donnees.getDatePrevue());
        existante.setDateRealisation(donnees.getDateRealisation());
        existante.setStatut(donnees.getStatut());
        existante.setResponsable(donnees.getResponsable());
        existante.setObservations(donnees.getObservations());
        existante.setAccord(donnees.getAccord());
        return repository.save(existante);
    }

    public void supprimer(Long id) {
        repository.delete(obtenirParId(id));
    }

    private void validerEtPreparer(Activite activite, Activite existante) {
        if (activite == null) {
            throw new BadRequestException("Les informations de l'activité sont obligatoires.");
        }
        if (activite.getIntitule() == null || activite.getIntitule().isBlank()) {
            throw new BadRequestException("L'intitulé de l'activité est obligatoire.");
        }
        activite.setIntitule(activite.getIntitule().trim());

        if (activite.getStatut() == null || activite.getStatut().isBlank()) {
            activite.setStatut("PROGRAMMEE");
        } else {
            String statut = activite.getStatut().trim().toUpperCase(Locale.ROOT);
            if (!STATUTS_VALIDES.contains(statut)) {
                throw new BadRequestException("Statut d'activité invalide : " + activite.getStatut());
            }
            activite.setStatut(statut);
        }

        if (activite.getAccord() != null && activite.getAccord().getIdAccord() != null) {
            Accord accord = accordRepository.findById(activite.getAccord().getIdAccord())
                    .orElseThrow(() -> new ResourceNotFoundException("Accord associé introuvable."));
            activite.setAccord(accord);
        } else if (existante != null && existante.getAccord() != null) {
            activite.setAccord(existante.getAccord());
        } else {
            throw new BadRequestException("L'accord associé est obligatoire.");
        }
    }
}
