package fr.primspowa.feuvert.domain;

import java.time.LocalDateTime;

/** Une ligne du procès-verbal : un point de recette et la décision du client. */
public record PvLigne(int numero, String titre, Statut statut, String commentaire, LocalDateTime decideLe) {
}
