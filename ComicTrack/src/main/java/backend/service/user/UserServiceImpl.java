package backend.service.user;

import backend.domain.User;
import backend.dao.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;

    @Autowired // Injection via le constructeur
    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public boolean userExists(String identifiant) {
        return userRepository.existsByIdentifiant(identifiant);
    }

    @Override
    @Transactional
    public void addUser(String identifiant, String motDePasse) {
        User user = new User(identifiant, motDePasse);
        userRepository.save(user);
    }

    @Override
    public boolean validateUser(String identifiant, String motDePasse) {
        User user = userRepository.findByIdentifiant(identifiant);
        if (user == null) {
            return false;
        }
        return user.getMotDePasse().equals(motDePasse);
    }
}
