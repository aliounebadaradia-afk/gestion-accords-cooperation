package sn.unchk.gestionaccords.repository;

import sn.unchk.gestionaccords.entity.Accord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface AccordRepository extends JpaRepository<Accord, Long>, JpaSpecificationExecutor<Accord> {

    @Override
    @EntityGraph(attributePaths = {"partenaire"})
    List<Accord> findAll();

    @Override
    @EntityGraph(attributePaths = {"partenaire"})
    Optional<Accord> findById(Long id);

    @EntityGraph(attributePaths = {"partenaire"})
    List<Accord> findByStatut(String statut);

    @EntityGraph(attributePaths = {"partenaire"})
    List<Accord> findByPartenaireIdPartenaire(Long idPartenaire);

    @EntityGraph(attributePaths = {"partenaire"})
    List<Accord> findByPublieTrue();

    boolean existsByReferenceIgnoreCase(String reference);

    boolean existsByReferenceIgnoreCaseAndIdAccordNot(String reference, Long idAccord);
}