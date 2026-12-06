import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { Projet, ProjetResume, progression, statutLabel } from './models';

/** Espace du prestataire : créer une recette, ajouter des points, envoyer le lien au client, suivre l'avancement. */
@Component({
  selector: 'app-projets',
  imports: [FormsModule],
  styleUrl: './app.css',
  template: `
    <h1>Feu<span>Vert</span></h1>
    <p class="muted">Faites valider vos livraisons par vos clients, point par point, et obtenez un procès-verbal de recette.</p>

    <label>Jeton d'administration (si le serveur en exige un)
      <input type="password" [(ngModel)]="jeton" (change)="memoriserJeton()" autocomplete="off" />
    </label>
    @if (erreur()) { <p class="error" role="alert">{{ erreur() }}</p> }

    <h2>Mes recettes</h2>
    @for (r of projets(); track r.id) {
      <button type="button" class="secondary" (click)="ouvrir(r.id)" data-cy="projet">
        {{ r.nom }} · {{ r.clientNom }} · {{ r.nbAcceptes }}/{{ r.nbPoints }} {{ r.statut === 'CLOS' ? '(terminée)' : '' }}
      </button>
    } @empty {
      <p class="muted">Aucune recette pour l'instant.</p>
    }

    <form (ngSubmit)="creer()" class="card">
      <h3>Nouvelle recette</h3>
      <label>Projet <input name="nom" [(ngModel)]="nom" required data-cy="nom" /></label>
      <label>Client <input name="client" [(ngModel)]="clientNom" required data-cy="client" /></label>
      <label>Points à valider (un par ligne)
        <textarea name="points" rows="4" [(ngModel)]="pointsTexte" data-cy="points"></textarea>
      </label>
      <button type="submit" data-cy="creer">Créer</button>
    </form>

    @if (courant(); as p) {
      <section class="card" data-cy="detail">
        <h2>{{ p.nom }} <span class="tag">{{ p.statut === 'CLOS' ? 'Terminée' : 'En cours' }}</span></h2>
        <p>Client : {{ p.clientNom }} · {{ avancement().acceptes }}/{{ avancement().total }} points acceptés</p>
        <div class="meter"><i [style.width.%]="avancement().pourcent"></i></div>

        <p>Lien à envoyer au client :</p>
        <div class="row">
          <span class="link" data-cy="lien">{{ lien(p) }}</span>
          <button type="button" class="secondary" (click)="copier(p)">{{ copie() ? 'Copié' : 'Copier' }}</button>
        </div>

        @if (p.statut === 'CLOS') {
          <p class="ok">Recette terminée. <a [href]="'/api/projets/' + p.id + '/pv'">Télécharger le procès-verbal (PDF)</a></p>
        }

        @for (pt of p.points; track pt.id) {
          <div class="card" [class.accepte]="pt.statut === 'ACCEPTE'" [class.refuse]="pt.statut === 'REFUSE'" [class.a-valider]="pt.statut === 'A_VALIDER'">
            <div class="row"><strong>{{ pt.ordre }}. {{ pt.titre }}</strong><span class="tag">{{ label(pt.statut) }}</span></div>
            @if (pt.commentaire) { <p>Commentaire du client : {{ pt.commentaire }}</p> }
            @if (pt.aCapture) {
              <img class="capture" [src]="'/api/projets/' + p.id + '/points/' + pt.id + '/capture'" alt="Capture du client" />
            }
            @if (pt.statut === 'REFUSE' && p.statut === 'OUVERT') {
              <button type="button" class="secondary" (click)="remettre(p.id, pt.id)">Corrigé : remettre à valider</button>
            }
          </div>
        }

        @if (p.statut === 'OUVERT') {
          <form (ngSubmit)="ajouterPoint(p.id)" class="row">
            <input name="nouveau" [(ngModel)]="nouveauPoint" placeholder="Nouveau point à valider" />
            <button type="submit">Ajouter</button>
          </form>
        }
      </section>
    }
  `,
})
export class ProjetsPage implements OnInit {
  private readonly api = inject(ApiService);

  readonly projets = signal<ProjetResume[]>([]);
  readonly courant = signal<Projet | null>(null);
  readonly erreur = signal('');
  readonly copie = signal(false);
  readonly avancement = computed(() => progression(this.courant()?.points ?? []));
  readonly label = statutLabel;

  nom = '';
  clientNom = '';
  pointsTexte = '';
  nouveauPoint = '';
  jeton = '';

  ngOnInit(): void {
    try {
      this.jeton = sessionStorage.getItem('feuvert-admin-token') ?? '';
    } catch {
      this.jeton = '';
    }
    this.charger();
  }

  memoriserJeton(): void {
    try {
      sessionStorage.setItem('feuvert-admin-token', this.jeton);
    } catch {
      /* stockage indisponible : le jeton ne sera pas gardé */
    }
    this.charger();
  }

  charger(): void {
    this.erreur.set('');
    this.api.projets().subscribe({
      next: (l) => this.projets.set(l),
      error: (e) => this.erreur.set(e?.status === 401 ? "Jeton d'administration manquant ou incorrect." : 'Impossible de joindre le serveur.'),
    });
  }

  ouvrir(id: number): void {
    this.api.projet(id).subscribe((p) => this.courant.set(p));
  }

  creer(): void {
    const points = this.pointsTexte.split('\n').map((s) => s.trim()).filter(Boolean);
    this.api.creerProjet(this.nom.trim(), this.clientNom.trim(), '', points).subscribe({
      next: (p) => {
        this.nom = '';
        this.clientNom = '';
        this.pointsTexte = '';
        this.courant.set(p);
        this.charger();
      },
      error: (e) => this.erreur.set(e?.error?.error ?? 'Création impossible.'),
    });
  }

  ajouterPoint(id: number): void {
    if (!this.nouveauPoint.trim()) return;
    this.api.ajouterPoint(id, this.nouveauPoint.trim(), '').subscribe({
      next: (p) => {
        this.nouveauPoint = '';
        this.courant.set(p);
      },
      error: (e) => this.erreur.set(e?.error?.error ?? 'Ajout impossible.'),
    });
  }

  remettre(id: number, pointId: number): void {
    this.api.remettre(id, pointId).subscribe((p) => this.courant.set(p));
  }

  lien(p: Projet): string {
    return `${window.location.origin}/recette/${p.tokenClient}`;
  }

  async copier(p: Projet): Promise<void> {
    try {
      await navigator.clipboard.writeText(this.lien(p));
      this.copie.set(true);
    } catch {
      this.copie.set(false);
    }
  }
}
