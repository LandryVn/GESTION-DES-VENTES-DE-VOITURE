package models;

import java.sql.Date;

public class Achat {
    private String numAchat;
    private String idcli;
    private String[] idvoit;
    private int[] qte;
    private Date date;

    public Achat(String numAchat, String idcli, String[] idvoit, int[] qte, Date date) {
        this.numAchat = numAchat;
        this.idcli = idcli;
        this.idvoit = idvoit;
        this.qte = qte;
        this.date = date;
    }

    public String getNumAchat() {
        return numAchat;
    }

    public void setNumAchat(String numAchat) {
        this.numAchat = numAchat;
    }

    public String getIdcli() {
        return idcli;
    }

    public void setIdcli(String idcli) {
        this.idcli = idcli;
    }

    public String[] getIdvoit() {
        return idvoit;
    }

    public void setIdvoit(String[] idvoit) {
        this.idvoit = idvoit;
    }

    public int[] getQte() {
        return qte;
    }

    public void setQte(int[] qte) {
        this.qte = qte;
    }

    public Date getDate() {
        return date;
    }

    public void setDate(Date date) {
        this.date = date;
    }

    public String getIdClient() {
    return idcli;
}


     public String[] getIdVoitures() {
        return idvoit;
    }

    public int[] getQuantites() {
        return qte;
    }

     public void setIdClient(String id) {
        this.idcli= id; 
    }

     public void setIdVoitures(String[] idVoitures) {
        this.idvoit = idVoitures;
    }
   public void setQuantites(int[] quantites) {
        this.qte = quantites;
    }
}
