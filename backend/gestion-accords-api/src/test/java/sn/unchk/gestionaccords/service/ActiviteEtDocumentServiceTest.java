package sn.unchk.gestionaccords.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;
import sn.unchk.gestionaccords.entity.Accord;
import sn.unchk.gestionaccords.entity.Activite;
import sn.unchk.gestionaccords.entity.DocumentAccord;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.repository.AccordRepository;
import sn.unchk.gestionaccords.repository.ActiviteRepository;
import sn.unchk.gestionaccords.repository.DocumentAccordRepository;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class ActiviteEtDocumentServiceTest {

    @Test
    void activiteServiceValideStatutsAutorises() {
        ActiviteRepository activiteRepo = mock(ActiviteRepository.class);
        AccordRepository accordRepo = mock(AccordRepository.class);
        ActiviteService service = new ActiviteService(activiteRepo, accordRepo);

        Accord accord = new Accord();
        accord.setIdAccord(1L);

        Activite invalide = new Activite();
        invalide.setIntitule("Atelier");
        invalide.setStatut("STATUT_INCONNU");
        invalide.setAccord(accord);

        assertThrows(BadRequestException.class, () -> service.creer(invalide));

        Activite valide = new Activite();
        valide.setIntitule("Atelier");
        valide.setStatut("EN_COURS");
        valide.setAccord(accord);

        when(accordRepo.findById(1L)).thenReturn(Optional.of(accord));
        when(activiteRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        Activite saved = service.creer(valide);
        assertEquals("EN_COURS", saved.getStatut());
    }

    @Test
    void documentServiceRefuseFichierNonPdfEtEnregistrePdfValide(@TempDir Path tempDir) {
        DocumentAccordRepository docRepo = mock(DocumentAccordRepository.class);
        AccordRepository accordRepo = mock(AccordRepository.class);
        DocumentAccordService service = new DocumentAccordService(docRepo, accordRepo, tempDir.toString());

        MockMultipartFile fauxPdf = new MockMultipartFile(
                "fichier",
                "malware.txt",
                "text/plain",
                "not a pdf".getBytes(StandardCharsets.UTF_8)
        );
        assertThrows(BadRequestException.class, () -> service.televerser(1L, fauxPdf));

        MockMultipartFile pdfTrompeur = new MockMultipartFile(
                "fichier",
                "faux.pdf",
                "application/pdf",
                "pas une signature pdf".getBytes(StandardCharsets.UTF_8)
        );
        assertThrows(BadRequestException.class, () -> service.televerser(1L, pdfTrompeur));

        Accord accord = new Accord();
        accord.setIdAccord(1L);
        when(accordRepo.findById(1L)).thenReturn(Optional.of(accord));
        when(docRepo.save(any())).thenAnswer(inv -> inv.getArgument(0));

        MockMultipartFile vraiPdf = new MockMultipartFile(
                "fichier",
                "convention.pdf",
                "application/pdf",
                "%PDF-1.7\ncontenu".getBytes(StandardCharsets.UTF_8)
        );

        DocumentAccord saved = service.televerser(1L, vraiPdf);
        assertEquals("convention.pdf", saved.getNomFichier());
        assertEquals("application/pdf", saved.getTypeMime());
        assertTrue(Files.exists(Path.of(saved.getCheminStockage())));
    }
}
