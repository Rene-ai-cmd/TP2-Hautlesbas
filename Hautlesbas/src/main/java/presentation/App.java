package presentation;

import com.sun.net.httpserver.HttpServer;
import donnees.ConfigurationPool;
import metier.ServiceInventaire;
import metier.ServiceVente;

import java.net.InetSocketAddress;


public class App {
    /**
     * Point d'entrée du serveur HTTP
     * @param args Arguments de ligne de commande
     */
    public static void main(String[] args) throws Exception {
        ServiceInventaire serviceInventaire = new ServiceInventaire();
        ServiceVente serviceVente = new ServiceVente(serviceInventaire);

        // Initialisation de la base de données et le pool de connexions
        ConfigurationPool.initialiser();

        // Initialisation de la base de données
        InitialisationBD.initialiser();

        // Création des contrôleurs
        ControlleurChaussette controlleurChaussette = new ControlleurChaussette(serviceInventaire);
        ControlleurVente controlleurVente = new ControlleurVente(serviceVente);
        // Création du serveur HTTP sur le port 1400
        HttpServer server = HttpServer.create(new InetSocketAddress(1400), 0);
        // Configuration des routes
        // Handler pour les chaussettes
        server.createContext("/chaussettes", new ChaussetteHttpHandler(controlleurChaussette));
        // Handler pour les ventes
        server.createContext("/ventes", new VenteHttpHandler(controlleurVente));
        // Démarrage du serveur
        server.start();
        System.out.println("Serveur démarré sur le port 1400");
        System.out.println("http://localhost:1400/chaussettes");
        System.out.println("http://localhost:1400/ventes");

    }
}