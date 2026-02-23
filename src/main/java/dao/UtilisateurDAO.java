package dao;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import bo.Utilisateur;

public class UtilisateurDAO {

    // ── Vérifier les identifiants ──────────────────────────────────────────
    public Utilisateur authenticate(String login, String motDePasse) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            Utilisateur u = (Utilisateur) session.createQuery(
                "FROM Utilisateur u WHERE u.login = :login AND u.motDePasse = :mdp"
            )
            .setParameter("login", login)
            .setParameter("mdp", motDePasse)
            .uniqueResult();
            tx.commit();
            session.close();
            return u;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        }
    }

    // ── Créer un utilisateur (utile pour initialiser la BD) ───────────────
    public void create(Utilisateur u) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.save(u);
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // ── Initialiser des comptes par défaut si la table est vide ──────────
    public void initCompteDefaut() {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            long count = (long) session.createQuery(
                "SELECT COUNT(u) FROM Utilisateur u"
            ).uniqueResult();
            if (count == 0) {
                session.save(new Utilisateur("admin", "admin123", "ADMIN"));
                session.save(new Utilisateur("user",  "user123",  "USER"));
                System.out.println("Comptes par défaut créés : admin / user");
            }
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }
}