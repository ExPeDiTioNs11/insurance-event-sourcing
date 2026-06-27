# Insurance Event-Sourcing Service

A small but complete **event-sourced** backend for health-insurance policies and
claims, built with **Kotlin (coroutines)**, **Spring Boot 3**, **Spring for
GraphQL** and **Spring Data JPA**. It demonstrates **event sourcing** and
**CQRS** end to end: state is never stored directly — it is derived from an
append-only log of domain events.

> Domain inspired by travel/nomad health insurance (policies, claims, coverage),
> which is a natural fit for event sourcing: every coverage change and claim
> decision is an auditable fact you never want to lose or overwrite.

## Core ideas

| Concept            | Where it lives                                         |
|--------------------|--------------------------------------------------------|
| **Events**         | `domain/DomainEvent.kt` — the only source of truth     |
| **Aggregate**      | `domain/PolicyAggregate.kt` — rehydrated from events   |
| **Event store**    | `eventstore/` — append-only, events stored as JSON     |
| **Commands (write)** | `command/` — validate against state, then append events |
| **Read models**    | `readmodel/` — query-optimized projections             |
| **Queries (read)** | `query/` — served only from projections                |
| **GraphQL API**    | `api/` + `resources/graphql/schema.graphqls`           |

### Write side (Command)
A command (e.g. `SubmitClaim`) is handled by:
1. **rehydrating** the `PolicyAggregate` from its event stream,
2. **validating** the command against the current state (e.g. a claim cannot
   exceed the remaining coverage),
3. **appending** the resulting event(s) to the append-only store,
4. **projecting** those events into the read models.

All four steps run inside a single transaction.

### Read side (Query)
Queries never touch the event log; they read the projected `policy_view` /
`claim_view` tables. The one exception is `policyEvents`, which deliberately
exposes the raw audit trail — the whole point of event sourcing.

### Coroutines
JPA is blocking, so command handling is dispatched onto `Dispatchers.IO`
(`PolicyCommandService`), letting the GraphQL controller stay non-blocking with
`suspend` mutations.

## Run it

Requires **JDK 17+**.

```bash
./gradlew bootRun
```

Then open **http://localhost:8080/graphiql** — a demo policy + claim are seeded
on startup.

H2 console (local dev DB): **http://localhost:8080/h2-console**
(JDBC URL `jdbc:h2:mem:insurance`, user `sa`, empty password).

### Run against PostgreSQL
```bash
./gradlew bootRun --args='--spring.profiles.active=postgres'
```
Configure `DB_URL`, `DB_USER`, `DB_PASSWORD` as needed (see
`application-postgres.yml`).

### Tests
```bash
./gradlew test
```

## Example GraphQL session

```graphql
# 1. Buy a policy
mutation {
  purchasePolicy(input: {
    holderName: "Ada Nomad",
    plan: "Global Health Premium",
    monthlyPremium: 89.0,
    coverageLimit: 50000.0
  }) { id remainingCoverage status }
}

# 2. Submit a claim (use the policy id from step 1)
mutation {
  submitClaim(input: {
    policyId: "<POLICY_ID>",
    amount: 1200.0,
    description: "Emergency dental treatment"
  }) { id status }
}

# 3. Approve it (use the claim id from step 2)
mutation {
  approveClaim(claimId: "<CLAIM_ID>", approvedAmount: 1200.0) {
    id status approvedAmount
  }
}

# 4. Read the policy — coverage now reflects the approved claim
query {
  policy(id: "<POLICY_ID>") {
    holderName coverageLimit totalClaimed remainingCoverage
    claims { id amount status }
  }
}

# 5. Inspect the append-only event stream behind it all
query {
  policyEvents(policyId: "<POLICY_ID>") { sequence type payload occurredAt }
}
```

## Tech stack
Kotlin · Coroutines · Spring Boot 3 · Spring for GraphQL · Spring Data JPA ·
H2 (local) / PostgreSQL (prod) · Event Sourcing · CQRS
