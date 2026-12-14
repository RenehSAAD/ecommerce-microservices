# Guide des opérations

## 1. Prérequis

```bash
java -version          # JDK 21 ou plus
mvn -version
git --version
docker --version
docker compose version
minikube version
kubectl version --client
```

## 2. Compilation et tests

```bash
mvn clean package                       # les 6 services + tests unitaires
mvn -pl catalogue-service -am package   # un seul service
mvn test                                # tests uniquement
```

## 3. Images Docker

```bash
docker build -t discovery-service:1.0 ./discovery-service
docker build -t config-service:1.0    ./config-service
docker build -t catalogue-service:1.0 ./catalogue-service
docker build -t commande-service:1.0  ./commande-service
docker build -t paiement-service:1.0  ./paiement-service
docker build -t gateway-service:1.0   ./gateway-service
docker images | grep -- -service
```

Ou en une fois : `./scripts/build-all.sh`

## 4. Exécution individuelle (réseau Docker manuel)

```bash
docker network create ecommerce-net

docker run -d --name discovery-service --network ecommerce-net -p 8761:8761 \
  -e EUREKA_HOSTNAME=discovery-service discovery-service:1.0

docker run -d --name config-service --network ecommerce-net -p 8888:8888 config-service:1.0

docker run -d --name catalogue-db --network ecommerce-net \
  -e POSTGRES_DB=catalogue_db -e POSTGRES_PASSWORD=changeme postgres:16-alpine

docker run -d --name catalogue-service --network ecommerce-net -p 8081:8081 \
  -e SPRING_DATASOURCE_URL=jdbc:postgresql://catalogue-db:5432/catalogue_db \
  -e SPRING_DATASOURCE_PASSWORD=changeme \
  -e EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://discovery-service:8761/eureka/ \
  -e SPRING_CONFIG_IMPORT=optional:configserver:http://config-service:8888 \
  catalogue-service:1.0

# même principe pour commande, paiement, puis gateway
docker ps
docker logs -f catalogue-service
```

Dans un conteneur, `localhost` désigne le conteneur lui-même. Pour joindre un autre conteneur, il faut utiliser son nom DNS sur le réseau Docker (`discovery-service`, `catalogue-db`, ...).

## 5. Docker Compose

```bash
cp .env.example .env            # puis modifier les valeurs
mvn clean package
docker compose up -d --build
docker compose ps
docker compose logs -f
```

Vérifications :

- Eureka : http://localhost:8761
- Config Server : http://localhost:8888/catalogue-service/default
- API via la Gateway : `./scripts/test-api.sh`

Redéploiement indépendant d'un seul service :

```bash
mvn -pl catalogue-service -am clean package
docker compose up -d --build --no-deps catalogue-service
```

Arrêt / redémarrage d'un service (observer Eureka) :

```bash
docker compose stop catalogue-service
docker compose start catalogue-service
```

Persistance : `docker compose down` puis `docker compose up -d` → les données sont conservées (volumes). `docker compose down -v` supprime les volumes.

## 6. Docker Hub

```bash
./scripts/push-dockerhub.sh <dockerhub_username>
```

## 7. Kubernetes (Minikube)

```bash
minikube start --driver=docker
minikube addons enable dashboard
minikube addons enable ingress
./scripts/minikube-deploy.sh
kubectl -n ecommerce get pods,svc,pvc,ingress
```

Accès :

```bash
kubectl -n ecommerce port-forward svc/gateway-service 9000:9000   # puis http://localhost:9000
minikube service gateway-nodeport -n ecommerce --url               # NodePort
```

Ingress : ajouter `<minikube ip> ecommerce.local` dans le fichier hosts (sous Windows/macOS avec le driver Docker : lancer `minikube tunnel` et utiliser `127.0.0.1 ecommerce.local`), puis :

```bash
curl http://ecommerce.local/api/v1/produits
```

Résilience et montée en charge :

```bash
kubectl -n ecommerce delete pod -l app=catalogue-service       # recréé automatiquement
kubectl -n ecommerce scale deployment/catalogue-service --replicas=2
kubectl -n ecommerce get pods -o wide
kubectl -n ecommerce logs deployment/gateway-service
kubectl -n ecommerce describe pod <nom-du-pod>
kubectl -n ecommerce get events --sort-by=.metadata.creationTimestamp
```

Nettoyage :

```bash
kubectl delete -f k8s/apps/ -f k8s/ingress/      # garde les bases et les PVC
kubectl delete -f k8s/db/                        # supprime aussi les PVC (données)
minikube stop
```
