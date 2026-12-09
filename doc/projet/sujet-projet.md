# Projet de groupe — API de troc : sujet et notation

## Sujet

Le projet noté est **l'API de troc que vous construisez au fil des TP**, dans le dépôt de votre groupe. Il n'y a pas de nouvel énoncé fonctionnel : les TP 1 à 9 en sont le cahier des charges. La séance 5 (autonomie) sert à le terminer et à l'enrichir.

### Un thème pour votre troc

Chaque groupe choisit un **thème** : qui échange quoi, et pourquoi. Il donne un contexte à votre démonstration et à vos choix.

> **Exemple : fruits et légumes entre voisins.** Plusieurs habitants d'un quartier cultivent eux-mêmes des fruits et légumes. Chacun a des excédents (trop de courgettes en août) et des manques (pas de pommes). L'application leur sert à trouver avec qui échanger leurs excédents contre des produits qu'ils n'ont pas, ou peu.

Choisissez le vôtre : livres, jeux de société, plantes, matériel de bricolage, vêtements d'enfants…

L'adaptation du **code** au thème est **libre et valorisée** (voir [Ce qui est valorisé](#ce-qui-est-valorisé)). Pour les fruits et légumes, par exemple :

- une unité par produit (kilo, pièce, botte) : peut-on échanger 2 kg de tomates contre 3 salades ?
- une catégorie ou une saison, et un filtre pour la rechercher (`GET /items?category=...`) ;
- « qui a des courgettes ? » : une recherche par nom de produit sur tous les utilisateurs, et l'index qui la sert ;
- une date de récolte, au-delà de laquelle un produit ne peut plus être proposé.

Rien de tout cela n'est obligatoire : un groupe qui garde le modèle des TP et utilise son thème pour la démonstration remplit le sujet.

### Contraintes techniques

L'application doit :

- utiliser **Java 25**, **Spring Boot 4.1.x** et **Maven** (avec le wrapper `./mvnw`) ;
- persister ses données avec **Spring Data JDBC** dans une base **H2 en fichier**, comme au TP 6 (une base PostgreSQL ou MariaDB est valorisée, pas exigée) ;
- exposer une **API REST JSON**, protégée par jeton comme au TP 5 ;
- avoir des **tests automatisés** qui s'exécutent avec `./mvnw verify` sans **aucun autre prérequis** que Java 25 : pas de base à installer, pas de variable d'environnement, pas de fichier en dehors du projet.

### Le socle obligatoire

Toute la **mise en place** des TP 1 à 9 est attendue : chaque liste de vérification est entièrement cochée. En résumé :

| TP | Ce qui doit fonctionner |
|---|---|
| 1 | Les beans et l'injection par constructeur, sans `new` d'un service ou d'un repository dans le code |
| 2 | Les routes `/users` et `/items` (CRUD), les bons verbes et codes de statut, des objets de requête (DTO) |
| 3 | Les règles réglables (`max-pending`, `max-per-user`…) lues dans la configuration, pas écrites en dur |
| 4 | La proposition d'un troc (`POST /trades`) et ses règles métier, avec les codes justifiés |
| 5 | L'inscription, la connexion (`POST /auth/token`), les mots de passe hachés, `401` sans jeton, `403` sur la ressource d'un autre |
| 6 | Les données en base H2, les contraintes SQL (clés primaires et étrangères, `UNIQUE`, `CHECK`), les données conservées après redémarrage |
| 7 | L'acceptation et le refus d'un troc, l'acceptation en une seule transaction (tout ou rien) |
| 8 | L'aspect de journalisation des trocs, sans modification de `TradeService` |
| 9 | Les tests imposés (ci-dessous), tous au vert |

### Les tests imposés

Il n'y a pas de seuil de couverture : ce sont les **scénarios** qui sont exigés, ceux du TP 9.

- Les tests d'intégration utilisent une **base de test séparée** (H2 en mémoire, profil `test`), jamais la base de l'application.
- Au moins un test **unitaire** de `UserService`.
- Trois tests **unitaires** des règles d'acceptation d'un troc, qui vérifient aussi que **rien n'est écrit** quand la règle refuse :
  - le stock a baissé depuis la proposition : `409` ;
  - celui qui accepte n'est pas le destinataire : `403` ;
  - le troc a déjà reçu une réponse : `409`.
