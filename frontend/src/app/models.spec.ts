import { describe, expect, it } from 'vitest';
import { Point, progression, statutLabel, verifierDecision } from './models';

const pt = (statut: Point['statut']): Point => ({
  id: 1, ordre: 1, titre: 't', description: null, statut, commentaire: null, aCapture: false, decideLe: null,
});

describe('progression', () => {
  it('compte les points acceptés', () => {
    expect(progression([pt('ACCEPTE'), pt('REFUSE'), pt('A_VALIDER'), pt('ACCEPTE')])).toEqual({ acceptes: 2, total: 4, pourcent: 50 });
  });
  it('vaut 0 sans point', () => {
    expect(progression([]).pourcent).toBe(0);
  });
});

describe('verifierDecision', () => {
  const png = new File([new Uint8Array(10)], 'c.png', { type: 'image/png' });
  it('exige un commentaire pour refuser', () => {
    expect(verifierDecision('REFUSE', '   ', null)).toContain('Expliquez');
  });
  it('accepte un refus expliqué', () => {
    expect(verifierDecision('REFUSE', 'Le bouton ne répond pas', png)).toBeNull();
  });
  it("accepte une acceptation sans commentaire", () => {
    expect(verifierDecision('ACCEPTE', '', null)).toBeNull();
  });
  it('refuse une capture qui n\'est pas une image PNG ou JPEG', () => {
    const pdf = new File(['x'], 'c.pdf', { type: 'application/pdf' });
    expect(verifierDecision('REFUSE', 'Bug', pdf)).toContain('PNG ou JPEG');
  });
  it('refuse une capture trop lourde', () => {
    const gros = new File([new Uint8Array(2 * 1024 * 1024 + 1)], 'c.png', { type: 'image/png' });
    expect(verifierDecision('REFUSE', 'Bug', gros)).toContain('trop lourde');
  });
});

describe('statutLabel', () => {
  it('traduit les statuts', () => {
    expect(statutLabel('A_VALIDER')).toBe('À valider');
    expect(statutLabel('ACCEPTE')).toBe('Accepté');
    expect(statutLabel('REFUSE')).toBe('Refusé');
  });
});
