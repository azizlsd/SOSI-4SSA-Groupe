# SOSI — Microservice Bien-être (`wellness-service`)

Ce microservice aide l'utilisateur à prendre soin de sa **santé mentale**.
L'utilisateur remplit un **questionnaire** de 18 indicateurs (stress, sommeil, anxiété, tristesse, surcharge d'études, solitude…).
Le service **analyse son niveau de stress** (pas de stress, stress positif ou stress négatif) et lui donne des **recommandations personnalisées** sur le sommeil, la respiration, l'organisation, l'alimentation et l'activité physique.
Il suit aussi **l'évolution du stress** dans le temps.

| | |
|---|---|
| Port | `8086` |
| Base | `sosi_bien_etre` (base dédiée) |
| Nom Eureka | `wellness-service` |
| Route gateway | `/api/bien-etre/**` |
| Swagger | http://localhost:8086/swagger-ui.html |

## Stack
Spring Boot 3.3 · Java 17 · Spring Data JPA (MySQL en local, PostgreSQL dans Docker) · Keycloak (JWT) · Eureka Client · Config Client · OpenFeign + Resilience4j · RabbitMQ · Swagger · Docker · JUnit 5 + Mockito

## Entités
| Entité | Rôle |
|---|---|
| `UserWellbeingData` | Le questionnaire : userId, gender, age, 18 indicateurs notés de 1 à 5, createdAt |
| `StressPrediction` | Le résultat : predictedStressType, predictedLabel, confidenceScore, scoreStress, modelVersion, recommendation, createdAt |

Relation : `StressPrediction` → `UserWellbeingData` en **@OneToOne** (une analyse par questionnaire ; supprimer l'analyse supprime le questionnaire).

## Comment le stress est prédit (`service/StressPredictor.java`)
1. Moyenne des **symptômes** (anxiété, sommeil, maux de tête, tristesse…) et des **pressions** (études, compétition, relations, environnement…).
2. **Score sur 100** = 50 % symptômes + 30 % pressions + 20 % ressenti de stress.
3. **Type** : score < 35 → `NO_STRESS` ; sinon symptômes ≥ 3 → `DISTRESS` ; sinon → `EUSTRESS`.
4. **Confiance** entre 0,55 et 0,95 : plus le résultat est loin des seuils, plus il est sûr.
5. **Recommandations** (5 au maximum) selon les indicateurs les plus élevés.

La version du modèle (`regles-v1`) est enregistrée avec chaque analyse, pour pouvoir remplacer plus tard ces règles par un modèle d'IA entraîné.

## API (`/api/bien-etre`)
| Méthode | URL | Rôle |
|---|---|---|
| POST | `/questionnaires` | **Remplir le questionnaire** → analyse + recommandations (RabbitMQ) |
| GET | `/questionnaires/mes` | Mes questionnaires |
| GET | `/predictions/mes` | Historique de mes analyses |
| GET | `/predictions/mes/derniere` | Ma dernière analyse |
| GET | `/predictions/mes/evolution` | Évolution de mon stress + tendance (EN_BAISSE / EN_HAUSSE / STABLE) |
| GET | `/predictions/{id}` | Détail d'une analyse (la mienne, ou toutes pour l'admin) |
| DELETE | `/predictions/{id}` | Supprimer une analyse et son questionnaire |
| GET | `/statistiques` | Statistiques globales (**ADMIN**) |

## Communication
- **Synchrone (OpenFeign)** → User Service : si le questionnaire ne donne pas l'âge ou le sexe, on les récupère du profil. S'il est en panne, le fallback (Circuit Breaker) laisse l'analyse se faire quand même.
- **Asynchrone (RabbitMQ)** → file durable `recommandationQueue` : après chaque analyse, un message JSON avec le type de stress et les recommandations, pour que le service de notifications envoie des rappels. `alerte = true` si `DISTRESS`.

## Lancer
**Depuis IntelliJ** (MySQL de XAMPP, SDK Java 17) : lancer `BienEtreServiceApplication`.
Le profil `mysql` est utilisé par défaut, sans Keycloak, RabbitMQ ni Eureka. La base est créée automatiquement.
Le port MySQL par défaut est `3308`. Si votre MySQL est sur `3306`, ajoutez la variable d'environnement `MYSQL_PORT=3306`.
En local, l'en-tête `X-User-Id` simule l'utilisateur connecté.

**Avec Docker** (PostgreSQL + RabbitMQ inclus) :
```bash
docker compose up --build
```

**Tests** : `mvn test` (13 tests).

## Exemple de questionnaire
```json
POST /api/bien-etre/questionnaires
{
  "gender": "FEMME", "age": 21,
  "stressExperience": 5, "anxietyTension": 5, "sleepProblems": 5, "restlessness": 4,
  "headaches": 4, "irritability": 4, "concentrationProblems": 4, "sadnessLowMood": 4,
  "healthIssues": 3, "lonelinessIsolation": 4, "academicOverload": 5, "peerCompetition": 4,
  "relationshipStress": 3, "workEnvironment": 3, "lackRelaxationTime": 5, "homeEnvironment": 2,
  "classAttendance": 4, "weightChanges": 3
}
```
→ `DISTRESS`, score 77,5 / 100, confiance 0,82, avec 5 recommandations.
