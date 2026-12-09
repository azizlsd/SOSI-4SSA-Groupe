# Medical Services Service (SOSI)

Microservice Spring Boot de gestion des hôpitaux, rendez-vous et enregistrements d'analyse. Le dépôt SOSI fourni ne contenait que son README sur `main`; aucune configuration partagée, API User-Service, passerelle, Eureka, Keycloak ou service de notification n'était disponible au moment de l'implémentation.

## Stack et structure

- Java 17, Spring Boot 3.3.5 et Maven.
- Spring Web, Bean Validation, Spring Data JPA/Hibernate, MySQL Connector/J et Actuator.
- Packages `entity`, `repository`, `service`, `service.impl`, `controller`, `dto`, `mapper`, `exception` et `config`.
- Chaque table appartient à la base dédiée `medical_services_db`.

```text
src/main/java/com/sosi/medicalservices/
├── config/       # intégration RabbitMQ activable par propriété
├── controller/   # endpoints HTTP
├── dto/          # contrats de requête et de réponse
├── entity/       # hôpitaux, rendez-vous et enregistrements d'analyse
├── exception/    # erreurs JSON centralisées
├── mapper/       # conversion entity/DTO
├── repository/   # repositories Spring Data
└── service/      # interfaces et logique métier
```

## Modèle de données

| Entité du sujet | Classe / table | Détails |
|---|---|---|
| `HOPITAL` | `Hospital` / `hopitaux` | Nom, adresse, téléphone, disponibilité du service d'urgence. |
| `RENDEZ_VOUS` | `Appointment` / `rendez_vous` | Identifiants patient et médecin, relation locale avec un hôpital, type et statut. |
| `ANALYSE_AI` | `AiAnalysis` / `analyse_ai` | Symptômes et champs descriptifs fournis par le client. Aucune analyse IA n'est calculée. |

Les identifiants patient/médecin restent des références externes sans clé étrangère locale. La relation rendez-vous–hôpital est une clé étrangère dans la base de ce service. Les statuts d'un rendez-vous sont `EN_ATTENTE`, `CONFIRME`, `ANNULE` et `TERMINE`; en création, le statut par défaut est `EN_ATTENTE`.

Les données d'`ANALYSE_AI` sont uniquement enregistrées et restituées. Elles ne constituent ni un diagnostic ni un avis médical. L'API ne produit aucune recommandation clinique.

## MySQL et configuration

Au démarrage local, Connector/J crée automatiquement `medical_services_db` si elle n'existe pas. Le compte MySQL utilisé par le service doit avoir le privilège `CREATE` sur le serveur. Hibernate crée ensuite les tables avec `spring.jpa.hibernate.ddl-auto=update`. Si vous définissez `MYSQL_URL`, conservez le paramètre `createDatabaseIfNotExist=true` pour garder cette création automatique.

On peut aussi créer la base manuellement dans MySQL :

```sql
CREATE DATABASE medical_services_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
CREATE USER 'sosi_dev'@'localhost' IDENTIFIED BY 'change-me-locally';
GRANT ALL PRIVILEGES ON medical_services_db.* TO 'sosi_dev'@'localhost';
```

Configuration par défaut pour un MySQL local : port `3306`, utilisateur `root`, mot de passe vide et base `medical_services_db`. Remplacez les valeurs à l'exécution par variables d'environnement; aucun secret n'est versionné.

PowerShell :

```powershell
$env:MYSQL_URL = 'jdbc:mysql://localhost:3306/medical_services_db?useUnicode=true&characterEncoding=utf8&serverTimezone=UTC'
$env:MYSQL_USER = 'sosi_dev'
$env:MYSQL_PASSWORD = 'votre-mot-de-passe-local'
$env:SERVER_PORT = '8085'
```

Variables disponibles : `MYSQL_URL`, `MYSQL_USER`, `MYSQL_PASSWORD`, `SERVER_PORT`, `JPA_SHOW_SQL`. `spring.jpa.hibernate.ddl-auto=update` permet le démarrage local et la création/mise à jour des tables. Pour une exploitation durable, remplacez cette stratégie par des migrations versionnées (Flyway/Liquibase) et faites gérer la base par l'équipe d'infrastructure.

## Lancement dans IntelliJ IDEA

1. Ouvrir le dossier `Backend/SpringBoot/Medical-Services-Service` ou son `pom.xml` comme projet Maven.
2. Sélectionner un JDK 17 pour le projet et l'exécution.
3. Créer `medical_services_db`, configurer les variables ci-dessus dans la configuration Run, puis lancer `MedicalServicesApplication`.
4. L'API écoute par défaut sur `http://localhost:8085`.

Avec le Maven Wrapper depuis ce dossier :

```powershell
.\mvnw.cmd test
.\mvnw.cmd spring-boot:run
```

Le wrapper utilise Maven `3.9.9` et télécharge Maven lors du premier lancement si sa distribution n'est pas déjà disponible. Les tests unitaires et MVC n'exigent pas MySQL; l'application complète oui.

## API REST

Tous les contrats JSON utilisent les noms camelCase ci-dessous. Les créations renvoient `201 Created` avec un en-tête `Location`; les lectures et mises à jour renvoient `200 OK`; les suppressions renvoient `204 No Content`.

### Essayer l'API avec Swagger UI

Après le lancement du service et la connexion à MySQL, ouvrir `http://localhost:8085/swagger-ui.html` (ou `http://localhost:8085/swagger-ui/index.html`). La spécification JSON se trouve sur `http://localhost:8085/v3/api-docs`.

Dans Swagger UI, ouvrir une opération, cliquer sur **Try it out**, remplir les paramètres ou le corps JSON, puis cliquer sur **Execute**. Pour tester un rendez-vous, créer d'abord un hôpital et reprendre son `id` dans le champ `hopitalId`. Les endpoints ne sont pas encore protégés par Keycloak; réserver Swagger à l'environnement local tant que l'authentification n'est pas intégrée.