- Trois tests d'**intégration** (MockMvc) des utilisateurs : un utilisateur inscrit apparaît dans la liste, un utilisateur inexistant répond `404`, la liste **sans jeton** répond `401`.
- Un test d'**intégration** d'un troc accepté par quelqu'un qui n'en est pas le destinataire : `403`.

Chaque test porte le **nom de la règle qu'il protège**. Les tests que vous ajoutez au-delà (vos propres règles, le rollback, un troc de bout en bout) sont valorisés.

### Ce qui est valorisé

Ces éléments ne sont jamais obligatoires. Ils comptent s'ils sont **présentés et justifiés** en soutenance : un ajout que le groupe ne sait pas expliquer ne compte pas.

- L'adaptation du modèle et des règles à votre thème.
- Les **annexes** (1 : documentation OpenAPI ; 2 : les index) et les **bonus** des TP.
- Les **sujets bonus** (`sujets-bonus.md`) : Actuator, Flyway, le cache…
- Une base PostgreSQL ou MariaDB pour l'application (les tests restent sur H2).
- Des tests au-delà des scénarios imposés.

## Gestion des sources

- Le code est stocké dans un **dépôt privé sur GitHub**, un par groupe. Gardez-le privé : les autres groupes ne doivent pas pouvoir le lire.
- Dès sa création, invitez **[À COMPLÉTER : identifiant GitHub]** comme collaborateur.
- Nommez le dépôt : **[À COMPLÉTER : nom imposé, ex. `troc-spring-<nom-de-famille>`]**, où `<nom-de-famille>` est celui d'un des membres du groupe.
- Le code évalué est celui de la branche **`main`** : c'est elle qui est consultée **avant la soutenance**, et elle qui est présentée.
- Par équité, **aucun commit ni push** n'est accepté après le **[À COMPLÉTER : date et heure limite]**.

### Ce qui est regardé dans le dépôt avant la soutenance

Le dépôt est lu **avant** la soutenance : arrivez en sachant ce qui y a été vu.

- **Le build et les tests.** Sur un clone de `main`, `./mvnw verify` se termine par `BUILD SUCCESS`, avec Java 25 seul. Un `README.md` indique comment lancer l'application (dont la variable `TROC_JWT_SECRET`).
- **L'historique de commits.** Des commits réguliers (au moins un par TP), avec un message qui dit ce qui a été fait, et des commits de **chaque membre** du groupe. Chacun commite sous sa propre identité : configurez `git config user.name` et `user.email` avec l'adresse de votre compte GitHub, sinon vos commits ne vous seront pas attribués.
- **La qualité du code.** Le découpage par domaine (`user/`, `item/`, `trade/`) et par couche (controller, service, repository, configuration) ; des erreurs qui répondent avec le bon code, jamais un `500` pour un cas prévu ; aucun code d'expérimentation restant (package `sandbox`) ; **aucun secret versionné** (la clé de signature des jetons, le dossier `data/`) ; les choix justifiés en commentaire là où les TP le demandent.

## Soutenance

Les groupes sont ceux des TP.

- **Date** : [À COMPLÉTER]
- **Ordre de passage et horaires** : [À COMPLÉTER]

Chaque groupe présente son travail pendant **15 minutes**, suivies de **5 minutes de questions**. Il y a 5 minutes de battement entre deux groupes.

La présentation, appuyée sur un support (diapositives), aborde les points suivants (durées indicatives) :

