import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { App } from './app';

describe('App', () => {
  let httpMock: HttpTestingController;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();

    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should create the app and load public accords on init', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    fixture.detectChanges();

    const req = httpMock.expectOne('http://localhost:8081/api/accords/publics');
    expect(req.request.method).toBe('GET');
    req.flush([
      {
        idAccord: 1,
        reference: 'UNCHK-2026-01',
        titre: 'Accord UCAD',
        statut: 'ACTIF',
        publie: true,
        partenaire: { nom: 'UCAD', pays: 'Sénégal' },
      },
    ]);

    expect(app).toBeTruthy();
    expect(app.accords.length).toBe(1);
    expect(app.actifs).toBe(1);
  });

  it('should render dashboard title', () => {
    const fixture = TestBed.createComponent(App);
    fixture.detectChanges();
    httpMock.expectOne('http://localhost:8081/api/accords/publics').flush([]);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('h1')?.textContent).toContain('Pilotage des accords de coopération');
  });

  it('should send multicriteria search parameters and reset filters', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    fixture.detectChanges();
    httpMock.expectOne('http://localhost:8081/api/accords/publics').flush([]);

    app.filtresRecherche.reference = 'UNCHK';
    app.filtresRecherche.pays = 'France';
    app.filtresRecherche.statut = 'ACTIF';
    app.rechercherAccords();

    const searchReq = httpMock.expectOne(
      (r) =>
        r.url === 'http://localhost:8081/api/accords/publics' &&
        r.params.get('reference') === 'UNCHK' &&
        r.params.get('pays') === 'France' &&
        r.params.get('statut') === 'ACTIF'
    );
    expect(searchReq.request.method).toBe('GET');
    searchReq.flush([{ idAccord: 2, reference: 'UNCHK-FR-02', titre: 'Mobilité' }]);
    expect(app.resultatsRecherche.length).toBe(1);

    app.reinitialiserFiltres();
    expect(app.nombreFiltresActifs).toBe(0);
    const resetReq = httpMock.expectOne('http://localhost:8081/api/accords/publics');
    resetReq.flush([]);
  });

  it('should validate accord dates before submitting', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    fixture.detectChanges();
    httpMock.expectOne('http://localhost:8081/api/accords/publics').flush([]);

    app.connecte = true;
    app.partenaires = [{ idPartenaire: 1, nom: 'UCAD', pays: 'Sénégal' }];
    app.nouvelAccord = {
      reference: 'REF-01',
      titre: 'Test',
      objet: 'Objet test',
      typeAccord: 'COOPERATION',
      dateSignature: '2026-05-01',
      dateDebut: '2026-06-01',
      dateFin: '2026-05-01',
      statut: 'ACTIF',
      publie: false,
      observations: '',
      partenaire: 1,
    };

    app.ajouterAccord();
    expect(app.erreur).toContain('date de fin');
    httpMock.expectNone('http://localhost:8081/api/accords');
  });
});
