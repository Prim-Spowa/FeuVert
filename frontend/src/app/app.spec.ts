import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { beforeEach, describe, expect, it } from 'vitest';
import { Projet } from './models';
import { RecettePage } from './recette.page';

const projet = (statut: 'OUVERT' | 'CLOS', s1: 'A_VALIDER' | 'ACCEPTE', s2: 'A_VALIDER' | 'ACCEPTE'): Projet => ({
  id: 1, nom: 'Site vitrine', clientNom: 'Garage Dupont', description: null, statut, tokenClient: null, clotureLe: null,
  points: [
    { id: 11, ordre: 1, titre: 'Formulaire de contact', description: null, statut: s1, commentaire: null, aCapture: false, decideLe: null },
    { id: 12, ordre: 2, titre: 'Page tarifs', description: null, statut: s2, commentaire: null, aCapture: false, decideLe: null },
  ],
});

describe('RecettePage', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
  });

  async function creer() {
    const fixture = TestBed.createComponent(RecettePage);
    fixture.componentRef.setInput('token', 'abc');
    fixture.detectChanges();
    return fixture;
  }

  it('affiche les points et l\'avancement', async () => {
    const fixture = await creer();
    http.expectOne('/api/recette/abc').flush(projet('OUVERT', 'ACCEPTE', 'A_VALIDER'));
    await fixture.whenStable();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    expect(el.textContent).toContain('Formulaire de contact');
    expect(el.querySelector('[data-cy=avancement]')?.textContent).toContain('1 point(s) accepté(s) sur 2');
  });

  it('refuse sans commentaire : aucun appel serveur', async () => {
    const fixture = await creer();
    http.expectOne('/api/recette/abc').flush(projet('OUVERT', 'A_VALIDER', 'A_VALIDER'));
    await fixture.whenStable();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    (el.querySelector('[data-cy=refuser]') as HTMLButtonElement).click();
    fixture.detectChanges();
    (el.querySelector('[data-cy=confirmer-refus]') as HTMLButtonElement).click();
    fixture.detectChanges();
    expect(el.querySelector('[data-cy=erreur]')?.textContent).toContain('Expliquez');
    http.expectNone((r) => r.url.includes('/decision'));
  });

  it('accepte un point et affiche le PV quand tout est accepté', async () => {
    const fixture = await creer();
    http.expectOne('/api/recette/abc').flush(projet('OUVERT', 'ACCEPTE', 'A_VALIDER'));
    await fixture.whenStable();
    fixture.detectChanges();
    const el = fixture.nativeElement as HTMLElement;
    (el.querySelector('[data-cy=point-2] [data-cy=accepter]') as HTMLButtonElement).click();
    const req = http.expectOne('/api/recette/abc/points/12/decision');
    expect(req.request.method).toBe('POST');
    expect((req.request.body as FormData).get('statut')).toBe('ACCEPTE');
    req.flush(projet('CLOS', 'ACCEPTE', 'ACCEPTE'));
    await fixture.whenStable();
    fixture.detectChanges();
    expect(el.querySelector('[data-cy=telecharger-pv]')?.getAttribute('href')).toBe('/api/recette/abc/pv');
  });

  it('signale un lien invalide', async () => {
    const fixture = await creer();
    http.expectOne('/api/recette/abc').flush({ error: 'Lien de recette invalide' }, { status: 404, statusText: 'Not Found' });
    await fixture.whenStable();
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).querySelector('[data-cy=lien-invalide]')).not.toBeNull();
  });
});
