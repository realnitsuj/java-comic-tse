package org.tse.info11.comicvineapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;

@SpringBootApplication
public class Main {
    public static void main(String[] args) {
        ApplicationContext context = SpringApplication.run(Main.class, args);

        ComicSearcher comicSearcher = context.getBean(ComicSearcher.class);

        // Recherche par personnage
        String characterResults = comicSearcher.fetchDetails("Kang", "character");
        System.out.println("Recherche par personnage :\n" + characterResults);

        // Recherche par titre
        String titleResults = comicSearcher.fetchDetails("The%20Amazing%20Spider-Man", "title");
        System.out.println("Recherche par titre :\n" + titleResults);
    }
}


// %20 c'est pour les espaces