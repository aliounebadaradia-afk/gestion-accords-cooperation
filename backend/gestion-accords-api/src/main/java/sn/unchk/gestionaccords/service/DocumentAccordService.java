
package sn.unchk.gestionaccords.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import sn.unchk.gestionaccords.entity.Accord;
import sn.unchk.gestionaccords.entity.DocumentAccord;
import sn.unchk.gestionaccords.exception.BadRequestException;
import sn.unchk.gestionaccords.exception.ResourceNotFoundException;
import sn.unchk.gestionaccords.repository.AccordRepository;
import sn.unchk.gestionaccords.repository.DocumentAccordRepository;

import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class DocumentAccordService {

    public static final long TAILLE_MAX_OCTETS = 20L * 1024 * 1024; // 20 Mo

    private final DocumentAccordRepository repository;
    private final AccordRepository accordRepository;
    private final Path uploadRoot;

    public DocumentAccordService(
            DocumentAccordRepository repository,
            AccordRepository accordRepository,
            @Value("${app.upload.dir:uploads/documents}") String uploadDir
    ) {
        this.repository = repository;
        this.accordRepository = accordRepository;
        this.uploadRoot = Path.of(uploadDir).toAbsolutePath().normalize();
    }

    public List<DocumentAccord> obtenirTous() {
        return repository.findAll();
    }

    public List<DocumentAccord> obtenirParAccord(Long accordId) {
        if (!accordRepository.existsById(accordId)) {
            throw new ResourceNotFoundException("Accord introuvable");
        }
        return repository.findByAccordIdAccordOrderByDateAjoutDesc(accordId);
    }

    public DocumentAccord obtenirParId(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Document introuvable"));
    }

    public DocumentAccord creer(DocumentAccord document) {
        return repository.save(document);
    }

    public DocumentAccord televerser(Long accordId, MultipartFile fichier) {
        if (fichier == null || fichier.isEmpty()) {
            throw new BadRequestException("Veuillez sélectionner un fichier PDF à joindre.");
        }
        if (fichier.getSize() > TAILLE_MAX_OCTETS) {
            throw new BadRequestException("Le fichier dépasse la taille maximale autorisée (20 Mo).");
        }

        String nomOriginal = Path.of(
                fichier.getOriginalFilename() != null ? fichier.getOriginalFilename() : "document.pdf"
        ).getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");

        if (!nomOriginal.toLowerCase(Locale.ROOT).endsWith(".pdf")) {
            throw new BadRequestException("Seuls les fichiers au format PDF (.pdf) sont autorisés.");
        }

        String contentType = fichier.getContentType();
        if (contentType != null
                && !contentType.equalsIgnoreCase("application/pdf")
                && !contentType.equalsIgnoreCase("application/x-pdf")
                && !contentType.equalsIgnoreCase("application/octet-stream")) {
            throw new BadRequestException("Type de fichier invalide : " + contentType + ". Seul le format PDF est accepté.");
        }

        if (!contientSignaturePdf(fichier)) {
            throw new BadRequestException("Le fichier sélectionné n'est pas un document PDF valide.");
        }

        Accord accord = accordRepository.findById(accordId)
                .orElseThrow(() -> new ResourceNotFoundException("Accord introuvable."));

        try {
            Files.createDirectories(uploadRoot);
            String nomStocke = UUID.randomUUID() + "_" + nomOriginal;
            Path cible = uploadRoot.resolve(nomStocke).normalize();
            if (!cible.startsWith(uploadRoot)) {
                throw new BadRequestException("Chemin de fichier invalide.");
            }

            try (InputStream in = fichier.getInputStream()) {
                Files.copy(in, cible, StandardCopyOption.REPLACE_EXISTING);
            }

            DocumentAccord doc = new DocumentAccord();
            doc.setNomFichier(nomOriginal);
            doc.setCheminStockage(cible.toString());
            doc.setTypeMime("application/pdf");
            doc.setTailleOctets(fichier.getSize());
            doc.setAccord(accord);
            return repository.save(doc);
        } catch (IOException e) {
            throw new RuntimeException("Impossible d'enregistrer le fichier sur le serveur.", e);
        }
    }

    public Resource chargerFichier(Long documentId) {
        DocumentAccord doc = obtenirParId(documentId);
        Path chemin = Path.of(doc.getCheminStockage()).toAbsolutePath().normalize();
        if (!chemin.startsWith(uploadRoot) || !Files.exists(chemin)) {
            throw new ResourceNotFoundException("Le fichier physique est introuvable sur le serveur.");
        }
        try {
            Resource resource = new UrlResource(chemin.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new ResourceNotFoundException("Le fichier ne peut pas être lu.");
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new ResourceNotFoundException("Chemin du fichier invalide.");
        }
    }

    public void supprimer(Long id) {
        DocumentAccord doc = obtenirParId(id);
        supprimerFichierDisque(doc.getCheminStockage());
        repository.delete(doc);
    }

    public void supprimerFichierDisque(String cheminStockage) {
        if (cheminStockage == null || cheminStockage.isBlank()) {
            return;
        }
        try {
            Path chemin = Path.of(cheminStockage).toAbsolutePath().normalize();
            if (chemin.startsWith(uploadRoot)) {
                Files.deleteIfExists(chemin);
            }
        } catch (IOException ignored) {
        }
    }

    private boolean contientSignaturePdf(MultipartFile fichier) {
        byte[] header = new byte[5];
        try (InputStream in = fichier.getInputStream()) {
            int lus = in.read(header);
            if (lus < 5) {
                return false;
            }
            return "%PDF-".equals(new String(header, StandardCharsets.US_ASCII));
        } catch (IOException e) {
            return false;
        }
    }
}
