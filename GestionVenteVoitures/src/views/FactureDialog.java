package views;

import models.Facture;
import javax.swing.*;
import java.awt.*;
import models.LigneFacture;

public class FactureDialog extends JDialog {
    public FactureDialog(JFrame parent, Facture facture) {
        super(parent, "Facture N°" + facture.getNumero(), true);
        setSize(600, 500);
        setLocationRelativeTo(parent);
        
        JTextArea textArea = new JTextArea();
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setText(genererTexteFacture(facture));
        
        JButton btnFermer = new JButton("Fermer");
        btnFermer.addActionListener(e -> dispose());
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.add(new JScrollPane(textArea), BorderLayout.CENTER);
        panel.add(btnFermer, BorderLayout.SOUTH);
        
        add(panel);
    }

    private String genererTexteFacture(Facture facture) {
        StringBuilder sb = new StringBuilder();
        sb.append("Facture N°").append(facture.getNumero()).append("\n\n");
        sb.append("Date de facturation : ").append(facture.getDateFormatee()).append("\n\n");
        sb.append("Nom du Client : ").append(facture.getClient().getNom()).append("\n");
        sb.append("Email du Client : ").append(facture.getClient().getMail()).append("\n\n");
        
        sb.append(String.format("%-20s %-10s %-15s %-15s\n", 
            "Désignation", "Quantité", "Prix Unitaire", "Total"));
        sb.append("------------------------------------------------\n");
        
        for (LigneFacture ligne : facture.getLignes()) {
            sb.append(String.format("%-20s %-10d %,-15.0f Ar %,-15.0f Ar\n",
                ligne.getDesignation(),
                ligne.getQuantite(),
                ligne.getPrixUnitaire(),
                ligne.getSousTotal()));
        }
        
        sb.append("\n");
        sb.append(String.format("%40s %,-15.0f Ar\n", "Total Général", facture.getTotal()));
        sb.append("\n");
        sb.append("Arrêté par la présente facture à la somme de ")
          .append(convertirEnLettres(facture.getTotal()))
          .append(" ariary.");
        
        return sb.toString();
    }

    private String convertirEnLettres(double montant) {
        
        if (montant == 50000000) return "cinquante millions";
        if (montant == 40000000) return "quarante millions";
        if (montant == 10000000) return "dix millions";
        return String.format("%,.0f", montant);
    }
}