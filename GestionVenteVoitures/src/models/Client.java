package models;

public class Client {
    private String idcli;
    private String nom;
    private String mail;

    public Client(String idcli, String nom, String mail) {
        this.idcli = idcli;
        this.nom = nom;
        this.mail = mail;
    }
    
    
    public String getId() {
        return idcli;
    }

    @Override
    public String toString() {
        return nom;
    }
   
    public String getIdcli() {
        return idcli;
    }

    public void setIdcli(String idcli) {
        this.idcli = idcli;
    }

    
    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

   
    public String getMail() {
        return mail;
    }

    public void setMail(String mail) {
        this.mail = mail;
    }

   

    

   


}
