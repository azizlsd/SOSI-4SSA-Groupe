# Préparation à la validation — questions probables du prof

> Méthode : lis la question, réponds **à voix haute sans regarder**, puis vérifie.
> Pour chaque réponse, sache **où cliquer dans IntelliJ** (indiqué par 📂).
> Astuce IntelliJ : `Ctrl + Shift + N` pour ouvrir un fichier par son nom.

---

## 0. La présentation de 1 minute (à savoir par cœur)

« Mon microservice s'appelle **aide-don-service**, il tourne sur le **port 8084**.
Il a deux rôles :
1. **L'aide d'urgence** : une personne en détresse déclenche un **SOS géolocalisé**, et ses **contacts d'urgence** sont prévenus.
2. **Le don** de sang et d'organes : des **donneurs** s'inscrivent, des **demandes de don** sont publiées, et le service trouve automatiquement les donneurs **compatibles** dans la région. Il gère aussi les **centres de don**.

Techniquement : Spring Boot 3, Java 17, JPA avec sa **propre base**, sécurisé par **Keycloak**. Il s'enregistre dans **Eureka**, lit sa config depuis le **Config Server**, appelle le **User Service** en synchrone avec **OpenFeign** et envoie des événements en asynchrone avec **RabbitMQ**. »

---

## 1. Architecture et couches

**Q : Explique l'architecture de ton code.**
R : C'est une architecture en couches :
- `entity` : les classes JPA = les tables (5 entités).
- `repository` : l'accès à la base avec Spring Data JPA.
- `service` : la **logique métier** (règles, validations).
- `controller` : l'**API REST**, reçoit les requêtes HTTP.
- `dto` : les objets échangés avec le client (requêtes et réponses).
- À côté : `client` (Feign), `messaging` (RabbitMQ), `security` (Keycloak), `exception` (gestion des erreurs).

**Q : Suis le chemin d'une requête, par exemple « créer une demande de don ».**
R : `POST /api/aide-don/demandes` → `DemandeDonController.creer()` → `@Valid` vérifie le JSON → `DemandeDonService.creer()` valide les règles métier → `repository.save()` en base → recherche des donneurs compatibles → publication d'un événement RabbitMQ → on renvoie un `DemandeDonResponse` avec le code **201 Created**.
📂 `controller/DemandeDonController.java` puis `service/DemandeDonService.java`

**Q : Pourquoi des DTO au lieu de renvoyer directement l'entité ?**
R : 1) On ne montre pas toute la structure de la base au client. 2) On contrôle ce qui entre (validation `@NotBlank`, `@Min`…). 3) On peut ajouter des champs calculés, comme `eligibleDonSang` ou `distanceKm`. 4) On évite les problèmes de relations JPA (boucles, chargement LAZY).
J'utilise des **records** Java : immuables et sans code répétitif.
📂 `dto/DonneurDtos.java`

**Q : Pourquoi l'injection par constructeur et pas `@Autowired` ?**
R : C'est la bonne pratique : les dépendances sont `final`, obligatoires, et c'est plus facile à tester (dans les tests, je passe des mocks au constructeur).

**Q : Tu n'utilises pas Lombok ?**
R : Non, j'ai écrit les getters, setters et un **Builder** à la main (`CentreDon.builder().nom(...).build()`). Ça évite une dépendance de plus et je comprends exactement ce que fait le code.

---

## 2. Entités et base de données

**Q : Quelles sont tes entités ?**
R : `Urgence` (le SOS), `ContactUrgence`, `Donneur`, `DemandeDon`, `CentreDon`.

**Q : Il y a des relations entre elles ?**
R : Oui : `DemandeDon` → `CentreDon` en **@ManyToOne** (plusieurs demandes peuvent viser un même centre), en `FetchType.LAZY` : le centre n'est chargé que si on en a besoin.
📂 `entity/DemandeDon.java` ligne ~58

**Q : Et l'utilisateur ? Pourquoi pas une relation vers une entité User ?**
R : Parce qu'en microservices, **chaque service a sa propre base**. L'utilisateur appartient au **User Service**. Je stocke seulement son identifiant Keycloak (`userId`, le claim `sub` du token). Si j'ai besoin de son nom, je le demande au User Service avec **Feign**.

**Q : C'est quoi `@Enumerated(EnumType.STRING)` ?**
R : L'enum est enregistré en texte (`"O_NEG"`) et pas en numéro (0, 1, 2…). Si on change l'ordre de l'enum, les données ne sont pas cassées.

**Q : `ddl-auto: update`, ça veut dire quoi ?**
R : Hibernate crée ou met à jour les tables automatiquement à partir des entités au démarrage. C'est pratique en développement ; en production on utiliserait plutôt Flyway ou Liquibase.

