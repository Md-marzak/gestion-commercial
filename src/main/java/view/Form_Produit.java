package view;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import controller.ProduitController;
import dto.ProduitDTO;
import exception.ProduitNotFoundException;

public class Form_Produit extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    // ── Champs de saisie ──────────────────────────────────────────────────
    private JTextField txtId;
    private JTextField txtLibelle;
    private JTextField txtPrix;
    private JTextField txtStock;

    // ── Boutons ───────────────────────────────────────────────────────────
    private JButton btnChercher;
    private JButton btnNouveau;
    private JButton btnAjouter;
    private JButton btnModifier;
    private JButton btnSupprimer;

    // ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try { new Form_Produit().setVisible(true); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    // ── Utilitaires ───────────────────────────────────────────────────────
    private void effacer() {
        txtId.setText("");
        txtLibelle.setText("");
        txtPrix.setText("");
        txtStock.setText("");
    }

    private void activerSaisie(boolean actif) {
        txtLibelle.setEnabled(actif);
        txtPrix.setEnabled(actif);
        txtStock.setEnabled(actif);
    }

    private boolean isDouble(String s) {
        try { Double.parseDouble(s); return true; }
        catch (NumberFormatException e) { return false; }
    }

    private boolean isInteger(String s) {
        try { Integer.parseInt(s); return true; }
        catch (NumberFormatException e) { return false; }
    }

    // ── Constructeur ──────────────────────────────────────────────────────
    public Form_Produit() {
        setResizable(false);
        setTitle("Gestion des Produits");
        setBounds(100, 100, 620, 380);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // ── Titre ─────────────────────────────────────────────────────────
        JLabel lblTitre = new JLabel("Gestion des Produits");
        lblTitre.setFont(new Font("Tahoma", Font.BOLD, 16));
        lblTitre.setBounds(200, 10, 250, 25);
        contentPane.add(lblTitre);

        // ══ Panel Recherche ═══════════════════════════════════════════════
        JPanel panelRecherche = new JPanel();
        panelRecherche.setBorder(new LineBorder(new Color(0, 0, 0)));
        panelRecherche.setBounds(47, 45, 510, 65);
        contentPane.add(panelRecherche);
        panelRecherche.setLayout(null);

        JLabel lblId = new JLabel("Id Produit");
        lblId.setBounds(15, 23, 75, 20);
        panelRecherche.add(lblId);

        txtId = new JTextField();
        txtId.setBounds(95, 22, 90, 22);
        panelRecherche.add(txtId);

        btnChercher = new JButton("Chercher");
        btnChercher.setBounds(210, 21, 110, 24);
        panelRecherche.add(btnChercher);

        btnNouveau = new JButton("Nouveau");
        btnNouveau.setBounds(345, 21, 100, 24);
        panelRecherche.add(btnNouveau);

        // ══ Panel Formulaire ══════════════════════════════════════════════
        JPanel panelForm = new JPanel();
        panelForm.setBorder(new LineBorder(new Color(0, 0, 0)));
        panelForm.setBounds(47, 125, 510, 190);
        contentPane.add(panelForm);
        panelForm.setLayout(null);

        // Libellé
        JLabel lblLibelle = new JLabel("Libellé");
        lblLibelle.setBounds(15, 20, 70, 18);
        panelForm.add(lblLibelle);

        txtLibelle = new JTextField();
        txtLibelle.setBounds(110, 18, 370, 22);
        txtLibelle.setEnabled(false);
        panelForm.add(txtLibelle);

        // Prix
        JLabel lblPrix = new JLabel("Prix Unitaire");
        lblPrix.setBounds(15, 58, 90, 18);
        panelForm.add(lblPrix);

        txtPrix = new JTextField();
        txtPrix.setBounds(110, 56, 160, 22);
        txtPrix.setEnabled(false);
        panelForm.add(txtPrix);

        // Stock
        JLabel lblStock = new JLabel("Quantité Stock");
        lblStock.setBounds(290, 58, 110, 18);
        panelForm.add(lblStock);

        txtStock = new JTextField();
        txtStock.setBounds(405, 56, 75, 22);
        txtStock.setEnabled(false);
        panelForm.add(txtStock);

        // ── Ligne séparatrice ──────────────────────────────────────────────
        JSeparator sep = new JSeparator();
        sep.setBounds(10, 100, 490, 5);
        panelForm.add(sep);

        // ── Boutons CRUD ──────────────────────────────────────────────────
        btnAjouter = new JButton("Ajouter");
        btnAjouter.setBounds(15, 120, 100, 26);
        btnAjouter.setEnabled(false);
        panelForm.add(btnAjouter);

        btnModifier = new JButton("Modifier");
        btnModifier.setBounds(155, 120, 100, 26);
        btnModifier.setEnabled(false);
        panelForm.add(btnModifier);

        btnSupprimer = new JButton("Supprimer");
        btnSupprimer.setForeground(Color.RED);
        btnSupprimer.setBounds(295, 120, 100, 26);
        btnSupprimer.setEnabled(false);
        panelForm.add(btnSupprimer);

        // ══════════════════════════════════════════════════════════════════
        // LISTENERS
        // ══════════════════════════════════════════════════════════════════

        // ── Nouveau ───────────────────────────────────────────────────────
        btnNouveau.addActionListener(e -> {
            effacer();
            activerSaisie(true);
            txtId.setText("");
            txtId.setEnabled(false);
            btnChercher.setEnabled(false);
            btnAjouter.setEnabled(true);
            btnModifier.setEnabled(false);
            btnSupprimer.setEnabled(false);
            txtLibelle.requestFocus();
        });

        // ── Chercher ──────────────────────────────────────────────────────
        btnChercher.addActionListener(e -> {
            if (!isInteger(txtId.getText())) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez saisir un Id valide (entier) !",
                    "Saisie invalide", JOptionPane.ERROR_MESSAGE);
                return;
            }
            try {
                ProduitDTO dto = new ProduitController()
                        .getProduitDTO(Integer.parseInt(txtId.getText()));
                txtLibelle.setText(dto.getLibelle());
                txtPrix.setText(String.valueOf(dto.getPrix()));
                txtStock.setText(String.valueOf(dto.getQtstock()));
                activerSaisie(true);
                btnAjouter.setEnabled(false);
                btnModifier.setEnabled(true);
                btnSupprimer.setEnabled(true);
            } catch (ProduitNotFoundException ex) {
                JOptionPane.showMessageDialog(null,
                    ex.getMessage(), "Introuvable", JOptionPane.ERROR_MESSAGE);
                effacer();
                activerSaisie(false);
            }
        });

        // ── Ajouter ───────────────────────────────────────────────────────
        btnAjouter.addActionListener(e -> {
            if (!validerSaisie()) return;
            ProduitDTO dto = new ProduitDTO();
            dto.setLibelle(txtLibelle.getText().trim());
            dto.setPrix(Float.parseFloat(txtPrix.getText()));
            dto.setQtstock(Integer.parseInt(txtStock.getText()));
            new ProduitController().ajouterProduit(dto);
            JOptionPane.showMessageDialog(null,
                "Produit ajouté avec succès !", "Succès",
                JOptionPane.INFORMATION_MESSAGE);
            reinitialiser();
        });

        // ── Modifier ──────────────────────────────────────────────────────
        btnModifier.addActionListener(e -> {
            if (!validerSaisie()) return;
            ProduitDTO dto = new ProduitDTO();
            dto.setLibelle(txtLibelle.getText().trim());
            dto.setPrix(Float.parseFloat(txtPrix.getText()));
            dto.setQtstock(Integer.parseInt(txtStock.getText()));
            new ProduitController().modifierProduit(dto,
                    Integer.parseInt(txtId.getText()));
            JOptionPane.showMessageDialog(null,
                "Produit modifié avec succès !", "Succès",
                JOptionPane.INFORMATION_MESSAGE);
            reinitialiser();
        });

        // ── Supprimer ─────────────────────────────────────────────────────
        btnSupprimer.addActionListener(e -> {
            int choix = JOptionPane.showConfirmDialog(null,
                "Êtes-vous sûr de vouloir supprimer ce produit ?",
                "Confirmation", JOptionPane.YES_NO_OPTION);
            if (choix == JOptionPane.YES_OPTION) {
                boolean ok = new ProduitController()
                        .supprimerProduit(Integer.parseInt(txtId.getText()));
                if (ok) {
                    JOptionPane.showMessageDialog(null,
                        "Produit supprimé avec succès !", "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                    reinitialiser();
                } else {
                    JOptionPane.showMessageDialog(null,
                        "Impossible de supprimer ce produit\n"
                        + "(il est lié à des commandes existantes).",
                        "Échec", JOptionPane.ERROR_MESSAGE);
                }
            }
        });
    }

    // ── Validation des champs ─────────────────────────────────────────────
    private boolean validerSaisie() {
        if (txtLibelle.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(null,
                "Le libellé est obligatoire !", "Validation",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!isDouble(txtPrix.getText())) {
            JOptionPane.showMessageDialog(null,
                "Le prix doit être un nombre réel !", "Validation",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        if (!isInteger(txtStock.getText()) ||
                Integer.parseInt(txtStock.getText()) < 0) {
            JOptionPane.showMessageDialog(null,
                "La quantité doit être un entier positif !", "Validation",
                JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    // ── Réinitialisation après action ─────────────────────────────────────
    private void reinitialiser() {
        effacer();
        activerSaisie(false);
        txtId.setEnabled(true);
        btnChercher.setEnabled(true);
        btnAjouter.setEnabled(false);
        btnModifier.setEnabled(false);
        btnSupprimer.setEnabled(false);
    }
}