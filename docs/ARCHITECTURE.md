# Architecture — POC banque (bénéficiaires, virements, assistant)

## Vue d'ensemble

Deux bounded contexts métier portent chacun un write model (aggregate Axon) et un read model (projection JPA). Axon Server est le bus de commandes, le bus d'événements et l'event store. Les clients n'appellent jamais un microservice directement : ils passent par Spring Cloud Gateway, qui résout les instances via Eureka. La configuration centralisée vient de Spring Cloud Config. L'assistant ne parle qu'aux API de lecture, via MCP.

```mermaid
flowchart LR
  UI["React UI"] --> GW["gateway-service<br/>Spring Cloud Gateway reactive"]
  UI --> CHAT["chatbot-service<br/>Spring AI + MCP client"]
  CHAT -->|MCP read tools| BEN
  CHAT -->|MCP read tools| TR
  GW --> BEN["beneficiaries-service"]
  GW --> TR["transfers-service"]
  GW --> CHAT
  BEN --> AX["Axon Server<br/>event store + broker"]
  TR --> AX
  BEN --> DB1[("PostgreSQL / H2<br/>projection bénéficiaires")]
  TR --> DB2[("PostgreSQL / H2<br/>projection virements")]
  CFG["config-service"] --> BEN
  CFG --> TR
  CFG --> GW
  CFG --> CHAT
  DISC["discovery-service<br/>Eureka"] --> BEN
  DISC --> TR
  DISC --> GW
  DISC --> CHAT
```

## Responsabilités

| Module | Rôle |
| --- | --- |
| `beneficiaries-service` | Créer un bénéficiaire. Vérifier nom, prénom, type et RIB. Projeter la lecture. |
| `transfers-service` | Créer un virement et faire évoluer son état. Vérifier le montant, le solde simulé et les transitions. |
| `chatbot-service` | Conversation OpenAI. Outils MCP limités à la lecture des deux services. |
| `gateway-service` | Routage réactif, CORS, point d'entrée unique. |
| `discovery-service` | Registre Eureka. Ne s'enregistre pas lui-même. |
| `config-service` | Config native versionnée dans le dépôt (`config-repo`). |
| `frontend` | Écrans bénéficiaires, virements et chat. Appelle uniquement la passerelle. |

## CQRS des bénéficiaires

Commande : `CreateBeneficiaryCommand` (`beneficiaryId`, `nom`, `prenom`, `rib`, `type`).

Événement : `BeneficiaryCreatedEvent`.

Aggregate : `BeneficiaryAggregate`. Le constructeur `@CommandHandler` valide puis `AggregateLifecycle.apply`. `@EventSourcingHandler` reconstitue l'état. Aucune écriture JPA dans l'aggregate.

Règle RIB : méthode privée qui simule le service REST de contrôle. Algorithme réel de la clé marocaine (24 chiffres, clé = 97 − (22 premiers chiffres mod 97)), pour que la simulation soit vérifiable. Unicité du RIB contrôlée sur la projection avant l'envoi de la commande.

Projection : `BeneficiaryEntity` mise à jour par `@EventHandler`. Requêtes `GetAllBeneficiariesQuery` et `GetBeneficiaryByIdQuery` via `QueryGateway`.

API :

- `POST /commands/beneficiaries`
- `GET /queries/beneficiaries`
- `GET /queries/beneficiaries/{id}`

## CQRS des virements

Commandes : `CreateTransferCommand`, `ExecuteTransferCommand`, `RejectTransferCommand`, `CancelTransferCommand`.

Événements : `TransferCreatedEvent`, `TransferExecutedEvent`, `TransferRejectedEvent`, `TransferCanceledEvent`.

Champs : id, beneficiaryId, rib source, montant, description, date (posée par le serveur), type `NORMAL` ou `INSTANTANE`, état.

Création, avant `apply` :

- montant strictement supérieur à 100 DH ;
- méthode privée `simulatedCoreBankingBalance` : stand-in de l'API de solde. Comptes de démo documentés, les autres RIB ont un solde 0 ;
- RIB source structurellement valide ;
- bénéficiaire connu (lecture du service bénéficiaires). Échec explicite si le service ne répond pas.

Transitions autorisées, testées sur l'aggregate :

- `PENDING` → `EXECUTED` | `REJECTED` | `CANCELED`
- `EXECUTED`, `REJECTED`, `CANCELED` sont terminaux

Un virement `INSTANTANE` reste créé en `PENDING`. Après commit de l'unité de travail, une policy envoie `ExecuteTransferCommand`. L'envoi est différé pour ne pas reprendre le verrou de l'aggregate.

## Données

| Store | Contenu |
| --- | --- |
| Axon Server | Journal d'événements, seule source d'écriture métier |
| Base du service bénéficiaires | Projection de lecture |
| Base du service virements | Projection de lecture |
| H2 | Tests et profil local |
| PostgreSQL 16 | Profil Docker, une base logique par service |

Les tests désactivent Axon Server (`axon.axonserver.enabled=false`) et utilisent l'event store JPA embarqué. Le scénario de démonstration utilise Axon Server. Les deux chemins sont du vrai event sourcing.

Les processeurs d'événements sont abonnés (subscribing) pour que la projection soit à jour quand la commande HTTP se termine. C'est un choix de déterminisme du POC, pas une file fictive.

## Passerelle et découverte

Noms Eureka : `beneficiaries-service`, `transfers-service`, `chatbot-service`, `gateway-service`.

Routes réactives, mode du cours (`lb://` + discovery) :

- `/BENEFICIARIES-SERVICE/**`
- `/TRANSFERS-SERVICE/**`
- `/CHATBOT-SERVICE/**`

`config-service` sur le port 9999, `discovery-service` sur 8761, gateway sur 8080. Les services importent `optional:configserver:`.

## MCP

Le chatbot est client MCP. Chaque service métier expose un serveur MCP dont les tools ne font qu'interroger le query side (liste, détail). Aucun tool de création ou de changement d'état. La clé OpenAI vient de l'environnement.

## Sécurité proposée

Alignée sur le cours, pas codée en dur dans les aggregates :

1. Keycloak, OAuth2 Authorization Code + PKCE pour le frontend, JWT access token.
2. Gateway et services sont resource servers : vérification de signature via la clé publique, contrôle des rôles (`CLIENT`).
3. Le chatbot ne reçoit pas de droit d'écriture.
4. Trafic inter-services limité au réseau Docker. Production : TLS à la passerelle et mTLS ou JWT propagé entre services.
5. Secrets uniquement en variables d'environnement.

Le détail répond à la question 9 du rapport. Une protection minimale (CORS restreint, actuator non public) sera ajoutée avec la passerelle.

## DevOps

`docker-compose` : Axon Server, PostgreSQL, config, discovery, services métier, gateway, chatbot, frontend.

GitHub Actions : `mvn verify`, puis build des images. Kubernetes reste décrit comme cible possible, non exigé pour faire tourner le POC.

## Diagramme de classes cible

Voir `docs/CLASS-DIAGRAM.md`.
