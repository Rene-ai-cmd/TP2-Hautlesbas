package presentation;

import com.google.gson.Gson;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import metier.Chaussette;
import presentation.ControlleurChaussette;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * Handler HTTP pour la gestion des chaussettes
 *
 */
public class ChaussetteHttpHandler implements HttpHandler {
    private ControlleurChaussette controlleur;
    private Gson gson = new Gson();

    /**
     * Constructeur du handler
     * @param controlleur Contrôleur des chaussettes à utiliser
     */
    public ChaussetteHttpHandler(ControlleurChaussette controlleur) {
        this.controlleur = controlleur;
    }

    /**
     * Méthode principale de traitement des requêtes HTTP
     * @param exchange Objet représentant l'échange HTTP
     */
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path = exchange.getRequestURI().getPath();
        String query = exchange.getRequestURI().getQuery();

        try {
            switch (method) {
                case "GET":
                    handleGet(exchange, query);
                    break;

                case "POST":
                    handlePost(exchange);
                    break;

                case "PUT":
                    handlePut(exchange, path);
                    break;

                case "DELETE":
                    handleDelete(exchange, path);
                    break;

                default:
                    envoyerReponse(exchange, 405, "Méthode non autorisée");
            }
        } catch (Exception e) {
            envoyerReponse(exchange, 500, "{\"erreur\": \"" + e.getMessage() + "\"}");
        }
    }

    private void handleGet(HttpExchange exchange, String query) throws IOException {
        List<Chaussette> chaussettes;

        if (query != null && query.contains("couleur=")) {
            String couleur = extraireParametre(query, "couleur");
            chaussettes = controlleur.rechercherParCouleur(couleur);
            System.out.println("Recherche par couleur : " + couleur);
        } else if (query != null && query.contains("taille=")) {
            String taille = extraireParametre(query, "taille");
            chaussettes = controlleur.rechercherParTaille(taille);
            System.out.println("Recherche par taille : " + taille);
        } else {
            chaussettes = controlleur.listerChaussettes();
            System.out.println("Liste des chaussettes retournée : " + chaussettes.size() + " chaussettes");
        }

        // Sérialisation
        String response = gson.toJson(chaussettes);
        envoyerReponse(exchange, 200, response);
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        // Créeation d'une nouvelle chaussette
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes());

        // Désérialisation de la chaussette depuis le JSON
        Chaussette nouvelleChaussette = gson.fromJson(body, Chaussette.class);
        Chaussette chaussetteCreee = controlleur.ajouterChaussette(nouvelleChaussette);

        System.out.println("Chaussette ajoutée - ID: " + chaussetteCreee.getIdentifiant());
        String response = gson.toJson(chaussetteCreee);
        envoyerReponse(exchange, 201, response);
    }

    private void handlePut(HttpExchange exchange, String path) throws IOException {
        // Modification d'une chaussette existante
        InputStream isPut = exchange.getRequestBody();
        String bodyPut = new String(isPut.readAllBytes());
        Chaussette chaussetteModifiee = gson.fromJson(bodyPut, Chaussette.class);

        String[] pathParts = path.split("/");
        int id = Integer.parseInt(pathParts[2]);
        controlleur.modifierChaussette(id, chaussetteModifiee);

        chaussetteModifiee.setIdentifiant(id);
        System.out.println("metier.Chaussette modifiée : " + id);
        String response = gson.toJson(chaussetteModifiee);
        envoyerReponse(exchange, 200, response);
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        // Suppression d'une chaussette
        String[] pathPartsDelete = path.split("/");
        if (pathPartsDelete.length < 3) {
            envoyerReponse(exchange, 400, "{\"erreur\": \"ID manquant\"}");
            return;
        }

        int id = Integer.parseInt(pathPartsDelete[2]);
        controlleur.supprimerChaussette(id);

        System.out.println("metier.Chaussette supprimée : " + id);
        envoyerReponse(exchange, 204, "");
    }

    private String extraireParametre(String query, String paramName) {
        String[] params = query.split("&");
        for (String param : params) {
            String[] keyValue = param.split("=");
            if (keyValue[0].equals(paramName) && keyValue.length > 1) {
                return keyValue[1];
            }
        }
        return null;
    }

    private void envoyerReponse(HttpExchange exchange, int statusCode, String response) throws IOException {
        // Envoi de la réponse
        exchange.getResponseHeaders().set("Content-Type", "application/json");

        if (statusCode == 204) {
            exchange.sendResponseHeaders(statusCode, -1);
        } else {
            byte[] bytes = response.getBytes();
            exchange.sendResponseHeaders(statusCode, bytes.length);

            OutputStream os = exchange.getResponseBody();
            os.write(bytes);
            os.close();
        }
    }
}