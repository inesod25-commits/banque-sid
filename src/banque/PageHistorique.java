package banque;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

// Historique complet des opérations du compte
public class PageHistorique extends JPanel implements BanqueFrame.Page {

    private static final DateTimeFormatter FORMAT_DATE =
            DateTimeFormatter.ofPattern("d MMMM yyyy 'à' HH:mm", Locale.FRANCE);

    private final BanqueFrame fenetre;
    private final JLabel entrees = Style.texte(" ", Style.gras(22), Style.VERT);
    private final JLabel sorties = Style.texte(" ", Style.gras(22), Style.ROSE_FONCE);
    private final JLabel nombre = Style.texte(" ", Style.gras(22), Style.TEXTE);
    private final JPanel liste = new JPanel();

    public PageHistorique(BanqueFrame fenetre) {
        this.fenetre = fenetre;
        setLayout(new BorderLayout(0, 18));
        add(Style.entete("Historique", "Toutes les opérations de votre compte, de la plus récente à la plus ancienne."),
                BorderLayout.NORTH);

        JPanel centre = new JPanel(new BorderLayout(0, 18));
        centre.setOpaque(false);

        JPanel resume = new JPanel(new GridLayout(1, 3, 18, 0));
        resume.setOpaque(false);
        resume.add(chiffre("Argent reçu", entrees));
        resume.add(chiffre("Argent dépensé", sorties));
        resume.add(chiffre("Nombre d'opérations", nombre));
        centre.add(resume, BorderLayout.NORTH);

        JPanel carte = Style.carte();
        carte.setLayout(new BorderLayout());
        liste.setOpaque(false);
        liste.setLayout(new BoxLayout(liste, BoxLayout.Y_AXIS));
        carte.add(liste, BorderLayout.NORTH);
        centre.add(carte, BorderLayout.CENTER);
        add(centre, BorderLayout.CENTER);
    }

    @Override
    public void actualiser(Compte c) {
        try {
            List<Operation> ops = fenetre.getBanque().historique(c.getNumero());
            double in = 0, out = 0;
            liste.removeAll();
            for (Operation o : ops) {
                liste.add(ligne(o));
                if (o.estUneSortie()) {
                    out += o.getMontant();
                } else {
                    in += o.getMontant();
                }
            }
            entrees.setText("+ " + Style.argent(in));
            sorties.setText("− " + Style.argent(out));
            nombre.setText(String.valueOf(ops.size()));
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
        revalidate();
        repaint();
    }

    // Une ligne d'opération (utilisée aussi sur la page d'accueil)
    static JPanel ligne(Operation o) {
        JPanel p = new JPanel(new BorderLayout(14, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Style.LIGNE), new EmptyBorder(10, 0, 10, 0)));
        p.add(icone(o.getType()), BorderLayout.WEST);

        JPanel textes = new JPanel(new GridLayout(2, 1));
        textes.setOpaque(false);
        textes.add(Style.texte(o.getLibelle(), Style.gras(14), Style.TEXTE));
        textes.add(Style.texte(o.getDate().format(FORMAT_DATE), Style.police(12), Style.GRIS));
        p.add(textes, BorderLayout.CENTER);

        JPanel montants = new JPanel(new GridLayout(2, 1));
        montants.setOpaque(false);
        JLabel m = Style.texte((o.estUneSortie() ? "− " : "+ ") + Style.argent(o.getMontant()), Style.gras(14),
                o.estUneSortie() ? Style.TEXTE : Style.VERT);
        m.setHorizontalAlignment(SwingConstants.RIGHT);
        JLabel s = Style.texte("solde " + Style.argent(o.getSoldeApres()), Style.police(12), Style.GRIS);
        s.setHorizontalAlignment(SwingConstants.RIGHT);
        montants.add(m);
        montants.add(s);
        p.add(montants, BorderLayout.EAST);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 64));
        p.setAlignmentX(LEFT_ALIGNMENT);
        return p;
    }

    private static JComponent icone(String type) {
        switch (type) {
            case "VERSEMENT":     return Style.pastille("↓", Style.P_VERT, 40);
            case "RETRAIT":       return Style.pastille("↑", Style.P_ROSE, 40);
            case "VIREMENT_EMIS": return Style.pastille("→", Style.P_VIOLET, 40);
            case "VIREMENT_RECU": return Style.pastille("←", Style.P_BLEU, 40);
            case "CREDIT":        return Style.pastille("+", Style.P_JAUNE, 40);
            case "ECHEANCE":      return Style.pastille("%", Style.P_JAUNE, 40);
            default:              return Style.pastille("•", Style.P_ROSE, 40);
        }
    }

    private static JPanel chiffre(String titre, JLabel valeur) {
        JPanel p = Style.carte();
        p.setLayout(new GridLayout(2, 1, 0, 4));
        p.add(Style.texte(titre, Style.police(13), Style.GRIS));
        p.add(valeur);
        return p;
    }
}
