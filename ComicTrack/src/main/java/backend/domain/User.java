// backend/domain/User.java
package backend.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

/**
 * Entité représentant un utilisateur du système.
 */
@Entity
@Table(name = "users")
public class User {

    /**
     * Identifiant unique de l'utilisateur.
     */
    @Id
    @Column(name = "id", nullable = false, unique = true, updatable = false)
    private String id;

    /**
     * Mot de passe de l'utilisateur.
     * <p>
     * <strong>Note :</strong> Pour des raisons de sécurité, il est fortement recommandé de
     * stocker les mots de passe sous forme hachée. Le hachage des mots de passe devrait être
     * implémenté dans une étape ultérieure.
     * </p>
     */
    @JsonIgnore // Empêche la sérialisation du mot de passe en JSON
    @Column(name = "password", nullable = false)
    private String password;

    /**
     * Liste des relations entre l'utilisateur et les comics.
     */
    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonManagedReference // Sérialise cette relation dans la réponse JSON
    private List<UserComic> userComics = new ArrayList<>();

    /**
     * Constructeur par défaut requis par JPA.
     */
    public User() {
        // Constructeur par défaut
    }

    /**
     * Constructeur pour créer un utilisateur avec un identifiant et un mot de passe.
     *
     * @param id       Identifiant unique de l'utilisateur.
     * @param password Mot de passe de l'utilisateur.
     */
    public User(String id, String password) {
        this.id = id;
        this.password = password;
    }

    // Getters et Setters

    /**
     * Obtient l'identifiant de l'utilisateur.
     *
     * @return L'identifiant de l'utilisateur.
     */
    public String getId() {
        return id;
    }

    /**
     * Définit l'identifiant de l'utilisateur.
     *
     * @param id L'identifiant de l'utilisateur.
     */
    public void setId(String id) {
        this.id = id;
    }

    /**
     * Obtient le mot de passe de l'utilisateur.
     *
     * @return Le mot de passe de l'utilisateur.
     */
    public String getPassword() {
        return password;
    }

    /**
     * Définit le mot de passe de l'utilisateur.
     *
     * @param password Le mot de passe de l'utilisateur.
     */
    public void setPassword(String password) {
        this.password = password;
    }

    /**
     * Obtient la liste des relations entre l'utilisateur et les comics.
     *
     * @return La liste des relations UserComic.
     */
    public List<UserComic> getUserComics() {
        return userComics;
    }

    /**
     * Définit la liste des relations entre l'utilisateur et les comics.
     *
     * @param userComics La liste des relations UserComic.
     */
    public void setUserComics(List<UserComic> userComics) {
        this.userComics = userComics;
    }

    /**
     * Ajoute une relation entre l'utilisateur et un comic.
     *
     * @param userComic La relation UserComic à ajouter.
     */
    public void addUserComic(UserComic userComic) {
        userComics.add(userComic);
        userComic.setUser(this);
    }

    /**
     * Supprime une relation entre l'utilisateur et un comic.
     *
     * @param userComic La relation UserComic à supprimer.
     */
    public void removeUserComic(UserComic userComic) {
        userComics.remove(userComic);
        userComic.setUser(null);
    }

    // Méthodes optionnelles : toString, equals, hashCode

    /**
     * Fournit une représentation textuelle de l'utilisateur.
     *
     * @return Une chaîne représentant l'utilisateur.
     */
    @Override
    public String toString() {
        return "User{" +
                "id='" + id + '\'' +
                ", userComics=" + userComics.size() +
                '}';
    }

    /**
     * Compare cet utilisateur à un autre objet pour l'égalité.
     *
     * @param o L'objet à comparer.
     * @return true si les identifiants sont égaux, false sinon.
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        User user = (User) o;

        return Objects.equals(id, user.id);
    }

    /**
     * Génère un code de hachage basé sur l'identifiant de l'utilisateur.
     *
     * @return Le code de hachage de l'utilisateur.
     */
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
}
