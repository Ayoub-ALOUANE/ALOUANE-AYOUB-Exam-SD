# ALOUANE Ayoub — Examen Systèmes distribués agentiques

POC de gestion des bénéficiaires et des virements.

Architecture : microservices Spring Boot, CQRS et Event Sourcing avec Axon, Eureka, Spring Cloud Gateway réactif, Spring Cloud Config, assistant MCP, interface React.

Le détail d'avancement est dans `PROJECT_PROGRESS.md`. L'architecture est dans `docs/ARCHITECTURE.md`.

```bash
mvn verify
```

La clé OpenAI ne doit pas être commitée. La fournir via `OPENAI_API_KEY` (voir `.env.example`) au moment du chatbot.

## Démarrage

```bash
mvn verify
cd frontend && npm install && npm run build
docker compose config
docker compose up --build
```

## URLs locales

- Frontend : http://localhost:5173
- Gateway : http://localhost:8080
- Eureka : http://localhost:8761
- Config : http://localhost:9999
- Axon Server : http://localhost:8024
