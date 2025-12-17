package metier;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
/**
 * Classe représentant une vente de chaussettes
 *
 */
public class Vente {
    private int identifiant;
    private Date dateVente;
    private double total;
    private List<Chaussette> chaussettes;



    /**
     * Constructeur d'une vente
     * @param identifiant Identifiant unique de la vente
     * @param dateVente Date de la transaction
     */
    public Vente(int identifiant, Date dateVente) {
        this.identifiant = identifiant;
        this.dateVente = dateVente;
        this.chaussettes = new ArrayList<>();
    }
    /**
     * Ajoute une chaussette à la vente
     * @param c Chaussette à ajouter
     */
    public void ajouterChaussette(Chaussette c) {
        chaussettes.add(c);
    }
    /**
     * Calcule le total de la vente en additionnant le prix de toutes les chaussettes
     * @return Le montant total de la vente
     */
    public double calculerTotal() {
        total = 0;
        for (Chaussette chaussette : chaussettes) {
            total += chaussette.getPrix();
        }
        return total;
    }
    // Les GETTERS ET SETTERS

    public int getIdentifiant() { return identifiant; }
    public void setIdentifiant(int identifiant) { this.identifiant = identifiant; }

    public Date getDateVente() { return dateVente; }

    public List<Chaussette> getChaussettes() { return chaussettes; }
}