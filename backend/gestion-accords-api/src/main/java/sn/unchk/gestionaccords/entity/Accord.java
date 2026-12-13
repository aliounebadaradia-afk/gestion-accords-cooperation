
package sn.unchk.gestionaccords.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "accord")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Accord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_accord")
    private Long idAccord;

    @Column(name = "reference", nullable = false, unique = true, length = 100)
    private String reference;

    @Column(name = "titre", nullable = false, length = 255)
    private String titre;

    @Column(name = "objet", columnDefinition = "TEXT")
    private String objet;

    @Column(name = "type_accord", nullable = false, length = 50)
    private String typeAccord;

    @Column(name = "date_signature")
    private LocalDate dateSignature;

    @Column(name = "date_debut")
    private LocalDate dateDebut;

    @Column(name = "date_fin")
    private LocalDate dateFin;

    @Column(name = "statut", nullable = false, length = 30)
    private String statut;

    @Column(name = "publie", nullable = false)
    private Boolean publie = false;

    @Column(name = "observations", columnDefinition = "TEXT")
    private String observations;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_partenaire")
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Partenaire partenaire;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Accord() {
    }

    @PrePersist
    protected void onCreate() {
        LocalDateTime maintenant = LocalDateTime.now();
        createdAt = maintenant;
        updatedAt = maintenant;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getIdAccord() { return idAccord; }
    public void setIdAccord(Long idAccord) { this.idAccord = idAccord; }

    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }

    public String getTitre() { return titre; }
    public void setTitre(String titre) { this.titre = titre; }

    public String getObjet() { return objet; }
    public void setObjet(String objet) { this.objet = objet; }

    public String getTypeAccord() { return typeAccord; }
    public void setTypeAccord(String typeAccord) { this.typeAccord = typeAccord; }

    public LocalDate getDateSignature() { return dateSignature; }
    public void setDateSignature(LocalDate dateSignature) { this.dateSignature = dateSignature; }

    public LocalDate getDateDebut() { return dateDebut; }
    public void setDateDebut(LocalDate dateDebut) { this.dateDebut = dateDebut; }

    public LocalDate getDateFin() { return dateFin; }
    public void setDateFin(LocalDate dateFin) { this.dateFin = dateFin; }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    public Boolean getPublie() { return publie; }
    public void setPublie(Boolean publie) { this.publie = publie; }

    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }

    public Partenaire getPartenaire() { return partenaire; }
    public void setPartenaire(Partenaire partenaire) { this.partenaire = partenaire; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
