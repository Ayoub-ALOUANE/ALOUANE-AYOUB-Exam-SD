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

Bénéficiaires : implémenté et couvert par des tests automatisés. Les autres modules ne sont pas encore codés.

## Tests effectués

- `RibChecksumTest`
- `BeneficiaryAggregateTest` (création, RIB invalide, nom vide)
- `BeneficiaryHttpIT` (création HTTP puis lecture via le query side)

## Reste à faire

1. `transfers-service` (montant > 100 DH, solde simulé, transitions d'état).
2. Branchement Axon Server.
3. `discovery-service`, `gateway-service`, `config-service`.
4. `chatbot-service` MCP, lecture seule.
5. Frontend.
6. Docker Compose et GitHub Actions.
7. Sécurité (conception Keycloak/JWT + protection minimale de la passerelle).
8. Rapport PDF et captures.

## Prochaine étape

Implémenter l'aggregate des virements et ses tests de transitions.
