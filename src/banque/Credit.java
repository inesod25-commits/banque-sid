package banque;

import java.io.Serializable;
import java.time.LocalDate;

// Un crédit bancaire : proposé par le serveur, puis remboursé échéance par échéance
public class Credit implements Serializable {

    private static final long serialVersionUID = 1L;

    private final double montant;            // somme empruntée
    private final int nbEcheances;           // (70 - âge) x 12 mois
    private final double mensualite;         // montant de chaque échéance
    private final int echeancesRestantes;    // diminue à chaque paiement
    private final double resteAPayer;        // diminue à chaque paiement
    private final LocalDate dateDebut;

    public Credit(double montant, int nbEcheances, double mensualite,
                  int echeancesRestantes, double resteAPayer, LocalDate dateDebut) {
        this.montant = montant;
        this.nbEcheances = nbEcheances;
        this.mensualite = mensualite;
        this.echeancesRestantes = echeancesRestantes;
        this.resteAPayer = resteAPayer;
        this.dateDebut = dateDebut;
    }

    public double getMontant()           { return montant; }
    public int getNbEcheances()          { return nbEcheances; }
    public double getMensualite()        { return mensualite; }
    public int getEcheancesRestantes()   { return echeancesRestantes; }
    public double getResteAPayer()       { return resteAPayer; }
    public LocalDate getDateDebut()      { return dateDebut; }

    public int getEcheancesPayees()      { return nbEcheances - echeancesRestantes; }
    public boolean estRembourse()        { return echeancesRestantes == 0; }
}
