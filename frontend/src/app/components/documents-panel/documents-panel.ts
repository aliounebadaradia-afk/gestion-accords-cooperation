import { Component, EventEmitter, Input, OnChanges, OnInit, Output, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders } from '@angular/common/http';

@Component({
  selector: 'app-documents-panel',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './documents-panel.html'
})
export class DocumentsPanel implements OnInit, OnChanges {
  @Input() api = 'http://localhost:8081/api';
  @Input() headers!: HttpHeaders;
  @Input() accords: any[] = [];
  @Input() accordId: number | null = null;
  @Input() connecte = false;

  @Output() notify = new EventEmitter<{ type: 'success' | 'error'; text: string }>();
  @Output() changed = new EventEmitter<void>();

  readonly tailleMaxOctets = 20 * 1024 * 1024; // 20 Mo

  documents: any[] = [];
  chargement = false;
  envoiEnCours = false;

  accordSelectionneId: number | '' = '';
  filtreAccordId: number | '' = '';
  fichierSelectionne: File | null = null;

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.accordSelectionneId = this.accordId ?? '';
    this.chargerDocuments();
  }

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['accordId'] && !changes['accordId'].firstChange) {
      this.accordSelectionneId = this.accordId ?? '';
      this.fichierSelectionne = null;
      this.chargerDocuments();
    }
    if (changes['connecte'] && !changes['connecte'].firstChange && this.connecte) {
      this.chargerDocuments();
    }
  }

  private get authHeaders(): HttpHeaders {
    const auth = this.headers?.get('Authorization') || '';
    return auth ? new HttpHeaders({ Authorization: auth }) : new HttpHeaders();
  }

  get documentsFiltres(): any[] {
    if (this.accordId !== null || this.filtreAccordId === '') {
      return this.documents;
    }
    return this.documents.filter(d => d.accord?.idAccord == this.filtreAccordId);
  }

  chargerDocuments(): void {
    if (!this.connecte) {
      this.documents = [];
      return;
    }

    this.chargement = true;
    const url = this.accordId !== null
      ? `${this.api}/documents/accord/${this.accordId}`
      : `${this.api}/documents`;

    this.http.get<any[]>(url, { headers: this.headers }).subscribe({
      next: (data) => {
        this.documents = data;
        this.chargement = false;
      },
      error: (err) => {
        this.chargement = false;
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Erreur lors du chargement des documents.'
        });
      }
    });
  }

  onFichierChange(event: Event): void {
    const input = event.target as HTMLInputElement;
    const file = input.files && input.files.length > 0 ? input.files[0] : null;
    if (!file) {
      this.fichierSelectionne = null;
      return;
    }

    const estPdf = file.name.toLowerCase().endsWith('.pdf')
      && (file.type === '' || file.type === 'application/pdf' || file.type === 'application/x-pdf');
    if (!estPdf) {
      this.notify.emit({
        type: 'error',
        text: 'Format invalide : seul le format PDF (.pdf) est autorisé.'
      });
      this.fichierSelectionne = null;
      input.value = '';
      return;
    }

    if (file.size > this.tailleMaxOctets) {
      this.notify.emit({
        type: 'error',
        text: 'Le fichier dépasse la taille maximale autorisée (20 Mo).'
      });
      this.fichierSelectionne = null;
      input.value = '';
      return;
    }

    this.fichierSelectionne = file;
  }

  televerser(fileInput: HTMLInputElement): void {
    const cibleAccordId = this.accordId ?? Number(this.accordSelectionneId);
    if (!cibleAccordId) {
      this.notify.emit({ type: 'error', text: 'Veuillez sélectionner un accord.' });
      return;
    }
    if (!this.fichierSelectionne) {
      this.notify.emit({ type: 'error', text: 'Veuillez sélectionner un fichier PDF.' });
      return;
    }

    const formData = new FormData();
    formData.append('fichier', this.fichierSelectionne);

    this.envoiEnCours = true;
    this.http.post<any>(
      `${this.api}/documents/accord/${cibleAccordId}`,
      formData,
      { headers: this.authHeaders }
    ).subscribe({
      next: () => {
        this.envoiEnCours = false;
        this.fichierSelectionne = null;
        fileInput.value = '';
        this.notify.emit({ type: 'success', text: 'Document PDF enregistré avec succès.' });
        this.chargerDocuments();
        this.changed.emit();
      },
      error: (err) => {
        this.envoiEnCours = false;
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Échec du téléversement du fichier PDF.'
        });
      }
    });
  }

  ouvrirDocument(doc: any, inline: boolean): void {
    const url = `${this.api}/documents/${doc.idDocument}/telecharger?inline=${inline}`;
    this.http.get(url, { headers: this.authHeaders, responseType: 'blob' }).subscribe({
      next: (blob) => {
        const objectUrl = URL.createObjectURL(blob);
        if (inline) {
          window.open(objectUrl, '_blank', 'noopener');
        } else {
          const a = document.createElement('a');
          a.href = objectUrl;
          a.download = doc.nomFichier || 'document.pdf';
          a.click();
        }
        setTimeout(() => URL.revokeObjectURL(objectUrl), 10000);
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Impossible de récupérer ce document.'
        });
      }
    });
  }

  supprimer(id: number): void {
    if (!confirm('Voulez-vous vraiment supprimer ce document PDF ?')) {
      return;
    }
    this.http.delete(`${this.api}/documents/${id}`, { headers: this.headers }).subscribe({
      next: () => {
        this.notify.emit({ type: 'success', text: 'Document supprimé.' });
        this.chargerDocuments();
        this.changed.emit();
      },
      error: (err) => {
        this.notify.emit({
          type: 'error',
          text: err.error?.message || 'Suppression du document impossible.'
        });
      }
    });
  }

  formaterTaille(octets: number | null | undefined): string {
    if (!octets && octets !== 0) return '—';
    if (octets < 1024) return `${octets} o`;
    if (octets < 1024 * 1024) return `${(octets / 1024).toFixed(1)} Ko`;
    return `${(octets / (1024 * 1024)).toFixed(2)} Mo`;
  }
}
