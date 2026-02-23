package service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;
import bo.Produit;
import dao.ProduitDAO;
import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;
import dto.ProduitDTO;
import exception.ProduitNotFoundException;

public class ProduitService implements ProduitServiceInterface {

    // ── Récupérer les produits en stock ───────────────────────────────────
    @Override
    public List<ProduitDTO> retreive() {
        return new ProduitDAO().retreive().stream()
                .map(this::fromProduit)
                .collect(Collectors.toList());
    }

    // ── Récupérer tous les produits ───────────────────────────────────────
    public List<ProduitDTO> retreiveAll() {
        return new ProduitDAO().retreiveAll().stream()
                .map(this::fromProduit)
                .collect(Collectors.toList());
    }

    // ── Chercher par ID ───────────────────────────────────────────────────
    public ProduitDTO getProduitDTO(int id) {
        Optional<Produit> produit = Optional.ofNullable(new ProduitDAO().findById(id));
        if (produit.isPresent())
            return fromProduit(produit.get());
        else
            throw new ProduitNotFoundException("Produit introuvable ! Veuillez choisir un autre Id.");
    }

    // ── Créer un produit ──────────────────────────────────────────────────
    public void create(ProduitDTO dto) {
        new ProduitDAO().create(toProduit(dto));
    }

    // ── Modifier un produit ───────────────────────────────────────────────
    public void update(ProduitDTO dto, int id) {
        ProduitDAO dao = new ProduitDAO();
        Optional<Produit> produit = Optional.ofNullable(dao.findById(id));
        if (produit.isPresent()) {
            Produit p = toProduit(dto);
            p.setId(id);
            dao.update(p);
        }
    }

    // ── Supprimer un produit ──────────────────────────────────────────────
    public boolean delete(int id) {
        ProduitDAO dao = new ProduitDAO();
        Produit p = dao.findById(id);
        if (p == null) return false;
        return dao.delete(p);
    }

    // ── Baisser le stock après commande ───────────────────────────────────
    public void decrease_stock() {
        CommandeDTO cmd = new CommandeService().getCommandeDTO();
        for (Ligne_CommandeDTO l : cmd.getLignes()) {
            ProduitDTO p = l.getProduit();
            p.setQtstock(p.getQtstock() - l.getQuantite());
            new ProduitDAO().update(toProduit(p));
        }
    }

    // ── Mappers ───────────────────────────────────────────────────────────
    public ProduitDTO fromProduit(Produit produit) {
        ProduitDTO dto = new ProduitDTO();
        dto.setId(produit.getId());
        dto.setLibelle(produit.getLibelle());
        dto.setPrix(produit.getPrix());
        dto.setQtstock(produit.getQtstock());
        return dto;
    }

    public Produit toProduit(ProduitDTO dto) {
        Produit produit = new Produit();
        produit.setId(dto.getId());
        produit.setLibelle(dto.getLibelle());
        produit.setPrix(dto.getPrix());
        produit.setQtstock(dto.getQtstock());
        return produit;
    }
}