# gateway-service

Point d'entrée unique de l'application (**Spring Cloud Gateway Server MVC**).

| Élément | Valeur |
|---|---|
| Port | 9000 |
| Dépendances | discovery-service, config-service, services métier |

## Routes

| Chemin | Destination (nom logique Eureka) |
|---|---|
| `/api/v1/produits/**` | `lb://catalogue-service` |
| `/api/v1/commandes/**` | `lb://commande-service` |
| `/api/v1/paiements/**` | `lb://paiement-service` |

Le préfixe `lb://` signifie que la Gateway demande à Eureka les instances disponibles du service et répartit la charge entre elles (Spring Cloud LoadBalancer).

## Tests

```bash
curl http://localhost:9000/api/v1/produits
curl http://localhost:9000/api/v1/commandes
curl http://localhost:9000/api/v1/paiements
```

## Variables d'environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `EUREKA_CLIENT_SERVICEURL_DEFAULTZONE` | Adresse d'Eureka | `http://localhost:8761/eureka/` |
| `SPRING_CONFIG_IMPORT` | Adresse du Config Server | `optional:configserver:http://localhost:8888` |

## Compilation et tests

Depuis la racine du projet :

```bash
mvn -pl gateway-service -am clean package
```

Ou depuis ce dossier :

```bash
mvn clean package
```

Le JAR est produit dans `target/gateway-service.jar`.

## Lancement local

```bash
java -jar target/gateway-service.jar
```

## Image Docker

```bash
docker build -t gateway-service:1.0 .
docker run -d --name gateway-service -p 9000:9000 gateway-service:1.0
```

## Santé

```bash
curl http://localhost:9000/actuator/health
```
