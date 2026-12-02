package banque;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.HashMap;
import java.util.Map;

// Cours actuel des devises (donné par le serveur) et convertisseur
public class PageDevises extends JPanel implements BanqueFrame.Page {

    private static final Map<String, String> NOMS = new HashMap<>();
    private static final Map<String, Color> COULEURS = new HashMap<>();
    static {
        NOMS.put("EUR", "Euro");             COULEURS.put("EUR", Style.P_ROSE);
        NOMS.put("USD", "Dollar américain"); COULEURS.put("USD", Style.P_VIOLET);
        NOMS.put("GBP", "Livre sterling");   COULEURS.put("GBP", Style.P_JAUNE);
        NOMS.put("CAD", "Dollar canadien");  COULEURS.put("CAD", Style.P_VERT);
        NOMS.put("TND", "Dinar tunisien");   COULEURS.put("TND", Style.P_BLEU);
        NOMS.put("MAD", "Dirham marocain");  COULEURS.put("MAD", Style.P_ROSE);
    }

    private final BanqueFrame fenetre;
    private final JPanel liste = new JPanel(new GridLayout(0, 2, 18, 8));
    private final JTextField montant = Style.champ(10);
    private final JComboBox<String> devise = new JComboBox<>();
    private final JLabel resultat = Style.texte(" ", Style.gras(24), Style.ROSE_FONCE);
    private Map<String, Double> taux = new HashMap<>();

    public PageDevises(BanqueFrame fenetre) {
        this.fenetre = fenetre;
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        ajouter(Style.entete("Devises", "Cours actuels : combien de dinars vaut 1 unité de chaque devise."));
        add(Box.createVerticalStrut(22));

        JPanel carte = Style.carte();
        carte.setLayout(new BorderLayout(0, 12));
        carte.add(PageAccueil.titreCarte("Cours du jour et votre solde converti", null), BorderLayout.NORTH);
        liste.setOpaque(false);
        carte.add(liste, BorderLayout.CENTER);
        ajouter(carte);
        add(Box.createVerticalStrut(18));

        JPanel conv = Style.carte();
        conv.setLayout(new BoxLayout(conv, BoxLayout.Y_AXIS));
        JLabel t = Style.texte("Convertir des dinars", Style.gras(16), Style.TEXTE);
        t.setAlignmentX(LEFT_ALIGNMENT);
        conv.add(t);
        conv.add(Box.createVerticalStrut(12));
        JPanel l = new JPanel();
        l.setOpaque(false);
        l.setLayout(new BoxLayout(l, BoxLayout.X_AXIS));
        montant.setMaximumSize(new Dimension(200, montant.getPreferredSize().height));
        devise.setFont(Style.police(15));
        devise.setBackground(Style.ROSE_CHAMP);
        devise.setMaximumSize(new Dimension(110, montant.getPreferredSize().height));
        l.add(montant);
        l.add(Box.createHorizontalStrut(10));
        l.add(Style.texte("DA  en", Style.gras(15), Style.GRIS));
        l.add(Box.createHorizontalStrut(10));
        l.add(devise);
        l.setAlignmentX(LEFT_ALIGNMENT);
        conv.add(l);
        conv.add(Box.createVerticalStrut(14));
        resultat.setAlignmentX(LEFT_ALIGNMENT);
        conv.add(resultat);
        ajouter(conv);

        montant.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e)  { convertir(); }
            public void removeUpdate(DocumentEvent e)  { convertir(); }
            public void changedUpdate(DocumentEvent e) { convertir(); }
        });
        devise.addActionListener(e -> convertir());
    }

    @Override
    public void actualiser(Compte c) {
        try {
            taux = fenetre.getBanque().tauxDeChange();
            liste.removeAll();
            Object choix = devise.getSelectedItem();
            devise.removeAllItems();
            for (Map.Entry<String, Double> t : taux.entrySet()) {
                liste.add(ligne(t.getKey(), t.getValue(), c.getSolde()));
                devise.addItem(t.getKey());
            }
            if (choix != null) {
                devise.setSelectedItem(choix);
            }
        } catch (Exception e) {
            Style.erreur(this, Style.message(e));
        }
        revalidate();
        repaint();
    }

    private void convertir() {
        try {
            double m = Style.lireMontant(montant.getText());
            String d = (String) devise.getSelectedItem();
            resultat.setText(Style.argent(m) + "  =  " + Style.nombre(m / taux.get(d)) + " " + d);
        } catch (Exception e) {
            resultat.setText(" ");
        }
    }

    // Une devise : pastille, nom, cours, et le solde du client dans cette devise
    static JPanel ligne(String code, double taux, double solde) {
        JPanel p = new JPanel(new BorderLayout(12, 0));
        p.setOpaque(false);
        p.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Style.LIGNE),
                BorderFactory.createEmptyBorder(6, 0, 8, 0)));
        p.add(Style.pastille(code, COULEURS.getOrDefault(code, Style.P_ROSE), 42), BorderLayout.WEST);
        JPanel noms = new JPanel(new GridLayout(2, 1));
        noms.setOpaque(false);
        noms.add(Style.texte(NOMS.getOrDefault(code, code), Style.gras(14), Style.TEXTE));
        noms.add(Style.texte("1 " + code + " = " + Style.argent(taux), Style.police(12), Style.GRIS));
        p.add(noms, BorderLayout.CENTER);
        JLabel v = Style.texte(Style.nombre(solde / taux) + " " + code, Style.gras(14), Style.TEXTE);
        p.add(v, BorderLayout.EAST);
        return p;
    }

    private void ajouter(JComponent c) {
        c.setAlignmentX(LEFT_ALIGNMENT);
        add(c);
    }
}
