package utils;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import models.Facture;
import models.LigneFacture;

import java.io.FileOutputStream;

public class FacturePDFGenerator {

    public static void genererFacturePDF(Facture facture, String chemin) {
        try {
            Document document = new Document();
            PdfWriter.getInstance(document, new FileOutputStream(chemin));
            document.open();

            
            Font titreFont = new Font(Font.FontFamily.HELVETICA, 18, Font.BOLD);
            Paragraph titre = new Paragraph("Facture " + facture.getNumFacture(), titreFont);
            titre.setAlignment(Element.ALIGN_CENTER);
            document.add(titre);
            document.add(new Paragraph(" ")); // espace

            
            document.add(new Paragraph("Client : " + facture.getClient().getNom()));
            document.add(new Paragraph("Email : " + facture.getClient().getMail()));
            document.add(new Paragraph("Date : " + facture.getDate().toString()));
            document.add(new Paragraph(" "));

            
            PdfPTable table = new PdfPTable(4);
            table.addCell("Désignation");
            table.addCell("Quantité");
            table.addCell("Prix Unitaire");
            table.addCell("Total");

            double total = 0;
            for (LigneFacture ligne : facture.getLignes()) {
                table.addCell(ligne.getDesignation());
                table.addCell(String.valueOf(ligne.getQuantite()));
                table.addCell(String.format("%.2f", ligne.getPrixUnitaire()));
                double sousTotal = ligne.getQuantite() * ligne.getPrixUnitaire();
                table.addCell(String.format("%.2f", sousTotal));
                total += sousTotal;
            }

            document.add(table);
            document.add(new Paragraph(" "));
            document.add(new Paragraph("Total : " + String.format("%.2f Ar", total)));

            document.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
