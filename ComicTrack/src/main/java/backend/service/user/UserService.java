package backend.service.user;

import backend.domain.User;

public interface UserService {

    User addUser(String identifiant, String motDePasse);

    boolean userExists(String identifiant);

    boolean validateUser(String identifiant, String motDePasse);
}