- **1 min — Votre thème** : qui échange quoi, et ce que cela a changé (ou non) dans le code.
- **2 min — La base de données** : le schéma (`schema.sql` ou un modèle physique de données), les clés primaires et étrangères, les contraintes, et pour chaque index, la requête qu'il sert.
- **2 min — L'architecture** : un diagramme UML d'architecture et/ou un diagramme de séquence (par exemple l'acceptation d'un troc, du jeton à la base).
- **4 min — Les choix techniques** :
  - `@Bean` ou scan de composants (`@Component`, `@Service`…) : lequel, où, et pourquoi ?
  - les couches de votre application (controller, service, repository, configuration) : pourquoi tel morceau de code se trouve-t-il dans telle classe ?
  - la sécurité : où l'utilisateur connecté est-il lu, et qui décide du `401` et du `403` ?
  - la transaction : pourquoi sur cette méthode, et que se passerait-il sans ?
  - l'aspect : ce qu'il apporte par rapport à des logs écrits dans le service ;
  - au moins **deux choix sans réponse unique** que vous avez faits (un code d'erreur, refuser ou supprimer en cascade…) et leur raison.
- **2 min — Les tests** : lancez-les, puis cassez une règle et montrez le test qui passe au rouge.
- **3 min — La démonstration** : un scénario de troc complet dans Bruno, autour de votre thème (inscription, connexion, proposition, acceptation, et au moins un refus). **Préparez vos requêtes et vos données à l'avance** : le temps de la démonstration ne sert pas à les écrire.
- **1 min — Le bilan d'équipe** : une synthèse du ressenti de chaque membre.

## Notation

Ce cours est évalué sur les compétences suivantes :

- **CG1.** Comprendre et analyser, synthétiser un problème et/ou une situation complexe.
- **CG3.** Concevoir et réaliser des systèmes et des organisations.
- **CG9.** Communiquer.

### Compétences CG1 + CG3 : l'application et le dépôt

Les six critères de référence :

1. **Fonctionnel** : le socle obligatoire est en place et fonctionne, et `./mvnw verify` passe sur `main`.
2. **Concepts Spring** : injection par constructeur, couches respectées (controller, service, repository, configuration), configuration externalisée, aspect, pas de données conservées dans les beans (tout passe par la base).
3. **Principes SQL** : clés primaires et étrangères, contraintes (`UNIQUE`, `CHECK`, `NOT NULL`), transaction là où il le faut et seulement là, index justifiés.
4. **Concepts REST et sécurité** : verbes HTTP, URL qui identifient des ressources, paramètre de chemin pour un identifiant, paramètre de requête pour un filtre, codes de statut justes, objets de requête (DTO) en entrée, jamais de haché de mot de passe dans une réponse, `401` et `403` corrects.
5. **Tests** : tous les scénarios imposés, au vert, nommés d'après la règle qu'ils protègent.
6. **Dépôt** : historique régulier et lisible, chaque membre y contribue, aucun secret ni code d'expérimentation, code lisible et choix justifiés en commentaire.

| Niveau | Description |
|---|---|
| **(+)** si le niveau atteint dépasse les exigences ciblées par l'équipe pédagogique | L'application est fonctionnelle (critère 1) et au moins **5 des 6 critères** sont atteints. Les éléments valorisés (thème dans le code, annexes, sujets bonus…), présentés et justifiés, peuvent compenser le critère manquant. |
| **(=)** si le niveau est atteint | L'application est fonctionnelle, mais ne respecte pas tous les concepts Spring, SQL, REST et sécurité, et/ou les tests imposés sont incomplets, et/ou le dépôt est perfectible (historique, contributions, lisibilité). |
| **(-)** si le niveau d'exigence de la compétence n'est pas atteint | Si au moins un des points suivants est vrai : le socle obligatoire n'est pas entièrement implémenté ; `main` ne compile pas ou ses tests échouent ; l'application ne respecte pas la majorité des concepts vus en cours. |

### Compétence CG9 : la soutenance

| Niveau | Description |
|---|---|
| **(+)** si le niveau atteint dépasse les exigences ciblées par l'équipe pédagogique | Soutenance et support très clairs. La soutenance met en avant le respect du sujet, détaille et **justifie** les choix techniques, propose des schémas. La démonstration est très visuelle, ancrée dans le thème, et compréhensible par quelqu'un qui ne connaît pas Spring. Chaque membre sait expliquer le code, y compris celui qu'il n'a pas écrit. |
| **(=)** si le niveau est atteint | La soutenance est claire, mais perfectible dans la qualité du support, l'expression orale, la démonstration ou les réponses aux questions. |
| **(-)** si le niveau d'exigence de la compétence n'est pas atteint | Si au moins un des points suivants est vrai : la soutenance n'est pas claire ou n'a pas de support ; pas de démonstration de l'application ; la démonstration n'a pas été préparée ni répétée. |
