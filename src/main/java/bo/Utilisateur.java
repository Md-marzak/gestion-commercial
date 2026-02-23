package bo;

import java.io.Serializable;
import jakarta.persistence.*;

@Entity
public class Utilisateur implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int id;

    @Column(unique = true, nullable = false)
    private String login;

    private String motDePasse;

    // Rôle : "ADMIN" ou "USER"
    private String role;

    public Utilisateur() {}

    public Utilisateur(String login, String motDePasse, String role) {
        this.login      = login;
        this.motDePasse = motDePasse;
        this.role       = role;
    }

    public int getId()                   { return id; }
    public void setId(int id)            { this.id = id; }
    public String getLogin()             { return login; }
    public void setLogin(String login)   { this.login = login; }
    public String getMotDePasse()        { return motDePasse; }
    public void setMotDePasse(String mp) { this.motDePasse = mp; }
    public String getRole()              { return role; }
    public void setRole(String role)     { this.role = role; }

    @Override
    public String toString() {
        return "Utilisateur [login=" + login + ", role=" + role + "]";
    }
}