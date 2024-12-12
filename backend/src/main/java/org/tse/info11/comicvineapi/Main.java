package org.tse.info11.comicvineapi;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(Main.class, args);
        ComicSearcher comicSearcher = context.getBean(ComicSearcher.class);

        try {
            // Recherche par personnage
            JsonArray characterResults = comicSearcher.fetchDetails("Kang", "character");
            System.out.println("Recherche par personnage :\n" + characterResults.toString());

            // Exemple de traitement des résultats
            characterResults.forEach(result -> {
                JsonObject character = result.getAsJsonObject();
                System.out.println("Nom : " + character.get("name").getAsString());
            });

            // Recherche par titre
            JsonArray titleResults = comicSearcher.fetchDetails("The Amazing Spider-Man", "title");
            System.out.println("Recherche par titre :\n" + titleResults.toString());

            // Recherche par publisher
            JsonObject publisherData = comicSearcher.fetchPublisherDetails("Marvel");
            System.out.println("Données transformées de l'éditeur :" + publisherData.toString());
        } catch (RuntimeException e) {
            System.err.println("Erreur : " + e.getMessage());
        }
    }
}