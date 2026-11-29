# TP 2 — Une API REST : verbes, chemins, codes de statut, objets de requête

> Rythme indicatif : séance 2. Point de départ : la mise en place du TP 1 terminée (`GET` et `POST /users` répondent). Peut avancer en parallèle du TP 3.

## Le concept en bref

Vous avez déjà écrit des API REST : ce TP ne réexplique ni les verbes, ni les codes de statut, ni la conception des URL. Il montre **comment on l'écrit en Spring**, et il est volontairement moins guidé que le TP 1 (pas de code complet, seulement des syntaxes).

Quatre rappels qui serviront tout au long du cours :

- le client d'une API est un programme, pas un humain : c'est le **code de statut** qu'il teste pour décider quoi faire ;
- **`400` ou `409` ?** `400` si la requête est invalide en elle-même (quantité négative), `409` si elle est valide mais que **l'état actuel des données** s'y oppose (limite atteinte). Ce choix fait partie des choix techniques à justifier à l'évaluation ;
- **un `500` n'est jamais un choix** : c'est une exception non prévue, donc un bug à corriger ;
- **ce que le client envoie n'est pas ce que le serveur enregistre**. On sépare :
  - **l'objet de requête** (souvent appelé *DTO*, *Data Transfer Object*) : ce que le client a le **droit** de choisir, et rien d'autre ;
  - **l'entité** (`User`, `Item`) : ce que le serveur enregistre, construite par le **service**, après ses vérifications.

