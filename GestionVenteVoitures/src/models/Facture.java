package models;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class Facture {
    private String numero;
    private Client client;
    private List<LigneFacture> lignes;
    private Date dateFacturation;
    private double total;

    public Facture(String numero, Client client, List<LigneFacture> lignes, Date dateFacturation) {
        this.numero = numero;
        this.client = client;
        this.lignes = lignes;
        this.dateFacturation = dateFacturation;
        this.total = calculerTotal();
    }

    private double calculerTotal() {
        return lignes.stream().mapToDouble(LigneFacture::getSousTotal).sum();
    }

    
    public String getNumero() { return numero; }
    public Client getClient() { return client; }
    public List<LigneFacture> getLignes() { return lignes; }
    public Date getDateFacturation() { return dateFacturation; }
    public double getTotal() { return total; }

    public String getDateFormatee() {
        return new SimpleDateFormat("dd MMMM yyyy").format(dateFacturation);
    }

public String getNumFacture() {
    return numero;
}

public Date getDate() {
    return dateFacturation;
}

}