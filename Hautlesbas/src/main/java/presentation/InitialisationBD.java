package presentation;

import donnees.ConfigurationPool;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Classe responsable de l'initialisation de la base de données
 */
public class InitialisationBD {

    /**
     * Crée les tables nécessaires si elles n'existent pas
     */
    public static void initialiser() throws SQLException {
        try (Connection conn = ConfigurationPool.obtenirDataSource().getConnection();
             Statement stmt = conn.createStatement()) {

            // Table des chaussettes
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS chaussettes (
                    identifiant INT AUTO_INCREMENT PRIMARY KEY,
                    couleur VARCHAR(50) NOT NULL,
                    taille VARCHAR(20) NOT NULL,
                    type_tissu VARCHAR(50) NOT NULL,
                    prix DOUBLE NOT NULL
                )
            """);

            // Table des ventes
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS ventes (
                    identifiant INT AUTO_INCREMENT PRIMARY KEY,
                    date_vente TIMESTAMP NOT NULL,
                    total DOUBLE NOT NULL
                )
            """);

            // Table de liaison ventes_chaussettes
            stmt.execute("""
                CREATE TABLE IF NOT EXISTS ventes_chaussettes (
                    vente_id INT NOT NULL,
                    chaussette_id INT NOT NULL,
                    PRIMARY KEY (vente_id, chaussette_id),
                    FOREIGN KEY (vente_id) REFERENCES ventes(identifiant) ON DELETE CASCADE,
                    FOREIGN KEY (chaussette_id) REFERENCES chaussettes(identifiant) ON DELETE CASCADE
                )
            """);

            System.out.println("La Base de données a été initialisée");
        }
    }
}