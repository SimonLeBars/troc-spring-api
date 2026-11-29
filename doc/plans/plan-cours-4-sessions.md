# Plan du cours Spring Framework — 4 sessions + 1 jour d'autonomie

## Contexte

- **Public** : étudiants du supérieur avec notions Java (POO, exceptions, collections), Maven, SQL de base, IntelliJ/JDK 25, git/gitlab.
- **Acquis REST** : les étudiants ont déjà développé des API REST, dans une autre technologie que Spring. Les bases (verbes HTTP, codes de statut, conception des URLs, chemin/paramètre/corps, CRUD, clients HTTP) ne sont donc plus enseignées mais **rappelées brièvement** ; le cours se concentre sur leur équivalent Spring et sur ce qui est propre à Spring.
- **Groupe** : 35 étudiants, organisés en groupes de 4 (9 groupes).
- **Format** : 4 sessions de cours/TP de 3h45 chacune + 1 session finale en autonomie (travail de groupe sur le projet, sans cours magistral).
- **Fil rouge** : une API de troc d'objets entre utilisateurs (échanges validés par les deux parties avant exécution).
- **Choix technique** : Spring Data JDBC plutôt que JPA/Hibernate.
- **Critères de notation du projet final** : application fonctionnelle, respect des concepts SQL/transaction/PK/FK/index, détail des choix techniques, vulgarisation en présentation.

## Principes pédagogiques

