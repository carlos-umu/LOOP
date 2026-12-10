# Loop · Board-based project & task manager

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?logo=springboot&logoColor=white)
![JavaFX](https://img.shields.io/badge/JavaFX-21-blue)
![Architecture](https://img.shields.io/badge/Architecture-Hexagonal%20%2B%20DDD-8A2BE2)
[![CI](https://github.com/carlos-umu/Loop/actions/workflows/pruebas-junit.yaml/badge.svg)](https://github.com/carlos-umu/Loop/actions/workflows/pruebas-junit.yaml)

Loop is a Trello-style project manager built by a team of three for the *Software Design Processes* course at the University of Murcia. It has a **Spring Boot REST API** designed with **Domain-Driven Design and Hexagonal Architecture**, and a **JavaFX desktop client**. Users sign in with a one-time code sent by email, create boards from templates (Scrum, Kanban, GTD), and manage columns, tasks, checklists and labels.

> 🇪🇸 Loop es un gestor de proyectos por tableros (estilo Trello) desarrollado en equipo para la asignatura de Procesos de Desarrollo de Software (Universidad de Murcia): API REST en Spring Boot con DDD y arquitectura hexagonal, y cliente de escritorio en JavaFX.

![Scrum board in Loop](docs/screenshots/04-tablero-scrum.png)

## Features

- **Passwordless login**: a 6-digit one-time code is emailed to the user and expires after 5 minutes.
- **Boards from templates**: Scrum, Kanban and GTD templates defined in YAML, or start from scratch.
- **Columns with rules**: task limits per column and a mandatory sequential flow.
- **Tasks**: simple tasks and checklist tasks, with coloured labels and filtering.
- **Sharing**: share a board through a unique URL and import shared boards.
- **Board locking**: lock a board so no new cards can be added while existing ones can still move.
- **Activity log**: full history of every change made on a board.
- **Themes**: three visual themes that can be switched at runtime.

## Screenshots

| Login | One-time code |
|---|---|
| ![Login](docs/screenshots/01-login.png) | ![OTP](docs/screenshots/02-verificacion-otp.png) |
| **Create a board from a template** | **Edit a task** |
| ![Templates](docs/screenshots/03-crear-tablero-plantillas.png) | ![Edit task](docs/screenshots/05-editar-tarea.png) |

## Architecture

```text
codigo/
├── trello-api/          # Backend · Spring Boot (module loop-core)
│   └── pds.loop
│       ├── domain/      # Aggregates, entities, value objects, ports, domain exceptions
│       ├── application/ # Use cases (TableroServiceImpl, UsuarioServiceImpl)
│       └── adapters/    # REST endpoints, JPA repositories, SMTP sender, YAML templates
└── trello-gui-javafx/   # Desktop client · JavaFX (module loop-gui), consumes the REST API
```

- **Domain at the centre**: `Tablero` is the aggregate root. It holds columns, tasks and history and enforces the business rules. The domain does not depend on Spring or JPA.
- **Ports & adapters**: input ports are the use cases. Output ports (`TableroRepository`, `UsuarioRepository`, `EmailSenderPort`, `PlantillaRepository`) are implemented by the JPA, SMTP and YAML adapters.
- **Architecture is tested**: `ArquitecturaHexagonalTest` uses ArchUnit to fail the build if the domain ever depends on infrastructure.

## Tech stack

| Area | Technologies |
|---|---|
| Backend | Java 21, Spring Boot 4 (Web MVC, Data JPA, Validation, Mail), H2 |
| Frontend | JavaFX 21, FXML, CSS themes, Jackson |
| Quality | JUnit 5, Spring Boot Test, ArchUnit (~200 tests), SonarQube, Spotless |
| CI | GitHub Actions: build and tests on every push |
| Process | Scrum, Azure DevOps, IBM DOORS, Microsoft Project |

## Getting started

**Requirements:** JDK 21 and Maven 3.9+.

**1. Start the backend:**

```bash
cd codigo/trello-api
# In-memory database (data is lost on restart). Use "bd" to persist to a local H2 file.
mvn spring-boot:run -Dspring-boot.run.profiles=mem
```

The API runs on `http://localhost:8080` and the H2 console is at `/h2-console`.

**2. Configure email (needed for the login code):** the backend reads the SMTP credentials from environment variables. They are never stored in the repository.

```bash
export LOOP_MAIL_USERNAME="your-account@gmail.com"
export LOOP_MAIL_PASSWORD="your-gmail-app-password"
```

**3. Start the desktop client** in another terminal:

```bash
cd codigo/trello-gui-javafx
mvn javafx:run
```

Sign in with a `@um.es` email address. The domain is a business rule of the project.

**Run the tests:**

```bash
cd codigo/trello-api
mvn test
```

## Documentation

The project was also used in other courses to practise requirements engineering and planning:

- [Scrum methodology](Documentacion/Metodologia_Scrum_Utilizada.pdf)
- [Requirements in Azure DevOps](Documentacion/Documento_Requisitos_Extendido_AzureDevOps.pdf)
- [Requirements in IBM DOORS](Documentacion/Documento_Requisitos_Extendido_DOORS.pdf)
- [Gantt chart (Microsoft Project)](Documentacion/Documento_Microsoft_Project_Diagrama_De_Gantt.pdf)

## Team

| | Main contributions |
|---|---|
| **Carlos Pérez Pérez** · [@carlos-umu](https://github.com/carlos-umu) | Board, column, task and label CRUD across all layers (REST endpoints, services, JPA persistence), database profiles, the JavaFX API client, the main board, label and task windows, the dark theme and icons, and the README. |
| **Andrés Marín Pérez** · [@AM4RIN](https://github.com/AM4RIN) | DDD refactoring of the domain, templates and board sharing/import, the DTO hierarchy, the base UI design, and unit and integration tests. |
| **Pablo Meroño Herranz** · [@Pablomh05](https://github.com/Pablomh05) | The login flow with email codes, simple and checklist tasks, the backend template system, the global theme system, and SonarQube clean-up. |

The detailed breakdown of each member's work is in [CREDITOS.md](CREDITOS.md).

Supervised by Prof. Jesús Sánchez Cuadrado, University of Murcia.
