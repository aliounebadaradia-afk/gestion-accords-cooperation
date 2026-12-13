
import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpHeaders, HttpParams } from '@angular/common/http';
import { ActivitesPanel } from './components/activites-panel/activites-panel';
import { ComitesPanel } from './components/comites-panel/comites-panel';
import { DocumentsPanel } from './components/documents-panel/documents-panel';
import { AccordDetail } from './components/accord-detail/accord-detail';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, ActivitesPanel, ComitesPanel, DocumentsPanel, AccordDetail],
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App implements OnInit {

  api = 'http://localhost:8081/api';

  page = 'dashboard';
  pagePrecedente = 'accords';

  accords: any[] = [];
  partenaires: any[] = [];
  accordComites: any[] = [];
  activites: any[] = [];
  comites: any[] = [];
  documents: any[] = [];
  resultatsRecherche: any[] = [];
  accordSelectionne: any = null;
  menuOuvert = false;

  editionAccordId: number | null = null;
  editionPartenaireId: number | null = null;

  recherche = '';
  chargementRecherche = false;
  private rechercheTimer: any;

  filtresRecherche = {
    reference: '',
    titre: '',
    partenaire: '',
    pays: '',
    statut: '',
    typeAccord: '',
    dateSignature: '',
    dateSignatureDebut: '',
    dateSignatureFin: '',
    publie: ''
  };

  message = '';
  erreur = '';

  connecte = false;

  identifiant = 'admin';
  motDePasse = '';

  chargement = false;

  nouveauPartenaire: any = {
    nom: '',
    typePartenaire: 'UNIVERSITE',
    pays: 'Sénégal',
    ville: '',
    adresse: '',
    email: '',
    telephone: '',
    siteWeb: '',
    description: ''
  };

  nouvelAccord: any = {
    reference: '',
    titre: '',
    objet: '',
    typeAccord: 'COOPERATION',
    dateSignature: '',
    dateDebut: '',
    dateFin: '',
    statut: 'ACTIF',
    publie: false,
    observations: '',
    partenaire: null
  };

  constructor(private http: HttpClient) {}

  ngOnInit(): void {
    this.chargerAccordsPublics();
  }

  // AUTHENTIFICATION

  get headers(): HttpHeaders {
    return new HttpHeaders({
      Authorization: 'Basic ' + btoa(
        this.identifiant + ':' + this.motDePasse
      ),
      'Content-Type': 'application/json'
    });
  }

  connecter(): void {
    this.erreur = '';
    this.message = '';

    this.http.get<any[]>(
      this.api + '/partenaires',
      { headers: this.headers }
    ).subscribe({
      next: (data) => {
        this.connecte = true;
        this.partenaires = data;

        this.message = 'Connexion administrateur réussie.';

        this.chargerDonneesPrivees();
        if (this.page === 'recherche') {
          this.rechercherAccords();
        }
      },
      error: (err) => {
        console.error('Erreur de connexion :', err);

        this.connecte = false;

        this.erreur =
          'Identifiants incorrects ou serveur indisponible.';
      }
    });
  }

  deconnecter(): void {
    this.connecte = false;
    this.motDePasse = '';
    this.accordSelectionne = null;
    this.editionAccordId = null;
    this.editionPartenaireId = null;
    this.activites = [];
    this.comites = [];
    this.documents = [];
    this.accordComites = [];

    this.message = 'Vous êtes déconnecté.';

    if (this.page === 'accord-detail') {
      this.page = 'public';
    }
    this.chargerAccordsPublics();
    if (this.page === 'recherche') {
      this.filtresRecherche.publie = '';
      this.rechercherAccords();
    }
  }

  // NAVIGATION

  aller(page: string): void {
    this.page = page;
    this.menuOuvert = false;

    this.message = '';
    this.erreur = '';

    if (page === 'public') {
      this.chargerAccordsPublics();
    }

    if (
      page === 'partenaires' ||
      page === 'accords' ||
      page === 'activites' ||
      page === 'comites' ||
      page === 'documents' ||
      page === 'dashboard'
    ) {
      if (this.connecte) {
        this.chargerDonneesPrivees();
      }
    }

    if (page === 'recherche') {
      if (this.connecte && this.partenaires.length === 0) {
        this.chargerDonneesPrivees();
      }
      this.rechercherAccords();
    }
  }

  ouvrirAccord(accord: any): void {
    if (!accord?.idAccord) return;
    if (this.page !== 'accord-detail') {
      this.pagePrecedente = this.page;
    }
    this.accordSelectionne = accord;
    this.page = 'accord-detail';
    this.message = '';
    this.erreur = '';

    const url = this.connecte
      ? `${this.api}/accords/${accord.idAccord}`
      : `${this.api}/accords/publics/${accord.idAccord}`;
    const opts = this.connecte ? { headers: this.headers } : {};

    this.http.get<any>(url, opts).subscribe({
      next: (data) => {
        this.accordSelectionne = data;
      },
      error: () => {
        // Conserve les données déjà chargées si l'appel de rafraîchissement échoue
      }
    });
  }

  retourAccord(): void {
    this.aller(this.pagePrecedente || (this.connecte ? 'accords' : 'public'));
  }

  // NOTIFICATIONS ENFANTS

  recevoirNotification(notif: { type: 'success' | 'error'; text: string }): void {
    if (notif.type === 'success') {
      this.message = notif.text;
      this.erreur = '';
    } else {
      this.erreur = notif.text;
      this.message = '';
    }
  }

  // STATISTIQUES

  get actifs(): number {
    return this.accords.filter(a => a.statut === 'ACTIF').length;
  }

  get enPreparation(): number {
    return this.accords.filter(a => a.statut === 'EN_PREPARATION').length;
  }

  get expires(): number {
    return this.accords.filter(a => a.statut === 'EXPIRE').length;
  }

  get suspendusOuResilies(): number {
    return this.accords.filter(a => a.statut === 'SUSPENDU' || a.statut === 'RESILIE').length;
  }

  get accordsPublies(): number {
    return this.accords.filter(a => !!a.publie).length;
  }

  get activitesRealisees(): number {
    return this.activites.filter(act => act.statut === 'REALISEE').length;
  }

  get activitesEnCoursOuProgrammees(): number {
    return this.activites.filter(act => act.statut === 'EN_COURS' || act.statut === 'PROGRAMMEE').length;
  }

  get repartitionStatuts(): Array<{ label: string; statut: string; count: number; pct: number; cls: string }> {
    const total = this.accords.length || 1;
    const defs = [
      { label: 'Actifs', statut: 'ACTIF', cls: 'green' },
      { label: 'En préparation', statut: 'EN_PREPARATION', cls: 'blue' },
      { label: 'Suspendus', statut: 'SUSPENDU', cls: 'amber' },
      { label: 'Expirés', statut: 'EXPIRE', cls: 'red' },
      { label: 'Résiliés', statut: 'RESILIE', cls: 'red' }
    ];
    return defs.map(d => {
      const count = this.accords.filter(a => a.statut === d.statut).length;
      return { ...d, count, pct: Math.round((count / total) * 100) };
    });
  }

  get topPaysPartenaires(): Array<{ pays: string; count: number }> {
    const map = new Map<string, number>();
    for (const a of this.accords) {
      const pays = a.partenaire?.pays?.trim();
      if (pays) {
        map.set(pays, (map.get(pays) || 0) + 1);
      }
    }
    return Array.from(map.entries())
      .map(([pays, count]) => ({ pays, count }))
      .sort((a, b) => b.count - a.count)
      .slice(0, 5);
  }

  classeStatutAccord(statut: string): string {
    switch (statut) {
      case 'ACTIF': return 'green';
      case 'EN_PREPARATION': return 'blue';
      case 'SUSPENDU': return 'amber';
      case 'EXPIRE':
      case 'RESILIE': return 'red';
      default: return '';
    }
  }

  get filAriane(): string {
    switch (this.page) {
      case 'dashboard': return 'Accueil / Tableau de bord';
      case 'accords': return 'Gestion / Accords de coopération';
      case 'accord-detail': return `Gestion / Accords / ${this.accordSelectionne?.reference || 'Détails'}`;
      case 'activites': return 'Suivi / Activités';
      case 'comites': return 'Suivi / Comités de suivi';
      case 'documents': return 'Archives / Documents PDF';
      case 'partenaires': return 'Référentiel / Partenaires';
      case 'recherche': return 'Consultation / Recherche multicritère';
      case 'public': return 'Espace public / Accords publiés';
      case 'login':
      case 'admin': return 'Administration / Connexion';
      default: return 'Gestion';
    }
  }

  // NORMALISATION DES TEXTES

  normaliser(valeur: any): string {
    return String(valeur || '')
      .toLowerCase()
      .normalize('NFD')
      .replace(/[\u0300-\u036f]/g, '')
      .trim();
  }

  // RECHERCHE DES ACCORDS (ACCES PUBLIC & MULTICRITERE)

  get paysDisponibles(): string[] {
    const set = new Set<string>();
    for (const p of this.partenaires) {
      if (p?.pays) set.add(p.pays);
    }
    for (const a of this.accords) {
      if (a?.partenaire?.pays) set.add(a.partenaire.pays);
    }
    return Array.from(set).sort((a, b) => a.localeCompare(b));
  }

  get nombreFiltresActifs(): number {
    return Object.values(this.filtresRecherche).filter(v => String(v ?? '').trim() !== '').length;
  }

  planifierRecherche(): void {
    clearTimeout(this.rechercheTimer);
    this.rechercheTimer = setTimeout(() => {
      this.rechercherAccords();
    }, 250);
  }

  rechercherAccords(): void {
    this.chargementRecherche = true;
    this.erreur = '';

    let params = new HttpParams();
    const f = this.filtresRecherche;

    if (f.reference.trim()) params = params.set('reference', f.reference.trim());
    if (f.titre.trim()) params = params.set('titre', f.titre.trim());
    if (f.partenaire.trim()) params = params.set('partenaire', f.partenaire.trim());
    if (f.pays.trim()) params = params.set('pays', f.pays.trim());
    if (f.statut) params = params.set('statut', f.statut);
    if (f.typeAccord) params = params.set('typeAccord', f.typeAccord);
    if (f.dateSignature) params = params.set('dateSignature', f.dateSignature);
    if (f.dateSignatureDebut) params = params.set('dateSignatureDebut', f.dateSignatureDebut);
    if (f.dateSignatureFin) params = params.set('dateSignatureFin', f.dateSignatureFin);

    const url = this.connecte
      ? this.api + '/accords/recherche'
      : this.api + '/accords/publics';

    if (this.connecte && f.publie !== '') {
      params = params.set('publie', f.publie);
    }

    const options = this.connecte
      ? { headers: this.headers, params }
      : { params };

    this.http.get<any[]>(url, options).subscribe({
      next: (data) => {
        this.resultatsRecherche = data;
        this.chargementRecherche = false;
      },
      error: (err) => {
        console.error('Erreur recherche multicritère :', err);
        this.chargementRecherche = false;
        this.erreur = err.error?.message || 'Erreur lors de la recherche multicritère.';
      }
    });
  }

  reinitialiserFiltres(): void {
    this.filtresRecherche = {
      reference: '',
      titre: '',
      partenaire: '',
      pays: '',
      statut: '',
      typeAccord: '',
      dateSignature: '',
      dateSignatureDebut: '',
      dateSignatureFin: '',
      publie: ''
    };
    this.rechercherAccords();
  }

  get affichageAccords(): any[] {
    const terme = this.normaliser(this.recherche);

    return this.accords.filter(a => {
      const reference = this.normaliser(a.reference);
      const titre = this.normaliser(a.titre);
      const partenaire = this.normaliser(
        a.partenaire?.nom ||
        a.partenaire?.nomPartenaire ||
        ''
      );
      const pays = this.normaliser(a.partenaire?.pays || '');

      return (
        reference.includes(terme) ||
        titre.includes(terme) ||
        partenaire.includes(terme) ||
        pays.includes(terme)
      );
    });
  }

  // CHARGEMENT DES ACCORDS PUBLICS

  chargerAccordsPublics(): void {
    this.http.get<any[]>(
      this.api + '/accords/publics'
    ).subscribe({
      next: (data) => {
        this.accords = data;
      },
      error: (err) => {
        console.error('Erreur accords publics :', err);

        this.erreur =
          'Impossible de charger les accords publics.';
      }
    });
  }

  // CHARGEMENT DES DONNEES PRIVEES

  chargerDonneesPrivees(): void {

    if (!this.connecte) {
      return;
    }

    this.http.get<any[]>(
      this.api + '/accords',
      { headers: this.headers }
    ).subscribe({
      next: (data) => {
        this.accords = data;
      },
      error: (err) => {
        console.error('Erreur chargement accords :', err);

        this.erreur =
          'Erreur lors du chargement des accords.';
      }
    });

    this.http.get<any[]>(
      this.api + '/partenaires',
      { headers: this.headers }
    ).subscribe({
      next: (data) => {
        this.partenaires = data;
      },
      error: (err) => {
        console.error('Erreur chargement partenaires :', err);

        this.erreur =
          'Erreur lors du chargement des partenaires.';
      }
    });

    this.http.get<any[]>(
      this.api + '/accord-comites',
      { headers: this.headers }
    ).subscribe({
      next: (data) => {
        this.accordComites = data;
      },
      error: (err) => {
        console.error('Erreur chargement accord-comités :', err);
      }
    });

    this.http.get<any[]>(
      this.api + '/activites',
      { headers: this.headers }
    ).subscribe({
      next: (data) => {
        this.activites = data;
      },
      error: (err) => {
        console.error('Erreur chargement activités :', err);
      }
    });

    this.http.get<any[]>(
      this.api + '/comites',
      { headers: this.headers }
    ).subscribe({
      next: (data) => {
        this.comites = data;
      },
      error: (err) => {
        console.error('Erreur chargement comités :', err);
      }
    });

    this.http.get<any[]>(
      this.api + '/documents',
      { headers: this.headers }
    ).subscribe({
      next: (data) => {
        this.documents = data;
      },
      error: (err) => {
        console.error('Erreur chargement documents :', err);
      }
    });
  }

  comitesPourAccord(idAccord: number): any[] {
    return this.accordComites.filter(ac => ac.idAccord === idAccord);
  }

  // AJOUT / MODIFICATION PARTENAIRE

  partenaireVide(): any {
    return {
      nom: '',
      typePartenaire: 'UNIVERSITE',
      pays: 'Sénégal',
      ville: '',
      adresse: '',
      email: '',
      telephone: '',
      siteWeb: '',
      description: ''
    };
  }

  commencerEditionPartenaire(p: any): void {
    this.editionPartenaireId = p.idPartenaire;
    this.nouveauPartenaire = {
      nom: p.nom || '',
      typePartenaire: p.typePartenaire || 'UNIVERSITE',
      pays: p.pays || 'Sénégal',
      ville: p.ville || '',
      adresse: p.adresse || '',
      email: p.email || '',
      telephone: p.telephone || '',
      siteWeb: p.siteWeb || '',
      description: p.description || ''
    };
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  annulerEditionPartenaire(): void {
    this.editionPartenaireId = null;
    this.nouveauPartenaire = this.partenaireVide();
  }

  ajouterPartenaire(): void {

    this.message = '';
    this.erreur = '';

    if (!this.connecte) {
      this.erreur =
        'Vous devez être connecté comme administrateur.';
      return;
    }

    if (!this.nouveauPartenaire.nom?.trim()) {
      this.erreur =
        'Le nom du partenaire est obligatoire.';
      return;
    }

    if (!this.nouveauPartenaire.pays?.trim()) {
      this.erreur =
        'Le pays du partenaire est obligatoire.';
      return;
    }

    this.chargement = true;

    const req = this.editionPartenaireId !== null
      ? this.http.put<any>(
          `${this.api}/partenaires/${this.editionPartenaireId}`,
          this.nouveauPartenaire,
          { headers: this.headers }
        )
      : this.http.post<any>(
          this.api + '/partenaires',
          this.nouveauPartenaire,
          { headers: this.headers }
        );

    req.subscribe({

      next: () => {

        this.chargement = false;

        this.message = this.editionPartenaireId !== null
          ? 'Partenaire mis à jour avec succès.'
          : 'Partenaire ajouté avec succès.';

        this.annulerEditionPartenaire();
        this.chargerDonneesPrivees();
      },

      error: (err) => {

        this.chargement = false;

        console.error(
          'Erreur lors de l’enregistrement du partenaire :',
          err
        );

        if (err.status === 0) {
          this.erreur =
            'Impossible de contacter le serveur.';
        } else if (
          err.status === 401 ||
          err.status === 403
        ) {
          this.erreur =
            'Accès refusé. Vérifiez votre connexion.';
        } else {
          this.erreur =
            err.error?.message ||
            'Erreur HTTP ' + err.status + ' : échec de l’enregistrement.';
        }
      }
    });
  }

  // AJOUT / MODIFICATION ACCORD

  accordVide(): any {
    return {
      reference: '',
      titre: '',
      objet: '',
      typeAccord: 'COOPERATION',
      dateSignature: '',
      dateDebut: '',
      dateFin: '',
      statut: 'ACTIF',
      publie: false,
      observations: '',
      partenaire: null
    };
  }

  commencerEditionAccord(a: any): void {
    this.editionAccordId = a.idAccord;
    this.nouvelAccord = {
      reference: a.reference || '',
      titre: a.titre || '',
      objet: a.objet || '',
      typeAccord: a.typeAccord || 'COOPERATION',
      dateSignature: a.dateSignature || '',
      dateDebut: a.dateDebut || '',
      dateFin: a.dateFin || '',
      statut: a.statut || 'ACTIF',
      publie: !!a.publie,
      observations: a.observations || '',
      partenaire: a.partenaire?.idPartenaire ?? null
    };
    this.page = 'accords';
    this.message = '';
    this.erreur = '';
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }

  annulerEditionAccord(): void {
    this.editionAccordId = null;
    this.nouvelAccord = this.accordVide();
  }

  ajouterAccord(): void {

    this.message = '';
    this.erreur = '';

    if (!this.connecte) {
      this.erreur = 'Vous devez être connecté.';
      return;
    }

    if (!this.nouvelAccord.reference?.trim() || !this.nouvelAccord.titre?.trim()) {
      this.erreur = 'La référence et le titre de l’accord sont obligatoires.';
      return;
    }

    if (!this.nouvelAccord.objet?.trim()) {
      this.erreur = 'L’objet de l’accord est obligatoire.';
      return;
    }

    if (!this.nouvelAccord.dateSignature) {
      this.erreur = 'La date de signature est obligatoire.';
      return;
    }

    if (
      this.nouvelAccord.dateDebut &&
      this.nouvelAccord.dateFin &&
      this.nouvelAccord.dateFin < this.nouvelAccord.dateDebut
    ) {
      this.erreur = 'La date de fin ne peut pas être antérieure à la date de début.';
      return;
    }

    const partenaire = this.partenaires.find(
      p => p.idPartenaire == this.nouvelAccord.partenaire
    );

    if (!partenaire) {
      this.erreur =
        'Veuillez sélectionner un partenaire.';
      return;
    }

    const donnees = {
      ...this.nouvelAccord,
      reference: this.nouvelAccord.reference.trim(),
      titre: this.nouvelAccord.titre.trim(),
      objet: this.nouvelAccord.objet.trim(),
      dateDebut: this.nouvelAccord.dateDebut || null,
      dateFin: this.nouvelAccord.dateFin || null,
      observations: this.nouvelAccord.observations?.trim() || null,
      partenaire: { idPartenaire: partenaire.idPartenaire }
    };

    const req = this.editionAccordId !== null
      ? this.http.put<any>(
          `${this.api}/accords/${this.editionAccordId}`,
          donnees,
          { headers: this.headers }
        )
      : this.http.post<any>(
          this.api + '/accords',
          donnees,
          { headers: this.headers }
        );

    req.subscribe({

      next: (reponse) => {

        this.message = this.editionAccordId !== null
          ? 'Accord modifié avec succès.'
          : 'Accord enregistré avec succès.';

        if (this.accordSelectionne?.idAccord === reponse?.idAccord) {
          this.accordSelectionne = reponse;
        }

        this.annulerEditionAccord();
        this.chargerDonneesPrivees();
      },

      error: (err) => {

        console.error('Erreur enregistrement accord :', err);

        this.erreur =
          err.error?.message ||
          'Échec de l’enregistrement de l’accord. HTTP ' + err.status;
      }
    });
  }

  // SUPPRESSION ACCORD

  supprimerAccord(id: number): void {

    if (!confirm(
      'Voulez-vous vraiment supprimer cet accord ainsi que ses activités, associations et documents associés ?'
    )) {
      return;
    }

    this.http.delete(
      this.api + '/accords/' + id,
      { headers: this.headers }
    ).subscribe({

      next: () => {
        this.message = 'Accord supprimé.';
        if (this.editionAccordId === id) {
          this.annulerEditionAccord();
        }
        if (this.accordSelectionne?.idAccord === id) {
          this.accordSelectionne = null;
          this.page = this.pagePrecedente && this.pagePrecedente !== 'accord-detail'
            ? this.pagePrecedente
            : 'accords';
        }
        this.chargerDonneesPrivees();
      },

      error: (err) => {
        console.error('Erreur suppression accord :', err);

        this.erreur =
          err.error?.message || 'Suppression impossible.';
      }
    });
  }

  // SUPPRESSION PARTENAIRE

  supprimerPartenaire(id: number): void {

    if (!confirm('Supprimer ce partenaire ?')) {
      return;
    }

    this.http.delete(
      this.api + '/partenaires/' + id,
      { headers: this.headers }
    ).subscribe({

      next: () => {
        this.message = 'Partenaire supprimé.';
        this.chargerDonneesPrivees();
      },

      error: (err) => {
        console.error(
          'Erreur suppression partenaire :',
          err
        );

        this.erreur =
          'Suppression impossible. Vérifiez si ce partenaire est lié à un accord.';
      }
    });
  }
}
