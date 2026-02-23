package view;

import java.awt.EventQueue;
import java.awt.Font;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class Form_Main extends JFrame {

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;

    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try { new Form_Main().setVisible(true); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    public Form_Main() {
        setResizable(false);
        setTitle("Gestion Commerciale");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(100, 100, 564, 320);
        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        setContentPane(contentPane);
        contentPane.setLayout(null);

        // ── Panel info ────────────────────────────────────────────────────
        JPanel panel = new JPanel();
        panel.setBounds(29, 50, 511, 130);
        contentPane.add(panel);
        panel.setLayout(null);

        JLabel lbl1 = new JLabel("Ce projet est réalisé dans le cadre de la formation assurée au cycle d'ingénieur ILISI.");
        lbl1.setBounds(10, 20, 490, 18);
        panel.add(lbl1);

        JLabel lbl2 = new JLabel("Module JEE / Framework Hibernate.");
        lbl2.setBounds(10, 45, 309, 18);
        panel.add(lbl2);

        JLabel lbl3 = new JLabel("Réalisé et enseigné par Pr. Omar EL BEGGAR.");
        lbl3.setBounds(10, 70, 374, 18);
        panel.add(lbl3);

        JLabel lbl4 = new JLabel("Version enrichie : CRUD Produits + Historique + Tableau de Bord.");
        lbl4.setFont(new Font("Tahoma", Font.ITALIC, 11));
        lbl4.setBounds(10, 95, 490, 18);
        panel.add(lbl4);

        // ── Barre de menu ─────────────────────────────────────────────────
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBounds(0, 0, 200, 25);
        contentPane.add(menuBar);

        JMenu menu = new JMenu("Gestion Commerciale >");
        menuBar.add(menu);

        // ── Tableau de bord (nouveau, en premier) ─────────────────────────
        JMenuItem miDashboard = new JMenuItem(" Tableau de Bord");
        miDashboard.setFont(new Font("Tahoma", Font.BOLD, 12));
        miDashboard.addActionListener(e -> new Form_Dashboard().setVisible(true));
        menu.add(miDashboard);

        menu.addSeparator();

        // Gestion Clients
        JMenuItem miClient = new JMenuItem("Gestion Clients");
        miClient.addActionListener(e -> new Form_Client().setVisible(true));
        menu.add(miClient);

        // Gestion Produits
        JMenuItem miProduit = new JMenuItem("Gestion Produits");
        miProduit.addActionListener(e -> new Form_Produit().setVisible(true));
        menu.add(miProduit);

        menu.addSeparator();

        // Nouvelle Commande
        JMenuItem miCommande = new JMenuItem("Nouvelle Commande");
        miCommande.addActionListener(e -> new Form_Commande().setVisible(true));
        menu.add(miCommande);

        // Historique Commandes
        JMenuItem miHistorique = new JMenuItem("Historique des Commandes");
        miHistorique.addActionListener(e -> new Form_Historique().setVisible(true));
        menu.add(miHistorique);
        
        JMenuItem miRetour = new JMenuItem("Retour");
        miRetour.addActionListener(e -> new Form_Retour().setVisible(true));
        menu.add(miRetour);
        
        menu.addSeparator();

        // Fermer
        JMenuItem miFermer = new JMenuItem("Fermer");
        miFermer.addActionListener(e -> System.exit(0));
        menu.add(miFermer);
    }
}