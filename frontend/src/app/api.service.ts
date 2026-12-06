import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { Projet, ProjetResume, Statut } from './models';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private readonly http = inject(HttpClient);

  // --- prestataire ---
  projets(): Observable<ProjetResume[]> {
    return this.http.get<ProjetResume[]>('/api/projets');
  }
  projet(id: number): Observable<Projet> {
    return this.http.get<Projet>(`/api/projets/${id}`);
  }
  creerProjet(nom: string, clientNom: string, description: string, points: string[]): Observable<Projet> {
    return this.http.post<Projet>('/api/projets', { nom, clientNom, description, points });
  }
  ajouterPoint(id: number, titre: string, description: string): Observable<Projet> {
    return this.http.post<Projet>(`/api/projets/${id}/points`, { titre, description });
  }
  remettre(id: number, pointId: number): Observable<Projet> {
    return this.http.post<Projet>(`/api/projets/${id}/points/${pointId}/remettre`, {});
  }

  // --- client (par jeton) ---
  recette(token: string): Observable<Projet> {
    return this.http.get<Projet>(`/api/recette/${token}`);
  }
  decider(token: string, pointId: number, statut: Statut, commentaire: string, capture: File | null): Observable<Projet> {
    const body = new FormData();
    body.append('statut', statut);
    body.append('commentaire', commentaire);
    if (capture) body.append('capture', capture);
    return this.http.post<Projet>(`/api/recette/${token}/points/${pointId}/decision`, body);
  }
}
