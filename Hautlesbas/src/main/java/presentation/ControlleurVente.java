package presentation;
import metier.ServiceVente;
import metier.Vente;
import java.util.Date;
import java.util.List;
/**
 * Contrôleur pour la gestion des ventes
 * Fait le lien entre la couche HTTP et le service de vente
 */
public class ControlleurVente {
    private ServiceVente serviceVente;
    /**
     * Constructeur du contrôleur
     * @param serviceVente Service de vente à utiliser
     */
    public ControlleurVente(ServiceVente serviceVente) {
        this.serviceVente = serviceVente;
    }
    /**
     * Crée une nouvelle vente
     *
     * @param vente metier.Vente à créer
     * @return
     */
    public Vente creerVente(Vente vente) {
        return serviceVente.creerVente(vente);
    }
    /**
     * Annule une vente existante
     * @param id Identifiant de la vente à annuler
     */
    public void annulerVente(int id) {
        serviceVente.annulerVente(id);
    }
    /**
     * Retourne la liste de toutes les ventes
     * @return Liste complète des ventes
     */
    public List<Vente> listerVentes() {
        return serviceVente.listerVentes();
    }

    /**
     *
     * @param dateDebut
     * @param dateFin
     * @return
     */
    public List<Vente> rechercherParPeriode(Date dateDebut, Date dateFin) {
        return serviceVente.rechercherParPeriode(dateDebut, dateFin);
    }

}

