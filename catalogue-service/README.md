# catalogue-service

Microservice de gestion du **catalogue de produits**.

| Élément | Valeur |
|---|---|
| Port | 8081 |
| Nom logique (Eureka) | `catalogue-service` |
| Base de données | PostgreSQL `catalogue_db` (dédiée) |
| Dépendances | discovery-service, config-service |
| Appelé par | commande-service (OpenFeign) |

## Organisation du code

```
com.ecommerce.catalogue
├── CatalogueServiceApplication   classe principale
├── controller/   ProduitController (API REST)
├── service/      ProduitService (logique métier)
├── domain/       Produit (entité JPA)
├── repository/   ProduitRepository (Spring Data JPA)
├── dto/          ProduitRequestDTO, ProduitResponseDTO, ProduitMapper
├── exception/    GlobalExceptionHandler, ResourceNotFoundException
└── config/       EurekaTransportConfig
```

## API REST (v1)

| Méthode | URL | Description |
|---|---|---|
| GET | `/api/v1/produits` | Liste des produits |
| GET | `/api/v1/produits/{id}` | Détail d'un produit |
| POST | `/api/v1/produits` | Création d'un produit |
| PUT | `/api/v1/produits/{id}` | Modification d'un produit |
| DELETE | `/api/v1/produits/{id}` | Suppression d'un produit |

Exemple de corps (POST / PUT) :

```json
{ "nom": "Clavier", "description": "Clavier USB", "prix": 25.0, "quantiteStock": 10 }
```

Validation : `nom` obligatoire, `prix` > 0, `quantiteStock` >= 0. Une requête invalide renvoie **400** ; un produit inexistant renvoie **404**.

## Variables d'environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `SPRING_DATASOURCE_URL` | URL JDBC de la base dédiée | `jdbc:postgresql://localhost:5432/catalogue_db` |
| `SPRING_DATASOURCE_USERNAME` | Utilisateur PostgreSQL | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | Mot de passe PostgreSQL | `postgres` |
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | Adresse d'Eureka | `http://localhost:8761/eureka/` |
| `SPRING_CONFIG_IMPORT` | Adresse du Config Server | `optional:configserver:http://localhost:8888` |

## Compilation et tests

Depuis la racine du projet :

```bash
mvn -pl catalogue-service -am clean package
```

Ou depuis ce dossier :

```bash
mvn clean package
```

Le JAR est produit dans `target/catalogue-service.jar`.

## Lancement local

```bash
java -jar target/catalogue-service.jar
```

## Image Docker

```bash
docker build -t catalogue-service:1.0 .
docker run -d --name catalogue-service -p 8081:8081 catalogue-service:1.0
```

## Santé

```bash
curl http://localhost:8081/actuator/health
```
