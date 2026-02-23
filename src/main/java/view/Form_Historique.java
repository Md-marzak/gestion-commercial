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
import javax.swing.event.ListSelectionEvent;
import javax.swing.table.DefaultTableModel;

import controller.CommandeController; // ✅ Controller uniquement — respecte MVC
import dto.CommandeDTO;               // ✅ DTO uniquement — pas d'entités BO
import dto.Ligne_CommandeDTO;         // ✅ DTO uniquement — pas d'entités BO

/**
 * ══════════════════════════════════════════════════════════════════════
 * COUCHE VUE — Historique des Commandes
 * ══════════════════════════════════════════════════════════════════════
 * Affiche l'historique des commandes avec :
 *   - Un tableau supérieur : liste de toutes les commandes
 *   - Un tableau inférieur : détail des lignes de la commande sélectionnée
 *   - Un filtre par ID client
 *
 * Respecte l'architecture MVC :
 *   Form_Historique → CommandeController → CommandeService → CommandeDAO
 *
 * ⚠ Ne jamais appeler CommandeDAO directement depuis cette classe.
 */
public class Form_Historique extends JFrame {

    private static final long serialVersionUID = 1L;

    // ── Composants graphiques ─────────────────────────────────────────────
    private JPanel   contentPane;
    private JTable   tableCommandes;  // Tableau du haut : liste des commandes
    private JTable   tableLignes;     // Tableau du bas  : détail d'une commande
    private JTextField txtIdClient;   // Champ filtre par ID client
    private JLabel   lblTotalVal;     // Label affichant le total de la commande sélectionnée

    // ── Données ───────────────────────────────────────────────────────────
    // Liste des commandes affichées (DTOs — pas d'entités BO)
    private List<CommandeDTO> commandes;

    // Formateur de date pour l'affichage dd/MM/yyyy
    private final SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");

    // ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try { new Form_Historique().setVisible(true); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    // ── Constructeur ──────────────────────────────────────────────────────
    public Form_Historique() {
        setResizable(false);
        setTitle("Historique des Commandes");
        setBounds(100, 50, 780, 660);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // ── Titre ─────────────────────────────────────────────────────────
        JLabel lblTitre = new JLabel("Historique des Commandes");
        lblTitre.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTitre.setBounds(240, 8, 310, 25);
        contentPane.add(lblTitre);

        // ── Bouton Retour vers Form_Main ──────────────────────────────────
        JButton btnRetour = new JButton("← Retour");
        btnRetour.setForeground(new Color(30, 64, 175));
        btnRetour.setFont(new Font("Tahoma", Font.BOLD, 11));
        btnRetour.setBounds(10, 8, 100, 25);
        contentPane.add(btnRetour);

        // ══ Panel Filtre ══════════════════════════════════════════════════
        JPanel panelFiltre = new JPanel();
        panelFiltre.setBorder(new LineBorder(Color.BLACK));
        panelFiltre.setBounds(10, 40, 750, 50);
        contentPane.add(panelFiltre);
        panelFiltre.setLayout(null);

        JLabel lblFiltreClient = new JLabel("Filtrer par Id Client :");
        lblFiltreClient.setBounds(15, 15, 140, 20);
        panelFiltre.add(lblFiltreClient);

        txtIdClient = new JTextField();
        txtIdClient.setBounds(165, 13, 80, 24);
        panelFiltre.add(txtIdClient);

        JButton btnFiltrer = new JButton("Filtrer");
        btnFiltrer.setBounds(265, 12, 90, 26);
        panelFiltre.add(btnFiltrer);

        JButton btnTout = new JButton("Tout afficher");
        btnTout.setBounds(375, 12, 120, 26);
        panelFiltre.add(btnTout);

        // ══ Tableau des commandes (tableau supérieur) ═════════════════════
        JLabel lblCommandes = new JLabel("Liste des Commandes");
        lblCommandes.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblCommandes.setBounds(10, 100, 200, 18);
        contentPane.add(lblCommandes);

        JScrollPane scrollCommandes = new JScrollPane();
        scrollCommandes.setBounds(10, 120, 750, 190);
        contentPane.add(scrollCommandes);

        tableCommandes = new JTable();
        tableCommandes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableCommandes.setFont(new Font("Tahoma", Font.PLAIN, 11));
        tableCommandes.setRowHeight(22);
        scrollCommandes.setViewportView(tableCommandes);

        // ══ Tableau du détail (tableau inférieur) ═════════════════════════
        JLabel lblDetail = new JLabel("Détail de la commande sélectionnée");
        lblDetail.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblDetail.setBounds(10, 320, 280, 18);
        contentPane.add(lblDetail);

        JScrollPane scrollLignes = new JScrollPane();
        scrollLignes.setBounds(10, 340, 750, 190);
        contentPane.add(scrollLignes);

        tableLignes = new JTable();
        tableLignes.setFont(new Font("Tahoma", Font.PLAIN, 11));
        tableLignes.setRowHeight(22);
        scrollLignes.setViewportView(tableLignes);

        // ── Total de la commande sélectionnée ─────────────────────────────
        JLabel lblTotal = new JLabel("Total Commande :");
        lblTotal.setFont(new Font("Tahoma", Font.BOLD, 12));
        lblTotal.setBounds(560, 540, 145, 20);
        contentPane.add(lblTotal);

        lblTotalVal = new JLabel("0.0");
        lblTotalVal.setFont(new Font("Tahoma", Font.BOLD, 14));
        lblTotalVal.setForeground(Color.BLUE);
        lblTotalVal.setBounds(710, 540, 80, 20);
        contentPane.add(lblTotalVal);

        // ══════════════════════════════════════════════════════════════════
        // LISTENERS — Gestion des événements utilisateur
        // ══════════════════════════════════════════════════════════════════

        /**
         * Sélection d'une ligne dans le tableau des commandes :
         * Affiche les lignes de détail de la commande sélectionnée
         * dans le tableau inférieur.
         */
        tableCommandes.getSelectionModel().addListSelectionListener(
            (ListSelectionEvent e) -> {
                if (!e.getValueIsAdjusting()) {
                    int row = tableCommandes.getSelectedRow();
                    if (row >= 0 && commandes != null && row < commandes.size()) {
                        afficherLignes(commandes.get(row));
                    }
                }
            }
        );

        /**
         * Bouton Filtrer :
         * Récupère les commandes d'un client spécifique via le Controller.
         * ✅ Appel Controller — respecte MVC
         */
        btnFiltrer.addActionListener(e -> {
            String saisie = txtIdClient.getText().trim();
            try {
                int clientId = Integer.parseInt(saisie);
                // ✅ Via Controller → Service → DAO (respecte MVC)
                commandes = new CommandeController().getCommandesByClient(clientId);
                remplirTableCommandes(commandes);
                // Vider le tableau de détail
                tableLignes.setModel(new DefaultTableModel());
                lblTotalVal.setText("0.0");
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                    "Saisir un Id client valide (entier) !",
                    "Erreur", JOptionPane.ERROR_MESSAGE);
            }
        });

