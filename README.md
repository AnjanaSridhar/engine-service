# engine-service

## Introduction

* This project implements a simple "round-up" feature for Starling customers.
* All outgoing card transactions in a **given week** (or optional date range) are rounded up individually to the next whole pound, and the per transaction round‑ups are summed.
* The total round‑up amount is then transferred into a Starling savings goal using the public Sandbox APIs.

### Rounding rule

* Amounts are handled in **minor units**.
* For each outgoing transaction:
  * The service computes the next multiple of 100 minor units (next whole pound),
  * Then subtracts the original amount to get the round‑up for that transaction.
* Example: transactions of £4.35 (435), £5.20 (520), and £0.87 (87) minor units produce:
  * 500 − 435 = 65
  * 600 − 520 = 80
  * 100 − 87 = 13
  * Total round‑up: 65 + 80 + 13 = 158 minor units (£1.58).

Currently, only transactions with direction `OUT` are considered. Incoming transactions are ignored.

## Steps to run

## Prerequisites

* Java 21
* Access to the Starling Sandbox and a personal access token

## Configuration

The application expects the following properties (for example in `application.yml` or `application.properties`):

* `service.engine.api.url` – Base URL of the Starling Sandbox API, e.g. `https://api-sandbox.starlingbank.com`.
* `service.engine.api.version` – API version path segment, e.g. `v2`.
* `service.engine.token.access` – OAuth access token used for Bearer authentication against the Sandbox API.

These properties are injected into the API client classes and into the low‑level HTTP caller.

## Build
```
./gradlew clean build
```

## Test
```
./gradlew test
```

## Running locally
```
./gradlew bootRun
```

## Open questions / assumptions

* If there are no savings goals, the caller must currently create one and pass its UID to `/round-up/execute`.
* Only the transaction `direction` is used to detect spending; categories are not inspected. In a production system, you might want to exclude internal transfers or other non‑spend categories explicitly.