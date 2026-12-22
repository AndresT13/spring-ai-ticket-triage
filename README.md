# Spring AI · Local ticket triage

Classify a short support request with Spring AI and Ollama. A local HTTP endpoint returns a category and priority for human review. It never updates a real ticket.

## Run locally

Use Java 21, Maven 3.9+ and a running Ollama server on port 11434.

```sh
ollama pull llama3.2
mvn spring-boot:run
```

In another terminal, try this synthetic ticket.

```sh
curl -sS http://127.0.0.1:8080/api/tickets/triage \
  -H 'Content-Type: application/json' \
  -d '{"text":"No puedo iniciar sesión y todo el equipo está bloqueado."}'
```

One possible result is `{"category":"ACCESS","priority":"HIGH"}`. Model output can vary. Set `OLLAMA_MODEL` to another locally installed model if needed.

| HTTP | Meaning |
| --- | --- |
| 200 | Category ACCESS, BILLING, INCIDENT or OTHER and priority HIGH, MEDIUM or LOW |
| 400 | Missing, blank or oversized input (maximum 2,000 characters) |
| 502 | Model unavailable or invalid structured response |

## Tests

Run `mvn clean verify`. MockMvc tests use a stand-in classifier and require no model download. Use the curl example for a real inference check.

[Aggregate synthetic classifications with Spring Batch](https://github.com/AndresT13/spring-batch-ticket-report)
