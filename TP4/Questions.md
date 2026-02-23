# TP n°4 — Protocoles SMTP et POP  
Polytech 4A — ARSIR  
Année 2025–2026  

Nom : Louison Parant - Ayoub Nadir  

---

# Exercice 1 — Contenu d’un mail

## Q1.1 — Champs expéditeur / destinataire

Les champs permettant d’identifier les acteurs d’un mail sont :

- From : expéditeur affiché
- To : destinataire principal
- Cc : copie
- Bcc : copie cachée

Il faut distinguer l’adresse d’enveloppe SMTP (MAIL FROM) du champ From dans le contenu du message.

---

## Q1.2 — Champ Return-Path

Le champ Return-Path correspond à l’adresse d’enveloppe utilisée pour recevoir les erreurs de livraison (bounce).

Il est lié à la commande SMTP :

    MAIL FROM:<adresse>

Il peut être différent du champ From affiché.

---

## Q1.3 — Champs Received

Chaque serveur SMTP traversé ajoute une ligne Received contenant :

- nom ou IP du serveur émetteur,
- nom du serveur récepteur,
- date et heure,
- informations sur le protocole utilisé.

Ces champs permettent de reconstituer le chemin emprunté par le mail.
Ils se lisent du bas vers le haut.

---

## Q1.4 — Temps d’acheminement

Le temps d’acheminement est estimé en comparant :

- la date du premier Received
- la date du dernier Received

En local (Postfix sur la même machine), ce délai est de l’ordre de quelques millisecondes.

---

## Q1.5 — Détection d’usurpation

Le champ From peut être falsifié.

Pour détecter une usurpation :

- analyser les lignes Received,
- vérifier la cohérence du domaine avec les serveurs utilisés,
- vérifier SPF, DKIM, DMARC,
- comparer Return-Path et From.

SMTP sans authentification permet facilement l’usurpation.

---

# Exercice 5 — Failles de sécurité SMTP

## Q1.1 — Interception

SMTP non chiffré permet la lecture des mails via écoute réseau.

Contre-mesures :
- SMTPS
- STARTTLS
- chiffrement de bout en bout

---

## Q1.2 — Accès aux mails

Risques :
- authentification en clair
- vol d’identifiants
- phishing

Solutions :
- TLS
- MFA
- mots de passe robustes

---

## Q1.3 — Usurpation

Possible en modifiant :
- MAIL FROM
- From

Contre-mesures :
- SMTP AUTH
- SPF
- DKIM
- DMARC

---

# Exercice 6 — Protocole POP

## Q1.1 — Types de réponses

- +OK → succès
- -ERR → erreur

---

## Q1.2 — Commandes

- STAT → nombre de messages + taille totale
- LIST → liste des messages
- LIST n → taille du message n

---

## Q1.3 — RETR / TOP

- RETR n → message complet
- TOP n k → en-têtes + k lignes
- TOP n 0 → en-têtes uniquement

---

## Q1.4 — DELE / RSET

DELE marque le message pour suppression.
Suppression effective uniquement lors de QUIT.
RSET annule les suppressions avant QUIT.

---

## Q1.5 — NOOP

Commande sans effet.
Permet de maintenir la connexion active et tester la disponibilité du serveur.

---

# Exercice 8 — Évaluation du protocole POP

## Q1 — Sécurité

POP sur port 110 n’est pas sécurisé (authentification en clair).

Version sécurisée :
- POP3S (995)
- STARTTLS

---

## Q2 — Utilisation multi-appareils

Possible mais non recommandé.

POP télécharge souvent les mails et peut les supprimer côté serveur.
IMAP est préférable pour la synchronisation multi-appareils.

---