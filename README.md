🛡️ SilentSignals — Panic Alert & Silent SOS API

SilentSignals is a robust, real-time emergency response system designed to provide a "silent bridge" between individuals in danger and their trusted contacts. When a user triggers an SOS, the system orchestrates a multi-channel alerting flow to ensure help is on the way, even if internet connections are unstable.
🚀 Key Features

    Silent Panic Trigger: Instant SOS activation with one click.

    Real-Time WebSocket Alerts: Sub-second delivery of alerts to online contacts using STOMP.

    Intelligent Fallback (Failover): If no contact "acknowledges" the alert within 3 minutes, the system automatically escalates to Email/SMS via Quartz Scheduler.

    Live Location Tracking: Continuous location updates streamed to helpers over WebSockets.

    Audit & History: Comprehensive logging of every SOS event, including status changes (Active -> Acknowledged -> Resolved).

    Inactivity Protection: Auto-SOS trigger if the user becomes unresponsive for a set duration.

🛠️ Tech Stack

    Java 21 & Spring Boot 4.0.1 (Latest Framework ecosystem)

    Spring Security & JWT: Secure role-based access (USER, CONTACT).

    PostgreSQL: Persistent storage for user data, trusted contacts, and SOS history.

    Redis: High-speed session management for active SOS signals with TTL.

    WebSockets (STOMP): Real-time, full-duplex communication.

    Quartz Scheduler: Precision background task scheduling for fallback logic.

    Lombok & SLF4J: Clean code and structured logging.

🏗️ System Architecture

The system follows a "Dual-Store" strategy:

    Redis (Ephemeral): Manages active SOS sessions. If a session expires in Redis without acknowledgment, the fallback mechanism is triggered.

    PostgreSQL (Persistent): Stores the source of truth for historical audits and user relationships.

📡 API Endpoints
SOS Management
Method	Endpoint	Description
POST	/api/sos/trigger	Triggers a new SOS signal.
POST	/api/sos/acknowledge/{victimId}	Contact accepts the help request.
POST	/api/sos/safe	Victim marks themselves as safe (Ends session).
GET	/api/sos/history	Retrieves personal SOS history logs.
Location & Tracking
Method	Endpoint	Description
PATCH	/api/sos/location	Updates live coordinates during an active SOS.
📧 Notification Flow Logic

    Trigger: User sends SOS -> Redis session created -> WebSockets notify online contacts.

    Acknowledgment: A contact "claims" the SOS -> Other contacts are notified that "Help is on the way" -> Fallback is cancelled.

    Fallback (3 min): If no one claims the SOS -> Quartz triggers EmailService -> All contacts receive urgent emails with the victim's last known location.

⚙️ Setup & Installation

    Clone the repo:
    Bash

    git clone https://github.com/ramil-astanli/SilentSignals-API.git

    Configure PostgreSQL & Redis:
    Update src/main/resources/application.properties with your database credentials.

    Enable Async & Scheduling:
    Ensure @EnableAsync and @EnableScheduling are active in your main class.

    Run with Maven:
    Bash

    mvn spring-boot:run

🛡️ Security

The project uses JWT (JSON Web Tokens) for stateless authentication.

    User Role: Can manage contacts and trigger SOS.

    Contact Role: Can receive alerts and acknowledge assistance requests.

Developed by Ramil Astanli
