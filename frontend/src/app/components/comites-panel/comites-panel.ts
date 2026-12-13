import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Component({
  selector: 'app-comites-panel',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './comites-panel.html'
})
export class ComitesPanel implements OnInit, OnChanges {
  @Input() api = 'http://localhost:8081/api';
  @Input() headers!: HttpHeaders;
  @Input() accords: any[] = [];
  @Input() accordId: number | null = null;
  @Input() connecte = false;

  @Output() notify = new EventEmitter<{ type: 'success' | 'error'; text: string }>();
  @Output() changed = new EventEmitter<void>();

  comites: any[] = [];
  associations: any[] = [];
  chargement = false;
  sauvegarde = false;

  editionComiteId: number | null = null;

  formulaireComite: any = this.comiteVide();
  formulaireAssociation: any = this.associationVide();

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.formulaireAssociation.idAccord = this.accordId ?? '';
    this.chargerDonnees();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['accordId'] && !changes['accordId'].firstChange) {
      this.formulaireAssociation = this.associationVide();
      this.chargerDonnees();
    }
    if (changes['connecte'] && !changes['connecte'].firstChange && this.connecte) {
      this.chargerDonnees();
    }
  }

  comiteVide(): any {
    return {
      nom: '',
      responsable: '',
      emailContact: '',
      telephoneContact: '',
      description: ''
    };
  }

  associationVide(): any {
    return {
      idAccord: this.accordId ?? '',
      idComite: '',
      dateAssociation: new Date().toISOString().slice(0, 10),
      observations: ''
    };
  }

  chargerDonnees(): void {
    if (!this.connecte) {
      this.comites = [];
      this.associations = [];
      return;
    }

    this.chargement = true;
    this.http.get<any[]>(`${this.api}/comites`, { headers: this.headers }).subscribe({
      next: (data) => {
        this.comites = data;
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Erreur lors du chargement des comités de suivi.'
        });
      }
    });

    const assocUrl = this.accordId !== null
      ? `${this.api}/accord-comites/accord/${this.accordId}`
      : `${this.api}/accord-comites`;

    this.http.get<any[]>(assocUrl, { headers: this.headers }).subscribe({
      next: (data) => {
        this.associations = data;
        this.chargement = false;
      },
      error: (err) => {
        this.chargement = false;
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Erreur lors du chargement des associations.'
        });
      }
    });
  }

  associationsPourComite(idComite: number): any[] {
    return this.associations.filter(a => a.idComite === idComite);
  }

  enregistrerComite(): void {
    if (!this.formulaireComite.nom?.trim()) {
      this.notify.emit({ type: 'error', text: 'Le nom du comité est obligatoire.' });
      return;
    }

    const payload = {
      nom: this.formulaireComite.nom.trim(),
      responsable: this.formulaireComite.responsable?.trim() || null,
      emailContact: this.formulaireComite.emailContact?.trim() || null,
      telephoneContact: this.formulaireComite.telephoneContact?.trim() || null,
      description: this.formulaireComite.description?.trim() || null
    };

    this.sauvegarde = true;
    const req = this.editionComiteId !== null
      ? this.http.put<any>(`${this.api}/comites/${this.editionComiteId}`, payload, { headers: this.headers })
      : this.http.post<any>(`${this.api}/comites`, payload, { headers: this.headers });

    req.subscribe({
      next: () => {
        this.sauvegarde = false;
        this.notify.emit({
          type: 'success',
          text: this.editionComiteId !== null ? 'Comité de suivi mis à jour.' : 'Comité de suivi créé.'
        });
        this.annulerEditionComite();
        this.chargerDonnees();
        this.changed.emit();
      },
      error: (err) => {
        this.sauvegarde = false;
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Impossible d’enregistrer le comité.'
        });
      }
    });
  }

  modifierComite(c: any): void {
    this.editionComiteId = c.idComite;
    this.formulaireComite = {
      nom: c.nom || '',
      responsable: c.responsable || '',
      emailContact: c.emailContact || '',
      telephoneContact: c.telephoneContact || '',
      description: c.description || ''
    };
  }

  annulerEditionComite(): void {
    this.editionComiteId = null;
    this.formulaireComite = this.comiteVide();
  }

  supprimerComite(id: number): void {
    if (!confirm('Voulez-vous vraiment supprimer ce comité de suivi et ses associations ?')) {
      return;
    }
    this.http.delete(`${this.api}/comites/${id}`, { headers: this.headers }).subscribe({
      next: () => {
        if (this.editionComiteId === id) {
          this.annulerEditionComite();
        }
        this.notify.emit({ type: 'success', text: 'Comité de suivi supprimé.' });
        this.chargerDonnees();
        this.changed.emit();
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Suppression du comité impossible.'
        });
      }
    });
  }

  associerComite(): void {
    const idAccord = this.accordId ?? Number(this.formulaireAssociation.idAccord);
    const idComite = Number(this.formulaireAssociation.idComite);

    if (!idAccord || !idComite) {
      this.notify.emit({ type: 'error', text: 'Veuillez sélectionner un accord et un comité.' });
      return;
    }

    const payload = {
      idAccord,
      idComite,
      dateAssociation: this.formulaireAssociation.dateAssociation || null,
      observations: this.formulaireAssociation.observations?.trim() || null
    };

    this.http.post<any>(`${this.api}/accord-comites`, payload, { headers: this.headers }).subscribe({
      next: () => {
        this.notify.emit({ type: 'success', text: 'Comité associé à l’accord avec succès.' });
        this.formulaireAssociation = this.associationVide();
        this.chargerDonnees();
        this.changed.emit();
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Impossible d’associer ce comité à l’accord.'
        });
      }
    });
  }

  dissocier(idAccord: number, idComite: number): void {
    if (!confirm('Retirer ce comité de suivi de cet accord ?')) {
      return;
    }
    this.http.delete(`${this.api}/accord-comites/${idAccord}/${idComite}`, { headers: this.headers }).subscribe({
      next: () => {
        this.notify.emit({ type: 'success', text: 'Association retirée.' });
        this.chargerDonnees();
        this.changed.emit();
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Impossible de retirer cette association.'
        });
      }
    });
  }
}
