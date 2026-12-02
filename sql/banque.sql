-- =============================================================
--  Banque SID - base de données MySQL
--  A exécuter une seule fois (MySQL Workbench, phpMyAdmin ou :
--     mysql -u root -p < sql/banque.sql )
-- =============================================================

DROP DATABASE IF EXISTS banque_sid;
CREATE DATABASE banque_sid CHARACTER SET utf8mb4;
USE banque_sid;

-- Les comptes : le numéro est donné par le serveur (unique)
CREATE TABLE compte (
    numero          VARCHAR(12)   PRIMARY KEY,
    nom             VARCHAR(50)   NOT NULL,
    prenom          VARCHAR(50)   NOT NULL,
    date_naissance  DATE          NOT NULL,
    salaire         DOUBLE        NOT NULL,
    solde           DOUBLE        NOT NULL DEFAULT 0,
    mot_de_passe    VARCHAR(100)  NOT NULL     -- "sel:empreinte SHA-256", jamais le mot de passe en clair
);

-- L'historique de toutes les opérations
CREATE TABLE operation (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    numero      VARCHAR(12)   NOT NULL,
    type        VARCHAR(20)   NOT NULL,   -- OUVERTURE, VERSEMENT, RETRAIT, VIREMENT_EMIS, VIREMENT_RECU, CREDIT, ECHEANCE
    libelle     VARCHAR(100)  NOT NULL,
    montant     DOUBLE        NOT NULL,
    solde_apres DOUBLE        NOT NULL,
    date_op     DATETIME      NOT NULL,
    FOREIGN KEY (numero) REFERENCES compte(numero)
);

-- Le crédit bancaire d'un client (un seul crédit à la fois)
CREATE TABLE credit (
    numero              VARCHAR(12)  PRIMARY KEY,
    montant             DOUBLE       NOT NULL,
    nb_echeances        INT          NOT NULL,
    mensualite          DOUBLE       NOT NULL,
    echeances_restantes INT          NOT NULL,
    reste_a_payer       DOUBLE       NOT NULL,
    date_debut          DATE         NOT NULL,
    FOREIGN KEY (numero) REFERENCES compte(numero)
);

-- Cours des devises : 1 unité = taux dinars
CREATE TABLE taux_change (
    devise  VARCHAR(3)   PRIMARY KEY,
    nom     VARCHAR(40)  NOT NULL,
    taux    DOUBLE       NOT NULL
);

INSERT INTO taux_change VALUES
    ('EUR', 'Euro',             152.00),
    ('USD', 'Dollar américain', 130.00),
    ('GBP', 'Livre sterling',   175.00),
    ('CAD', 'Dollar canadien',   94.00),
    ('TND', 'Dinar tunisien',    44.00),
    ('MAD', 'Dirham marocain',   14.10);

-- Deux comptes pour tester (mot de passe : banque123)
-- Pour fabriquer un autre mot de passe haché : java -cp bin banque.MotDePasse monMotDePasse
INSERT INTO compte VALUES
    ('SID100001', 'Benali', 'Yacine', '1996-03-14', 85000, 250000,
     '6MUqd07TIk9NITqXtSoaXQ==:NPckDcOzQlQOl0Ud2iP8FFC9N+Fq3j7u29lO99I7M/Y='),
    ('SID100002', 'Haddad', 'Sara',   '1990-07-02', 60000,  40000,
     'sgTOoxkXrzgtXeEkDmlQgQ==:zSnBWp13kS43HTLs06gY1kVAa2BExbC1KfECY22/Fr0=');

INSERT INTO operation (numero, type, libelle, montant, solde_apres, date_op) VALUES
    ('SID100001', 'OUVERTURE', 'Ouverture du compte', 250000, 250000, NOW() - INTERVAL 30 DAY),
    ('SID100002', 'OUVERTURE', 'Ouverture du compte',  40000,  40000, NOW() - INTERVAL 30 DAY);
