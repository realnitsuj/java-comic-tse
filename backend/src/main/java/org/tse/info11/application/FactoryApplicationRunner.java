package org.tse.info11.application;

import com.github.javafaker.Faker;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;
import org.tse.info11.dao.ComicRepository;
import org.tse.info11.domain.Comic;

import java.text.SimpleDateFormat;
import java.util.Date;

@Component
public class FactoryApplicationRunner implements ApplicationRunner {

    @Autowired
    private ComicRepository comicRepository;

    @Override
    public void run(ApplicationArguments args) throws Exception {
        Faker faker = new Faker();
        SimpleDateFormat customDateFormat = new SimpleDateFormat("yyyy-MM-dd");

        for (int i = 0; i < 100; i++) {
            Comic comicToCreate = new Comic();
            comicToCreate.setTitle(faker.book().title());  // Titre aléatoire
            comicToCreate.setDescription(faker.lorem().paragraph());  // Description aléatoire
            comicToCreate.setIsbn(faker.code().isbn13());  // ISBN aléatoire
            comicToCreate.setCoverImage(faker.internet().image());  // URL d'image aléatoire

            int year = faker.number().numberBetween(2000, 2024);
            int month = faker.number().numberBetween(1, 12);
            int day = faker.number().numberBetween(1, 28);  // Pour éviter des dates invalides
            Date randomDate = customDateFormat.parse(year + "-" + (month < 10 ? "0" + month : month) + "-" + (day < 10 ? "0" + day : day));
            comicToCreate.setPublishDate(randomDate);

            comicRepository.save(comicToCreate);

            System.out.println("Comic " + (i + 1) + " generated: " + comicToCreate.getTitle());
        }

    }
}
