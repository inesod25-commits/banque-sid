package banque;

import java.io.Serializable;
import java.time.LocalDateTime;

// Une ligne de l'historique du compte
public class Operation implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String type;      // OUVERTURE, VERSEMENT, RETRAIT, VIREMENT_EMIS, VIREMENT_RECU, CREDIT, ECHEANCE
    private final String libelle;   // ex : "Virement vers Sara Haddad"
    private final double montant;   // toujours positif
    private final double soldeApres;
    private final LocalDateTime date;

    public Operation(String type, String libelle, double montant, double soldeApres, LocalDateTime date) {
        this.type = type;
        this.libelle = libelle;
        this.montant = montant;
        this.soldeApres = soldeApres;
        this.date = date;
    }

    public String getType()          { return type; }
    public String getLibelle()       { return libelle; }
    public double getMontant()       { return montant; }
    public double getSoldeApres()    { return soldeApres; }
    public LocalDateTime getDate()   { return date; }

    // true si l'argent sort du compte
    public boolean estUneSortie() {
        return type.equals("RETRAIT") || type.equals("VIREMENT_EMIS") || type.equals("ECHEANCE");
    }
}
