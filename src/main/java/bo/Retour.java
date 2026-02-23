package bo;

import java.io.Serializable;
import java.util.Date;

import jakarta.persistence.*;

/**
 * ══════════════════════════════════════════════════════════════
 * ENTITÉ BO — Retour
 * ══════════════════════════════════════════════════════════════
 * Enregistre chaque retour ou annulation effectué sur une commande.
 *
 *  type   : ANNULATION | RETOUR_TOTAL | RETOUR_PARTIEL
 *  motif  : raison saisie par l'opérateur
 */
@Entity
public class Retour implements Serializable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private int idretour;

    private Date dateretour;

    /** ANNULATION | RETOUR_TOTAL | RETOUR_PARTIEL */
    private String type;

    private String motif;

    @ManyToOne
    @JoinColumn(name = "idcmd")
    private Commande commande;

    // ── Getters / Setters ──────────────────────────────────────────────────

    public int getIdretour()                        { return idretour; }
    public void setIdretour(int idretour)           { this.idretour = idretour; }

    public Date getDateretour()                     { return dateretour; }
    public void setDateretour(Date dateretour)      { this.dateretour = dateretour; }

    public String getType()                         { return type; }
    public void setType(String type)                { this.type = type; }

    public String getMotif()                        { return motif; }
    public void setMotif(String motif)              { this.motif = motif; }

    public Commande getCommande()                   { return commande; }
    public void setCommande(Commande commande)      { this.commande = commande; }

    // ── Constructeurs ──────────────────────────────────────────────────────

    public Retour(Date dateretour, String type, String motif, Commande commande) {
        this.dateretour = dateretour;
        this.type       = type;
        this.motif      = motif;
        this.commande   = commande;
    }

    public Retour() {}

    @Override
    public String toString() {
        return "Retour [id=" + idretour + ", type=" + type
                + ", motif=" + motif + ", commande=" + commande + "]";
    }
}