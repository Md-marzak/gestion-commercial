package controller;

import java.util.List;

import dto.CommandeDTO;
import dto.RetourDTO;
import service.RetourService;

/**
 * ══════════════════════════════════════════════════════════════════════
 * COUCHE CONTROLLER — Gestion des Retours & Annulations
 * ══════════════════════════════════════════════════════════════════════
 * La Vue (Form_Retour) appelle UNIQUEMENT ce Controller.
 * Jamais le Service ni le DAO directement.
 */
public class RetourController {

    private final RetourService service = new RetourService();

    // ── Annuler une commande ───────────────────────────────────────────────
    /**
     * Annule la commande identifiée par idcmd :
     *  - Restaure le stock des produits concernés
     *  - Passe le statut de la commande à ANNULEE
     *  - Enregistre un Retour de type ANNULATION en BD
     *
     * @param idcmd  ID de la commande à annuler
     * @param motif  Motif saisi par l'opérateur
     */
    public void annulerCommande(int idcmd, String motif) {
        service.annulerCommande(idcmd, motif);
    }

    // ── Retourner une commande ─────────────────────────────────────────────
    /**
     * Enregistre un retour total sur la commande identifiée par idcmd :
     *  - Restaure le stock des produits concernés
     *  - Passe le statut de la commande à RETOURNEE
     *  - Enregistre un Retour de type RETOUR_TOTAL en BD
     *
     * @param idcmd  ID de la commande retournée
     * @param motif  Motif saisi par l'opérateur
     */
    public void retournerCommande(int idcmd, String motif) {
        service.retournerCommande(idcmd, motif);
    }

    // ── Historique des retours ─────────────────────────────────────────────

    /** Retourne tous les retours/annulations enregistrés */
    public List<RetourDTO> getAllRetours() {
        return service.getAllRetours();
    }

    /** Retourne les retours liés à une commande précise */
    public List<RetourDTO> getRetoursByCommande(int idcmd) {
        return service.getRetoursByCommande(idcmd);
    }

    /** Retourne les commandes encore actives (EN_COURS) */
    public List<CommandeDTO> getCommandesActives() {
        return service.getCommandesActives();
    }
}