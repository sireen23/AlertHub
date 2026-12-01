# AlertHub

AlertHub is a full-stack alerting platform that turns software project activity into email and SMS alerts. It imports labeled task records from GitHub, checks configurable thresholds, and provides a React dashboard for managing rules and exploring developer activity.

The original team built AlertHub as its final project during a 120-hour microservices bootcamp in 2026.

## Key features

- **Task ingestion** imports GitHub-hosted CSV records through scheduled scans or an on-demand scan.
- **Configurable alerts** combine label counts, time windows, and thresholds into rules that can run on a schedule or be triggered manually.
- **Email and SMS notifications** use Kafka to queue delivery requests. The dashboard exposes processing and delivery logs.
- **Developer reports** show task totals, counts by label, and the developer with the most records for a selected label.
- **User and role management** supports sign-in, account management, and JWT-based access through the gateway.

## My contributions

- Developed **EvaluationMS** in Java and Spring Boot. I built reporting endpoints that apply predefined label and time-window criteria to task data, return developer-level metrics to the dashboard, and publish results for email delivery.
- Contributed to the **React and TypeScript frontend**, including development of the user interface.
- Collaborated with the team on developing and integrating services across the microservices architecture. I participated in technical discussions and system design.
- Improved deployment security by moving credentials out of source and into environment variables and externally provisioned Kubernetes Secrets.

## Technology stack

![Java 26](https://img.shields.io/badge/Java-26-E76F00)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-6DB33F?logo=springboot&logoColor=white)
![React](https://img.shields.io/badge/React-20232A?logo=react&logoColor=61DAFB)
![TypeScript](https://img.shields.io/badge/TypeScript-3178C6?logo=typescript&logoColor=white)
![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-231F20?logo=apachekafka&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-4479A1?logo=mysql&logoColor=white)
![MongoDB](https://img.shields.io/badge/MongoDB-00684A?logo=mongodb&logoColor=white)
![Redis](https://img.shields.io/badge/Redis-A41E11?logo=redis&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-2496ED?logo=docker&logoColor=white)
![Kubernetes](https://img.shields.io/badge/Kubernetes-326CE5?logo=kubernetes&logoColor=white)

Maven builds the backend services, Spring Cloud Gateway routes REST requests, and Vite serves the frontend in development. EmailMS uses SMTP and SmsMS uses Twilio.

## System architecture

The diagram follows the main request, alert, and notification paths.

```mermaid
flowchart TD
    ui["React dashboard"] --> gateway["GatewayMS"]
    gateway --> security["SecurityMS"]
    security --> users["UserMS"]
    gateway --> actions["ActionMS"]
    gateway --> evaluation["EvaluationMS"]

    loader["LoaderMS"] -->|Fetch CSV files| github["GitHub"]
    actions --> actionTopic["Kafka actionTopic"]
    actionTopic --> processor["ProcessorMS"]
    processor -->|Read task records| loader
    processor -->|Read metric definitions| metrics["MetricMS"]
    evaluation -->|Read task records| loader

    processor --> emailTopic["Kafka emailTopic"]
    processor --> smsTopic["Kafka smsTopic"]
    evaluation --> emailTopic
    emailTopic --> email["EmailMS"]
    smsTopic --> sms["SmsMS"]
    email --> smtp["SMTP server"]
    sms --> twilio["Twilio"]

    processor -.-> logger["LoggerMS"]
    email -.-> logger
    sms -.-> logger
```

### Microservices

| Service | Responsibility |
| --- | --- |
| [GatewayMS](src/Backend/GatewayMS) | Routes API requests and checks JWTs and permissions at the gateway. |
| [SecurityMS](src/Backend/SecurityMS) | Handles sign-in and registration requests, works with UserMS, and issues JWTs. |
| [UserMS](src/Backend/UserMS) | Manages accounts and roles in MySQL. |
| [LoaderMS](src/Backend/LoaderMS) | Imports task records from GitHub CSV files, stores them in MySQL, and caches reads with Redis. |
| [MetricMS](src/Backend/MetricMS) | Manages metric definitions, including labels, count thresholds, and time windows. |
| [ActionMS](src/Backend/ActionMS) | Stores alert actions and publishes scheduled or manually triggered actions to Kafka. |
| [ProcessorMS](src/Backend/ProcessorMS) | Checks action conditions against task records and metric definitions, then queues matching notifications. |
| [EvaluationMS](src/Backend/EvaluationMS) | Reports developer activity by label and time window, returns results to the dashboard, and queues email reports. |
| [EmailMS](src/Backend/EmailMS) | Consumes email requests from Kafka and sends messages over SMTP. |
| [SmsMS](src/Backend/SmsMS) | Consumes SMS requests from Kafka and sends messages through Twilio. |
| [LoggerMS](src/Backend/LoggerMS) | Stores and serves service logs in MongoDB. |

## Alert and notification workflow

1. **Import data.** LoaderMS reads GitHub CSV files and makes task records available to other services.
2. **Trigger an action.** ActionMS sends the selected action to Kafka's `actionTopic` when a schedule is due or a user triggers it.
3. **Check the rules.** ProcessorMS counts records with the configured label within each metric's time window. A condition passes when every metric in at least one rule group meets its threshold.
4. **Deliver and log.** ProcessorMS publishes a matching action to `emailTopic` or `smsTopic`. EmailMS or SmsMS handles delivery and reports the outcome to LoggerMS.

For on-demand reporting, EvaluationMS reads the same task records, returns aggregates to the dashboard, and queues a copy of the results for the signed-in user's email address.

## Local setup

1. **Supply local configuration.** Use [`.env.example`](.env.example) as the template for your own values. The deployment guides cover administrator bootstrap and external credentials.
2. **Start the backend.** Follow the [Docker Compose guide](Deployment/Docker/README.md) with JDK 26, Maven, and Docker Compose. For Minikube, follow the [Kubernetes guide](Deployment/Kubernetes/README.md) to build and load images and provision the Kubernetes Secret.
3. **Start the frontend.** With the backend running and Node.js 22.12 or newer available, run the following from the repository root.

   ```sh
   cd src/frontend
   npm ci
   npm run dev
   ```

Vite proxies `/api` requests to GatewayMS on port `1007` by default.

## Acknowledgments

Thank you to the original AlertHub team for building and integrating the platform together. Individual authorship is recorded in the [repository's contributor history](https://github.com/sireen23/AlertHub/graphs/contributors).
