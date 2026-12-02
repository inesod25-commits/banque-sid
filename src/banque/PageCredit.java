package banque;

import javax.swing.*;
import java.awt.*;

// Crédit bancaire : profil du client, demande, réponse du serveur, remboursement
public class PageCredit extends JPanel implements BanqueFrame.Page {

    private final BanqueFrame fenetre;

    // Profil
    private final JLabel age = valeur();
    private final JLabel salaire = valeur();
    private final JLabel echeances = valeur();
    private final JLabel maximum = Style.texte(" ", Style.gras(22), Style.ROSE_FONCE);
    private final JLabel calcul = Style.texte(" ", Style.police(13), Style.GRIS);

    // Demande
    private final JPanel carteDemande = Style.carte();
    private final JTextField montant = Style.champ(12);
    private final JButton etudier = Style.boutonPrincipal("Étudier ma demande");
    private final JPanel reponse = new JPanel();
    private Credit proposition;

    // Crédit en cours
    private final JPanel carteEnCours = Style.carte();
    private final Dessins.Anneau anneau = new Dessins.Anneau(150, Style.ROSE);
    private final JLabel resteAPayer = Style.texte(" ", Style.gras(24), Style.TEXTE);
    private final JLabel detailEnCours = Style.texte(" ", Style.police(14), Style.GRIS);
    private final JLabel prochaine = Style.texte(" ", Style.police(14), Style.GRIS);

    public PageCredit(BanqueFrame fenetre) {
        this.fenetre = fenetre;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        ajouter(Style.entete("Crédit bancaire",
                "La banque vérifie votre âge et votre salaire. Chaque échéance vaut au plus 30 % du salaire."));
        add(Box.createVerticalStrut(22));

        // ---- Profil ----
        JPanel profil = Style.carte();
        profil.setLayout(new BorderLayout(0, 14));
        profil.add(PageAccueil.titreCarte("Ce que la banque peut vous prêter", null), BorderLayout.NORTH);
        JPanel chiffres = new JPanel(new GridLayout(1, 4, 16, 0));
        chiffres.setOpaque(false);
        chiffres.add(bloc("Âge", age));
        chiffres.add(bloc("Salaire", salaire));
        chiffres.add(bloc("Nombre d'échéances", echeances));
        chiffres.add(bloc("Crédit maximum", maximum));
        profil.add(chiffres, BorderLayout.CENTER);
        profil.add(calcul, BorderLayout.SOUTH);
        ajouter(profil);
        add(Box.createVerticalStrut(18));

        // ---- Crédit en cours ----
        carteEnCours.setLayout(new BorderLayout(24, 0));
        carteEnCours.add(anneau, BorderLayout.WEST);
        JPanel txt = new JPanel();
        txt.setOpaque(false);
        txt.setLayout(new BoxLayout(txt, BoxLayout.Y_AXIS));
        JButton payer = Style.boutonPrincipal("Payer une échéance");
        payer.addActionListener(e -> payer());
        for (JComponent c : new JComponent[]{Style.texte("Mon crédit en cours", Style.gras(16), Style.TEXTE),
                resteAPayer, detailEnCours, prochaine}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
            txt.add(c);
            txt.add(Box.createVerticalStrut(6));
        }
        txt.add(Box.createVerticalStrut(8));
        payer.setAlignmentX(LEFT_ALIGNMENT);
        txt.add(payer);
        carteEnCours.add(txt, BorderLayout.CENTER);
        ajouter(carteEnCours);

        // ---- Demande ----
        carteDemande.setLayout(new BoxLayout(carteDemande, BoxLayout.Y_AXIS));
        JLabel t = Style.texte("Faire une demande", Style.gras(16), Style.TEXTE);
        t.setAlignmentX(LEFT_ALIGNMENT);
        carteDemande.add(t);
        carteDemande.add(Box.createVerticalStrut(12));
        JPanel ligne = new JPanel();
        ligne.setOpaque(false);
        ligne.setLayout(new BoxLayout(ligne, BoxLayout.X_AXIS));
        montant.setMaximumSize(new Dimension(240, montant.getPreferredSize().height));
        ligne.add(montant);
        ligne.add(Box.createHorizontalStrut(8));
        ligne.add(Style.texte("DA", Style.gras(16), Style.GRIS));
        ligne.add(Box.createHorizontalStrut(16));
        ligne.add(etudier);
        ligne.setAlignmentX(LEFT_ALIGNMENT);
        carteDemande.add(ligne);
        reponse.setOpaque(false);
        reponse.setLayout(new BoxLayout(reponse, BoxLayout.Y_AXIS));
        reponse.setAlignmentX(LEFT_ALIGNMENT);
        carteDemande.add(reponse);
        ajouter(carteDemande);

        etudier.addActionListener(e -> etudier());
        montant.addActionListener(e -> etudier());
    }

