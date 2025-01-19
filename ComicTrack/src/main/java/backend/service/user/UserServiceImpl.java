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

import java.util.ArrayList;
import java.util.List;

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

    @Override
    public boolean userExists(String identifiant) {
        return userRepository.existsById(identifiant);
    }

    @Override
    @Transactional
    public void addUser(String identifiant, String motDePasse) {
        if (userExists(identifiant)) {
            throw new IllegalArgumentException("Utilisateur déjà existant.");
        }
        User user = new User();
        user.setId(identifiant);
        user.setPassword(motDePasse);
        userRepository.save(user);
    }

    @Override
    public boolean validateUser(String identifiant, String motDePasse) {
        return userRepository.findById(identifiant)
                .map(user -> user.getPassword().equals(motDePasse))
                .orElse(false);
    }

    @Override
    @Transactional
    public boolean addComicToList(String identifiant, Comic comic, ComicStatus status) {
        if (comic.getExternalId() == null) {
            throw new IllegalArgumentException("L'ID externe du comic est requis.");
        }

        Comic existingComic = comicService.findComicByExternalId(comic.getExternalId());
        if (existingComic == null) {
            existingComic = comicService.createOrUpdateComic(comic);
        }

        User user = userRepository.findById(identifiant)
                .orElseThrow(() -> new RuntimeException("Utilisateur inexistant."));

        // Vérifier si le comic est déjà dans cette liste spécifique
        boolean existsInList = userComicRepository.existsByUserIdAndComicExternalIdAndStatus(
                identifiant, existingComic.getExternalId(), status);

        if (existsInList) {
            return false; // Retourne false si le comic est déjà dans la liste
        }

        // Sinon, on l'ajoute
        UserComic userComic = new UserComic();
        userComic.setComic(existingComic);
        userComic.setStatus(status);
        userComic.setUser(user);

        userComicRepository.save(userComic);
        return true; // Retourne true si le comic est ajouté avec succès
    }


    @Override
    @Transactional(readOnly = true)
    public List<UserComic> getComicsByStatus(String identifiant, ComicStatus status) {
        return userComicRepository.findByUserIdAndStatus(identifiant, status);
    }

    /**
     * Supprime un comic d'une liste spécifique pour un utilisateur.
     *
     * @param identifiant L'identifiant de l'utilisateur.
     * @param comicId     L'identifiant externe du comic.
     * @param status      Le statut de la liste (FAVORITE, TO_BUY, etc.).
     * @throws RuntimeException si l'utilisateur ou le comic n'existe pas.
     */
    @Transactional
    public void removeComicFromList(String identifiant, Long comicId, ComicStatus status) {
        // Vérifie si le comic est déjà dans la liste spécifique
        boolean existsInList = userComicRepository.existsByUserIdAndComicExternalIdAndStatus(
                identifiant, comicId, status);

        if (!existsInList) {
            throw new RuntimeException("Le comic n'existe pas dans la liste : " + status);
        }

        // Supprime le comic de la liste spécifique
        userComicRepository.deleteByUserIdAndComicExternalIdAndStatus(identifiant, comicId, status);
    }
    
    @Override
    public List<Comic> getNextTitlesForUser(String userId) {
        List<UserComic> readComics = getComicsByStatus(userId, ComicStatus.READ);
        List<Comic> nextTitles = new ArrayList<>();
        for (UserComic userComic : readComics) {
            nextTitles.addAll(comicService.getNextTitlesInSeries(userComic.getComic().getExternalId()));
        }
        return nextTitles;
    }

}
