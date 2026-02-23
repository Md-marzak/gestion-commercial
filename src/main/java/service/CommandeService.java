package service;

import java.util.List;
import java.util.stream.Collectors;

import bo.Commande;
import bo.Ligne_Commande;
import dao.CommandeDAO;
import dto.ClientDTO;
import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;
import dto.ProduitDTO;

public class CommandeService {

    private static CommandeDTO cmd;

    public static CommandeDTO createCommandDTO() {
        if (cmd == null) cmd = new CommandeDTO();
        return cmd;
    }

    public CommandeDTO getCommandeDTO() {
        return cmd;
    }

    public void addLigne(Ligne_CommandeDTO ligne) {
        cmd.getLignes().add(ligne);
        float total = 0;
        for (Ligne_CommandeDTO l : cmd.getLignes()) {
            total += l.getSous_total();
        }
        cmd.setTotal(total);
    }

    public void addClient(ClientDTO dto) {
        cmd.setClient(dto);
    }

    public void save(CommandeDTO commandedto) {
        new CommandeDAO().create(this.toCommande(commandedto));
    }

    public void initialiserCommande() {
        cmd = null;
        createCommandDTO();
    }

    // ── NOUVEAU : récupérer toutes les commandes en DTOs ─────────────────
    public List<CommandeDTO> getAllCommandes() {
        return new CommandeDAO().findAll()
                .stream()
                .map(this::fromCommande)
                .collect(Collectors.toList());
    }

    // ── NOUVEAU : récupérer les commandes d'un client en DTOs ─────────────
    public List<CommandeDTO> getCommandesByClient(int clientId) {
        return new CommandeDAO().findByClientId(clientId)
                .stream()
                .map(this::fromCommande)
                .collect(Collectors.toList());
    }

    // ── Conversion BO → DTO ───────────────────────────────────────────────
    public CommandeDTO fromCommande(Commande c) {
        CommandeDTO dto = new CommandeDTO();
        dto.setIdcmd(c.getIdcmd());
        dto.setDatecmd(c.getDatecmd());

        if (c.getClient() != null) {
            ClientDTO clientDTO = new ClientDTO();
            clientDTO.setId(c.getClient().getId());
            clientDTO.setNom(c.getClient().getNom());
            clientDTO.setCapital(c.getClient().getCapital());
            clientDTO.setAdresse(c.getClient().getAdresse());
            dto.setClient(clientDTO);
        }

        if (c.getLignes() != null) {
            List<Ligne_CommandeDTO> lignesDTO = c.getLignes().stream().map(l -> {
                Ligne_CommandeDTO ldto = new Ligne_CommandeDTO();
                ldto.setIdligne(l.getIdligne());
                ldto.setQuantite(l.getQuantite());
                if (l.getProduit() != null) {
                    ProduitDTO pdto = new ProduitDTO();
                    pdto.setId(l.getProduit().getId());
                    pdto.setLibelle(l.getProduit().getLibelle());
                    pdto.setPrix(l.getProduit().getPrix());
                    pdto.setQtstock(l.getProduit().getQtstock());
                    ldto.setProduit(pdto);
                    ldto.setSous_total(l.getQuantite() * l.getProduit().getPrix());
                }
                return ldto;
            }).collect(Collectors.toList());

            dto.setLignes(lignesDTO);

            float total = (float) lignesDTO.stream()
                    .mapToDouble(Ligne_CommandeDTO::getSous_total).sum();
            dto.setTotal(total);
        }

        return dto;
    }

    // ── Conversion DTO → BO ───────────────────────────────────────────────
    public Commande toCommande(CommandeDTO commandedto) {
        Commande commande = new Commande();
        commande.setDatecmd(commandedto.getDatecmd());
        commande.setClient(new ClientService().toClient(commandedto.getClient()));
        commande.setLignes(commandedto.getLignes().stream()
                .map(ldto -> new Ligne_CommandeService().toLigne(ldto))
                .collect(Collectors.toList()));
        commande.setTotal(commandedto.getTotal());
        return commande;
    }
}