Besoin de rafraîchir la mémoire ? [MDN — Codes de statut HTTP](https://developer.mozilla.org/fr/docs/Web/HTTP/Status), [MDN — Méthodes HTTP](https://developer.mozilla.org/fr/docs/Web/HTTP/Methods), [Microsoft — Conception d'API web RESTful](https://learn.microsoft.com/fr-fr/azure/architecture/best-practices/api-design).

---

## Partie 1 — Expérimentation : jouez le client (facultative)

**Vous pouvez passer à la partie 2 si vous savez répondre à ces questions :**

- Quelle différence entre `400`, `404` et `409` ? Entre `200`, `201` et `204` ?
- Quand une information doit-elle aller dans le chemin (`/items/7`), dans un paramètre (`/items?ownerId=7`), dans le corps de la requête ?
- Pourquoi un serveur ne doit-il pas laisser le client choisir l'`id` d'une ressource qu'il crée ?
- Que risque-t-on à recevoir directement une entité dans un `@RequestBody` ? Que fait Jackson d'une clé JSON qui n'existe pas dans la classe cible ?

Dans cette partie, vous jouez le rôle du développeur d'une application mobile qui consomme votre API, et vous regardez ce qu'elle lui répond **vraiment**. Le code temporaire va dans le package `fr.cours.troc.sandbox.rest`.

### Étape 1 — Voir le code de statut

Dans Bruno, le code s'affiche en haut de la réponse. En ligne de commande, `curl` ne l'affiche qu'avec `-i` :

```bash
curl -i -X POST http://localhost:8080/users -H "Content-Type: application/json" -d '{"name": "Alice"}'
```

```
HTTP/1.1 200
Content-Type: application/json

{"id":1,"name":"Alice"}
```

(sous Windows PowerShell, tapez `curl.exe`). Notez le code d'une création réussie : `200`.

### Étape 2 — Ce que Spring fait déjà pour vous

Sans écrire de code, envoyez :

| Requête | Code reçu | Ce que ça signifie |
|---|---|---|
| `POST /users` **sans** l'en-tête `Content-Type` | | |
| `POST /users` avec un JSON mal formé (virgule en trop) | | |
| `DELETE /users` | | |
| `GET /usrs` | | |

Spring choisit déjà le bon code quand la faute vient du client : `415` (format non supporté), `400` (requête mal formée), `405` (verbe non autorisé sur ce chemin), `404` (chemin inconnu). Le premier chiffre suffit à savoir qui est en faute : `2xx` tout va bien, `4xx` c'est le client, `5xx` c'est le serveur.

### Étape 3 — Un utilisateur qui n'existe pas

Créez une route naïve, qui lit directement dans le repository :

```java
package fr.cours.troc.sandbox.rest;

@RestController
public class NaiveUserController {

    private final UserRepository users;

    public NaiveUserController(UserRepository users) {
        this.users = users;
    }

    @GetMapping("/sandbox/users/{id}")  // {id} : une variable dans le chemin
    public User findById(@PathVariable Long id) {
        return users.findById(id);      // null si l'utilisateur n'existe pas
    }
}
```

Relancez, créez Alice, puis envoyez `GET /sandbox/users/42` (une nouvelle requête dans votre dossier **Expérimentation**), puis la même requête avec l'id `1`.

- Quel code pour l'utilisateur 42 ? Quel corps ?
- Côté application mobile, comment distinguer « cet utilisateur n'existe pas » de « le serveur a un bug et a renvoyé une réponse vide » ?

### Étape 4 — Le client choisit l'`id`

Créez Alice et Bob, puis envoyez `POST /users` avec le corps `{"id": 1, "name": "Pirate"}`. Listez les utilisateurs.

Alice a disparu, remplacée par Pirate : le contrôleur reçoit l'entité `User` telle que le client l'a écrite, le repository y a vu un `id` déjà rempli et a écrasé l'utilisateur existant. Un client malveillant (ou simplement maladroit) peut écraser n'importe quelle donnée.

### Étape 5 — Un objet de requête

Créez un record qui ne contient **que** ce que le client a le droit de choisir, et une route qui construit elle-même l'utilisateur :

```java
package fr.cours.troc.sandbox.rest;

public record NewUserRequest(String name) {
}
```

```java
// dans NaiveUserController
@PostMapping("/sandbox/users")
public User create(@RequestBody NewUserRequest request) {
    User user = new User();          // id null : le repository l'attribuera
    user.setName(request.name());    // seul champ que le client choisit
    return users.save(user);
}
```

Relancez, créez Alice et Bob, puis envoyez le même corps `{"id": 1, "name": "Pirate"}` vers `POST /sandbox/users`. Listez les utilisateurs.

<details>
<summary>Ce que vous devriez observer</summary>

Pirate est créé avec un **nouvel** `id`, et Alice est intacte. La clé `id` est **ignorée** : elle n'existe pas dans `NewUserRequest`, Jackson ne sait pas où la mettre. Le client ne peut plus que demander ; c'est le serveur qui décide.

</details>

### Ce qu'il faut retenir

- Le **code de statut** est la première chose que lit le client. Une API qui renvoie `200` et un corps vide pour une ressource inconnue l'oblige à deviner.
- C'est le **serveur** qui décide des identifiants, jamais le client.
- Recevoir une entité dans un `@RequestBody`, c'est laisser le client écrire **tous** ses champs, y compris ceux qui portent des règles (identifiant, propriétaire, statut…). C'est une faille classique, appelée *mass assignment*.
- L'objet de requête documente aussi le contrat de la route : ses champs sont exactement ce que le client doit envoyer.

**Supprimez le package `fr.cours.troc.sandbox`.**

---

## Partie 2 — Mise en place : les utilisateurs et les objets, de bout en bout (obligatoire)

### Objectifs

Tous les endpoints de ce tableau répondent, avec le bon code :

| Verbe | Chemin | Rôle | Code si tout va bien | Codes d'erreur |
|---|---|---|---|---|
| `GET` | `/users` | lister les utilisateurs | `200` | |
| `GET` | `/users/{id}` | consulter un utilisateur | `200` | `404` inconnu |
| `POST` | `/users` | créer un utilisateur | `201` + en-tête `Location` | |
| `PUT` | `/users/{id}` | modifier un utilisateur | `200` | `404` inconnu |
| `DELETE` | `/users/{id}` | supprimer un utilisateur | `204` | `404` inconnu |
| `GET` | `/items` (option `?ownerId=…`) | lister les objets, tous ou ceux d'un utilisateur | `200` | |
| `GET` | `/items/{id}` | consulter un objet | `200` | `404` inconnu |
| `POST` | `/items` | déclarer un objet | `201` + `Location` | `400` quantité ≤ 0, `404` propriétaire inconnu |
| `PUT` | `/items/{id}` | modifier un objet | `200` | `400`, `404` |
| `DELETE` | `/items/{id}` | supprimer un objet | `204` | `404` inconnu |

Les `POST` et les `PUT` reçoivent un **objet de requête**, jamais l'entité :

| Classe | Package | Composants | Utilisée par |
|---|---|---|---|
| `UserRequest` | `fr.cours.troc.user` | `name` | `POST /users`, `PUT /users/{id}` |
| `ItemRequest` | `fr.cours.troc.item` | `name`, `quantity`, `ownerId` | `POST /items`, `PUT /items/{id}` |

Règles :

- l'`id` ne fait pas partie de l'objet de requête : à la création, c'est le repository qui l'attribue, même si le client en envoie un ;
- un `PUT` prend l'`id` dans le **chemin**, les données dans le **corps** ;
- c'est le **service** qui construit ou modifie l'entité, à partir de l'objet de requête ;
- le message d'erreur (« Utilisateur 42 introuvable ») apparaît dans le corps de la réponse ;
- les décisions métier (`404`, `400`) sont prises dans les **services**, pas dans les contrôleurs.

Les données restent **en mémoire** : la base arrive au TP 6.

> Organisation conseillée pour un groupe de 4 : deux personnes sur `user/`, deux sur `item/` (en commençant par le repository). Le découpage du projet par fonctionnalité s'y prête bien. Mettez-vous d'accord d'abord sur le changement de `findById` (ci-dessous), qui touche les deux.

### Syntaxes utiles

#### Vos réflexes REST, en Spring

| Vous connaissez… | En Spring |
|---|---|
| Associer un verbe et un chemin à un traitement | `@GetMapping`, `@PostMapping`, `@PutMapping`, `@DeleteMapping` sur une méthode |
| Un préfixe commun à un groupe de routes | `@RequestMapping("/users")` sur la classe du contrôleur |
| Renvoyer du JSON | renvoyer l'objet Java : Spring le convertit tout seul |
| Les données d'une requête (chemin, paramètre, corps) | `@PathVariable`, `@RequestParam`, `@RequestBody` (détaillés plus bas) |
| Choisir le code de la réponse | `ResponseEntity`, `@ResponseStatus`, `ResponseStatusException` (détaillés plus bas) |

#### Un préfixe commun aux routes d'un contrôleur

```java
@RestController
@RequestMapping("/users")   // préfixe de toutes les méthodes de la classe
public class UserController {

    @GetMapping             // GET /users
    …
    @GetMapping("/{id}")    // GET /users/{id} : chemin de la classe + chemin de la méthode
    …
}
```

#### Récupérer les informations de la requête

| L'information… | Elle va dans… | Syntaxe | Exemple |
|---|---|---|---|
| désigne **une** ressource précise | le chemin | `@PathVariable Long id` (lié à `{id}` par le nom) | `GET /items/7` |
| filtre ou affine une liste | un paramètre | `@RequestParam(required = false) Long ownerId` | `GET /items?ownerId=42` |
| contient les données à enregistrer | le corps | `@RequestBody ItemRequest request` | `POST /items` + JSON |

Par défaut, un `@RequestParam` est **obligatoire** : sans `required = false`, `GET /items` sans paramètre répondrait `400`. Absent, il vaut `null`.

#### Un objet de requête : un `record`

```java
public record UneRequete(Long unId, int uneQuantite) {
}
```

Un [record](https://dev.java/learn/records/) est idéal pour une requête : court, immuable (personne ne la modifie une fois reçue), et Jackson sait le remplir à partir du JSON. Les clés JSON qui ne correspondent à aucun composant (`"id"`) sont ignorées. On lit ses valeurs avec les accesseurs générés, **sans** `get` : `request.unId()`, `request.uneQuantite()`.

Dans un record, un composant `int` absent du JSON fait échouer la lecture (`400`) ; un `Long` absent vaut `null`.

Le service reçoit l'objet de requête et construit l'entité lui-même :

```java
public Item create(ItemRequest request) {
    // … vérifications sur request.quantity(), request.ownerId()…
    Item item = new Item();          // id null : le repository l'attribue
    item.setName(request.name());
    …
    return items.save(item);
}
```

#### « Peut-être absent » : `Optional`

`User findById(Long id)` qui renvoie `null` est un piège : rien dans la signature ne prévient l'appelant. Java fournit [`Optional<T>`](https://dev.java/learn/api/streams/optionals/), une boîte qui contient une valeur, ou rien :

```java
Optional<User> findById(Long id);                 // dans l'interface du repository

return Optional.ofNullable(users.get(id));        // vide si la map ne contient pas l'id

repository.findById(id).isEmpty()                 // true si absent
repository.findById(id).orElseThrow(() -> new UneException(…)) // la valeur, ou lève l'exception
```

Changez la signature dans l'interface : le compilateur vous montrera tous les endroits qui doivent traiter le cas « absent ».

#### Choisir le code de la réponse

| Besoin | Outil | Syntaxe |
|---|---|---|
| Interrompre le traitement avec une erreur (`404`, `400`, `409`) | une exception que Spring traduit en réponse | `throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur " + id + " introuvable");` |
| Le code est toujours le même quand tout va bien (`204`) | une annotation sur la méthode | `@ResponseStatus(HttpStatus.NO_CONTENT)` |
| Le code **et** les en-têtes dépendent du résultat (`201` + `Location`) | une réponse construite à la main | `return ResponseEntity.created(URI.create("/users/" + id)).body(saved);` |

`ResponseStatusException` vient de `org.springframework.web.server`, `HttpStatus` et `ResponseEntity` de `org.springframework.http`. Sans rien de tout ça, la réponse est `200`.

Par défaut, Spring Boot **masque** le message de l'exception dans la réponse. Pour l'afficher, ajoutez dans `src/main/resources/application.properties` :

```properties
spring.web.error.include-message=always
```

C'est un réglage de Spring Boot, fait sans toucher au code : la configuration est le sujet du TP 3.

#### Filtrer une collection : les streams

Pour `findByOwnerId` en mémoire, un [stream](https://dev.java/learn/api/streams/) :

```java
return items.values().stream()
        .filter(item -> Objects.equals(item.getOwnerId(), ownerId))
        .toList();
```

`Objects.equals` compare deux `Long` sans risque de `NullPointerException`. Ne comparez **jamais** deux `Long` avec `==` : cela compare les objets, pas les valeurs, et donne des résultats faux au-delà de 127.

Nommez les méthodes de recherche `findByOwnerId`, `countByOwnerId`… : au TP 6, Spring Data saura écrire ces requêtes tout seul à partir de leur nom.

### Indices

- Une méthode `findById` dans chaque service, qui lève le `404`, peut être réutilisée par `update` et `delete` (« l'utilisateur existe-t-il ? »).
- Pour `update`, partez de l'entité **existante** (celle que renvoie `findById`) et modifiez ses champs, plutôt que d'en construire une nouvelle : les champs que la requête ne contient pas sont ainsi conservés. Ce sera indispensable au TP 5, quand `User` aura un mot de passe.
- Les vérifications communes à `create` et `update` d'un objet peuvent aller dans une méthode privée.
- `ItemService` vérifiait déjà le propriétaire avec une `IllegalArgumentException` : quel code HTTP Spring renvoie-t-il pour cette exception ? Remplacez-la.
- Pour supprimer, ajoutez `deleteById` à l'interface du repository **et** à toutes ses implémentations.

### Vérifier

Dans Bruno, créez une requête pour chaque endpoint, dans des dossiers **Utilisateurs** et **Objets**. Rejouez-les dans l'ordre (créez d'abord les utilisateurs 1 et 2), et comparez **le code** de chaque réponse avec le tableau des objectifs, pas seulement le JSON. Provoquez aussi chaque erreur, en modifiant le corps de la création d'un objet d'Alice (`POST /items`) : `"quantity": -1` → `400`, `"ownerId": 99` → `404`.

- [ ] Chaque ligne du tableau des objectifs répond avec le bon code, y compris les cas d'erreur.
- [ ] `POST /users` renvoie un en-tête `Location: /users/{id}` (onglet **Headers** de la réponse dans Bruno).
- [ ] `{"id": 1, "name": "Pirate"}` envoyé en `POST /users` crée un **nouvel** utilisateur, sans écraser Alice.
- [ ] Aucun `@RequestBody` ne reçoit une entité : seulement `UserRequest` ou `ItemRequest`.
- [ ] `GET /users/42` répond `404`, avec le message dans le corps.
- [ ] `GET /items` (sans paramètre) et `GET /items?ownerId=1` répondent tous les deux.
- [ ] Aucun contrôleur ne contient de `if` sur les données : les règles sont dans les services.

> **Question pour le checkpoint** : on supprime un utilisateur qui possède des objets. Que deviennent ses objets ? Ici, rien : ils restent, avec un `ownerId` qui ne désigne plus personne. Au TP 6, la base de données refusera cette suppression grâce à une **clé étrangère**.

## Erreurs fréquentes

| Symptôme | Cause probable |
|---|---|
| `415 Unsupported Media Type` | En-tête `Content-Type: application/json` oublié. |
| `400 Bad Request` | JSON mal formé, ou `/items/abc` au lieu d'un nombre. La console de l'application indique la raison précise. |
| `405 Method Not Allowed` | Bon chemin, mauvais verbe : la méthode `@PutMapping` (par exemple) n'existe pas encore. |
| `404` sur une route qui devrait exister | Chemin mal recopié, ou `/users` à la fois dans `@RequestMapping` et dans `@GetMapping("/users")` (ce qui donne `/users/users`). |
| `400` sur `GET /items` sans paramètre | `required = false` oublié sur le `@RequestParam`. |
| `500` au lieu de `404` ou `400` | Une exception Java ordinaire (`IllegalArgumentException`, `NullPointerException`) sort du service : Spring ne sait pas la traduire. Utilisez `ResponseStatusException`. |
| Un champ arrive à `null` | Clé JSON différente du nom du composant du record (`"owner"` au lieu de `"ownerId"`) : la clé est ignorée sans erreur. |
| `400` avec `Cannot map null into type int` | La quantité manque dans le JSON, ou sa clé est mal nommée : un composant `int` ne peut pas valoir `null`. |
| `cannot find symbol … getName()` sur un objet de requête | Un record n'a pas de getters : `request.name()`, pas `request.getName()`. |
| Le message d'erreur n'apparaît pas dans la réponse | `spring.web.error.include-message=always` absent d'`application.properties`. |
| `does not override abstract method deleteById` | Une méthode ajoutée à l'interface n'est pas implémentée dans **toutes** ses implémentations. |

## Bonus

Le CRUD étant un terrain connu, la plupart des groupes devraient atteindre au moins le bonus 1 pendant la séance.

### Bonus 1 — Centraliser la gestion des erreurs : `@RestControllerAdvice`

`ResponseStatusException` dans un service mélange deux couches : le service, qui porte le métier, connaît les codes HTTP. Plus propre : le service lève une exception **métier** (`NotFoundException extends RuntimeException`, dans un package `fr.cours.troc.common`), et un composant de la couche web la traduit en réponse :

```java
@RestControllerAdvice // s'applique à tous les contrôleurs
public class ApiExceptionHandler {

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(NotFoundException e) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, e.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problem);
    }
}
```

`ProblemDetail` produit un corps d'erreur au format standard [RFC 9457](https://www.rfc-editor.org/rfc/rfc9457). Faites de même pour `400` et `409`. Les services ne dépendent plus de rien de « web ». Documentation : [Spring Framework — Exceptions](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html).

### Bonus 2 — Valider les entrées : `@Valid`

Plutôt que de tester chaque champ à la main, déclarez les contraintes sur l'objet de requête :

1. Ajoutez la dépendance `org.springframework.boot:spring-boot-starter-validation` dans `pom.xml`, et rechargez Maven.
2. Annotez les composants d'`ItemRequest` (package `jakarta.validation.constraints`) : `@NotBlank String name`, `@Positive int quantity`, `@NotNull Long ownerId`.
3. Demandez la validation dans le contrôleur : `create(@Valid @RequestBody ItemRequest request)`.

Un objet sans nom ou avec une quantité négative est refusé en `400` avant même d'entrer dans le service. Documentation : [Spring Guide — Validating Form Input](https://spring.io/guides/gs/validating-form-input) et [la liste des contraintes](https://jakarta.ee/specifications/bean-validation/3.1/apidocs/jakarta/validation/constraints/package-summary).

### Bonus 3 — Moins de code répétitif : Lombok (hors Spring)

> **Lombok ne fait pas partie de Spring** : c'est une bibliothèque indépendante, mais vous la croiserez dans une grande partie des projets Spring en entreprise.

`User` et `Item` sont surtout faits de getters et de setters, générés par IntelliJ et à régénérer à chaque champ ajouté. [Lombok](https://projectlombok.org/) les écrit à votre place **pendant la compilation** : vous posez une annotation, le fichier `.class` contient les méthodes, et le reste du code les appelle comme si vous les aviez écrites.

1. Ajoutez la dépendance dans `pom.xml` (sa version est gérée par Spring Boot) :

   ```xml
   <dependency>
       <groupId>org.projectlombok</groupId>
       <artifactId>lombok</artifactId>
       <optional>true</optional> <!-- utile à la compilation seulement -->
   </dependency>
   ```

2. Lombok est un **processeur d'annotations** : un programme que le compilateur lance pendant la compilation. Depuis Java 23, le compilateur ne lance plus les processeurs qu'il trouve tout seul : il faut les déclarer. Dans `<build><plugins>`, à côté de `spring-boot-maven-plugin` :

   ```xml
   <plugin>
       <groupId>org.apache.maven.plugins</groupId>
       <artifactId>maven-compiler-plugin</artifactId>
       <configuration>
           <annotationProcessorPaths>
               <path>
                   <groupId>org.projectlombok</groupId>
                   <artifactId>lombok</artifactId>
                   <version>${lombok.version}</version> <!-- la version choisie par Spring Boot -->
               </path>
           </annotationProcessorPaths>
       </configuration>
   </plugin>
   ```

   Rechargez Maven. IntelliJ intègre le support de Lombok ; s'il propose d'activer le traitement des annotations (*annotation processing*), acceptez.

3. Dans `Item`, supprimez les getters et les setters, et annotez la classe :

   ```java
   @Getter   // un getter par champ
   @Setter   // un setter par champ
   public class Item {
       private Long id;
       …
   }
   ```

4. Relancez l'application : les requêtes Bruno sur `/items` répondent exactement comme avant. Dans IntelliJ, la vue **Structure** (`Alt+7`, `Cmd+7` sous macOS) liste pourtant les getters et les setters : ils existent bien, dans le `.class`. À la compilation, des avertissements `sun.misc.Unsafe … has been called by lombok.permit.Permit` sont sans conséquence : Lombok s'appuie sur des mécanismes internes du compilateur que Java prévoit de retirer.

Lombok fournit d'autres annotations : `@NoArgsConstructor` et `@AllArgsConstructor` (constructeurs), `@ToString`, `@Builder`, `@RequiredArgsConstructor` (un constructeur pour chaque champ `final` : très utilisé pour l'injection par constructeur des services), et `@Data`, qui regroupe getters, setters, `equals`, `hashCode` et `toString`. Méfiez-vous de `@Data` sur une entité : son `equals` compare **tous** les champs, `id` compris, alors que l'`id` change à l'enregistrement.

Java a aussi sa propre réponse au code répétitif : le [`record`](https://dev.java/learn/records/), que vous utilisez déjà pour `UserRequest` et `ItemRequest`. `public record Point(int x, int y) {}` génère le constructeur, les accesseurs `x()` et `y()`, `equals`, `hashCode` et `toString`, sans aucune bibliothèque. Mais un record est **immuable** : pas de setter.

- Pourquoi `User` et `Item` ne peuvent-elles pas devenir des records sans changer d'autres classes ? Regardez qui modifie un objet après sa création (le repository qui attribue l'`id`, le `PUT`…).
- À quoi sert encore Lombok quand Java a les records ? Et que coûte-t-il : que voit un collègue qui ouvre `Item.java` sans connaître Lombok ? Que se passe-t-il à la prochaine version de Java, si Lombok n'est pas encore à jour ?

Notez votre choix (Lombok, records, ou du code écrit à la main) et sa raison dans le journal de bord. Tutoriel : [Baeldung — Introduction to Project Lombok](https://www.baeldung.com/intro-to-project-lombok) (en anglais). Documentation : [Lombok — fonctionnalités](https://projectlombok.org/features/), [Lombok — Maven](https://projectlombok.org/setup/maven), [dev.java — Records](https://dev.java/learn/records/).

## Pour aller plus loin

- [Spring Framework — Annotated Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller.html) (`@PathVariable`, `@RequestParam`, `@RequestBody`, `ResponseEntity`)
- [MDN — Codes de statut HTTP](https://developer.mozilla.org/fr/docs/Web/HTTP/Status) et [Méthodes de requête HTTP](https://developer.mozilla.org/fr/docs/Web/HTTP/Methods)
- [Microsoft — Conception d'API web RESTful](https://learn.microsoft.com/fr-fr/azure/architecture/best-practices/api-design) (nommage des ressources, codes de statut)
- [Martin Fowler — Data Transfer Object](https://martinfowler.com/eaaCatalog/dataTransferObject.html)
- [OWASP — Mass Assignment](https://cheatsheetseries.owasp.org/cheatsheets/Mass_Assignment_Cheat_Sheet.html) (en anglais : la faille de l'expérimentation, et les parades)
- [dev.java — Records](https://dev.java/learn/records/)
