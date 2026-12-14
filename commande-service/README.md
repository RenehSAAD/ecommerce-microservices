# commande-service

Microservice de gestion des **commandes**.

| Élément | Valeur |
|---|---|
| Port | 8082 |
| Nom logique (Eureka) | `commande-service` |
| Base de données | PostgreSQL `commande_db` (dédiée) |
| Dépendances | discovery-service, config-service, catalogue-service |
| Appelé par | paiement-service (OpenFeign) |

## Organisation du code

```
com.ecommerce.commande
├── CommandeServiceApplication   classe principale (@EnableFeignClients)
├── controller/   CommandeController
├── service/      CommandeService
├── domain/       Commande, LigneCommande
├── repository/   CommandeRepository
├── client/       CatalogueClient (OpenFeign → catalogue-service)
├── dto/          DTO + CommandeMapper
├── exception/    GlobalExceptionHandlerCommande
└── config/       EurekaTransportConfig
```

## Communication interservices

À la création d'une commande, le service appelle `catalogue-service` via OpenFeign (`GET /api/v1/produits/{id}`) pour récupérer le nom et le prix de chaque produit. Le nom et le prix sont **copiés** dans la ligne de commande : la commande garde l'historique même si le produit change ensuite. La table `lignes_commande` ne contient que l'identifiant `produitId` (pas de clé étrangère vers une autre base).

## API REST (v1)

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/v1/commandes` | Liste des commandes |
| GET | `/api/v1/commandes/{id}` | Détail d'une commande |
| POST | `/api/v1/commandes` | Création d'une commande |
| PATCH | `/api/v1/commandes/{id}/statut?statut=CONFIRMEE` | Changement de statut |
| DELETE | `/api/v1/commandes/{id}` | Suppression |

Exemple de corps (POST) :

```json
{ "lignes": [ { "produitId": 1, "quantite": 2 } ] }
```

Statuts : `EN_ATTENTE`, `CONFIRMEE`, `EXPEDIEE`, `LIVREE`, `ANNULEE`.

## Variables d'environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC de la base dédiée | `jdbc:postgresql://localhost:5432/commande_db` |
| `SPRING_DATASOURCE_USERNAME` | Utilisateur PostgreSQL | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Mot de passe PostgreSQL | `postgres` |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | Adresse d'Eureka | `http://localhost:8761/eureka/` |
| `SPRING_CONFIG_IMPORT` | Adresse du Config Server | `optional:configserver:http://localhost:8888` |

## Compilation et tests

Depuis la racine du projet :

```bash
mvn -pl commande-service -am clean package
```

Ou depuis ce dossier :

```bash
mvn clean package
```

Le JAR est produit dans `target/commande-service.jar`.

## Lancement local

```bash
java -jar target/commande-service.jar
```

## Image Docker

```bash
docker build -t commande-service:1.0 .
docker run -d --name commande-service -p 8082:8082 commande-service:1.0
```

## Santé

```bash
curl http://localhost:8082/actuator/health
```
