package banque;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

// Etape 1 : l'interface de l'objet distant
//  - condition 1 : elle hérite de Remote
//  - condition 2 : toutes les méthodes lèvent RemoteException
public interface BanqueInterface extends Remote {

    // ---- Compte ----
    // Le client choisit son mot de passe ; le serveur lui donne son numéro de compte
    Compte creerCompte(String nom, String prenom, LocalDate dateNaissance, double salaire, double depotInitial,
                       String motDePasse) throws RemoteException, BanqueException;

    // Connexion : numéro de compte + mot de passe
    Compte connexion(String numero, String motDePasse) throws RemoteException, BanqueException;

    Compte consulterCompte(String numero) throws RemoteException, BanqueException;

    // ---- Versement et retrait ----
    Compte verser(String numero, double montant) throws RemoteException, BanqueException;

    Compte retirer(String numero, double montant) throws RemoteException, BanqueException;

    // ---- Virement de compte à compte ----
    // 1. le client tape le numéro du destinataire, le serveur renvoie son nom pour vérification
    String nomDuTitulaire(String numero) throws RemoteException, BanqueException;

    // 2. après validation, le virement est effectué
    Compte virement(String numeroSource, String numeroDestination, double montant)
            throws RemoteException, BanqueException;

    // ---- Historique et devises ----
    List<Operation> historique(String numero) throws RemoteException, BanqueException;

    Map<String, Double> tauxDeChange() throws RemoteException, BanqueException;

    // ---- Crédit bancaire ----
    // Montant maximum : 30 % du salaire x (70 - âge) x 12 mois
    double creditMaximum(String numero) throws RemoteException, BanqueException;

    // Fonction booléenne : true si le crédit peut être accordé
    boolean creditAccorde(String numero, double montant) throws RemoteException, BanqueException;

    // Proposition du serveur : nombre d'échéances et montant de chaque échéance
    Credit simulerCredit(String numero, double montant) throws RemoteException, BanqueException;

    // Le client accepte : l'argent est versé sur son compte
    Credit accepterCredit(String numero, double montant) throws RemoteException, BanqueException;

    // Crédit en cours du client (null s'il n'en a pas)
    Credit creditEnCours(String numero) throws RemoteException, BanqueException;

    // Paiement d'une échéance : le nombre d'échéances et le reste à payer diminuent
    Credit payerEcheance(String numero) throws RemoteException, BanqueException;
}
