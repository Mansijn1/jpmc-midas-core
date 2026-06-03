# Midas
Project repo for the JPMC Advanced Software Engineering Forage program
# J.P. Morgan Chase & Co. - Software Engineering Job Simulation (Midas Core)

This repository contains my practical backend implementation developed during the **J.P. Morgan Chase & Co. Software Engineering Job Simulation** on Forage. Building on top of the provided starter template, I successfully implemented core features for the **Midas Core** banking microservice prototype.

## 🛠️ Core Practical Implementations Achieved

### 🚀 Real-Time Transaction Ingestion (Apache Kafka)
* Configured an embedded Kafka broker topology.
* Implemented a robust Kafka Consumer Listener component to dynamically ingest live transactions from the `trader-updates` topic.

### 💾 Data Persistence Layer (JPA & H2)
* Extended the system's database schema to safely persist user records.
* Integrated Spring Data JPA and mapped the entity architecture to dynamically update and manage user account balances inside an in-memory H2 database.

### 🛡️ Service-to-Service Integration & Incentives API
* Established tight programmatic coupling between internal modules using Spring's `RestTemplate`.
* Integrated an external Incentive API to process operational rewards based on incoming transaction payload metrics, implementing safe fallback error handling.

### 🌐 REST API Controller Exposure
* Developed and exposed a custom REST Controller operating on a dedicated port (`33400`).
* Built a production-grade `GET /balance` endpoint accepting explicit `userId` request parameters and returning clean, serialized JSON balance structures.