
package sn.unchk.gestionaccords.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "comite_suivi")
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class ComiteSuivi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_comite")
    private Long idComite;

    @Column(name = "nom", nullable = false, length = 150)
    private String nom;

    @Column(name = "responsable", length = 150)
    private String responsable;

    @Column(name = "email_contact", length = 150)
    private String emailContact;

    @Column(name = "telephone_contact", length = 30)
    private String telephoneContact;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    public ComiteSuivi() {
    }

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

    public Long getIdComite() { return idComite; }
    public void setIdComite(Long idComite) { this.idComite = idComite; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getResponsable() { return responsable; }
    public void setResponsable(String responsable) { this.responsable = responsable; }

    public String getEmailContact() { return emailContact; }
    public void setEmailContact(String emailContact) { this.emailContact = emailContact; }

    public String getTelephoneContact() { return telephoneContact; }
    public void setTelephoneContact(String telephoneContact) { this.telephoneContact = telephoneContact; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
