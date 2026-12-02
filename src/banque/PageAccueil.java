package banque;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

// Tableau de bord : solde, actions rapides, courbe, dernières opérations, crédit, devises
public class PageAccueil extends JPanel implements BanqueFrame.Page {

    private final BanqueFrame fenetre;
    private final JLabel bonjour = Style.texte(" ", Style.gras(26), Style.TEXTE);
    private final JLabel solde = Style.texte(" ", Style.gras(44), Style.TEXTE);
    private final JLabel evolution = Style.texte(" ", Style.gras(12), Style.VERT);
    private final Dessins.Courbe courbe = new Dessins.Courbe();
    private final JPanel operations = new JPanel();
    private final JPanel credit = new JPanel(new BorderLayout());
    private final JPanel devises = new JPanel(new GridLayout(0, 1, 0, 6));

    public PageAccueil(BanqueFrame fenetre) {
        this.fenetre = fenetre;
        setLayout(new GridBagLayout());
        GridBagConstraints g = new GridBagConstraints();
        g.fill = GridBagConstraints.BOTH;
        g.insets = new Insets(0, 0, 18, 18);

        // En-tête
        JPanel entete = new JPanel(new GridLayout(2, 1));
        entete.setOpaque(false);
        entete.add(bonjour);
        entete.add(Style.texte("Voici votre compte au " + LocalDate.now().format(
                DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.FRANCE)) + ".", Style.police(14), Style.GRIS));
        place(g, 0, 0, 2, 0, 0);
        add(entete, g);

        // Carte du solde
        JPanel carteSolde = Style.carte();
        carteSolde.setLayout(new BorderLayout());
        JPanel infos = new JPanel();
        infos.setOpaque(false);
        infos.setLayout(new BoxLayout(infos, BoxLayout.Y_AXIS));
        JLabel titre = Style.texte("Solde disponible", Style.police(14), Style.GRIS);
        JButton verser = Style.boutonPrincipal("↓  Verser");
        JButton retirer = Style.boutonDoux("↑  Retirer");
        JButton virement = Style.boutonDoux("→  Virement");
        verser.addActionListener(e -> fenetre.verser());
        retirer.addActionListener(e -> fenetre.retirer());
        virement.addActionListener(e -> fenetre.ouvrir("Virement"));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        actions.setOpaque(false);
        actions.add(verser);
        actions.add(Box.createHorizontalStrut(10));
        actions.add(retirer);
        actions.add(Box.createHorizontalStrut(10));
        actions.add(virement);
        for (JComponent c : new JComponent[]{titre, solde, evolution, actions}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        infos.add(titre);
        infos.add(solde);
        infos.add(evolution);
        infos.add(Box.createVerticalStrut(22));
        infos.add(actions);
        carteSolde.add(infos, BorderLayout.CENTER);
        JPanel cochon = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        cochon.setOpaque(false);
        cochon.add(new Dessins.Tirelire(96));
        carteSolde.add(cochon, BorderLayout.EAST);
        place(g, 0, 1, 1, 1.6, 0);
        add(carteSolde, g);

        // Courbe
        JPanel carteCourbe = Style.carte();
        carteCourbe.setLayout(new BorderLayout(0, 10));
        carteCourbe.add(titreCarte("Évolution du solde", null), BorderLayout.NORTH);
        carteCourbe.add(courbe, BorderLayout.CENTER);
        place(g, 1, 1, 1, 1, 0);
        g.insets = new Insets(0, 0, 18, 0);
        add(carteCourbe, g);

        // Dernières opérations
        JPanel carteOps = Style.carte();
        carteOps.setLayout(new BorderLayout(0, 6));
        JButton toutVoir = lien("Tout voir");
        toutVoir.addActionListener(e -> fenetre.ouvrir("Historique"));
        carteOps.add(titreCarte("Dernières opérations", toutVoir), BorderLayout.NORTH);
        operations.setOpaque(false);
        operations.setLayout(new BoxLayout(operations, BoxLayout.Y_AXIS));
        carteOps.add(operations, BorderLayout.CENTER);
        place(g, 0, 2, 1, 1.6, 1);
        g.insets = new Insets(0, 0, 0, 18);
        add(carteOps, g);

        // Colonne de droite : crédit + devises
        JPanel droite = new JPanel(new GridBagLayout());
        droite.setOpaque(false);
        GridBagConstraints d = new GridBagConstraints();
        d.fill = GridBagConstraints.BOTH;
        d.weightx = 1;
        d.gridx = 0;
        JPanel carteCredit = Style.carte();
        carteCredit.setLayout(new BorderLayout(0, 10));
        carteCredit.add(titreCarte("Mon crédit", null), BorderLayout.NORTH);
        credit.setOpaque(false);
        carteCredit.add(credit, BorderLayout.CENTER);
        d.gridy = 0;
        d.insets = new Insets(0, 0, 18, 0);
        droite.add(carteCredit, d);
        JPanel carteDevises = Style.carte();
        carteDevises.setLayout(new BorderLayout(0, 8));
        JButton voirDevises = lien("Tous les cours");
        voirDevises.addActionListener(e -> fenetre.ouvrir("Devises"));
        carteDevises.add(titreCarte("Votre solde en devises", voirDevises), BorderLayout.NORTH);
        devises.setOpaque(false);
        carteDevises.add(devises, BorderLayout.CENTER);
        d.gridy = 1;
        d.weighty = 1;
        d.insets = new Insets(0, 0, 0, 0);
        droite.add(carteDevises, d);
        place(g, 1, 2, 1, 1, 1);
        g.insets = new Insets(0, 0, 0, 0);
        add(droite, g);
    }

