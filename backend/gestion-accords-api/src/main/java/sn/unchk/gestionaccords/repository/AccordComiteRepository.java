package sn.unchk.gestionaccords.repository;

import sn.unchk.gestionaccords.entity.AccordComite;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface AccordComiteRepository
        extends JpaRepository<AccordComite, AccordComite.AccordComiteId> {

    @Override
    @EntityGraph(attributePaths = {"accord", "accord.partenaire", "comite"})
    List<AccordComite> findAll();

    @Override
    @EntityGraph(attributePaths = {"accord", "accord.partenaire", "comite"})
    Optional<AccordComite> findById(AccordComite.AccordComiteId id);

    @EntityGraph(attributePaths = {"accord", "accord.partenaire", "comite"})
    List<AccordComite> findByIdAccord(Long idAccord);

    @EntityGraph(attributePaths = {"accord", "accord.partenaire", "comite"})
    List<AccordComite> findByIdComite(Long idComite);
}