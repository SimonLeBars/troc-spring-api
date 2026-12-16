# Projet de groupe — API de troc : sujet et notation

## Sujet

Le projet noté est **l'API de troc construite au fil des TP**, dans le dépôt de votre groupe : la **mise en place des concepts vus dans les TP 1 à 9** est attendue, prenez les listes de vérification (section "Vérifier") des TP comme référence.

Chaque groupe choisit le **thème** de son troc. Adapter le code au thème est **libre et valorisé**.

> **Exemple de thème : des fruits et légumes entre voisins**
>
> Plusieurs habitants cultivent eux-mêmes leurs fruits et légumes, et l'application leur sert à échanger leurs excédents contre des produits qu'ils n'ont pas, ou peu. Dans le code, cela peut donner une unité par produit, une catégorie, une recherche « qui a des courgettes ? »…

L'application doit :

- utiliser **Java 25**, **Spring Boot 4.1.x** et **Maven** (wrapper `./mvnw`) ;
- persister ses données avec **Spring Data JDBC** dans une base **H2 en fichier**, ou une autre solution (JPA, PostgreSQL, MariaDB…) présentée et justifiée en soutenance ;
- exposer une **API REST JSON** protégée par jeton (TP 5) ;
- passer `./mvnw verify` **avec Java 25**, et **Docker** si vos tests utilisent une base conteneurisée (Testcontainers) : ni autre installation, ni variable d'environnement, ni fichier hors du projet.

**Tests imposés** : pas de seuil de couverture, mais tous les scénarios de la mise en place du TP 9 : base de test séparée, règles d'acceptation d'un troc, `401`, `404` et `403` en MockMvc.

**Valorisé**, s'il est présenté et justifié en soutenance : le thème dans le code, les annexes et les bonus des TP, les sujets bonus (`sujets-bonus.md`), une base PostgreSQL ou MariaDB, des tests au-delà des scénarios imposés.

## Gestion des sources

- Un **dépôt privé sur GitHub** par groupe, auquel vous invitez **`SimonLeBars`** (https://github.com/SimonLeBars) comme collaborateur.
- Le code évalué est celui de la branche **`main`**, consultée **avant les soutenances**. Dans l'idéal, plus de commit après le **23/01**.
- Ce qui y est regardé : `./mvnw verify` passe ; les commits sont organisés ; la qualité du code (séparation des couches, bons codes d'erreur, pas de secret versionné).

## Soutenance

**15 minutes** de présentation avec un support, puis **5 minutes** de questions (durées indicatives) :

- **1 min** — Le thème : qui échange quoi, et ce qu'il a changé dans le code.
- **2 min** — La base de données : `schema.sql`, clés, contraintes, index.
- **2 min** — Un diagramme UML d'architecture et/ou de séquence (ex. l'acceptation d'un troc).
- **4 min** — Les choix techniques : rôle de chaque couche, sécurité, transaction, potentiels bonus mis en place.
- **2 min** — Démonstration des tests.
- **3 min** — Démonstration du fonctionnement de l'application : un troc complet dans votre thème, requêtes et données **préparées à l'avance**.
- **1 min** — Le bilan d'équipe : synthèse du ressenti de chaque membre.

## Notation

Deux blocs de compétences sont évalués. Chacun est **validé** ou **non validé** ; un bloc validé reçoit un grade de **A** (excellent) à **D** (satisfaisant), selon le nombre de critères atteints et les éléments valorisés.

| BC05 — Produire | Description |
|---|---|
| **Validé** si | `main` compile, `./mvnw verify` passe et les concepts abordés par les TP 1 à 9 sont implémentés, en suivant les principes de Spring Boot : **1.** Spring : injection par constructeur, couches, configuration externalisée, aspect, aucune donnée conservée dans les beans ; **2.** SQL : clés primaires et étrangères, contraintes, transaction là où il le faut, index justifiés ; **3.** REST et sécurité : verbes, URL de ressources, paramètres de chemin et de requête, codes de statut, DTO, `401` et `403` ; **4.** tests imposés au vert. |
| **Non validé** si | Des concepts abordés par les TP 1 à 9 ne sont pas implémentés, ou `main` ne compile pas ou ses tests échouent, ou la majorité des concepts du cours n'est pas respectée. |

| BC02 — Contribuer activement à un collectif | Description |
|---|---|
| **Validé** si | Le dépôt montre un travail d'équipe sur un code de qualité : historique de commit structuré, contributions de chaque membre, code propre sans secret ni code d'expérimentation. La soutenance est claire, avec un support et une démonstration préparée ; chaque membre sait expliquer le code, y compris celui qu'il n'a pas écrit, et justifier les choix techniques du groupe. |
| **Non validé** si | Le dépôt ne reflète pas un travail collectif (un seul contributeur, historique illisible, secret versionné), ou la soutenance est confuse, sans support ni démonstration, ou un membre est incapable d'expliquer le code du groupe. |
