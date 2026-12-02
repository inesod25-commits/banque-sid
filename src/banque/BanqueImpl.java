package banque;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Etape 2 : l'implémentation de l'objet distant
//  - condition 1 : hérite de UnicastRemoteObject et implémente l'interface
//  - condition 2 : toutes les méthodes lèvent RemoteException
//
// Les méthodes sont "synchronized" : si deux clients agissent en même temps,
// le serveur les traite l'un après l'autre (pas de solde faux).
public class BanqueImpl extends UnicastRemoteObject implements BanqueInterface {

    private static final long serialVersionUID = 1L;

    // Règles du crédit données par la prof
    public static final int AGE_MAX_CREDIT = 40;      // il faut avoir MOINS de 40 ans
    public static final int AGE_FIN_CREDIT = 70;      // âge moyen : remboursement fini à 70 ans
    public static final double PART_DU_SALAIRE = 0.30; // chaque échéance = 30 % du salaire au plus

    private final transient BanqueDAO dao = new BanqueDAO();
    private final transient Random hasard = new Random();

    // Sécurité de la connexion : après 3 erreurs, le compte est bloqué 5 minutes
    private static final int ESSAIS_MAX = 3;
    private final transient Map<String, Integer> erreurs = new HashMap<>();
    private final transient Map<String, LocalDateTime> bloqueJusqua = new HashMap<>();

    protected BanqueImpl() throws RemoteException {
        super();
    }

    // ================================================================= compte

