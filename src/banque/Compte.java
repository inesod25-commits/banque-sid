package banque;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.Period;

// Un compte bancaire. Il voyage du serveur vers le client par RMI : il doit être Serializable.
public class Compte implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String numero;
    private final String nom;
    private final String prenom;
    private final LocalDate dateNaissance;
    private final double salaire;
    private final double solde;

    public Compte(String numero, String nom, String prenom, LocalDate dateNaissance, double salaire, double solde) {
        this.numero = numero;
        this.nom = nom;
        this.prenom = prenom;
        this.dateNaissance = dateNaissance;
        this.salaire = salaire;
        this.solde = solde;
    }

    public String getNumero()           { return numero; }
    public String getNom()              { return nom; }
    public String getPrenom()           { return prenom; }
    public LocalDate getDateNaissance() { return dateNaissance; }
    public double getSalaire()          { return salaire; }
    public double getSolde()            { return solde; }

    public String getNomComplet()       { return prenom + " " + nom; }

    // L'âge est calculé à partir de la date de naissance
    public int getAge() {
        return Period.between(dateNaissance, LocalDate.now()).getYears();
    }

    // Copie du compte avec un nouveau solde
    public Compte avecSolde(double nouveauSolde) {
        return new Compte(numero, nom, prenom, dateNaissance, salaire, nouveauSolde);
    }
}
