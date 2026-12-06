import { Component, OnInit, computed, inject, input, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { ApiService } from './api.service';
import { Point, Projet, Statut, progression, statutLabel, verifierDecision } from './models';

/** Page ouverte par le client depuis le lien reçu : il vérifie chaque point, accepte ou refuse. */
@Component({
  selector: 'app-recette',
  imports: [FormsModule],
  styleUrl: './app.css',
  template: `
    @if (projet(); as p) {
      <h1>Recette : {{ p.nom }}</h1>
      <p class="muted">Bonjour {{ p.clientNom }}. Vérifiez chaque point, puis acceptez-le ou refusez-le en expliquant pourquoi.</p>

      <div class="meter" role="progressbar" [attr.aria-valuenow]="avancement().pourcent" aria-valuemin="0" aria-valuemax="100">
        <i [style.width.%]="avancement().pourcent"></i>
      </div>
      <p data-cy="avancement">{{ avancement().acceptes }} point(s) accepté(s) sur {{ avancement().total }}</p>

      @if (p.statut === 'CLOS') {
        <div class="card accepte" data-cy="recette-terminee">
          <p class="ok">Recette terminée : tous les points sont acceptés.</p>
          <a [href]="'/api/recette/' + token() + '/pv'" data-cy="telecharger-pv">Télécharger le procès-verbal (PDF)</a>
        </div>
      }

      @if (erreur()) {
        <p class="error" role="alert" data-cy="erreur">{{ erreur() }}</p>
      }

      @for (pt of p.points; track pt.id) {
        <section class="card" [class.accepte]="pt.statut === 'ACCEPTE'" [class.refuse]="pt.statut === 'REFUSE'"
                 [class.a-valider]="pt.statut === 'A_VALIDER'" [attr.data-cy]="'point-' + pt.ordre">
          <div class="row">
            <strong>{{ pt.ordre }}. {{ pt.titre }}</strong>
            <span class="tag" data-cy="statut">{{ label(pt.statut) }}</span>
          </div>
          @if (pt.description) { <p class="muted">{{ pt.description }}</p> }
          @if (pt.commentaire) { <p>Votre commentaire : {{ pt.commentaire }}</p> }
          @if (pt.aCapture) {
            <img class="capture" [src]="'/api/recette/' + token() + '/points/' + pt.id + '/capture'" alt="Capture jointe au point {{ pt.ordre }}" />
          }

          @if (p.statut === 'OUVERT' && pt.statut !== 'ACCEPTE') {
            @if (ouvert() === pt.id) {
              <label>Commentaire (obligatoire pour un refus)
                <textarea rows="3" [(ngModel)]="commentaire" data-cy="commentaire"></textarea>
              </label>
              <label>Capture d'écran (PNG ou JPEG, 2 Mo maximum, facultative)
                <input type="file" accept="image/png,image/jpeg" (change)="choisirCapture($event)" data-cy="capture" />
              </label>
              <div class="actions">
                <button type="button" class="refuse" (click)="decider(pt, 'REFUSE')" [disabled]="envoi()" data-cy="confirmer-refus">Confirmer le refus</button>
                <button type="button" class="secondary" (click)="annuler()">Annuler</button>
              </div>
            } @else {
              <div class="actions">
                <button type="button" class="accept" (click)="decider(pt, 'ACCEPTE')" [disabled]="envoi()" data-cy="accepter">Accepter</button>
                <button type="button" class="refuse" (click)="ouvrir(pt)" data-cy="refuser">Refuser…</button>
              </div>
            }
          }
        </section>
      }
    } @else if (introuvable()) {
      <p class="error" data-cy="lien-invalide">Ce lien de recette n'est pas valide. Demandez-en un nouveau à votre prestataire.</p>
    } @else {
      <p class="muted">Chargement…</p>
    }
  `,
})
export class RecettePage implements OnInit {
  private readonly api = inject(ApiService);

  /** Jeton du lien, lié à la route /recette/:token. */
  readonly token = input.required<string>();

  readonly projet = signal<Projet | null>(null);
  readonly introuvable = signal(false);
  readonly erreur = signal('');
  readonly envoi = signal(false);
  readonly ouvert = signal<number | null>(null);
  readonly avancement = computed(() => progression(this.projet()?.points ?? []));

  commentaire = '';
  private capture: File | null = null;
  readonly label = statutLabel;

  ngOnInit(): void {
    this.api.recette(this.token()).subscribe({
      next: (p) => this.projet.set(p),
      error: () => this.introuvable.set(true),
    });
  }

  ouvrir(pt: Point): void {
    this.ouvert.set(pt.id);
    this.commentaire = '';
    this.capture = null;
    this.erreur.set('');
  }

  annuler(): void {
    this.ouvert.set(null);
    this.erreur.set('');
  }

  choisirCapture(e: Event): void {
    this.capture = (e.target as HTMLInputElement).files?.[0] ?? null;
  }

  decider(pt: Point, statut: Statut): void {
    const commentaire = statut === 'REFUSE' ? this.commentaire : '';
    const capture = statut === 'REFUSE' ? this.capture : null;
    const probleme = verifierDecision(statut, commentaire, capture);
    if (probleme) {
      this.erreur.set(probleme);
      return;
    }
    this.erreur.set('');
    this.envoi.set(true);
    this.api.decider(this.token(), pt.id, statut, commentaire, capture).subscribe({
      next: (p) => {
        this.projet.set(p);
        this.envoi.set(false);
        this.ouvert.set(null);
      },
      error: (e) => {
        this.envoi.set(false);
        this.erreur.set(e?.error?.error ?? "L'enregistrement a échoué, réessayez.");
      },
    });
  }
}
