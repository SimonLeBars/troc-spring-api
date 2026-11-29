# Sujets bonus : l'environnement Spring

Spring ne s'arrête pas aux notions des TP. Ce fichier propose, pour chaque séance, des sujets **qui ne sont pas vus en cours** : des outils de l'écosystème que vous croiserez en entreprise, dans la continuité de ce que la séance vient de montrer. Votre groupe les explore **seul**, dans le projet de groupe, à partir de la documentation.

## Sujets bonus ou bonus de TP ?

| | Bonus de TP | Sujets bonus |
|---|---|---|
| Où ? | à la fin de chaque support de TP | ce fichier |
| Quoi ? | le concept du TP, poussé plus loin | un outil ou une notion **nouvelle**, absente du cours |
| Guidage | étapes, syntaxes et indices | une idée d'application et des liens, rien de plus |
| Quand ? | dès le TP terminé | quand votre groupe le décide, en particulier en séance 5 |

Deux bonus de TP sortent de l'écosystème Spring, et le disent : **Lombok** (TP 2) et **MapStruct** (TP 4). Ils sont guidés comme les autres bonus de TP.

## Comment s'y prendre

- **Un sujet, une branche** (`git switch -c bonus/actuator`) : si le sujet n'aboutit pas, le projet n'en souffre pas. Mergez quand l'application démarre et que les routes existantes répondent comme avant.
- **Un binôme par sujet** suffit, puis présentez-le aux deux autres : chacun doit pouvoir l'expliquer.
- **Commencez par les tutoriels**, puis la documentation. Chaque sujet propose d'abord des tutoriels : courts, avec un exemple complet, souvent sur [Baeldung](https://www.baeldung.com/) (en anglais, comme presque toutes les ressources Spring). La documentation officielle vient ensuite, pour les détails et les options.
- **Vérifiez la version de Spring Boot du tutoriel.** La plupart sont écrits pour Spring Boot 3 ; en cas de doute, c'est la documentation de Spring Boot 4.1 qui fait foi. Depuis la version 4, chaque fonctionnalité a son propre starter (`spring-boot-starter-flyway`, `spring-boot-starter-restclient`…), et une bibliothèque seule (`flyway-core`) ne suffit plus à déclencher la configuration automatique.
- **Notez dans `JOURNAL.md`** ce que vous avez choisi, pourquoi, et ce qui a coincé, comme pour un TP.

## Notation

Les sujets bonus sont **valorisables, jamais obligatoires** : un groupe qui n'en fait aucun n'est pas pénalisé. Pour compter, un sujet doit être présenté dans vos choix techniques et justifié dans `JOURNAL.md` : pourquoi cet outil, ce qu'il a changé dans le projet, et ce que vous auriez fait sans lui. Un sujet bien compris et bien argumenté vaut mieux que trois ajoutés sans savoir les expliquer.

Les TP passent avant : un sujet bonus ne remplace pas une liste de vérification non cochée.

---

## Séance 1 — Le démarrage d'une application Spring Boot

### DevTools : redémarrer à chaque modification

