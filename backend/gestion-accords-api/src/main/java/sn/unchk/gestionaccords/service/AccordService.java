
package sn.unchk.gestionaccords.service;

import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import sn.unchk.gestionaccords.entity.Accord;
import sn.unchk.gestionaccords.entity.DocumentAccord;
import sn.unchk.gestionaccords.entity.Partenaire;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.exception.ConflictException;
import sn.unchk.gestionaccords.exception.ResourceNotFoundException;
import sn.unchk.gestionaccords.repository.AccordRepository;
import sn.unchk.gestionaccords.repository.DocumentAccordRepository;
import sn.unchk.gestionaccords.repository.PartenaireRepository;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class AccordService {

    private static final Set<String> STATUTS_VALIDES = Set.of(
            "EN_PREPARATION", "ACTIF", "EXPIRE", "SUSPENDU", "RESILIE"
    );

    private final AccordRepository repository;
    private final PartenaireRepository partenaireRepository;
    private final DocumentAccordRepository documentRepository;
    private final DocumentAccordService documentService;

    public AccordService(
            AccordRepository repository,
            PartenaireRepository partenaireRepository,
            DocumentAccordRepository documentRepository,
            DocumentAccordService documentService
    ) {
        this.repository = repository;
        this.partenaireRepository = partenaireRepository;
        this.documentRepository = documentRepository;
        this.documentService = documentService;
    }

    public List<Accord> obtenirTous() {
        return repository.findAll(Sort.by(Sort.Direction.DESC, "dateSignature", "idAccord"));
    }

    public Accord obtenirParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Accord introuvable"));
    }

    public Accord creer(Accord accord) {
        validerEtPreparer(accord, null);
        return repository.save(accord);
    }

    public Accord modifier(Long id, Accord donnees) {
        Accord a = obtenirParId(id);
        validerEtPreparer(donnees, id);

        a.setReference(donnees.getReference());
        a.setTitre(donnees.getTitre());
        a.setObjet(donnees.getObjet());
        a.setTypeAccord(donnees.getTypeAccord());
        a.setDateSignature(donnees.getDateSignature());
        a.setDateDebut(donnees.getDateDebut());
        a.setDateFin(donnees.getDateFin());
        a.setStatut(donnees.getStatut());
        a.setPublie(donnees.getPublie());
        a.setObservations(donnees.getObservations());
        a.setPartenaire(donnees.getPartenaire());
        return repository.save(a);
    }

    public void supprimer(Long id) {
        Accord accord = obtenirParId(id);
        List<DocumentAccord> docs = documentRepository.findByAccordIdAccord(id);
        for (DocumentAccord doc : docs) {
            documentService.supprimerFichierDisque(doc.getCheminStockage());
        }
        repository.delete(accord);
    }

    public List<Accord> rechercher(String statut, Long partenaireId, Boolean publie) {
        return rechercherMulticritere(
                null, null, null, partenaireId, null,
                statut, null, null, null, null, publie
        );
    }

    public List<Accord> rechercherMulticritere(
            String reference,
            String titre,
            String partenaire,
            Long partenaireId,
            String pays,
            String statut,
            String typeAccord,
            LocalDate dateSignature,
            LocalDate dateSignatureDebut,
            LocalDate dateSignatureFin,
            Boolean publie
    ) {
        Specification<Accord> spec = (root, query, cb) -> {
            if (query.getResultType() != Long.class && query.getResultType() != long.class) {
                root.fetch("partenaire", JoinType.LEFT);
                query.distinct(true);
            }

            List<Predicate> predicates = new ArrayList<>();

            if (statut != null && !statut.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("statut")), statut.trim().toUpperCase(Locale.ROOT)));
            }
            if (typeAccord != null && !typeAccord.isBlank()) {
                predicates.add(cb.equal(cb.upper(root.get("typeAccord")), typeAccord.trim().toUpperCase(Locale.ROOT)));
            }
            if (partenaireId != null) {
                predicates.add(cb.equal(root.get("partenaire").get("idPartenaire"), partenaireId));
            }
            if (publie != null) {
                predicates.add(cb.equal(root.get("publie"), publie));
            }
            if (dateSignature != null) {
                predicates.add(cb.equal(root.get("dateSignature"), dateSignature));
            }
            if (dateSignatureDebut != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("dateSignature"), dateSignatureDebut));
            }
            if (dateSignatureFin != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("dateSignature"), dateSignatureFin));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        String refNorm = normaliser(reference);
        String titreNorm = normaliser(titre);
        String partenaireNorm = normaliser(partenaire);
        String paysNorm = normaliser(pays);

        return repository.findAll(spec, Sort.by(Sort.Direction.DESC, "dateSignature", "idAccord"))
                .stream()
                .filter(a -> refNorm.isEmpty() || normaliser(a.getReference()).contains(refNorm))
                .filter(a -> titreNorm.isEmpty() || normaliser(a.getTitre()).contains(titreNorm))
                .filter(a -> partenaireNorm.isEmpty()
                        || (a.getPartenaire() != null && normaliser(a.getPartenaire().getNom()).contains(partenaireNorm)))
                .filter(a -> paysNorm.isEmpty()
                        || (a.getPartenaire() != null && normaliser(a.getPartenaire().getPays()).contains(paysNorm)))
                .toList();
    }

    public List<Accord> obtenirAccordsPublies() {
        return repository.findByPublieTrue();
    }

    public Accord obtenirAccordPublicParId(Long id) {
        Accord accord = obtenirParId(id);
        if (!Boolean.TRUE.equals(accord.getPublie())) {
            throw new ResourceNotFoundException("Accord public introuvable");
        }
        return accord;
    }

    private void validerEtPreparer(Accord accord, Long idExistant) {
        if (accord == null) {
            throw new BadRequestException("Les informations de l'accord sont obligatoires.");
        }
        if (accord.getReference() == null || accord.getReference().isBlank()) {
            throw new BadRequestException("La référence de l'accord est obligatoire.");
        }
        accord.setReference(accord.getReference().trim());

        boolean referenceExiste = idExistant == null
                ? repository.existsByReferenceIgnoreCase(accord.getReference())
                : repository.existsByReferenceIgnoreCaseAndIdAccordNot(accord.getReference(), idExistant);
        if (referenceExiste) {
            throw new ConflictException("Un accord avec la référence « " + accord.getReference() + " » existe déjà.");
        }

        if (accord.getTitre() == null || accord.getTitre().isBlank()) {
            throw new BadRequestException("Le titre de l'accord est obligatoire.");
        }
        accord.setTitre(accord.getTitre().trim());

        if (accord.getObjet() == null || accord.getObjet().isBlank()) {
            throw new BadRequestException("L'objet de l'accord est obligatoire.");
        }
        accord.setObjet(accord.getObjet().trim());

        if (accord.getDateSignature() == null) {
            throw new BadRequestException("La date de signature est obligatoire.");
        }

        if (accord.getDateDebut() != null && accord.getDateFin() != null
                && accord.getDateFin().isBefore(accord.getDateDebut())) {
            throw new BadRequestException("La date de fin ne peut pas être antérieure à la date de début.");
        }

        if (accord.getTypeAccord() == null || accord.getTypeAccord().isBlank()) {
            accord.setTypeAccord("COOPERATION");
        } else {
            accord.setTypeAccord(accord.getTypeAccord().trim());
        }

        if (accord.getStatut() == null || accord.getStatut().isBlank()) {
            accord.setStatut("ACTIF");
        } else {
            String statutNormalise = accord.getStatut().trim().toUpperCase(Locale.ROOT);
            if (!STATUTS_VALIDES.contains(statutNormalise)) {
                throw new BadRequestException("Statut d'accord invalide : " + accord.getStatut());
            }
            accord.setStatut(statutNormalise);
        }

        if (accord.getPublie() == null) {
            accord.setPublie(false);
        }

        if (accord.getPartenaire() == null || accord.getPartenaire().getIdPartenaire() == null) {
            throw new BadRequestException("Veuillez sélectionner un partenaire valide.");
        }

        Partenaire partenaire = partenaireRepository.findById(accord.getPartenaire().getIdPartenaire())
                .orElseThrow(() -> new BadRequestException("Le partenaire sélectionné est introuvable."));
        accord.setPartenaire(partenaire);
    }

    private String normaliser(String valeur) {
        if (valeur == null) {
            return "";
        }
        return Normalizer.normalize(valeur.trim(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase(Locale.ROOT);
    }
}
