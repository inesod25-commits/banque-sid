# Banque SID — banque en ligne (Java RMI)

Projet du module SID : une banque en ligne client/serveur en **Java RMI** avec une base **MySQL**.
Deux interfaces graphiques parlent au même serveur :
- une **application Java Swing** ;
- un **site web**, `web/index.html`, à ouvrir dans le navigateur.

## Ce que fait l'application (consignes de la prof)

| Consigne | Où |
|---|---|
| Application graphique (pas en mode console) | `Client.java` (Swing) et `web/index.html` |
| Création de compte avec date de naissance et mot de passe, numéro de compte unique donné par le serveur | Ouvrir un compte → `creerCompte()` |
| Connexion avec numéro de compte et mot de passe | Page d'accueil → `connexion()` |
| Consultation en ligne du solde | Accueil → `consulterCompte()` |
| Versement et retrait : on clique, puis on tape le montant | Boutons Verser / Retirer → `verser()`, `retirer()` |
| Virement : on tape le numéro, le serveur affiche le nom, on valide, puis on tape le montant | Page Virement → `nomDuTitulaire()`, puis `virement()` |
| Historique | Page Historique → `historique()` |
| Taux de change, cours actuel (facultatif) | Page Devises → `tauxDeChange()` |
| Crédit selon le salaire et l'âge, avec une fonction booléenne | Page Crédit → `creditAccorde()` renvoie `true` ou `false` |
| À chaque paiement, le nombre d'échéances et le crédit diminuent | Bouton « Payer une échéance » → `payerEcheance()` |

## Règles du crédit

- Il faut avoir **moins de 40 ans** et un salaire.
- Nombre d'échéances = **(70 − âge) × 12 mois**. Par exemple, à 20 ans : 50 × 12 = 600 échéances.
- Crédit maximum = **30 % du salaire × nombre d'échéances**.
- `creditAccorde(numero, montant)` renvoie `true` si le montant ne dépasse pas ce maximum. Sinon, l'écran affiche le maximum possible.
- Montant de chaque échéance = crédit ÷ nombre d'échéances. Il ne dépasse donc jamais 30 % du salaire.
- Un seul crédit à la fois. Chaque paiement retire l'échéance du solde, puis diminue les échéances restantes et le reste à payer.

Exemple : 30 ans, salaire de 85 000 DA → 480 échéances, crédit maximum de 12 240 000 DA.
Pour 1 500 000 DA, cela fait 480 échéances de 3 125 DA.

## Les fichiers

| Fichier | Rôle |
|---|---|
| `BanqueInterface.java` | **Étape 1** : interface distante (`extends Remote`) |
| `BanqueImpl.java` | **Étape 2** : objet distant (`extends UnicastRemoteObject`), contient toutes les règles |
| `Serveur.java` | **Étape 3** : `createRegistry(1099)` puis `Naming.rebind` |
| `Client.java` | **Étape 4** : `Naming.lookup`, puis ouverture de l'interface graphique |
| `BanqueDAO.java` | Requêtes MySQL (JDBC), avec des transactions pour le virement et le crédit |
| `Compte`, `Operation`, `Credit` | Objets `Serializable` envoyés au client |
| `BanqueException.java` | Messages d'erreur clairs : solde insuffisant, crédit refusé… |
| `MotDePasse.java` | Hachage du mot de passe (sel + SHA-256) : jamais stocké en clair |
| `ConnexionFrame`, `BanqueFrame`, `Page*.java` | Les écrans de l'application Swing |
| `Style.java`, `Dessins.java`, `DialogueMontant.java` | Les couleurs, la courbe, l'anneau, la tirelire et la fenêtre « montant » |
| `Passerelle.java` + `web/index.html` | Le site web |
| `sql/banque.sql` | Création de la base et des comptes de test |

```
Application Swing ──RMI──┐
                         ├──▶ Serveur (BanqueImpl) ──JDBC──▶ MySQL
web/index.html ─HTTP─▶ Passerelle ──RMI──┘
```

## Lancer le projet dans VS Code

1. Installer l'extension **Extension Pack for Java** (VS Code la propose à l'ouverture du dossier).
2. Exécuter `sql/banque.sql` dans MySQL, avec MySQL Workbench, phpMyAdmin ou `mysql -u root -p < sql/banque.sql`.
3. Mettre votre mot de passe MySQL dans `src/banque/BanqueDAO.java`, à la ligne `PASSWORD`.
4. Copier le pilote `mysql-connector-j-x.x.x.jar` dans `lib/` (voir `lib/A_LIRE.txt`).
5. Ouvrir `Serveur.java` et cliquer sur **Run** au-dessus de `main`, puis faire de même avec `Client.java`.
   Pour le site, lancer `Passerelle.java` au lieu de `Client.java`, puis double-cliquer sur `web/index.html`.

Pour tout lancer d'un seul clic : renommer le dossier `config-vscode` en `.vscode`, ouvrir l'onglet
**Exécuter et déboguer** (Ctrl+Maj+D), puis :
   - pour l'application : choisir **Application : Serveur + Client** et cliquer sur ▶ ;
   - pour le site : choisir **Site web : Serveur + Passerelle**, cliquer sur ▶, puis double-cliquer sur `web/index.html`.

Comptes de test : **SID100001** (Yacine, 30 ans) et **SID100002** (Sara, 36 ans), mot de passe **banque123**.

## Le mot de passe

- Le client le choisit à l'ouverture du compte (6 caractères minimum) et le tape deux fois.
- MySQL ne stocke que `sel:empreinte`, avec empreinte = SHA-256(sel + mot de passe). Le mot de passe n'est jamais enregistré en clair.
- Après 3 erreurs, le compte est bloqué 5 minutes.
- Le message d'erreur est le même si le numéro ou le mot de passe est faux : on ne dit pas lequel des deux.
