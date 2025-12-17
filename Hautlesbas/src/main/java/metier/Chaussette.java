package metier;

/**
 * Classe représentant une paire de chaussettes
 *
 */
public class Chaussette {
    private int identifiant;
    private String couleur;
    private String taille;
    private String typeTissu;
    private double prix;



    /**
     * Constructeur d'une chaussette
     * @param identifiant Identifiant unique
     * @param couleur Couleur de la chaussette
     * @param taille Taille
     * @param typeTissu Type de tissu (coton, laine, etc.)
     * @param prix Prix
     */
    public Chaussette(int identifiant, String couleur, String taille, String typeTissu, double prix) {
        this.identifiant = identifiant;
        this.couleur = couleur;
        this.taille = taille;
        this.typeTissu = typeTissu;
        this.prix = prix;
    }
    // Les Getters et Setters
    public int getIdentifiant() { return identifiant; }

    public double getPrix() { return prix; }
    public String getCouleur() {
        return couleur;
    }

    public String getTaille() {
        return taille;
    }

    public String getTypeTissu() {
        return typeTissu;
    }

    public void setIdentifiant(int identifiant) {
        this.identifiant = identifiant;
    }

    public void setCouleur(String couleur) {
        this.couleur = couleur;
    }

    public void setTaille(String taille) {
        this.taille = taille;
    }

    public void setTypeTissu(String typeTissu) {
        this.typeTissu = typeTissu;
    }

    public void setPrix(double prix) {
        this.prix = prix;
    }


}
