package fr.primspowa.feuvert.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class CaptureValidatorTest {
    private static final byte[] PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A};
    private static final byte[] JPEG = {(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, (byte) 0xE0, 0, 0x10};

    @Test
    void reconnaitPngEtJpegParLeursOctets() {
        assertEquals("image/png", CaptureValidator.typeDetecte(PNG));
        assertEquals("image/jpeg", CaptureValidator.typeDetecte(JPEG));
    }

    @Test
    void refuseUnScriptDeguiseEnImage() {
        byte[] html = "<script>alert(1)</script>".getBytes();
        assertNull(CaptureValidator.typeDetecte(html));
        assertNotNull(CaptureValidator.verifier(html));
    }

    @Test
    void refuseLesFichiersTropLourds() {
        byte[] gros = new byte[CaptureValidator.TAILLE_MAX + 1];
        System.arraycopy(PNG, 0, gros, 0, PNG.length);
        assertNotNull(CaptureValidator.verifier(gros));
    }

    @Test
    void lAbsenceDeCaptureEstAcceptee() {
        assertNull(CaptureValidator.verifier(null));
        assertNull(CaptureValidator.verifier(new byte[0]));
    }

    @Test
    void accepteUnPngValide() {
        assertNull(CaptureValidator.verifier(PNG));
    }
}
