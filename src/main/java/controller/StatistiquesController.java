package controller;

import java.util.Map;
import service.StatistiquesService;

/**
 * ══════════════════════════════════════════════════════
 * COUCHE CONTROLLER — Statistiques
 * ══════════════════════════════════════════════════════
 * Rôle : faire le lien entre Form_Dashboard (Vue) et
 * StatistiquesService (logique métier).
 * La Vue appelle uniquement ce Controller,
 * jamais le Service ni le DAO directement.
 */
public class StatistiquesController {

    // ── Délégation au Service ─────────────────────────────────────────────
    private final StatistiquesService service = new StatistiquesService();

    /** Retourne le nombre total de clients */
    public long countClients() {
        return service.countClients();
    }

    /** Retourne le nombre total de commandes */
    public long countCommandes() {
        return service.countCommandes();
    }

    /** Retourne le nombre total de produits */
    public long countProduits() {
        return service.countProduits();
    }

    /** Retourne le nombre de produits en rupture de stock */
    public long countRuptureStock() {
        return service.countRuptureStock();
    }

    /** Retourne le chiffre d'affaires total */
    public double chiffreAffairesTotal() {
        return service.chiffreAffairesTotal();
    }

    /** Retourne le Top 5 produits (libelle → quantité vendue) */
    public Map<String, Integer> top5Produits() {
        return service.top5Produits();
    }

    /** Retourne le Top 5 clients (nom → montant total) */
    public Map<String, Double> top5Clients() {
        return service.top5Clients();
    }
}