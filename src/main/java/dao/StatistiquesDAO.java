package dao;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class StatistiquesDAO {

    // ── Nombre total de clients ───────────────────────────────────────────
    public long countClients() {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            long count = (long) session.createQuery("SELECT COUNT(c) FROM Client c").uniqueResult();
            tx.commit();
            session.close();
            return count;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return 0;
        }
    }

    // ── Nombre total de commandes ─────────────────────────────────────────
    public long countCommandes() {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            long count = (long) session.createQuery("SELECT COUNT(c) FROM Commande c").uniqueResult();
            tx.commit();
            session.close();
            return count;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return 0;
        }
    }

    // ── Nombre total de produits ──────────────────────────────────────────
    public long countProduits() {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            long count = (long) session.createQuery("SELECT COUNT(p) FROM Produit p").uniqueResult();
            tx.commit();
            session.close();
            return count;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return 0;
        }
    }

    // ── Chiffre d'affaires total (somme prix*qte de toutes les lignes) ────
    public double chiffreAffairesTotal() {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            Object result = session.createQuery(
                "SELECT SUM(l.quantite * l.produit.prix) FROM Ligne_Commande l where l.commande.statut= 'EN_COURS' "
            ).uniqueResult();
            tx.commit();
            session.close();
            return result != null ? ((Number) result).doubleValue() : 0.0;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return 0.0;
        }
    }

    // ── Top 5 produits les plus commandés ────────────────────────────────
    public Map<String, Integer> top5Produits() {
        Transaction tx = null;
        Map<String, Integer> map = new LinkedHashMap<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            List<Object[]> results = session.createQuery(
                "SELECT l.produit.libelle, SUM(l.quantite) " +
                "FROM Ligne_Commande l " +
                "GROUP BY l.produit.libelle " +
                "ORDER BY SUM(l.quantite) DESC"
            ).setMaxResults(5).list();
            tx.commit();
            session.close();
            for (Object[] row : results)
                map.put((String) row[0], ((Number) row[1]).intValue());
            return map;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return map;
        }
    }

    // ── Top 5 meilleurs clients (par montant total commandé) ──────────────
    public Map<String, Double> top5Clients() {
        Transaction tx = null;
        Map<String, Double> map = new LinkedHashMap<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            List<Object[]> results = session.createQuery(
                "SELECT c.client.nom, SUM(l.quantite * l.produit.prix) " +
                "FROM Commande c JOIN c.lignes l " +
                "GROUP BY c.client.nom " +
                "ORDER BY SUM(l.quantite * l.produit.prix) DESC"
            ).setMaxResults(5).list();
            tx.commit();
            session.close();
            for (Object[] row : results)
                map.put((String) row[0], ((Number) row[1]).doubleValue());
            return map;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return map;
        }
    }

    // ── Nombre de produits en rupture de stock ────────────────────────────
    public long countRuptureStock() {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            long count = (long) session.createQuery(
                "SELECT COUNT(p) FROM Produit p WHERE p.qtstock = 0"
            ).uniqueResult();
            tx.commit();
            session.close();
            return count;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            return 0;
        }
    }
}