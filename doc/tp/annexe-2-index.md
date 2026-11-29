# Annexe 2 — Les index : retrouver une ligne sans lire toute la table

> Bonus du TP 7. Point de départ : la mise en place du TP 6 terminée (les données sont en base H2, la console `/h2-console` est accessible) et la règle `max-pending` en place (`countByProposerIdAndStatus`). Aucune route n'est à écrire : on travaille sur `schema.sql` et dans la console H2.

## Le concept en bref

Pour trouver `Dupont` dans un annuaire, vous n'en lisez pas toutes les pages : il est trié par nom, vous allez droit à la bonne page. Une table, elle, n'est triée par rien. Pour répondre à `WHERE username = 'alice'`, la base n'a qu'une solution : lire **toutes** les lignes et garder celles qui correspondent. C'est un **parcours complet** (*table scan*). Avec 5 utilisateurs, c'est instantané ; avec 100 000, la connexion de chaque utilisateur relit 100 000 lignes.

Un **index** est cet annuaire : une structure à part, triée sur une ou plusieurs colonnes, qui donne l'emplacement des lignes cherchées. Dans la plupart des bases, c'est un **B-tree** (*B* pour *balanced*, équilibré) : un arbre dont chaque nœud contient des centaines de clés triées et aiguille vers le bon sous-arbre. La recherche descend de la racine jusqu'à une feuille : 3 ou 4 nœuds lus suffisent pour des millions de lignes. Parce qu'il est trié, il sert aussi aux recherches par plage (`BETWEEN`, `LIKE 'user7%'`) et aux tris (`ORDER BY`). Il a un coût : à chaque `INSERT`, `UPDATE` ou `DELETE`, la base met aussi l'index à jour, et il prend de la place. On n'indexe donc pas tout : on indexe **ce qu'on interroge souvent**, et on sait dire **quelle requête** chaque index sert.

Vous avez déjà des index sans en avoir créé : la base en crée un pour chaque **clé primaire** et chaque contrainte **`UNIQUE`**. Sans eux, elle ne pourrait pas vérifier rapidement qu'une valeur n'existe pas déjà. H2 en crée aussi un pour chaque **clé étrangère**, ce que toutes les bases ne font pas : PostgreSQL, par exemple, vous laisse le créer vous-même.

---

## Démonstration (facultative) : sentir la différence

> Vous savez déjà lire un plan d'exécution avec `EXPLAIN`, et vous avez déjà mesuré l'effet d'un index ? Passez directement à la mise en place.

Avec les quelques lignes créées dans Bruno, toutes les requêtes répondent en 0 ms : impossible de voir un écart. La démonstration remplit donc une base **jetable** avec des centaines de milliers de lignes, directement en SQL, sans code Java.

### Une base jetable

Si vous avez fait le bonus 2 du TP 6, vous avez déjà le profil `demo`. Sinon, créez `src/main/resources/application-demo.properties` avec cette seule ligne :

```properties
spring.datasource.url=jdbc:h2:mem:troc;CASE_INSENSITIVE_IDENTIFIERS=TRUE
```

Lancez l'application avec le profil `demo` (**Active profiles** dans la configuration de lancement d'IntelliJ, ou `SPRING_PROFILES_ACTIVE=demo`). La base est en mémoire : elle part vide et disparaît à l'arrêt, votre dossier `data/` n'est pas touché. Si vous avez un `data.sql` (bonus 3 du TP 6), renommez-le le temps de la démonstration : les requêtes ci-dessous supposent une base vide.

Ouvrez `/h2-console` avec l'URL `jdbc:h2:mem:troc;CASE_INSENSITIVE_IDENTIFIERS=TRUE`, utilisateur `sa`, sans mot de passe.

### Remplir la base

Exécutez dans la console (quelques secondes) :

