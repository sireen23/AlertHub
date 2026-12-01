# AlertHub – Microservices Alert Platform

## Overview

AlertHub is a full-stack, microservices-based platform designed to help project managers monitor software development activity, analyze developer workloads, and generate automated alerts based on configurable rules.

The platform processes task data from CSV files hosted on GitHub and provides a centralized management dashboard for configuring metrics, scheduling actions, analyzing developer activity, and triggering email and SMS notifications.

Originally developed as a collaborative final project during a 120-hour Microservices Bootcamp in 2026, the project was subsequently enhanced using AI-assisted development tools.

## Key Features

- **Data Ingestion:** Import and process software development task data from CSV files hosted on GitHub.
- **Custom Metrics:** Define label-based metrics, thresholds, and time windows.
- **Alert Management:** Configure alert conditions using AND/OR logic.
- **Scheduled Actions:** Schedule automated alerts or trigger them manually.
- **Notifications:** Queue and send email and SMS notifications through Kafka-based processing.
- **Developer Evaluation:** Analyze developer activity, task counts, and label occurrences.
- **Authentication and Authorization:** JWT-based authentication and role-based access control.
- **User Management:** Manage user accounts and role assignments.
- **Centralized Logging:** Collect and display structured events from selected microservices.
- **Management Dashboard:** Manage and monitor platform functionality through a React-based interface.

## My Contributions

### Original Bootcamp Project

- Developed the Evaluation microservice using Java and Spring Boot.
- Implemented REST APIs for developer activity analysis, task aggregation, and label-based reporting.
- Collaborated on backend development, microservice communication, and system integration.
- Participated in system design and architectural decisions.

### Portfolio Enhancements

- Used AI-assisted development tools to extend the project with a React and TypeScript management dashboard.
- Improved project configuration by externalizing sensitive credentials.
- Enhanced project documentation and repository organization.

## Technology Stack

| Category | Technologies |
| --- | --- |
| Frontend | React, TypeScript, Vite, CSS |
| Backend | Java, Spring Boot, REST APIs |
| API Gateway | Spring Cloud Gateway |
| Security | Spring Security, JWT, BCrypt |
| Messaging | Apache Kafka |
| Databases | MySQL, MongoDB |
| Caching | Redis |
| Notifications | SMTP, Twilio |
| Build Tools | Maven Wrapper, npm |
| Containerization | Docker, Docker Compose |
| Orchestration | Kubernetes, Minikube |
| API Documentation | Swagger / OpenAPI |
| Testing | JUnit, Mockito |
| Version Control | Git, GitHub |

## System Architecture

AlertHub consists of 11 independent microservices:

| Microservice | Responsibility |
| --- | --- |
| GatewayMS | API routing, authentication, and authorization |
| SecurityMS | User authentication and JWT generation |
| UserMS | User accounts and role management |
| LoaderMS | CSV data ingestion, persistence, and caching |
| MetricMS | Metric and threshold management |
| ActionMS | Alert configuration and scheduling |
| ProcessorMS | Rule evaluation and notification processing |
| EvaluationMS | Developer activity analysis and reporting |
| EmailMS | Email notification delivery |
| SmsMS | SMS notification delivery |
| LoggerMS | Centralized event logging |

The services communicate through REST APIs and Apache Kafka, supporting modularity, asynchronous processing, and separation of responsibilities.

## Getting Started

### Backend

The repository includes Docker Compose and Kubernetes configurations for running the backend services.

- [Docker deployment guide](Deployment/Docker/README.md)
- [Kubernetes deployment guide](Deployment/Kubernetes/README.md)

Configure the required environment variables using the provided `.env.example` file. Keep actual credentials private.

### Frontend

Navigate to the frontend directory:

```bash
cd src/frontend
npm ci
npm run dev
```

Open the application at:

http://localhost:5173

The frontend requires the backend services to be running.

For additional information, see the [Frontend documentation](src/frontend/README.md).

## Project Background

This project demonstrates practical experience with distributed systems, microservices architecture, REST API development, asynchronous communication, database integration, and containerized deployment.

It is presented as an educational and portfolio project. Additional security hardening and deployment validation would be required before production use.
