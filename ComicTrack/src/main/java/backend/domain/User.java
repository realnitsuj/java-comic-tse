package backend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Utilisation de IDENTITY pour SQLite
    private Long id;

    @Column(nullable = false, unique = true)
    private String identifiant;

    @Column(name = "mot_de_passe", nullable = false)
    private String motDePasse;

    // Constructeurs
    public User() {
    }

    public User(String identifiant, String motDePasse) {
        this.identifiant = identifiant;
        this.motDePasse = motDePasse;
    }

    // Getters et Setters

    public Long getId() {
        return id;
    }

    public String getIdentifiant() {
        return identifiant;
    }

    public void setIdentifiant(String identifiant) {
        this.identifiant = identifiant;
    }

    public String getMotDePasse() {
        return motDePasse;
    }

    public void setMotDePasse(String motDePasse) {
        this.motDePasse = motDePasse;
    }

    // Optionnel : toString, equals, hashCode
}
