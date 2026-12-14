# Architecture

## Architecture initiale (projet de départ)

Un seul `pom.xml`, un seul code source et une seule base PostgreSQL `ecommerce`. Six classes `main` sont lancées avec des profils différents.

```mermaid
flowchart TB
    subgraph MONO["Projet Maven unique (univ) — un seul pom.xml, un seul JAR"]
        L1[EurekaApplication]
        L2[ConfigApplication]
        L3[GatewayApplication]
        L4[CatalogueApplication]
        L5[CommandeApplication]
        L6[PaiementApplication]
        DEPS["Toutes les dépendances : JPA, Web, Eureka Server + Client,<br/>Config Server, Gateway, OpenFeign, Jersey..."]
    end
    DB[(PostgreSQL unique<br/>base ecommerce<br/>produits + commandes + paiements)]
    L4 --> DB
    L5 --> DB
    L6 --> DB
```

## Architecture microservices cible

```mermaid
flowchart LR
    C[Client / navigateur] -->|:9000| GW[gateway-service]
    GW -->|lb://catalogue-service| CAT[catalogue-service :8081]
    GW -->|lb://commande-service| CMD[commande-service :8082]
    GW -->|lb://paiement-service| PAY[paiement-service :8083]
    CMD -- OpenFeign --> CAT
    PAY -- OpenFeign --> CMD
    CAT --> DB1[(catalogue_db)]
    CMD --> DB2[(commande_db)]
    PAY --> DB3[(paiement_db)]
    EU[discovery-service<br/>Eureka :8761]
    CF[config-service<br/>Config Server :8888]
    GW -.enregistrement.-> EU
    CAT -.-> EU
    CMD -.-> EU
    PAY -.-> EU
    CAT -.configuration.-> CF
    CMD -.-> CF
    PAY -.-> CF
    GW -.-> CF
```

## Architecture Kubernetes (Minikube)

```mermaid
flowchart LR
    U[Utilisateur] --> ING[Ingress nginx<br/>ecommerce.local/api]
    ING --> SGW[Service gateway-service :9000]
    SGW --> PGW[Pod gateway]
    PGW --> SCAT[Service catalogue-service] --> PCAT[Pod catalogue]
    PGW --> SCMD[Service commande-service] --> PCMD[Pod commande]
    PGW --> SPAY[Service paiement-service] --> PPAY[Pod paiement]
    PCAT --> SDB1[Service catalogue-db] --> DB1[(Pod PostgreSQL + PVC)]
    PCMD --> SDB2[Service commande-db] --> DB2[(Pod PostgreSQL + PVC)]
    PPAY --> SDB3[Service paiement-db] --> DB3[(Pod PostgreSQL + PVC)]
    SEU[Service discovery-service] --> PEU[Pod Eureka]
    SCF[Service config-service] --> PCF[Pod Config Server]
```

## Comparaison des deux organisations

| Critère | Architecture initiale (module Maven partagé) | Architecture microservices |
|---|---|---|
| Couplage | Fort : un seul code source, toutes les classes visibles entre elles, une base commune | Faible : chaque service a son code, son POM et sa base ; communication uniquement par API REST |
| Dépendances | Toutes les dépendances chargées par chaque processus (ex. Gateway et Eureka Server présents dans le catalogue) | Chaque service n'embarque que ce dont il a besoin |
| Compilation | Une modification force la recompilation de tout le projet | Chaque service se compile seul (`mvn -pl <service> -am package`) |
| Maintenance | Risque d'effets de bord, conflits de dépendances | Code plus petit, responsabilité claire par service |
| Scalabilité | On ne peut pas multiplier un seul module | On peut augmenter le nombre d'instances d'un seul service |
| Déploiement | Un seul artefact : tout redéployer | Une image Docker par service, redéploiement indépendant |
| Données | Base unique partagée, jointures directes possibles | Une base par service, accès aux données externes par API |
| Panne | Une erreur de dépendance bloque tout le projet | Une panne reste localisée au service concerné |

## Séparation des données

| Service | Base | Tables | Données externes |
|---|---|---|---|
| catalogue-service | `catalogue_db` | `produits` | aucune |
| commande-service | `commande_db` | `commandes`, `lignes_commande` | produits → API catalogue (Feign) ; `produitId`, nom et prix copiés |
| paiement-service | `paiement_db` | `paiements` | commandes → API commande (Feign) ; `commandeId` et montant copiés |

Aucun service n'accède à la base d'un autre service. Les références entre services sont de simples identifiants (`produitId`, `commandeId`), sans clé étrangère entre bases.

Cohérence : il n'y a plus de transaction unique sur plusieurs bases. La cohérence est **éventuelle** : par exemple, la suppression d'un produit n'efface pas les lignes de commande qui le référencent (elles gardent le nom et le prix au moment de l'achat, ce qui correspond au besoin métier d'historique). Si un service appelé est indisponible, l'appel Feign échoue et l'erreur est renvoyée proprement par le `GlobalExceptionHandler` (pas d'enregistrement partiel).
