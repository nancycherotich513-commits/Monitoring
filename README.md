# QuickSight Monitoring Backend

A Spring Boot application for monitoring the projects and services status of, with automated health checks and email alerts.

---

##  Features

- Project & Service management via REST API.
- Periodic ping and TCP port health checks.
- Real-time status tracking (UP/DOWN/UNKNOWN).
- Email notifications on service downtime.
- Historical health check data.
- Modular architecture using **Spring Modulith**.
- Interactive API docs via Swagger UI.

---

## Tech Stack

- Java 21
- Spring Boot 3.5.0
- Spring Modulith, Spring Data JPA, Spring Mail
- MySQL Database, Maven, Lombok
- SpringDoc OpenAPI (Swagger UI)

---


---

## Getting Started

Follow these steps to get your development environment up and running:

1.  **Clone the repository:**

    ```bash
    git clone https://github.com/bettonhezron/QuckSight-Backend.git 
    
    ```
    ```bash
    cd QuckSight-Backend
    
    ```

2.  **Install dependencies:**

    ```bash
    mvn clean install
    ```

3.  **Start the development server:**

    ```bash
    mvn spring-boot:run
    ```

---


##  License

This project is licensed under the MIT License.



