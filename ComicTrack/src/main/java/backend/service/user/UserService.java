// backend/service/user/UserService.java
package backend.service.user;

import backend.domain.Comic;
import backend.domain.ComicStatus;
import backend.domain.UserComic;

import java.util.List;

/**
 * Interface du service UserService pour gérer les opérations liées aux utilisateurs.
 */
public interface UserService {

    /**
     * Vérifie si un utilisateur existe dans la base de données.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @return true si l'utilisateur existe, false sinon.
     */
    boolean userExists(String identifiant);

    /**
     * Ajoute un nouvel utilisateur à la base de données.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param motDePasse  Le mot de passe de l'utilisateur.
     * @throws IllegalArgumentException si l'utilisateur existe déjà.
     */
    void addUser(String identifiant, String motDePasse);

    /**
     * Valide les informations de connexion d'un utilisateur.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param motDePasse  Le mot de passe fourni.
     * @return true si les informations sont valides, false sinon.
     */
    boolean validateUser(String identifiant, String motDePasse);

    /**
     * Ajoute un comic à une liste spécifique de l'utilisateur.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param comic       L'objet Comic à ajouter (avec externalId défini).
     * @param status      Le statut de la liste (FAVORITE, TO_BUY, TO_READ, READING, READ).
     * @throws IllegalArgumentException si l'ID externe du comic est null.
     * @throws RuntimeException         si l'utilisateur n'existe pas ou si une autre erreur survient lors de l'ajout.
     */
    boolean addComicToList(String identifiant, Comic comic, ComicStatus status);

    /**
     * Récupère tous les comics d'un utilisateur ayant un statut spécifique.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param status      Le statut des comics à récupérer.
     * @return Une liste de UserComic correspondant au statut spécifié.
     * @throws RuntimeException si une erreur survient lors de la récupération.
     */
    List<UserComic> getComicsByStatus(String identifiant, ComicStatus status);

	List<Comic> getNextTitlesForUser(String userId);
}
