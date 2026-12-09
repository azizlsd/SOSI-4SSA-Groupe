# Fiche de révision — « Compréhension du code » (3 pts)

À lire avant la validation. Pour chaque question probable, voici la réponse courte et le fichier à ouvrir.

---

## 1. « Présente ton microservice en 30 secondes »
> Je m'occupe du service **Aide & Don** de SOSI. Il a deux volets :
> 1. **Aide** : l'utilisateur enregistre ses contacts d'urgence. Quand il appuie sur SOS, on enregistre l'alerte avec sa position GPS et on publie un événement RabbitMQ qui permet de prévenir ses contacts.
> 2. **Don** : on gère les donneurs de sang et d'organes, les centres de don et les demandes de don. Quand une demande de sang est créée, le service trouve **automatiquement les donneurs compatibles** de la région et les alerte via RabbitMQ.
>
> C'est un microservice Spring Boot avec sa propre base PostgreSQL. Il s'enregistre dans Eureka, lit sa config depuis le Config Server, est protégé par Keycloak et communique avec le User Service en OpenFeign.

## 2. « Quelle est l'architecture de ton code ? » → architecture en couches
`Controller` (reçoit le HTTP) → `Service` (règles métier) → `Repository` (accès BD) → `Entity` (tables).
Les **DTO** (`dto/`) séparent ce que l'API reçoit et renvoie des entités JPA. Ainsi on n'expose jamais la base directement, et les données sont validées avec `@Valid`.

## 3. « Montre-moi tes entités / ta base »
Ouvre `entity/`. Il y a 5 tables : `contact_urgence`, `urgence`, `donneur`, `centre_don`, `demande_don`.
- `@Entity`, `@Id`, `@GeneratedValue(IDENTITY)` : la clé auto-incrémentée par PostgreSQL.
- `@Enumerated(EnumType.STRING)` : l'enum est stocké en texte (ex : `"EN_ATTENTE"`) et non en numéro, ce qui reste lisible et robuste si on ajoute une valeur.
- `@ManyToOne` : une `DemandeDon` → un `CentreDon` (clé étrangère `id_centre`).
- `userId` = le **`sub` du token Keycloak**. On ne duplique pas les utilisateurs, c'est le rôle du User Service.
- `ddl-auto: update` : Hibernate crée et met à jour les tables au démarrage.

## 4. « Pourquoi une base par microservice ? »
C'est le principe *Database per service* : chaque microservice est autonome. On peut changer sa base ou le redéployer sans casser les autres. Les autres services passent par son API, jamais par sa base.

## 5. « Comment marche la sécurité ? » → `security/SecurityConfig.java`
- Le service est un **Resource Server OAuth2** : il ne gère pas de login, il **vérifie le JWT** envoyé par le front (`Authorization: Bearer …`).
- `issuer-uri` : Spring télécharge les clés publiques de Keycloak et vérifie la signature et l'expiration du token.
- `keycloakConverter()` lit `realm_access.roles` dans le token et crée des `ROLE_ADMIN`, `ROLE_USER`…
- Les règles : centres en lecture publique, gestion admin, tout le reste nécessite d'être connecté. `@PreAuthorize("@currentUser.isAdmin()")` protège les méthodes admin.
- `CurrentUser.id()` récupère l'identifiant de l'utilisateur dans le token. C'est pour cela qu'un utilisateur **ne voit que ses propres** contacts et alertes.

## 6. « Comment ton service communique avec les autres ? » (2 façons)
| | Synchrone | Asynchrone |
|---|---|---|
| Techno | **OpenFeign** (REST) | **RabbitMQ** |
| Fichier | `client/UserClient.java` | `messaging/AideDonEventPublisher.java` |
| Exemple | récupérer le nom de l'utilisateur qui fait un SOS | publier « SOS déclenché » et « nouvelle demande de don » |
| Pourquoi | on a besoin de la réponse tout de suite | on ne veut pas attendre : le service de notifications traite l'événement à son rythme |

