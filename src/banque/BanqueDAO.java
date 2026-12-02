package banque;

import java.sql.Connection;
import java.sql.Date;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

// Toutes les requêtes MySQL (JDBC) sont ici.
// Les opérations qui modifient plusieurs tables se font dans une TRANSACTION :
// soit tout est enregistré, soit rien (commit / rollback).
public class BanqueDAO {

    // >>> A adapter : votre mot de passe MySQL <<<
    private static final String URL = "jdbc:mysql://localhost:3306/banque_sid";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private Connection connexion() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // ---------------------------------------------------------------- comptes

    public boolean existe(String numero) throws SQLException {
        return trouver(numero) != null;
    }

    public Compte trouver(String numero) throws SQLException {
        try (Connection c = connexion();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM compte WHERE numero = ?")) {
            ps.setString(1, numero);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return new Compte(rs.getString("numero"), rs.getString("nom"), rs.getString("prenom"),
                    rs.getDate("date_naissance").toLocalDate(), rs.getDouble("salaire"), rs.getDouble("solde"));
        }
    }

    public void creer(Compte compte, String motDePasseHache, Operation ouverture) throws SQLException {
        try (Connection c = connexion()) {
            c.setAutoCommit(false);
            try {
                PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO compte (numero, nom, prenom, date_naissance, salaire, solde, mot_de_passe) "
                        + "VALUES (?, ?, ?, ?, ?, ?, ?)");
                ps.setString(1, compte.getNumero());
                ps.setString(2, compte.getNom());
                ps.setString(3, compte.getPrenom());
                ps.setDate(4, Date.valueOf(compte.getDateNaissance()));
                ps.setDouble(5, compte.getSalaire());
                ps.setDouble(6, compte.getSolde());
                ps.setString(7, motDePasseHache);
                ps.executeUpdate();
                ajouterOperation(c, compte.getNumero(), ouverture);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Le mot de passe haché ("sel:empreinte") du compte, ou null si le compte n'existe pas
    public String motDePasse(String numero) throws SQLException {
        try (Connection c = connexion();
             PreparedStatement ps = c.prepareStatement("SELECT mot_de_passe FROM compte WHERE numero = ?")) {
            ps.setString(1, numero);
            ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getString(1) : null;
        }
    }

    // Versement, retrait : nouveau solde + ligne d'historique
    public void mouvement(String numero, double nouveauSolde, Operation op) throws SQLException {
        try (Connection c = connexion()) {
            c.setAutoCommit(false);
            try {
                changerSolde(c, numero, nouveauSolde);
                ajouterOperation(c, numero, op);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // Virement : les DEUX comptes sont modifiés dans la même transaction
    public void virement(String source, double soldeSource, Operation opSource,
                         String destination, double soldeDestination, Operation opDestination) throws SQLException {
        try (Connection c = connexion()) {
            c.setAutoCommit(false);
            try {
                changerSolde(c, source, soldeSource);
                ajouterOperation(c, source, opSource);
                changerSolde(c, destination, soldeDestination);
                ajouterOperation(c, destination, opDestination);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<Operation> historique(String numero) throws SQLException {
        List<Operation> liste = new ArrayList<>();
        try (Connection c = connexion();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT * FROM operation WHERE numero = ? ORDER BY date_op DESC, id DESC")) {
            ps.setString(1, numero);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                liste.add(new Operation(rs.getString("type"), rs.getString("libelle"), rs.getDouble("montant"),
                        rs.getDouble("solde_apres"), rs.getTimestamp("date_op").toLocalDateTime()));
            }
        }
        return liste;
    }

    public Map<String, Double> tauxDeChange() throws SQLException {
        Map<String, Double> taux = new LinkedHashMap<>();
        try (Connection c = connexion();
             PreparedStatement ps = c.prepareStatement("SELECT devise, taux FROM taux_change ORDER BY devise")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                taux.put(rs.getString("devise"), rs.getDouble("taux"));
            }
        }
        return taux;
    }

    // ---------------------------------------------------------------- crédit

    public Credit trouverCredit(String numero) throws SQLException {
        try (Connection c = connexion();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM credit WHERE numero = ?")) {
            ps.setString(1, numero);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                return null;
            }
            return new Credit(rs.getDouble("montant"), rs.getInt("nb_echeances"), rs.getDouble("mensualite"),
                    rs.getInt("echeances_restantes"), rs.getDouble("reste_a_payer"),
                    rs.getDate("date_debut").toLocalDate());
        }
    }

    // Enregistre le crédit (nouveau ou mis à jour), change le solde et ajoute l'opération
    public void enregistrerCredit(String numero, Credit credit, double nouveauSolde, Operation op) throws SQLException {
        try (Connection c = connexion()) {
            c.setAutoCommit(false);
            try {
                PreparedStatement suppr = c.prepareStatement("DELETE FROM credit WHERE numero = ?");
                suppr.setString(1, numero);
                suppr.executeUpdate();

                PreparedStatement ps = c.prepareStatement("INSERT INTO credit (numero, montant, nb_echeances, "
                        + "mensualite, echeances_restantes, reste_a_payer, date_debut) VALUES (?, ?, ?, ?, ?, ?, ?)");
                ps.setString(1, numero);
                ps.setDouble(2, credit.getMontant());
                ps.setInt(3, credit.getNbEcheances());
                ps.setDouble(4, credit.getMensualite());
                ps.setInt(5, credit.getEcheancesRestantes());
                ps.setDouble(6, credit.getResteAPayer());
                ps.setDate(7, Date.valueOf(credit.getDateDebut()));
                ps.executeUpdate();

                changerSolde(c, numero, nouveauSolde);
                ajouterOperation(c, numero, op);
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ---------------------------------------------------------------- outils

    private void changerSolde(Connection c, String numero, double solde) throws SQLException {
        PreparedStatement ps = c.prepareStatement("UPDATE compte SET solde = ? WHERE numero = ?");
        ps.setDouble(1, solde);
        ps.setString(2, numero);
        ps.executeUpdate();
    }

    private void ajouterOperation(Connection c, String numero, Operation op) throws SQLException {
        PreparedStatement ps = c.prepareStatement("INSERT INTO operation "
                + "(numero, type, libelle, montant, solde_apres, date_op) VALUES (?, ?, ?, ?, ?, ?)");
        ps.setString(1, numero);
        ps.setString(2, op.getType());
        ps.setString(3, op.getLibelle());
        ps.setDouble(4, op.getMontant());
        ps.setDouble(5, op.getSoldeApres());
        ps.setTimestamp(6, Timestamp.valueOf(op.getDate()));
        ps.executeUpdate();
    }
}
