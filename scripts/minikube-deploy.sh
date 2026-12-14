#!/usr/bin/env bash
set -e
cd "$(dirname "$0")/.."

for s in discovery config catalogue commande paiement gateway; do
  minikube image load ${s}-service:1.0
done

kubectl apply -f k8s/00-namespace.yaml
kubectl apply -f k8s/01-configmap.yaml -f k8s/02-secret.yaml
kubectl apply -f k8s/db/
kubectl -n ecommerce wait --for=condition=ready pod -l app=catalogue-db --timeout=120s
kubectl -n ecommerce wait --for=condition=ready pod -l app=commande-db --timeout=120s
kubectl -n ecommerce wait --for=condition=ready pod -l app=paiement-db --timeout=120s

kubectl apply -f k8s/apps/discovery-service.yaml -f k8s/apps/config-service.yaml
kubectl -n ecommerce rollout status deployment/discovery-service --timeout=300s
kubectl -n ecommerce rollout status deployment/config-service --timeout=300s

kubectl apply -f k8s/apps/catalogue-service.yaml -f k8s/apps/commande-service.yaml -f k8s/apps/paiement-service.yaml
kubectl -n ecommerce rollout status deployment/catalogue-service --timeout=300s
kubectl -n ecommerce rollout status deployment/commande-service --timeout=300s
kubectl -n ecommerce rollout status deployment/paiement-service --timeout=300s

kubectl apply -f k8s/apps/gateway-service.yaml
kubectl -n ecommerce rollout status deployment/gateway-service --timeout=300s

kubectl apply -f k8s/ingress/
kubectl -n ecommerce get pods,svc,pvc,ingress
