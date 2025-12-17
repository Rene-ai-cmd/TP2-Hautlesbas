package presentation;
import metier.Chaussette;
import metier.ServiceInventaire;
import java.util.List;

public class ControlleurChaussette {
    private ServiceInventaire serviceInventaire;
    /**
     * Constructeur du contrôleur
     * @param serviceInventaire Service d'inventaire à utiliser
     */
    public ControlleurChaussette(ServiceInventaire serviceInventaire) {
        this.serviceInventaire = serviceInventaire;
    }
    /**
     * Ajoute une chaussette à l'inventaire
     * @param chaussette metier.Chaussette à ajouter
     */
    public Chaussette ajouterChaussette(Chaussette chaussette) {
        return serviceInventaire.ajouterChaussette(chaussette);
    }
    /**
     * Modifie une chaussette existante
     * @param id Identifiant de la chaussette à modifier
     * @param chaussette Nouvelles données de la chaussette
     */
    public void modifierChaussette(int id, Chaussette chaussette) {
        serviceInventaire.modifierChaussette(id, chaussette);
    }
    /**
     * Supprime une chaussette de l'inventaire
     * @param id Identifiant de la chaussette à supprimer
     */
    public void supprimerChaussette(int id) {
        serviceInventaire.supprimerChaussette(id);
    }
    /**
     * Retourne la liste de toutes les chaussettes
     * @return Liste complète des chaussettes
     */
    public List<Chaussette> listerChaussettes() {
        return serviceInventaire.listerChaussettes();
    }
    public List<Chaussette> rechercherParCouleur(String couleur) {
        return serviceInventaire.rechercherParCouleur(couleur);
    }

    /**
     *
     * @param taille
     * @return
     */
    public List<Chaussette> rechercherParTaille(String taille) {
        return serviceInventaire.rechercherParTaille(taille);
    }
}
