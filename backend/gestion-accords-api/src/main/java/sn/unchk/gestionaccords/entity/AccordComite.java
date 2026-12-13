
package sn.unchk.gestionaccords.entity;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import java.io.Serializable;
import java.time.LocalDate;

@Entity
@Table(name = "accord_comite")
@IdClass(AccordComite.AccordComiteId.class)
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class AccordComite {

    @Id
    @Column(name = "id_accord")
    private Long idAccord;

    @Id
    @Column(name = "id_comite")
    private Long idComite;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_accord", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private Accord accord;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_comite", insertable = false, updatable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ComiteSuivi comite;

    @Column(name = "date_association", nullable = false)
    private LocalDate dateAssociation;

    @Column(name = "observations", columnDefinition = "TEXT")
    private String observations;

    public AccordComite() {
    }

    @PrePersist
    protected void onCreate() {
        if (dateAssociation == null) {
            dateAssociation = LocalDate.now();
        }
    }

    public static class AccordComiteId implements Serializable {
        private Long idAccord;
        private Long idComite;

        public AccordComiteId() {
        }

        public AccordComiteId(Long idAccord, Long idComite) {
            this.idAccord = idAccord;
            this.idComite = idComite;
        }

        @Override
        public boolean equals(Object obj) {
            if (this == obj) return true;
            if (!(obj instanceof AccordComiteId)) return false;
            AccordComiteId other = (AccordComiteId) obj;
            return java.util.Objects.equals(idAccord, other.idAccord)
                && java.util.Objects.equals(idComite, other.idComite);
        }

        @Override
        public int hashCode() {
            return java.util.Objects.hash(idAccord, idComite);
        }
    }

    public Long getIdAccord() { return idAccord; }
    public void setIdAccord(Long idAccord) { this.idAccord = idAccord; }

    public Long getIdComite() { return idComite; }
    public void setIdComite(Long idComite) { this.idComite = idComite; }

    public Accord getAccord() { return accord; }
    public void setAccord(Accord accord) { this.accord = accord; }

    public ComiteSuivi getComite() { return comite; }
    public void setComite(ComiteSuivi comite) { this.comite = comite; }

    public LocalDate getDateAssociation() { return dateAssociation; }
    public void setDateAssociation(LocalDate dateAssociation) { this.dateAssociation = dateAssociation; }

    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
}