```sql
-- 100 000 utilisateurs (mot de passe factice : ils ne servent pas à se connecter)
INSERT INTO users (name, username, password_hash)
SELECT 'Utilisateur ' || X, 'user' || X, 'x' FROM SYSTEM_RANGE(1, 100000);

-- deux objets, pour satisfaire les clés étrangères des trocs
INSERT INTO items (owner_id, name, quantity) VALUES (1, 'objet A', 10), (2, 'objet B', 10);

-- 500 000 trocs proposés par 5 utilisateurs très actifs, presque tous déjà exécutés
INSERT INTO trades (status, proposer_id, offered_item_id, offered_quantity,
                    recipient_id, requested_item_id, requested_quantity)
SELECT CASE WHEN MOD(X, 10000) = 0 THEN 'PROPOSED' ELSE 'EXECUTED' END,
       1 + MOD(X, 5), 1, 1, 2, 2, 1
FROM SYSTEM_RANGE(1, 500000);
```

`SYSTEM_RANGE(1, N)` est une table de H2 qui contient les nombres de 1 à N, dans la colonne `X` : un `INSERT … SELECT` dessus crée N lignes d'un coup.

La console affiche la durée de chaque requête sous son résultat. **Changez la valeur cherchée à chaque essai** : H2 garde en mémoire le résultat d'une requête identique, et la deuxième exécution répondrait en 0 ms sans rien lire.

### 1. Le parcours complet, et l'index qu'on a déjà

```sql
SELECT * FROM users WHERE name = 'Utilisateur 73519';
SELECT * FROM users WHERE username = 'user73519';
```

Même table, même ligne trouvée. Notez les deux durées, puis ajoutez `EXPLAIN` devant chaque requête : la base affiche son **plan d'exécution**, c'est-à-dire comment elle compte s'y prendre, sans exécuter la requête. Le commentaire `/* … */` sous `FROM` dit tout :

- pour `name` : `/* PUBLIC.USERS.tableScan */`, la base lit toute la table ;
- pour `username` : `/* PUBLIC.CONSTRAINT_INDEX_…: USERNAME = 'user73519' */`, elle utilise l'index créé par `UNIQUE`.

C'est la requête de `findByUsername`, exécutée à chaque connexion (`POST /auth/token`).

### 2. La requête de la règle `max-pending`

À chaque proposition de troc, `countByProposerIdAndStatus` compte les trocs en attente du proposeur :

```sql
SELECT COUNT(*) FROM trades WHERE proposer_id = 3 AND status = 'PROPOSED';
```

Notez la durée, puis regardez le plan avec `EXPLAIN` (si vous refaites la démonstration après la mise en place, l'index ci-dessous existe déjà : `DROP INDEX idx_trades_proposer_status;` d'abord). La base utilise bien un index, celui de la clé étrangère `proposer_id`. Mais il lui donne les **100 000** trocs du proposeur 3, qu'elle doit ensuite relire un par un pour garder les quelques `PROPOSED`.

Créez un index sur les deux colonnes du filtre :

```sql
CREATE INDEX idx_trades_proposer_status ON trades (proposer_id, status);
```

Relancez la requête avec un autre proposeur (`proposer_id = 4`), puis son `EXPLAIN` : le plan cite maintenant `IDX_TRADES_PROPOSER_STATUS`, avec les **deux** conditions, et la durée tombe à 0 ms.

### 3. Les index de la base

```sql
SELECT INDEX_NAME, COLUMN_NAME FROM INFORMATION_SCHEMA.INDEX_COLUMNS
WHERE TABLE_NAME = 'TRADES';
```

Vous retrouvez l'index de la clé primaire, un index par clé étrangère, et le vôtre. Vous n'avez écrit que le dernier.

### Ce que la démonstration montre

| Requête | Index utilisé | Durée mesurée (500 000 trocs, 100 000 utilisateurs) |
|---|---|---|
| `users` par `name` | aucun (*table scan*) | ~4 ms |
| `users` par `username` | celui du `UNIQUE` | ~0,005 ms |
| trocs en attente d'un proposeur | celui de la clé étrangère | ~20 ms |
| trocs en attente d'un proposeur | `(proposer_id, status)` | ~0,007 ms |

Les durées dépendent de la machine ; l'ordre de grandeur, lui, se retrouve partout. Ce sont des millisecondes, mais par requête : multipliez par le nombre de propositions par seconde d'une vraie application.

---

## Mise en place : un index justifié dans `schema.sql`

