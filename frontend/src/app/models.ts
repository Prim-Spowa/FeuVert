export type Statut = 'A_VALIDER' | 'ACCEPTE' | 'REFUSE';

export interface Point {
  id: number;
  ordre: number;
  titre: string;
  description: string | null;
  statut: Statut;
  commentaire: string | null;
  aCapture: boolean;
  decideLe: string | null;
}

export interface Projet {
  id: number;
  nom: string;
  clientNom: string;
  description: string | null;
  statut: 'OUVERT' | 'CLOS';
  tokenClient: string | null;
  clotureLe: string | null;
  points: Point[];
}

export interface ProjetResume {
  id: number;
  nom: string;
  clientNom: string;
  statut: 'OUVERT' | 'CLOS';
  nbPoints: number;
  nbAcceptes: number;
}

export const CAPTURE_MAX = 2 * 1024 * 1024;

export function statutLabel(s: Statut): string {
  return { A_VALIDER: 'À valider', ACCEPTE: 'Accepté', REFUSE: 'Refusé' }[s];
}

/** Nombre de points acceptés et pourcentage d'avancement. */
export function progression(points: Point[]): { acceptes: number; total: number; pourcent: number } {
  const acceptes = points.filter((p) => p.statut === 'ACCEPTE').length;
  const total = points.length;
  return { acceptes, total, pourcent: total === 0 ? 0 : Math.round((acceptes / total) * 100) };
}

/** Message d'erreur si la décision n'est pas recevable (même règle que le serveur). */
export function verifierDecision(statut: Statut, commentaire: string, capture: File | null): string | null {
  if (statut === 'REFUSE' && commentaire.trim() === '') return 'Expliquez ce qui ne va pas avant de refuser.';
  if (capture && capture.size > CAPTURE_MAX) return 'La capture est trop lourde (2 Mo maximum).';
  if (capture && !['image/png', 'image/jpeg'].includes(capture.type)) return 'La capture doit être une image PNG ou JPEG.';
  return null;
}