    @Override
    public synchronized Compte creerCompte(String nom, String prenom, LocalDate dateNaissance,
                                           double salaire, double depotInitial, String motDePasse) throws BanqueException {
        if (nom == null || nom.isBlank() || prenom == null || prenom.isBlank()) {
            throw new BanqueException("Le nom et le prénom sont obligatoires.");
        }
        if (dateNaissance == null || dateNaissance.isAfter(LocalDate.now())) {
            throw new BanqueException("La date de naissance n'est pas valide.");
        }
        Compte essai = new Compte("", nom, prenom, dateNaissance, 0, 0);
        if (essai.getAge() < 18) {
            throw new BanqueException("Il faut avoir au moins 18 ans pour ouvrir un compte.");
        }
        if (salaire < 0 || depotInitial < 0) {
            throw new BanqueException("Le salaire et le premier versement ne peuvent pas être négatifs.");
        }
        if (motDePasse == null || motDePasse.length() < 6) {
            throw new BanqueException("Le mot de passe doit contenir au moins 6 caractères.");
        }
        try {
            // Le serveur donne un numéro de compte UNIQUE : on tire au hasard jusqu'à en trouver un libre
            String numero;
            do {
                numero = "SID" + (100000 + hasard.nextInt(900000));
            } while (dao.existe(numero));

            Compte compte = new Compte(numero, nom.trim(), prenom.trim(), dateNaissance, salaire, depotInitial);
            dao.creer(compte, MotDePasse.hacher(motDePasse),
                    new Operation("OUVERTURE", "Ouverture du compte", depotInitial, depotInitial, maintenant()));
            System.out.println("Nouveau compte : " + numero + " (" + compte.getNomComplet() + ")");
            return compte;
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    @Override
    public synchronized Compte connexion(String numero, String motDePasse) throws BanqueException {
        String num = numero == null ? "" : numero.trim().toUpperCase();
        LocalDateTime fin = bloqueJusqua.get(num);
        if (fin != null && fin.isAfter(LocalDateTime.now())) {
            throw new BanqueException("Trop d'erreurs : ce compte est bloqué pendant 5 minutes.");
        }
        try {
            if (!MotDePasse.verifier(motDePasse, dao.motDePasse(num))) {
                int n = erreurs.getOrDefault(num, 0) + 1;
                erreurs.put(num, n);
                if (n >= ESSAIS_MAX) {
                    erreurs.remove(num);
                    bloqueJusqua.put(num, LocalDateTime.now().plusMinutes(5));
                    System.out.println("Compte " + num + " bloqué 5 minutes après " + ESSAIS_MAX + " erreurs");
                    throw new BanqueException("Trop d'erreurs : ce compte est bloqué pendant 5 minutes.");
                }
                // Même message si le compte n'existe pas : on ne dit pas quel champ est faux
                throw new BanqueException("Numéro de compte ou mot de passe incorrect. Il vous reste "
                        + (ESSAIS_MAX - n) + " essai(s).");
            }
        } catch (SQLException e) {
            throw erreurBase(e);
        }
        erreurs.remove(num);
        bloqueJusqua.remove(num);
        System.out.println("Connexion de " + num);
        return consulterCompte(num);
    }

    @Override
    public Compte consulterCompte(String numero) throws BanqueException {
        try {
            Compte c = dao.trouver(numero == null ? "" : numero.trim().toUpperCase());
            if (c == null) {
                throw new BanqueException("Aucun compte ne porte le numéro " + numero + ".");
            }
            return c;
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    // ===================================================== versement / retrait

    @Override
    public synchronized Compte verser(String numero, double montant) throws BanqueException {
        verifierMontant(montant);
        Compte c = consulterCompte(numero);
        double solde = arrondir(c.getSolde() + montant);
        enregistrer(c.getNumero(), solde, new Operation("VERSEMENT", "Versement", montant, solde, maintenant()));
        System.out.println("Versement de " + montant + " DA sur " + c.getNumero());
        return c.avecSolde(solde);
    }

    @Override
    public synchronized Compte retirer(String numero, double montant) throws BanqueException {
        verifierMontant(montant);
        Compte c = consulterCompte(numero);
        if (montant > c.getSolde()) {
            throw new BanqueException("Solde insuffisant : vous avez " + argent(c.getSolde()) + ".");
        }
        double solde = arrondir(c.getSolde() - montant);
        enregistrer(c.getNumero(), solde, new Operation("RETRAIT", "Retrait", montant, solde, maintenant()));
        System.out.println("Retrait de " + montant + " DA sur " + c.getNumero());
        return c.avecSolde(solde);
    }

    // ================================================================ virement

    @Override
    public String nomDuTitulaire(String numero) throws BanqueException {
        return consulterCompte(numero).getNomComplet();
    }

    @Override
    public synchronized Compte virement(String numeroSource, String numeroDestination, double montant)
            throws BanqueException {
        verifierMontant(montant);
        Compte source = consulterCompte(numeroSource);
        Compte destination = consulterCompte(numeroDestination);
        if (source.getNumero().equals(destination.getNumero())) {
            throw new BanqueException("Vous ne pouvez pas faire un virement vers votre propre compte.");
        }
        if (montant > source.getSolde()) {
            throw new BanqueException("Solde insuffisant : vous avez " + argent(source.getSolde()) + ".");
        }
        double soldeSource = arrondir(source.getSolde() - montant);
        double soldeDestination = arrondir(destination.getSolde() + montant);
        LocalDateTime date = maintenant();
        try {
            dao.virement(
                    source.getNumero(), soldeSource,
                    new Operation("VIREMENT_EMIS", "Virement vers " + destination.getNomComplet(), montant, soldeSource, date),
                    destination.getNumero(), soldeDestination,
                    new Operation("VIREMENT_RECU", "Virement de " + source.getNomComplet(), montant, soldeDestination, date));
        } catch (SQLException e) {
            throw erreurBase(e);
        }
        System.out.println("Virement de " + montant + " DA : " + source.getNumero() + " -> " + destination.getNumero());
        return source.avecSolde(soldeSource);
    }

    // ===================================================== historique, devises

    @Override
    public List<Operation> historique(String numero) throws BanqueException {
        Compte c = consulterCompte(numero);
        try {
            return dao.historique(c.getNumero());
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    @Override
    public Map<String, Double> tauxDeChange() throws BanqueException {
        try {
            return dao.tauxDeChange();
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    // ================================================================= crédit
    //
    //  nombre d'échéances  = (70 - âge) x 12 mois
    //  crédit maximum      = 30 % du salaire x nombre d'échéances
    //  montant d'une échéance = crédit demandé / nombre d'échéances
    //
    //  Exemple : 20 ans, salaire 85 000 DA
    //    échéances = (70 - 20) x 12 = 600 mois
    //    maximum   = 25 500 x 600 = 15 300 000 DA

    // Nombre d'échéances selon l'âge du client
    private int nombreEcheances(Compte c) {
        return (AGE_FIN_CREDIT - c.getAge()) * 12;
    }

    @Override
    public double creditMaximum(String numero) throws BanqueException {
        Compte c = consulterCompte(numero);
        if (c.getAge() >= AGE_MAX_CREDIT || c.getSalaire() <= 0) {
            return 0;
        }
        return arrondir(PART_DU_SALAIRE * c.getSalaire() * nombreEcheances(c));
    }

    // La fonction booléenne demandée : le crédit est-il accordé ?
    @Override
    public boolean creditAccorde(String numero, double montant) throws BanqueException {
        return montant > 0 && montant <= creditMaximum(numero);
    }

    @Override
    public Credit simulerCredit(String numero, double montant) throws BanqueException {
        Compte c = consulterCompte(numero);
        Credit enCours = creditEnCours(numero);
        if (enCours != null) {
            throw new BanqueException("Vous avez déjà un crédit en cours : il reste "
                    + enCours.getEcheancesRestantes() + " échéances à payer.");
        }
        if (c.getAge() >= AGE_MAX_CREDIT) {
            throw new BanqueException("Crédit refusé : il faut avoir moins de " + AGE_MAX_CREDIT
                    + " ans (vous avez " + c.getAge() + " ans).");
        }
        if (c.getSalaire() <= 0) {
            throw new BanqueException("Crédit refusé : il faut avoir un salaire.");
        }
        if (!creditAccorde(numero, montant)) {
            throw new BanqueException("Crédit refusé : le montant maximum que vous pouvez obtenir est "
                    + argent(creditMaximum(numero)) + ".");
        }
        int n = nombreEcheances(c);
        double mensualite = Math.ceil(montant / n * 100) / 100;   // arrondi au centime supérieur
        return new Credit(montant, n, mensualite, n, montant, LocalDate.now());
    }

    @Override
    public synchronized Credit accepterCredit(String numero, double montant) throws BanqueException {
        // Le serveur refait toutes les vérifications : on ne fait pas confiance au client
        Credit credit = simulerCredit(numero, montant);
        Compte c = consulterCompte(numero);
        double solde = arrondir(c.getSolde() + montant);
        try {
            dao.enregistrerCredit(c.getNumero(), credit, solde,
                    new Operation("CREDIT", "Crédit bancaire accordé", montant, solde, maintenant()));
        } catch (SQLException e) {
            throw erreurBase(e);
        }
        System.out.println("Crédit de " + montant + " DA accordé à " + c.getNumero());
        return credit;
    }

    @Override
    public Credit creditEnCours(String numero) throws BanqueException {
        Compte c = consulterCompte(numero);
        try {
            Credit credit = dao.trouverCredit(c.getNumero());
            return credit == null || credit.estRembourse() ? null : credit;
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    @Override
    public synchronized Credit payerEcheance(String numero) throws BanqueException {
        Compte c = consulterCompte(numero);
        Credit credit = creditEnCours(numero);
        if (credit == null) {
            throw new BanqueException("Vous n'avez pas de crédit en cours.");
        }
        // La dernière échéance peut être un peu plus petite (arrondis)
        double aPayer = Math.min(credit.getMensualite(), credit.getResteAPayer());
        if (aPayer > c.getSolde()) {
            throw new BanqueException("Solde insuffisant pour payer l'échéance de " + argent(aPayer) + ".");
        }
        int restantes = credit.getEcheancesRestantes() - 1;
        double reste = restantes == 0 ? 0 : arrondir(credit.getResteAPayer() - aPayer);
        Credit apres = new Credit(credit.getMontant(), credit.getNbEcheances(), credit.getMensualite(),
                restantes, reste, credit.getDateDebut());
        double solde = arrondir(c.getSolde() - aPayer);
        String libelle = "Échéance " + apres.getEcheancesPayees() + "/" + credit.getNbEcheances() + " du crédit";
        try {
            dao.enregistrerCredit(c.getNumero(), apres, solde, new Operation("ECHEANCE", libelle, aPayer, solde, maintenant()));
        } catch (SQLException e) {
            throw erreurBase(e);
        }
        System.out.println(libelle + " payée par " + c.getNumero());
        return apres;
    }

    // ================================================================= outils

    private void enregistrer(String numero, double solde, Operation op) throws BanqueException {
        try {
            dao.mouvement(numero, solde, op);
        } catch (SQLException e) {
            throw erreurBase(e);
        }
    }

    private static void verifierMontant(double montant) throws BanqueException {
        if (Double.isNaN(montant) || montant <= 0) {
            throw new BanqueException("Le montant doit être supérieur à zéro.");
        }
        if (montant > 100_000_000) {
            throw new BanqueException("Montant trop élevé.");
        }
    }

    private static BanqueException erreurBase(SQLException e) {
        System.out.println("Erreur MySQL : " + e.getMessage());
        return new BanqueException("Erreur de la base de données. Vérifiez que MySQL est lancé.");
    }

    private static LocalDateTime maintenant() {
        return LocalDateTime.now().withNano(0);
    }

    private static double arrondir(double v) {
        return Math.round(v * 100) / 100.0;
    }

    private static String argent(double v) {
        return String.format(java.util.Locale.FRANCE, "%,.2f DA", v).replace(' ', ' ').replace(' ', ' ');
    }
}