        /**
         * Bouton Tout afficher :
         * Recharge toutes les commandes sans filtre.
         */
        btnTout.addActionListener(e -> {
            txtIdClient.setText("");
            chargerToutesCommandes();
        });

        /**
         * Bouton Retour :
         * Ferme ce formulaire et retourne au menu principal (Form_Main).
         */
        btnRetour.addActionListener(e -> {
            dispose();                        // Ferme Form_Historique
            new Form_Main().setVisible(true); // Retourne au menu principal
        });

        // ── Chargement initial : afficher toutes les commandes ────────────
        chargerToutesCommandes();
    }

    // ══════════════════════════════════════════════════════════════════════
    // MÉTHODES PRIVÉES
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Charge toutes les commandes depuis le Controller et remplit le tableau.
     * Appelée au démarrage du formulaire et lors du clic sur "Tout afficher".
     * ✅ Via Controller → Service → DAO
     */
    private void chargerToutesCommandes() {
        commandes = new CommandeController().getAllCommandes();
        remplirTableCommandes(commandes);
        tableLignes.setModel(new DefaultTableModel());
        lblTotalVal.setText("0.0");
    }

    /**
     * Remplit le tableau supérieur avec la liste de CommandeDTO fournie.
     * Colonnes : N° Commande, Date, Client, Capital, Nbre Articles, Total.
     *
     * @param liste Liste de CommandeDTO à afficher
     */
    private void remplirTableCommandes(List<CommandeDTO> liste) {
        // Définition des colonnes
        Vector<String> cols = new Vector<>();
        cols.add("N° Commande");
        cols.add("Date");
        cols.add("Client");
        cols.add("Capital Client");
        cols.add("Nbre Articles");
        cols.add("Total (MAD)");

        // Construction des lignes à partir des DTOs
        Vector<Vector<Object>> data = new Vector<>();
        for (CommandeDTO c : liste) {
            Vector<Object> row = new Vector<>();
            row.add(c.getIdcmd());
            row.add(c.getDatecmd() != null ? sdf.format(c.getDatecmd()) : "—");
            row.add(c.getClient() != null ? c.getClient().getNom()     : "—");
            row.add(c.getClient() != null ? c.getClient().getCapital() : "—");
            row.add(c.getLignes() != null ? c.getLignes().size() : 0);
            row.add(String.format("%.2f", c.getTotal()));
            data.add(row);
        }

        // Modèle non éditable
        tableCommandes.setModel(new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        });

        // Ajustement des largeurs de colonnes
        tableCommandes.getColumnModel().getColumn(0).setPreferredWidth(90);
        tableCommandes.getColumnModel().getColumn(1).setPreferredWidth(90);
        tableCommandes.getColumnModel().getColumn(2).setPreferredWidth(160);
        tableCommandes.getColumnModel().getColumn(3).setPreferredWidth(110);
        tableCommandes.getColumnModel().getColumn(4).setPreferredWidth(100);
        tableCommandes.getColumnModel().getColumn(5).setPreferredWidth(100);
    }

    /**
     * Affiche les lignes de détail d'une CommandeDTO dans le tableau inférieur.
     * Colonnes : Réf Produit, Désignation, Prix Unitaire, Quantité, Sous-Total.
     * Calcule et affiche également le total de la commande.
     *
     * @param commande La CommandeDTO dont on veut afficher le détail
     */
    private void afficherLignes(CommandeDTO commande) {
        // Définition des colonnes du tableau de détail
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

        // Modèle non éditable
        tableLignes.setModel(new DefaultTableModel(data, cols) {
            public boolean isCellEditable(int r, int c) { return false; }
        });

        // Mise à jour du total affiché
        lblTotalVal.setText(String.format("%.2f", total));
    }
}