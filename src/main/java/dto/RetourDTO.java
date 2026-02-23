package dto;

import java.util.Date;

/**
 * DTO pour la couche présentation — Retour
 */
public class RetourDTO {

    private int       idretour;
    private Date      dateretour;
    private String    type;    // ANNULATION | RETOUR_TOTAL | RETOUR_PARTIEL
    private String    motif;
    private CommandeDTO commande;

    // ── Getters / Setters ──────────────────────────────────────────────────

    public int getIdretour()                        { return idretour; }
    public void setIdretour(int idretour)           { this.idretour = idretour; }

    public Date getDateretour()                     { return dateretour; }
    public void setDateretour(Date dateretour)      { this.dateretour = dateretour; }

    public String getType()                         { return type; }
    public void setType(String type)                { this.type = type; }

    public String getMotif()                        { return motif; }
    public void setMotif(String motif)              { this.motif = motif; }

    public CommandeDTO getCommande()                { return commande; }
    public void setCommande(CommandeDTO commande)   { this.commande = commande; }

    // ── Constructeurs ──────────────────────────────────────────────────────

    public RetourDTO(Date dateretour, String type, String motif, CommandeDTO commande) {
        this.dateretour = dateretour;
        this.type       = type;
        this.motif      = motif;
        this.commande   = commande;
    }

    public RetourDTO() {}

    @Override
    public String toString() {
        return "RetourDTO [id=" + idretour + ", type=" + type + ", motif=" + motif + "]";
    }
}