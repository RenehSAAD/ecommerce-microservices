# config-service

Serveur de configuration centralisée **Spring Cloud Config** (mode `native`).

| Élément | Valeur |
|---|---|
| Port | 8888 |
| Profil | `native` |
| Emplacement des configurations | `src/main/resources/configurations/` |

## Fichiers de configuration servis

| Fichier | Service concerné |
|---|---|
| `application.yml` | commun à tous les services |
| `catalogue-service.yml` | catalogue-service |
| `commande-service.yml` | commande-service |
| `paiement-service.yml` | paiement-service |
| `gateway-service.yml` | gateway-service |

Vérification :

```bash
curl http://localhost:8888/catalogue-service/default
```

Les services clients importent la configuration avec `spring.config.import=optional:configserver:http://config-service:8888`. Le préfixe `optional:` leur permet de démarrer même si le Config Server est momentanément indisponible.

## Variables d'environnement

| Variable | Rôle | Valeur par défaut |
|---|---|---|
| `CONFIG_SEARCH_LOCATIONS` | Dossier des configurations | `classpath:/configurations/` |

## Compilation et tests

Depuis la racine du projet :

```bash
mvn -pl config-service -am clean package
```

Ou depuis ce dossier :

```bash
mvn clean package
```

Le JAR est produit dans `target/config-service.jar`.

## Lancement local

```bash
java -jar target/config-service.jar
```

## Image Docker

```bash
docker build -t config-service:1.0 .
docker run -d --name config-service -p 8888:8888 config-service:1.0
```

## Santé

```bash
curl http://localhost:8888/actuator/health
```
