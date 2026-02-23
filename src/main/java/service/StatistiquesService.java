package service;

import java.util.Map;
import dao.StatistiquesDAO;

/**
 * ══════════════════════════════════════════════════════
 * COUCHE SERVICE — Statistiques
 * ══════════════════════════════════════════════════════
 * Rôle : contenir la logique métier pour le tableau de bord.
 * Délègue toutes les requêtes BD au StatistiquesDAO.
 * La Vue (Form_Dashboard) NE DOIT PAS appeler StatistiquesDAO
 * directement → elle passe par StatistiquesController → ici.
 */
public class StatistiquesService {

    // ── Seul point d'accès à la BD pour les statistiques ─────────────────
    private final StatistiquesDAO dao = new StatistiquesDAO();

    /** Nombre total de clients enregistrés en BD */
    public long countClients() {
        return dao.countClients();
    }

    /** Nombre total de commandes enregistrées en BD */
    public long countCommandes() {
        return dao.countCommandes();
    }

    /** Nombre total de produits dans le catalogue */
    public long countProduits() {
        return dao.countProduits();
    }

    /** Nombre de produits en rupture de stock (qtstock = 0) */
    public long countRuptureStock() {
        return dao.countRuptureStock();
    }

    /** Chiffre d'affaires total = SUM(quantite * prix) sur toutes les lignes */
    public double chiffreAffairesTotal() {
        return dao.chiffreAffairesTotal();
    }

    /** Top 5 produits les plus commandés — Map<libelle, quantiteTotale> */
    public Map<String, Integer> top5Produits() {
        return dao.top5Produits();
    }

    /** Top 5 clients par montant total commandé — Map<nomClient, montantTotal> */
    public Map<String, Double> top5Clients() {
        return dao.top5Clients();
    }
}