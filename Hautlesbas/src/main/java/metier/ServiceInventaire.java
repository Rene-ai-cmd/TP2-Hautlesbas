package metier;

import donnees.ChaussetteDAO;
import donnees.ConfigurationPool;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service de gestion de l'inventaire des chaussettes
 */
public class ServiceInventaire {
    private ChaussetteDAO chaussetteDAO;

    public ServiceInventaire() {
        this.chaussetteDAO = new ChaussetteDAO();
    }

    /**
     * Ajoute une chaussette à l'inventaire
     */
    public Chaussette ajouterChaussette(Chaussette c) {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            return chaussetteDAO.insert(conn, c);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de l'ajout de la chaussette", e);
        }
    }

    /**
     * Modifie une chaussette existante
     */
    public void modifierChaussette(int id, Chaussette c) {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            c.setIdentifiant(id);
            chaussetteDAO.update(conn, c);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la modification de la chaussette", e);
        }
    }

    /**
     * Supprime une chaussette de l'inventaire
     */
    public void supprimerChaussette(int id) {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            chaussetteDAO.delete(conn, id);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la suppression de la chaussette", e);
        }
    }

    /**
     * Retourne la liste de toutes les chaussettes
     */
    public List<Chaussette> listerChaussettes() {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            return chaussetteDAO.findAll(conn);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la récupération des chaussettes", e);
        }
    }

    /**
     * Recherche des chaussettes par couleur
     */
    public List<Chaussette> rechercherParCouleur(String couleur) {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            return chaussetteDAO.findByCouleur(conn, couleur);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche par couleur", e);
        }
    }

    /**
     * Recherche des chaussettes par taille
     */
    public List<Chaussette> rechercherParTaille(String taille) {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection()) {
            return chaussetteDAO.findByTaille(conn, taille);
        } catch (SQLException e) {
            throw new RuntimeException("Erreur lors de la recherche par taille", e);
        }
    }
}