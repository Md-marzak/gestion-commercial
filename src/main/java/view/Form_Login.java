package view;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;
import javax.swing.*;
import javax.swing.border.*;

import bo.Utilisateur;
import dao.UtilisateurDAO;
import service.SessionManager;

public class Form_Login extends JFrame {

    private static final long serialVersionUID = 1L;

    // Couleurs
    private static final Color BLEU_FONCE   = new Color(30,  64, 175);
    private static final Color BLEU_CLAIR   = new Color(59, 130, 246);
    private static final Color FOND_GRIS    = new Color(241, 245, 249);
    private static final Color TEXTE_GRIS   = new Color(100, 116, 139);
    private static final Color ROUGE_ERREUR = new Color(220,  38,  38);

    private JTextField     txtLogin;
    private JPasswordField txtMdp;
    private JLabel         lblErreur;
    private JButton        btnConnexion;

    // ─────────────────────────────────────────────────────────────────────
    public static void main(String[] args) {
        // Initialiser les comptes par défaut au démarrage
        new UtilisateurDAO().initCompteDefaut();
        EventQueue.invokeLater(() -> {
            try { new Form_Login().setVisible(true); }
            catch (Exception e) { e.printStackTrace(); }
        });
    }

    // ── Constructeur ──────────────────────────────────────────────────────
    public Form_Login() {
        setTitle("Connexion — Gestion Commerciale");
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setBounds(0, 0, 420, 520);
        setLocationRelativeTo(null);

        // ── Panneau principal avec dégradé ────────────────────────────────
        JPanel root = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                    0, 0, BLEU_FONCE,
                    getWidth(), getHeight(), BLEU_CLAIR);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        root.setLayout(null);
        setContentPane(root);

