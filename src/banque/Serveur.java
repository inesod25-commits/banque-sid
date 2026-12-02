package banque;

import java.rmi.Naming;
import java.rmi.registry.LocateRegistry;

// Etape 3 : le serveur
//  - condition 1 : instancier l'objet distant
//  - condition 2 : déposer sa référence dans l'annuaire (registry)
public class Serveur {

    public static void main(String[] args) {
        try {
            BanqueImpl banque = new BanqueImpl();
            LocateRegistry.createRegistry(1099);
            Naming.rebind("rmi://localhost:1099/banque", banque);
            System.out.println("Serveur Banque SID prêt sur le port 1099.");
        } catch (Exception e) {
            System.out.println("Impossible de démarrer le serveur : " + e.getMessage());
        }
    }
}
