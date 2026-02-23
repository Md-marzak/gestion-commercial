package service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import bo.Commande;
import bo.Ligne_Commande;
import bo.Produit;
import bo.Retour;
import dao.CommandeDAO;
import dao.ProduitDAO;
import dao.RetourDAO;
import dto.CommandeDTO;
import dto.RetourDTO;
import exception.CommandeNotFoundException;

/**
 * ══════════════════════════════════════════════════════════════════════
 * COUCHE SERVICE — Gestion des Retours & Annulations
 * ══════════════════════════════════════════════════════════════════════
 *
 * Trois opérations principales :
 *
 *   1. annulerCommande()    → statut = ANNULEE  + stock restauré intégralement
 *   2. retournerCommande()  → statut = RETOURNEE + stock restauré intégralement
 *   3. getAllRetours()       → historique de tous les retours
 *
 * Règles métier :
 *   - Seule une commande EN_COURS peut être annulée ou retournée.
 *   - Après traitement : un Retour est persisté en BD, le statut de la
 *     Commande est mis à jour, et le stock de chaque produit concerné
 *     est réintégré.
 */
public class RetourService {

    private final RetourDAO    retourDAO    = new RetourDAO();
    private final CommandeDAO  commandeDAO  = new CommandeDAO();
    private final ProduitDAO   produitDAO   = new ProduitDAO();

    // ════════════════════════════════════════════════════════════════════════
    // ANNULATION DE COMMANDE
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Annule une commande EN_COURS.
     *
     * @param idcmd  Identifiant de la commande
     * @param motif  Motif de l'annulation saisi par l'opérateur
     * @throws CommandeNotFoundException si la commande n'existe pas
     * @throws IllegalStateException     si la commande n'est pas EN_COURS
     */
    public void annulerCommande(int idcmd, String motif) {
        Commande commande = getCommandeOuException(idcmd);
        verifierStatutActif(commande);

        // 1. Restaurer le stock de tous les produits de la commande
        restaurerStock(commande);

        // 2. Mettre à jour le statut en BD
        commandeDAO.updateStatut(idcmd, "ANNULEE");

        // 3. Enregistrer le Retour en BD
        Retour retour = new Retour(new Date(), "ANNULATION", motif, commande);
        retourDAO.create(retour);
    }

    // ════════════════════════════════════════════════════════════════════════
    // RETOUR DE COMMANDE (total)
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Enregistre un retour total sur une commande EN_COURS.
     *
     * @param idcmd  Identifiant de la commande
     * @param motif  Motif du retour saisi par l'opérateur
     */
    public void retournerCommande(int idcmd, String motif) {
        Commande commande = getCommandeOuException(idcmd);
        verifierStatutActif(commande);

        // 1. Restaurer le stock
        restaurerStock(commande);

        // 2. Mettre à jour le statut en BD
        commandeDAO.updateStatut(idcmd, "RETOURNEE");

        // 3. Enregistrer le Retour en BD
        Retour retour = new Retour(new Date(), "RETOUR_TOTAL", motif, commande);
        retourDAO.create(retour);
    }

    // ════════════════════════════════════════════════════════════════════════
    // HISTORIQUE DES RETOURS
    // ════════════════════════════════════════════════════════════════════════

    /** Retourne tous les retours/annulations enregistrés */
    public List<RetourDTO> getAllRetours() {
        return retourDAO.findAll()
                .stream()
                .map(this::fromRetour)
                .collect(Collectors.toList());
    }

    /** Retourne les retours liés à une commande précise */
    public List<RetourDTO> getRetoursByCommande(int idcmd) {
        return retourDAO.findByCommandeId(idcmd)
                .stream()
                .map(this::fromRetour)
                .collect(Collectors.toList());
    }

    /** Récupère toutes les commandes actives (EN_COURS) sous forme de DTO */
    public List<CommandeDTO> getCommandesActives() {
        return commandeDAO.findAllActive()
                .stream()
                .map(c -> new CommandeService().fromCommande(c))
                .collect(Collectors.toList());
    }

    // ════════════════════════════════════════════════════════════════════════
    // MÉTHODES PRIVÉES
    // ════════════════════════════════════════════════════════════════════════

    /**
     * Restaure le stock de chaque produit en ajoutant les quantités
     * des lignes de la commande.
     */
    private void restaurerStock(Commande commande) {
        if (commande.getLignes() == null) return;
        for (Ligne_Commande ligne : commande.getLignes()) {
            Produit produit = ligne.getProduit();
            if (produit != null) {
                produit.setQtstock(produit.getQtstock() + ligne.getQuantite());
                produitDAO.update(produit);
            }
        }
    }

    /** Charge la commande depuis la BD ou lève une exception */
    private Commande getCommandeOuException(int idcmd) {
        Commande c = commandeDAO.findById(idcmd);
        if (c == null)
            throw new CommandeNotFoundException(
                "Commande introuvable pour l'ID : " + idcmd);
        return c;
    }

    /** Vérifie que la commande est EN_COURS, sinon lève une exception */
    private void verifierStatutActif(Commande commande) {
        if (!"EN_COURS".equals(commande.getStatut()))
            throw new IllegalStateException(
                "Cette commande ne peut pas être traitée (statut : "
                + commande.getStatut() + ").");
    }

    // ── Mappers BO → DTO ───────────────────────────────────────────────────

    public RetourDTO fromRetour(Retour retour) {
        RetourDTO dto = new RetourDTO();
        dto.setIdretour(retour.getIdretour());
        dto.setDateretour(retour.getDateretour());
        dto.setType(retour.getType());
        dto.setMotif(retour.getMotif());
        if (retour.getCommande() != null)
            dto.setCommande(new CommandeService().fromCommande(retour.getCommande()));
        return dto;
    }

    public Retour toRetour(RetourDTO dto) {
        Retour retour = new Retour();
        retour.setIdretour(dto.getIdretour());
        retour.setDateretour(dto.getDateretour());
        retour.setType(dto.getType());
        retour.setMotif(dto.getMotif());
        return retour;
    }
}