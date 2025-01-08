package org.tse.info11.application;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class FactoryApplicationRunner implements ApplicationRunner {

    @Override
    public void run(ApplicationArguments args) {
        // Ce composant est maintenant vide, à utiliser uniquement si des données initiales sont vraiment nécessaires
    }
}
