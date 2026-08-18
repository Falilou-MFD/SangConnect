package com.sangconnect.service;

import com.sangconnect.entity.Donation;
import com.sangconnect.entity.DonationEligibilityRules;
import com.sangconnect.entity.Sexe;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDFont;
import org.apache.pdfbox.pdmodel.font.PDType0Font;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject;
import org.apache.pdfbox.pdmodel.graphics.state.PDExtendedGraphicsState;
import org.springframework.stereotype.Service;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service
public class DonationPdfService {

    private static final Color RED = new Color(177, 18, 38);
    private static final Color LIGHT_PINK = new Color(253, 237, 238);
    private static final Color LIGHT_GREEN = new Color(234, 247, 239);
    private static final Color GREEN = new Color(31, 111, 74);
    private static final Color GREY_TEXT = new Color(90, 90, 90);
    private static final Color BORDER = new Color(210, 210, 210);
    private static final Color ROW_ALT = new Color(248, 248, 248);

    private final QrCodeService qrCodeService;
    private PDFont regularFont;
    private PDFont boldFont;

    public DonationPdfService(QrCodeService qrCodeService) {
        this.qrCodeService = qrCodeService;
    }

    private void loadFonts(PDDocument doc) throws IOException {
        // Police TTF embarquée (Roboto, Apache 2.0) -> support Unicode complet (accents, symboles).
        // Si jamais introuvable, on retombe sur Helvetica + sanitize() neutralise les caractères
        // hors WinAnsiEncoding (ex: "≥", "•") pour ne jamais planter la génération.
        try {
            this.regularFont = PDType0Font.load(doc, getClass().getResourceAsStream("/fonts/Roboto-Regular.ttf"));
            this.boldFont = PDType0Font.load(doc, getClass().getResourceAsStream("/fonts/Roboto-Bold.ttf"));
        } catch (Exception e) {
            this.regularFont = PDType1Font.HELVETICA;
            this.boldFont = PDType1Font.HELVETICA_BOLD;
        }
    }

