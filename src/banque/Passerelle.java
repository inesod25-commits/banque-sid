package banque;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.rmi.Naming;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Passerelle pour le site web.
// Un navigateur ne sait pas faire du RMI : la page web/index.html envoie des requêtes HTTP
// à cette classe, qui est un CLIENT RMI (comme Client.java) et appelle l'objet distant.
//
//   navigateur  --HTTP-->  Passerelle  --RMI-->  Serveur (BanqueImpl)  --JDBC-->  MySQL
public class Passerelle {

    private static BanqueInterface banque;

    public static void main(String[] args) throws Exception {
        // On attend que le serveur RMI soit prêt (10 essais)
        for (int essai = 1; banque == null; essai++) {
            try {
                banque = (BanqueInterface) Naming.lookup("rmi://localhost:1099/banque");
            } catch (Exception e) {
                if (essai == 10) {
                    System.out.println("Serveur introuvable : lancez d'abord Serveur.java.");
                    return;
                }
                Thread.sleep(1000);
            }
        }
        HttpServer http = HttpServer.create(new InetSocketAddress("127.0.0.1", 8080), 0);
        http.createContext("/api/", Passerelle::traiter);
        http.start();
        System.out.println("Passerelle prête. Ouvrez web/index.html dans votre navigateur.");
    }

    private static void traiter(HttpExchange ex) throws IOException {
        String json;
        try {
            Map<String, String> p = parametres(ex);
            String action = ex.getRequestURI().getPath().substring("/api/".length());
            json = executer(action, p);
        } catch (BanqueException e) {
            json = "{\"ok\":false,\"erreur\":" + texte(e.getMessage()) + "}";
        } catch (NumberFormatException | NullPointerException | java.time.DateTimeException e) {
            json = "{\"ok\":false,\"erreur\":\"Vérifiez les champs : une valeur manque ou n'est pas valide.\"}";
        } catch (Exception e) {
            json = "{\"ok\":false,\"erreur\":\"Le serveur de la banque ne répond pas.\"}";
        }
        byte[] octets = json.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        ex.getResponseHeaders().set("Access-Control-Allow-Origin", "*");   // page ouverte depuis le dossier
        ex.sendResponseHeaders(200, octets.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(octets);
        }
    }

    // Chaque action de la page appelle une méthode de l'objet distant
    private static String executer(String action, Map<String, String> p) throws Exception {
        String numero = p.get("numero");
        switch (action) {
            case "creer":
                return ok(compte(banque.creerCompte(p.get("nom"), p.get("prenom"), LocalDate.parse(p.get("naissance")),
                        nombre(p.get("salaire")), nombre(p.get("depot")), p.get("motdepasse"))));
            case "connexion":
                return ok(compte(banque.connexion(numero, p.get("motdepasse"))));
            case "compte":
                return ok(compte(banque.consulterCompte(numero)));
            case "verser":
                return ok(compte(banque.verser(numero, nombre(p.get("montant")))));
            case "retirer":
                return ok(compte(banque.retirer(numero, nombre(p.get("montant")))));
            case "nom":
                return ok("\"nom\":" + texte(banque.nomDuTitulaire(numero)));
            case "virement":
                return ok(compte(banque.virement(numero, p.get("destination"), nombre(p.get("montant")))));
            case "historique": {
                StringBuilder s = new StringBuilder();
                List<Operation> ops = banque.historique(numero);
                for (Operation o : ops) {
                    s.append(s.length() > 0 ? "," : "").append("{\"type\":").append(texte(o.getType()))
                            .append(",\"libelle\":").append(texte(o.getLibelle()))
                            .append(",\"montant\":").append(o.getMontant())
                            .append(",\"sortie\":").append(o.estUneSortie())
                            .append(",\"solde\":").append(o.getSoldeApres())
                            .append(",\"date\":").append(texte(o.getDate().toString())).append("}");
                }
                return ok("\"operations\":[" + s + "]");
            }
            case "taux": {
                StringBuilder s = new StringBuilder();
                for (Map.Entry<String, Double> t : banque.tauxDeChange().entrySet()) {
                    s.append(s.length() > 0 ? "," : "").append(texte(t.getKey())).append(":").append(t.getValue());
                }
                return ok("\"taux\":{" + s + "}");
            }
            case "credit": {
                Compte c = banque.consulterCompte(numero);
                return ok("\"age\":" + c.getAge() + ",\"salaire\":" + c.getSalaire()
                        + ",\"ageMax\":" + BanqueImpl.AGE_MAX_CREDIT
                        + ",\"nbEcheances\":" + (BanqueImpl.AGE_FIN_CREDIT - c.getAge()) * 12
                        + ",\"maximum\":" + banque.creditMaximum(numero)
                        + ",\"enCours\":" + credit(banque.creditEnCours(numero)));
            }
            case "etudier": {
                double m = nombre(p.get("montant"));
                boolean accorde = banque.creditAccorde(numero, m);   // la fonction booléenne
                return ok("\"accorde\":" + accorde + ",\"maximum\":" + banque.creditMaximum(numero)
                        + ",\"proposition\":" + (accorde ? credit(banque.simulerCredit(numero, m)) : "null"));
            }
            case "accepter":
                return ok("\"credit\":" + credit(banque.accepterCredit(numero, nombre(p.get("montant")))));
            case "payer":
                return ok("\"credit\":" + credit(banque.payerEcheance(numero)));
            default:
                throw new BanqueException("Action inconnue : " + action);
        }
    }

    // ------------------------------------------------------------ JSON

    private static String ok(String contenu) {
        return "{\"ok\":true," + contenu + "}";
    }

    private static String compte(Compte c) {
        return "\"compte\":{\"numero\":" + texte(c.getNumero()) + ",\"nom\":" + texte(c.getNom())
                + ",\"prenom\":" + texte(c.getPrenom()) + ",\"naissance\":" + texte(c.getDateNaissance().toString())
                + ",\"age\":" + c.getAge() + ",\"salaire\":" + c.getSalaire() + ",\"solde\":" + c.getSolde() + "}";
    }

    private static String credit(Credit c) {
        if (c == null) {
            return "null";
        }
        return "{\"montant\":" + c.getMontant() + ",\"nbEcheances\":" + c.getNbEcheances()
                + ",\"mensualite\":" + c.getMensualite() + ",\"restantes\":" + c.getEcheancesRestantes()
                + ",\"reste\":" + c.getResteAPayer() + ",\"payees\":" + c.getEcheancesPayees() + "}";
    }

    // Texte entre guillemets, caractères spéciaux échappés
    private static String texte(String s) {
        StringBuilder b = new StringBuilder("\"");
        for (char ch : s.toCharArray()) {
            if (ch == '"' || ch == '\\') {
                b.append('\\').append(ch);
            } else if (ch < 0x20) {
                b.append(String.format("\\u%04x", (int) ch));
            } else {
                b.append(ch);
            }
        }
        return b.append('"').toString();
    }

    private static double nombre(String s) {
        return Double.parseDouble(s.trim().replace(" ", "").replace(",", "."));
    }

    // Lit "a=1&b=2" envoyé par la page (méthode POST)
    private static Map<String, String> parametres(HttpExchange ex) throws IOException {
        String brut = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> map = new HashMap<>();
        for (String paire : brut.split("&")) {
            if (!paire.isEmpty()) {
                String[] kv = paire.split("=", 2);
                map.put(URLDecoder.decode(kv[0], StandardCharsets.UTF_8),
                        kv.length > 1 ? URLDecoder.decode(kv[1], StandardCharsets.UTF_8) : "");
            }
        }
        return map;
    }
}
