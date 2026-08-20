# Pingu Catering Management

[![Java tests](https://github.com/Frero0/pingu-catering-management/actions/workflows/tests.yml/badge.svg)](https://github.com/Frero0/pingu-catering-management/actions/workflows/tests.yml)

University project developed for the **Software Application Development** course at the University of Turin during the third year of the Computer Science degree (academic year 2024/2025).

Pingu is a local catering-management application written in Java. It combines the business logic developed during the course with a cross-platform desktop interface for organizing events, assigning staff, planning services, reviewing leave requests and recording employee evaluations.

![Pingu event workspace](docs/assets/pingu-events.png)

## Project overview

The application models the main activities of a catering company:

- organizer login and logout with independent manager sessions;
- creation and deletion of catering events;
- assignment of an organizer, chef and event team;
- planning of services with dates, times and locations;
- management of permanent and occasional staff;
- employment-history and role information;
- leave requests, availability checks and approval;
- employee evaluations associated with their author;
- menus, recipes, kitchen tasks, shifts and task assignments;
- persistent local storage through SQLite.

The graphical application does not open a browser or start a web server. All data remains in a database stored inside the local project directory.

## Architecture

```text
Swing desktop interface
        │
        ▼
Application managers
        │
        ├── users, careers and evaluations
        ├── events, services and event teams
        ├── menus, recipes and kitchen tasks
        └── shifts and leave requests
        │
        ▼
Persistence event receivers
        │
        ▼
SQLite database
```

The project separates domain entities, use-case managers and persistence receivers. Managers validate permissions and coordinate operations, while the persistence layer translates domain changes into parameterized SQL statements.

SQLite foreign keys protect the main relationships. Event-team membership uses a dedicated many-to-many table, and deletions cascade only where the associated records belong to the deleted entity.

## Desktop application

The interface is organized into five workspaces:

- **Overview** displays the current number of events, staff members, pending leave requests and planned services.
- **Events** provides a master-detail view for creating events, assigning people and planning individual services.
- **Staff** manages employee records and switches between permanent and occasional employment.
- **Time off** creates, approves and deletes leave requests after checking date and shift conflicts.
- **Evaluations** stores feedback together with the evaluated employee, date and organizer.

The demonstration database includes three organizers: Giovanni Ferrari, Francesca Conti and Chiara Ricci. No password is required because authentication is outside the scope of the academic project.

## Repository structure

```text
.
├── database/
│   └── catering_init_sqlite.sql   Reproducible schema and demonstration data
├── docs/
│   ├── assets/                    README interface preview
│   └── project-report.pdf         Original course report
├── src/
│   ├── main/java/catering/
│   │   ├── businesslogic/         Domain entities and use-case managers
│   │   ├── persistence/           SQLite access and event receivers
│   │   ├── ui/                    Swing desktop application
│   │   └── util/                  Date conversion and logging
│   └── test/java/catering/        JUnit test suite
├── .github/workflows/tests.yml    Automatic Maven test workflow
├── .mvn/wrapper/                  Maven Wrapper configuration
├── mvnw
├── mvnw.cmd
├── pom.xml
└── README.md
```

Generated databases, Maven targets, logs, operating-system files and editor settings are excluded through `.gitignore`.

## Requirements

- JDK 11 or newer
- an internet connection during the first build, so Maven can download the dependencies

The Maven Wrapper is included, so a separate Maven installation is not required. The application uses FlatLaf for consistent desktop styling and the Xerial SQLite JDBC driver for local persistence.

## Build and test the project

Clone the repository and enter its directory:

```bash
git clone https://github.com/Frero0/pingu-catering-management.git
cd pingu-catering-management
```

On macOS or Linux, compile the project and run all tests with:

```bash
./mvnw clean test
```

On Windows Command Prompt, use:

```bat
mvnw.cmd clean test
```

The first execution downloads Maven and the project dependencies into the normal user cache.

## Run the desktop application

Create the executable JAR:

```bash
./mvnw clean package
```

Then start Pingu:

```bash
java -jar target/catering-1.0.jar
```

On Windows, build with `mvnw.cmd clean package` and use the same `java -jar` command.

If `database/catering.db` does not exist, the application creates it automatically from `database/catering_init_sqlite.sql`. The login screen then allows one of the demonstration organizers to open the workspace.

## Try the complete workflow

After launching the application:

1. sign in as Giovanni Ferrari;
2. open **Events** and create an event;
3. select the event and assign staff members;
4. add one or more services with a date, time range and location;
5. open **Staff**, **Time off** or **Evaluations** to manage the related records;
6. select **Sign out** and enter as another organizer;
7. return to **Events** and verify that the saved event, services and team are still available.

To restore the original demonstration dataset, close the application and run:

```bash
java -jar target/catering-1.0.jar --reset-database
```

This option replaces the local database and therefore removes changes made during previous demonstrations.

## Terminal smoke test

The packaged application also provides a non-interactive startup check:

```bash
java -jar target/catering-1.0.jar --smoke-test
```

It verifies initialization, organizer login and access to the main local records, then prints the database path and entity counts.

## Tests

The project contains 38 automated JUnit 5 tests. They cover:

- user creation, modification, employment changes and authorization;
- careers and employee evaluations;
- leave dates, allowance calculation, acceptance and shift conflicts;
- event creation, organizer ownership and access control;
- persistent event-team assignments and service creation;
- kitchen summary sheets, tasks, cooks and shifts;
- ISO dates, Unix timestamps and invalid date input;
- complete application use-case flows.

Run the complete suite with:

```bash
./mvnw clean test
```

The same command runs automatically on GitHub Actions after every push to `main` and for every pull request.

## Database

`database/catering_init_sqlite.sql` creates the complete schema and a small reproducible dataset. The generated `database/catering.db` file is intentionally not committed.

The schema includes users, roles, careers, evaluations, leave requests, events, event teams, services, menus, recipes, preparations, shifts, bookings, kitchen summary sheets, tasks and assignments. Foreign-key enforcement and a busy timeout are enabled whenever a connection is opened.

## Documentation

The original [`docs/project-report.pdf`](docs/project-report.pdf) documents the software-development cycle followed during the course. It includes requirements, use cases, contracts, system sequence diagrams, domain models, design class diagrams and interaction diagrams for the staff-management area.

## Design scope

Pingu is an educational management system rather than production catering software. Organizer selection is a demonstration login and does not include passwords, encryption or remote accounts. The application is single-machine, uses one local SQLite database and does not implement cloud synchronization, invoicing, customer payments or real-time collaboration.

The desktop interface extends the original academic code so that its main use cases can be explored without relying only on terminal output. The underlying domain remains available independently of the graphical layer.

## Academic context

This repository presents the catering-management project prepared for the University of Turin course *Software Application Development*. The original coursework and report were developed by Federico Santorsola and Davide Vercelli. The repository organization, maintenance work, persistence corrections, automated verification and desktop demonstration are curated by Federico Santorsola.

No project-wide open-source license has been selected for the source code.

## Author

Federico Santorsola