**Q : Quelle base utilises-tu ?**
R : Grâce aux **profils Spring** :
- profil `mysql` (par défaut en local) : MySQL de XAMPP, port 3308 ;
- profil `prod` / Docker : **PostgreSQL** ;
- profil `h2` : base en mémoire pour une démo rapide.
La base est **dédiée** à ce microservice : `sosi_aide_don`.
📂 `src/main/resources/application.yml`, `application-mysql.yml`

**Q : À quoi servent les `@Index` sur les tables ?**
R : À accélérer les recherches fréquentes : par `userId`, par `statut`, par `region`, et par groupe sanguin + région pour trouver les donneurs.

---

## 3. Repository et requêtes

**Q : Comment Spring sait-il ce que fait `findByUserId` sans que tu l'écrives ?**
R : Ce sont les **requêtes dérivées** : Spring Data lit le nom de la méthode et génère la requête SQL tout seul.

**Q : Montre-moi une requête que tu as écrite toi-même.**
R : `DonneurRepository.findDonneursSangCompatibles` en **JPQL** avec `@Query` : les donneurs disponibles, dont le groupe est **dans la liste des groupes compatibles**, dans la même région (sans tenir compte des majuscules).
📂 `repository/DonneurRepository.java`

**Q : C'est quoi les `Specification` dans `DemandeDonRepository` ?**
R : Des **filtres dynamiques**. La recherche de demandes a 3 filtres optionnels (type, statut, région). Si un filtre est `null`, il est ignoré. On évite d'écrire une méthode pour chaque combinaison.

---

## 4. Logique métier (c'est là qu'il pose le plus de questions)

**Q : Comment trouves-tu les donneurs compatibles ?**
R : Dans l'enum `GroupeSanguin`, la méthode `donneursCompatibles()` donne, pour le groupe du receveur, la liste des groupes qui peuvent lui donner. Ensuite :
1. la requête JPQL filtre par groupe compatible + région + disponible ;
2. on garde seulement ceux qui sont **éligibles** (dernier don il y a plus de 56 jours).
📂 `entity/enums/GroupeSanguin.java`, `service/DonneurService.donneursSangCompatibles()`

**Q : Exemples de compatibilité ?**
R : **O-** est le **donneur universel** : il peut donner à tout le monde. **AB+** est le **receveur universel** : il reçoit de tout le monde. Un A+ ne peut pas donner à un O-. (Ces cas sont testés dans `ReglesMetierTest`.)

**Q : C'est quoi la règle des 56 jours ?**
R : Il faut attendre **56 jours** entre deux dons de sang. `estEligible()` vérifie que la date du dernier don + 56 jours n'est pas après aujourd'hui. Si le donneur appelle `POST /donneurs/moi/don` trop tôt → erreur 400 avec la date du prochain don possible.

**Q : Quelles validations à la création d'une demande ?**
R : Une demande de **SANG** doit avoir un groupe sanguin, une demande d'**ORGANE** doit avoir un type d'organe. Sinon → `BusinessException` → HTTP 400.

**Q : Comment marche le statut d'une urgence ?**
R : C'est une petite **machine à états** dans l'enum `StatutUrgence` :
`EN_ATTENTE → EN_COURS → TRAITEE`, ou `ANNULEE` depuis EN_ATTENTE / EN_COURS. Une urgence TRAITEE ou ANNULEE ne peut plus changer (`peutPasserA()`). Un utilisateur simple peut seulement **annuler** sa propre alerte ; l'admin peut tout faire.
📂 `entity/enums/StatutUrgence.java`, `service/UrgenceService.changerStatut()`

**Q : Comment trouves-tu les centres les plus proches ?**
R : `GET /api/aide-don/centres/proches?lat=..&lon=..&rayonKm=..`. Je calcule la distance avec la **formule de Haversine** (distance à vol d'oiseau sur la Terre, rayon 6371 km), je garde les centres dans le rayon et je trie du plus proche au plus loin.
📂 `util/GeoUtils.java`, `service/CentreDonService.proches()`

**Q : Que se passe-t-il quand quelqu'un déclenche un SOS ?**
R : 1) L'urgence est enregistrée (date, heure, position GPS, statut EN_ATTENTE). 2) On récupère ses contacts d'urgence. 3) On demande son nom au **User Service** (Feign). 4) On publie un événement **RabbitMQ** avec le message, les contacts et un **lien Google Maps**. 5) Le service de notifications peut prévenir les contacts.
📂 `service/UrgenceService.declencher()`

**Q : À quoi sert `@Transactional` ? Et `readOnly = true` ?**
R : Toute la méthode s'exécute dans **une seule transaction** : si une erreur arrive, tout est annulé (rollback). `readOnly = true` sur les lectures, c'est une optimisation : Hibernate ne surveille pas les modifications.
Bonus : dans `changerStatut()`, je ne fais pas `save()` — l'entité est « managée » dans la transaction, donc Hibernate enregistre le changement automatiquement à la fin (**dirty checking**).

