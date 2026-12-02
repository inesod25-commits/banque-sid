package banque;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

// Page d'accueil : se connecter avec son numéro de compte, ou ouvrir un compte
public class ConnexionFrame extends JFrame {

    private final BanqueInterface banque;
    private final CardLayout formulaires = new CardLayout();
    private final JPanel zone = new JPanel(formulaires);

    public ConnexionFrame(BanqueInterface banque) {
        super("Banque SID");
        this.banque = banque;
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        zone.setOpaque(false);
        zone.add(formulaireConnexion(), "connexion");
        zone.add(formulaireCreation(), "creation");

        JPanel droite = new JPanel(new BorderLayout());
        droite.setBackground(Style.FOND);
        droite.setBorder(new EmptyBorder(60, 70, 40, 70));
        droite.add(zone, BorderLayout.CENTER);

        JPanel racine = new JPanel(new BorderLayout());
        racine.add(new Couverture(), BorderLayout.WEST);
        racine.add(droite, BorderLayout.CENTER);
        setContentPane(racine);

        setSize(1100, 700);
        setMinimumSize(new Dimension(980, 660));
        setLocationRelativeTo(null);
    }

    // --------------------------------------------------------------- connexion

    private JPanel formulaireConnexion() {
        JTextField numero = Style.champ(14);
        JPasswordField motDePasse = Style.champSecret(14);
        JButton entrer = Style.boutonPrincipal("Accéder à mon compte");
        JButton creer = Style.boutonDoux("Ouvrir un compte");

        JPanel p = colonne();
        p.add(gauche(Style.texte("Bonjour", Style.gras(34), Style.TEXTE)));
        p.add(gauche(Style.texte("Saisissez votre numéro de compte et votre mot de passe.",
                Style.police(15), Style.GRIS)));
        p.add(Box.createVerticalStrut(38));
        p.add(gauche(Style.libelle("Numéro de compte")));
        p.add(Box.createVerticalStrut(7));
        p.add(gauche(largeur(numero, 380)));
        p.add(Box.createVerticalStrut(18));
        p.add(gauche(Style.libelle("Mot de passe")));
        p.add(Box.createVerticalStrut(7));
        p.add(gauche(largeur(motDePasse, 380)));
        p.add(Box.createVerticalStrut(22));
        p.add(gauche(largeur(entrer, 380)));
        p.add(Box.createVerticalStrut(34));
        p.add(gauche(Style.texte("Pas encore client ?", Style.police(14), Style.GRIS)));
        p.add(Box.createVerticalStrut(8));
        p.add(gauche(creer));
        p.add(Box.createVerticalStrut(34));
        JLabel demo = Style.texte("Comptes de test : SID100001 et SID100002, mot de passe banque123",
                Style.police(13), Style.GRIS);
        p.add(gauche(demo));

        Runnable action = () -> {
            try {
                Compte c = banque.connexion(numero.getText(), new String(motDePasse.getPassword()));
                ouvrirEspace(c);
            } catch (Exception e) {
                motDePasse.setText("");
                Style.erreur(this, Style.message(e));
            }
        };
        entrer.addActionListener(e -> action.run());
        numero.addActionListener(e -> motDePasse.requestFocusInWindow());
        motDePasse.addActionListener(e -> action.run());
        creer.addActionListener(e -> formulaires.show(zone, "creation"));
        return p;
    }

    // ---------------------------------------------------------------- création

