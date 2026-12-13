package sn.unchk.gestionaccords.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentMatchers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import sn.unchk.gestionaccords.entity.Accord;
import sn.unchk.gestionaccords.entity.Partenaire;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.exception.ConflictException;
import sn.unchk.gestionaccords.repository.AccordRepository;
import sn.unchk.gestionaccords.repository.DocumentAccordRepository;
import sn.unchk.gestionaccords.repository.PartenaireRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccordServiceTest {

    @Mock
    private AccordRepository accordRepository;

    @Mock
    private PartenaireRepository partenaireRepository;

    @Mock
    private DocumentAccordRepository documentRepository;

    @Mock
    private DocumentAccordService documentService;

    @InjectMocks
    private AccordService accordService;

    @Test
    void rechercherMulticritereFiltreSansSensibiliteAuxAccentsNiCasse() {
        Partenaire p1 = new Partenaire();
        p1.setIdPartenaire(1L);
        p1.setNom("Université Cheikh Anta Diop");
        p1.setPays("Sénégal");

        Partenaire p2 = new Partenaire();
        p2.setIdPartenaire(2L);
        p2.setNom("Sorbonne Université");
        p2.setPays("France");

        Accord a1 = new Accord();
        a1.setIdAccord(10L);
        a1.setReference("UNCHK-2026-01");
        a1.setTitre("Coopération Numérique");
        a1.setStatut("ACTIF");
        a1.setTypeAccord("COOPERATION");
        a1.setPublie(true);
        a1.setPartenaire(p1);

        Accord a2 = new Accord();
        a2.setIdAccord(11L);
        a2.setReference("UNCHK-2026-02");
        a2.setTitre("Mobilité Recherche");
        a2.setStatut("ACTIF");
        a2.setTypeAccord("RECHERCHE");
        a2.setPublie(true);
        a2.setPartenaire(p2);

        when(accordRepository.findAll(ArgumentMatchers.<Specification<Accord>>any(), any(Sort.class)))
                .thenReturn(List.of(a1, a2));

        List<Accord> resultats = accordService.rechercherMulticritere(
                "unchk", "cooperation", "cheikh", null, "senegal",
                "ACTIF", "COOPERATION", null, null, null, true
        );

        assertEquals(1, resultats.size());
        assertEquals("UNCHK-2026-01", resultats.get(0).getReference());
    }

    @Test
    void creerRefuseDateFinAnterieureADateDebut() {
        Partenaire partenaire = new Partenaire();
        partenaire.setIdPartenaire(1L);

        Accord accord = new Accord();
        accord.setReference("REF-2026-99");
        accord.setTitre("Accord test");
        accord.setObjet("Objet test");
        accord.setDateSignature(LocalDate.of(2026, 3, 1));
        accord.setDateDebut(LocalDate.of(2026, 4, 1));
        accord.setDateFin(LocalDate.of(2026, 3, 15));
        accord.setPartenaire(partenaire);

        when(accordRepository.existsByReferenceIgnoreCase("REF-2026-99")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> accordService.creer(accord));
        verify(accordRepository, never()).save(any());
    }

    @Test
    void creerRefuseReferenceEnDoublon() {
        Accord accord = new Accord();
        accord.setReference("UNCHK-DUP");

        when(accordRepository.existsByReferenceIgnoreCase("UNCHK-DUP")).thenReturn(true);

        assertThrows(ConflictException.class, () -> accordService.creer(accord));
        verify(accordRepository, never()).save(any());
    }

    @Test
    void obtenirAccordPublicRefuseAccordPrive() {
        Accord prive = new Accord();
        prive.setIdAccord(5L);
        prive.setPublie(false);

        when(accordRepository.findById(5L)).thenReturn(Optional.of(prive));

        assertThrows(RuntimeException.class, () -> accordService.obtenirAccordPublicParId(5L));
    }
}