    @Override
    public void actualiser(Compte c) {
        int n = (BanqueImpl.AGE_FIN_CREDIT - c.getAge()) * 12;
        age.setText(c.getAge() + " ans");
        salaire.setText(Style.argent(c.getSalaire()));
        try {
            BanqueInterface banque = fenetre.getBanque();
            double max = banque.creditMaximum(c.getNumero());
            if (c.getAge() >= BanqueImpl.AGE_MAX_CREDIT) {
                echeances.setText("—");
                maximum.setText("Non accessible");
                calcul.setText("Le crédit est réservé aux clients de moins de " + BanqueImpl.AGE_MAX_CREDIT + " ans.");
            } else {
                echeances.setText(n + " mois");
                maximum.setText(Style.argent(max));
                calcul.setText("Calcul : (70 − " + c.getAge() + " ans) × 12 = " + n + " échéances.   "
                        + "30 % × " + Style.argent(c.getSalaire()) + " × " + n + " = " + Style.argent(max) + ".");
            }

            Credit cr = banque.creditEnCours(c.getNumero());
            carteEnCours.setVisible(cr != null);
            carteDemande.setVisible(cr == null && max > 0);
            if (cr != null) {
                double part = (double) cr.getEcheancesPayees() / cr.getNbEcheances();
                anneau.setValeur(part, cr.getEcheancesPayees() + "/" + cr.getNbEcheances());
                resteAPayer.setText("Reste à payer : " + Style.argent(cr.getResteAPayer()));
                detailEnCours.setText("Crédit de " + Style.argent(cr.getMontant()) + " • " + cr.getEcheancesRestantes()
                        + " échéances restantes sur " + cr.getNbEcheances());
                prochaine.setText("Prochaine échéance : " + Style.argent(Math.min(cr.getMensualite(), cr.getResteAPayer())));
            }
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
        revalidate();
        repaint();
    }

    // Le serveur répond par la fonction booléenne creditAccorde(), puis propose les échéances
    private void etudier() {
        reponse.removeAll();
        proposition = null;
        try {
            double m = Style.lireMontant(montant.getText());
            String numero = fenetre.getCompte().getNumero();
            BanqueInterface banque = fenetre.getBanque();
            reponse.add(Box.createVerticalStrut(18));
            if (banque.creditAccorde(numero, m)) {
                proposition = banque.simulerCredit(numero, m);
                reponse.add(badge("Crédit accordé", Style.VERT, Style.VERT_PALE));
                reponse.add(Box.createVerticalStrut(12));
                reponse.add(detail("Montant du crédit", Style.argent(m)));
                reponse.add(detail("Nombre d'échéances", proposition.getNbEcheances() + " mois ("
                        + proposition.getNbEcheances() / 12 + " ans)"));
                reponse.add(detail("Montant de chaque échéance", Style.argent(proposition.getMensualite())));
                reponse.add(detail("Maximum autorisé par mois (30 % du salaire)",
                        Style.argent(fenetre.getCompte().getSalaire() * BanqueImpl.PART_DU_SALAIRE)));
                reponse.add(Box.createVerticalStrut(16));
                JButton accepter = Style.boutonPrincipal("Accepter et recevoir " + Style.argent(m));
                accepter.setAlignmentX(LEFT_ALIGNMENT);
                accepter.addActionListener(e -> accepter());
                reponse.add(accepter);
            } else {
                reponse.add(badge("Crédit refusé", Style.ROUGE, new Color(0xFDECEC)));
                reponse.add(Box.createVerticalStrut(10));
                JLabel l = Style.texte("Le montant maximum que vous pouvez obtenir est "
                        + Style.argent(banque.creditMaximum(numero)) + ".", Style.police(15), Style.TEXTE);
                l.setAlignmentX(LEFT_ALIGNMENT);
                reponse.add(l);
            }
        } catch (NumberFormatException e) {
            Style.erreur(this, "Saisissez un montant en chiffres, par exemple 1500000.");
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
        reponse.revalidate();
        reponse.repaint();
    }

    private void accepter() {
        try {
            Credit c = fenetre.getBanque().accepterCredit(fenetre.getCompte().getNumero(), proposition.getMontant());
            Style.info(this, "Votre crédit est accordé !\n" + Style.argent(c.getMontant())
                    + " ont été versés sur votre compte.\nVous rembourserez " + c.getNbEcheances()
                    + " échéances de " + Style.argent(c.getMensualite()) + ".");
            montant.setText("");
            reponse.removeAll();
            fenetre.rafraichir();
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
    }

    // A chaque paiement, le nombre d'échéances et le reste à payer diminuent
    private void payer() {
        try {
            Credit c = fenetre.getBanque().payerEcheance(fenetre.getCompte().getNumero());
            fenetre.rafraichir();
            if (c.estRembourse()) {
                Style.info(this, "Bravo, votre crédit est entièrement remboursé !");
            }
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
    }

    // ------------------------------------------------------------------ outils

    private static JLabel valeur() {
        return Style.texte(" ", Style.gras(18), Style.TEXTE);
    }

    private static JPanel bloc(String titre, JLabel valeur) {
        JPanel p = new JPanel(new GridLayout(2, 1, 0, 4));
        p.setOpaque(false);
        p.add(Style.texte(titre, Style.police(13), Style.GRIS));
        p.add(valeur);
        return p;
    }

    private static JComponent badge(String texte, Color couleur, Color fond) {
        JLabel l = new JLabel(texte) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(fond);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
                g2.dispose();
                super.paintComponent(g);
            }
        };
        l.setFont(Style.gras(15));
        l.setForeground(couleur);
        l.setBorder(BorderFactory.createEmptyBorder(6, 16, 6, 16));
        l.setAlignmentX(LEFT_ALIGNMENT);
        return l;
    }

    private static JPanel detail(String libelle, String valeur) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Style.LIGNE),
                BorderFactory.createEmptyBorder(8, 0, 8, 0)));
        p.add(Style.texte(libelle, Style.police(14), Style.GRIS), BorderLayout.WEST);
        p.add(Style.texte(valeur, Style.gras(15), Style.TEXTE), BorderLayout.EAST);
        p.setMaximumSize(new Dimension(560, 40));
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private void ajouter(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        add(c);
    }
}
