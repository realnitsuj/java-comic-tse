package backend.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "users") // Nom de la table dans la base de données
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String identifiant; // ex: "username"

    @Column(nullable = false)
    private String motDePasse;  // ex: "password"

    // (Optionnel) Ajoutez d'autres champs : email, rôle, etc.

    public User() {
    }

    public User(String identifiant, String motDePasse) {
        this.identifiant = identifiant;
        this.motDePasse = motDePasse;
    }

    // --- Getters / Setters ---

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
}
