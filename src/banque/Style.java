package banque;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.io.File;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

// Couleurs, polices et composants de l'application (thème "pastel rose")
public class Style {

    // ---- Couleurs ----
    public static final Color FOND        = new Color(0xFFFCFB);   // fond des pages
    public static final Color ROSE_PALE   = new Color(0xFDEBF1);   // couverture, zones douces
    public static final Color ROSE_CHAMP  = new Color(0xFFF3F6);   // champs de saisie
    public static final Color ROSE        = new Color(0xE8789A);   // couleur principale
    public static final Color ROSE_FONCE  = new Color(0xD45F84);
    public static final Color TEXTE       = new Color(0x2A2A33);
    public static final Color GRIS        = new Color(0x8F8C99);
    public static final Color LIGNE       = new Color(0xF3E9ED);
    public static final Color VERT        = new Color(0x3FAE82);
    public static final Color VERT_PALE   = new Color(0xE6F6EF);
    public static final Color ROUGE       = new Color(0xD9534F);
    // Couleurs pastel pour les icônes
    public static final Color P_ROSE      = new Color(0xF49AB4);
    public static final Color P_VIOLET    = new Color(0xB7A6DD);
    public static final Color P_JAUNE     = new Color(0xF2C94C);
    public static final Color P_VERT      = new Color(0x8ED2B7);
    public static final Color P_BLEU      = new Color(0x8DB8EC);

    // ---- Police DM Sans (dossier polices/), sinon police du système ----
    private static final Font NORMAL = chargerPolice("DMSans-Regular.ttf", Font.PLAIN);
    private static final Font GRAS = chargerPolice("DMSans-Bold.ttf", Font.BOLD);

    public static Font police(float taille) {
        return NORMAL.deriveFont(taille);
    }

    public static Font gras(float taille) {
        return GRAS.deriveFont(taille);
    }

    private static Font chargerPolice(String fichier, int style) {
        try {
            Font f = Font.createFont(Font.TRUETYPE_FONT, new File("polices/" + fichier));
            GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(f);
            return f;
        } catch (Exception e) {
            return new Font("Segoe UI", style, 14);   // si le dossier polices/ est introuvable
        }
    }

    // ---- Montants : 245 000,00 DA ----
    private static final DecimalFormat FORMAT;
    static {
        DecimalFormatSymbols s = new DecimalFormatSymbols(Locale.FRANCE);
        s.setGroupingSeparator(' ');
        s.setDecimalSeparator(',');
        FORMAT = new DecimalFormat("#,##0.00", s);
    }

    public static String argent(double montant) {
        return FORMAT.format(montant) + " DA";
    }

    public static String nombre(double valeur) {
        return FORMAT.format(valeur);
    }

    // Accepte "12 500,50" ou "12500.50"
    public static double lireMontant(String texte) {
        return Double.parseDouble(texte.trim().replace(" ", "").replace(",", "."));
    }

    // ---- Composants ----

