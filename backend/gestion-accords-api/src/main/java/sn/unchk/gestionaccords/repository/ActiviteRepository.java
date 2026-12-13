package sn.unchk.gestionaccords.repository;

import sn.unchk.gestionaccords.entity.Activite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ActiviteRepository extends JpaRepository<Activite, Long> {

    @Override
    @EntityGraph(attributePaths = {"accord", "accord.partenaire"})
    List<Activite> findAll();

    @Override
    @EntityGraph(attributePaths = {"accord", "accord.partenaire"})
    Optional<Activite> findById(Long id);

    @EntityGraph(attributePaths = {"accord"})
    List<Activite> findByAccordIdAccordOrderByDatePrevueAscIdActiviteAsc(Long idAccord);

    @EntityGraph(attributePaths = {"accord"})
    List<Activite> findByAccordIdAccord(Long idAccord);

    @EntityGraph(attributePaths = {"accord"})
    List<Activite> findByStatut(String statut);
}