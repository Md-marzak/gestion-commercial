package dao;

import java.util.ArrayList;
import java.util.List;
import org.hibernate.HibernateException;
import org.hibernate.Session;
import org.hibernate.Transaction;
import bo.Produit;

public class ProduitDAO {

    // ── Récupérer tous les produits en stock ──────────────────────────────
    public List<Produit> retreive() {
        Transaction tx = null;
        List<Produit> liste = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            liste = session.createQuery("From Produit P where P.qtstock > 0").list();
            tx.commit();
            session.close();
            return liste;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return liste;
        }
    }

    // ── Récupérer TOUS les produits (y compris stock=0) ───────────────────
    public List<Produit> retreiveAll() {
        Transaction tx = null;
        List<Produit> liste = new ArrayList<>();
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            liste = session.createQuery("From Produit").list();
            tx.commit();
            session.close();
            return liste;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return liste;
        }
    }

    // ── Chercher un produit par son ID ────────────────────────────────────
    public Produit findById(int id) {
        Transaction tx = null;
        Produit p = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            p = session.find(Produit.class, id);
            tx.commit();
            session.close();
            return p;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return null;
        }
    }

    // ── Ajouter un produit ────────────────────────────────────────────────
    public void create(Produit produit) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.save(produit);
            tx.commit();
            session.close();
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // ── Modifier un produit ───────────────────────────────────────────────
    public void update(Produit produit) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.update(produit);
            tx.commit();
            session.close();
            System.out.println("Produit modifié : " + produit.getId());
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    // ── Supprimer un produit ──────────────────────────────────────────────
    public boolean delete(Produit produit) {
        Transaction tx = null;
        try {
            Session session = HibernateUtil.getSessionFactory().openSession();
            tx = session.beginTransaction();
            session.delete(produit);
            tx.commit();
            session.close();
            return true;
        } catch (HibernateException e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
            return false;
        }
    }
}