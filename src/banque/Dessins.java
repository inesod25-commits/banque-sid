package banque;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

// Les petits dessins de l'application : courbe du solde, anneau du crédit,
// tirelire et rosace de la page de connexion.
public class Dessins {

    // ------------------------------------------------------------------ courbe

    // Courbe de l'évolution du solde, construite à partir de l'historique
    public static class Courbe extends JComponent {

        private List<Double> soldes = new ArrayList<>();

        public Courbe() {
            setPreferredSize(new Dimension(300, 150));
        }

        public void setSoldes(List<Double> soldes) {
            this.soldes = soldes;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (soldes.size() < 2) {
                g.setColor(Style.GRIS);
                g.setFont(Style.police(13));
                g.drawString("Pas encore assez d'opérations pour tracer la courbe.", 0, 30);
                return;
            }
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double min = soldes.stream().mapToDouble(d -> d).min().orElse(0);
            double max = soldes.stream().mapToDouble(d -> d).max().orElse(1);
            if (max - min < 1) {
                max = min + 1;
            }
            int w = getWidth() - 8, h = getHeight() - 10, n = soldes.size();
            Path2D ligne = new Path2D.Double();
            double[] xs = new double[n], ys = new double[n];
            for (int i = 0; i < n; i++) {
                xs[i] = 4 + i * (double) w / (n - 1);
                ys[i] = 6 + (h - 12) * (1 - (soldes.get(i) - min) / (max - min));
                if (i == 0) {
                    ligne.moveTo(xs[i], ys[i]);
                } else {   // courbe lissée
                    double cx = (xs[i - 1] + xs[i]) / 2;
                    ligne.curveTo(cx, ys[i - 1], cx, ys[i], xs[i], ys[i]);
                }
            }
            Path2D aire = new Path2D.Double(ligne);
            aire.lineTo(xs[n - 1], h + 6);
            aire.lineTo(xs[0], h + 6);
            aire.closePath();
            g2.setPaint(new GradientPaint(0, 0, new Color(232, 120, 154, 70), 0, h, new Color(232, 120, 154, 0)));
            g2.fill(aire);
            g2.setColor(Style.ROSE);
            g2.setStroke(new BasicStroke(3f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(ligne);
            g2.fill(new Ellipse2D.Double(xs[n - 1] - 5, ys[n - 1] - 5, 10, 10));
            g2.setColor(Color.WHITE);
            g2.fill(new Ellipse2D.Double(xs[n - 1] - 2, ys[n - 1] - 2, 4, 4));
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ anneau

    // Anneau qui montre la part déjà remboursée d'un crédit (ou une part du salaire)
    public static class Anneau extends JComponent {

        private double part;      // entre 0 et 1
        private String texte = "";
        private final Color couleur;

        public Anneau(int taille, Color couleur) {
            this.couleur = couleur;
            setPreferredSize(new Dimension(taille, taille));
            setMinimumSize(new Dimension(taille, taille));
            setMaximumSize(new Dimension(taille, taille));
        }

        public void setValeur(double part, String texte) {
            this.part = Math.max(0, Math.min(1, part));
            this.texte = texte;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            int t = Math.min(getWidth(), getHeight());
            int e = Math.max(10, t / 7);
            g2.setStroke(new BasicStroke(e, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.setColor(Style.melange(couleur, Color.WHITE, 0.75f));
            g2.drawOval(e / 2 + 1, e / 2 + 1, t - e - 2, t - e - 2);
            if (part > 0) {
                g2.setColor(couleur);
                g2.drawArc(e / 2 + 1, e / 2 + 1, t - e - 2, t - e - 2, 90, (int) Math.round(-360 * Math.max(part, 0.01)));
            }
            g2.setColor(Style.TEXTE);
            g2.setFont(Style.gras(t / 6.2f));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(texte, (t - fm.stringWidth(texte)) / 2, (t + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    // ---------------------------------------------------------------- tirelire

    // Petite tirelire rose dessinée avec des formes simples
    public static class Tirelire extends JComponent {

        public Tirelire(int taille) {
            setPreferredSize(new Dimension(taille, taille));
            setMinimumSize(new Dimension(taille, taille));
            setMaximumSize(new Dimension(taille, taille));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            double s = Math.min(getWidth(), getHeight()) / 100.0;
            g2.scale(s, s);
            Color corps = new Color(0xF7B6C8), fonce = new Color(0xE8789A);
            // pièce qui tombe
            g2.setColor(new Color(0xF2C94C));
            g2.fill(new Ellipse2D.Double(44, 2, 20, 20));
            g2.setColor(new Color(0xE0B13A));
            g2.fill(new RoundRectangle2D.Double(52, 7, 4, 10, 3, 3));
            // pattes
            g2.setColor(fonce);
            g2.fill(new RoundRectangle2D.Double(26, 74, 12, 18, 6, 6));
            g2.fill(new RoundRectangle2D.Double(62, 74, 12, 18, 6, 6));
            // corps
            g2.setColor(corps);
            g2.fill(new Ellipse2D.Double(12, 28, 76, 56));
            // oreille
            Path2D oreille = new Path2D.Double();
            oreille.moveTo(34, 34);
            oreille.lineTo(40, 18);
            oreille.lineTo(50, 31);
            oreille.closePath();
            g2.fill(oreille);
            // fente
            g2.setColor(fonce);
            g2.fill(new RoundRectangle2D.Double(46, 32, 18, 4, 4, 4));
            // groin
            g2.setColor(new Color(0xF49AB4));
            g2.fill(new Ellipse2D.Double(76, 48, 20, 16));
            g2.setColor(fonce);
            g2.fill(new Ellipse2D.Double(81, 53, 3.5, 5));
            g2.fill(new Ellipse2D.Double(88, 53, 3.5, 5));
            // oeil
            g2.setColor(Style.TEXTE);
            g2.fill(new Ellipse2D.Double(66, 44, 5, 5));
            // joue
            g2.setColor(new Color(255, 255, 255, 120));
            g2.fill(new Ellipse2D.Double(24, 40, 22, 12));
            g2.dispose();
        }
    }

    // ------------------------------------------------------------------ rosace

    // Rosace "guillochée" comme sur les billets de banque (page de connexion)
    public static void rosace(Graphics2D g2, double cx, double cy, Color couleur) {
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setStroke(new BasicStroke(1f));
        for (int k = 0; k < 14; k++) {
            g2.setColor(new Color(couleur.getRed(), couleur.getGreen(), couleur.getBlue(), 40 + k * 5));
            Path2D p = new Path2D.Double();
            double r = 90 + k * 9;
            for (int i = 0; i <= 720; i++) {
                double t = i * Math.PI * 2 / 720;
                double rr = r + 20 * Math.sin(12 * t + k * 0.45);
                double x = cx + rr * Math.cos(t), y = cy + rr * Math.sin(t);
                if (i == 0) {
                    p.moveTo(x, y);
                } else {
                    p.lineTo(x, y);
                }
            }
            g2.draw(p);
        }
    }
}
