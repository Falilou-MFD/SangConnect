package com.sangconnect.service;

import com.sangconnect.entity.Donation;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.time.format.DateTimeFormatter;

@Service
public class DonationPdfService {

    public byte[] generate(Donation d) {
        try (PDDocument doc = new PDDocument()) {
            PDPage page = new PDPage(PDRectangle.A4);
            doc.addPage(page);

            try (PDPageContentStream cs = new PDPageContentStream(doc, page)) {
                float margin = 50;
                float y = page.getMediaBox().getHeight() - margin;
                float lineHeight = 20;

                y = writeTitle(cs, margin, y, "SangConnect - Résultats de don");
                y -= lineHeight;

                y = writeLine(cs, margin, y, "Donneur : " + d.getDonor().getName()
                        + "  (N° " + d.getDonor().getDonorNumber() + ")", lineHeight);
                y = writeLine(cs, margin, y, "Groupe sanguin : " + d.getDonor().getBloodGroup().getLabel(), lineHeight);
                y = writeLine(cs, margin, y, "Date du don : "
                        + d.getDonationDate().format(DateTimeFormatter.ofPattern("dd/MM/yyyy")), lineHeight);
                y = writeLine(cs, margin, y, "Statut : " + d.getStatus(), lineHeight);
                y -= lineHeight;

                y = writeTitle(cs, margin, y, "Résultats des tests");
                y -= 4;
                y = writeLine(cs, margin, y, "GsRH (groupe sanguin / rhésus) : " + d.getDonor().getBloodGroup().getLabel(), lineHeight);
                y = writeLine(cs, margin, y, "Hémoglobine : "
                        + (d.getHemoglobin() != null ? d.getHemoglobin() + " g/dL" : "-"), lineHeight);
                y = writeLine(cs, margin, y, "Tension artérielle : "
                        + (d.getTensionArterielle() != null ? d.getTensionArterielle() : "-"), lineHeight);
                y = writeLine(cs, margin, y, "Hépatites : "
                        + (d.getHepatitesResult() != null ? d.getHepatitesResult() : "-"), lineHeight);
                y = writeLine(cs, margin, y, "VIH : "
                        + (d.getVihResult() != null ? d.getVihResult() : "-"), lineHeight);
                y -= lineHeight;

                if (d.getBank() != null) {
                    y = writeTitle(cs, margin, y, "Centre où le don a été effectué");
                    y -= 4;
                    y = writeLine(cs, margin, y, d.getBank().getName(), lineHeight);
                    y = writeLine(cs, margin, y, d.getBank().getZone(), lineHeight);
                    y = writeLine(cs, margin, y, "Téléphone : " + d.getBank().getPhone(), lineHeight);
                    y = writeLine(cs, margin, y, "Horaires : " + d.getBank().getHours(), lineHeight);
                }

                if (d.getNotes() != null && !d.getNotes().isBlank()) {
                    y -= lineHeight;
                    writeLine(cs, margin, y, "Note : " + d.getNotes(), lineHeight);
                }
            }

            ByteArrayOutputStream out = new ByteArrayOutputStream();
            doc.save(out);
            return out.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("Impossible de générer le PDF", e);
        }
    }

    private float writeTitle(PDPageContentStream cs, float x, float y, String text) throws IOException {
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA_BOLD, 14);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
        return y;
    }

    private float writeLine(PDPageContentStream cs, float x, float y, String text, float lineHeight) throws IOException {
        cs.beginText();
        cs.setFont(PDType1Font.HELVETICA, 11);
        cs.newLineAtOffset(x, y);
        cs.showText(text);
        cs.endText();
        return y - lineHeight;
    }
}
