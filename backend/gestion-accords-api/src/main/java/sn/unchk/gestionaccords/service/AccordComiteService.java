
package sn.unchk.gestionaccords.service;

import org.springframework.stereotype.Service;
import sn.unchk.gestionaccords.entity.Accord;
import sn.unchk.gestionaccords.entity.AccordComite;
import sn.unchk.gestionaccords.entity.ComiteSuivi;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.exception.ConflictException;
import sn.unchk.gestionaccords.exception.ResourceNotFoundException;
import sn.unchk.gestionaccords.repository.AccordComiteRepository;
import sn.unchk.gestionaccords.repository.AccordRepository;
import sn.unchk.gestionaccords.repository.ComiteSuiviRepository;

import java.time.LocalDate;
import java.util.List;

@Service
public class AccordComiteService {
    private final AccordComiteRepository repository;
    private final AccordRepository accordRepository;
    private final ComiteSuiviRepository comiteRepository;

    public AccordComiteService(
            AccordComiteRepository repository,
            AccordRepository accordRepository,
            ComiteSuiviRepository comiteRepository
    ) {
        this.repository = repository;
        this.accordRepository = accordRepository;
        this.comiteRepository = comiteRepository;
    }

    public List<AccordComite> obtenirTous() {
        return repository.findAll();
    }

    public List<AccordComite> obtenirParAccord(Long accordId) {
        return repository.findByIdAccord(accordId);
    }

    public List<AccordComite> obtenirParComite(Long comiteId) {
        return repository.findByIdComite(comiteId);
    }

    public AccordComite associer(AccordComite association) {
        if (association == null) {
            throw new BadRequestException("Les informations d'association sont obligatoires.");
        }

        Long idAccord = association.getIdAccord();
        if (idAccord == null && association.getAccord() != null) {
            idAccord = association.getAccord().getIdAccord();
        }
        Long idComite = association.getIdComite();
        if (idComite == null && association.getComite() != null) {
            idComite = association.getComite().getIdComite();
        }

        if (idAccord == null || idComite == null) {
            throw new BadRequestException("Veuillez sélectionner un accord et un comité de suivi.");
        }

        Accord accord = accordRepository.findById(idAccord)
                .orElseThrow(() -> new ResourceNotFoundException("Accord introuvable."));
        ComiteSuivi comite = comiteRepository.findById(idComite)
                .orElseThrow(() -> new ResourceNotFoundException("Comité de suivi introuvable."));

        AccordComite.AccordComiteId id = new AccordComite.AccordComiteId(idAccord, idComite);
        if (repository.existsById(id)) {
            throw new ConflictException("Ce comité de suivi est déjà associé à cet accord.");
        }

        AccordComite nouvelle = new AccordComite();
        nouvelle.setIdAccord(idAccord);
        nouvelle.setIdComite(idComite);
        nouvelle.setDateAssociation(
                association.getDateAssociation() != null ? association.getDateAssociation() : LocalDate.now()
        );
        nouvelle.setObservations(association.getObservations());
        repository.save(nouvelle);

        AccordComite saved = repository.findById(id).orElse(nouvelle);
        saved.setAccord(accord);
        saved.setComite(comite);
        return saved;
    }

    public void supprimer(Long accordId, Long comiteId) {
        AccordComite.AccordComiteId id = new AccordComite.AccordComiteId(accordId, comiteId);
        if (!repository.existsById(id)) {
            throw new ResourceNotFoundException("Association accord / comité introuvable.");
        }
        repository.deleteById(id);
    }
}
