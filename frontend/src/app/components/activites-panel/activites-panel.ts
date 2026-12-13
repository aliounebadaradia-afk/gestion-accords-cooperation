import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Component({
  selector: 'app-activites-panel',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './activites-panel.html'
})
export class ActivitesPanel implements OnInit, OnChanges {
  @Input() api = 'http://localhost:8081/api';
  @Input() headers!: HttpHeaders;
  @Input() accords: any[] = [];
  @Input() accordId: number | null = null;
  @Input() connecte = false;

  @Output() notify = new EventEmitter<{ type: 'success' | 'error'; text: string }>();
  @Output() changed = new EventEmitter<void>();

  readonly statuts = ['PROGRAMMEE', 'EN_COURS', 'REALISEE', 'ANNULEE'];

  activites: any[] = [];
  chargement = false;
  sauvegarde = false;

  filtreAccordId: number | '' = '';
  filtreStatut = '';
  editionId: number | null = null;

  formulaire: any = this.formulaireVide();

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    if (this.accordId) {
      this.formulaire.idAccord = this.accordId;
    }
    this.chargerActivites();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['accordId'] && !changes['accordId'].firstChange) {
      this.annulerEdition();
      this.chargerActivites();
    }
    if (changes['connecte'] && !changes['connecte'].firstChange && this.connecte) {
      this.chargerActivites();
    }
  }

  formulaireVide(): any {
    return {
      intitule: '',
      description: '',
      datePrevue: '',
      dateRealisation: '',
      statut: 'PROGRAMMEE',
      responsable: '',
      observations: '',
      idAccord: this.accordId ?? ''
    };
  }

  get activitesFiltrees(): any[] {
    return this.activites.filter(act => {
      const okAccord = this.accordId !== null
        || this.filtreAccordId === ''
        || act.accord?.idAccord == this.filtreAccordId;
      const okStatut = !this.filtreStatut || act.statut === this.filtreStatut;
      return okAccord && okStatut;
    });
  }

  chargerActivites(): void {
    if (!this.connecte) {
      this.activites = [];
      return;
    }

    this.chargement = true;
    const url = this.accordId !== null
      ? `${this.api}/activites/accord/${this.accordId}`
      : `${this.api}/activites`;

    this.http.get<any[]>(url, { headers: this.headers }).subscribe({
      next: (data) => {
        this.activites = data;
        this.chargement = false;
      },
      error: (err) => {
        this.chargement = false;
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Erreur lors du chargement des activités.'
        });
      }
    });
  }

  enregistrer(): void {
    if (!this.connecte) {
      this.notify.emit({ type: 'error', text: 'Vous devez être connecté.' });
      return;
    }
    if (!this.formulaire.intitule?.trim()) {
      this.notify.emit({ type: 'error', text: 'L\'intitulé de l\'activité est obligatoire.' });
      return;
    }

    const cibleAccordId = this.accordId ?? Number(this.formulaire.idAccord);
    if (!cibleAccordId) {
      this.notify.emit({ type: 'error', text: 'Veuillez sélectionner un accord.' });
      return;
    }

    const payload = {
      intitule: this.formulaire.intitule.trim(),
      description: this.formulaire.description?.trim() || null,
      datePrevue: this.formulaire.datePrevue || null,
      dateRealisation: this.formulaire.dateRealisation || null,
      statut: this.formulaire.statut || 'PROGRAMMEE',
      responsable: this.formulaire.responsable?.trim() || null,
      observations: this.formulaire.observations?.trim() || null,
      accord: { idAccord: cibleAccordId }
    };

    this.sauvegarde = true;
    const req = this.editionId !== null
      ? this.http.put<any>(`${this.api}/activites/${this.editionId}`, payload, { headers: this.headers })
      : this.http.post<any>(`${this.api}/activites`, payload, { headers: this.headers });

    req.subscribe({
      next: () => {
        this.sauvegarde = false;
        this.notify.emit({
          type: 'success',
          text: this.editionId !== null ? 'Activité mise à jour avec succès.' : 'Activité ajoutée avec succès.'
        });
        this.annulerEdition();
        this.chargerActivites();
        this.changed.emit();
      },
      error: (err) => {
        this.sauvegarde = false;
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Impossible d\'enregistrer l\'activité.'
        });
      }
    });
  }

  commencerEdition(act: any): void {
    this.editionId = act.idActivite;
    this.formulaire = {
      intitule: act.intitule || '',
      description: act.description || '',
      datePrevue: act.datePrevue || '',
      dateRealisation: act.dateRealisation || '',
      statut: act.statut || 'PROGRAMMEE',
      responsable: act.responsable || '',
      observations: act.observations || '',
      idAccord: act.accord?.idAccord ?? this.accordId ?? ''
    };
  }

  annulerEdition(): void {
    this.editionId = null;
    this.formulaire = this.formulaireVide();
  }

  changerStatutRapide(act: any, nouveauStatut: string): void {
    const payload = {
      ...act,
      statut: nouveauStatut,
      accord: { idAccord: act.accord?.idAccord ?? this.accordId }
    };
    this.http.put<any>(`${this.api}/activites/${act.idActivite}`, payload, { headers: this.headers }).subscribe({
      next: () => {
        this.notify.emit({ type: 'success', text: `Statut mis à jour : ${nouveauStatut}.` });
        this.chargerActivites();
        this.changed.emit();
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Impossible de modifier le statut.'
        });
      }
    });
  }

  supprimer(id: number): void {
    if (!confirm('Voulez-vous vraiment supprimer cette activité ?')) {
      return;
    }
    this.http.delete(`${this.api}/activites/${id}`, { headers: this.headers }).subscribe({
      next: () => {
        if (this.editionId === id) {
          this.annulerEdition();
        }
        this.notify.emit({ type: 'success', text: 'Activité supprimée.' });
        this.chargerActivites();
        this.changed.emit();
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Suppression de l\'activité impossible.'
        });
      }
    });
  }

  classeStatut(statut: string): string {
    switch (statut) {
      case 'REALISEE': return 'green';
      case 'EN_COURS': return 'blue';
      case 'ANNULEE': return 'red';
      default: return 'amber';
    }
  }
}
