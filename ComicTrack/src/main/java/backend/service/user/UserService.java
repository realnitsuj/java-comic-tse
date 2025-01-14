package backend.service.user;

public interface UserService {
    boolean userExists(String identifiant);
    void addUser(String identifiant, String motDePasse);
    boolean validateUser(String identifiant, String motDePasse);
}
