package backend.service.user;

import backend.dao.UserRepository;
import backend.domain.User;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public User addUser(String identifiant, String motDePasse) {
        // TODO : idéalement, il faudrait hasher le mot de passe avant de le stocker
        User user = new User(identifiant, motDePasse);
        return userRepository.save(user);
    }

    @Override
    public boolean userExists(String identifiant) {
        return userRepository.findByIdentifiant(identifiant) != null;
    }

    @Override
    public boolean validateUser(String identifiant, String motDePasse) {
        User user = userRepository.findByIdentifiant(identifiant);
        if (user == null) {
            return false;
        }
        // TODO : ici aussi, comparez un hash (dans un vrai système)
        return user.getMotDePasse().equals(motDePasse);
    }
}
