# Cycle Service — Menstrual-Cycle-Service

Microservice du projet **SOSI** (application de gestion de la santé et du bien-être) dédié au **suivi du cycle menstruel** : enregistrement des cycles, des symptômes, et calcul de la prédiction (prochaines règles, ovulation, période fertile).

> Projet académique — ESPRIT — Applications Web Distribuées — Année universitaire 2026/2027

## 1. Fonctionnalités

- Gestion des **cycles** menstruels (création, consultation, modification, suppression).
- Gestion des **symptômes** rattachés à un cycle (type, intensité de 1 à 10, date d'observation).
- **Calcul de la prédiction** d'un cycle : prochaines règles, ovulation, période fertile.
- Envoi d'**événements asynchrones** (RabbitMQ) : alerte de symptôme intense et prédiction calculée.
- Appels **synchrones** (OpenFeign) vers le service **Aide/Don** pour consulter les centres de don.
- Documentation interactive **Swagger / OpenAPI**.

### Règles de calcul de la prédiction

| Donnée | Formule |
|---|---|
| Prochaines règles | date de début du cycle + 28 jours |
| Ovulation | prochaines règles − 14 jours |
| Période fertile | de ovulation − 5 jours à ovulation + 1 jour |

---

## 2. Architecture et place dans SOSI

```mermaid
flowchart LR
    FE[Frontend] -->|port 8087| GW[API Gateway]
    KC[(Keycloak<br/>realm sosi :8180)] -. JWT .-> GW
    GW -->|lb://cycle-service| CY[Cycle Service<br/>:8091]
    CY --- DB[(MySQL<br/>cycle_db)]
    CY -. enregistrement .-> EU[Eureka :8761]

    CY -->|Feign: centres de don| AD[Aide/Don<br/>:8084]

    CY ==>|symptomeQueue| MQ{{RabbitMQ}}
    CY ==>|predictionQueue| MQ
    MQ ==> ME[Médicaux<br/>:8085]
```

| Information | Valeur |
|---|---|
| Nom Eureka | `cycle-service` |
| Port | `8091` |
| Accès par la Gateway | `http://localhost:8087/api/cycles/**` et `/api/symptomes/**` |
| Base de données | MySQL — `cycle_db` |
| Swagger | `http://localhost:8091/swagger-ui.html` |

Le frontend ne doit appeler **que la Gateway (port 8087)**, jamais le port 8091 directement.

---

## 3. Technologies

| Technologie | Utilisation |
|---|---|
| Java 21, Spring Boot 3.5.6 | Application |
| Spring Web, Spring Data JPA, Validation | API REST, persistance, contrôle des données |
| MySQL 8 | Base de données |
| Spring Cloud 2025.0.0 — Eureka Client | Découverte de services |
| Spring Cloud OpenFeign | Communication synchrone |
| Spring AMQP / RabbitMQ 4.4 | Communication asynchrone |
| Keycloak 26 | Authentification et autorisation (via la Gateway) |
| springdoc-openapi | Swagger UI |
| Maven, Docker | Build et conteneurisation |

---

## 4. Modèle de données

Les entités ne contiennent **que des identifiants** vers les autres services (pas de relation JPA entre services). Chaque service possède sa propre base de données.

### `Cycle`
| Champ | Type | Contrainte |
|---|---|---|
| `idCycle` | Long | clé primaire, généré |
| `utilisatriceId` | Long | obligatoire |
| `dateDebutM` | Date | obligatoire |
| `datefinM` | Date | |

### `Symptome`
| Champ | Type | Contrainte |
|---|---|---|
| `idSymptome` | Long | clé primaire, généré |
| `cycleId` | Long | obligatoire, le cycle doit exister |
| `type` | String | obligatoire |
| `intensite` | int | de 1 à 10 |
| `dateObservation` | Date | obligatoire |

### `PredictionCycle`
| Champ | Type |
|---|---|
| `idPrediction` | Long (clé primaire) |
| `cycleId` | Long |
| `dateProchaineMenstruation` | Date |
| `dateOvulation` | Date |
| `periodeFertileDebut` | Date |
| `periodeFertileFin` | Date |

---

## 5. API REST

URL de base : `http://localhost:8087` (via la Gateway) ou `http://localhost:8091` (direct, pour les tests).

### Cycles — `/api/cycles`
| Méthode | URL | Description | Codes |
|---|---|---|---|
| GET | `/api/cycles` | Liste des cycles (filtre `?utilisatriceId=`) | 200 |
| GET | `/api/cycles/{id}` | Détail d'un cycle | 200, 404 |
| POST | `/api/cycles` | Créer un cycle | 201, 400 |
| PUT | `/api/cycles/{id}` | Modifier un cycle | 200, 404 |
| DELETE | `/api/cycles/{id}` | Supprimer un cycle | 204, 404 |
| POST | `/api/cycles/{id}/prediction` | Calculer et enregistrer la prédiction | 201, 404 |
| GET | `/api/cycles/{id}/prediction` | Dernière prédiction du cycle | 200, 404 |

### Symptômes — `/api/symptomes`
| Méthode | URL | Description | Codes |
|---|---|---|---|
| GET | `/api/symptomes` | Liste des symptômes (filtre `?cycleId=`) | 200 |
| GET | `/api/symptomes/{id}` | Détail d'un symptôme | 200, 404 |
| POST | `/api/symptomes` | Créer un symptôme | 201, 400, 404 |
| DELETE | `/api/symptomes/{id}` | Supprimer un symptôme | 204, 404 |

### Centres de don (appels vers Aide/Don par OpenFeign)
| Méthode | URL | Description | Codes |
|---|---|---|---|
| GET | `/api/symptomes/centres` | Liste des centres de don | 200 |
| GET | `/api/symptomes/centres/{id}` | Détail d'un centre | 200 |
| GET | `/api/symptomes/centres/region/{region}` | Centres d'une région | 200 |

### Exemple

```json
POST /api/cycles
{
  "utilisatriceId": 1,
  "dateDebutM": "2026-12-01",
  "datefinM": "2026-12-05"
}
```

---

## 6. Communications inter-services

### 6.1 Synchrone — OpenFeign

| Sens | Appel côté Aide/Don | État |
|---|---|---|
| **Cycle → Aide/Don** | `GET /api/aide-don/centres` | testé (200) |
| **Cycle → Aide/Don** | `GET /api/aide-don/centres/{id}` | testé (200) |
| **Cycle → Aide/Don** | `GET /api/aide-don/centres?region=` | testé (200) |

Dans ce service : interface `AideDonClient` (`@FeignClient`), logique dans `CentreService`, exposition par `CentreController`.
Le nom Eureka du service appelé est configurable : `clients.aide.name` (défaut `aide-don-service`).
Timeouts : connexion 2 s, lecture 5 s.

Ce service expose aussi `GET /api/cycles/{id}/prediction`, utilisable par les autres services.

### 6.2 Asynchrone — RabbitMQ

| Queue | Envoyée quand | Consommateur | Contenu JSON |
|---|---|---|---|
| `symptomeQueue` | un symptôme a une intensité ≥ 8 | **Médicaux** (testé) | `{ cycleId, utilisatriceId, type, intensite, dateObservation }` |
| `predictionQueue` | une prédiction est calculée | **Médicaux** (testé en local) ou Bien-être | `{ cycleId, utilisatriceId, dateProchaineMenstruation, dateOvulation }` |

Les messages sont envoyés au format JSON via `RabbitTemplate`. Les queues sont **durables**. Si RabbitMQ est indisponible, l'erreur est journalisée et la requête REST aboutit quand même.

> Si deux services lisent la même queue, ils se partagent les messages : un seul service doit consommer chaque queue.

---

## 7. Sécurité (Keycloak)

La sécurité est appliquée par l'**API Gateway** (resource server OAuth2 / JWT). Ce service n'a pas besoin de gérer les utilisateurs : ils sont dans Keycloak.

| Élément | Valeur |
|---|---|
| Keycloak | `http://localhost:8180` |
| Realm | `sosi` |
| Client | `api-gateway` |
| Rôles | `user`, `admin` |

| Opération | `user` | `admin` |
|---|---|---|
| Lecture (GET) | autorisée | autorisée |
| Création / modification / suppression | **403** | autorisée |
| Sans token | **401** | **401** |

Obtenir un token (exemple) :

```
POST http://localhost:8180/realms/sosi/protocol/openid-connect/token
grant_type=password, client_id=api-gateway, username=..., password=...
```

---

## 8. Configuration

Toutes les valeurs ont un défaut pour le développement local et peuvent être surchargées par des variables d'environnement (utile avec Docker).

| Variable | Défaut | Rôle |
|---|---|---|
| `DB_HOST` | `localhost` | hôte MySQL |
| `DB_PORT` | `3306` | port MySQL |
| `DB_NAME` | `cycle_db` | nom de la base (créée automatiquement) |
| `DB_USER` | `root` | utilisateur MySQL |
| `DB_PASSWORD` | `root` | mot de passe MySQL |
| `EUREKA_URL` | `http://localhost:8761/eureka/` | serveur Eureka |
| `RABBITMQ_HOST` | `localhost` | hôte RabbitMQ |
| `RABBITMQ_PORT` | `5672` | port RabbitMQ |
| `RABBITMQ_USER` | `guest` | utilisateur RabbitMQ |
| `RABBITMQ_PASSWORD` | `guest` | mot de passe RabbitMQ |

Le nom Eureka du service Aide/Don est configurable : `clients.aide.name` (défaut `aide-don-service`).

---

## 9. Lancement

### Prérequis
Java 21, Maven, MySQL, RabbitMQ (avec Erlang) et un serveur Eureka démarré.

### Ordre de démarrage
1. MySQL
2. RabbitMQ
3. Eureka Server (`http://localhost:8761`)
4. Keycloak (`http://localhost:8180`)
5. **Cycle Service**, puis Aide/Don et Médicaux
6. API Gateway (`http://localhost:8087`)

### En local
```bash
./mvnw spring-boot:run
```
ou lancer `CycleServiceApplication` depuis l'IDE.

### Avec Docker
```bash
docker build -t cycle-service .
docker run -p 8091:8091 \
  -e DB_HOST=mysql -e EUREKA_URL=http://eureka-server:8761/eureka/ \
  -e RABBITMQ_HOST=rabbitmq cycle-service
```

---

## 10. Tests

Tests réalisés avec **Swagger** (service seul) et **Postman** (via la Gateway, avec un token Keycloak) :

| Test | Résultat |
|---|---|
| Créer un cycle, un symptôme, calculer la prédiction | 201 |
| Symptôme sur un cycle inexistant | 404 |
| `POST /api/symptomes` (intensité 9) via la Gateway, token `admin` | 201 + ligne `ALERTE symptome intense` dans la console de Médicaux |
| `GET /api/symptomes/centres` via la Gateway | 200 (appel Feign vers Aide/Don) |
| `GET /api/symptomes/centres/region/Tunis` | 200, un seul centre |
| `GET` via la Gateway sans token | **401** |
| `POST` via la Gateway avec le rôle `user` | **403** |
| `POST` via la Gateway avec le rôle `admin` | **201** |

---

## 11. Structure du projet

```
Menstrual-Cycle-Service/
├── Dockerfile
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/esprit/microservice/cycle_service/
    │   ├── CycleServiceApplication.java
    │   ├── client/        AideDonClient (Feign)
    │   ├── config/        RabbitConfig
    │   ├── controller/    CycleController, SymptomeController, CentreController
    │   ├── dto/           DTO des centres de don
    │   ├── entity/        Cycle, Symptome, PredictionCycle
    │   ├── event/         PredictionCalculeeEvent, SymptomeIntenseEvent
    │   ├── repository/    CycleRepository, SymptomeRepository, PredictionCycleRepository
    │   └── service/       CycleService, SymptomeService, CentreService
    └── resources/
        └── application.properties
```

---

## 12. Auteure

Module **Gestion du cycle menstruel** — projet SOSI, ESPRIT 4SSA.