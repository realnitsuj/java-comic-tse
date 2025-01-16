package backend.service.user;

import backend.domain.Comic;
import backend.domain.ComicStatus;
import backend.domain.UserComic;

import java.util.List;

public interface UserService {
    boolean userExists(String identifiant);
    void addUser(String identifiant, String motDePasse);
    boolean validateUser(String identifiant, String motDePasse);
    void addComicToList(String identifiant, Comic comic, ComicStatus status);
    List<UserComic> getComicsByStatus(String identifiant, ComicStatus status);
}
