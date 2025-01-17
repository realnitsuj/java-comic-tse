// backend/service/user/UserServiceImpl.java
package backend.service.user;

import backend.dao.UserComicRepository;
import backend.dao.UserRepository;
import backend.domain.Comic;
import backend.domain.ComicStatus;
import backend.domain.User;
import backend.domain.UserComic;
import backend.service.comic.ComicService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.sql.DataSource;
import java.util.List;

/**
 * Implémentation du service UserService pour gérer les opérations liées aux utilisateurs.
 */
@Service
@Transactional
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserComicRepository userComicRepository;
    private final ComicService comicService;
    private final DataSource dataSource;

    /**
     * Constructeur avec injection des dépendances.
     *
     * @param userRepository       Le repository pour accéder aux données des utilisateurs.
     * @param userComicRepository  Le repository pour accéder aux relations entre utilisateurs et comics.
     * @param comicService         Le service pour gérer les opérations sur les comics.
     * @param dataSource           La source de données principale.
     */
    @Autowired
    public UserServiceImpl(UserRepository userRepository,
                           UserComicRepository userComicRepository,
                           ComicService comicService,
                           @Qualifier("dataSource") DataSource dataSource) {
        this.userRepository = userRepository;
        this.userComicRepository = userComicRepository;
        this.comicService = comicService;
        this.dataSource = dataSource;
    }

    /**
     * Vérifie si un utilisateur existe dans la base de données.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @return true si l'utilisateur existe, false sinon.
     */
    @Override
    public boolean userExists(String identifiant) {
        return userRepository.existsById(identifiant);
    }

    /**
     * Ajoute un nouvel utilisateur à la base de données.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param motDePasse  Le mot de passe de l'utilisateur.
     * @throws IllegalArgumentException si l'utilisateur existe déjà.
     */
    @Override
    @Transactional
    public void addUser(String identifiant, String motDePasse) {
        if (userExists(identifiant)) {
            throw new IllegalArgumentException("Utilisateur déjà existant.");
        }
        User user = new User();
        user.setId(identifiant); // L'identifiant est une String
        user.setPassword(motDePasse);
        userRepository.save(user);
    }

    /**
     * Valide les informations de connexion d'un utilisateur.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param motDePasse  Le mot de passe fourni.
     * @return true si les informations sont valides, false sinon.
     */
    @Override
    public boolean validateUser(String identifiant, String motDePasse) {
        return userRepository.findById(identifiant)
                .map(user -> user.getPassword().equals(motDePasse))
                .orElse(false);
    }

    /**
     * Ajoute un comic à une liste spécifique de l'utilisateur.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param comic       L'objet Comic à ajouter (avec externalId défini).
     * @param status      Le statut de la liste (FAVORITE, TO_BUY, TO_READ, READING, READ).
     * @throws IllegalArgumentException si l'ID externe du comic est null.
     * @throws RuntimeException         si l'utilisateur n'existe pas ou si une autre erreur survient lors de l'ajout.
     */
    @Override
    @Transactional
    public void addComicToList(String identifiant, Comic comic, ComicStatus status) {
        // Vérifie que l'ID externe du comic est bien défini
        if (comic.getExternalId() == null) {
            throw new IllegalArgumentException("externalId du comic manquant.");
        }

        // Vérifie si le comic existe déjà, sinon le créer
        Comic existingComic = comicService.findComicByExternalId(comic.getExternalId());
        if (existingComic == null) {
            // Crée ou met à jour le comic dans la base de données
            existingComic = comicService.createOrUpdateComic(comic);
        }

        // Récupère l'utilisateur ou lance une exception si non trouvé
        User user = userRepository.findById(identifiant)
                .orElseThrow(() -> new RuntimeException("Utilisateur inexistant."));

        // Vérifie si le UserComic existe déjà pour éviter les doublons
        boolean exists = userComicRepository.existsByUserIdAndComicExternalId(identifiant, existingComic.getExternalId());
        if (exists) {
            throw new RuntimeException("Le comic est déjà dans la liste de l'utilisateur.");
        }

        // Crée une nouvelle instance de UserComic pour représenter la relation
        UserComic userComic = new UserComic();
        userComic.setComic(existingComic); // Comic avec externalId
        userComic.setStatus(status);
        userComic.setUser(user); // User avec ID String

        // Ajoute la relation à la liste des comics de l'utilisateur
        user.getUserComics().add(userComic);

        // Sauvegarde la relation via le repository
        userComicRepository.save(userComic);
    }

    /**
     * Récupère tous les comics d'un utilisateur ayant un statut spécifique.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param status      Le statut des comics à récupérer.
     * @return Une liste de UserComic correspondant au statut spécifié.
     * @throws RuntimeException si une erreur survient lors de la récupération.
     */
    @Override
    @Transactional(readOnly = true)
    public List<UserComic> getComicsByStatus(String identifiant, ComicStatus status) {
        return userComicRepository.findByUserIdAndStatus(identifiant, status);
    }
}