    @Override
    public void actualiser(Compte c) {
        bonjour.setText("Bonjour " + c.getPrenom());
        solde.setText(Style.argent(c.getSolde()));
        try {
            BanqueInterface banque = fenetre.getBanque();
            List<Operation> historique = banque.historique(c.getNumero());

            // Courbe : du plus ancien au plus récent
            List<Double> soldes = new ArrayList<>();
            for (Operation o : historique) {
                soldes.add(o.getSoldeApres());
            }
            Collections.reverse(soldes);
            courbe.setSoldes(soldes);

            // Évolution sur 30 jours
            double ilYa30Jours = c.getSolde();
            for (Operation o : historique) {
                if (o.getDate().toLocalDate().isAfter(LocalDate.now().minusDays(30))) {
                    ilYa30Jours = o.getSoldeApres() + (o.estUneSortie() ? o.getMontant() : -o.getMontant());
                }
            }
            double diff = c.getSolde() - ilYa30Jours;
            evolution.setText((diff >= 0 ? "+ " : "− ") + Style.argent(Math.abs(diff)) + " sur 30 jours");
            evolution.setForeground(diff >= 0 ? Style.VERT : Style.ROSE_FONCE);

            // 4 dernières opérations
            operations.removeAll();
            for (int i = 0; i < Math.min(4, historique.size()); i++) {
                operations.add(PageHistorique.ligne(historique.get(i)));
            }

            // Crédit
            credit.removeAll();
            Credit cr = banque.creditEnCours(c.getNumero());
            if (cr == null) {
                double max = banque.creditMaximum(c.getNumero());
                JLabel txt = Style.texte("<html>Aucun crédit en cours.<br>" + (max > 0
                        ? "Vous pouvez emprunter jusqu'à <b>" + Style.argent(max) + "</b>."
                        : "Le crédit est réservé aux clients de moins de 40 ans.") + "</html>", Style.police(14), Style.GRIS);
                credit.add(txt, BorderLayout.CENTER);
                if (max > 0) {
                    JButton demander = Style.boutonDoux("Demander un crédit");
                    demander.addActionListener(e -> fenetre.ouvrir("Crédit"));
                    JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 10));
                    b.setOpaque(false);
                    b.add(demander);
                    credit.add(b, BorderLayout.SOUTH);
                }
            } else {
                Dessins.Anneau anneau = new Dessins.Anneau(96, Style.ROSE);
                double part = (double) cr.getEcheancesPayees() / cr.getNbEcheances();
                anneau.setValeur(part, Math.round(part * 100) + " %");
                credit.add(anneau, BorderLayout.WEST);
                JPanel txt = new JPanel(new GridLayout(3, 1, 0, 2));
                txt.setOpaque(false);
                txt.setBorder(BorderFactory.createEmptyBorder(0, 16, 0, 0));
                txt.add(Style.texte("Reste à payer : " + Style.argent(cr.getResteAPayer()), Style.gras(14), Style.TEXTE));
                txt.add(Style.texte(cr.getEcheancesRestantes() + " échéances de " + Style.argent(cr.getMensualite()),
                        Style.police(13), Style.GRIS));
                JButton payer = Style.boutonDoux("Payer une échéance");
                payer.addActionListener(e -> fenetre.ouvrir("Crédit"));
                JPanel b = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
                b.setOpaque(false);
                b.add(payer);
                txt.add(b);
                credit.add(txt, BorderLayout.CENTER);
            }

            // Devises : EUR et USD
            devises.removeAll();
            Map<String, Double> taux = banque.tauxDeChange();
            for (String code : new String[]{"EUR", "USD"}) {
                if (taux.containsKey(code)) {
                    devises.add(PageDevises.ligne(code, taux.get(code), c.getSolde()));
                }
            }
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
        revalidate();
        repaint();
    }

    // ------------------------------------------------------------------ outils

    static JPanel titreCarte(String titre, JComponent droite) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(false);
        p.add(Style.texte(titre, Style.gras(16), Style.TEXTE), BorderLayout.WEST);
        if (droite != null) {
            p.add(droite, BorderLayout.EAST);
        }
        return p;
    }

    static JButton lien(String texte) {
        JButton b = new JButton(texte);
        b.setFont(Style.gras(13));
        b.setForeground(Style.ROSE_FONCE);
        b.setContentAreaFilled(false);
        b.setBorderPainted(false);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.setMargin(new Insets(0, 0, 0, 0));
        return b;
    }

    private static void place(GridBagConstraints g, int x, int y, int largeur, double poidsX, double poidsY) {
        g.gridx = x;
        g.gridy = y;
        g.gridwidth = largeur;
        g.weightx = poidsX;
        g.weighty = poidsY;
    }
}