        // ── Logo / Icône ──────────────────────────────────────────────────
        JLabel lblIcon = new JLabel("🏢", SwingConstants.CENTER);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 52));
        lblIcon.setBounds(0, 35, 420, 70);
        root.add(lblIcon);

        JLabel lblAppName = new JLabel("Gestion Commerciale", SwingConstants.CENTER);
        lblAppName.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblAppName.setForeground(Color.WHITE);
        lblAppName.setBounds(0, 110, 420, 30);
        root.add(lblAppName);

        JLabel lblSub = new JLabel("Veuillez vous identifier pour continuer",
                                    SwingConstants.CENTER);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(new Color(186, 213, 250));
        lblSub.setBounds(0, 143, 420, 20);
        root.add(lblSub);

        // ── Carte blanche arrondie ────────────────────────────────────────
        JPanel card = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                g2.fill(new RoundRectangle2D.Float(0, 0,
                        getWidth(), getHeight(), 20, 20));
            }
        };
        card.setOpaque(false);
        card.setLayout(null);
        card.setBounds(30, 178, 360, 290);
        root.add(card);

        // ── Champ Login ───────────────────────────────────────────────────
        JLabel lblLogin = new JLabel("Identifiant");
        lblLogin.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblLogin.setForeground(TEXTE_GRIS);
        lblLogin.setBounds(25, 22, 310, 18);
        card.add(lblLogin);

        txtLogin = new JTextField();
        txtLogin.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtLogin.setBorder(new RoundedFieldBorder());
        txtLogin.setBackground(FOND_GRIS);
        txtLogin.setBounds(25, 43, 310, 38);
        card.add(txtLogin);

        // ── Champ Mot de Passe ────────────────────────────────────────────
        JLabel lblMdp = new JLabel("Mot de passe");
        lblMdp.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblMdp.setForeground(TEXTE_GRIS);
        lblMdp.setBounds(25, 95, 310, 18);
        card.add(lblMdp);

        txtMdp = new JPasswordField();
        txtMdp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtMdp.setBorder(new RoundedFieldBorder());
        txtMdp.setBackground(FOND_GRIS);
        txtMdp.setBounds(25, 116, 310, 38);
        card.add(txtMdp);

        // ── Message d'erreur ──────────────────────────────────────────────
        lblErreur = new JLabel("", SwingConstants.CENTER);
        lblErreur.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblErreur.setForeground(ROUGE_ERREUR);
        lblErreur.setBounds(10, 162, 340, 20);
        card.add(lblErreur);

        // ── Bouton Connexion ──────────────────────────────────────────────
        btnConnexion = new JButton("Se connecter") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                if (getModel().isPressed())
                    g2.setColor(BLEU_FONCE);
                else if (getModel().isRollover())
                    g2.setColor(new Color(37, 99, 235));
                else
                    g2.setColor(BLEU_CLAIR);
                g2.fill(new RoundRectangle2D.Float(0, 0,
                        getWidth(), getHeight(), 10, 10));
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth()  - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
                g2.dispose();
            }
        };
        btnConnexion.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnConnexion.setContentAreaFilled(false);
        btnConnexion.setBorderPainted(false);
        btnConnexion.setFocusPainted(false);
        btnConnexion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnConnexion.setBounds(25, 190, 310, 44);
        card.add(btnConnexion);

        // ── Comptes info ──────────────────────────────────────────────────
        JLabel lblInfo = new JLabel(
            "<html><center><font color='#94a3b8' size='2'>" +
            "admin / admin123 &nbsp;" +
            "</font></center></html>",
            SwingConstants.CENTER);
        lblInfo.setBounds(25, 240, 310, 30);
        card.add(lblInfo);

        // ══════════════════════════════════════════════════════════════════
        // ACTION : Connexion
        // ══════════════════════════════════════════════════════════════════
        ActionListener loginAction = e -> tenterConnexion();
        btnConnexion.addActionListener(loginAction);
        txtMdp.addActionListener(loginAction);   // Entrée dans le champ mdp
        txtLogin.addActionListener(e -> txtMdp.requestFocus());
    }

    // ── Logique de connexion ──────────────────────────────────────────────
    private void tenterConnexion() {
        String login = txtLogin.getText().trim();
        String mdp   = new String(txtMdp.getPassword()).trim();

        if (login.isEmpty() || mdp.isEmpty()) {
            lblErreur.setText("⚠ Veuillez remplir tous les champs.");
            return;
        }

        btnConnexion.setEnabled(false);
        lblErreur.setText("Connexion en cours...");
        lblErreur.setForeground(BLEU_CLAIR);

        // Exécuter en arrière-plan pour ne pas bloquer l'UI
        SwingWorker<Utilisateur, Void> worker = new SwingWorker<Utilisateur, Void>() {             
        	@Override
            protected Utilisateur doInBackground() {
                return new UtilisateurDAO().authenticate(login, mdp);
            }

            @Override
            protected void done() {
                try {
                    Utilisateur u = get();
                    if (u != null) {
                        SessionManager.getInstance().connecter(u);
                        dispose();
                        Form_Main main = new Form_Main();
                        main.setVisible(true);
                        // Afficher un message de bienvenue
                        JOptionPane.showMessageDialog(main,
                            "Bienvenue  " + u.getLogin() +
                            "  (rôle : " + u.getRole() + ")",
                            "Connexion réussie",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        lblErreur.setForeground(ROUGE_ERREUR);
                        lblErreur.setText("✗ Identifiants incorrects !");
                        txtMdp.setText("");
                        txtLogin.requestFocus();
                        btnConnexion.setEnabled(true);
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    lblErreur.setForeground(ROUGE_ERREUR);
                    lblErreur.setText("Erreur de connexion à la base.");
                    btnConnexion.setEnabled(true);
                }
            }
        };
        worker.execute();
    }

    // ── Bord arrondi pour champs de saisie ────────────────────────────────
    static class RoundedFieldBorder extends AbstractBorder {
        @Override
        public void paintBorder(Component c, Graphics g,
                                int x, int y, int w, int h) {
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(new Color(203, 213, 225));
            g2.setStroke(new BasicStroke(1.5f));
            g2.draw(new RoundRectangle2D.Float(x+1, y+1, w-3, h-3, 8, 8));
        }
        @Override
        public Insets getBorderInsets(Component c) {
            return new Insets(6, 12, 6, 12);
        }
    }
}