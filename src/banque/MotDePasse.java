package banque;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;

// Les mots de passe ne sont JAMAIS enregistrés en clair dans la base.
// On enregistre "sel:empreinte" où empreinte = SHA-256(sel + mot de passe).
//  - le sel est un nombre aléatoire différent pour chaque client :
//    deux clients avec le même mot de passe n'ont pas la même empreinte ;
//  - à la connexion, on recalcule l'empreinte et on compare.
public class MotDePasse {

    private static final SecureRandom HASARD = new SecureRandom();

    // Transforme un mot de passe en "sel:empreinte" (ce qui est stocké dans MySQL)
    public static String hacher(String motDePasse) {
        byte[] sel = new byte[16];
        HASARD.nextBytes(sel);
        String selTexte = Base64.getEncoder().encodeToString(sel);
        return selTexte + ":" + empreinte(selTexte, motDePasse);
    }

    // Vérifie un mot de passe tapé par le client
    public static boolean verifier(String motDePasse, String stocke) {
        if (motDePasse == null || stocke == null || !stocke.contains(":")) {
            return false;
        }
        String[] parties = stocke.split(":");
        byte[] attendu = parties[1].getBytes(StandardCharsets.UTF_8);
        byte[] calcule = empreinte(parties[0], motDePasse).getBytes(StandardCharsets.UTF_8);
        return MessageDigest.isEqual(attendu, calcule);   // comparaison en temps constant
    }

    private static String empreinte(String sel, String motDePasse) {
        try {
            MessageDigest sha = MessageDigest.getInstance("SHA-256");
            byte[] h = sha.digest((sel + motDePasse).getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(h);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // Petit outil : java banque.MotDePasse banque123  -> affiche la valeur à mettre dans le script SQL
    public static void main(String[] args) {
        System.out.println(hacher(args.length > 0 ? args[0] : "banque123"));
    }
}
