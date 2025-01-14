package backend.dao;

import backend.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, Long> {
    // On peut ajouter ici des méthodes de recherche personnalisées si besoin
    // Ex : findByIdentifiant(String identifiant);
    User findByIdentifiant(String identifiant);
}
