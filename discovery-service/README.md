# discovery-service

Serveur de découverte **Eureka**. Chaque microservice s'y enregistre avec son nom logique (`catalogue-service`, `commande-service`, ...). La Gateway et les clients OpenFeign utilisent ces noms au lieu d'adresses IP fixes.

| Élément | Valeur |
|---|---|
| Port | 8761 |
| Tableau de bord | http://localhost:8761 |
| Dépendances | aucune (démarre en premier) |

## Variables d'environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `EUREKA_HOSTNAME` | Nom d'hôte annoncé | `localhost` |

Le serveur ne s'enregistre pas lui-même (`register-with-eureka: false`). La self-preservation est désactivée pour voir rapidement disparaître un service arrêté pendant les tests.

## Compilation et tests

Depuis la racine du projet :

```bash
mvn -pl discovery-service -am clean package
```

Ou depuis ce dossier :

```bash
mvn clean package
```

Le JAR est produit dans `target/discovery-service.jar`.

## Lancement local

```bash
java -jar target/discovery-service.jar
```

## Image Docker

```bash
docker build -t discovery-service:1.0 .
docker run -d --name discovery-service -p 8761:8761 discovery-service:1.0
```

## Santé

```bash
curl http://localhost:8761/actuator/health
```
