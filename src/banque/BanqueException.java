package banque;

// Erreur "métier" envoyée au client avec un message clair
// (solde insuffisant, compte introuvable, crédit refusé...)
public class BanqueException extends Exception {

    private static final long serialVersionUID = 1L;

    public BanqueException(String message) {
        super(message);
    }
}
