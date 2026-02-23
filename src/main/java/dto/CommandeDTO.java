package dto;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

/**
 * DTO Commande — version enrichie avec le champ statut
 * (EN_COURS | ANNULEE | RETOURNEE)
 */
public class CommandeDTO {

    private int    idcmd;
    private Date   datecmd;
    private float  total;

    /** EN_COURS | ANNULEE | RETOURNEE */
    private String statut = "EN_COURS";

    private ClientDTO            clientdto;
    private List<Ligne_CommandeDTO> lignes = new ArrayList<>();

    // ── Getters / Setters ──────────────────────────────────────────────────

    public int getIdcmd()                               { return idcmd; }
    public void setIdcmd(int idcmd)                     { this.idcmd = idcmd; }

    public Date getDatecmd()                            { return datecmd; }
    public void setDatecmd(Date datecmd)                { this.datecmd = datecmd; }

    public float getTotal()                             { return total; }
    public void setTotal(float total)                   { this.total = total; }

    public String getStatut()                           { return statut; }
    public void setStatut(String statut)                { this.statut = statut; }

    public ClientDTO getClient()                        { return clientdto; }
    public void setClient(ClientDTO clientdto)          { this.clientdto = clientdto; }

    public List<Ligne_CommandeDTO> getLignes()          { return lignes; }
    public void setLignes(List<Ligne_CommandeDTO> l)    { this.lignes = l; }

    // ── Constructeurs ──────────────────────────────────────────────────────

    public CommandeDTO(int idcmd, Date datecmd) {
        this.idcmd   = idcmd;
        this.datecmd = datecmd;
    }

    public CommandeDTO(Date date) { this.datecmd = date; }

    public CommandeDTO() {}

    @Override
    public String toString() {
        return "Commande [idcmd=" + idcmd + ", datecmd=" + datecmd
                + ", statut=" + statut + "]";
    }
}