package frontend.net;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

/**
 * Classe utilitaire pour effectuer des requêtes HTTP GET et POST.
 * Assurez-vous d’avoir un seul public class par fichier .java
 */
public class HttpClient {

    /**
     * Méthode GET déjà existante dans votre projet
     */
    public static String sendGet(String url) throws Exception {
        HttpURLConnection con = null;
        try {
            URL obj = new URL(url);
            con = (HttpURLConnection) obj.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("User-Agent", "Mozilla/5.0");

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) { // 200
                try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    return response.toString();
                }
            } else {
                try (BufferedReader err = new BufferedReader(new InputStreamReader(con.getErrorStream()))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String inputLine;
                    while ((inputLine = err.readLine()) != null) {
                        errorResponse.append(inputLine);
                    }
                    throw new RuntimeException("Échec de la requête GET : code " + responseCode
                            + " - " + errorResponse);
                }
            }
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    /**
     * Nouvelle méthode POST, similaire à sendGet, mais en POST
     */
    public static String sendPost(String url) throws Exception {
        HttpURLConnection con = null;
        try {
            URL obj = new URL(url);
            con = (HttpURLConnection) obj.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("User-Agent", "Mozilla/5.0");
            // Si vous devez envoyer des données dans le BODY, n'oubliez pas con.setDoOutput(true) etc.

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK) { // 200
                try (BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream()))) {
                    StringBuilder response = new StringBuilder();
                    String inputLine;
                    while ((inputLine = in.readLine()) != null) {
                        response.append(inputLine);
                    }
                    return response.toString();
                }
            } else {
                // Pour récupérer le message d'erreur renvoyé par le serveur
                try (BufferedReader err = new BufferedReader(new InputStreamReader(con.getErrorStream()))) {
                    StringBuilder errorResponse = new StringBuilder();
                    String inputLine;
                    while ((inputLine = err.readLine()) != null) {
                        errorResponse.append(inputLine);
                    }
                    throw new RuntimeException("Échec de la requête POST : Code "
                            + responseCode + " - " + errorResponse);
                }
            }
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }
}
