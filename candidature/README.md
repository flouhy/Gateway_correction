# Microservice `canditature` — Atelier 3 : Communication synchrone avec Eureka et OpenFeign

## 1. Présentation
Le microservice **canditature** (consommateur) permet à un candidat de postuler à une offre d'emploi. Il communique de manière synchrone avec les microservices **CANDIDAT** et **JOB** via **OpenFeign** et **Spring Cloud LoadBalancer**, en les découvrant dynamiquement par leur nom dans **Eureka** (aucune URL ni aucun port en dur).

---

## 2. Architecture

| Composant | Port | Nom Eureka | Rôle | Stockage |
|---|---|---|---|---|
| **Discovery (Eureka Server)** | `8761` | – | Annuaire des services | – |
| **candidat** | `8081` | `CANDIDAT` | Fournisseur : candidats et adresses (`/mic1/candidates/{id}`) | H2 |
| **job** | `8082` | `JOB` | Fournisseur : offres d'emploi (`/api/jobs/{id}`) | MySQL (`job_db`) |
| **canditature** | `8085` | `CANDITATURE` | Consommateur OpenFeign (`/mic3/candidature/...`) | H2 (`candidature_db`) |

---

## 3. Prérequis
- **Java 17**
- **Maven 3.9+** (ou `./mvnw` / `mvnw.cmd`)
- **MySQL** (pour le microservice `job`) avec la base initialisée via `microservices/job/job_db.sql` :
  ```bash
  mysql -u root < microservices/job/job_db.sql
  ```

---

## 4. Ordre de démarrage
1. **MySQL** (port `3306`, base `job_db`).
2. **Eureka Server (`discovery`)** sur le port `8761` :
   ```bash
   mvn -f discovery/pom.xml spring-boot:run -Dspring-boot.run.arguments="--server.port=8761"
   ```
3. **Microservices fournisseurs (`candidat` et `job`)** :
   ```bash
   mvn -f microservices/candidat/pom.xml spring-boot:run
   mvn -f microservices/job/pom.xml spring-boot:run
   ```
   Attendre que `CANDIDAT` et `JOB` apparaissent dans le dashboard Eureka (`http://localhost:8761`).
4. **Microservice consommateur (`canditature`)** sur le port `8085` :
   ```bash
   mvn -f microservices/canditature/pom.xml spring-boot:run
   ```

---

## 5. Configuration (`application.properties`)
- **Spring Boot** `3.2.5`, **Spring Cloud** `2023.0.4`, **Java** `17`
- `spring.application.name=canditature`
- `server.port=8085`
- `eureka.client.service-url.defaultZone=http://localhost:8761/eureka`
- `eureka.instance.prefer-ip-address=true`
- `spring.cloud.openfeign.client.config.default.logger-level=basic`
- `logging.level.esprit.canditature.feignClient=DEBUG`
- `spring.cloud.openfeign.circuitbreaker.enabled=true`

---

## 6. Endpoints REST (préfixe `/mic3/candidature`)

| Méthode | URL | Description | Code succès |
|---|---|---|---|
| `GET` | `/candidat/{id}` | Démonstration : récupère un candidat complet depuis `CANDIDAT` | `200 OK` |
| `GET` | `/applications` | Liste des candidatures (filtres optionnels `candidateId`, `jobId`) | `200 OK` |
| `GET` | `/applications/{id}` | Candidature enrichie avec le candidat et le job (2 appels Feign) | `200 OK` |
| `POST` | `/applications` | Postuler à un job (applique les 5 règles métier) | `201 Created` |
| `PUT` | `/applications/{id}` | Modifier la motivation ou la date d'une candidature | `200 OK` |
| `DELETE` | `/applications/{id}` | Retirer une candidature | `204 No Content` |

### Exemple `POST /mic3/candidature/applications`
**Requête :**
```json
{
  "candidateId": 1,
  "jobId": 1,
  "motivation": "Passionné par Java et l'architecture microservices Spring Cloud."
}
```
**Réponse (`201 Created`) :**
```json
{
  "id": 1,
  "candidateId": 1,
  "jobId": 1,
  "motivation": "Passionné par Java et l'architecture microservices Spring Cloud.",
  "applicationDate": "2026-12-02",
  "candidate": {
    "id": 1,
    "firstname": "Badia",
    "lastname": "Abouhdid",
    "email": "badia@example.com",
    "address": {
      "id": 1,
      "street": "Avenue Habib Bourguiba",
      "houseNumber": "12B",
      "zipCode": "1001",
      "candidateId": 1
    }
  },
  "job": {
    "id": 1,
    "name": "Java Spring Boot Developer",
    "description": "Build microservices with Spring Boot and Spring Cloud",
    "available": true,
    "date": "2026-09-01"
  }
}
```

