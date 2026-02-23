package dao;

import java.util.ArrayList;
import java.util.List;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

import bo.Commande;
import bo.Ligne_Commande;

/**
 * CommandeDAO — version complète avec updateStatut
 */
public class CommandeDAO {

    // ── Enregistrer une commande avec ses lignes ───────────────────────────
    public void create(Commande commande) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.save(commande);
            for (Ligne_Commande l : commande.getLignes()) {
                l.setCommande(commande);
                session.saveOrUpdate(l);
            }
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // ── Récupérer toutes les commandes ─────────────────────────────────────
    public List<Commande> findAll() {
        Transaction tx = null;
        List<Commande> liste = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            liste = session.createQuery(
                "SELECT DISTINCT c FROM Commande c " +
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

    // ── Récupérer uniquement les commandes actives (EN_COURS) ──────────────
    public List<Commande> findAllActive() {
        Transaction tx = null;
        List<Commande> liste = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            liste = session.createQuery(
                "SELECT DISTINCT c FROM Commande c " +
                "LEFT JOIN FETCH c.client " +
                "LEFT JOIN FETCH c.lignes l " +
                "LEFT JOIN FETCH l.produit " +
                "WHERE c.statut = 'EN_COURS'"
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

    // ── Récupérer les commandes d'un client ────────────────────────────────
    public List<Commande> findByClientId(int clientId) {
        Transaction tx = null;
        List<Commande> liste = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            liste = session.createQuery(
                "SELECT DISTINCT c FROM Commande c " +
                "LEFT JOIN FETCH c.client cl " +
                "LEFT JOIN FETCH c.lignes l " +
                "LEFT JOIN FETCH l.produit " +
                "WHERE cl.id = :clientId"
            ).setParameter("clientId", clientId).list();
            tx.commit();
            session.close();
            return liste;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return liste;
        }
    }

    // ── NOUVEAU : Mettre à jour le statut d'une commande ───────────────────
    /**
     * Met à jour uniquement le statut de la commande (EN_COURS / ANNULEE / RETOURNEE).
     * Utilisé par RetourService après avoir traité un retour ou une annulation.
     *
     * @param idcmd  Identifiant de la commande
     * @param statut Nouveau statut : "ANNULEE" ou "RETOURNEE"
     */
    public void updateStatut(int idcmd, String statut) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.createQuery(
                "UPDATE Commande c SET c.statut = :statut WHERE c.idcmd = :idcmd"
            )
            .setParameter("statut", statut)
            .setParameter("idcmd", idcmd)
            .executeUpdate();
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // ── Chercher une commande par son ID ───────────────────────────────────
    public Commande findById(int idcmd) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            Commande c = session.createQuery(
                "SELECT DISTINCT c FROM Commande c " +
                "LEFT JOIN FETCH c.client " +
                "LEFT JOIN FETCH c.lignes l " +
                "LEFT JOIN FETCH l.produit " +
                "WHERE c.idcmd = :idcmd", Commande.class
            ).setParameter("idcmd", idcmd).uniqueResult();
            tx.commit();
            session.close();
            return c;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        }
    }
}