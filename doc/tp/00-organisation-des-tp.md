# Organisation des TP

## Un TP = un concept

Les TP ne sont pas découpés par séance, mais **par concept** : l'injection de dépendances, une API REST, la configuration, la persistance, les transactions… Chaque TP part de la fin du précédent et ajoute une brique à l'API de troc.

Conséquence : **votre groupe avance à son rythme**. Un groupe qui a terminé un TP passe au suivant sans attendre la séance d'après : chaque support est auto-suffisant, et les diapos de toutes les séances sont disponibles dès le début du cours.

| TP | Concept | Fichier | Rythme indicatif |
|---|---|---|---|
| — | Créer le projet | `00-initialisation.md` | séance 1 |
| 1 | Inversion de contrôle et injection de dépendances | `01-tp1-injection-dependances.md` | séance 1 |
| 2 | Une API REST : verbes, chemins, codes de statut, objets de requête | `02-tp2-api-rest.md` | séance 2 |
| 3 | La configuration externalisée | `03-tp3-configuration.md` | séance 2 |
| 4 | Règles métier et enum : proposer un troc | `04-tp4-regles-metier-proposer-troc.md` | séance 2 |
| 5 | Sécuriser l'API : authentification et autorisation | `05-tp5-securite-authentification.md` | séance 2 |
| 6 | La persistance : H2 et Spring Data JDBC | `06-tp6-persistance.md` | séance 3 |
| 7 | Les transactions : accepter un troc, tout ou rien | `07-tp7-transactions.md` | séance 3 |
| 8 | La programmation orientée aspect (AOP) | `08-tp8-aop.md` | séance 4 |
| 9 | Les tests automatisés | `09-tp9-tests.md` | séance 4 |

Les **annexes** sont des bonus rattachés à un TP, à faire dès que ce TP est terminé :

| Annexe | Concept | Fichier | Après |
|---|---|---|---|
| 1 | Documenter l'API : OpenAPI et Swagger UI | `annexe-1-documentation-openapi.md` | TP 1 |
| 2 | Les index : retrouver une ligne sans lire toute la table | `annexe-2-index.md` | TP 7 |

Le **rythme indicatif** est celui que suit le cours magistral : c'est le minimum à atteindre pour suivre le checkpoint collectif de fin de séance. Il n'est pas une limite.

> **Jalon de fin de séance 2 : TP 2 à 5.** Le TP 5 (sécurité) est un prérequis de la séance 3 : s'il n'est pas terminé en séance, terminez-le avant la séance suivante.

## Deux parties par TP

### Partie 1 — Expérimentation (facultative)

Elle sert à **comprendre le problème** que le concept résout, en le provoquant. On y écrit du code volontairement naïf, on casse des choses, on compte, on observe. Le code y est souvent donné en entier : ce qui compte, c'est ce qu'on constate.

Chaque expérimentation commence par quelques questions. **Si votre groupe sait déjà y répondre, passez directement à la mise en place** : c'est le cas typique d'un étudiant qui a déjà utilisé Spring en entreprise ou en projet personnel.

Règles de l'expérimentation :

- le code d'expérimentation va dans le package **`fr.cours.troc.sandbox`** (un sous-package par TP), jamais dans les packages du projet ;
- il est **supprimé** à la fin de l'expérimentation (supprimez le package `sandbox`) ; s'il reste, il ne doit pas gêner la suite ;
- quand une expérimentation demande de modifier temporairement le projet, elle le dit, et vous remettez le code d'origine à la fin (`git restore` sur le fichier, ou **Rollback** dans l'onglet **Commit** d'IntelliJ).

Ainsi, la mise en place ne dépend **jamais** de l'expérimentation : on peut sauter l'une sans être bloqué dans l'autre.

Le TP 6 (persistance) n'a pas d'expérimentation : on passe directement à la mise en place.

### Partie 2 — Mise en place (obligatoire)

C'est l'implémentation propre du concept dans le projet. Elle donne :