    private JPanel formulaireCreation() {
        JTextField prenom = Style.champ(12);
        JTextField nom = Style.champ(12);
        JComboBox<Integer> jour = new JComboBox<>();
        JComboBox<String> mois = new JComboBox<>(new String[]{"janvier", "février", "mars", "avril", "mai", "juin",
                "juillet", "août", "septembre", "octobre", "novembre", "décembre"});
        JComboBox<Integer> annee = new JComboBox<>();
        for (int i = 1; i <= 31; i++) {
            jour.addItem(i);
        }
        for (int a = LocalDate.now().getYear() - 18; a >= 1930; a--) {
            annee.addItem(a);
        }
        annee.setSelectedItem(2000);
        for (JComboBox<?> c : new JComboBox<?>[]{jour, mois, annee}) {
            c.setFont(Style.police(15));
            c.setBackground(Style.ROSE_CHAMP);
        }
        JTextField salaire = Style.champ(10);
        JTextField depot = Style.champ(10);
        depot.setText("0");
        JPasswordField mdp = Style.champSecret(10);
        JPasswordField mdp2 = Style.champSecret(10);
        JButton ouvrir = Style.boutonPrincipal("Ouvrir mon compte");
        JButton retour = Style.boutonDoux("J'ai déjà un compte");

        JPanel date = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        date.setOpaque(false);
        date.add(jour);
        date.add(Box.createHorizontalStrut(8));
        date.add(mois);
        date.add(Box.createHorizontalStrut(8));
        date.add(annee);

        JPanel grille = new JPanel(new GridBagLayout());
        grille.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.weightx = 1;
        ajouterChamp(grille, g, 0, 0, "Prénom", prenom, 1);
        ajouterChamp(grille, g, 0, 1, "Nom", nom, 1);
        ajouterChamp(grille, g, 2, 0, "Date de naissance", date, 2);
        ajouterChamp(grille, g, 4, 0, "Salaire mensuel (DA)", salaire, 1);
        ajouterChamp(grille, g, 4, 1, "Premier versement (DA)", depot, 1);
        ajouterChamp(grille, g, 6, 0, "Mot de passe (6 caractères min.)", mdp, 1);
        ajouterChamp(grille, g, 6, 1, "Confirmer le mot de passe", mdp2, 1);

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        boutons.setOpaque(false);
        boutons.add(ouvrir);
        boutons.add(Box.createHorizontalStrut(12));
        boutons.add(retour);

        JPanel p = colonne();
        p.add(gauche(Style.texte("Ouvrir un compte", Style.gras(30), Style.TEXTE)));
        p.add(gauche(Style.texte("Le serveur vous donnera votre numéro de compte.", Style.police(15), Style.GRIS)));
        p.add(Box.createVerticalStrut(26));
        p.add(gauche(largeur(grille, 520)));
        p.add(Box.createVerticalStrut(10));
        p.add(gauche(boutons));

        retour.addActionListener(e -> formulaires.show(zone, "connexion"));
        ouvrir.addActionListener(e -> {
            try {
                LocalDate naissance = LocalDate.of((Integer) annee.getSelectedItem(),
                        mois.getSelectedIndex() + 1, (Integer) jour.getSelectedItem());
                double sal = Style.lireMontant(salaire.getText());
                double dep = Style.lireMontant(depot.getText());
                String motDePasse = new String(mdp.getPassword());
                if (!motDePasse.equals(new String(mdp2.getPassword()))) {
                    Style.erreur(this, "Les deux mots de passe ne sont pas identiques.");
                    return;
                }
                Compte c = banque.creerCompte(nom.getText(), prenom.getText(), naissance, sal, dep, motDePasse);
                Style.info(this, "Bienvenue " + c.getPrenom() + " !\n\nVotre numéro de compte : " + c.getNumero()
                        + "\nNotez-le bien, il vous servira à vous connecter.");
                ouvrirEspace(c);
            } catch (java.time.DateTimeException ex) {
                Style.erreur(this, "Cette date n'existe pas (par exemple le 31 février).");
            } catch (NumberFormatException ex) {
                Style.erreur(this, "Le salaire et le premier versement doivent être des nombres, par exemple 45000.");
            } catch (Exception ex) {
                Style.erreur(this, Style.message(ex));
            }
        });
        return p;
    }

    // ------------------------------------------------------------------ outils

    private void ouvrirEspace(Compte compte) {
        new BanqueFrame(banque, compte).setVisible(true);
        dispose();
    }

    private static void ajouterChamp(JPanel grille, GridBagConstraints g, int ligne, int colonne,
                                     String libelle, JComponent champ, int largeur) {
        g.gridx = colonne;
        g.gridwidth = largeur;
        g.gridy = ligne;
        g.insets = new Insets(0, 0, 6, colonne == 0 && largeur == 1 ? 16 : 0);
        grille.add(Style.libelle(libelle), g);
        g.gridy = ligne + 1;
        g.insets = new Insets(0, 0, 18, colonne == 0 && largeur == 1 ? 16 : 0);
        grille.add(champ, g);
    }

    private static JPanel colonne() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        return p;
    }

    private static JComponent gauche(JComponent c) {
        c.setAlignmentX(Component.LEFT_ALIGNMENT);
        return c;
    }

    private static JComponent largeur(JComponent c, int l) {
        c.setMaximumSize(new Dimension(l, c.getPreferredSize().height));
        return c;
    }

    // --------------------------------------------------------------- couverture

    // Partie gauche : nom de la banque, tirelire et rosace rose
    private static class Couverture extends JPanel {

        Couverture() {
            setPreferredSize(new Dimension(400, 0));
            setBackground(Style.ROSE_PALE);
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(56, 48, 44, 48));

            JPanel haut = new JPanel();
            haut.setOpaque(false);
            haut.setLayout(new BoxLayout(haut, BoxLayout.Y_AXIS));
            JPanel logo = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
            logo.setOpaque(false);
            logo.add(Style.logo(48));
            logo.add(Box.createHorizontalStrut(14));
            logo.add(Style.texte("Banque SID", Style.gras(36), Style.TEXTE));
            logo.setAlignmentX(LEFT_ALIGNMENT);
            JLabel slogan = Style.texte("Votre banque en ligne, douce et simple.", Style.police(16), Style.GRIS);
            slogan.setAlignmentX(LEFT_ALIGNMENT);
            Dessins.Tirelire tirelire = new Dessins.Tirelire(110);
            tirelire.setAlignmentX(LEFT_ALIGNMENT);
            haut.add(logo);
            haut.add(Box.createVerticalStrut(10));
            haut.add(slogan);
            haut.add(Box.createVerticalStrut(30));
            haut.add(tirelire);
            add(haut, BorderLayout.NORTH);

            add(Style.texte("<html>Client et serveur reliés par Java RMI.<br>Comptes conservés dans MySQL.</html>",
                    Style.police(13), Style.GRIS), BorderLayout.SOUTH);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Dessins.rosace((Graphics2D) g, getWidth() * 0.62, getHeight() * 0.68, Style.P_ROSE);
        }
    }
}
