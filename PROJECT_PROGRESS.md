# Suivi du projet — Examen Systèmes distribués agentiques

Repository : `ALOUANE-AYOUB-Exam-SD`

## Compris

- Supports du module lus : Docker, Spring Cloud, JMS/Kafka, CQRS/Event Sourcing/Axon, sécurité JWT/OAuth2/Keycloak, notes Kafka Streams et chatbot Spring AI.
- Énoncé lu intégralement. Le broker imposé est Axon Server, pas Kafka.
- La clé OpenAI reste hors dépôt (`cleOpenAI.txt` n'est pas dans ce repository). Elle sera lue uniquement via `OPENAI_API_KEY`.

## Décisions figées

- Java 17 (JDK installé), Spring Boot 3.5.16, Spring Cloud 2025.0.3, Axon 4.13.2, Spring AI 1.1.8.
- Spring Boot 4 et Axon 5 preview sont écartés : risque Jackson / API non stabilisée.
- H2 pour les tests et le démarrage local. PostgreSQL 16 dans Docker.
- Axon Server comme event store et bus dès l'intégration Docker. Les tests utilisent l'event store embarqué pour rester exécutables sans broker.
- Frontend React (autorisé par l'énoncé).

## Fait

- Analyse de l'énoncé et architecture cible (`docs/ARCHITECTURE.md`).
- Parent Maven multi-modules.
- `beneficiaries-service` : aggregate, validation RIB (clé marocaine simulée), projection JPA, API commande/requête, tests.

## Statut

Bénéficiaires, virements, passerelle, découverte, configuration et assistant sont implémentés. Le frontend React et Docker Compose sont ajoutés.

## Tests effectués

- `RibChecksumTest`
- `BeneficiaryAggregateTest` (création, RIB invalide, nom vide)
- `BeneficiaryHttpIT` (création HTTP puis lecture via le query side)
- Tests HTTP des virements et transitions
- Tests contextuels Eureka, Config, Gateway et Chatbot
- Build React/Vite réussi
- Docker Compose validé avec `docker compose config`

## Reste à faire

1. Validation Docker runtime complète (images, démarrage Axon/PostgreSQL).
2. GitHub Actions.
3. Sécurité Keycloak/JWT réelle.
4. Rapport PDF et captures.
5. Authentification OAuth2/PKCE dans le frontend.

## Prochaine étape

Valider les conteneurs démarrés, puis finaliser le rapport PDF.
