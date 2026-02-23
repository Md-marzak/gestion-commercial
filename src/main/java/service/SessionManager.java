package service;

import bo.Utilisateur;

/**
 * Singleton qui garde en mémoire l'utilisateur connecté
 * pendant toute la durée de la session.
 */
public class SessionManager {

    private static SessionManager instance;
    private Utilisateur utilisateurConnecte;

    private SessionManager() {}

    public static SessionManager getInstance() {
        if (instance == null)
            instance = new SessionManager();
        return instance;
    }

    public void connecter(Utilisateur u) {
        this.utilisateurConnecte = u;
    }

    public void deconnecter() {
        this.utilisateurConnecte = null;
    }

    public Utilisateur getUtilisateur() {
        return utilisateurConnecte;
    }

    public boolean isAdmin() {
        return utilisateurConnecte != null &&
               "ADMIN".equals(utilisateurConnecte.getRole());
    }

    public boolean isConnecte() {
        return utilisateurConnecte != null;
    }
}