    // Carte blanche aux coins arrondis avec une ombre douce
    public static JPanel carte() {
        JPanel p = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                for (int i = 6; i >= 1; i--) {   // ombre rose très légère
                    g2.setColor(new Color(232, 120, 154, 4));
                    g2.fillRoundRect(i / 2, i, getWidth() - i, getHeight() - i, 26, 26);
                }
                g2.setColor(Color.WHITE);
                g2.fillRoundRect(0, 0, getWidth() - 3, getHeight() - 5, 24, 24);
                g2.dispose();
            }
        };
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(18, 20, 20, 22));
        return p;
    }

    // Bouton arrondi (plein ou doux)
    public static JButton bouton(String texte, Color fond, Color couleurTexte) {
        JButton b = new JButton(texte) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color c = getBackground();
                if (getModel().isPressed()) {
                    c = c.darker();
                } else if (getModel().isRollover()) {
                    c = melange(c, Color.WHITE, 0.15f);
                }
                g2.setColor(isEnabled() ? c : LIGNE);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                if (isFocusOwner()) {
                    g2.setColor(TEXTE);
                    g2.setStroke(new BasicStroke(1.5f));
                    g2.drawRoundRect(1, 1, getWidth() - 3, getHeight() - 3, 16, 16);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        b.setBackground(fond);
        b.setForeground(couleurTexte);
        b.setFont(gras(14));
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setOpaque(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setBorder(new EmptyBorder(11, 20, 11, 20));
        return b;
    }

    public static JButton boutonPrincipal(String texte) {
        return bouton(texte, ROSE, Color.WHITE);
    }

    public static JButton boutonDoux(String texte) {
        return bouton(texte, ROSE_CHAMP, ROSE_FONCE);
    }

    // Champ de saisie arrondi sur fond rose pâle
    public static JTextField champ(int colonnes) {
        JTextField f = new JTextField(colonnes) {
            @Override
            protected void paintComponent(Graphics g) {
                fondDeChamp(g, this);
                super.paintComponent(g);
            }
        };
        return styler(f);
    }

    // Champ mot de passe : les caractères s'affichent en points
    public static JPasswordField champSecret(int colonnes) {
        JPasswordField f = new JPasswordField(colonnes) {
            @Override
            protected void paintComponent(Graphics g) {
                fondDeChamp(g, this);
                super.paintComponent(g);
            }
        };
        f.setEchoChar('•');
        return styler(f);
    }

    // Fond arrondi rose pâle, blanc avec un contour rose quand le champ est actif
    private static void fondDeChamp(Graphics g, JComponent c) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(c.isFocusOwner() ? Color.WHITE : ROSE_CHAMP);
        g2.fillRoundRect(0, 0, c.getWidth() - 1, c.getHeight() - 1, 14, 14);
        if (c.isFocusOwner()) {
            g2.setColor(ROSE);
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(1, 1, c.getWidth() - 3, c.getHeight() - 3, 14, 14);
        }
        g2.dispose();
    }

    private static <T extends JTextField> T styler(T f) {
        f.setOpaque(false);
        f.setFont(police(16));
        f.setForeground(TEXTE);
        f.setCaretColor(ROSE_FONCE);
        f.setBorder(new EmptyBorder(11, 14, 11, 14));
        f.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) { f.repaint(); }
            @Override public void focusLost(java.awt.event.FocusEvent e)   { f.repaint(); }
        });
        return f;
    }

    public static JLabel texte(String texte, Font police, Color couleur) {
        JLabel l = new JLabel(texte);
        l.setFont(police);
        l.setForeground(couleur);
        l.setBorder(new EmptyBorder(0, 0, 0, 6));   // petite marge : la dernière lettre n'est jamais coupée
        return l;
    }

    public static JLabel libelle(String texte) {
        return texte(texte, gras(13), GRIS);
    }

    // Titre de page + phrase d'explication
    public static JPanel entete(String titre, String explication) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 2));
        p.setOpaque(false);
        p.add(texte(titre, gras(26), TEXTE));
        p.add(texte(explication, police(14), GRIS));
        return p;
    }

    // Pastille de couleur avec un symbole (icônes des opérations)
    public static JComponent pastille(String symbole, Color couleur, int taille) {
        return pastille(symbole, couleur, taille, false);
    }

    // Pastille pleine (logo de la banque)
    public static JComponent logo(int taille) {
        return pastille("S", ROSE, taille, true);
    }

    public static JComponent pastille(String symbole, Color couleur, int taille, boolean plein) {
        return new JComponent() {
            {
                setPreferredSize(new Dimension(taille, taille));
                setMinimumSize(new Dimension(taille, taille));
                setMaximumSize(new Dimension(taille, taille));
            }

            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(plein ? couleur : melange(couleur, Color.WHITE, 0.78f));
                g2.fillRoundRect(0, 0, taille, taille, taille / 2 - 2, taille / 2 - 2);
                g2.setColor(plein ? Color.WHITE : couleur.darker());
                g2.setFont(gras(taille * (symbole.length() > 2 ? 0.28f : 0.42f)));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(symbole, (taille - fm.stringWidth(symbole)) / 2, (taille + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
    }

    // Petit carré arrondi coloré utilisé comme icône dans le menu
    public static Icon point(Color couleur) {
        return new Icon() {
            public int getIconWidth()  { return 14; }
            public int getIconHeight() { return 14; }
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(couleur);
                g2.fillRoundRect(x, y, 14, 14, 6, 6);
                g2.dispose();
            }
        };
    }

    public static Color melange(Color a, Color b, float part) {
        return new Color(
                Math.round(a.getRed() * (1 - part) + b.getRed() * part),
                Math.round(a.getGreen() * (1 - part) + b.getGreen() * part),
                Math.round(a.getBlue() * (1 - part) + b.getBlue() * part));
    }

    // ---- Messages ----

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Banque SID", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void erreur(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Opération impossible", JOptionPane.WARNING_MESSAGE);
    }

    // Le message d'erreur du serveur (BanqueException) ou un message simple si le serveur ne répond pas
    public static String message(Exception e) {
        if (e instanceof BanqueException) {
            return e.getMessage();
        }
        if (e instanceof java.rmi.RemoteException) {
            return "Le serveur ne répond pas. Lancez d'abord Serveur.java.";
        }
        return "Erreur : " + e.getMessage();
    }

    // Réglages globaux de Swing pour les boîtes de dialogue
    public static void appliquer() {
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Panel.background", Color.WHITE);
        UIManager.put("OptionPane.messageFont", police(14));
        UIManager.put("OptionPane.buttonFont", gras(13));
        UIManager.put("OptionPane.messageForeground", TEXTE);
        UIManager.put("ComboBox.font", police(15));
        UIManager.put("Table.font", police(14));
        UIManager.put("TableHeader.font", gras(12));
        UIManager.put("ToolTip.font", police(12));
    }
}
