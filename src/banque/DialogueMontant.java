package banque;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

// Petite fenêtre qui demande un montant (versement, retrait, virement)
public class DialogueMontant extends JDialog {

    private Double resultat;   // null si l'utilisateur annule

    private DialogueMontant(Frame parent, String titre, String phrase, String texteBouton, Color couleur) {
        super(parent, titre, true);
        JTextField champ = Style.champ(12);
        JButton valider = Style.bouton(texteBouton, couleur, Color.WHITE);
        JButton annuler = Style.boutonDoux("Annuler");

        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(new EmptyBorder(24, 28, 24, 28));
        p.setLayout(new BoxLayout(p, BoxLayout.Y_AXIS));
        JLabel t = Style.texte(titre, Style.gras(22), Style.TEXTE);
        JLabel s = Style.texte(phrase, Style.police(14), Style.GRIS);
        JPanel ligne = new JPanel(new BorderLayout(10, 0));
        ligne.setOpaque(false);
        ligne.add(champ, BorderLayout.CENTER);
        ligne.add(Style.texte("DA", Style.gras(16), Style.GRIS), BorderLayout.EAST);
        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        boutons.setOpaque(false);
        boutons.add(annuler);
        boutons.add(valider);
        for (JComponent c : new JComponent[]{t, s, ligne, boutons}) {
            c.setAlignmentX(LEFT_ALIGNMENT);
        }
        p.add(t);
        p.add(Box.createVerticalStrut(4));
        p.add(s);
        p.add(Box.createVerticalStrut(18));
        p.add(ligne);
        p.add(Box.createVerticalStrut(20));
        p.add(boutons);
        setContentPane(p);

        Runnable ok = () -> {
            try {
                double m = Style.lireMontant(champ.getText());
                if (m <= 0) {
                    throw new NumberFormatException();
                }
                resultat = m;
                dispose();
            } catch (NumberFormatException e) {
                Style.erreur(this, "Saisissez un montant supérieur à zéro, par exemple 5000.");
            }
        };
        valider.addActionListener(e -> ok.run());
        champ.addActionListener(e -> ok.run());
        annuler.addActionListener(e -> dispose());

        pack();
        setSize(Math.max(getWidth(), 420), getHeight());
        setResizable(false);
        setLocationRelativeTo(parent);
    }

    public static Double demander(Frame parent, String titre, String phrase, String texteBouton, Color couleur) {
        DialogueMontant d = new DialogueMontant(parent, titre, phrase, texteBouton, couleur);
        d.setVisible(true);   // bloque jusqu'à la fermeture (fenêtre modale)
        return d.resultat;
    }
}
