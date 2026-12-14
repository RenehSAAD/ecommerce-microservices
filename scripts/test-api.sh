#!/usr/bin/env bash
BASE=${1:-http://localhost:9000}

echo "== Création d'un produit"
curl -s -X POST $BASE/api/v1/produits -H "Content-Type: application/json" \
  -d '{"nom":"Clavier","description":"Clavier USB","prix":25.0,"quantiteStock":10}'
echo

echo "== Liste des produits"
curl -s $BASE/api/v1/produits
echo

echo "== Création d'une commande (appel Feign vers catalogue-service)"
curl -s -X POST $BASE/api/v1/commandes -H "Content-Type: application/json" \
  -d '{"lignes":[{"produitId":1,"quantite":2}]}'
echo

echo "== Liste des commandes"
curl -s $BASE/api/v1/commandes
echo

echo "== Création d'un paiement (appel Feign vers commande-service)"
curl -s -X POST $BASE/api/v1/paiements -H "Content-Type: application/json" \
  -d '{"commandeId":1,"modePaiement":"CARTE_BANCAIRE"}'
echo

echo "== Liste des paiements"
curl -s $BASE/api/v1/paiements
echo

echo "== Validation (doit renvoyer 400)"
curl -s -X POST $BASE/api/v1/produits -H "Content-Type: application/json" -d '{"nom":"","prix":-5}'
echo