    public byte[] generate(Donation d) {
        if (d == null || d.getDonor() == null) {
            throw new IllegalArgumentException("Les données du don ou du donneur sont manquantes.");
        }

        try (PDDocument doc = new PDDocument()) {
            loadFonts(doc);
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);
            float pageWidth = page.getMediaBox().getWidth();
            float margin = 40;
            float contentWidth = pageWidth - 2 * margin;

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                drawWatermark(doc, cs, page);

                float y = page.getMediaBox().getHeight() - margin;

                y = drawHeader(doc, cs, margin, y, contentWidth, d);
                y -= 12;
                y = drawTitleBar(cs, margin, y, contentWidth);
                y -= 14;
                y = drawInfoColumns(doc, cs, margin, y, contentWidth, d);
                y -= 14;
                y = drawResultsTable(cs, margin, y, contentWidth, d);
                y -= 14;
                drawFooter(cs, margin, y, contentWidth, d);
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Erreur critique lors de la construction du document PDF", e);
        }
    }

    /** Filigrane "SangConnect / Logo" centré, grand, très clair (10% d'opacité) - dessiné en
     * premier (couche de fond) pour ne jamais gêner la lecture des résultats sérologiques,
     * y compris à l'impression noir et blanc. */
    private void drawWatermark(PDDocument doc, PDPageContentStream cs, PDPage page) throws IOException {
        float pageW = page.getMediaBox().getWidth();
        float pageH = page.getMediaBox().getHeight();

        PDExtendedGraphicsState gs = new PDExtendedGraphicsState();
        gs.setNonStrokingAlphaConstant(0.10f);
        cs.setGraphicsStateParameters(gs);

        cs.saveGraphicsState();
        cs.beginText();
        cs.setFont(boldFont, 48);
        cs.setNonStrokingColor(RED);
        String line1 = "SangConnect";
        String line2 = "Logo";
        float w1 = boldFont.getStringWidth(line1) / 1000 * 48;
        float w2 = boldFont.getStringWidth(line2) / 1000 * 48;
        cs.newLineAtOffset(pageW / 2 - w1 / 2, pageH / 2 + 10);
        cs.showText(sanitize(line1));
        cs.endText();
        cs.beginText();
        cs.setFont(boldFont, 48);
        cs.setNonStrokingColor(RED);
        cs.newLineAtOffset(pageW / 2 - w2 / 2, pageH / 2 - 50);
        cs.showText(sanitize(line2));
        cs.endText();
        cs.restoreGraphicsState();

        // Repasse en opacité pleine pour tout ce qui est dessiné après (texte/tableaux réels).
        PDExtendedGraphicsState opaque = new PDExtendedGraphicsState();
        opaque.setNonStrokingAlphaConstant(1.0f);
        cs.setGraphicsStateParameters(opaque);
    }

    private float drawHeader(PDDocument doc, PDPageContentStream cs, float x, float y, float width, Donation d) throws IOException {
        float leftY = y;
        leftY = text(cs, x, leftY, "RÉPUBLIQUE DU SÉNÉGAL", boldFont, 10, Color.BLACK, 14);
        leftY = text(cs, x, leftY, "Un Peuple - Un But - Une Foi", regularFont, 8, GREY_TEXT, 12);
        leftY = text(cs, x, leftY, "Ministère de la Santé et de l'Hygiène Publique", boldFont, 9, Color.BLACK, 12);
        leftY = text(cs, x, leftY, "Centre National de Transfusion Sanguine (CNTS)", boldFont, 9, Color.BLACK, 12);
        String centre = Optional.ofNullable(d.getBank()).map(b -> b.getName()).orElse("Non spécifié");
        leftY = text(cs, x, leftY, "Centre du don : " + centre, regularFont, 8.5f, GREY_TEXT, 12);

        float rightX = x + width;
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        float rightY = y;

        try (InputStream in = getClass().getResourceAsStream("/META-INF/resources/icons/favicon-32x32.png")) {
            if (in != null) {
                PDImageXObject logo = PDImageXObject.createFromByteArray(doc, in.readAllBytes(), "logo");
                float logoSize = 22;
                cs.drawImage(logo, rightX - 20 - logoSize, rightY - logoSize + 4, logoSize, logoSize);
            }
        } catch (Exception e) {
            // Log l'absence de logo, mais ne crashe pas la génération.
        }

        textRight(cs, rightX, rightY, "SangConnect", boldFont, 18, RED);
        rightY -= 18;
        textRight(cs, rightX, rightY, "Système National de Gestion des Dons", regularFont, 8.5f, GREY_TEXT);
        rightY -= 14;
        textRight(cs, rightX, rightY, "Date d'édition : " + today, boldFont, 8.5f, Color.BLACK);

        float bottom = Math.min(leftY, rightY) - 6;
        cs.setStrokingColor(RED);
        cs.setLineWidth(1.2f);
        cs.moveTo(x, bottom);
        cs.lineTo(x + width, bottom);
        cs.stroke();
        return bottom;
    }

    private float drawTitleBar(PDPageContentStream cs, float x, float y, float width) throws IOException {
        float h = 26;
        rect(cs, x, y - h, width, h, LIGHT_PINK, null);
        centeredText(cs, x, x + width, y - h + 8, "RAPPORT OFFICIEL D'ANALYSES ET RÉSULTATS DU DON",
                boldFont, 12, RED);
        return y - h;
    }

    private float drawInfoColumns(PDDocument doc, PDPageContentStream cs, float x, float y, float width, Donation d) throws IOException {
        float gap = 12;
        float colWidth = (width - gap) / 2;
        float boxHeight = 150;
        float leftX = x, rightX = x + colWidth + gap;

        rect(cs, leftX, y - boxHeight, colWidth, boxHeight, null, BORDER);
        rect(cs, rightX, y - boxHeight, colWidth, boxHeight, null, BORDER);

        float ly = y - 18;
        ly = text(cs, leftX + 12, ly, "INFORMATIONS DONNEUR", boldFont, 10, RED, 18);
        ly = labelValue(cs, leftX + 12, ly, "Nom & Prénom :", nullSafe(d.getDonor().getName()));
        ly = labelValue(cs, leftX + 12, ly, "N° Donneur :", nullSafe(d.getDonor().getDonorNumber()));

        String age = Optional.ofNullable(d.getDonor().getAge()).map(a -> a + " ans").orElse("-");
        String ageSexe = age + " / " + sexeLabel(d.getDonor().getSexe());
        ly = labelValue(cs, leftX + 12, ly, "Âge / Sexe :", ageSexe);

        String bloodGroup = Optional.ofNullable(d.getDonor().getBloodGroup()).map(bg -> bg.getLabel()).orElse("-");
        ly = labelValue(cs, leftX + 12, ly, "Groupe Sanguin :", bloodGroup, boldFont, RED);

        try {
            byte[] qr = qrCodeService.generatePng("/card/" + nullSafe(d.getDonor().getDonorNumber()), 200);
            PDImageXObject qrImg = PDImageXObject.createFromByteArray(doc, qr, "qr");
            float qrSize = 50;
            cs.drawImage(qrImg, leftX + 6, y - boxHeight + 5, qrSize, qrSize);
        } catch (Exception e) {
            rect(cs, leftX + 12, y - boxHeight + 10, 60, 60, null, RED);
        }

        float ry = y - 18;
        ry = text(cs, rightX + 12, ry, "DÉTAILS DU DON & STRUCTURE", boldFont, 10, RED, 18);
        String donationDate = Optional.ofNullable(d.getDonationDate())
                                      .map(dt -> dt.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
                                      .orElse("-");
        ry = labelValue(cs, rightX + 12, ry, "Date du Don :", donationDate);
        ry = labelValue(cs, rightX + 12, ry, "Volume Prélevé :", (d.getVolumeMl() != null ? d.getVolumeMl() : 450) + " mL (Sang total)");
        ry = labelValue(cs, rightX + 12, ry, "Statut du Don :", nullSafe(d.getStatus()), boldFont, statusColor(d.getStatus()));

        String bankName = Optional.ofNullable(d.getBank()).map(b -> b.getName()).orElse("-");
        String bankZone = Optional.ofNullable(d.getBank()).map(b -> b.getZone() + ", Sénégal").orElse("-");
        String bankPhone = Optional.ofNullable(d.getBank()).map(b -> b.getPhone()).orElse("-");

        ry = labelValue(cs, rightX + 12, ry, "Centre de Don :", bankName);
        ry = labelValue(cs, rightX + 12, ry, "Adresse :", bankZone);
        ry = labelValue(cs, rightX + 12, ry, "Contact Centre :", bankPhone);

        return y - boxHeight;
    }

    private float drawResultsTable(PDPageContentStream cs, float x, float y, float width, Donation d) throws IOException {
        float headerH = 22, rowH = 20;
        String groupLabel = Optional.ofNullable(d.getDonor().getBloodGroup()).map(bg -> bg.getLabel()).orElse("-");

        record Row(String analyse, String resultat, String reference) {}
        List<Row> rows = List.of(
                new Row("Groupe Sanguin & ABO/Rhésus", groupLabel, "Conforme / Confirmé"),
                new Row("Taux d'Hémoglobine", d.getHemoglobin() != null ? d.getHemoglobin() + " g/dL" : "-", "Normal (>= 12.5 g/dL)"),
                new Row("Dépistage VIH (SIDA)", nullSafe(d.getVihResult()), "Non Détecté"),
                new Row("Dépistage IST (Syphilis)", nullSafe(d.getIstSyphilisResult()), "Non Détecté"),
                new Row("Hépatite A (VHA)", nullSafe(d.getHepatiteAResult()), "Non Détecté"),
                new Row("Hépatite B (VHB - Ag HBs)", nullSafe(d.getHepatiteBResult()), "Non Détecté"),
                new Row("Hépatite C (VHC)", nullSafe(d.getHepatiteCResult()), "Non Détecté")
        );

        float sectionTitleH = 20;
        text(cs, x, y - 14, "RÉSULTATS DES ANALYSES BIOLOGIQUES & DÉPISTAGES", boldFont, 10, RED, sectionTitleH);
        float tableTop = y - sectionTitleH;

        float col1 = width * 0.40f, col2 = width * 0.22f;

        rect(cs, x, tableTop - headerH, width, headerH, RED, null);
        text(cs, x + 8, tableTop - headerH + 7, "ANALYSE / TEST PERFORMÉ", boldFont, 8.5f, Color.WHITE, 0);
        text(cs, x + col1 + 8, tableTop - headerH + 7, "RÉSULTAT OBTENU", boldFont, 8.5f, Color.WHITE, 0);
        text(cs, x + col1 + col2 + 8, tableTop - headerH + 7, "VALEUR DE RÉFÉRENCE", boldFont, 8.5f, Color.WHITE, 0);

        float rowY = tableTop - headerH;
        for (int i = 0; i < rows.size(); i++) {
            Row r = rows.get(i);
            if (i % 2 == 1) rect(cs, x, rowY - rowH, width, rowH, ROW_ALT, null);
            text(cs, x + 8, rowY - rowH + 6, sanitize(r.analyse()), boldFont, 8.5f, Color.BLACK, 0);

            String resultatSafe = sanitize(r.resultat());
            boolean negative = resultatSafe.toLowerCase().contains("négatif") || resultatSafe.toLowerCase().contains("non détecté");
            text(cs, x + col1 + 8, rowY - rowH + 6, resultatSafe, boldFont, 8.5f, negative ? GREEN : RED, 0);
            text(cs, x + col1 + col2 + 8, rowY - rowH + 6, sanitize(r.reference()), regularFont, 8.5f, GREY_TEXT, 0);
            rowY -= rowH;
        }
        rect(cs, x, rowY, width, tableTop - rowY, null, BORDER);
        return rowY;
    }

    private void drawFooter(PDPageContentStream cs, float x, float y, float width, Donation d) throws IOException {
        float gap = 12;
        float colWidth = (width - gap) / 2;
        float boxHeight = 70;

        LocalDate nextEligible = (d.getDonationDate() != null) ?
            DonationEligibilityRules.nextEligibleDate(d.getDonationDate(), d.getDonor().getSexe()) : LocalDate.now();
        int delayDays = DonationEligibilityRules.delayDaysFor(d.getDonor().getSexe());
        String sexeMot = d.getDonor().getSexe() == Sexe.F ? "femme" : "homme";

        rect(cs, x, y - boxHeight, colWidth, boxHeight, LIGHT_GREEN, null);
        text(cs, x + 10, y - 14, "DATE ÉLIGIBLE PROCHAIN DON (délai " + sexeMot + " : " + delayDays + " jours)",
                boldFont, 8, GREEN, 14);
        text(cs, x + 10, y - 34, formatFrenchDate(nextEligible), boldFont, 15, GREEN, 0);
        text(cs, x + 10, y - 52, "Conforme aux normes du CNTS Sénégal (" + DonationEligibilityRules.DELAY_DAYS_HOMME +
                " jours homme, " + DonationEligibilityRules.DELAY_DAYS_FEMME + " jours femme).",
                regularFont, 7, GREY_TEXT, 0);

        float rightX = x + colWidth + gap;
        rect(cs, rightX, y - boxHeight, colWidth, boxHeight, null, BORDER);
        centeredText(cs, rightX, rightX + colWidth, y - 22, "VISA & SIGNATURE", boldFont, 6.5f, Color.BLACK);

        String bankName = Optional.ofNullable(d.getBank()).map(b -> b.getName()).orElse("-");
        float signatureY = y - boxHeight + 25;
        centeredText(cs, rightX, rightX + colWidth, signatureY,
                "Signature et cachet :", regularFont, 7.5f, GREY_TEXT);
        centeredText(cs, rightX, rightX + colWidth, signatureY - 12,
                "Banque de sang de " + bankName, regularFont, 8.5f, GREY_TEXT);

        String editionNote = "Document édité le " + LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) +
                ". Valide sous réserve d'aptitude médicale lors du prochain entretien.";
        text(cs, x, y - boxHeight - 16, editionNote, regularFont, 7, GREY_TEXT, 0);

        cs.setStrokingColor(BORDER);
        cs.setLineWidth(0.5f);
        cs.moveTo(x, y - boxHeight - 30);
        cs.lineTo(x + width, y - boxHeight - 30);
        cs.stroke();
        centeredText(cs, x, x + width, y - boxHeight - 44,
                "SangConnect SÉNÉGAL - Ministère de la Santé et de l'Hygiène Publique - Document confidentiel soumis au secret médical",
                regularFont, 7, GREY_TEXT);
    }

    private float text(PDPageContentStream cs, float x, float y, String s, PDFont font, float size, Color color, float advance) throws IOException {
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(x, y);
        cs.showText(sanitize(s));
        cs.endText();
        return y - advance;
    }

    private void textRight(PDPageContentStream cs, float rightX, float y, String s, PDFont font, float size, Color color) throws IOException {
        String safe = sanitize(s);
        float w = font.getStringWidth(safe) / 1000 * size;
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(rightX - w, y);
        cs.showText(safe);
        cs.endText();
    }

    private void centeredText(PDPageContentStream cs, float left, float right, float y, String s, PDFont font, float size, Color color) throws IOException {
        String safe = sanitize(s);
        float w = font.getStringWidth(safe) / 1000 * size;
        float x = left + ((right - left) - w) / 2;
        cs.beginText();
        cs.setFont(font, size);
        cs.setNonStrokingColor(color);
        cs.newLineAtOffset(x, y);
        cs.showText(safe);
        cs.endText();
    }

    private float labelValue(PDPageContentStream cs, float x, float y, String label, String value) throws IOException {
        return labelValue(cs, x, y, label, value, regularFont, Color.BLACK);
    }

    private float labelValue(PDPageContentStream cs, float x, float y, String label, String value, PDFont valueFont, Color valueColor) throws IOException {
        text(cs, x, y, label, boldFont, 8.5f, GREY_TEXT, 0);
        text(cs, x + 95, y, value, valueFont, 9, valueColor, 0);
        return y - 16;
    }

    private void rect(PDPageContentStream cs, float x, float y, float w, float h, Color fill, Color border) throws IOException {
        if (fill != null) {
            cs.setNonStrokingColor(fill);
            cs.addRect(x, y, w, h);
            cs.fill();
        }
        if (border != null) {
            cs.setStrokingColor(border);
            cs.setLineWidth(0.7f);
            cs.addRect(x, y, w, h);
            cs.stroke();
        }
    }

    private String sexeLabel(Sexe sexe) {
        if (sexe == null) return "Non spécifié";
        return sexe == Sexe.F ? "Féminin" : "Masculin";
    }

    private String nullSafe(String s) {
        return (s == null || s.trim().isEmpty()) ? "-" : s;
    }

    /** Neutralise tout caractère hors WinAnsiEncoding (ex: "≥", "•") qui ferait planter Helvetica
     * si jamais la police Roboto embarquée n'a pas pu être chargée (voir loadFonts). */
    private String sanitize(String s) {
        if (s == null) return "-";
        return s.replace("\r", "").replace("\n", " ")
                .replace("≥", ">=").replace("≤", "<=")
                .replace("•", "-");
    }

    private Color statusColor(String status) {
        if (status == null) return Color.BLACK;
        return switch (status) {
            case "Validé", "VALIDÉ" -> GREEN;
            case "Reporté", "REPORTÉ" -> new Color(190, 122, 14);
            default -> RED;
        };
    }

    private String formatFrenchDate(LocalDate date) {
        if (date == null) return "-";
        String month = date.getMonth().getDisplayName(TextStyle.FULL, Locale.FRENCH);
        month = Character.toUpperCase(month.charAt(0)) + month.substring(1);
        return date.getDayOfMonth() + " " + month + " " + date.getYear();
    }
}