---

## 7. Règles métier et gestion des erreurs (`@RestControllerAdvice`)

| Situation | Exception | Code HTTP |
|---|---|---|
| `applicationDate` dans le futur ou champ invalide | `BadRequestException` / `MethodArgumentNotValidException` | `400 Bad Request` |
| Candidat, job ou candidature introuvable | `ResourceNotFoundException` / `FeignException.NotFound` | `404 Not Found` |
| Job indisponible (`available = false`) ou candidature déjà existante | `ConflictException` / `DataIntegrityViolationException` | `409 Conflict` |
| Réponse JSON illisible depuis un service distant | `DecodeException` | `502 Bad Gateway` |
| Service distant arrêté ou absent d'Eureka | `ServiceUnavailableException` / `RetryableException` / `FeignException` | `503 Service Unavailable` |

---

## 8. Tests et preuves d'exécution
- **Tests automatisés JUnit / MockMvc** (`ApplicationControllerTest.java`) avec clients Feign mockés :
  ```bash
  mvn clean verify
  ```
  (11 tests couvrant la démo, les règles 1 à 5, le CRUD, les erreurs 400/404/409/502/503).
- **Collection de requêtes** : voir [`requests.http`](requests.http).
- **Preuves des 6 scénarios en direct & enregistrement Eureka** : voir [`docs/captures/`](docs/captures/) :
  - [`docs/captures/eureka-apps.xml`](docs/captures/eureka-apps.xml) — Registre Eureka avec `CANDIDAT`, `JOB` et `CANDITATURE`.
  - [`docs/captures/scenario1-post-201.txt`](docs/captures/scenario1-post-201.txt) — Démo `GET /candidat/1`, `POST /applications` (`201 Created`) et `GET /applications/1`.
  - [`docs/captures/scenario2-3-conflict-409.txt`](docs/captures/scenario2-3-conflict-409.txt) — Doublon (`409`) et job fermé (`409`).
  - [`docs/captures/scenarios-4-5-6-proof.txt`](docs/captures/scenarios-4-5-6-proof.txt) — Candidat inexistant (`404`), `CANDIDAT` arrêté (`503`) et logs Feign `---> GET http://CANDIDAT/...` et `---> GET http://JOB/...`.

---

## 9. Bonus implémentés et procédures

### A. Décodeur d'erreurs Feign personnalisé (`FeignErrorDecoder`)
Implémenté dans `esprit.canditature.feignClient.FeignErrorDecoder` : convertit automatiquement les statuts HTTP distants (`400`, `404`, `503`) en exceptions métier (`BadRequestException`, `ResourceNotFoundException`, `ServiceUnavailableException`).

### B. Fallback Resilience4j sur `JobClient` (`JobClientFallbackFactory`)
Implémenté avec `spring-cloud-starter-circuitbreaker-resilience4j` (`spring.cloud.openfeign.circuitbreaker.enabled=true`). En cas d'indisponibilité de `JOB`, `JobClientFallbackFactory` lève une `ServiceUnavailableException` (503) tout en laissant passer les erreurs 404 (`ResourceNotFoundException`).

### C. Répartition de charge (Round-Robin) avec 2 instances de `CANDIDAT`
Pour vérifier le load-balancing côté client via Spring Cloud LoadBalancer :
1. Lancer une première instance de `candidat` sur le port `8081` :
   ```bash
   mvn -f microservices/candidat/pom.xml spring-boot:run
   ```
2. Lancer une seconde instance sur le port `8091` :
   ```bash
   mvn -f microservices/candidat/pom.xml spring-boot:run -Dspring-boot.run.arguments="--server.port=8091"
   ```
3. Vérifier dans Eureka (`http://localhost:8761`) que `CANDIDAT` affiche **2 instances** (`8081` et `8091`).
4. Appeler plusieurs fois `GET http://localhost:8085/mic3/candidature/candidat/1` : OpenFeign / LoadBalancer répartit les requêtes en **round-robin** entre les deux instances.
