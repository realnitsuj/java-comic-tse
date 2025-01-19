// frontend/net/RestHttpClient.java
package frontend.net;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/**
 * Classe utilitaire pour effectuer des requêtes HTTP GET et POST.
 */
public class RestHttpClient {

    /**
     * Envoie une requête HTTP GET à l'URL spécifiée.
     *
     * @param urlStr L'URL à laquelle envoyer la requête GET.
     * @return La réponse de la requête en tant que chaîne.
     * @throws RestHttpClientException Si une erreur survient lors de l'envoi de la requête.
     */
    public static String sendGet(String urlStr) throws RestHttpClientException {
        HttpURLConnection connection = null;
        try {
            // Validation de l'URL
            if (urlStr == null || urlStr.isEmpty()) {
                throw new IllegalArgumentException("L'URL ne peut pas être null ou vide.");
            }

            URL url = new URL(urlStr);
            connection = (HttpURLConnection) url.openConnection();

            // Configuration de la connexion
            connection.setRequestMethod("GET");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setConnectTimeout(5000); // 5 secondes
            connection.setReadTimeout(5000);    // 5 secondes

            int responseCode = connection.getResponseCode();

            // Lecture de la réponse
            try (BufferedReader in = new BufferedReader(new InputStreamReader(
                    (responseCode >= 200 && responseCode < 300) ? connection.getInputStream() : connection.getErrorStream(),
                    StandardCharsets.UTF_8))) {

                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }

                if (responseCode >= 200 && responseCode < 300) {
                    return response.toString();
                } else {
                    throw new RestHttpClientException("Échec de la requête GET : Code " + responseCode
                            + " - " + response.toString());
                }
            }

        } catch (Exception e) {
            throw new RestHttpClientException("Erreur lors de l'envoi de la requête GET : " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Envoie une requête HTTP POST avec des paramètres encodés en URL.
     *
     * @param urlStr        L'URL à laquelle envoyer la requête POST.
     * @param urlParameters Les paramètres de la requête au format "clé1=valeur1&clé2=valeur2".
     * @return La réponse de la requête en tant que chaîne.
     * @throws RestHttpClientException Si une erreur survient lors de l'envoi de la requête.
     */
    public static String sendPost(String urlStr, String urlParameters) throws RestHttpClientException {
        HttpURLConnection connection = null;
        try {
            // Validation des entrées
            if (urlStr == null || urlStr.isEmpty()) {
                throw new IllegalArgumentException("L'URL ne peut pas être null ou vide.");
            }
            if (urlParameters == null) {
                throw new IllegalArgumentException("Les paramètres de l'URL ne peuvent pas être null.");
            }

            URL url = new URL(urlStr);
            connection = (HttpURLConnection) url.openConnection();

            // Configuration de la connexion
            connection.setRequestMethod("POST");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setRequestProperty("Content-Type", "application/x-www-form-urlencoded");
            connection.setConnectTimeout(5000); // 5 secondes
            connection.setReadTimeout(5000);    // 5 secondes
            connection.setDoOutput(true);       // Indique que nous allons envoyer des données

            // Écriture des paramètres dans le corps de la requête
            try (OutputStream os = connection.getOutputStream();
                 BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(os, StandardCharsets.UTF_8))) {
                writer.write(urlParameters);
                writer.flush();
            }

            int responseCode = connection.getResponseCode();

            // Lecture de la réponse
            try (BufferedReader in = new BufferedReader(new InputStreamReader(
                    (responseCode >= 200 && responseCode < 300) ? connection.getInputStream() : connection.getErrorStream(),
                    StandardCharsets.UTF_8))) {

                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }

                if (responseCode >= 200 && responseCode < 300) {
                    return response.toString();
                } else {
                    throw new RestHttpClientException("Échec de la requête POST : Code " + responseCode
                            + " - " + response.toString());
                }
            }

        } catch (Exception e) {
            throw new RestHttpClientException("Erreur lors de l'envoi de la requête POST : " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Envoie une requête HTTP POST avec un corps JSON.
     *
     * @param urlStr   L'URL à laquelle envoyer la requête POST.
     * @param jsonBody Le corps de la requête au format JSON.
     * @return La réponse de la requête en tant que chaîne.
     * @throws RestHttpClientException Si une erreur survient lors de l'envoi de la requête.
     */
    public static String sendPostJson(String urlStr, String jsonBody) throws RestHttpClientException {
        HttpURLConnection connection = null;
        try {
            // Validation des entrées
            if (urlStr == null || urlStr.isEmpty()) {
                throw new IllegalArgumentException("L'URL ne peut pas être null ou vide.");
            }
            if (jsonBody == null) {
                throw new IllegalArgumentException("Le corps JSON ne peut pas être null.");
            }

            URL url = new URL(urlStr);
            connection = (HttpURLConnection) url.openConnection();

            // Configuration de la connexion
            connection.setRequestMethod("POST");
            connection.setRequestProperty("User-Agent", "Mozilla/5.0");
            connection.setRequestProperty("Content-Type", "application/json; utf-8");
            connection.setRequestProperty("Accept", "application/json");
            connection.setConnectTimeout(5000); // 5 secondes
            connection.setReadTimeout(5000);    // 5 secondes
            connection.setDoOutput(true);       // Indique que nous allons envoyer des données

            // Écriture du corps JSON dans la requête
            try (OutputStream os = connection.getOutputStream()) {
                byte[] input = jsonBody.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
                os.flush();
            }

            int responseCode = connection.getResponseCode();

            // Lecture de la réponse
            try (BufferedReader in = new BufferedReader(new InputStreamReader(
                    (responseCode >= 200 && responseCode < 300) ? connection.getInputStream() : connection.getErrorStream(),
                    StandardCharsets.UTF_8))) {

                StringBuilder response = new StringBuilder();
                String inputLine;
                while ((inputLine = in.readLine()) != null) {
                    response.append(inputLine);
                }

                if (responseCode >= 200 && responseCode < 300) {
                    return response.toString();
                } else {
                    throw new RestHttpClientException("Échec de la requête POST (JSON) : Code " + responseCode
                            + " - " + response.toString());
                }
            }

        } catch (Exception e) {
            throw new RestHttpClientException("Erreur lors de l'envoi de la requête POST (JSON) : " + e.getMessage(), e);
        } finally {
            if (connection != null) {
                connection.disconnect();
            }
        }
    }

    /**
     * Classe d'exception personnalisée pour RestHttpClient.
     */
    public static class RestHttpClientException extends Exception {
        public RestHttpClientException(String message) {
            super(message);
        }

        public RestHttpClientException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