- **À quoi ça sert** : DevTools redémarre l'application dès qu'une classe est recompilée, en quelques secondes au lieu d'un arrêt et d'une relance complets. Le redémarrage est rapide parce que seules vos classes sont rechargées, pas les bibliothèques.
- **Pour le troc** : modifiez un message d'erreur de `UserService`, recompilez (**Build > Build Project** dans IntelliJ, `Ctrl+F9`), et observez le redémarrage dans la console. Tant que les données sont en mémoire (TP 1 à 5), que deviennent les utilisateurs créés juste avant ? Est-ce un problème, ou une aide ?
- **Dépendance** : `org.springframework.boot:spring-boot-devtools`, avec `<scope>runtime</scope>` et `<optional>true</optional>` (elle n'est jamais embarquée dans l'application livrée).
- **Tutoriels** : [Baeldung — Overview of Spring Boot Dev Tools](https://www.baeldung.com/spring-boot-devtools), [IntelliJ IDEA — Spring Boot](https://www.jetbrains.com/help/idea/spring-boot.html#application-update-policies) (réglages de recompilation automatique).
- **Documentation** : [Spring Boot — Developer Tools](https://docs.spring.io/spring-boot/reference/using/devtools.html).

### Actuator : l'application se décrit elle-même

- **À quoi ça sert** : Actuator ajoute des routes d'exploitation, sous `/actuator` : état de santé (`/actuator/health`), beans du conteneur, propriétés de configuration, métriques. C'est ce qu'un outil de supervision, ou un hébergeur comme Render, interroge pour savoir si l'application va bien.
- **Pour le troc** : par défaut, seul `/actuator/health` est exposé. Exposez aussi `beans` (`management.endpoints.web.exposure.include=health,beans`) et retrouvez les beans écrits au TP 1, avec leurs dépendances. Pourquoi Spring Boot n'expose-t-il pas tout par défaut ? Une fois la sécurité en place (TP 5), quelles routes d'Actuator ouvrir sans jeton, et lesquelles protéger ?
- **Dépendance** : `org.springframework.boot:spring-boot-starter-actuator`.
- **Tutoriels** : [Baeldung — Spring Boot Actuator](https://www.baeldung.com/spring-boot-actuators), [Spring Guide — Building a RESTful Web Service with Spring Boot Actuator](https://spring.io/guides/gs/actuator-service).
- **Documentation** : [Spring Boot — Actuator](https://docs.spring.io/spring-boot/reference/actuator/index.html), [les endpoints](https://docs.spring.io/spring-boot/reference/actuator/endpoints.html).

### Initializr et les starters : ce que contient vraiment le `pom.xml`

- **À quoi ça sert** : un starter est une dépendance qui en regroupe d'autres, choisies et testées ensemble par l'équipe Spring Boot ; le parent `spring-boot-starter-parent` fixe leurs versions. C'est pour cela que la plupart des dépendances de votre `pom.xml` n'ont pas de `<version>`.
- **Pour le troc** : listez tout ce que `spring-boot-starter-webmvc` apporte (`./mvnw dependency:tree`, ou l'onglet **Maven** d'IntelliJ > **Dependencies**). Où est le serveur Tomcat ? Où est Jackson ? Générez ensuite sur [start.spring.io](https://start.spring.io) un projet avec les mêmes dépendances que le vôtre, et comparez les deux `pom.xml`. Que faudrait-il changer pour remplacer Tomcat par Jetty ?
- **Dépendance** : aucune.
- **Tutoriels** : [Baeldung — Intro to Spring Boot Starters](https://www.baeldung.com/spring-boot-starters), [Spring Initializr](https://start.spring.io) (bouton **Explore** : le projet généré, avant téléchargement).
- **Documentation** : [Spring Boot — Starters](https://docs.spring.io/spring-boot/reference/using/build-systems.html#using.build-systems.starters), [Spring blog — Modularizing Spring Boot](https://spring.io/blog/2025/10/28/modularizing-spring-boot) (le découpage en modules de la version 4).

---

## Séance 2 — Une API REST sécurisée

### Bean Validation : des règles déclarées, et des règles maison

- **À quoi ça sert** : les contraintes (`@NotBlank`, `@Positive`…) se déclarent sur les champs, et Spring refuse en `400` une requête qui ne les respecte pas, avant d'entrer dans le service. Le bonus 2 du TP 2 en montre la base ; ce sujet va plus loin : contraintes écrites par vous, messages, réponse d'erreur détaillée.
- **Pour le troc** : écrivez une contrainte maison sur `ProposeTradeRequest`, qui vérifie deux champs à la fois (l'objet offert et l'objet demandé sont différents) : une annotation, et une classe qui implémente `ConstraintValidator`. Renvoyez ensuite, pour un `400`, la liste des champs refusés et leur message (exception `MethodArgumentNotValidException`). Où s'arrête ce qu'une contrainte peut vérifier ? Indice : l'objet appartient-il bien au proposeur ?
- **Dépendance** : `org.springframework.boot:spring-boot-starter-validation`.
- **Tutoriels** : [Baeldung — Validation in Spring Boot](https://www.baeldung.com/spring-boot-bean-validation), [Baeldung — Spring MVC Custom Validation](https://www.baeldung.com/spring-mvc-custom-validator) (contrainte maison).
- **Documentation** : [Spring Framework — Java Bean Validation](https://docs.spring.io/spring-framework/reference/core/validation/beanvalidation.html), [Hibernate Validator — documentation](https://hibernate.org/validator/documentation/) (chapitre *Creating custom constraints*).

### Problem Details (RFC 9457) : un format d'erreur pour toute l'API

- **À quoi ça sert** : la [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457) définit un corps d'erreur standard (`type`, `title`, `status`, `detail`, `instance`). Avec une propriété, Spring Boot l'applique à toutes les erreurs de Spring MVC ; un client n'a plus qu'un format à lire.
- **Pour le troc** : activez `spring.mvc.problemdetails.enabled=true`, puis comparez les réponses d'un `404`, d'un JSON mal formé et d'un `405` avant et après. Ajoutez une propriété métier au corps (`setProperty("tradeId", …)`). Regardez enfin la réponse d'un `401` sans jeton : pourquoi n'a-t-elle pas le même format, et qui la produit ? (Indice : la requête n'atteint jamais Spring MVC.)
- **Dépendance** : aucune.
- **Tutoriels** : [Baeldung — Returning Errors Using ProblemDetail in Spring Boot](https://www.baeldung.com/spring-boot-return-errors-problemdetail).
- **Documentation** : [Spring Framework — Error Responses](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-ann-rest-exceptions.html), [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457).

### CORS : appeler l'API depuis une page web

- **À quoi ça sert** : un navigateur refuse qu'une page servie par une origine (`http://localhost:5500`) lise les réponses d'une autre (`http://localhost:8080`), sauf si l'API l'autorise explicitement par des en-têtes CORS. Bruno et `curl` ne sont pas concernés : c'est une protection des navigateurs.
- **Pour le troc** : écrivez une page HTML minimale qui affiche `GET /items` avec `fetch`, servie sur un autre port (extension *Live Server* de VS Code, ou `python -m http.server 5500`). Lisez l'erreur dans la console du navigateur, puis autorisez cette seule origine dans la `SecurityFilterChain` (`http.cors(…)` et un bean `CorsConfigurationSource`). Pourquoi une requête avec l'en-tête `Authorization` déclenche-t-elle d'abord une requête `OPTIONS`, et pourquoi doit-elle passer sans jeton ?
- **Dépendance** : aucune.
- **Tutoriels** : [MDN — CORS](https://developer.mozilla.org/fr/docs/Web/HTTP/CORS) (en français : ce que fait le navigateur), [Baeldung — CORS with Spring](https://www.baeldung.com/spring-cors), [Baeldung — Fixing 401s with CORS Preflights and Spring Security](https://www.baeldung.com/spring-security-cors-preflight).
- **Documentation** : [Spring Security — CORS](https://docs.spring.io/spring-security/reference/servlet/integrations/cors.html).

### OAuth2 Authorization Server : déléguer la délivrance des jetons

- **À quoi ça sert** : au TP 5, l'API délivre elle-même ses jetons (`POST /auth/token`), signés avec un secret partagé (HS256). En entreprise, ce rôle revient souvent à un **serveur d'autorisation** séparé, qui signe avec une clé privée (RS256) et publie sa clé publique : chaque API vérifie les jetons sans connaître aucun secret. Spring Authorization Server permet d'en écrire un.
- **Pour le troc** : créez un second projet Spring Boot (port `9000`), le serveur d'autorisation, avec un client enregistré en `client_credentials`, et obtenez un jeton depuis Bruno (onglet **Auth** > OAuth 2.0). Côté API, remplacez la clé HS256 par `spring.security.oauth2.resourceserver.jwt.issuer-uri`. Que devient `POST /auth/token` ? Où l'utilisateur saisit-il désormais son mot de passe ? Sujet ambitieux : prévoyez du temps.
- **Dépendance** : `org.springframework.boot:spring-boot-starter-security-oauth2-authorization-server` (dans le second projet).
- **Tutoriels** : [OAuth 2.0 Simplified](https://www.oauth.com/) (les notions, sans code), [Baeldung — Spring Security OAuth Authorization Server](https://www.baeldung.com/spring-security-oauth-auth-server).
- **Documentation** : [Spring Authorization Server — Getting Started](https://docs.spring.io/spring-authorization-server/reference/getting-started.html), [Spring Boot — Spring Security](https://docs.spring.io/spring-boot/reference/web/spring-security.html) (sections *OAuth2*).

### RestClient : appeler une autre API

- **À quoi ça sert** : `RestClient` est le client HTTP de Spring : il envoie une requête, convertit le JSON reçu en objet Java, et traduit les erreurs en exceptions. C'est la même conversion que dans vos contrôleurs, dans l'autre sens.
- **Pour le troc** : ajoutez un code postal à l'inscription, et vérifiez-le auprès de l'[API Découpage administratif](https://geo.api.gouv.fr/decoupage-administratif/communes) de l'État (`https://geo.api.gouv.fr/communes?codePostal=29200`, gratuite et sans clé). Elle renvoie une liste de communes : vide, le code est inconnu (`400`) ; sinon, enregistrez le nom de la commune. Et quand un code postal couvre plusieurs communes ? Que doit répondre **votre** API quand celle de l'État est lente ou en panne ? Réglez un délai maximal (*timeout*). Ce sujet se prolonge avec Resilience4j (séance 4).
- **Dépendance** : `org.springframework.boot:spring-boot-starter-restclient` (elle fournit un bean `RestClient.Builder` déjà configuré).
- **Tutoriels** : [Baeldung — A Guide to RestClient in Spring Boot](https://www.baeldung.com/spring-boot-restclient).
- **Documentation** : [Spring Framework — REST Clients](https://docs.spring.io/spring-framework/reference/integration/rest-clients.html), [Spring Boot — Calling REST Services](https://docs.spring.io/spring-boot/reference/io/rest-client.html).

---

## Séance 3 — La base de données

### Flyway ou Liquibase : faire évoluer le schéma sans perdre les données

- **À quoi ça sert** : `schema.sql` décrit le schéma tel qu'il doit être, mais ne sait pas le **faire évoluer** : au TP 6, une colonne ajoutée oblige à supprimer `data/`. Un outil de migration applique des scripts numérotés (`V1__creation.sql`, `V2__date_des_trocs.sql`), chacun une seule fois, et note dans une table ceux qui sont déjà passés. C'est ainsi qu'on modifie une base de production sans la vider.
- **Pour le troc** : remplacez `schema.sql` par une première migration, puis ajoutez la date des trocs (bonus 4 du TP 6) par une seconde, sur une base qui contient déjà des trocs. Que se passe-t-il si vous modifiez une migration déjà appliquée ? Pourquoi est-ce interdit ? Choisissez Flyway (scripts SQL) ou Liquibase (fichiers de modifications en YAML ou XML), et justifiez.
- **Dépendance** : `org.springframework.boot:spring-boot-starter-flyway` ou `org.springframework.boot:spring-boot-starter-liquibase` ; retirez `spring.sql.init.mode=always`.
- **Tutoriels** : [Baeldung — Database Migrations with Flyway](https://www.baeldung.com/database-migrations-with-flyway), [Baeldung — Use Liquibase to Safely Evolve Your Database Schema](https://www.baeldung.com/liquibase-refactor-schema-of-java-app).
- **Documentation** : [Spring Boot — Database Initialization](https://docs.spring.io/spring-boot/how-to/data-initialization.html) (section *Use a Higher-level Database Migration Tool*), [Flyway](https://documentation.red-gate.com/flyway), [Liquibase](https://docs.liquibase.com/).

### Spring Data JPA : l'autre façon de persister

- **À quoi ça sert** : JPA (avec Hibernate) est l'outil de persistance le plus répandu en Java. Contrairement à Spring Data JDBC, il suit les entités chargées : une entité modifiée dans une transaction est enregistrée sans appel à `save`, les associations se chargent à la demande (*lazy loading*), et le schéma peut être généré à partir des classes. C'est plus de magie, et plus de pièges.
- **Pour le troc** : sur une branche, passez un domaine (`item`) en JPA : `@Entity`, `@Id @GeneratedValue`, une interface qui étend `JpaRepository`. Les requêtes dérivées (`findByOwnerId`) changent-elles ? Dans `accept` (TP 7), retirez les `save` : que se passe-t-il ? Remplacez ensuite `ownerId` par une association `@ManyToOne User owner`, listez les objets, et comptez les requêtes SQL dans les traces (le problème « N+1 »). Lequel des deux outils garderiez-vous pour ce projet ?
- **Dépendance** : `org.springframework.boot:spring-boot-starter-data-jpa`.
- **Tutoriels** : [Spring Guide — Accessing Data with JPA](https://spring.io/guides/gs/accessing-data-jpa), [Baeldung — Introduction to Spring Data JPA](https://www.baeldung.com/the-persistence-layer-with-spring-data-jpa), [Baeldung — N+1 Problem in Hibernate and Spring Data JPA](https://www.baeldung.com/spring-hibernate-n1-problem).
- **Documentation** : [Spring Data JPA](https://docs.spring.io/spring-data/jpa/reference/), [Spring Data JDBC — Why Spring Data JDBC?](https://docs.spring.io/spring-data/relational/reference/jdbc/why.html) (ce que JDBC refuse de faire, et pourquoi).

### Le cache : `@Cacheable`

- **À quoi ça sert** : une méthode annotée `@Cacheable` ne s'exécute qu'une fois par valeur de paramètre ; les appels suivants renvoient le résultat gardé en mémoire. Comme `@Transactional`, c'est un proxy qui intercepte l'appel. La difficulté n'est pas de mettre en cache, mais de savoir **quand oublier** : une donnée en cache peut être périmée.
- **Pour le troc** : mettez en cache `UserService.findById`, et vérifiez dans les traces SQL (TP 6) que le deuxième `GET /users/1` n'interroge plus la base. Modifiez ensuite Alice par `PUT /users/1` : que renvoie `GET /users/1` ? Corrigez avec `@CacheEvict` (ou `@CachePut`). Pourquoi un appel à `findById` depuis une autre méthode de `UserService` ne passe-t-il pas par le cache ? (C'est le même piège qu'avec `@Transactional`.)
- **Dépendance** : `org.springframework.boot:spring-boot-starter-cache`, et `@EnableCaching` sur une classe de configuration.
- **Tutoriels** : [Spring Guide — Caching Data with Spring](https://spring.io/guides/gs/caching), [Baeldung — A Guide To Caching in Spring](https://www.baeldung.com/spring-cache-tutorial).
- **Documentation** : [Spring Boot — Caching](https://docs.spring.io/spring-boot/reference/io/caching.html), [Spring Framework — Cache Abstraction](https://docs.spring.io/spring-framework/reference/integration/cache.html).

### La pagination : ne pas renvoyer 500 000 trocs d'un coup

- **À quoi ça sert** : une liste sans limite grossit avec les données, jusqu'à saturer la mémoire du serveur et le réseau. Spring Data sait lire `?page=0&size=20&sort=name` dans la requête (paramètre `Pageable` du contrôleur) et le traduire en `LIMIT … OFFSET …` et `ORDER BY` dans le SQL.
- **Pour le troc** : paginez `GET /items` et `GET /trades` (`Page<Item> findByOwnerId(Long ownerId, Pageable pageable)`). Que contient la réponse, en plus des éléments ? Spring Data déconseille de renvoyer `Page` tel quel : lisez pourquoi, et utilisez `@EnableSpringDataWebSupport(pageSerializationMode = VIA_DTO)`. Avec la base de démonstration de l'annexe 2 (500 000 trocs), comparez le temps de la page 1 et de la page 20 000 : pourquoi `OFFSET` ralentit-il ?
- **Dépendance** : aucune.
- **Tutoriels** : [Baeldung — Pagination and Sorting using Spring Data JPA](https://www.baeldung.com/spring-data-jpa-pagination-sorting) (écrit pour JPA : `Pageable`, `Page` et les paramètres de requête sont les mêmes avec JDBC).
- **Documentation** : [Spring Data — Paging, Iterating Large Results, Sorting & Limiting](https://docs.spring.io/spring-data/relational/reference/repositories/query-methods-details.html#repositories.special-parameters), [Spring Data — Web support](https://docs.spring.io/spring-data/commons/reference/repositories/core-extensions.html#core.web).

### Testcontainers : tester avec une vraie PostgreSQL

- **À quoi ça sert** : H2 n'est pas la base de production. Un test qui passe sur H2 peut échouer sur PostgreSQL (types, mots réservés, fonctions SQL). Testcontainers démarre une vraie base dans un conteneur Docker le temps des tests, et Spring Boot s'y connecte tout seul (`@ServiceConnection`).
- **Pour le troc** : prérequis, le TP 9 et Docker installé. Faites tourner vos tests d'intégration sur PostgreSQL, et corrigez ce qui ne passe pas dans `schema.sql` ou dans vos requêtes. Quels tests restent sur H2, lesquels passent sur PostgreSQL, et pourquoi ? Combien de temps coûte le démarrage du conteneur ?
- **Dépendance** : `org.springframework.boot:spring-boot-testcontainers`, `org.testcontainers:testcontainers-postgresql` et `org.testcontainers:testcontainers-junit-jupiter` en `test`, `org.postgresql:postgresql` en `runtime` (versions gérées par Spring Boot).
- **Tutoriels** : [Testcontainers Guide — Testing a Spring Boot REST API](https://testcontainers.com/guides/testing-spring-boot-rest-api-using-testcontainers/), [Baeldung — DB Integration Tests with Spring Boot and Testcontainers](https://www.baeldung.com/spring-boot-testcontainers-integration-test).
- **Documentation** : [Spring Boot — Testcontainers](https://docs.spring.io/spring-boot/reference/testing/testcontainers.html), [Testcontainers — module PostgreSQL](https://java.testcontainers.org/modules/databases/postgres/).

---

## Séance 4 — Ce qui se passe autour du métier

### Micrometer : mesurer et observer

- **À quoi ça sert** : Micrometer est la bibliothèque de mesures de Spring Boot : compteurs, temps d'exécution, jauges, exposés par Actuator dans un format que lisent les outils de supervision (Prometheus, Grafana). Spring Boot mesure déjà chaque requête HTTP ; vous ajoutez les mesures métier.
- **Pour le troc** : comptez les trocs proposés, acceptés et refusés (un `Counter` obtenu du `MeterRegistry`, avec le statut en *tag*), et lisez-les sur `/actuator/metrics`. Mesurez la durée de `accept` avec un `Timer` : comparez avec l'aspect `@Around` du bonus 1 du TP 8. Qu'est-ce qu'une mesure apporte qu'une trace de log n'apporte pas ?
- **Dépendance** : `org.springframework.boot:spring-boot-starter-actuator` (voir le sujet de la séance 1), et `io.micrometer:micrometer-registry-prometheus` pour le format Prometheus.
- **Tutoriels** : [Baeldung — Quick Guide to Micrometer](https://www.baeldung.com/micrometer), [Baeldung — Spring Boot Actuator](https://www.baeldung.com/spring-boot-actuators) (partie *Metrics*).
- **Documentation** : [Spring Boot — Metrics](https://docs.spring.io/spring-boot/reference/actuator/metrics.html), [Micrometer — Concepts](https://docs.micrometer.io/micrometer/reference/concepts.html), [Spring Boot — Observability](https://docs.spring.io/spring-boot/reference/actuator/observability.html).

### `@Scheduled` et `@Async` : du travail hors des requêtes

- **À quoi ça sert** : `@Scheduled` exécute une méthode à intervalle régulier, ou selon une expression *cron*, sans qu'aucune requête ne la déclenche. `@Async` exécute une méthode dans un autre fil d'exécution : l'appelant n'attend pas la fin.
- **Pour le troc** : chaque nuit, passez au statut `EXPIRED` les trocs `PROPOSED` depuis plus de 7 jours (il faut leur date : bonus 4 du TP 6). Après `accept`, « envoyez une notification » (une trace qui attend 3 secondes) avec `@Async` : la réponse de `accept` arrive-t-elle avant ? Dans la méthode `@Async`, l'utilisateur connecté est-il encore connu ? Si elle lève une exception, la transaction de `accept` est-elle annulée ?
- **Dépendance** : aucune ; `@EnableScheduling` et `@EnableAsync` sur une classe de configuration.
- **Tutoriels** : [Spring Guide — Scheduling Tasks](https://spring.io/guides/gs/scheduling-tasks), [Baeldung — The @Scheduled Annotation in Spring](https://www.baeldung.com/spring-scheduled-tasks), [Baeldung — How To Do @Async in Spring](https://www.baeldung.com/spring-async).
- **Documentation** : [Spring Framework — Task Execution and Scheduling](https://docs.spring.io/spring-framework/reference/integration/scheduling.html), [Spring Boot — Task Execution and Scheduling](https://docs.spring.io/spring-boot/reference/features/task-execution-and-scheduling.html).

### Les événements Spring : prévenir sans dépendre

- **À quoi ça sert** : un bean publie un événement (`ApplicationEventPublisher.publishEvent`), d'autres beans l'écoutent (`@EventListener`) : celui qui publie ne sait pas qui écoute. On ajoute une réaction sans toucher au code qui publie, comme l'injection de dépendances permettait de changer d'implémentation sans toucher au service.
- **Pour le troc** : publiez un `TradeAccepted` (un `record`) à la fin de `accept`, et écoutez-le dans un autre package pour tenir des statistiques ou tracer une notification. Faites échouer `accept` après la publication (comme dans la preuve du TP 7) : l'écouteur a-t-il réagi à un troc qui n'a jamais eu lieu ? Corrigez avec `@TransactionalEventListener`. En quoi est-ce différent de l'aspect du TP 8 ?
- **Dépendance** : aucune.
- **Tutoriels** : [Baeldung — Spring Events](https://www.baeldung.com/spring-events) (dont `@TransactionalEventListener`).
- **Documentation** : [Spring Framework — Standard and Custom Events](https://docs.spring.io/spring-framework/reference/core/beans/context-introduction.html#context-functionality-events), [Spring Framework — Transaction-bound Events](https://docs.spring.io/spring-framework/reference/data-access/transaction/event.html).

### Resilience4j : survivre aux pannes des autres

- **À quoi ça sert** : un appel à un service externe peut être lent, échouer de temps en temps, ou tomber pendant une heure. Resilience4j ajoute, par annotations, de quoi y résister : réessayer (`@Retry`), couper les appels à un service en panne au lieu de l'attendre à chaque fois (`@CircuitBreaker`), et prévoir une réponse de secours (`fallbackMethod`).
- **Pour le troc** : protégez l'appel à l'API Découpage administratif (sujet RestClient de la séance 2). Simulez la panne avec une URL invalide dans `application.properties` : après combien d'échecs le circuit s'ouvre-t-il ? Que voit le client pendant ce temps ? Quelle réponse de secours a un sens pour une inscription : accepter sans commune, ou refuser en `503` ?
- **Dépendance** : `io.github.resilience4j:resilience4j-spring-boot4`, version `2.4.0` (non gérée par Spring Boot), et `spring-boot-starter-aspectj` (déjà présent depuis le TP 8). Les tutoriels utilisent `resilience4j-spring-boot3` : ce module-là est fait pour Spring Boot 3.
- **Tutoriels** : [Baeldung — Guide to Resilience4j With Spring Boot](https://www.baeldung.com/spring-boot-resilience4j) (écrit pour Spring Boot 3 : gardez la dépendance `resilience4j-spring-boot4` ci-dessus).
- **Documentation** : [Resilience4j — Getting Started with Spring Boot](https://resilience4j.readme.io/docs/getting-started-3), [Resilience4j — CircuitBreaker](https://resilience4j.readme.io/docs/circuitbreaker).

### Spring Modulith : vérifier le découpage par domaine

- **À quoi ça sert** : le projet est découpé par domaine (`user`, `item`, `trade`), mais rien n'empêche `trade` d'utiliser n'importe quelle classe d'`item`, ni `item` de dépendre de `trade`. Spring Modulith traite chaque package de premier niveau comme un **module**, vérifie dans un test qu'aucun module n'utilise l'intérieur d'un autre, et dessine les dépendances.
- **Pour le troc** : prérequis, le TP 9. Écrivez le test `ApplicationModules.of(TrocApplication.class).verify()` et corrigez ce qu'il signale (déplacer une classe dans un sous-package la rend interne au module). Générez la documentation des modules (`Documenter`). Le sujet se combine avec les événements : Spring Modulith ajoute `@ApplicationModuleListener` et un test de module (`@ApplicationModuleTest`).
- **Dépendance** : importer `org.springframework.modulith:spring-modulith-bom` (version `2.1.x`, celle de Spring Boot 4.1) dans `<dependencyManagement>`, puis `spring-modulith-starter-core`, et `spring-modulith-starter-test` en `test`.
- **Tutoriels** : [Baeldung — Introduction to Spring Modulith](https://www.baeldung.com/spring-modulith).
- **Documentation** : [Spring Modulith — Fundamentals](https://docs.spring.io/spring-modulith/reference/fundamentals.html), [Verifying Application Module Structure](https://docs.spring.io/spring-modulith/reference/verification.html).

### ArchUnit : des règles d'architecture qui échouent comme des tests

- **À quoi ça sert** : les règles d'architecture (« un contrôleur ne parle pas au repository », « le service ne connaît rien du web ») s'oublient dès que le projet grandit. ArchUnit les écrit en Java, sous forme de tests JUnit : une règle violée fait échouer `./mvnw verify`, en nommant la classe fautive.
- **Pour le troc** : prérequis, le TP 9. Écrivez trois règles : les classes `*Controller` n'utilisent pas les `*Repository` ; les services ne dépendent pas de `org.springframework.web` (le bonus 1 du TP 2 les en libère) ; pas de cycle entre `user`, `item` et `trade`. Laquelle échoue sur votre projet aujourd'hui ? Qu'apporte ArchUnit par rapport à Spring Modulith, et l'inverse ?
- **Dépendance** : `com.tngtech.archunit:archunit-junit5`, version `1.5.1` (non gérée par Spring Boot), en `test`.
- **Tutoriels** : [Baeldung — Introduction to ArchUnit](https://www.baeldung.com/java-archunit-intro), [ArchUnit — Getting Started](https://www.archunit.org/getting-started).
- **Documentation** : [ArchUnit — User Guide](https://www.archunit.org/userguide/html/000_Index.html).
