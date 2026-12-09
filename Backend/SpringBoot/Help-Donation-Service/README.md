# SOSI — Microservice Aide & Don (`aide-don-service`)

Ce microservice accompagne les personnes en situation de handicap ou de détresse avec un SOS géolocalisé et des contacts d'urgence. Il facilite aussi le don de sang et d'organes : donneurs, centres et demandes.

| | |
|---|---|
| Port | `8084` |
| Base | PostgreSQL `sosi_aide_don` (base dédiée) |
| Nom Eureka | `aide-don-service` |
| Route gateway | `/api/aide-don/**` |
| Swagger | http://localhost:8084/swagger-ui.html |

## Stack
Spring Boot 3.3 · Java 17 · Spring Data JPA + PostgreSQL · Spring Security OAuth2 Resource Server (Keycloak / JWT) · Eureka Client · Config Client · OpenFeign + Resilience4j · RabbitMQ · Swagger (springdoc) · Docker

## Architecture du code
```
com.sosi.aidedon
├── entity/        5 entités JPA + énumérations (GroupeSanguin, StatutUrgence…)
├── repository/    Spring Data JPA (requêtes JPQL + Specifications)
├── dto/           Requêtes validées (@Valid) et réponses (records Java)
├── service/       Logique métier
├── controller/    API REST
├── client/        OpenFeign → User Service (+ fallback, propagation du JWT)
├── messaging/     Producteur RabbitMQ (files urgenceQueue / demandeDonQueue)
├── security/      Keycloak : rôles du realm → ROLE_xxx, utilisateur courant
├── exception/     Gestion globale des erreurs (ProblemDetail RFC 7807)
├── config/        Swagger, données de démonstration
└── util/          Distance GPS (Haversine)
```

## Lancer

**A. Seul, avec Docker** (PostgreSQL + RabbitMQ inclus, sécurité désactivée) :
```bash
docker compose up --build
```

**B. Depuis IntelliJ** (PostgreSQL local, base `sosi_aide_don` créée au préalable) :
```bash
mvn spring-boot:run
# sans Keycloak ni RabbitMQ :
mvn spring-boot:run -Dspring-boot.run.arguments="--sosi.security.enabled=false --sosi.messaging.enabled=false"
```

**C. Avec toute l'équipe** : voir `docs/integration-equipe.md` et `docs/docker-compose-equipe.yml`.

**Tests unitaires** : `mvn test`

## Endpoints principaux

| Méthode | URL | Rôle |
|---|---|---|
| GET/POST/PUT/DELETE | `/api/aide-don/contacts` | gérer mes contacts d'urgence (5 au maximum) |
| POST | `/api/aide-don/urgences` | **déclencher un SOS** → RabbitMQ |
| GET | `/api/aide-don/urgences/mes` | historique de mes alertes |
| GET | `/api/aide-don/urgences/actives` | alertes à traiter (admin) |
| PATCH | `/api/aide-don/urgences/{id}/statut` | annuler (utilisateur) ou prendre en charge / clôturer (admin) |
| POST/GET/PUT/DELETE | `/api/aide-don/donneurs/moi` | m'inscrire comme donneur, voir mon éligibilité |
| POST | `/api/aide-don/donneurs/moi/don` | déclarer un don (délai de 56 jours) |
| GET | `/api/aide-don/donneurs/compatibles?groupe=&region=` | donneurs compatibles |
| GET | `/api/aide-don/centres?region=` | centres (public) |
| GET | `/api/aide-don/centres/proches?lat=&lon=&rayonKm=` | **centres les plus proches** (géolocalisation) |
| POST/PUT/DELETE | `/api/aide-don/centres` | gérer les centres (admin) |
| POST | `/api/aide-don/demandes` | **demande de don** → alerte les donneurs compatibles via RabbitMQ |
| GET | `/api/aide-don/demandes?type=&statut=&region=` | recherche, les plus urgentes d'abord |
| GET | `/api/aide-don/statistiques` | tableau de bord (admin) |

Des exemples prêts à lancer se trouvent dans `requests.http`.
