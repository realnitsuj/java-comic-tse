// backend/dao/UserRepository.java
package backend.dao;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import backend.domain.User;

/**
 * Repository pour l'entité User.
 * Fournit des méthodes CRUD ainsi que des méthodes de requête personnalisées.
 */
@Repository
public interface UserRepository extends JpaRepository<User, String> {

    /**
     * Recherche un utilisateur par son identifiant.
     *
     * @param id L'identifiant unique de l'utilisateur.
     * @return Un Optional contenant l'utilisateur si trouvé, sinon vide.
     */
    Optional<User> findById(String id);

    /**
     * Vérifie si un utilisateur existe par son identifiant.
     *
     * @param id L'identifiant unique de l'utilisateur.
     * @return true si l'utilisateur existe, false sinon.
     */
    boolean existsById(String id);

    // Ajoutez d'autres méthodes personnalisées si nécessaire
}
