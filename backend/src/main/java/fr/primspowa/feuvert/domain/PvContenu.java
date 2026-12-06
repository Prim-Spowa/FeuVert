package fr.primspowa.feuvert.domain;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HexFormat;
import java.util.List;

/** Contenu du procès-verbal, indépendant du format PDF. */
public record PvContenu(long projetId, String projetNom, String clientNom, LocalDateTime clotureLe, List<PvLigne> lignes) {
    private static final DateTimeFormatter JOUR = DateTimeFormatter.ofPattern("yyyyMMdd");

    /** Numéro lisible : PV-AAAAMMJJ-000012. */
    public String numero() {
        return "PV-" + clotureLe.format(JOUR) + "-" + String.format("%06d", projetId);
    }

    /**
     * Empreinte SHA-256 du contenu : elle figure sur le PDF et permet de vérifier plus tard
     * que les décisions enregistrées n'ont pas été modifiées après l'émission.
     */
    public String empreinte() {
        StringBuilder sb = new StringBuilder();
        sb.append(numero()).append('|').append(projetNom).append('|').append(clientNom).append('|').append(clotureLe);
        for (PvLigne l : lignes) {
            sb.append('\n').append(l.numero()).append('|').append(l.titre()).append('|').append(l.statut())
              .append('|').append(l.commentaire() == null ? "" : l.commentaire()).append('|').append(l.decideLe());
        }
        try {
            byte[] h = MessageDigest.getInstance("SHA-256").digest(sb.toString().getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
