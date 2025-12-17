package presentation;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import metier.Vente;
import presentation.ControlleurVente;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

public class VenteHttpHandler implements HttpHandler {
    private ControlleurVente controlleur;
    private Gson gson = new Gson();

    public VenteHttpHandler(ControlleurVente controlleur) {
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
        List<Vente> ventes;

        if (query != null && query.contains("dateDebut=") && query.contains("dateFin=")) {
            try {
                String dateDebutStr = extraireParametre(query, "dateDebut");
                String dateFinStr = extraireParametre(query, "dateFin");

                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                Date dateDebut = sdf.parse(dateDebutStr);
                Date dateFin = sdf.parse(dateFinStr);

                ventes = controlleur.rechercherParPeriode(dateDebut, dateFin);
            } catch (ParseException e) {
                envoyerReponse(exchange, 400, "{" +" requête mal formulé " +
                        "Le format de date est mauvais. Utilisez yyyy-MM-dd\"}");
                return;
            }
        } else {
            // Récupération et sérialisation de toutes les ventes
            ventes = controlleur.listerVentes();
            System.out.println("Liste des ventes retournée : " + ventes.size() + " ventes");
        }

        String response = gson.toJson(ventes);
        envoyerReponse(exchange, 200, response);
    }

    private void handlePost(HttpExchange exchange) throws IOException {
        // Création d'une nouvelle vente
        InputStream is = exchange.getRequestBody();
        String body = new String(is.readAllBytes());

        Vente nouvelleVente = gson.fromJson(body, Vente.class);
        Vente venteCreee = controlleur.creerVente(nouvelleVente);

        System.out.println("La vente a été créée : " + venteCreee.getIdentifiant());

        String response = gson.toJson(venteCreee);
        envoyerReponse(exchange, 201, response);
    }

    private void handleDelete(HttpExchange exchange, String path) throws IOException {
        // Annulation d'une vente
        String[] pathParts = path.split("/");
        if (pathParts.length < 3) {
            envoyerReponse(exchange, 400, " ID manquant");
            return;
        }

        int id = Integer.parseInt(pathParts[2]);
        controlleur.annulerVente(id);

        System.out.println("La vente est annulée : " + id);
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
        // Envoi de la réponse HTTP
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