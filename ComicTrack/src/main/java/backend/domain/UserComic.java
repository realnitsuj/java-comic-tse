// backend/domain/UserComic.java
package backend.domain;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(name = "user_comic", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "comic_id"})
})
public class UserComic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonBackReference // Empêche la sérialisation pour éviter la boucle infinie
    private User user;

    @ManyToOne(fetch = FetchType.EAGER) // Charger automatiquement le Comic associé
    @JoinColumn(name = "comic_id", nullable = false)
    @JsonManagedReference // Sérialise cette relation dans la réponse JSON
    private Comic comic;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ComicStatus status;

    // Getters et Setters

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Comic getComic() {
        return comic;
    }

    public void setComic(Comic comic) {
        this.comic = comic;
    }

    public ComicStatus getStatus() {
        return status;
    }

    public void setStatus(ComicStatus status) {
        this.status = status;
    }

    // Optionnel : toString, equals, hashCode

    @Override
    public String toString() {
        return "UserComic{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : "null") +
                ", comicExternalId=" + (comic != null ? comic.getExternalId() : "null") +
                ", status=" + status +
                '}';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;

        UserComic that = (UserComic) o;

        if (!user.equals(that.user)) return false;
        return comic.equals(that.comic);
    }

    @Override
    public int hashCode() {
        int result = user.hashCode();
        result = 31 * result + comic.hashCode();
        return result;
    }
}
