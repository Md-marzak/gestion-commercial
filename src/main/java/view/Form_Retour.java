package view;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Vector;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

import controller.RetourController;
import dto.CommandeDTO;
import dto.Ligne_CommandeDTO;
import dto.RetourDTO;

/**
 * ══════════════════════════════════════════════════════════════════════
 * COUCHE VUE — Gestion des Retours & Annulations
 * ══════════════════════════════════════════════════════════════════════
 *
 * Interface en deux parties :
 *
 *  PARTIE HAUTE  — Commandes actives (EN_COURS)
 *    → Sélectionner une commande pour voir son détail et agir dessus
 *
 *  PARTIE BASSE  — Historique des retours/annulations traités
 *
 * Actions disponibles :
 *   [Annuler la commande]   → type ANNULATION
 *   [Retour de commande]    → type RETOUR_TOTAL
 *
 * Respecte MVC : Form_Retour → RetourController → RetourService → DAO
 */
public class Form_Retour extends JFrame {

    private static final long serialVersionUID = 1L;

    // ── Couleurs ──────────────────────────────────────────────────────────
    private static final Color ROUGE      = new Color(185, 28,  28);
    private static final Color ORANGE     = new Color(180, 83,   9);
    private static final Color BLEU       = new Color( 30, 64, 175);
    private static final Color VERT_CLAIR = new Color(220, 252, 231);
    private static final Color ROUGE_CLAIR= new Color(254, 226, 226);
    private static final Color ORANGE_CLAIR=new Color(255, 237, 213);

    // ── Composants ────────────────────────────────────────────────────────
    private JTable  tableCommandes;  // Commandes actives
    private JTable  tableLignes;     // Lignes de la commande sélectionnée
    private JTable  tableRetours;    // Historique des retours
    private JLabel  lblTotalVal;
    private JLabel  lblStatutCmd;
    private JTextArea txtMotif;
    private JButton btnAnnuler;
    private JButton btnRetour;

    // ── Données ───────────────────────────────────────────────────────────
    private List<CommandeDTO> commandesActives;
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
    private final RetourController controller = new RetourController();

    // ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try { new Form_Retour().setVisible(true); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    // ── Constructeur ──────────────────────────────────────────────────────
    public Form_Retour() {
        setResizable(false);
        setTitle("Gestion des Retours & Annulations");
        setBounds(80, 40, 900, 760);

        JPanel contentPane = new JPanel(null);
        contentPane.setBorder(new EmptyBorder(8, 8, 8, 8));
        contentPane.setBackground(new Color(248, 250, 252));
        setContentPane(contentPane);

        // ── En-tête ───────────────────────────────────────────────────────
        JLabel lblTitre = new JLabel("Gestion des Retours & Annulations");
        lblTitre.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTitre.setForeground(ROUGE);
        lblTitre.setBounds(220, 8, 440, 26);
        contentPane.add(lblTitre);

        JButton btnRetour_nav = new JButton("← Retour");
        btnRetour_nav.setForeground(BLEU);
        btnRetour_nav.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnRetour_nav.setBounds(8, 8, 100, 26);
        contentPane.add(btnRetour_nav);

        JButton btnRafraichir = new JButton("⟳ Rafraîchir");
        btnRafraichir.setFont(new Font("Tahoma", Font.PLAIN, 11));
        btnRafraichir.setBounds(780, 8, 108, 26);
        contentPane.add(btnRafraichir);

        // ══ PANEL — Commandes actives ═════════════════════════════════════
        JPanel panelCommandes = new JPanel(null);
        panelCommandes.setBorder(new TitledBorder(
            new LineBorder(BLEU, 1), " Commandes actives (EN_COURS) ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Tahoma", Font.BOLD, 11), BLEU));
        panelCommandes.setBounds(8, 44, 880, 200);
        panelCommandes.setBackground(Color.WHITE);
        contentPane.add(panelCommandes);

        JScrollPane scrollCommandes = new JScrollPane();
        scrollCommandes.setBounds(8, 18, 864, 172);
        panelCommandes.add(scrollCommandes);

        tableCommandes = new JTable();
        tableCommandes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableCommandes.setFont(new Font("Tahoma", Font.PLAIN, 11));
        tableCommandes.setRowHeight(22);
        tableCommandes.setGridColor(new Color(220, 220, 220));
        scrollCommandes.setViewportView(tableCommandes);

