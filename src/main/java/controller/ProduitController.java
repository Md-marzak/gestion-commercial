package controller;

import java.util.List;
import dto.ProduitDTO;
import service.ProduitService;

public class ProduitController {

    public List<ProduitDTO> getAllProduit() {
        return new ProduitService().retreive();
    }

    public List<ProduitDTO> getAllProduitIncludingEmpty() {
        return new ProduitService().retreiveAll();
    }

    public ProduitDTO getProduitDTO(int id) {
        return new ProduitService().getProduitDTO(id);
    }

    public void ajouterProduit(ProduitDTO dto) {
        new ProduitService().create(dto);
    }

    public void modifierProduit(ProduitDTO dto, int id) {
        new ProduitService().update(dto, id);
    }

    public boolean supprimerProduit(int id) {
        return new ProduitService().delete(id);
    }

    public void decrease_stock() {
        new ProduitService().decrease_stock();
    }
}