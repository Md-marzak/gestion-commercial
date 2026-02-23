package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import java.util.*;
import javax.swing.*;
import javax.swing.border.*;

import controller.StatistiquesController; // ✅ Controller uniquement — plus de DAO direct

/**
 * ══════════════════════════════════════════════════════════════════════
 * COUCHE VUE — Tableau de Bord (Dashboard)
 * ══════════════════════════════════════════════════════════════════════
 * Affiche les statistiques générales de l'application :
 *   - 4 cartes KPI  : Clients, Commandes, Produits, Rupture Stock
 *   - 1 carte CA    : Chiffre d'Affaires total
 *   - 2 graphiques  : Top 5 Produits / Top 5 Clients (Java2D pur)
 *
 * Respecte l'architecture MVC :
 *   Form_Dashboard → StatistiquesController → StatistiquesService → StatistiquesDAO
 *
 * ⚠ Ne jamais appeler StatistiquesDAO directement depuis cette classe.
 */
public class Form_Dashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    // ── Palette de couleurs ───────────────────────────────────────────────
    private static final Color COULEUR_FOND       = new Color(245, 247, 251);
    private static final Color COULEUR_CARTE      = Color.WHITE;
    private static final Color COULEUR_BLEU       = new Color(52,  120, 246);
    private static final Color COULEUR_VERT       = new Color(34,  197, 94);
    private static final Color COULEUR_ORANGE     = new Color(249, 115, 22);
    private static final Color COULEUR_ROUGE      = new Color(239, 68,  68);
    private static final Color COULEUR_VIOLET     = new Color(139, 92,  246);
    private static final Color COULEUR_TITRE      = new Color(30,  41,  59);
    private static final Color COULEUR_SOUS_TITRE = new Color(100, 116, 139);

    /** Couleurs des barres dans les graphiques (cyclées par index) */
    private static final Color[] COULEURS_BARRES = {
        new Color(52,  120, 246),
        new Color(34,  197, 94),
        new Color(249, 115, 22),
        new Color(139, 92,  246),
        new Color(239, 68,  68)
    };

    // ── Controller MVC — SEUL point d'accès aux données ──────────────────
    // ✅ On n'instancie PLUS StatistiquesDAO ici (violation MVC corrigée)
    private final StatistiquesController ctrl = new StatistiquesController();

    // ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        EventQueue.invokeLater(() -> {
            try { new Form_Dashboard().setVisible(true); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    // ── Constructeur ──────────────────────────────────────────────────────
    public Form_Dashboard() {
        setTitle("Tableau de Bord — Gestion Commerciale");
        setResizable(false);
        setBounds(80, 40, 920, 680);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // ── Panneau racine avec fond coloré ───────────────────────────────
        JPanel root = new JPanel();
        root.setBackground(COULEUR_FOND);
        root.setLayout(null);
        setContentPane(root);

        // ══ En-tête bleu ══════════════════════════════════════════════════
        JPanel header = new JPanel();
        header.setBackground(COULEUR_BLEU);
        header.setBounds(0, 0, 920, 60);
        header.setLayout(null);
        root.add(header);

        JLabel lblTitre = new JLabel("📊  Tableau de Bord — Statistiques Générales");
        lblTitre.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitre.setForeground(Color.WHITE);
        lblTitre.setBounds(20, 15, 620, 30);
        header.add(lblTitre);

        // ── Bouton Retour vers Form_Main ──────────────────────────────────
        JButton btnRetour = new JButton("← Retour");
        btnRetour.setBounds(640, 15, 110, 30);
        btnRetour.setBackground(Color.WHITE);
        btnRetour.setForeground(COULEUR_BLEU);
        btnRetour.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRetour.setFocusPainted(false);
        btnRetour.setBorder(new RoundedBorder(8));
        btnRetour.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.add(btnRetour);

        // ── Bouton Actualiser ─────────────────────────────────────────────
        JButton btnActualiser = new JButton("↻  Actualiser");
        btnActualiser.setBounds(760, 15, 130, 30);
        btnActualiser.setBackground(Color.WHITE);
        btnActualiser.setForeground(COULEUR_BLEU);
        btnActualiser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnActualiser.setFocusPainted(false);
        btnActualiser.setBorder(new RoundedBorder(8));
        btnActualiser.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        header.add(btnActualiser);

        // ══ Panneau principal scrollable ══════════════════════════════════
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(COULEUR_FOND);
        mainPanel.setLayout(null);
        mainPanel.setPreferredSize(new Dimension(900, 900));

        JScrollPane scroll = new JScrollPane(mainPanel);
        scroll.setBounds(0, 60, 920, 620);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll);

        // ══ Ligne des 4 cartes KPI ════════════════════════════════════════
        // Dimensions et espacement des cartes
        int kpiY = 15, kpiW = 195, kpiH = 100, gap = 15;

        // ✅ Appels via Controller (pas de DAO direct)
        JPanel cardClients   = creerCarteKPI("Clients",       "👤",
                String.valueOf(ctrl.countClients()),      COULEUR_BLEU);
        JPanel cardCommandes = creerCarteKPI("Commandes",     "🛒",
                String.valueOf(ctrl.countCommandes()),    COULEUR_VERT);
        JPanel cardProduits  = creerCarteKPI("Produits",      "📦",
                String.valueOf(ctrl.countProduits()),     COULEUR_ORANGE);
        JPanel cardRupture   = creerCarteKPI("Rupture Stock", "⚠",
                String.valueOf(ctrl.countRuptureStock()), COULEUR_ROUGE);

        // Positionnement horizontal des 4 cartes
        cardClients.setBounds(gap,            kpiY, kpiW, kpiH);
        cardCommandes.setBounds(gap*2+kpiW,   kpiY, kpiW, kpiH);
        cardProduits.setBounds(gap*3+kpiW*2,  kpiY, kpiW, kpiH);
        cardRupture.setBounds(gap*4+kpiW*3,   kpiY, kpiW, kpiH);

        mainPanel.add(cardClients);
        mainPanel.add(cardCommandes);
        mainPanel.add(cardProduits);
        mainPanel.add(cardRupture);

        // ══ Carte Chiffre d'Affaires ══════════════════════════════════════
        // ✅ Via Controller
        double ca = ctrl.chiffreAffairesTotal();
        JPanel cardCA = creerCarteCA(ca);
        cardCA.setBounds(gap, kpiY + kpiH + gap, 875, 70);
        mainPanel.add(cardCA);

        // ══ Graphique : Top 5 Produits ════════════════════════════════════
        // ✅ Via Controller — retourne Map<libelle, quantiteTotale>
        Map<String, Integer> top5p = ctrl.top5Produits();
        BarChartPanel chartProduits = new BarChartPanel(
            "Top 5 Produits les plus commandés",
            top5p.keySet().toArray(new String[0]),
            top5p.values().stream().mapToDouble(Integer::doubleValue).toArray(),
            COULEURS_BARRES,
            "Quantité vendue"
        );
        chartProduits.setBounds(gap, kpiY + kpiH + 70 + gap*2, 430, 280);
        mainPanel.add(chartProduits);

        // ══ Graphique : Top 5 Clients ═════════════════════════════════════
        // ✅ Via Controller — retourne Map<nomClient, montantTotal>
        Map<String, Double> top5c = ctrl.top5Clients();
        BarChartPanel chartClients = new BarChartPanel(
            "Top 5 Clients (par montant commandé)",
            top5c.keySet().toArray(new String[0]),
            top5c.values().stream().mapToDouble(Double::doubleValue).toArray(),
            COULEURS_BARRES,
            "Montant (MAD)"
        );
        chartClients.setBounds(gap*2 + 430, kpiY + kpiH + 70 + gap*2, 430, 280);
        mainPanel.add(chartClients);

        // ══ Actions des boutons ═══════════════════════════════════════════

        // Actualiser : ferme et recrée le Dashboard pour recharger les données
        btnActualiser.addActionListener(e -> {
            dispose();
            new Form_Dashboard().setVisible(true);
        });

        // Retour : ferme le Dashboard et ouvre Form_Main
        btnRetour.addActionListener(e -> {
            dispose();                          // ferme le Dashboard
            new Form_Main().setVisible(true);   // retourne au menu principal
        });
    }

    // ══════════════════════════════════════════════════════════════════════
    // MÉTHODES DE CRÉATION DES COMPOSANTS GRAPHIQUES
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Crée une carte KPI avec :
     *  - une icône emoji
     *  - la valeur numérique en grand
     *  - un label descriptif
     *  - une barre colorée sur le bord gauche
     *
     * @param label   Texte descriptif affiché en bas de la carte
     * @param icon    Emoji affiché à gauche
     * @param valeur  Valeur numérique à afficher
     * @param couleur Couleur de la barre latérale
     */
    private JPanel creerCarteKPI(String label, String icon,
                                  String valeur, Color couleur) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // Fond blanc arrondi
                g2.setColor(COULEUR_CARTE);
                g2.fill(new RoundRectangle2D.Float(0, 0,
                        getWidth()-1, getHeight()-1, 14, 14));
                // Barre colorée sur le bord gauche
                g2.setColor(couleur);
                g2.fill(new RoundRectangle2D.Float(0, 0, 6, getHeight(), 6, 6));
            }
        };
        card.setOpaque(false);
        card.setLayout(null);

        // Icône
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 28));
        lblIcon.setBounds(15, 12, 40, 35);
        card.add(lblIcon);

        // Valeur numérique
        JLabel lblVal = new JLabel(valeur);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 26));
        lblVal.setForeground(COULEUR_TITRE);
        lblVal.setBounds(60, 10, 120, 35);
        card.add(lblVal);

        // Libellé descriptif
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblLabel.setForeground(COULEUR_SOUS_TITRE);
        lblLabel.setBounds(15, 62, 170, 20);
        card.add(lblLabel);

        return card;
    }

    /**
     * Crée la carte Chiffre d'Affaires avec un fond en dégradé violet.
     *
     * @param ca Valeur du chiffre d'affaires total
     */
    private JPanel creerCarteCA(double ca) {
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                // Dégradé violet → bleu clair
                GradientPaint gp = new GradientPaint(
                    0, 0, COULEUR_VIOLET,
                    getWidth(), 0, new Color(99, 155, 255));
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(0, 0,
                        getWidth()-1, getHeight()-1, 14, 14));
            }
        };
        card.setOpaque(false);
        card.setLayout(null);

        // Icône monnaie
        JLabel lblIcon = new JLabel("💰");
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 26));
        lblIcon.setBounds(15, 12, 40, 45);
        card.add(lblIcon);

        // Sous-titre
        JLabel lblSousTitre = new JLabel("Chiffre d'Affaires Total");
        lblSousTitre.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblSousTitre.setForeground(new Color(220, 230, 255));
        lblSousTitre.setBounds(60, 8, 300, 20);
        card.add(lblSousTitre);

        // Valeur du CA formatée avec séparateur de milliers
        JLabel lblVal = new JLabel(String.format("%,.2f  MAD", ca));
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblVal.setForeground(Color.WHITE);
        lblVal.setBounds(60, 28, 500, 38);
        card.add(lblVal);

        return card;
    }

    // ══════════════════════════════════════════════════════════════════════
    // COMPOSANT INTERNE : Diagramme en barres (Java2D pur — sans librairie)
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Panneau dessinant un diagramme en barres verticales.
     * Utilise uniquement Java2D (Graphics2D) — aucune dépendance externe.
     *
     * Fonctionnement :
     *  - paintComponent() est appelé par Swing à chaque repaint
     *  - On calcule la hauteur de chaque barre proportionnellement à maxVal
     *  - Chaque barre a un dégradé (couleur claire en haut → foncée en bas)
     */
    static class BarChartPanel extends JPanel {

        private final String   titre;       // Titre affiché en haut du graphique
        private final String[] labels;      // Étiquettes axe X (noms produits/clients)
        private final double[] valeurs;     // Valeurs numériques des barres
        private final Color[]  couleurs;    // Couleurs des barres (cyclées)
        private final String   uniteLabel;  // Unité affichée en bas à gauche

        BarChartPanel(String titre, String[] labels, double[] valeurs,
                      Color[] couleurs, String uniteLabel) {
            this.titre      = titre;
            this.labels     = labels;
            this.valeurs    = valeurs;
            this.couleurs   = couleurs;
            this.uniteLabel = uniteLabel;
            setOpaque(false);
        }

        /**
         * Méthode principale de dessin appelée par Swing.
         * Dessine : fond, titre, grille, barres avec dégradé, labels.
         */
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;

            // Antialiasing pour des bords nets
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                                RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth(), h = getHeight();

            // ── Fond blanc arrondi de la carte ────────────────────────────
            g2.setColor(COULEUR_CARTE);
            g2.fill(new RoundRectangle2D.Float(0, 0, w-1, h-1, 14, 14));

            // ── Titre du graphique ─────────────────────────────────────────
            g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
            g2.setColor(COULEUR_TITRE);
            g2.drawString(titre, 15, 25);

            // Cas sans données : afficher un message
            if (labels == null || labels.length == 0) {
                g2.setFont(new Font("Segoe UI", Font.ITALIC, 12));
                g2.setColor(COULEUR_SOUS_TITRE);
                g2.drawString("Aucune donnée disponible", 80, h / 2);
                return;
            }

            // ── Marges internes du graphique ──────────────────────────────
            int marginLeft  = 55;  // Espace pour les valeurs axe Y
            int marginRight = 20;
            int marginTop   = 45;  // Espace pour le titre
            int marginBot   = 65;  // Espace pour les labels axe X
            int chartW = w - marginLeft - marginRight;
            int chartH = h - marginTop  - marginBot;

            // ── Calcul de la valeur maximale pour l'échelle ───────────────
            double maxVal = 0;
            for (double v : valeurs) if (v > maxVal) maxVal = v;
            if (maxVal == 0) maxVal = 1; // Évite la division par zéro

            // ── Grille horizontale (lignes pointillées) ───────────────────
            int nbLignes = 4;
            g2.setStroke(new BasicStroke(0.6f, BasicStroke.CAP_BUTT,
                         BasicStroke.JOIN_MITER, 10f, new float[]{4f}, 0f));
            g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));

            for (int i = 0; i <= nbLignes; i++) {
                double fraction = (double) i / nbLignes;
                int yLine = marginTop + chartH - (int)(fraction * chartH);

                // Ligne de grille
                g2.setColor(new Color(220, 228, 240));
                g2.drawLine(marginLeft, yLine, marginLeft + chartW, yLine);

                // Valeur sur l'axe Y (format court si >= 1000)
                g2.setColor(COULEUR_SOUS_TITRE);
                double val = fraction * maxVal;
                String txt = val >= 1000
                    ? String.format("%.0fk", val / 1000)
                    : String.format("%.0f", val);
                g2.drawString(txt, 5, yLine + 4);
            }

            // Remettre un trait plein pour les barres
            g2.setStroke(new BasicStroke(1f));

            // ── Dessin des barres ─────────────────────────────────────────
            int n    = labels.length;
            int barW = Math.min(50, (chartW / n) - 14); // Largeur d'une barre
            int slotW = chartW / n;                      // Espace alloué par barre

            for (int i = 0; i < n; i++) {
                // Hauteur proportionnelle à la valeur maximale
                int barH = (int)(valeurs[i] / maxVal * chartH);
                int x    = marginLeft + i * slotW + (slotW - barW) / 2;
                int y    = marginTop + chartH - barH;

                // Dégradé : couleur claire en haut, foncée en bas
                Color base  = couleurs[i % couleurs.length];
                GradientPaint gp = new GradientPaint(
                    x, y,      base.brighter(),
                    x, y+barH, base);
                g2.setPaint(gp);
                g2.fill(new RoundRectangle2D.Float(x, y, barW, barH, 6, 6));

                // Valeur affichée au-dessus de la barre
                g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
                g2.setColor(COULEUR_TITRE);
                String sv = valeurs[i] >= 1000
                    ? String.format("%.1fk", valeurs[i] / 1000)
                    : String.format("%.0f", valeurs[i]);
                int svW = g2.getFontMetrics().stringWidth(sv);
                g2.drawString(sv, x + barW/2 - svW/2, y - 4);

                // Label axe X (tronqué si > 12 caractères)
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
                g2.setColor(COULEUR_SOUS_TITRE);
                String lbl = labels[i].length() > 12
                    ? labels[i].substring(0, 11) + "…" : labels[i];
                int lblW = g2.getFontMetrics().stringWidth(lbl);
                g2.drawString(lbl, x + barW/2 - lblW/2, marginTop + chartH + 16);
            }

            // ── Légende de l'unité en bas à gauche ───────────────────────
            g2.setFont(new Font("Segoe UI", Font.ITALIC, 10));
            g2.setColor(COULEUR_SOUS_TITRE);
            g2.drawString(uniteLabel, marginLeft, h - 8);
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    // COMPOSANT INTERNE : Bord arrondi pour les boutons
    // ══════════════════════════════════════════════════════════════════════

    /**
     * Border personnalisé avec coins arrondis.
     * Utilisé pour les boutons Retour et Actualiser dans l'en-tête.
     */
    static class RoundedBorder extends AbstractBorder {
        private final int radius;

        RoundedBorder(int radius) { this.radius = radius; }

        @Override
        public void paintBorder(Component c, Graphics g,
                                int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(COULEUR_BLEU);
            g2.draw(new RoundRectangle2D.Float(x, y, w-1, h-1, radius, radius));
        }

        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(4, 10, 4, 10);
        }
    }
}