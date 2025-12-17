package donnees;

import metier.Chaussette;
import metier.Vente;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;


public class VenteDAO implements DAO<Vente> {
    private ChaussetteDAO chaussetteDAO = new ChaussetteDAO();

    /**
     * Insère une nouvelle vente dans la base de données
     * @param conn Connexion à la base de données
     * @param vente metier.Vente à insérer
     * @return La vente insérée avec son ID généré
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public Vente insert(Connection conn, Vente vente) throws SQLException {
        String sqlVente = "INSERT INTO ventes (date_vente, total) VALUES (?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sqlVente)) {
            stmt.setTimestamp(1, new Timestamp(vente.getDateVente().getTime()));
            stmt.setDouble(2, vente.calculerTotal());

            int affectedRows = stmt.executeUpdate();

            // Récupérer l'ID généré via une requête séparée
            int venteId = getLastInsertId(conn);

            // Insérer les chaussettes associées dans la table de liaison
            insertVenteChaussettes(conn, venteId, vente.getChaussettes());

            // Créer la vente avec le bon ID
            Vente nouvelleVente = new Vente(venteId, vente.getDateVente());
            for (Chaussette c : vente.getChaussettes()) {
                nouvelleVente.ajouterChaussette(c);
            }

            return nouvelleVente;
        }
    }

    /**
     * Récupère le dernier ID inséré
     * @param conn Connexion à la base de données
     * @return Le dernier ID généré
     * @throws SQLException En cas d'erreur SQL
     */
    /**
     * Récupère le dernier ID inséré
     * @param conn Connexion à la base de données
     * @return Le dernier ID généré
     * @throws SQLException En cas d'erreur SQL
     */
    private int getLastInsertId(Connection conn) throws SQLException {
        String sql = "CALL IDENTITY()";

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            } else {
                throw new SQLException("Impossible de récupérer l'ID généré");
            }
        }
    }

    /**
     * Met à jour une vente existante
     * @param conn Connexion à la base de données
     * @param vente  à mettre à jour
     */
    @Override
    public void update(Connection conn, Vente vente) {
    }

    /**
     * Supprime une vente par son ID
     * @param conn Connexion à la base de données
     * @param id Identifiant de la vente à supprimer
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public void delete(Connection conn, int id) throws SQLException {
        String sql = "DELETE FROM ventes WHERE identifiant = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            int affectedRows = stmt.executeUpdate();

            if (affectedRows == 0) {
                throw new SQLException("Vente introuvable");
            }
        }
    }

    /**
     * Recherche une vente par son ID
     * @param conn Connexion à la base de données
     * @param id Identifiant de la vente
     * @return La vente trouvée avec ses chaussettes, ou null
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public Vente findById(Connection conn, int id) throws SQLException {
        String sql = "SELECT * FROM ventes WHERE identifiant = ?";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);

            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Vente vente = mapResultSetToVente(rs);
                    // Charger les chaussettes qui sont associées
                    List<Chaussette> chaussettes = findChaussettesByVenteId(conn, id);
                    for (Chaussette c : chaussettes) {
                        vente.ajouterChaussette(c);
                    }
                    return vente;
                }
                return null;
            }
        }
    }

    /**
     * Récupère toutes les ventes
     * @param conn Connexion à la base de données
     * @return Liste de toutes les ventes avec leurs chaussettes
     * @throws SQLException en cas d'erreur SQL
     */
    @Override
    public List<Vente> findAll(Connection conn) throws SQLException {
        String sql = "SELECT * FROM ventes ORDER BY date_vente ";
        List<Vente> ventes = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Vente vente = mapResultSetToVente(rs);
                // Charge les chaussettes pour chaque vente
                List<Chaussette> chaussettes = findChaussettesByVenteId(conn, vente.getIdentifiant());
                for (Chaussette c : chaussettes) {
                    vente.ajouterChaussette(c);
                }
                ventes.add(vente);
            }
        }

        return ventes;
    }

    /**
     * Recherche des ventes entre deux dates
     * @param conn Connexion à la base de données
     * @param dateDebut Date de début (inclusive)
     * @param dateFin Date de fin (inclusive)
     * @return Liste des ventes dans cette période
     * @throws SQLException en cas d'erreur SQL
     */
    public List<Vente> findByDateRange(Connection conn, Date dateDebut, Date dateFin) throws SQLException {
        String sql = "SELECT * FROM ventes WHERE date_vente >= ? AND date_vente <= ? ORDER BY date_vente";
        List<Vente> ventes = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setTimestamp(1, new Timestamp(dateDebut.getTime()));
            stmt.setTimestamp(2, new Timestamp(dateFin.getTime()));

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    Vente vente = mapResultSetToVente(rs);
                    // Charge les chaussettes pour chaque vente
                    List<Chaussette> chaussettes = findChaussettesByVenteId(conn, vente.getIdentifiant());
                    for (Chaussette c : chaussettes) {
                        vente.ajouterChaussette(c);
                    }
                    ventes.add(vente);
                }
            }
        }

        return ventes;
    }

    /**
     * Récupère les chaussettes associées à une vente
     * @param conn Connexion à la base de données
     * @param venteId Identifiant de la vente
     * @return Liste des chaussettes de cette vente
     * @throws SQLException en cas d'erreur SQL
     */
    public List<Chaussette> findChaussettesByVenteId(Connection conn, int venteId) throws SQLException {
        String sql = """ 
            SELECT c.*  FROM chaussettes c INNER JOIN ventes_chaussettes vc ON c.identifiant = vc.chaussette_id
            WHERE vc.vente_id = ? 
        """;

        List<Chaussette> chaussettes = new ArrayList<>();

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, venteId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    chaussettes.add(chaussetteDAO.mapResultSetToChaussette(rs));
                }
            }
        }

        return chaussettes;
    }

    /**
     * Insère les associations vente/chaussettes dans la table de liaison
     * @param conn Connexion à la base de données
     * @param venteId Identifiant de la vente
     * @param chaussettes Liste des chaussettes vendues
     * @throws SQLException en cas d'erreur SQL
     */
    private void insertVenteChaussettes(Connection conn, int venteId, List<Chaussette> chaussettes) throws SQLException {
        String sql = "INSERT INTO ventes_chaussettes (vente_id, chaussette_id) VALUES (?, ?)";

        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            for (Chaussette chaussette : chaussettes) {
                stmt.setInt(1, venteId);
                stmt.setInt(2, chaussette.getIdentifiant());
                stmt.addBatch();
            }
            stmt.executeBatch();
        }
    }

    /**
     * Convertit un ResultSet
     * @param rs ResultSet contenant les données
     * @return Objet metier.Vente
     * @throws SQLException en cas d'erreur
     */
    private Vente mapResultSetToVente(ResultSet rs) throws SQLException {
        return new Vente(
                rs.getInt("identifiant"),
                new java.util.Date(rs.getTimestamp("date_vente").getTime())
        );
    }
}