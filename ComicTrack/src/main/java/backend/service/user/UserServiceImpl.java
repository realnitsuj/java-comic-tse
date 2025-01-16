// backend/service/user/UserServiceImpl.java
package backend.service.user;

import backend.dao.UserRepository;
import backend.dao.UserComicRepository;
import backend.domain.Comic;
import backend.domain.ComicStatus;
import backend.domain.User;
import backend.domain.UserComic;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserComicRepository userComicRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository, UserComicRepository userComicRepository) {
        this.userRepository = userRepository;
        this.userComicRepository = userComicRepository;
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
     * @param identifiant   L'identifiant de l'utilisateur.
     * @param motDePasse    Le mot de passe de l'utilisateur.
     */
    @Override
    public void addUser(String identifiant, String motDePasse) {
        if(userExists(identifiant)) {
            throw new IllegalArgumentException("Utilisateur déjà existant.");
        }
        User user = new User();
        user.setId(identifiant); // identifiant est une String
        user.setPassword(motDePasse);
        userRepository.save(user);
    }

    /**
     * Valide les informations de connexion d'un utilisateur.
     *
     * @param identifiant   L'identifiant de l'utilisateur.
     * @param motDePasse    Le mot de passe fourni.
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
     * @param identifiant   L'identifiant de l'utilisateur.
     * @param comic         L'objet Comic à ajouter.
     * @param status        Le statut de la liste (FAVORITE, TO_BUY, TO_READ, READING, READ).
     */
    @Override
    public void addComicToList(String identifiant, Comic comic, ComicStatus status) {
        // Récupère l'utilisateur ou lance une exception si non trouvé
        User user = userRepository.findById(identifiant)
                .orElseThrow(() -> new RuntimeException("Utilisateur inexistant"));

        // Vérifie que l'ID du comic est bien défini
        if (comic.getId() == null) {
            throw new RuntimeException("ID du comic manquant");
        }

        // Crée une nouvelle instance de UserComic pour représenter la relation
        UserComic userComic = new UserComic();
        userComic.setComic(comic); // Comic avec ID Long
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
     * @param identifiant   L'identifiant de l'utilisateur.
     * @param status        Le statut des comics à récupérer.
     * @return Une liste de UserComic correspondant au statut spécifié.
     */
    @Override
    public List<UserComic> getComicsByStatus(String identifiant, ComicStatus status) {
        return userComicRepository.findByUserIdAndStatus(identifiant, status);
    }
}
