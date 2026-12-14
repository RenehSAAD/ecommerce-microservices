#!/usr/bin/env bash
set -e
USER_HUB=${1:?"Usage: ./scripts/push-dockerhub.sh <dockerhub_username>"}

docker login

for s in discovery config catalogue commande paiement gateway; do
  docker tag ${s}-service:1.0 ${USER_HUB}/${s}-service:1.0
  docker push ${USER_HUB}/${s}-service:1.0
done
