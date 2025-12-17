package metier;
import donnees.ChaussetteDAO;
import donnees.ConfigurationPool;
import donnees.VenteDAO;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Date;
import java.util.List;

/**
 * Service de gestion des ventes
 */
public class ServiceVente {
    private VenteDAO venteDAO;
    private ChaussetteDAO chaussetteDAO;
    /**
     * Constructeur du service de vente
     * @param serviceInventaire Service d'inventaire pour la gestion des chaussettes
     */
    public ServiceVente(ServiceInventaire serviceInventaire) {
        this.venteDAO = new VenteDAO();
        this.chaussetteDAO = new ChaussetteDAO();
    }

    /**
     * Crée une nouvelle vente
     * @param vente Vente à ajouter
     */
    public Vente creerVente(Vente vente) {
        Connection conn = null;
        try {
            conn = ConfigurationPool.obtenirDataSource().getConnection();
            conn.setAutoCommit(false);

            // Supprimer les chaussettes de l'inventaire
            for (Chaussette chaussette : vente.getChaussettes()) {
                chaussetteDAO.delete(conn, chaussette.getIdentifiant());
            }

            // Créer la vente
            Vente nouvelleVente = venteDAO.insert(conn, vente);

            conn.commit();
            return nouvelleVente;

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException("Erreur lors de la création de la vente", e);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Annule une vente et réintègre les chaussettes dans l'inventaire
     * param id Identifiant de la vente à annuler
     */
    public void annulerVente(int id) {
        Connection conn = null;
        try {
            conn = ConfigurationPool.obtenirDataSource().getConnection();
            conn.setAutoCommit(false);

            Vente vente = venteDAO.findById(conn, id);
            if (vente == null) {
                throw new RuntimeException("metier.Vente introuvable (ID: " + id + ")");
            }

            List<Chaussette> chaussettes = vente.getChaussettes();

            venteDAO.delete(conn, id);

            for (Chaussette chaussette : chaussettes) {
                chaussetteDAO.insert(conn, chaussette);
            }

            conn.commit();

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new RuntimeException("Erreur lors de l'annulation de la vente", e);
        } finally {
            if (conn != null) {
                try {
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }
    }

    /**
     * Retourne la liste de toutes les ventes
     * @return Copie de la liste des ventes
     */
    public List<Vente> listerVentes() {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            return venteDAO.findAll(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des ventes", e);
        }
    }

    /**
     * Recherche des ventes entre deux dates
     * @param dateDebut
     * @param dateFin
     * @return
     */
    public List<Vente> rechercherParPeriode(Date dateDebut, Date dateFin) {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            java.sql.Date sqlDateDebut = new java.sql.Date(dateDebut.getTime());
            java.sql.Date sqlDateFin = new java.sql.Date(dateFin.getTime());
            return venteDAO.findByDateRange(conn, sqlDateDebut, sqlDateFin);        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche par période", e);
        }
    }
}