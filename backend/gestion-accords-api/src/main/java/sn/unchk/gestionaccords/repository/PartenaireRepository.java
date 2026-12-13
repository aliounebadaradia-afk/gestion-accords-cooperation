package sn.unchk.gestionaccords.repository;

import sn.unchk.gestionaccords.entity.Partenaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PartenaireRepository extends JpaRepository<Partenaire, Long> {
}