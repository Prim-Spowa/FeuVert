package fr.primspowa.feuvert.domain;

/**
 * Valide une capture d'écran envoyée par le client : taille, et type réel du fichier
 * d'après ses premiers octets (on ne se fie pas au type annoncé par le navigateur).
 */
public final class CaptureValidator {
    public static final int TAILLE_MAX = 2 * 1024 * 1024;

    private CaptureValidator() {
    }

    /** @return le type MIME détecté ("image/png" ou "image/jpeg"), ou {@code null} si le fichier est refusé. */
    public static String typeDetecte(byte[] data) {
        if (data == null || data.length < 4) {
            return null;
        }
        if ((data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') {
            return "image/png";
        }
        if ((data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) {
            return "image/jpeg";
        }
        return null;
    }

    /** @return un message d'erreur, ou {@code null} si la capture est acceptable. */
    public static String verifier(byte[] data) {
        if (data == null || data.length == 0) {
            return null; // la capture est facultative
        }
        if (data.length > TAILLE_MAX) {
            return "Capture trop lourde (2 Mo maximum)";
        }
        if (typeDetecte(data) == null) {
            return "Capture refusée : seuls les formats PNG et JPEG sont acceptés";
        }
        return null;
    }
}
