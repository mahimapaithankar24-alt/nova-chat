# Nova Chat

An AI chat assistant built with **Spring Boot + Spring AI** on the backend and **React + TypeScript** on the frontend.
Pick a persona, chat with streamed replies, ground answers in your own documents, and export any conversation to Markdown.

## Features

- **Personas.** Start a chat as a General assistant, Code helper, Patient tutor or Straight-to-the-point bot, and add your own extra instructions. You can switch persona mid-chat.
- **Streaming replies** over Server-Sent Events, with a Stop button.
- **Memory that survives restarts.** Each turn sends the last 20 messages from the database, not an in-memory store.
- **Ask your documents (RAG).** Upload PDF, DOCX, TXT, MD, CSV or HTML. Text is extracted with Apache Tika, chunked, embedded with Gemini and stored in pgvector. Turn **Docs on** in a chat to answer from them. Searches only ever look at *your* documents.
- **Auto titles.** A chat is named from your first message.
- **Markdown export** of any conversation.
- **JWT auth** with access and refresh tokens, and a per-user sliding-window rate limit (`429` + `Retry-After`).
- Light and dark mode.

## Tech stack

| Layer | Technology |
|-------|-----------|
| Backend | Java 17, Spring Boot 3.4.3, Spring AI 1.0.0-M5 |
| AI | Google Gemini free tier via its OpenAI-compatible API (`gemini-flash-latest` for chat, `gemini-embedding-001` for document search) |
| Database | PostgreSQL 16 + pgvector, Flyway migrations |
| Auth | Spring Security, JWT (jjwt 0.12.6) |
| Frontend | React 18, TypeScript, Vite 6, Tailwind CSS 4, React Router 7 |
| API docs | SpringDoc OpenAPI (Swagger UI) |
| Infra | Docker, Docker Compose |

## Run it locally

Prerequisites: Java 17+, Node 18+, Docker, and a free Gemini API key.

### Get a free Gemini key

1. Go to https://aistudio.google.com and sign in with your Google account.
2. Open **Get API key** (https://aistudio.google.com/apikey) and click **Create API key**. Accept the terms if asked; no credit card is needed.
3. Copy the key into `GEMINI_API_KEY` in your `.env` file. Never commit `.env`.

The free tier has per-minute and per-day limits. If you hit them, wait a bit, or set `GEMINI_CHAT_MODEL` to a lighter model such as `gemini-flash-lite-latest`. On the free tier Google may use your prompts to improve its products, so don't upload anything private.

### Start it

```bash
cp .env.example .env            # then put your GEMINI_API_KEY and a JWT_SECRET in .env
docker compose -f docker-compose.dev.yml up -d   # starts Postgres with pgvector

# backend (http://localhost:8080)
set -a; source .env; set +a
./mvnw spring-boot:run

# frontend (http://localhost:5173), in another terminal
cd frontend
npm install
npm run dev
```

### Or everything in Docker

```bash
cp .env.example .env   # fill in GEMINI_API_KEY and JWT_SECRET
docker compose up --build
```

Then open http://localhost:8080. The app container serves both the API and the built UI.


## API

Swagger UI: http://localhost:8080/swagger-ui.html

| Endpoint | Method | What it does |
|----------|--------|--------------|
| `/api/auth/register`, `/api/auth/login` | POST | Create an account / sign in, returns tokens |
| `/api/auth/refresh` | POST | New tokens from a refresh token |
| `/api/auth/me` | GET | Current user |
| `/api/personas` | GET | Built-in personas |
| `/api/conversations` | GET / POST | List / create chats (`persona`, `customInstructions`, `useDocuments`) |
| `/api/conversations/{id}` | GET / PATCH / DELETE | Read, change or delete a chat |
| `/api/conversations/{id}/export` | GET | Download the chat as Markdown |
| `/api/chat/{id}/messages` | GET | Message history |
| `/api/chat/{id}` | POST | Send a message, wait for the full answer |
| `/api/chat/{id}/stream` | POST | Send a message, stream the answer (SSE events `delta`, `done`, `error`) |
| `/api/documents` | GET / POST | List / upload documents (multipart `file`) |
| `/api/documents/{id}` | DELETE | Delete a document and its vectors |

## Project layout

```
nova-chat/
├── src/main/java/com/novachat/
│   ├── config/        Security, CORS, rate limiting, OpenAPI, Spring AI
│   ├── controller/    REST endpoints
│   ├── dto/           Request and response records
│   ├── entity/        JPA entities and the Persona enum
│   ├── exception/     Error types and the global handler
│   ├── repository/    Spring Data repositories
│   ├── security/      JWT service, auth filter, user details
│   └── service/       Chat, conversations, documents, indexing, export
├── src/main/resources/db/migration/   Flyway SQL
├── frontend/src/
│   ├── api/           Axios client (token refresh) and the SSE stream reader
│   ├── components/    Sidebar, chat window, composer, persona picker
│   ├── context/       Auth and theme
│   └── pages/         Sign in / register, chat, documents
├── Dockerfile               Builds UI + API into one image
├── docker-compose.yml       App + database
└── docker-compose.dev.yml   Database only
```

## Tests

```bash
./mvnw test
```