- Un seul bloc théorique par session (35 min, 40 en séances 1 et 3), pas d'alternance cours/TP — le reste du temps est dédié à la pratique.
- Diapo + support de cours/TP fournis en amont (lecture non obligatoire avant la session).
- Le support de TP doit être **assez détaillé pour être auto-suffisant** : les étudiants y cherchent comment réussir chaque étape, avec des liens vers de la documentation externe pédagogique en complément.
- Tous les supports (sessions 1 à 4) sont rédigés **en amont**, avant le début du cours.
- Objectif final commun (l'API de troc complète), décliné en jalons obligatoires (un rythme minimum par session) pour garder le groupe synchronisé.
- **Un TP = un concept, pas une session** (voir `doc/tp/00-organisation-des-tp.md`). Chaque TP se découpe en deux parties :
  - **Expérimentation** (facultative) : provoquer le problème que le concept résout, avec du code jetable dans le package `fr.cours.troc.sandbox`. Les étudiants qui savent déjà répondre aux questions d'entrée la sautent.
  - **Mise en place** (obligatoire) : objectifs, syntaxes et indices, sans solution complète ; l'implémentation est laissée à la réflexion du groupe. Se termine par une liste de vérification.
- Les groupes en avance **passent au TP suivant** sans attendre la session d'après (supports auto-suffisants, diapos disponibles dès le début) ; les bonus de chaque TP restent une alternative pour approfondir.
- **Journal de bord** de groupe (`JOURNAL.md`, décrit dans `doc/tp/00-organisation-des-tp.md`) : deux lignes par TP : un choix et sa raison, un blocage et ce qui l'a débloqué. Rappelé **en début et en fin de chaque séance** (diapo « Où en est-on ? » et diapo de synthèse). Exemple de question à faire émerger : qu'a coûté l'arrivée de la sécurité (TP 5) dans le code existant, et qu'a-t-elle facilité ensuite ? Sert de base aux choix techniques justifiés et à la présentation finale.
- Un seul checkpoint collectif, en fin de séance, sans checkpoint intermédiaire : les TP de la séance s'enchaînent et chaque groupe avance à son rythme. Les pièges courants sont présentés dans le bloc théorique, pour que les groupes se débloquent seuls. Le checkpoint porte sur les TP du rythme indicatif : les groupes en avance y partagent ce qu'ils ont rencontré.

## Correspondance TP / sessions (rythme indicatif)

| TP | Concept | Support | Session |
|---|---|---|---|
| — | Initialisation du projet | `../tp/00-initialisation.md` | 1 |
| 1 | Inversion de contrôle et injection de dépendances | `../tp/01-tp1-injection-dependances.md` | 1 |
| 2 | API REST : verbes, chemins, codes de statut, objets de requête | `../tp/02-tp2-api-rest.md` | 2 |
| 3 | Configuration externalisée | `../tp/03-tp3-configuration.md` | 2 |
| 4 | Règles métier et enum : proposer un troc | `../tp/04-tp4-regles-metier-proposer-troc.md` | 2 |
| 5 | Sécurité : authentification par jeton (Spring Security, JWT) | `../tp/05-tp5-securite-authentification.md` | 2 |
| 6 | Persistance : H2 et Spring Data JDBC | `../tp/06-tp6-persistance.md` | 3 |
| 7 | Transactions : accepter un troc | `../tp/07-tp7-transactions.md` | 3 |
| 8 | AOP : tracer chaque troc | `../tp/08-tp8-aop.md` | 4 |
| 9 | Tests automatisés | `../tp/09-tp9-tests.md` | 4 |
| Annexe 1 | Documentation OpenAPI / Swagger UI (bonus du TP 1) | `../tp/annexe-1-documentation-openapi.md` | 1 (bonus), ou plus tard |
| Annexe 2 | Index : démonstration en volume, index justifié (bonus du TP 7) | `../tp/annexe-2-index.md` | 3 (bonus), ou plus tard |

## Structure type d'une session (3h45 = 225 min)

| Bloc | Durée | Contenu |
|---|---|---|
| Théorie | 35 min | Rappel du journal de bord (1 min), concepts schématiques + mise en place Spring, pièges courants (diapo) |
| Pause | 15 min | |
| TP de la séance, enchaînés | ≈ 2 h 45 | Pour chaque TP : expérimentation (facultative) puis mise en place (obligatoire) ; les groupes en avance continuent sur les TP suivants ou les bonus |
| **Checkpoint de fin de séance** | 5–10 min | Bilan, blocages rencontrés, attentes pour la session suivante, **5 min pour compléter le journal de bord** |

---

## Session 1 — Fondations Spring + IoC

**Objectif obligatoire de fin de session : une API qui répond à `GET /users` et `POST /users` (données en mémoire).**

Domaine codé en anglais : `User`, `Item` (un objet et sa quantité ; type d'objet libre, les exemples utilisent des légumes), `Trade`. Package racine `fr.cours.troc`, découpé par fonctionnalité (`user/`, `item/`, `trade/`).

Exception à la structure type : la théorie dure 40 min, puis le TP 1 occupe le reste de la séance.

- **Partie 01 · Organisation du cours (8 min)** : fil rouge, rappel express de ce qu'est une API REST (déjà connu), feuille de route, méthode de travail, évaluation, journal de bord (`JOURNAL.md`, à compléter à chaque TP).
- **Partie 02 · Pourquoi Spring ? (7 min)** : état des lieux chiffré de Java/Spring en entreprise (sources citées), typage strict de Java (record, enum + switch exhaustif, `var`), pourquoi Spring est né (EJB, frise condensée), Spring vs Spring Boot.
- **Partie 03 · SOLID & inversion des dépendances (12 min)** : SOLID en survol, architecture en couches, couplage fort (`UserService` qui fait `new InMemoryUserRepository()`) et ses conséquences, inversion des dépendances, analogie de la prise. Pas une ligne de Spring.
- **Partie 04 · IoC avec Spring (13 min)** : injection par constructeur à la main et sa limite (50 classes), conteneur IoC et `ApplicationContext`, `@Service`/`@Repository`/`@RestController`, structure du projet.
- **TP 1, expérimentation (facultative, au choix de chaque groupe)** (sandbox) : `User` + `UserService` couplé en dur, lancé par un `main` en Java pur, puis 3 évolutions demandées par le client, en comptant les fichiers modifiés : (1) `Item` + `ItemService` → bug « utilisateur introuvable » (deux stockages), (2) `LoggingUserRepository` → modifier chaque service, (3) préfixe passé au constructeur → effet cascade ; puis interfaces + injection manuelle (évolution 2 refaite : 1 fichier).
- **TP 1, mise en place** : `user`/`item` avec interfaces, `@Repository`/`@Service`, injection par constructeur sans `@Autowired`, `UserController` (`GET`/`POST /users`).
- **Bilan de fin de séance (checkpoint)** : partage des chiffres des groupes qui ont fait l'expérimentation, 5 min de journal de bord.
- **Bonus** : profils Spring (`@Profile("dev")`) ; règles de `ItemService`. Les groupes en avance peuvent aussi attaquer le TP 2.
- La testabilité (5e problème du couplage fort) est volontairement gardée pour le TP 9.

Supports : `../cours/01-seance-1-fondations.html`, `../tp/00-initialisation.md`, `../tp/01-tp1-injection-dependances.md`.

### À faire avant la session
- [x] Rédiger le support de TP détaillé (étapes couplage fort → IoC → Spring Boot)
- [x] Préparer la diapo théorie IoC/DI
- [ ] Vérifier le prérequis setup (JDK 25, IntelliJ, git/gitlab) — potentiel temps de setup à prévoir avant le TP

---

## Session 2 — Externalisation + REST + Sécurité

**Objectif : approfondir le Hello World avec de vrais endpoints REST, de la config externalisée, et une API protégée par jeton.**

Toute la théorie (y compris la transition vers les trocs et la sécurité) est présentée d'un seul bloc en ouverture, puis les TP 2 à 5 s'enchaînent jusqu'au checkpoint de fin de séance. La partie REST est compressée (les étudiants connaissent déjà REST) pour faire de la place à Spring Security.

**Jalon de fin de séance : TP 2 à 5.** Le TP 5 est un prérequis de la séance 3 : à terminer entre les séances si besoin. Les groupes de 4 se répartissent les TP (TP 3 et TP 5 en parallèle du TP 4, voir le schéma des dépendances dans `doc/tp/00-organisation-des-tp.md`).

- **Théorie (35 min)** : configuration externalisée (~10 min, la vraie nouveauté) : `application.properties`/`yml`, `@Value`/`@ConfigurationProperties`, priorité des sources. Puis REST en Spring (~12 min) : une diapo de rappel REST (verbes, codes, URLs, 400 vs 409), `@PathVariable`/`@RequestParam`/`@RequestBody`, `ResponseEntity`/`@ResponseStatus`/`ResponseStatusException`, requête (DTO) ≠ entité, et les pièges REST/JSON courants (415, 400, 405, champ à `null`) pour que les groupes se débloquent seuls. Puis vers les trocs (~3 min) : objectif du TP 4 (`POST /trades`), statut en `enum`. Puis la sécurité (~10 min) : le problème (Mallory), 401 et 403, le mécanisme du jeton, pourquoi un jeton plutôt que Basic ou une session, anatomie d'un JWT, objectif du TP 5.
- **TP 2 — API REST** : endpoints CRUD (users, objets) sur données en mémoire, moins guidés qu'en séance 1 (table de correspondance « vous connaissez → en Spring », solutions repliées). Objets de requête (records `UserRequest`, `ItemRequest`) dès les `POST`/`PUT`. Expérimentation : jouer le client (codes renvoyés, ressource inconnue en `200`, `id` imposé par le client : *mass assignment*, corrigé par un objet de requête).
- **TP 3 — Configuration** : `troc.item.max-per-user` via `@ConfigurationProperties`, priorité des sources. Expérimentation : valeur en dur vs `--server.port` sur le `.jar`.
- **TP 4 — Règles métier et enum** : proposer/consulter un troc (sans persistance ni double validation). Expérimentation : un statut en `String` (faute de frappe acceptée en silence) contre une `enum` (`400`, erreur de compilation).
- **TP 5 — Sécurité** (`../tp/05-tp5-securite-authentification.md`), sur données en mémoire : inscription avec mot de passe haché (BCrypt), `POST /auth/token` qui délivre un JWT (HS256), Bearer exigé partout ailleurs, le proposeur lu dans le jeton (`proposerId` disparaît du corps de `POST /trades`), `PUT`/`DELETE /users/{id}` limités à son propre compte (`403` sinon). Expérimentation : jouer Mallory (proposer un troc au nom de Bob, modifier ou supprimer son compte), ajouter le starter seul (`401` partout), hacher un mot de passe, lire et falsifier un JWT. Bonus : rôle ADMIN, chacun ses objets, mes trocs. Lecture approfondie : l'annexe `../cours/05-annexe-spring-security.html`.
- **Bilan de fin de séance (checkpoint)** : synthèse, blocages rencontrés, 5 min de journal de bord.
- **Bonus** : gestion d'erreurs globale (`@RestControllerAdvice`) ; validation des entrées (`@Valid`) ; profils. Le temps gagné sur les rappels REST doit permettre à la plupart des groupes d'atteindre au moins le premier. Ils restent en bonus (pas dans le noyau) : les supports des séances 3 et 4 et le code de référence s'appuient sur `ResponseStatusException`, et `@Valid` demande une dépendance supplémentaire.

Supports : `../cours/02-seance-2-configuration-rest-securite.html`, `../tp/02-tp2-api-rest.md`, `../tp/03-tp3-configuration.md`, `../tp/04-tp4-regles-metier-proposer-troc.md`, `../tp/05-tp5-securite-authentification.md`.

### À faire avant la session
- [x] Rédiger le support de TP (externalisation + endpoints CRUD + troc)
- [x] Préparer la diapo théorie config/REST

---

## Session 3 — Persistance + Transactions

**Objectif : données réelles en base, avec un workflow de troc transactionnellement correct.**

- **Théorie (40 min)** : Spring Data JDBC, entités/PK-FK (~15 min) ; lien explicite entre le workflow métier (double validation d'un échange) et la transaction technique (`@Transactional`, rollback si une opération échoue) (~15 min) ; avant de se lancer (~10 min) : pièges du mapping (datasource, noms de colonnes, mot réservé `USER`), ce que la base garantit (FK, CHECK, UNIQUE), puis les index sur deux requêtes du fil rouge : `findByUsername` (l'index qu'on a déjà, créé par `UNIQUE`) et `countByProposerIdAndStatus` (l'index composite à créer et à justifier). Les TP 6 et 7 disposent donc d'environ 2 h 40. Puis les TP 6 et 7 s'enchaînent sans checkpoint intermédiaire.
Prérequis : le TP 5 terminé. Les TP 6 à 9 supposent la sécurité en place.

- **TP 6 — Persistance** : brancher une vraie base (H2), persister users/objets/trocs, dont le mot de passe haché (`password_hash`) et la recherche du compte par requête dérivée (`Optional<User> findByUsername`) ; ouvrir `/h2-console/**` et `frameOptions(sameOrigin())`. Expérimentation : redémarrage, deux instances (le jeton accepté par les deux, les comptes non), données orphelines.
- **TP 7 — Transactions** : workflow de troc complet — validation par les deux parties, puis exécution atomique du double transfert d'objets dans une transaction unique. Le `403` « seul le destinataire peut répondre » s'appuie sur l'utilisateur connecté (pas de corps). Expérimentation : un déplacement de stock en sandbox qui échoue au milieu, sans puis avec `@Transactional`, et les pièges du proxy. La preuve sur `accept` reste dans la mise en place (attendue dans le rapport).
- **Bilan de fin de séance (checkpoint)** : synthèse, blocages rencontrés, la preuve du TP 7 (que restait-il à Alice sans `@Transactional` ?), 5 min de journal de bord.
- **Bonus** : gestion de la concurrence (deux trocs simultanés sur le même objet) ; requêtes personnalisées ; index : annexe 2 (`../tp/annexe-2-index.md`), démonstration dans la console H2 puis index justifié dans `schema.sql`.

Supports : `../cours/03-seance-3-persistance-transactions.html`, `../tp/06-tp6-persistance.md`, `../tp/07-tp7-transactions.md`, `../tp/annexe-2-index.md`.

### À faire avant la session
- [x] Rédiger le support de TP (Spring Data JDBC + transaction du workflow de troc)
- [x] Préparer la diapo théorie transactions/PK-FK

---

## Session 4 — AOP + Tests (session dense, à surveiller)

**Objectif : logging transverse + couverture de tests minimale.**

- **Théorie (35 min)** : AOP (cross-cutting concerns, ex : logger/auditer chaque tentative de troc) (~13 min) ; tests Spring (`@SpringBootTest`, `MockMvc`, unitaire vs intégration) (~17 min) ; avant de se lancer (~5 min) : pourquoi un log n'apparaît pas, la base de test. Puis les TP 8 et 9 s'enchaînent sans checkpoint intermédiaire.
- **TP 8 — AOP** : aspect de logging sur le service de troc. Expérimentation : le proxy de `@Transactional` (`getClass()`, pile d'appels au debugger), journalisation écrite à la main. Bonus : l'utilisateur connecté dans les traces.
- **TP 9 — Tests** : tests unitaires du service + tests d'intégration MockMvc écrits avec `.with(jwt())` dès le départ, dont un `401` sans jeton et un `403` d'un utilisateur qui n'est pas le destinataire. Expérimentation : bug caché à retrouver avec Bruno, puis un test tout fait qui le trouve en une seconde. Bonus : test de bout en bout avec un vrai jeton.
- **Bilan de fin de séance (checkpoint)** : synthèse, blocages rencontrés, rappel de l'ordre de priorité, 5 min de journal de bord.
- **Bonus / si le temps le permet** : aspect avancé (`@Around` avec mesure de temps d'exécution) ; les groupes en avance passent aux sujets bonus (`../tp/sujets-bonus.md`).

Supports : `../cours/04-seance-4-aop-tests.html`, `../tp/08-tp8-aop.md`, `../tp/09-tp9-tests.md`.

### ⚠️ Point de vigilance
Cette session concentre deux notions denses (AOP + tests) sur seulement ~2h45 de TP net. Les groupes qui ont pris de l'avance aux sessions précédentes peuvent l'aborder plus tôt ; les autres peuvent sauter les expérimentations des TP 8 et 9. Si du retard s'est accumulé sur les sessions précédentes, c'est ici qu'il faudra couper en premier — **ordre de priorité si le temps manque** :
1. Logging AOP (le noyau, non-négociable)
2. Tests unitaires
3. Test d'intégration
4. Bonus (sautent en premier) ; les groupes en avance passent aux sujets bonus

À annoncer explicitement aux étudiants dès le départ pour gérer leurs attentes.

### À faire avant la session
- [x] Rédiger le support de TP (AOP logging + tests)
- [x] Préparer la diapo théorie AOP/tests

---

## Session 5 — Autonomie de groupe

- Travail en autonomie sur le projet final, sans cours magistral et sans nouveau TP : rattrapage des TP non terminés.
- **Sujets bonus** (`../tp/sujets-bonus.md`) dans le projet de groupe : valorisables (présentés dans les choix techniques, justifiés dans `JOURNAL.md`), non obligatoires.
- **Annexe 1 — Documentation OpenAPI** (`../tp/annexe-1-documentation-openapi.md`) : bonus du TP 1, à rattraper ici si elle n'a pas été faite. Ouvrir les routes de springdoc et ajouter le bouton Authorize (faisable dès la séance 2, la sécurité étant en place).
- Piste d'amélioration possible (pas obligatoire, les groupes peuvent aussi la traiter pendant les TP) : le modèle `Item`, signalé comme « pas idéal » dans les TP 1 et 6. Le genre d'objet n'existe que par son nom en texte libre, mêlé au stock de chaque utilisateur.
- **Fin du cours : rétrospective du journal de bord.** Chaque groupe relit son `JOURNAL.md` et en tire 2 ou 3 enseignements pour la présentation finale (qu'auriez-vous fait plus tôt, ou autrement ? ex. : qu'a coûté l'arrivée de la sécurité dans le code existant, et qu'a-t-elle facilité ensuite ?).
- Simon disponible pour support technique ponctuel (à cadrer : combien de temps de présence prévu ?).

---

## Sujets non encore tranchés / à trancher plus tard

- Contenu exact et volume des features bonus par session (à détailler session par session).
- Présence/disponibilité de Simon pendant la session 5 (autonomie).
- Sécurité : contenu minimal si elle est abordée (actuellement en bonus session 4).