---

## 5. Gestion des erreurs

**Q : Que voit le client si l'id n'existe pas ?**
R : Le service lance `ResourceNotFoundException`. Le `GlobalExceptionHandler` (`@RestControllerAdvice`) l'attrape et renvoie une réponse JSON propre au format standard **ProblemDetail (RFC 7807)** avec le code **404**.
Les autres cas : règle métier → **400**, conflit (déjà inscrit) → **409**, champs invalides → **400** avec la liste des champs, pas le rôle → **403**.
📂 `exception/GlobalExceptionHandler.java`

---

## 6. Sécurité (Keycloak)

**Q : Comment ton service est-il sécurisé ?**
R : C'est un **OAuth2 Resource Server**. Chaque requête doit avoir un **token JWT** Keycloak dans l'en-tête `Authorization: Bearer ...`. Spring vérifie la signature du token auprès de Keycloak (`issuer-uri`).

**Q : Comment récupères-tu les rôles ?**
R : Keycloak met les rôles dans le token, dans `realm_access.roles` et `resource_access.<client>.roles`. Mon convertisseur `keycloakConverter()` les transforme en `ROLE_ADMIN`, `ROLE_USER`… pour Spring.
📂 `security/SecurityConfig.java`

**Q : Qui a accès à quoi ?**
R : Swagger et `/actuator/health` : public. **Consulter** les centres : public. **Gérer** les centres, voir les statistiques, la liste de tous les donneurs : **ADMIN** (`@PreAuthorize`). Tout le reste : utilisateur connecté. En plus, dans le service, un utilisateur ne peut modifier **que ses propres** demandes et urgences.

**Q : Comment sais-tu qui est connecté ?**
R : `CurrentUser.id()` lit le claim **`sub`** du token = l'identifiant Keycloak de l'utilisateur.

**Q : Pourquoi `STATELESS` et `csrf.disable()` ?**
R : Avec un JWT, il n'y a pas de session côté serveur : chaque requête porte son token. Et CSRF protège les cookies de session, donc ça ne s'applique pas à une API avec JWT.

**Q : Et en local sans Keycloak ?**
R : `sosi.security.enabled=false` ouvre tout, et j'envoie l'en-tête `X-User-Id` pour simuler un utilisateur. C'est **uniquement pour les tests locaux** ; en prod, la sécurité est activée.

**Q (piège) : Tu as eu un bug au démarrage ?**
R : Oui ! Le convertisseur Keycloak était déclaré `@Bean`. Comme c'est un `Converter`, Spring MVC essayait de l'enregistrer comme convertisseur global et n'arrivait pas à lire ses types (c'est un lambda). Je l'ai transformé en méthode `private` appelée directement dans la configuration.

---

## 7. Communication entre microservices

**Q : Ton service communique avec qui, et comment ?**
R : Deux façons :
- **Synchrone avec OpenFeign** → le **User Service**, pour récupérer le nom de l'utilisateur. Feign trouve son adresse grâce à **Eureka** (par son nom, pas son URL).
- **Asynchrone avec RabbitMQ** → j'envoie des événements dans les files `urgenceQueue` et `demandeDonQueue` (messages en JSON). Le service de notifications les consomme.
📂 `client/UserClient.java`, `messaging/AideDonEventPublisher.java`

**Q : Quelle différence entre synchrone et asynchrone ?**
R : **Synchrone** : j'appelle et **j'attends la réponse** (si l'autre est en panne, j'ai un problème). **Asynchrone** : je dépose un message et je continue, le consommateur le traite quand il peut. Les services ne dépendent pas l'un de l'autre.

**Q : Pourquoi l'asynchrone (RabbitMQ) pour le SOS ?**
R : L'alerte ne doit **jamais être bloquée**. L'urgence est d'abord enregistrée en base, puis l'événement part dans RabbitMQ. Si RabbitMQ est en panne, on écrit l'erreur dans les logs, mais l'utilisateur reçoit quand même sa réponse.

**Q : Et si le User Service est en panne ?**
R : **Circuit Breaker Resilience4j** + un **fallback** (`UserClientFallback`) : au lieu de planter, on renvoie `null` et le SOS part avec le nom « Utilisateur SOSI ». J'ai aussi un `try/catch` de sécurité dans `recupererNomUtilisateur()`.

**Q : Le User Service accepte ta requête Feign alors qu'il est sécurisé ?**
R : Oui : `FeignTokenRelayConfig` **propage le token JWT** de l'utilisateur dans l'appel Feign (intercepteur qui ajoute `Authorization: Bearer`).

