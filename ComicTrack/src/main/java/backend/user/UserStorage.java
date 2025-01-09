package backend.user;

import java.util.HashMap;
import java.util.Map;

public class UserStorage {
    private static final Map<String, String> users = new HashMap<>();

    public static void addUser(String identifiant, String motDePasse) {
        users.put(identifiant, motDePasse);
    }

    public static boolean userExists(String identifiant) {
        return users.containsKey(identifiant);
    }

    public static boolean validateUser(String identifiant, String motDePasse) {
        return users.containsKey(identifiant) && users.get(identifiant).equals(motDePasse);
    }
}
