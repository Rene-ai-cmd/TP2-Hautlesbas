package donnees;

import metier.Chaussette;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class ChaussetteDAO implements DAO<Chaussette> {

    /**
     * Insère une nouvelle chaussette dans la base de données
     * @param conn Connexion à la base de données
     * @param chaussette à insérer
     * @return La chaussette insérée avec son ID généré
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public Chaussette insert(Connection conn, Chaussette chaussette) throws SQLException {
        String sql = "INSERT INTO chaussettes (couleur, taille, type_tissu, prix) VALUES (?, ?, ?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, chaussette.getCouleur());
            stmt.setString(2, chaussette.getTaille());
            stmt.setString(3, chaussette.getTypeTissu());
            stmt.setDouble(4, chaussette.getPrix());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Échec de l'insertion.");
            }

            // Récupérer l'ID généré
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int id = generatedKeys.getInt(1);
                    return new Chaussette(id, chaussette.getCouleur(),
                            chaussette.getTaille(),
                            chaussette.getTypeTissu(),
                            chaussette.getPrix());
                } else {
                    throw new SQLException("Pas d'ID obtenu.");
                }
            }
        }
    }

    /**
     * Met à jour une chaussette existante
     * @param conn Connexion à la base de données
     * @param chaussette avec les nouvelles valeurs
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public void update(Connection conn, Chaussette chaussette) throws SQLException {
        String sql = "UPDATE chaussettes SET couleur = ?, taille = ?, type_tissu = ?, prix = ? WHERE identifiant = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, chaussette.getCouleur());
            stmt.setString(2, chaussette.getTaille());
            stmt.setString(3, chaussette.getTypeTissu());
            stmt.setDouble(4, chaussette.getPrix());
            stmt.setInt(5, chaussette.getIdentifiant());

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Chaussette non trouvée ");
            }
        }
    }

    /**
     * Supprime une chaussette par son ID
     * @param conn Connexion à la base de données
     * @param id Identifiant de la chaussette à supprimer
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public void delete(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM chaussettes WHERE identifiant = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Échec de la suppression, chaussette introuvable");
            }
        }
    }

    /**
     * Recherche une chaussette par son ID
     * @param conn Connexion à la base de données
     * @param id Identifiant de la chaussette
     * @return La chaussette trouvée ou null
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public Chaussette findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM chaussettes WHERE identifiant = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapResultSetToChaussette(rs);
                }
                return null;
            }
        }
    }

    /**
     * Récupère toutes les chaussettes
     * @param conn Connexion à la base de données
     * @return Liste de toutes les chaussettes
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public List<Chaussette> findAll(Connection conn) throws SQLException {
        String sql = "SELECT * FROM chaussettes ORDER BY identifiant";
        List<Chaussette> chaussettes = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                chaussettes.add(mapResultSetToChaussette(rs));
            }
        }

        return chaussettes;
    }

    /**
     * Recherche des chaussettes par couleur
     * @param conn Connexion à la base de données
     * @param couleur Couleur recherchée
     * @return Liste des chaussettes de cette couleur
     * @throws SQLException en cas d'erreur SQL
     */
    public List<Chaussette> findByCouleur(Connection conn, String couleur) throws SQLException {
        String sql = "SELECT * FROM chaussettes WHERE LOWER(couleur) = LOWER(?) ORDER BY identifiant";
        List<Chaussette> chaussettes = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, couleur);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chaussettes.add(mapResultSetToChaussette(rs));
                }
            }
        }

        return chaussettes;
    }

    /**
     * Recherche des chaussettes par taille
     * @param conn Connexion à la base de données
     * @param taille Taille recherchée
     * @return Liste des chaussettes de cette taille
     * @throws SQLException en cas d'erreur SQL
     */
    public List<Chaussette> findByTaille(Connection conn, String taille) throws SQLException {
        String sql = "SELECT * FROM chaussettes WHERE LOWER(taille) = LOWER(?) ORDER BY identifiant";
        List<Chaussette> chaussettes = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, taille);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chaussettes.add(mapResultSetToChaussette(rs));
                }
            }
        }

        return chaussettes;
    }

    /**
     * Convertit un ResultSet en objet metier.Chaussette
     * @param rs ResultSet contenant les données
     * @return Objet metier.Chaussette
     * @throws SQLException En cas d'erreur
     */
    public Chaussette mapResultSetToChaussette(ResultSet rs) throws SQLException {
        return new Chaussette(
                rs.getInt("identifiant"),
                rs.getString("couleur"),
                rs.getString("taille"),
                rs.getString("type_tissu"),
                rs.getDouble("prix")
        );
    }
}