# paiement-service

Microservice de gestion des **paiements**.

| Élément | Valeur |
|---|---|
| Port | 8083 |
| Nom logique (Eureka) | `paiement-service` |
| Base de données | PostgreSQL `paiement_db` (dédiée) |
| Dépendances | discovery-service, config-service, commande-service |

## Organisation du code

```
com.ecommerce.paiement
├── PaiementServiceApplication   classe principale (@EnableFeignClients)
├── controller/   PaiementController
├── service/      PaiementService
├── domain/       Paiement
├── repository/   PaiementRepository
├── client/       CommandeClient (OpenFeign → commande-service)
├── dto/          DTO + PaiementMapper
├── exception/    GlobalExceptionHandlerPaiment
└── config/       EurekaTransportConfig
```

## Communication interservices

À la création d'un paiement, le service appelle `commande-service` via OpenFeign (`GET /api/v1/commandes/{id}`) pour vérifier que la commande existe et récupérer son montant. Seul `commandeId` est stocké dans la table `paiements`.

## API REST (v1)

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/v1/paiements` | Liste des paiements |
| GET | `/api/v1/paiements/{id}` | Détail d'un paiement |
| GET | `/api/v1/paiements/commande/{commandeId}` | Paiements d'une commande |
| POST | `/api/v1/paiements` | Création d'un paiement |
| DELETE | `/api/v1/paiements/{id}` | Suppression |

Exemple de corps (POST) :

```json
{ "commandeId": 1, "modePaiement": "CARTE_BANCAIRE" }
```

Modes : `CARTE_BANCAIRE`, `VIREMENT`, `PAYPAL`, `ESPECES`.

## Variables d'environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC de la base dédiée | `jdbc:postgresql://localhost:5432/paiement_db` |
| `SPRING_DATASOURCE_USERNAME` | Utilisateur PostgreSQL | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Mot de passe PostgreSQL | `postgres` |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | Adresse d'Eureka | `http://localhost:8761/eureka/` |
| `SPRING_CONFIG_IMPORT` | Adresse du Config Server | `optional:configserver:http://localhost:8888` |

## Compilation et tests

Depuis la racine du projet :

```bash
mvn -pl paiement-service -am clean package
```

Ou depuis ce dossier :

```bash
mvn clean package
```

Le JAR est produit dans `target/paiement-service.jar`.

## Lancement local

```bash
java -jar target/paiement-service.jar
```

## Image Docker

```bash
docker build -t paiement-service:1.0 .
docker run -d --name paiement-service -p 8083:8083 paiement-service:1.0
```

## Santé

```bash
curl http://localhost:8083/actuator/health
```
