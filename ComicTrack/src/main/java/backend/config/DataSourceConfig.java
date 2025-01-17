package backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.sqlite.SQLiteConfig;
import org.sqlite.SQLiteDataSource;

import javax.sql.DataSource;

@Configuration
public class DataSourceConfig {

    /**
     * Configuration principale pour le DataSource SQLite.
     * Utilise SQLiteConfig pour définir les propriétés spécifiques, comme l'activation des clés étrangères.
     *
     * @return Un bean DataSource configuré pour SQLite.
     */
    @Bean
    @Primary
    public DataSource dataSource() {
        // Configuration SQLite
        SQLiteConfig config = new SQLiteConfig();
        config.setReadOnly(false); // Désactive le mode lecture seule
        config.enforceForeignKeys(true); // Active la contrainte de clés étrangères

        // Configuration du DataSource
        SQLiteDataSource dataSource = new SQLiteDataSource(config);
        dataSource.setUrl("jdbc:sqlite:backend.db"); // Chemin vers la base de données SQLite

        // Log pour confirmer que le DataSource est bien créé
        System.out.println("DataSource SQLite configuré avec succès : " + dataSource.getUrl());

        return dataSource;
    }
}
