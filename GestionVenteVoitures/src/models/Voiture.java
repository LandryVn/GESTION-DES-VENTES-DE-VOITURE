package models;

public class Voiture {
    private String idvoit;
    private String design;
    private int prix;
    private int nombre;

    public Voiture(String idvoit, String design, int prix, int nombre) {
        this.idvoit = idvoit;
        this.design = design;
        this.prix = prix;
        this.nombre = nombre;
    }

    public String getIdvoit() {
        return idvoit;
    }

    public void setIdvoit(String idvoit) {
        this.idvoit = idvoit;
    }

    public String getDesign() {
        return design;
    }

    public void setDesign(String design) {
        this.design = design;
    }

    public int getPrix() {
        return prix;
    }

    public void setPrix(int prix) {
        this.prix = prix;
    }

    public int getNombre() {
        return nombre;
    }

    public void setNombre(int nombre) {
        this.nombre = nombre;
    }

     public String getId() {
        return idvoit;
    }

    @Override
    public String toString() {
        return design;
    }

public String getDesignation() {
    return design;
}


   
}
