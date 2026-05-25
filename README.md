# WASHONLINE
**Application de monitoring de flux temps réel** — 2024

## Stack
- **Backend** : Spring Boot 3.3 / PostgreSQL / WebSocket
- **Frontend** : React + Recharts + Vite
- **CI/CD** : GitLab CI avec couverture tests > 85% (JaCoCo)
- **Infra** : Docker + Docker Compose

## Lancer avec Docker

```bash
docker compose up --build
# Frontend → http://localhost:3000
# Backend  → http://localhost:8080
# API docs → http://localhost:8080/swagger-ui.html
```

## Lancer en dev (sans Docker)

### Backend
```bash
# Avoir PostgreSQL qui tourne sur le port 5432
cd backend
mvn spring-boot:run
```

### Frontend
```bash
cd frontend
npm install
npm run dev
# → http://localhost:3000
```

## Tests

```bash
cd backend
mvn test                    # Lance les tests
mvn jacoco:report           # Génère le rapport de couverture
# Rapport → backend/target/site/jacoco/index.html
```

## API Endpoints

| Méthode | Route | Description |
|---------|-------|-------------|
| GET | `/api/flux` | 50 derniers flux |
| GET | `/api/flux/recent?minutes=60` | Flux des N dernières minutes |
| GET | `/api/flux/stats` | Statistiques globales |
| POST | `/api/flux` | Créer un flux manuellement |
| GET | `/api/flux/health` | Santé de l'API |
| WS | `/ws/flux` | WebSocket temps réel |

## Architecture

```
washonline/
├── backend/                    ← Spring Boot
│   ├── src/main/java/com/washonline/
│   │   ├── controller/         ← REST API
│   │   ├── service/            ← Logique métier + simulation
│   │   ├── repository/         ← JPA / PostgreSQL
│   │   ├── model/              ← Entités
│   │   ├── websocket/          ← Broadcast temps réel
│   │   └── config/             ← WebSocket config
│   └── src/test/               ← Tests unitaires (> 85% coverage)
├── frontend/                   ← React + Recharts
│   └── src/
│       ├── pages/Dashboard.jsx ← Dashboard principal
│       ├── hooks/useFluxWebSocket.js
│       └── services/api.js
├── .gitlab-ci.yml              ← Pipeline CI/CD
└── docker-compose.yml
```
