#!/usr/bin/env bash
set -e
cd "$(dirname "$0")/.."

mvn clean package

for s in discovery config catalogue commande paiement gateway; do
  docker build -t ${s}-service:1.0 ./${s}-service
done

docker images | grep -- "-service"
