# E-commerce — Architecture microservices

Migration d'une application e-commerce organisée en **un seul module Maven partagé** vers **six applications Spring Boot indépendantes**, conteneurisées avec Docker, orchestrées avec Docker Compose puis déployées sur Kubernetes (Minikube).

Projet de départ : https://github.com/slamalotfi/univ

## Services

| Service | Port | Rôle | Base de données |
|---|---|---|---|
| [discovery-service](discovery-service/README.md) | 8761 | Eureka Server (découverte de services) | — |
| [config-service](config-service/README.md) | 8888 | Spring Cloud Config Server | — |
| [catalogue-service](catalogue-service/README.md) | 8081 | Gestion des produits | `catalogue_db` |
| [commande-service](commande-service/README.md) | 8082 | Gestion des commandes (Feign → catalogue) | `commande_db` |
| [paiement-service](paiement-service/README.md) | 8083 | Gestion des paiements (Feign → commande) | `paiement_db` |
| [gateway-service](gateway-service/README.md) | 9000 | Point d'entrée unique (Spring Cloud Gateway) | — |

## Technologies

Java 21 · Spring Boot 4.1 · Spring Cloud 2025.1 (Eureka, Config, Gateway MVC, OpenFeign) · PostgreSQL 16 · Docker · Docker Compose · Kubernetes / Minikube

## Structure du dépôt

```
.
├── pom.xml                  POM parent (versions communes)
├── discovery-service/       chaque service : pom.xml, Dockerfile, README, src/
├── config-service/
├── catalogue-service/
├── commande-service/
├── paiement-service/
├── gateway-service/
├── docker-compose.yml
├── .env.example
├── k8s/                     manifests Kubernetes
├── scripts/                 build, push Docker Hub, déploiement Minikube, tests API
└── docs/                    architecture et guide des opérations
```

## Démarrage rapide

```bash
mvn clean package
cp .env.example .env
docker compose up -d --build
./scripts/test-api.sh
```

- Eureka : http://localhost:8761
- Gateway : http://localhost:9000/api/v1/produits

## Documentation

- [Architecture, comparaison et séparation des données](docs/architecture.md)
- [Guide des opérations : build, tests, Docker, Compose, Kubernetes](docs/operations.md)

## Images Docker Hub

https://hub.docker.com/u/renehsaad