**Q : C'est quoi une file (queue) durable ?**
R : `new Queue("urgenceQueue", true)` : la file survit à un redémarrage de RabbitMQ. Les messages y attendent jusqu'à ce que le service de notifications les lise, même s'il était éteint au moment de l'envoi.

**Q : Pourquoi RabbitMQ et pas RabbitMQ ?**
R : C'est l'outil choisi par toute l'équipe (le service Cycle menstruel l'utilise aussi), donc un seul broker pour tout le projet. Et pour envoyer des alertes à traiter une fois, une file de messages RabbitMQ est le plus simple.

---

## 8. Eureka, Config Server, Gateway

**Q : À quoi sert Eureka ?**
R : C'est l'**annuaire** des services. Au démarrage, mon service s'y enregistre sous le nom `aide-don-service`. Les autres (Gateway, Feign) le trouvent par ce nom, sans connaître son IP ni son port.

**Q : À quoi sert le Config Server ?**
R : À **centraliser la configuration** de tous les services. Mon service la lit au démarrage (`spring.config.import: optional:configserver:...`). `optional` = si le Config Server est absent, il démarre quand même avec sa config locale.

**Q : Et la Gateway ?**
R : Le **point d'entrée unique** : le front appelle seulement la Gateway, qui redirige `/api/aide-don/**` vers mon service (en le trouvant via Eureka).

**Q : Pourquoi les `${VARIABLE:valeur}` dans application.yml ?**
R : Pour changer la config **sans recompiler** : en Docker on passe des variables d'environnement (`DB_URL`, `EUREKA_URL`…), sinon c'est la valeur par défaut.

---

## 9. Docker

**Q : Explique ton Dockerfile.**
R : Un build **en 2 étapes (multi-stage)** :
1. Une image Maven + JDK 17 compile le projet et crée le `.jar`.
2. Une image légère **JRE 17 Alpine** ne contient que le `.jar`. → image finale plus petite et sans les outils de build.
📂 `Dockerfile`

**Q : Et docker-compose ?**
R : Il lance plusieurs conteneurs ensemble : **PostgreSQL**, **RabbitMQ** et mon service, avec les variables d'environnement et un **volume** pour garder les données de la base. Pour l'équipe : `docs/docker-compose-equipe.yml`.

---

## 10. Tests

**Q : Tu as des tests ?**
R : Oui, **16 tests** JUnit 5 :
- `ReglesMetierTest` : compatibilité sanguine, transitions de statut, distance Tunis–Sfax ≈ 230 km.
- `DonneurServiceTest` et `DemandeDonServiceTest` avec **Mockito** : je remplace le repository par un **mock** pour tester seulement la logique métier, sans base de données. J'utilise un `ArgumentCaptor` pour vérifier l'événement RabbitMQ envoyé.
Lancement : `mvn test`.

---

## 11. Modifications « en direct » qu'il peut demander

Entraîne-toi à faire **au moins les 3 premières** ce soir.

1. **Ajouter un champ** (ex. `email` dans `Donneur`)
   → `entity/Donneur.java` : ajouter le champ + getter/setter
   → `dto/DonneurDtos.java` : l'ajouter dans `DonneurRequest` (`@Email`) et `DonneurResponse`
   → `DonneurService.appliquer()` : `d.setEmail(req.email())`
   → relancer : `ddl-auto: update` ajoute la colonne tout seul.

2. **Ajouter un endpoint** (ex. compter les donneurs d'un groupe)
   → le repository a déjà `countByGroupeSanguin()`
   → méthode dans `DonneurService` → `@GetMapping("/count")` dans `DonneurController`.

3. **Ajouter une requête dérivée** (ex. donneurs d'une région)
   → `List<Donneur> findByRegionIgnoreCase(String region);` dans `DonneurRepository`.

4. **Ajouter une règle métier** (ex. pas de demande ORGANE en urgence FAIBLE)
   → dans `DemandeDonService.valider()` : un `if` qui lance `BusinessException`.

5. **Changer le délai entre deux dons** → constante `DELAI_ENTRE_DONS_JOURS` dans `DonneurService`.

---

## 12. Démo à préparer (dans l'ordre)

1. XAMPP MySQL allumé → lancer `AideDonServiceApplication` dans IntelliJ.
2. Ouvrir http://localhost:8084/swagger-ui.html
3. `GET /centres` → les données de démo.
4. `GET /centres/proches?lat=36.8&lon=10.18&rayonKm=50` → tri par distance.
5. `POST /donneurs/moi` (avec l'en-tête `X-User-Id: test1`) → inscription.
6. `POST /demandes` (SANG, groupe A_POS, même région) → montrer dans les logs « X donneurs compatibles alertés ».
7. Montrer une erreur : `POST /demandes` SANG **sans** groupe → 400 propre.
8. Montrer la table dans phpMyAdmin (base `sosi_aide_don`).
