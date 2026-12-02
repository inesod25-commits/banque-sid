package banque;

import javax.swing.*;
import java.rmi.Naming;

// Etape 4 : le client
//  - condition 1 : récupérer la référence de l'objet distant dans l'annuaire
//  - condition 2 : appeler ses méthodes (ici depuis l'interface graphique)
public class Client {

    public static void main(String[] args) {
        String serveur = args.length > 0 ? args[0] : "localhost";
        SwingUtilities.invokeLater(() -> {
            Style.appliquer();
            try {
                BanqueInterface banque = (BanqueInterface) Naming.lookup("rmi://" + serveur + ":1099/banque");
                new ConnexionFrame(banque).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "Impossible de joindre le serveur de la banque.\n"
                        + "Lancez d'abord Serveur.java.", "Banque SID", JOptionPane.ERROR_MESSAGE);
                System.exit(0);
            }
        });
    }
}