- Feign trouve le User Service **via Eureka** (le nom `user-service`, pas d'IP en dur). Ça permet le load balancing.
- `FeignTokenRelayConfig` **retransmet le JWT** au User Service pour qu'il accepte la requête.
- **Circuit Breaker (Resilience4j)** : si le User Service est en panne, `UserClientFallback` répond à sa place. **Une urgence ne doit jamais être bloquée** parce qu'un autre service est tombé.
- RabbitMQ : le message (JSON) est déposé dans une **file durable** (`urgenceQueue`, `demandeDonQueue`). Il y reste jusqu'à ce que le service de notifications le lise, même s'il était éteint au moment de l'envoi. C'est le même outil que les autres services de l'équipe.

## 7. « Quelle technologie avancée as-tu utilisée ? »
1. **RabbitMQ** : messagerie asynchrone par files de messages.
2. **Géolocalisation** : `util/GeoUtils.java`, formule de **Haversine**, pour calculer la distance entre deux points GPS sur la sphère terrestre. Elle sert à `GET /centres/proches` (centres triés du plus proche au plus loin) et au lien Google Maps envoyé aux contacts.
3. **Compatibilité sanguine** : `entity/enums/GroupeSanguin.java`. Par exemple, O- est donneur universel et AB+ receveur universel. Elle sert à trouver automatiquement les bons donneurs.
4. **Resilience4j** : la tolérance aux pannes.
5. **Specifications JPA** : des filtres dynamiques pour la recherche des demandes (`DemandeDonRepository`).

## 8. « Explique-moi le scénario du SOS » → `service/UrgenceService.declencher()`
1. Le front envoie `POST /api/aide-don/urgences` avec le message et la position GPS.
2. La date, l'heure et le statut `EN_ATTENTE` sont fixés **par le serveur**, pour qu'on ne puisse pas les falsifier.
3. L'alerte est enregistrée en base.
4. On récupère les contacts de l'utilisateur, puis son nom via Feign.
5. On publie un `UrgenceEvent` dans la file `urgenceQueue`.
6. On répond `201 Created` avec le nombre de contacts prévenus.

Le cycle de vie du statut (`StatutUrgence.peutPasserA`) : EN_ATTENTE → EN_COURS → TRAITEE, ou ANNULEE. Une alerte traitée ne peut pas revenir en arrière (réponse 409 Conflict). L'utilisateur peut seulement annuler sa fausse alerte, l'admin peut la prendre en charge.

## 9. « Quelles règles métier as-tu codées ? »
- Âge du donneur entre 18 et 65 ans (`@Min` / `@Max` dans le DTO).
- **56 jours minimum** entre deux dons de sang (`DonneurService.estEligible`).
- Un compte = un seul profil donneur (sinon 409).
- 5 contacts d'urgence au maximum.
- Demande de SANG → groupe sanguin obligatoire ; demande d'ORGANE → type d'organe obligatoire.
- Les demandes sont triées de la plus urgente (CRITIQUE) à la moins urgente.

## 10. « Comment gères-tu les erreurs ? » → `exception/GlobalExceptionHandler.java`
`@RestControllerAdvice` attrape les exceptions et renvoie un JSON standard (**ProblemDetail, RFC 7807**) :
404 ressource introuvable · 400 validation (avec la liste des champs fautifs) · 409 conflit · 403 accès refusé.

## 11. « Comment tu testes ? »
- `mvn test` lance les tests unitaires JUnit 5 + Mockito. Ils couvrent la compatibilité sanguine, le délai de 56 jours, les transitions de statut, la distance GPS, et vérifient que la création d'une demande publie bien l'événement RabbitMQ avec les bons donneurs.
- Swagger : `http://localhost:8084/swagger-ui.html`, bouton *Authorize* pour coller le token Keycloak.
- `requests.http` : scénarios prêts à lancer.

## 12. Questions pièges
- **Pourquoi des DTO et pas directement les entités ?** Pour ne pas exposer la structure de la base, valider les entrées, et ne pas laisser le client modifier des champs comme `userId` ou `statut`.
- **`@Transactional(readOnly = true)` ?** Une transaction en lecture seule : Hibernate ne vérifie pas les modifications, c'est plus rapide.
- **Pourquoi je n'appelle pas `save()` dans `modifier()` ?** L'entité est « managée » dans la transaction : Hibernate détecte les changements (*dirty checking*) et fait l'UPDATE tout seul au commit.
- **`open-in-view: false` ?** La session Hibernate est fermée à la fin du service. Ça évite des requêtes cachées dans le contrôleur.
- **Si RabbitMQ est en panne ?** L'alerte est quand même enregistrée en base. L'erreur est journalisée (`try/catch` + `connection-timeout: 3s` évite de bloquer l'utilisateur).
- **Comment la gateway trouve ton service ?** `uri: lb://aide-don-service`. `lb` = load balancer, qui demande à Eureka les instances disponibles.
