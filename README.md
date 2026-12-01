# AlertHub – Microservices Alert Platform

AlertHub is a microservices-based platform designed to help project managers monitor software development activity, analyze developer workloads, and receive automated alerts via email and SMS.

The system was designed to process task data from multiple project management platforms, including GitHub, Jira, and ClickUp.

Developed as a collaborative final project during a 120-hour Microservices Bootcamp in 2026.

## Key Features

- Data collection and processing from multiple task management platforms.
- Customizable metrics, thresholds, and alert conditions.
- Automated and manually triggered alerts.
- Email and SMS notifications.
- Developer activity analysis and reporting.
- User management and role-based access control.
- Centralized system logging.
- Web-based management dashboard.

## My Contributions

- Developed the Evaluation microservice using Java and Spring Boot, implementing REST APIs for developer activity analysis, task aggregation, and performance reporting.
- Contributed to frontend development and user interface implementation using AI-assisted development tools.
- Collaborated on backend development, microservice communication, and system integration.
- Participated in system design and architectural decisions.
- Improved security and deployment configurations by externalizing sensitive credentials.

## Technology Stack

| Category          | Technologies                 |
| ----------------- | ---------------------------- |
| Backend           | Java, Spring Boot, REST APIs |
| Messaging         | Apache Kafka                 |
| Databases         | MySQL, MongoDB               |
| Build Tool        | Maven                        |
| Containerization  | Docker                       |
| Orchestration     | Kubernetes, Minikube         |
| API Documentation | Swagger / OpenAPI            |
| Development Tools | Git, GitHub, Postman         |

## System Architecture

The platform follows a distributed microservices architecture, with independent services responsible for:

- Data ingestion
- Metric management
- Action management and scheduling
- Alert processing
- Developer evaluation
- Authentication and authorization
- User management
- Email notifications
- SMS notifications
- Centralized logging

Services communicate through REST APIs and Apache Kafka, supporting modularity and separation of responsibilities.

## Deployment

The repository includes Docker and Kubernetes deployment configurations.

- [Docker documentation](Deployment/Docker/README.md)
- [Kubernetes documentation](Deployment/Kubernetes/README.md)

## Project Background

This project was developed collaboratively as part of a professional microservices bootcamp, focusing on distributed systems, backend engineering, asynchronous communication, and containerized deployment.
