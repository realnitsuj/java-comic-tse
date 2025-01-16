package frontend.net;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.OutputStreamWriter;
import java.io.OutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Classe utilitaire pour effectuer des requêtes HTTP GET et POST.
 */
public class RestHttpClient {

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
            if (responseCode == HttpURLConnection.HTTP_OK ||
                    responseCode == HttpURLConnection.HTTP_CREATED ||
                    responseCode == HttpURLConnection.HTTP_BAD_REQUEST ||
                    responseCode == HttpURLConnection.HTTP_NOT_FOUND ||
                    responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) { // 200, 201, 400, 404, 401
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
                    throw new RuntimeException("Échec de la requête GET : Code " + responseCode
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
     * Méthode POST pour envoyer des paramètres en tant que corps de la requête.
     *
     * @param url           L'URL de la requête POST.
     * @param urlParameters Les paramètres de la requête au format "clé1=valeur1&clé2=valeur2".
     * @return La réponse de la requête en tant que chaîne JSON.
     * @throws Exception Si une erreur survient lors de l'envoi de la requête.
     */
    public static String sendPost(String url, String urlParameters) throws Exception {
        HttpURLConnection con = null;
        try {
            byte[] postData = urlParameters.getBytes(StandardCharsets.UTF_8);
            URL obj = new URL(url);
            con = (HttpURLConnection) obj.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("User-Agent", "Mozilla/5.0");
            con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            con.setRequestProperty("Content-Length", String.valueOf(postData.length));
            con.setDoOutput(true); // Indique que nous allons envoyer des données

            // Écrire les paramètres dans le corps de la requête
            try (OutputStream os = con.getOutputStream();
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8))) {
                writer.write(urlParameters);
                writer.flush();
            }

            int responseCode = con.getResponseCode();
            if (responseCode == HttpURLConnection.HTTP_OK ||
                    responseCode == HttpURLConnection.HTTP_CREATED ||
                    responseCode == HttpURLConnection.HTTP_BAD_REQUEST ||
                    responseCode == HttpURLConnection.HTTP_NOT_FOUND ||
                    responseCode == HttpURLConnection.HTTP_UNAUTHORIZED) { // 200, 201, 400, 404, 401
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
                    throw new RuntimeException("Échec de la requête POST : Code " + responseCode
                            + " - " + errorResponse);
                }
            }
        } finally {
            if (con != null) {
                con.disconnect();
            }
        }
    }

    public static String sendPostJson(String urlString, String jsonBody) throws Exception {
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setDoOutput(true);
        conn.setRequestMethod("POST");
        conn.setRequestProperty("Content-Type", "application/json; utf-8");
        conn.setRequestProperty("Accept", "application/json");

        try(OutputStream os = conn.getOutputStream()) {
            byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
            os.write(input, 0, input.length);
        }

        int code = conn.getResponseCode();
        if (code >= 200 && code < 300) {
            // Lire la réponse si nécessaire
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8));
            StringBuilder response = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                response.append(responseLine.trim());
            }
            return response.toString();
        } else {
            BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream(), StandardCharsets.UTF_8));
            StringBuilder errorResponse = new StringBuilder();
            String responseLine;
            while ((responseLine = br.readLine()) != null) {
                errorResponse.append(responseLine.trim());
            }
            throw new RuntimeException("Échec : Code d'erreur HTTP : " + code + " - " + errorResponse.toString());
        }
    }
}
