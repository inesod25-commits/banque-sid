package banque;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

// Fenêtre principale du client connecté : menu à gauche, pages à droite
public class BanqueFrame extends JFrame {

    // Chaque page sait se mettre à jour avec le compte
    public interface Page {
        void actualiser(Compte compte);
    }

    private final BanqueInterface banque;
    private Compte compte;

    private final CardLayout cartes = new CardLayout();
    private final JPanel contenu = new JPanel(cartes);
    private final Map<String, Page> pages = new LinkedHashMap<>();
    private final Map<String, JButton> boutonsMenu = new LinkedHashMap<>();

    public BanqueFrame(BanqueInterface banque, Compte compte) {
        super("Banque SID - " + compte.getNomComplet());
        this.banque = banque;
        this.compte = compte;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        ajouterPage("Accueil", Style.P_ROSE, new PageAccueil(this));
        ajouterPage("Virement", Style.P_VIOLET, new PageVirement(this));
        ajouterPage("Historique", Style.P_BLEU, new PageHistorique(this));
        ajouterPage("Crédit", Style.P_JAUNE, new PageCredit(this));
        ajouterPage("Devises", Style.P_VERT, new PageDevises(this));

        contenu.setBackground(Style.FOND);
        JPanel racine = new JPanel(new BorderLayout());
        racine.add(menu(), BorderLayout.WEST);
        racine.add(contenu, BorderLayout.CENTER);
        setContentPane(racine);

        rafraichir();
        ouvrir("Accueil");

        setSize(1280, 800);
        setMinimumSize(new Dimension(1120, 720));
        setLocationRelativeTo(null);
    }

    public BanqueInterface getBanque() { return banque; }
    public Compte getCompte()          { return compte; }

    // Recharge le compte depuis le serveur et met à jour toutes les pages
    public void rafraichir() {
        try {
            compte = banque.consulterCompte(compte.getNumero());
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
        for (Page p : pages.values()) {
            p.actualiser(compte);
        }
    }

    public void ouvrir(String nom) {
        cartes.show(contenu, nom);
        for (Map.Entry<String, JButton> e : boutonsMenu.entrySet()) {
            boolean actif = e.getKey().equals(nom);
            JButton b = e.getValue();
            b.setBackground(actif ? Style.ROSE_PALE : Color.WHITE);
            b.setForeground(actif ? Style.ROSE_FONCE : Style.GRIS);
        }
    }

    // ------------------------------------------------- versement et retrait

    // Quand on clique sur Verser ou Retirer, une petite fenêtre demande le montant
    public void verser() {
        Double m = DialogueMontant.demander(this, "Verser de l'argent", "Quel montant voulez-vous verser sur votre compte ?",
                "Verser", Style.VERT);
        if (m != null) {
            try {
                banque.verser(compte.getNumero(), m);
                rafraichir();
                Style.info(this, "Versement de " + Style.argent(m) + " effectué.\nNouveau solde : " + Style.argent(compte.getSolde()));
            } catch (Exception e) {
                Style.erreur(this, Style.message(e));
            }
        }
    }

    public void retirer() {
        Double m = DialogueMontant.demander(this, "Retirer de l'argent",
                "Solde disponible : " + Style.argent(compte.getSolde()), "Retirer", Style.ROSE);
        if (m != null) {
            try {
                banque.retirer(compte.getNumero(), m);
                rafraichir();
                Style.info(this, "Retrait de " + Style.argent(m) + " effectué.\nNouveau solde : " + Style.argent(compte.getSolde()));
            } catch (Exception e) {
                Style.erreur(this, Style.message(e));
            }
        }
    }

    // ------------------------------------------------------------------ menu

    private void ajouterPage(String nom, Color couleur, JPanel page) {
        pages.put(nom, (Page) page);
        page.setBackground(Style.FOND);
        page.setBorder(new EmptyBorder(28, 34, 28, 34));
        // La page est placée en haut : elle garde sa hauteur naturelle au lieu d'être étirée
        JPanel support = new JPanel(new BorderLayout());
        support.setBackground(Style.FOND);
        support.add(page, BorderLayout.NORTH);
        JScrollPane defilement = new JScrollPane(support);
        defilement.setBorder(null);
        defilement.getVerticalScrollBar().setUnitIncrement(18);
        contenu.add(defilement, nom);

        JButton b = new JButton(nom);
        b.setIcon(Style.point(couleur));
        b.setIconTextGap(14);
        b.setFont(Style.gras(14));
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setBorder(new EmptyBorder(12, 16, 12, 16));
        b.setFocusPainted(false);
        b.setContentAreaFilled(false);
        b.setOpaque(true);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        b.setAlignmentX(Component.LEFT_ALIGNMENT);
        b.addActionListener(e -> ouvrir(nom));
        boutonsMenu.put(nom, b);
    }

    private JPanel menu() {
        JPanel m = new JPanel();
        m.setBackground(Color.WHITE);
        m.setPreferredSize(new Dimension(240, 0));
        m.setLayout(new BoxLayout(m, BoxLayout.Y_AXIS));
        m.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, Style.LIGNE), new EmptyBorder(26, 16, 20, 16)));

        JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        logo.setOpaque(false);
        logo.add(Style.logo(36));
        logo.add(Box.createHorizontalStrut(10));
        logo.add(Style.texte("Banque SID", Style.gras(20), Style.TEXTE));
        logo.setAlignmentX(Component.LEFT_ALIGNMENT);
        logo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        m.add(logo);
        m.add(Box.createVerticalStrut(30));

        for (JButton b : boutonsMenu.values()) {
            m.add(b);
            m.add(Box.createVerticalStrut(4));
        }
        m.add(Box.createVerticalGlue());

        // Le client connecté, en bas du menu
        JPanel client = new JPanel(new BorderLayout(10, 0));
        client.setBackground(Style.ROSE_CHAMP);
        client.setBorder(new EmptyBorder(10, 10, 10, 10));
        client.setAlignmentX(Component.LEFT_ALIGNMENT);
        client.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        String initiales = ("" + compte.getPrenom().charAt(0) + compte.getNom().charAt(0)).toUpperCase();
        client.add(Style.pastille(initiales, Style.P_VIOLET, 38), BorderLayout.WEST);
        JPanel noms = new JPanel(new GridLayout(2, 1));
        noms.setOpaque(false);
        noms.add(Style.texte(compte.getNomComplet(), Style.gras(13), Style.TEXTE));
        noms.add(Style.texte(compte.getNumero(), Style.police(12), Style.GRIS));
        client.add(noms, BorderLayout.CENTER);
        m.add(client);
        m.add(Box.createVerticalStrut(10));

        JButton quitter = Style.boutonDoux("Se déconnecter");
        quitter.setAlignmentX(Component.LEFT_ALIGNMENT);
        quitter.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        quitter.addActionListener(e -> {
            dispose();
            new ConnexionFrame(banque).setVisible(true);
        });
        m.add(quitter);
        return m;
    }
}