        // ══ PANEL — Détail commande + motif + boutons ═════════════════════
        JPanel panelDetail = new JPanel(null);
        panelDetail.setBorder(new TitledBorder(
            new LineBorder(Color.GRAY, 1), " Détail de la commande sélectionnée ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Tahoma", Font.BOLD, 11), Color.DARK_GRAY));
        panelDetail.setBounds(8, 254, 580, 230);
        panelDetail.setBackground(Color.WHITE);
        contentPane.add(panelDetail);

        JScrollPane scrollLignes = new JScrollPane();
        scrollLignes.setBounds(8, 18, 564, 155);
        panelDetail.add(scrollLignes);

        tableLignes = new JTable();
        tableLignes.setFont(new Font("Tahoma", Font.PLAIN, 11));
        tableLignes.setRowHeight(22);
        tableLignes.setGridColor(new Color(220, 220, 220));
        scrollLignes.setViewportView(tableLignes);

        JLabel lblTotal = new JLabel("Total :");
        lblTotal.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTotal.setBounds(400, 180, 60, 22);
        panelDetail.add(lblTotal);

        lblTotalVal = new JLabel("0.00");
        lblTotalVal.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblTotalVal.setForeground(BLEU);
        lblTotalVal.setBounds(465, 180, 100, 22);
        panelDetail.add(lblTotalVal);

        lblStatutCmd = new JLabel("—");
        lblStatutCmd.setFont(new Font("Tahoma", Font.BOLD, 11));
        lblStatutCmd.setBounds(8, 182, 200, 22);
        panelDetail.add(lblStatutCmd);

        // ══ PANEL — Action (motif + boutons) ═════════════════════════════
        JPanel panelAction = new JPanel(null);
        panelAction.setBorder(new TitledBorder(
            new LineBorder(ROUGE, 1), " Action sur la commande sélectionnée ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Tahoma", Font.BOLD, 11), ROUGE));
        panelAction.setBounds(598, 254, 290, 230);
        panelAction.setBackground(Color.WHITE);
        contentPane.add(panelAction);

        JLabel lblMotif = new JLabel("Motif (obligatoire) :");
        lblMotif.setFont(new Font("Tahoma", Font.BOLD, 11));
        lblMotif.setBounds(10, 22, 170, 18);
        panelAction.add(lblMotif);

        txtMotif = new JTextArea();
        txtMotif.setFont(new Font("Tahoma", Font.PLAIN, 11));
        txtMotif.setLineWrap(true);
        txtMotif.setWrapStyleWord(true);
        txtMotif.setBorder(new LineBorder(Color.GRAY));
        JScrollPane scrollMotif = new JScrollPane(txtMotif);
        scrollMotif.setBounds(10, 44, 268, 80);
        panelAction.add(scrollMotif);

        btnAnnuler = new JButton("✕  Annuler la commande");
        btnAnnuler.setBackground(ROUGE_CLAIR);
        btnAnnuler.setForeground(ROUGE);
        btnAnnuler.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnAnnuler.setBounds(10, 138, 268, 32);
        btnAnnuler.setEnabled(false);
        panelAction.add(btnAnnuler);

        btnRetour = new JButton("↩  Retour de commande");
        btnRetour.setBackground(ORANGE_CLAIR);
        btnRetour.setForeground(ORANGE);
        btnRetour.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnRetour.setBounds(10, 180, 268, 32);
        btnRetour.setEnabled(false);
        panelAction.add(btnRetour);

        // ══ PANEL — Historique des retours ════════════════════════════════
        JPanel panelHistorique = new JPanel(null);
        panelHistorique.setBorder(new TitledBorder(
            new LineBorder(new Color(100, 100, 100), 1),
            " Historique des Retours & Annulations ",
            TitledBorder.LEFT, TitledBorder.TOP,
            new Font("Tahoma", Font.BOLD, 11), Color.DARK_GRAY));
        panelHistorique.setBounds(8, 498, 880, 210);
        panelHistorique.setBackground(Color.WHITE);
        contentPane.add(panelHistorique);

        JScrollPane scrollRetours = new JScrollPane();
        scrollRetours.setBounds(8, 18, 864, 180);
        panelHistorique.add(scrollRetours);

        tableRetours = new JTable();
        tableRetours.setFont(new Font("Tahoma", Font.PLAIN, 11));
        tableRetours.setRowHeight(22);
        tableRetours.setGridColor(new Color(220, 220, 220));
        scrollRetours.setViewportView(tableRetours);

        // ══════════════════════════════════════════════════════════════════
        // LISTENERS
        // ══════════════════════════════════════════════════════════════════

        // Sélection d'une commande → affiche ses lignes + active boutons
        tableCommandes.getSelectionModel().addListSelectionListener(
            (ListSelectionEvent e) -> {
                if (!e.getValueIsAdjusting()) {
                    int row = tableCommandes.getSelectedRow();
                    if (row >= 0 && commandesActives != null && row < commandesActives.size()) {
                        CommandeDTO cmd = commandesActives.get(row);
                        afficherLignesCommande(cmd);
                        btnAnnuler.setEnabled(true);
                        btnRetour.setEnabled(true);
                        lblStatutCmd.setText("Statut : " + cmd.getStatut());
                        lblStatutCmd.setForeground(BLEU);
                    }
                }
            }
        );

        // Bouton Annuler
        btnAnnuler.addActionListener(e -> {
            int row = tableCommandes.getSelectedRow();
            if (row < 0) return;
            CommandeDTO cmd = commandesActives.get(row);

            String motif = txtMotif.getText().trim();
            if (motif.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez saisir un motif avant de continuer.",
                    "Motif requis", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer l'annulation de la commande N° " + cmd.getIdcmd()
                + "\nClient : " + (cmd.getClient() != null ? cmd.getClient().getNom() : "—")
                + "\nTotal : " + String.format("%.2f MAD", cmd.getTotal()),
                "Confirmation Annulation",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    controller.annulerCommande(cmd.getIdcmd(), motif);
                    JOptionPane.showMessageDialog(this,
                        "Commande N° " + cmd.getIdcmd() + " annulée avec succès.\n"
                        + "Le stock des produits a été restauré.",
                        "Annulation effectuée", JOptionPane.INFORMATION_MESSAGE);
                    txtMotif.setText("");
                    chargerDonnees();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                        "Erreur : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Bouton Retour
        btnRetour.addActionListener(e -> {
            int row = tableCommandes.getSelectedRow();
            if (row < 0) return;
            CommandeDTO cmd = commandesActives.get(row);

            String motif = txtMotif.getText().trim();
            if (motif.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Veuillez saisir un motif avant de continuer.",
                    "Motif requis", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int confirm = JOptionPane.showConfirmDialog(this,
                "Confirmer le retour de la commande N° " + cmd.getIdcmd()
                + "\nClient : " + (cmd.getClient() != null ? cmd.getClient().getNom() : "—")
                + "\nTotal : " + String.format("%.2f MAD", cmd.getTotal()),
                "Confirmation Retour",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    controller.retournerCommande(cmd.getIdcmd(), motif);
                    JOptionPane.showMessageDialog(this,
                        "Retour de la commande N° " + cmd.getIdcmd() + " enregistré avec succès.\n"
                        + "Le stock des produits a été restauré.",
                        "Retour effectué", JOptionPane.INFORMATION_MESSAGE);
                    txtMotif.setText("");
                    chargerDonnees();
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this,
                        "Erreur : " + ex.getMessage(),
                        "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        // Bouton Retour navigation
        btnRetour_nav.addActionListener(e -> {
            dispose();
            new Form_Main().setVisible(true);
        });

        // Bouton Rafraîchir
        btnRafraichir.addActionListener(e -> chargerDonnees());

        // ── Chargement initial ────────────────────────────────────────────
        chargerDonnees();
    }

    // ══════════════════════════════════════════════════════════════════════
    // MÉTHODES PRIVÉES
    // ══════════════════════════════════════════════════════════════════════

    /** Charge (ou recharge) les deux tableaux depuis la BD via le Controller */
    private void chargerDonnees() {
        // Commandes actives
        commandesActives = controller.getCommandesActives();
        remplirTableCommandes(commandesActives);

        // Historique des retours
        List<RetourDTO> retours = controller.getAllRetours();
        remplirTableRetours(retours);

        // Réinitialiser le détail
        tableLignes.setModel(new DefaultTableModel());
        lblTotalVal.setText("0.00");
        lblStatutCmd.setText("—");
        btnAnnuler.setEnabled(false);
        btnRetour.setEnabled(false);
    }

    /** Remplit le tableau des commandes actives */
    private void remplirTableCommandes(List<CommandeDTO> liste) {
        Vector<String> cols = new Vector<>();
        cols.add("N° Commande");
        cols.add("Date");
        cols.add("Client");
        cols.add("Capital");
        cols.add("Nbre articles");
        cols.add("Total (MAD)");
        cols.add("Statut");

        Vector<Vector<Object>> data = new Vector<>();
        for (CommandeDTO c : liste) {
            Vector<Object> row = new Vector<>();
            row.add(c.getIdcmd());
            row.add(c.getDatecmd() != null ? sdf.format(c.getDatecmd()) : "—");
            row.add(c.getClient() != null ? c.getClient().getNom()     : "—");
            row.add(c.getClient() != null
                    ? String.format("%.2f", c.getClient().getCapital()) : "—");
            row.add(c.getLignes() != null ? c.getLignes().size() : 0);
            row.add(String.format("%.2f", c.getTotal()));
            row.add(c.getStatut());
            data.add(row);
        }

        tableCommandes.setModel(new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        });

        // Largeurs
        int[] widths = {90, 90, 160, 100, 100, 100, 90};
        for (int i = 0; i < widths.length; i++)
            tableCommandes.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Colorer la colonne Statut
        tableCommandes.getColumnModel().getColumn(6)
            .setCellRenderer((table, value, isSelected, hasFocus, row, col) -> {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setOpaque(true);
                label.setFont(new Font("Tahoma", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    switch (value != null ? value.toString() : "") {
                        case "EN_COURS"  : label.setBackground(VERT_CLAIR);   label.setForeground(new Color(22, 101, 52)); break;
                        case "ANNULEE"   : label.setBackground(ROUGE_CLAIR);  label.setForeground(ROUGE);  break;
                        case "RETOURNEE" : label.setBackground(ORANGE_CLAIR); label.setForeground(ORANGE); break;
                        default          : label.setBackground(Color.WHITE);
                    }
                } else {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                }
                return label;
            });
    }

    /** Affiche les lignes d'une commande dans le tableau du bas */
    private void afficherLignesCommande(CommandeDTO commande) {
        Vector<String> cols = new Vector<>();
        cols.add("Réf Produit");
        cols.add("Désignation");
        cols.add("Prix Unitaire");
        cols.add("Quantité");
        cols.add("Sous-Total");

        Vector<Vector<Object>> data = new Vector<>();
        float total = 0f;

        if (commande.getLignes() != null) {
            for (Ligne_CommandeDTO l : commande.getLignes()) {
                Vector<Object> row = new Vector<>();
                row.add(l.getProduit() != null ? l.getProduit().getId()      : "—");
                row.add(l.getProduit() != null ? l.getProduit().getLibelle() : "—");
                float prix = l.getProduit() != null ? l.getProduit().getPrix() : 0f;
                row.add(String.format("%.2f", prix));
                row.add(l.getQuantite());
                row.add(String.format("%.2f", l.getSous_total()));
                total += l.getSous_total();
                data.add(row);
            }
        }

        tableLignes.setModel(new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        });
        lblTotalVal.setText(String.format("%.2f", total));
    }

    /** Remplit le tableau de l'historique des retours */
    private void remplirTableRetours(List<RetourDTO> liste) {
        Vector<String> cols = new Vector<>();
        cols.add("N° Retour");
        cols.add("Date Retour");
        cols.add("Type");
        cols.add("N° Commande");
        cols.add("Client");
        cols.add("Motif");

        Vector<Vector<Object>> data = new Vector<>();
        for (RetourDTO r : liste) {
            Vector<Object> row = new Vector<>();
            row.add(r.getIdretour());
            row.add(r.getDateretour() != null ? sdf.format(r.getDateretour()) : "—");
            row.add(r.getType());
            row.add(r.getCommande() != null ? r.getCommande().getIdcmd()                             : "—");
            row.add(r.getCommande() != null && r.getCommande().getClient() != null
                    ? r.getCommande().getClient().getNom() : "—");
            row.add(r.getMotif());
            data.add(row);
        }

        tableRetours.setModel(new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        });

        int[] widths = {80, 90, 110, 110, 160, 300};
        for (int i = 0; i < widths.length && i < cols.size(); i++)
            tableRetours.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);

        // Colorer la colonne Type
        tableRetours.getColumnModel().getColumn(2)
            .setCellRenderer((table, value, isSelected, hasFocus, row, col) -> {
                JLabel label = new JLabel(value != null ? value.toString() : "");
                label.setOpaque(true);
                label.setFont(new Font("Tahoma", Font.BOLD, 11));
                label.setHorizontalAlignment(SwingConstants.CENTER);
                if (!isSelected) {
                    switch (value != null ? value.toString() : "") {
                        case "ANNULATION"    : label.setBackground(ROUGE_CLAIR);  label.setForeground(ROUGE);  break;
                        case "RETOUR_TOTAL"  : label.setBackground(ORANGE_CLAIR); label.setForeground(ORANGE); break;
                        default              : label.setBackground(Color.WHITE);
                    }
                } else {
                    label.setBackground(table.getSelectionBackground());
                    label.setForeground(table.getSelectionForeground());
                }
                return label;
            });
    }
}