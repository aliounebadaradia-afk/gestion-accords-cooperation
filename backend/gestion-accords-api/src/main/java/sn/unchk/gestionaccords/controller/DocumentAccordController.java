
package sn.unchk.gestionaccords.controller;

import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import sn.unchk.gestionaccords.entity.DocumentAccord;
import sn.unchk.gestionaccords.service.DocumentAccordService;

import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "http://localhost:4200")
public class DocumentAccordController {
    private final DocumentAccordService service;

    public DocumentAccordController(DocumentAccordService service) {
        this.service = service;
    }

    @GetMapping
    public List<DocumentAccord> obtenirTous() {
        return service.obtenirTous();
    }

    @GetMapping("/accord/{accordId}")
    public List<DocumentAccord> obtenirParAccord(
            @PathVariable Long accordId) {
        return service.obtenirParAccord(accordId);
    }

    @PostMapping(value = "/accord/{accordId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public DocumentAccord televerser(
            @PathVariable Long accordId,
            @RequestParam("fichier") MultipartFile fichier) {
        return service.televerser(accordId, fichier);
    }

    @GetMapping("/{id}/telecharger")
    public ResponseEntity<Resource> telecharger(
            @PathVariable Long id,
            @RequestParam(defaultValue = "false") boolean inline) {
        DocumentAccord doc = service.obtenirParId(id);
        Resource resource = service.chargerFichier(id);

        ContentDisposition disposition = (inline
                ? ContentDisposition.inline()
                : ContentDisposition.attachment())
                .filename(doc.getNomFichier(), StandardCharsets.UTF_8)
                .build();

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION, disposition.toString())
                .body(resource);
    }

    @PostMapping
    public DocumentAccord creer(@RequestBody DocumentAccord document) {
        return service.creer(document);
    }

    @DeleteMapping("/{id}")
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
