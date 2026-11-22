# Telecom Billing Management System

A microservices-based Telecom Billing Management System built using Java 21 and Spring Boot.

## Architecture

The application follows a microservices architecture, with independent services communicating through REST APIs and asynchronous Kafka events.

## Microservices

| Service | Responsibility |
|---|---|
| API Gateway | Routes external API requests |
| Service Registry | Service discovery using Eureka |
| Customer Service | Customer management |
| Plan Service | Telecom plan management |
| Subscription Service | Customer subscriptions |
| Usage Service | Records usage and publishes events |
| Billing Service | Usage aggregation and bill generation |
| Invoice Service | Invoice generation and PDF downloads |

## Technology Stack

- Java 21
- Spring Boot
- Spring Cloud Gateway
- Netflix Eureka
- OpenFeign
- Spring Data JPA
- MySQL
- Redis
- Apache Kafka
- Transactional Outbox Pattern
- Kafka Retry and Dead Letter Queue
- PDFBox
- Maven
- Git

## Implemented Features

- Customer and plan management
- Subscription management
- Usage tracking
- Redis caching
- Service discovery and API Gateway
- Inter-service communication using OpenFeign
- Asynchronous usage processing with Kafka
- Duplicate event protection
- Kafka retry and Dead Letter Queue
- Transactional Outbox Pattern
- Monthly usage aggregation
- Bill generation with excess usage charges and tax
- Invoice generation and PDF download

## Project Status

Core microservices and billing workflows have been implemented and tested locally.

Upcoming improvements:
- API idempotency
- Circuit breaker and resilience
- CI/CD using GitHub Actions
- Docker and Kubernetes deployment
- AWS deployment
