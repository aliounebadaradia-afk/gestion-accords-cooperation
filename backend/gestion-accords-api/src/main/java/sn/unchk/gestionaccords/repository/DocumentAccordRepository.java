package sn.unchk.gestionaccords.repository;

import sn.unchk.gestionaccords.entity.DocumentAccord;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DocumentAccordRepository
        extends JpaRepository<DocumentAccord, Long> {

    @Override
    @EntityGraph(attributePaths = {"accord", "accord.partenaire"})
    List<DocumentAccord> findAll();

    @Override
    @EntityGraph(attributePaths = {"accord", "accord.partenaire"})
    Optional<DocumentAccord> findById(Long id);

    @EntityGraph(attributePaths = {"accord"})
    List<DocumentAccord> findByAccordIdAccordOrderByDateAjoutDesc(Long idAccord);

    @EntityGraph(attributePaths = {"accord"})
    List<DocumentAccord> findByAccordIdAccord(Long idAccord);
}