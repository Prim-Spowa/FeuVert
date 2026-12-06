package fr.primspowa.feuvert.service;

import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.BaseFont;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import fr.primspowa.feuvert.domain.PvContenu;
import fr.primspowa.feuvert.domain.PvLigne;
import fr.primspowa.feuvert.domain.Statut;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Génère le procès-verbal de recette au format PDF (police standard, accents Windows-1252). */
public final class PvPdf {
    private static final DateTimeFormatter DATE_HEURE =
            DateTimeFormatter.ofPattern("d MMMM yyyy 'à' HH:mm", Locale.FRENCH);

    private PvPdf() {
    }

    private static Font police(float taille, int style) {
        return FontFactory.getFont(FontFactory.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED, taille, style);
    }

    public static byte[] generer(PvContenu pv) {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document doc = new Document(PageSize.A4, 50, 50, 50, 50);
        try {
            PdfWriter.getInstance(doc, out);
            doc.addTitle("Procès-verbal de recette " + pv.numero());
            doc.open();

            Paragraph titre = new Paragraph("PROCÈS-VERBAL DE RECETTE", police(20, Font.BOLD));
            titre.setAlignment(Element.ALIGN_CENTER);
            doc.add(titre);
            Paragraph numero = new Paragraph(pv.numero(), police(11, Font.NORMAL));
            numero.setAlignment(Element.ALIGN_CENTER);
            numero.setSpacingAfter(18);
            doc.add(numero);

            doc.add(new Paragraph("Projet : " + pv.projetNom(), police(12, Font.BOLD)));
            doc.add(new Paragraph("Client : " + pv.clientNom(), police(12, Font.NORMAL)));
            Paragraph date = new Paragraph("Date de la recette : " + pv.clotureLe().format(DATE_HEURE), police(12, Font.NORMAL));
            date.setSpacingAfter(14);
            doc.add(date);

            Paragraph intro = new Paragraph(
                    "Le client déclare avoir vérifié chacun des points ci-dessous et les avoir acceptés. "
                            + "La livraison est donc réceptionnée à la date indiquée.", police(11, Font.NORMAL));
            intro.setSpacingAfter(12);
            doc.add(intro);

            PdfPTable table = new PdfPTable(new float[]{0.6f, 3.2f, 1.4f, 3f});
            table.setWidthPercentage(100);
            for (String h : new String[]{"N°", "Point vérifié", "Décision", "Commentaire"}) {
                PdfPCell c = new PdfPCell(new Phrase(h, police(10, Font.BOLD)));
                c.setPadding(5);
                table.addCell(c);
            }
            for (PvLigne l : pv.lignes()) {
                table.addCell(cellule(String.valueOf(l.numero())));
                table.addCell(cellule(l.titre()));
                table.addCell(cellule(libelle(l.statut()) + (l.decideLe() == null ? "" : "\n" + l.decideLe().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")))));
                table.addCell(cellule(l.commentaire() == null ? "" : l.commentaire()));
            }
            doc.add(table);

            Paragraph integrite = new Paragraph(
                    "Accepté en ligne par le client. Empreinte d'intégrité (SHA-256) : " + pv.empreinte(), police(8, Font.NORMAL));
            integrite.setSpacingBefore(18);
            doc.add(integrite);
        } catch (DocumentException e) {
            throw new IllegalStateException("Génération du PDF impossible", e);
        } finally {
            doc.close();
        }
        return out.toByteArray();
    }

    private static PdfPCell cellule(String texte) {
        PdfPCell c = new PdfPCell(new Phrase(texte, police(10, Font.NORMAL)));
        c.setPadding(5);
        return c;
    }

    static String libelle(Statut s) {
        return switch (s) {
            case ACCEPTE -> "Accepté";
            case REFUSE -> "Refusé";
            case A_VALIDER -> "À valider";
        };
    }

    /** Pour les tests : date de recette formatée comme dans le PDF. */
    static String formatDate(LocalDateTime d) {
        return d.format(DATE_HEURE);
    }
}
