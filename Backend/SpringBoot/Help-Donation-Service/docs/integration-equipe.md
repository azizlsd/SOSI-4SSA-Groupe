# Intégration du service Aide & Don avec le reste de SOSI

## 1. Gateway (Spring Cloud Gateway) — `application.yml` de la gateway

```yaml
spring:
  cloud:
    gateway:
      routes:
        - id: aide-don-service
          uri: lb://aide-don-service        # résolu via Eureka
          predicates:
            - Path=/api/aide-don/**
```

## 2. Config Server — fichier `aide-don-service.yml` dans le dépôt de config

```yaml
server:
  port: 8084
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/sosi_aide_don
    username: postgres
    password: postgres
  rabbitmq:
    host: localhost
    port: 5672
    username: guest
    password: guest
```

Le service démarre aussi sans Config Server (`optional:configserver:`).

## 3. Keycloak

- Realm : `sosi` (sinon changer `KEYCLOAK_ISSUER_URI`)
- Rôle realm `ADMIN` (ou `admin`) : gestion des centres, liste des donneurs, statistiques, urgences actives
- Tout utilisateur connecté : SOS, contacts, inscription donneur, demandes de don

## 4. User Service (OpenFeign)

Le service appelle `GET {user-service}/api/users/keycloak/{keycloakId}` pour récupérer le nom
de l'utilisateur qui déclenche un SOS. **À aligner avec la personne du User Service** :
- nom Eureka → `sosi.clients.user-service.name`
- chemin → `sosi.clients.user-service.path`

Si le User Service est éteint, le fallback (Circuit Breaker) renvoie `null` et l'alerte part quand même.

## 5. RabbitMQ — événements publiés

| File (queue) | Quand | Contenu |
|---|---|---|
| `urgenceQueue` | SOS déclenché / statut changé | userId, nom, message, position + lien Google Maps, liste des contacts |
| `demandeDonQueue` | demande créée / statut changé | type, région, groupe, urgence, liste des donneurs compatibles |

Le service de notifications (Symfony ou autre) n'a qu'à écouter ces files (`@RabbitListener(queues = "urgenceQueue")`). Messages en JSON, comme dans le service Cycle menstruel.