### Hôpitaux

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/hopitaux` | Liste; filtres optionnels `q` (nom/adresse) et `serviceUrgenceDispo=true|false`. |
| GET | `/api/hopitaux/{id}` | Détail. |
| POST | `/api/hopitaux` | Créer. |
| PUT | `/api/hopitaux/{id}` | Remplacer les champs modifiables. |
| DELETE | `/api/hopitaux/{id}` | Supprimer; refusé avec `409` si des rendez-vous y sont liés. |

```json
{
  "nom": "Hôpital Central",
  "adresse": "10 avenue de la Santé, Dakar",
  "tel": "+221 33 800 00 00",
  "serviceUrgenceDispo": true
}
```

### Rendez-vous

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/rendez-vous` | Liste; filtres optionnels `patientId`, `medecinId`, `hopitalId`, `statut`. |
| GET | `/api/rendez-vous/{id}` | Détail. |
| POST | `/api/rendez-vous` | Créer; le statut omis vaut `EN_ATTENTE`. |
| PUT | `/api/rendez-vous/{id}` | Modifier les champs; statut omis conservé. |
| PATCH | `/api/rendez-vous/{id}/annulation` | Marquer comme `ANNULE`. |
| DELETE | `/api/rendez-vous/{id}` | Supprimer définitivement l'enregistrement. |

```json
{
  "patientId": 101,
  "medecinId": 27,
  "hopitalId": 1,
  "typeConsultation": "Consultation générale",
  "statut": "EN_ATTENTE"
}
```

L'existence du patient et du médecin n'est pas vérifiée : aucun contrat User-Service n'a été fourni. Seul l'hôpital local est vérifié.

### Enregistrements d'analyse

| Méthode | Route | Description |
|---|---|---|
| GET | `/api/analyses` | Liste des enregistrements. |
| GET | `/api/analyses/{id}` | Consulter un enregistrement. |
| POST | `/api/analyses` | Enregistrer les champs transmis. |
| PUT | `/api/analyses/{id}` | Modifier les champs enregistrés. |
| DELETE | `/api/analyses/{id}` | Supprimer un enregistrement. |

```json
{
  "symptomes": "Fatigue signalée depuis quelques jours",
  "niveauRisque": "non évalué",
  "specialiteRecommandee": "non évaluée",
  "decisionProposee": "Donnée saisie à titre de test; aucune décision médicale générée."
}
```

### Exemples `curl`

```bash
curl -i http://localhost:8085/api/hopitaux?q=Central
curl -i -H "Content-Type: application/json" -d '{"nom":"Hôpital Central","adresse":"Dakar","tel":"+221 33 800 00 00","serviceUrgenceDispo":true}' http://localhost:8085/api/hopitaux
curl -i -H "Content-Type: application/json" -d '{"patientId":101,"medecinId":27,"hopitalId":1,"typeConsultation":"Consultation générale"}' http://localhost:8085/api/rendez-vous
curl -i -H "Content-Type: application/json" -d '{"symptomes":"Fatigue signalée","niveauRisque":"non évalué","specialiteRecommandee":"non évaluée","decisionProposee":"Aucune décision générée"}' http://localhost:8085/api/analyses
```

Les erreurs sont rendues sous la forme `{ "timestamp", "status", "error", "message", "validationErrors" }`. Une ressource absente donne `404`, les données invalides `400`, les conflits d'intégrité `409` et les erreurs non prévues `500` sans détails internes exposés.

## Tests

```powershell
.\mvnw.cmd test
```

Les tests couvrent les filtres et transformations des services, la création d'un rendez-vous et son événement, ainsi que les créations HTTP et validations pour les trois contrôleurs. Aucun test de repository connecté à MySQL n'est inclus, car aucun serveur de base de données ni profil d'intégration n'est fourni.

## Intégrations à finaliser avec l'équipe

- **User-Service / OpenFeign** : définir l'URL de découverte, le contrat et l'endpoint de vérification patient avant d'ajouter un client; aucun endpoint n'est inventé ici.
- **RabbitMQ** : le service publie un événement `AppointmentCreated` après commit, avec un `eventId` stable pour la déduplication. L'intégration est désactivée par défaut (`medical.messaging.rabbitmq.enabled=false`). L'équipe doit valider le broker, l'exchange, la queue, la routing key et les identifiants avant activation. Le consommateur Notification n'est pas créé. Le transport direct n'est pas un outbox transactionnel : une panne après commit peut retarder/perdre l'événement; un outbox et des consommateurs idempotents sont requis pour une garantie de livraison adaptée.
- **Eureka / Gateway** : aucun nom d'instance, port ou route d'équipe n'a été fourni; seule l'identité de service Spring `medical-services-service` est définie.
- **Keycloak/JWT** : aucun realm, issuer, audience ou politique de rôles n'est fourni. Les endpoints ne sont donc pas encore protégés par JWT. Avant toute exposition partagée, l'équipe doit définir les permissions et ajouter un Resource Server OAuth2 configuré avec les valeurs du realm; ne pas exposer cette API en production avant cette intégration.
- **CORS** : pas de règle globale ajoutée, car l'origine du frontend Symfony et la topologie Gateway ne sont pas connues.
- **Actuator** : seuls `/actuator/health` et `/actuator/info` sont exposés; le détail de santé reste masqué.

## Git

Cette copie a été clonée depuis `main`. Le README racine est le seul fichier fourni par le dépôt; la branche distante `feature/medical-services-service` n'existe pas. Aucun push, commit ou changement de branche n'a été effectué. Message de commit suggéré : `feat(medical-services): implement medical services API`.
