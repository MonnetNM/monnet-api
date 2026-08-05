# monnet-api

Backend API for MonnetNM. It does two things:

1. Ingests network traffic: a Go "wiretapper" agent POSTs captured traffic
   records here, which get stored in Postgres.
2. Exposes that traffic to an AI agent over MCP: a [Koog](https://docs.koog.ai/)
   agent connects over SSE and calls tools to query the stored traffic.

Postgres, the wiretapper, and the agent are all separate processes, this app
is just the API sitting between them.

## Stack

Kotlin + Spring Boot 4 (WebMVC, Data JPA, Flyway, Spring Security), Postgres,
[Spring AI's MCP server](https://docs.spring.io/spring-ai/reference/api/mcp/mcp-overview.html).

## Running it locally

```bash
./gradlew bootRun
```

No setup needed, a local Postgres container is started/stopped automatically
(see `compose.yaml`) via Spring Boot's Docker Compose support. The app logs a
warning and generates throwaway dev credentials for anything you haven't
configured (JWT signing key, JWT client id/secret, wiretapper API key), check
the startup logs if you need them for local testing.

Run the tests with:

```bash
./gradlew test
```

## Configuration

Everything is env-var driven:

| Env var                                             | Purpose                                                                                                                             |
|-----------------------------------------------------|-------------------------------------------------------------------------------------------------------------------------------------|
| `SPRING_DATASOURCE_URL` / `_USERNAME` / `_PASSWORD` | Postgres connection. Works with any Postgres instance. Leave unset locally to use the auto-managed Docker Compose Postgres instead. |
| `MONNET_INGEST_API_KEY`                             | Shared secret the wiretapper sends as `X-API-Key` on `/api/v1/traffic/**`.                                                          |
| `JWT_SECRET`                                        | Signing key for MCP auth tokens.                                                                                                    |
| `JWT_CLIENT_ID` / `JWT_CLIENT_SECRET`               | Credentials the Koog agent exchanges for a token at `/api/v1/auth/token`.                                                           |
| `JWT_ISSUER` / `JWT_EXPIRATION`                     | Optional: token issuer name and lifetime (default `PT1H`).                                                                          |

## API

### Wiretapper -> API

```
POST /api/v1/traffic/ingest
Header: X-API-Key: <MONNET_INGEST_API_KEY>
```

Body is a batch of captured flows:

```json
{
  "records": [
    {
      "capturedAt": "2026-08-05T18:00:00Z",
      "protocol": "tcp",
      "sourceIp": "10.0.0.5",
      "sourcePort": 443,
      "destinationIp": "142.250.72.14",
      "destinationPort": 51000,
      "byteCount": 1500,
      "packetCount": 2,
      "agentHostname": "wiretap-01"
    }
  ]
}
```

### Agent -> API (MCP)

1. Get a token:

   ```
   POST /api/v1/auth/token
   { "clientId": "...", "clientSecret": "..." }
   ```

2. Connect the Koog agent over SSE using that token as a Bearer credential:

   ```kotlin
   McpToolRegistryProvider.defaultSseTransport("http://<host>:8080")
   ```

   (Koog opens `GET /sse` for the event stream, then POSTs JSON-RPC calls to
   the session endpoint it's given.)

Available tools: `recentTraffic`, `trafficBySourceIp`, `trafficSince`,
`trafficSummaryByProtocol`.

### Health

```
GET /actuator/health
```

## Deploying

```bash
docker build -t monnet-api .
docker run -d -p 8080:8080 --env-file .env monnet-api
```

The image is a plain Spring Boot jar on a JRE base. No Postgres bundled, no
Docker Compose dependency (that's dev-only tooling and isn't in the image).
Point it at any Postgres via the env vars above.