### Objectifs

1. `schema.sql` crée l'index de la règle `max-pending`, et il est rejoué sans erreur à chaque démarrage.
2. Un commentaire au-dessus de l'index dit **quelle requête** il sert, et pourquoi l'index existant ne suffisait pas.
3. Vous avez vérifié avec `EXPLAIN` que la requête l'utilise.

### Syntaxes et indices

```sql
CREATE INDEX IF NOT EXISTS nom_de_l_index ON table (colonne1, colonne2);
```

- `IF NOT EXISTS`, comme pour les tables : `schema.sql` est rejoué à chaque démarrage. Un index ajouté n'oblige pas à supprimer `data/`.
- Un index sur **plusieurs colonnes** (index composite) est trié sur la première, puis sur la deuxième à valeur égale de la première, comme un annuaire trié par nom puis par prénom.
- L'ordre des colonnes compte : un annuaire trié par nom puis prénom ne sert à rien pour chercher tous les « Marie ». Mettez en premier la colonne sur laquelle on cherche toujours.
- Un index sur `status` seul n'aiderait presque pas : trois valeurs possibles (quatre avec l'annulation), chacune partagée par une grande partie de la table.
- Nommez vos index : `idx_<table>_<colonnes>` est une convention courante.
- La requête envoyée par Spring Data JDBC est visible dans la console de l'application (`logging.level.org.springframework.jdbc.core.JdbcTemplate=DEBUG`, TP 6) : c'est elle qu'il faut tester avec `EXPLAIN` dans la console H2, en remplaçant les `?` par des valeurs.

#### Liste de vérification

- [ ] `schema.sql` contient un `CREATE INDEX IF NOT EXISTS` sur `trades`, avec les colonnes dans un ordre que vous savez justifier.
- [ ] Un commentaire dit quelle méthode du repository l'index sert.
- [ ] L'application redémarre sans erreur avec la base `data/` existante.
- [ ] `EXPLAIN` sur la requête de `countByProposerIdAndStatus` cite votre index.
- [ ] Vous savez expliquer pourquoi on n'ajoute pas un index sur chaque colonne.

## Bonus — Un `OR` qui ignore les index

`GET /trades?userId=` (ou `GET /trades/mine`, si vous avez fait le bonus 3 du TP 5) appelle `findByProposerIdOrRecipientId`. Les deux colonnes sont indexées (ce sont des clés étrangères). Dans la base de démonstration, ajoutez un troc pour un utilisateur peu actif, puis regardez le plan :

```sql
INSERT INTO trades (status, proposer_id, offered_item_id, offered_quantity,
                    recipient_id, requested_item_id, requested_quantity)
VALUES ('PROPOSED', 7, 1, 1, 8, 2, 1);

EXPLAIN SELECT * FROM trades WHERE proposer_id = 7 OR recipient_id = 7;
```

1. Quel index la base utilise-t-elle ? Mesurez la durée.
2. Réécrivez la requête en deux `SELECT`, un par colonne, réunis par `UNION`. Que devient le plan ? la durée ?
3. Une méthode dérivée de Spring Data JDBC ne sait pas écrire de `UNION`. Cherchez comment donner vous-même la requête SQL d'une méthode du repository (annotation `@Query`), et faites-le pour `findByProposerIdOrRecipientId`. Vérifiez avec Bruno que `GET /trades?userId=` renvoie toujours les mêmes trocs.

## Pour aller plus loin

- [H2 — Optimisations et plan d'exécution (`EXPLAIN`)](https://h2database.com/html/performance.html#explain_plan)
- [H2 — `CREATE INDEX`](https://h2database.com/html/commands.html#create_index)
- [PostgreSQL — Les index](https://www.postgresql.org/docs/current/indexes.html), en particulier [les index multicolonnes](https://www.postgresql.org/docs/current/indexes-multicolumn.html)
- [Use The Index, Luke](https://use-the-index-luke.com/fr) : un guide complet sur les index, en français, indépendant de la base
- [Spring Data JDBC — `@Query`](https://docs.spring.io/spring-data/relational/reference/jdbc/query-methods.html#jdbc.query-methods.at-query)
