package dao;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import bo.Retour;

/**
 * ══════════════════════════════════════════════════════════════
 * COUCHE DAO — Retour
 * ══════════════════════════════════════════════════════════════
 * Accès base de données pour l'entité Retour.
 */
public class RetourDAO {

    // ── Enregistrer un nouveau retour ──────────────────────────────────────
    public void create(Retour retour) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.save(retour);
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // ── Récupérer tous les retours ─────────────────────────────────────────
    public List<Retour> findAll() {
        Transaction tx = null;
        List<Retour> liste = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            liste = session.createQuery(
            	    "SELECT DISTINCT r FROM Retour r " +
            	    "LEFT JOIN FETCH r.commande c " +
            	    "LEFT JOIN FETCH c.client " +
            	    "LEFT JOIN FETCH c.lignes l " +
            	    "LEFT JOIN FETCH l.produit"
            	).list();
            tx.commit();
            session.close();
            return liste;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return liste;
        }
    }

    // ── Récupérer les retours d'une commande précise ───────────────────────
    public List<Retour> findByCommandeId(int idcmd) {
        Transaction tx = null;
        List<Retour> liste = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            liste = session.createQuery(
                "FROM Retour r WHERE r.commande.idcmd = :idcmd"
            ).setParameter("idcmd", idcmd).list();
            tx.commit();
            session.close();
            return liste;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return liste;
        }
    }

    // ── Compter les retours par type ───────────────────────────────────────
    public long countByType(String type) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            long count = (long) session.createQuery(
                "SELECT COUNT(r) FROM Retour r WHERE r.type = :type"
            ).setParameter("type", type).uniqueResult();
            tx.commit();
            session.close();
            return count;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return 0;
        }
    }
}