- les **objectifs** : les routes à exposer, les règles à respecter, les codes de statut attendus ;
- les **syntaxes** : annotations, signatures, extraits de configuration, avec leur explication ;
- des **indices** et des questions pour les points délicats.

Elle ne donne **pas** la solution complète : c'est à votre groupe de concevoir l'implémentation à partir des objectifs et des syntaxes. Quand plusieurs réponses se défendent (quel code d'erreur ? refuser ou supprimer en cascade ?), le support le dit : choisissez, et justifiez votre choix dans un commentaire. Ces choix justifiés font partie de l'évaluation du projet.

Chaque mise en place se termine par une **liste de vérification** : tant qu'elle n'est pas entièrement cochée, le TP n'est pas terminé.

### Et ensuite : les bonus

Chaque TP propose quelques bonus, pour aller plus loin sur le même concept. Ils sont facultatifs : un groupe peut aussi bien faire les bonus que passer au TP suivant. Deux d'entre eux présentent des bibliothèques qui ne font pas partie de Spring, très répandues dans les projets Spring : Lombok (TP 2) et MapStruct (TP 4).

Au-delà des TP, **`sujets-bonus.md`** propose pour chaque séance des sujets de l'écosystème Spring **qui ne sont pas vus en cours** (Actuator, Flyway, le cache, Resilience4j…), à explorer seuls dans le projet de groupe, en particulier en séance 5. Ils sont valorisables à l'évaluation s'ils sont présentés dans vos choix techniques et justifiés dans le journal de bord, mais jamais obligatoires.

## Travailler en groupe

- Le projet est découpé **par fonctionnalité** (`user/`, `item/`, `trade/`) : c'est ce qui permet de se répartir le travail sans se marcher dessus. Plusieurs TP proposent une organisation pour un groupe de 4.
- Une personne peut faire l'expérimentation pendant qu'une autre attaque la mise en place : mettez ensuite en commun ce que vous avez constaté.
- Tous les TP ne se suivent pas strictement : certains peuvent avancer **en parallèle**, ce qui permet de se répartir les TP eux-mêmes (voir ci-dessous). L'en-tête de chaque TP dit dès quand il peut commencer.

### Les dépendances entre TP

```mermaid
flowchart LR
    T1["TP 1 · Injection"] --> T2["TP 2 · API REST"]
    T1 --> T3["TP 3 · Configuration"]
    T2 --> T4["TP 4 · Proposer un troc"]
    T2 --> T5["TP 5 · Sécurité"]
    T4 -. "dernière étape :<br/>proposeur lu dans le jeton" .-> T5
    T5 --> T6["TP 6 · Persistance"]
    T6 --> T7["TP 7 · Transactions"]
    T7 --> T8["TP 8 · AOP"]
    T7 --> T9["TP 9 · Tests"]
```

| TP | Peut commencer dès que… | En parallèle de… |
|---|---|---|
| 2 | le TP 1 est terminé | TP 3 |
| 3 | le TP 1 est terminé ; la vérification par Bruno utilise `POST /items` (TP 2) | TP 2, puis TP 4 et 5 |
| 4 | le TP 2 est terminé (utilisateurs, objets) ; la règle `max-pending` reprend la syntaxe du TP 3 | TP 3, TP 5 |
| 5 | le TP 2 est terminé (utilisateurs) ; seule l'étape « proposer un troc » attend le TP 4 | TP 3, TP 4 |
| 6 | le TP 5 est terminé | — |
| 7 | le TP 6 est terminé | — |
| 8 | le TP 7 est terminé (le TP 6 suffit pour voir l'aspect sur `propose`) | TP 9 |
| 9 | le TP 7 est terminé ; la base de test peut se préparer dès le TP 6 | TP 8 |

### Une répartition possible pour un groupe de 4

Ce n'est qu'une suggestion : chaque groupe s'organise comme il veut, du moment que tout le monde passe par chaque concept (relisez le code des autres, expliquez-le-vous).

| Séance | Binôme A | Binôme B |
|---|---|---|
| 2 | TP 2 côté `user/`, puis TP 3, puis TP 4 | TP 2 côté `item/`, puis TP 5 (inscription, jetons, routes protégées) ; on se retrouve pour brancher le proposeur du jeton dans `POST /trades` |
| 3 | TP 6 ensemble (dépendances, configuration, table `users`), puis une table chacun | TP 7 dès que les tables sont là : `reject`, puis `accept` |
| 4 | TP 8 (l'aspect) | TP 9 (base de test, tests unitaires, puis d'intégration) |

Les TP 6 et 7 se suivent strictement : c'est la séance où le groupe travaille le plus ensemble. Chaque TP propose aussi, dans sa mise en place, une organisation interne pour quatre.
- Commitez à la fin de chaque TP (au minimum), avec un message qui dit ce qui a été fait. Le code d'expérimentation n'a pas besoin d'être commité.

## Le journal de bord : notez vos observations à chaque TP

Tenez un **journal de bord** de groupe : un fichier `JOURNAL.md` à la racine du dépôt, commité avec le reste. À la fin de chaque TP, notez-y **deux lignes** :

- **un choix et sa raison** : les TP posent des questions sans réponse unique (refuser ou supprimer en cascade ? quel code d'erreur vérifier en premier ?) ;
- **un blocage et ce qui l'a débloqué** : une erreur incompréhensible, une notion floue, et la piste qui a marché.

Exemple d'entrée :

```markdown
## TP 5
- Choix : sur DELETE /users/{id}, on vérifie « c'est le vôtre » (403) avant « le compte existe » (404) : un 404 dirait à un inconnu quels comptes existent.
- Blocage : 401 sur toutes les routes, même /users en POST. Débloqué en relisant l'ordre des règles dans SecurityFilterChain.
```

Pourquoi : à la présentation, on vous demandera **pourquoi** vous avez fait tel choix. Trois séances plus tard, on se souvient de la solution, plus de la raison ni du chemin. Notez-le donc **sur le moment**.

Certaines questions ne prennent leur sens qu'avec le recul. Exemple : **qu'a coûté l'arrivée de la sécurité dans le code existant, et qu'a-t-elle facilité ensuite ?** Au TP 5, il faut retoucher des routes et des corps de requête écrits aux TP 2 et 4 ; aux TP 7 et 9, l'identité est déjà là quand on en a besoin. Aurait-il fallu la mettre en place plus tôt, ou plus tard ? Il n'y a pas de bonne réponse unique : ce qui compte, c'est l'argument.

Ce journal sert directement l'évaluation : il est la matière première pour **détailler et justifier vos choix techniques** et pour préparer la présentation finale. Il sera rappelé en début et en fin de chaque séance.

## Tester les routes : Bruno

Les routes sont testées avec [Bruno](https://www.usebruno.com/), un client HTTP. Aucune requête n'est fournie : vous avez les supports de TP, les PDF des séances et les fiches, et **vous construisez vous-mêmes votre collection**, au fil des TP. Chaque fois qu'un TP ajoute une route, créez la requête qui la teste.

- Créez la collection au TP 1, dans le dossier de votre projet : ses requêtes sont des fichiers texte, versionnés avec le code et partagés dans le groupe par git.
- Créez un environnement **Local** avec une variable `baseUrl = http://localhost:8080`, et écrivez vos URL sous la forme `{{baseUrl}}/users`.
- Rangez-la par dossiers, par exemple **Utilisateurs**, **Objets**, **Trocs**, **Authentification** (à partir du TP 5), et **Expérimentation** pour les routes temporaires des parties 1.
- Gardez des requêtes réutilisables (créer Alice, créer Bob, créer un objet pour chacun…) : les données sont en mémoire jusqu'au TP 6, et la plupart des vérifications commencent par les recréer.

Documentation : [Bruno — Getting Started](https://docs.usebruno.com/get-started/bruno-basics/create-a-collection).
