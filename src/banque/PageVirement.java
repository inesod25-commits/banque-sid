package banque;

import javax.swing.*;
import java.awt.*;

// Virement de compte à compte, en 3 étapes :
//  1. on tape le numéro du destinataire
//  2. le serveur renvoie son nom : on confirme que c'est la bonne personne
//  3. on tape le montant et on valide
public class PageVirement extends JPanel implements BanqueFrame.Page {

    private final BanqueFrame fenetre;
    private final JTextField numero = Style.champ(14);
    private final JTextField montant = Style.champ(12);
    private final JButton verifier = Style.boutonPrincipal("Vérifier le compte");
    private final JButton envoyer = Style.boutonPrincipal("Envoyer le virement");
    private final JLabel nomTrouve = Style.texte(" ", Style.gras(20), Style.TEXTE);
    private final JLabel solde = Style.texte(" ", Style.police(14), Style.GRIS);
    private final JPanel etape2 = Style.carte();
    private final JPanel etape3 = Style.carte();
    private String destinataire;   // numéro vérifié
    private String nomDestinataire;

    public PageVirement(BanqueFrame fenetre) {
        this.fenetre = fenetre;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        ajouter(Style.entete("Virement", "Envoyez de l'argent à un autre client de la Banque SID."));
        add(Box.createVerticalStrut(22));

        // Etape 1 : numéro
        JPanel etape1 = Style.carte();
        etape1.setLayout(new BoxLayout(etape1, BoxLayout.Y_AXIS));
        etape1.add(gauche(titreEtape("1", "Numéro de compte du destinataire")));
        etape1.add(Box.createVerticalStrut(14));
        JPanel l1 = ligne();
        numero.setMaximumSize(new Dimension(300, numero.getPreferredSize().height));
        l1.add(numero);
        l1.add(Box.createHorizontalStrut(12));
        l1.add(verifier);
        etape1.add(gauche(l1));
        ajouter(etape1);
        add(Box.createVerticalStrut(16));

        // Etape 2 : nom renvoyé par le serveur
        etape2.setLayout(new BoxLayout(etape2, BoxLayout.Y_AXIS));
        etape2.add(gauche(titreEtape("2", "Est-ce la bonne personne ?")));
        etape2.add(Box.createVerticalStrut(12));
        JPanel l2 = ligne();
        l2.add(Style.pastille("?", Style.P_VIOLET, 46));
        l2.add(Box.createHorizontalStrut(14));
        JPanel noms = new JPanel(new GridLayout(2, 1));
        noms.setOpaque(false);
        noms.add(Style.texte("Ce compte appartient à", Style.police(13), Style.GRIS));
        noms.add(nomTrouve);
        l2.add(noms);
        etape2.add(gauche(l2));
        etape2.add(Box.createVerticalStrut(14));
        JButton oui = Style.boutonPrincipal("Oui, c'est bien elle / lui");
        JButton non = Style.boutonDoux("Non, changer de numéro");
        JPanel l2b = ligne();
        l2b.add(oui);
        l2b.add(Box.createHorizontalStrut(10));
        l2b.add(non);
        etape2.add(gauche(l2b));
        ajouter(etape2);
        add(Box.createVerticalStrut(16));

        // Etape 3 : montant
        etape3.setLayout(new BoxLayout(etape3, BoxLayout.Y_AXIS));
        etape3.add(gauche(titreEtape("3", "Montant du virement")));
        etape3.add(Box.createVerticalStrut(6));
        etape3.add(gauche(solde));
        etape3.add(Box.createVerticalStrut(12));
        JPanel l3 = ligne();
        montant.setMaximumSize(new Dimension(220, montant.getPreferredSize().height));
        l3.add(montant);
        l3.add(Box.createHorizontalStrut(8));
        l3.add(Style.texte("DA", Style.gras(16), Style.GRIS));
        l3.add(Box.createHorizontalStrut(16));
        l3.add(envoyer);
        etape3.add(gauche(l3));
        ajouter(etape3);

        recommencer();

        verifier.addActionListener(e -> verifier());
        numero.addActionListener(e -> verifier());
        oui.addActionListener(e -> {
            etape3.setVisible(true);
            montant.requestFocusInWindow();
        });
        non.addActionListener(e -> recommencer());
        envoyer.addActionListener(e -> envoyer());
        montant.addActionListener(e -> envoyer());
    }

    @Override
    public void actualiser(Compte c) {
        solde.setText("Solde disponible : " + Style.argent(c.getSolde()));
    }

    private void verifier() {
        try {
            String num = numero.getText().trim().toUpperCase();
            if (num.equals(fenetre.getCompte().getNumero())) {
                Style.erreur(this, "C'est votre propre numéro de compte.");
                return;
            }
            nomDestinataire = fenetre.getBanque().nomDuTitulaire(num);   // le serveur donne le nom
            destinataire = num;
            nomTrouve.setText(nomDestinataire + "   (" + num + ")");
            etape2.setVisible(true);
            etape3.setVisible(false);
            revalidate();
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
    }

    private void envoyer() {
        double m;
        try {
            m = Style.lireMontant(montant.getText());
        } catch (NumberFormatException e) {
            Style.erreur(this, "Saisissez un montant en chiffres, par exemple 15000.");
            return;
        }
        int ok = JOptionPane.showConfirmDialog(this, "Envoyer " + Style.argent(m) + " à " + nomDestinataire + " ?",
                "Confirmer le virement", JOptionPane.OK_CANCEL_OPTION);
        if (ok != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            fenetre.getBanque().virement(fenetre.getCompte().getNumero(), destinataire, m);
            Style.info(this, "Virement envoyé : " + Style.argent(m) + " à " + nomDestinataire + ".");
            recommencer();
            fenetre.rafraichir();
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
    }

    private void recommencer() {
        destinataire = null;
        numero.setText("");
        montant.setText("");
        etape2.setVisible(false);
        etape3.setVisible(false);
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------------ outils

    private static JPanel titreEtape(String numero, String titre) {
        JPanel p = ligne();
        p.add(Style.pastille(numero, Style.ROSE, 30));
        p.add(Box.createHorizontalStrut(12));
        p.add(Style.texte(titre, Style.gras(17), Style.TEXTE));
        return p;
    }

    private static JPanel ligne() {
        JPanel p = new JPanel();
        p.setOpaque(false);
        p.setLayout(new BoxLayout(p, BoxLayout.X_AXIS));
        return p;
    }

    private static JComponent gauche(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        return c;
    }

    private void ajouter(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        c.setMaximumSize(new Dimension(760, Integer.MAX_VALUE));
        add(c);
    }
}
